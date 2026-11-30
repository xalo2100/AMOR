// Calendario de visitas: crear visita, confirmar, solicitar cambio, completar.
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { supabase } from '@/lib/supabase';
import type { VisitStatus, VisitType } from '@amor/types';

export type Visit = {
  id: string;
  family_id: string;
  type: VisitType;
  child_id: string | null;
  with_member: string | null;
  starts_at: string;
  ends_at: string;
  status: VisitStatus;
  requested_by: string | null;
  note: string | null;
};

export function useVisits(familyId?: string) {
  return useQuery({
    queryKey: ['visits', familyId],
    enabled: !!familyId,
    queryFn: async (): Promise<Visit[]> => {
      const { data, error } = await supabase
        .from('visit')
        .select('*')
        .eq('family_id', familyId!)
        .order('starts_at', { ascending: true });
      if (error) throw error;
      return (data ?? []) as Visit[];
    },
  });
}

export function useCreateVisit() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: {
      familyId: string;
      withMember?: string;
      childId?: string;
      startsAt: string; // ISO
      endsAt: string; // ISO
      note?: string;
      requestedBy?: string;
      type?: VisitType;
    }) => {
      const { error } = await supabase.from('visit').insert({
        family_id: input.familyId,
        type: input.type ?? 'special',
        with_member: input.withMember ?? null,
        child_id: input.childId ?? null,
        starts_at: input.startsAt,
        ends_at: input.endsAt,
        status: 'scheduled',
        requested_by: input.requestedBy ?? null,
        note: input.note ?? null,
      });
      if (error) throw error;
      await log(input.familyId, 'visit.created');
    },
    onSuccess: (_d, v) => qc.invalidateQueries({ queryKey: ['visits', v.familyId] }),
  });
}

export function useSetVisitStatus() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: { visit: Visit; status: VisitStatus; note?: string }) => {
      const patch: Record<string, unknown> = { status: input.status };
      if (input.note !== undefined) patch.note = input.note;
      const { error } = await supabase.from('visit').update(patch).eq('id', input.visit.id);
      if (error) throw error;
      await log(input.visit.family_id, `visit.${input.status}`);
    },
    onSuccess: (_d, v) => qc.invalidateQueries({ queryKey: ['visits', v.visit.family_id] }),
  });
}

async function log(familyId: string, action: string) {
  const { data: userData } = await supabase.auth.getUser();
  await supabase.from('activity_log').insert({
    family_id: familyId,
    actor_user: userData.user?.id ?? null,
    action,
    entity_type: 'visit',
  });
}
