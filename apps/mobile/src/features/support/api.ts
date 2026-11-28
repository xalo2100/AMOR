// Pensión de alimentos: acuerdo base, pagos por período, comprobante,
// confirmar/cuestionar, historial y recordatorios escalonados.
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { supabase } from '@/lib/supabase';
import type { Agreement, SupportPayment } from '@amor/types';
import { uploadReceipt } from '@/features/documents/api';

/** Acuerdo activo de la familia (si existe). */
export function useActiveAgreement(familyId?: string) {
  return useQuery({
    queryKey: ['agreement', familyId],
    enabled: !!familyId,
    queryFn: async (): Promise<Agreement | null> => {
      const { data, error } = await supabase
        .from('agreement')
        .select('*')
        .eq('family_id', familyId!)
        .eq('status', 'active')
        .order('effective_from', { ascending: false })
        .limit(1)
        .maybeSingle();
      if (error) throw error;
      return data;
    },
  });
}

/** Crea/activa el acuerdo base de pensión (monto + día de pago). */
export function useSetSupportAgreement() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: {
      familyId: string;
      amount: number;
      dueDay: number;
      payerMemberId?: string;
    }): Promise<Agreement> => {
      const { data: userData } = await supabase.auth.getUser();
      const uid = userData.user?.id;
      if (!uid) throw new Error('No autenticado');

      // Supera acuerdos previos activos.
      await supabase
        .from('agreement')
        .update({ status: 'superseded' })
        .eq('family_id', input.familyId)
        .eq('status', 'active');

      const { data, error } = await supabase
        .from('agreement')
        .insert({
          family_id: input.familyId,
          status: 'active',
          created_by: uid,
          terms: {
            support: {
              amount: input.amount,
              due_day: input.dueDay,
              payer_member_id: input.payerMemberId,
              reajuste: 'IPC',
            },
          },
        })
        .select('*')
        .single();
      if (error) throw error;
      return data;
    },
    onSuccess: (_d, v) => {
      qc.invalidateQueries({ queryKey: ['agreement', v.familyId] });
    },
  });
}

/** Historial de pagos (período desc). */
export function useSupportPayments(familyId?: string) {
  return useQuery({
    queryKey: ['payments', familyId],
    enabled: !!familyId,
    queryFn: async (): Promise<SupportPayment[]> => {
      const { data, error } = await supabase
        .from('support_payment')
        .select('*')
        .eq('family_id', familyId!)
        .order('period', { ascending: false });
      if (error) throw error;
      return data ?? [];
    },
  });
}

/** % de cumplimiento = confirmados / total. */
export function complianceRate(payments: SupportPayment[]): number {
  if (payments.length === 0) return 0;
  const confirmed = payments.filter((p) => p.status === 'confirmed').length;
  return Math.round((confirmed / payments.length) * 100);
}

/** Genera el registro del período actual si no existe (desde el acuerdo). */
export function useEnsureCurrentPeriod() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: {
      familyId: string;
      agreement: Agreement;
    }): Promise<SupportPayment> => {
      const support = input.agreement.terms.support;
      if (!support) throw new Error('El acuerdo no tiene pensión definida');

      const now = new Date();
      const period = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, '0')}-01`;

      const { data: existing } = await supabase
        .from('support_payment')
        .select('*')
        .eq('family_id', input.familyId)
        .eq('period', period)
        .maybeSingle();
      if (existing) return existing;

      const { data, error } = await supabase
        .from('support_payment')
        .insert({
          family_id: input.familyId,
          agreement_id: input.agreement.id,
          period,
          expected_amount: support.amount,
          due_day: support.due_day,
          payer_member_id: support.payer_member_id ?? null,
          status: 'pending',
        })
        .select('*')
        .single();
      if (error) throw error;

      // Agenda recordatorios escalonados (-5, 0, +1, +3, +7, +15).
      await supabase.rpc('generate_payment_reminders', { p_payment_id: data.id });
      return data;
    },
    onSuccess: (_d, v) => qc.invalidateQueries({ queryKey: ['payments', v.familyId] }),
  });
}

/** Registra un pago con comprobante (foto). Estado -> 'reported'. */
export function useReportPayment() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: {
      payment: SupportPayment;
      memberId: string;
      amount: number;
      receiptUri?: string;
    }) => {
      let receiptDocId: string | null = null;
      if (input.receiptUri) {
        receiptDocId = await uploadReceipt({
          familyId: input.payment.family_id,
          uri: input.receiptUri,
        });
      }

      const { error } = await supabase
        .from('support_payment')
        .update({
          status: 'reported',
          paid_amount: input.amount,
          paid_at: new Date().toISOString(),
          reported_by: input.memberId,
          receipt_document_id: receiptDocId,
        })
        .eq('id', input.payment.id);
      if (error) throw error;

      await logActivity(input.payment.family_id, 'payment.reported', 'support_payment', input.payment.id);
    },
    onSuccess: (_d, v) =>
      qc.invalidateQueries({ queryKey: ['payments', v.payment.family_id] }),
  });
}

/** El otro progenitor confirma el pago. Estado -> 'confirmed'. */
export function useConfirmPayment() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: { payment: SupportPayment; memberId: string }) => {
      const { error } = await supabase
        .from('support_payment')
        .update({ status: 'confirmed', confirmed_by: input.memberId })
        .eq('id', input.payment.id);
      if (error) throw error;
      await logActivity(input.payment.family_id, 'payment.confirmed', 'support_payment', input.payment.id);
    },
    onSuccess: (_d, v) =>
      qc.invalidateQueries({ queryKey: ['payments', v.payment.family_id] }),
  });
}

/** Cuestionar un pago (sin tono acusatorio). Estado -> 'disputed'. */
export function useDisputePayment() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: { payment: SupportPayment; reason: string }) => {
      const { error } = await supabase
        .from('support_payment')
        .update({ status: 'disputed', dispute_reason: input.reason })
        .eq('id', input.payment.id);
      if (error) throw error;
      await logActivity(input.payment.family_id, 'payment.disputed', 'support_payment', input.payment.id);
    },
    onSuccess: (_d, v) =>
      qc.invalidateQueries({ queryKey: ['payments', v.payment.family_id] }),
  });
}

async function logActivity(
  familyId: string,
  action: string,
  entityType: string,
  entityId: string,
) {
  const { data: userData } = await supabase.auth.getUser();
  await supabase.from('activity_log').insert({
    family_id: familyId,
    actor_user: userData.user?.id ?? null,
    action,
    entity_type: entityType,
    entity_id: entityId,
  });
}
