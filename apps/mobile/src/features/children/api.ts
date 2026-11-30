// Ficha del hijo: datos básicos, salud, alergias, colegio, tallas, contactos
// y terceros autorizados. Datos sensibles de menores → mínimos y protegidos por RLS.
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { supabase } from '@/lib/supabase';

export type Child = {
  id: string;
  family_id: string;
  first_name: string;
  last_name: string | null;
  birthdate: string | null;
  health: Record<string, unknown>;
  allergies: string[];
  school: Record<string, unknown>;
  sizes: Record<string, unknown>;
  contacts: { name: string; phone?: string; role?: string }[];
  notes: string | null;
};

export type AuthorizedPerson = {
  id: string;
  child_id: string;
  full_name: string;
  relationship: string | null;
  phone: string | null;
  can_pickup: boolean;
};

export function useChildren(familyId?: string) {
  return useQuery({
    queryKey: ['children', familyId],
    enabled: !!familyId,
    queryFn: async (): Promise<Child[]> => {
      const { data, error } = await supabase
        .from('child')
        .select('*')
        .eq('family_id', familyId!)
        .order('created_at', { ascending: true });
      if (error) throw error;
      return (data ?? []) as Child[];
    },
  });
}

export function useChild(childId?: string) {
  return useQuery({
    queryKey: ['child', childId],
    enabled: !!childId,
    queryFn: async (): Promise<Child | null> => {
      const { data, error } = await supabase.from('child').select('*').eq('id', childId!).maybeSingle();
      if (error) throw error;
      return data as Child | null;
    },
  });
}

export function useCreateChild() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: { familyId: string; first_name: string; last_name?: string; birthdate?: string }) => {
      const { error } = await supabase.from('child').insert({
        family_id: input.familyId,
        first_name: input.first_name,
        last_name: input.last_name ?? null,
        birthdate: input.birthdate || null,
      });
      if (error) throw error;
    },
    onSuccess: (_d, v) => qc.invalidateQueries({ queryKey: ['children', v.familyId] }),
  });
}

export function useUpdateChild() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: { id: string; patch: Partial<Child> }) => {
      const { error } = await supabase.from('child').update(input.patch).eq('id', input.id);
      if (error) throw error;
    },
    onSuccess: (_d, v) => {
      qc.invalidateQueries({ queryKey: ['child', v.id] });
      qc.invalidateQueries({ queryKey: ['children'] });
    },
  });
}

export function useAuthorizedPeople(childId?: string) {
  return useQuery({
    queryKey: ['authorized', childId],
    enabled: !!childId,
    queryFn: async (): Promise<AuthorizedPerson[]> => {
      const { data, error } = await supabase
        .from('authorized_person')
        .select('*')
        .eq('child_id', childId!)
        .order('created_at', { ascending: true });
      if (error) throw error;
      return (data ?? []) as AuthorizedPerson[];
    },
  });
}

export function useAddAuthorizedPerson() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: {
      familyId: string;
      childId: string;
      full_name: string;
      relationship?: string;
      phone?: string;
      can_pickup?: boolean;
    }) => {
      const { error } = await supabase.from('authorized_person').insert({
        family_id: input.familyId,
        child_id: input.childId,
        full_name: input.full_name,
        relationship: input.relationship ?? null,
        phone: input.phone ?? null,
        can_pickup: input.can_pickup ?? false,
      });
      if (error) throw error;
    },
    onSuccess: (_d, v) => qc.invalidateQueries({ queryKey: ['authorized', v.childId] }),
  });
}

export function useRemoveAuthorizedPerson() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: { id: string; childId: string }) => {
      const { error } = await supabase.from('authorized_person').delete().eq('id', input.id);
      if (error) throw error;
    },
    onSuccess: (_d, v) => qc.invalidateQueries({ queryKey: ['authorized', v.childId] }),
  });
}

export function ageFromBirthdate(birthdate: string | null): string {
  if (!birthdate) return '';
  const b = new Date(birthdate);
  const now = new Date();
  let age = now.getFullYear() - b.getFullYear();
  const m = now.getMonth() - b.getMonth();
  if (m < 0 || (m === 0 && now.getDate() < b.getDate())) age--;
  return age >= 0 ? `${age} años` : '';
}
