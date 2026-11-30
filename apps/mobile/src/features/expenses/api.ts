// Gastos extraordinarios: proponer, aprobar/cuestionar, % por progenitor,
// saldo automático y "ponerme al día".
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { supabase } from '@/lib/supabase';
import type { ExpenseCategory, Member } from '@amor/types';
import { uploadReceipt } from '@/features/documents/api';

export type Expense = {
  id: string;
  family_id: string;
  category: ExpenseCategory;
  description: string;
  amount: number;
  incurred_on: string;
  status: 'proposed' | 'approved' | 'disputed' | 'settled';
  created_by_member: string | null;
  receipt_document_id: string | null;
  created_at: string;
};

export type ExpenseShare = {
  id: string;
  expense_id: string;
  member_id: string;
  share_pct: number;
  amount: number;
  paid: boolean;
};

export function useExpenses(familyId?: string) {
  return useQuery({
    queryKey: ['expenses', familyId],
    enabled: !!familyId,
    queryFn: async (): Promise<Expense[]> => {
      const { data, error } = await supabase
        .from('expense')
        .select('*')
        .eq('family_id', familyId!)
        .order('incurred_on', { ascending: false });
      if (error) throw error;
      return data ?? [];
    },
  });
}

export function useExpenseShares(familyId?: string) {
  return useQuery({
    queryKey: ['expense_shares', familyId],
    enabled: !!familyId,
    queryFn: async (): Promise<ExpenseShare[]> => {
      // Trae los shares de los gastos de la familia (via join por expense).
      const { data, error } = await supabase
        .from('expense_share')
        .select('*, expense!inner(family_id)')
        .eq('expense.family_id', familyId!);
      if (error) throw error;
      return (data ?? []).map((r: any) => ({
        id: r.id,
        expense_id: r.expense_id,
        member_id: r.member_id,
        share_pct: r.share_pct,
        amount: r.amount,
        paid: r.paid,
      }));
    },
  });
}

/** Saldo pendiente de un member (suma de sus shares no pagados en gastos aprobados/en revisión). */
export function useMyBalance(familyId?: string, memberId?: string) {
  return useQuery({
    queryKey: ['balance', familyId, memberId],
    enabled: !!familyId && !!memberId,
    queryFn: async (): Promise<{ pending_amount: number; pending_items: number }> => {
      const { data, error } = await supabase
        .from('balance_ledger')
        .select('pending_amount, pending_items')
        .eq('family_id', familyId!)
        .eq('member_id', memberId!)
        .maybeSingle();
      if (error) throw error;
      return {
        pending_amount: Number(data?.pending_amount ?? 0),
        pending_items: Number(data?.pending_items ?? 0),
      };
    },
  });
}

/** Propone un gasto repartido por % entre los dos progenitores. */
export function useCreateExpense() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: {
      familyId: string;
      byMemberId: string;
      members: Member[]; // progenitores activos
      category: ExpenseCategory;
      description: string;
      amount: number;
      pctForA: number; // % para progenitor_a; el resto al otro
      receiptUri?: string;
    }) => {
      let receiptDocId: string | null = null;
      if (input.receiptUri) {
        receiptDocId = await uploadReceipt({ familyId: input.familyId, uri: input.receiptUri });
      }

      const { data: exp, error } = await supabase
        .from('expense')
        .insert({
          family_id: input.familyId,
          category: input.category,
          description: input.description,
          amount: input.amount,
          status: 'proposed',
          created_by_member: input.byMemberId,
          receipt_document_id: receiptDocId,
        })
        .select('id')
        .single();
      if (error) throw error;

      // Reparte entre progenitor_a y progenitor_b.
      const a = input.members.find((m) => m.role === 'progenitor_a');
      const b = input.members.find((m) => m.role === 'progenitor_b');
      const shares: { member_id: string; pct: number }[] = [];
      if (a) shares.push({ member_id: a.id, pct: input.pctForA });
      if (b) shares.push({ member_id: b.id, pct: 100 - input.pctForA });

      if (shares.length) {
        const rows = shares.map((s) => ({
          expense_id: exp.id,
          member_id: s.member_id,
          share_pct: s.pct,
          amount: Math.round((input.amount * s.pct) / 100),
          paid: false,
        }));
        const { error: sErr } = await supabase.from('expense_share').insert(rows);
        if (sErr) throw sErr;
      }

      await logActivity(input.familyId, 'expense.proposed', 'expense', exp.id);
    },
    onSuccess: (_d, v) => {
      qc.invalidateQueries({ queryKey: ['expenses', v.familyId] });
      qc.invalidateQueries({ queryKey: ['expense_shares', v.familyId] });
    },
  });
}

export function useApproveExpense() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: { expense: Expense }) => {
      const { error } = await supabase
        .from('expense')
        .update({ status: 'approved' })
        .eq('id', input.expense.id);
      if (error) throw error;
      await logActivity(input.expense.family_id, 'expense.approved', 'expense', input.expense.id);
    },
    onSuccess: (_d, v) => invalidate(qc, v.expense.family_id),
  });
}

export function useDisputeExpense() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: { expense: Expense }) => {
      const { error } = await supabase
        .from('expense')
        .update({ status: 'disputed' })
        .eq('id', input.expense.id);
      if (error) throw error;
      await logActivity(input.expense.family_id, 'expense.disputed', 'expense', input.expense.id);
    },
    onSuccess: (_d, v) => invalidate(qc, v.expense.family_id),
  });
}

/** "Ponerme al día": marca como pagados mis shares de gastos aprobados. */
export function useSettleMyShares() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: { familyId: string; memberId: string }) => {
      // Ids de gastos aprobados de la familia.
      const { data: exps } = await supabase
        .from('expense')
        .select('id')
        .eq('family_id', input.familyId)
        .eq('status', 'approved');
      const ids = (exps ?? []).map((e) => e.id);
      if (ids.length === 0) return;
      const { error } = await supabase
        .from('expense_share')
        .update({ paid: true })
        .eq('member_id', input.memberId)
        .in('expense_id', ids);
      if (error) throw error;
      await logActivity(input.familyId, 'expense.settled', 'member', input.memberId);
    },
    onSuccess: (_d, v) => invalidate(qc, v.familyId),
  });
}

function invalidate(qc: ReturnType<typeof useQueryClient>, familyId: string) {
  qc.invalidateQueries({ queryKey: ['expenses', familyId] });
  qc.invalidateQueries({ queryKey: ['expense_shares', familyId] });
  qc.invalidateQueries({ queryKey: ['balance', familyId] });
}

async function logActivity(familyId: string, action: string, entityType: string, entityId: string) {
  const { data: userData } = await supabase.auth.getUser();
  await supabase.from('activity_log').insert({
    family_id: familyId,
    actor_user: userData.user?.id ?? null,
    action,
    entity_type: entityType,
    entity_id: entityId,
  });
}
