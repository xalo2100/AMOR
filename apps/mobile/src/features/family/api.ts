// Acceso a datos de familia y membresía.
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import * as Linking from 'expo-linking';
import { supabase } from '@/lib/supabase';
import type { Family, Member, RelationshipMode } from '@amor/types';

/** Familias donde el usuario es member (RLS filtra automáticamente). */
export function useFamilies() {
  return useQuery({
    queryKey: ['families'],
    queryFn: async (): Promise<Family[]> => {
      const { data, error } = await supabase
        .from('family')
        .select('*')
        .order('created_at', { ascending: true });
      if (error) throw error;
      return data ?? [];
    },
  });
}

export function useMembers(familyId?: string) {
  return useQuery({
    queryKey: ['members', familyId],
    enabled: !!familyId,
    queryFn: async (): Promise<Member[]> => {
      const { data, error } = await supabase
        .from('member')
        .select('*')
        .eq('family_id', familyId!)
        .order('created_at', { ascending: true });
      if (error) throw error;
      return data ?? [];
    },
  });
}

export function useCreateFamily() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (input: {
      name: string;
      displayName: string;
      mode?: RelationshipMode;
    }): Promise<Family> => {
      const { data: userData } = await supabase.auth.getUser();
      const uid = userData.user?.id;
      if (!uid) throw new Error('No autenticado');

      // Guardamos display_name en metadata para que el trigger lo use.
      await supabase.auth.updateUser({ data: { display_name: input.displayName } });

      const { data, error } = await supabase
        .from('family')
        .insert({
          name: input.name,
          relationship_mode: input.mode ?? 'colaborativo',
          created_by: uid,
        })
        .select('*')
        .single();
      if (error) throw error;
      return data;
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['families'] });
      qc.invalidateQueries({ queryKey: ['members'] });
    },
  });
}

/** Crea una invitación y arma los links (WhatsApp + magic link). */
export function useCreateInvitation() {
  return useMutation({
    mutationFn: async (input: { familyId: string; phone?: string }) => {
      const { data: userData } = await supabase.auth.getUser();
      const uid = userData.user?.id;
      if (!uid) throw new Error('No autenticado');

      const { data, error } = await supabase
        .from('invitation')
        .insert({
          family_id: input.familyId,
          phone: input.phone ?? null,
          invited_role: 'progenitor_b',
          invited_by: uid,
        })
        .select('token')
        .single();
      if (error) throw error;

      // URL de pruebas que genera Expo (en Expo Go: exp://…; app instalada: amor://…).
      // Sin dominios reales todavía.
      const magicLink = Linking.createURL(`/invitacion/${data.token}`);
      const text =
        'Te invito a AMOR para organizar juntos lo de nuestros hijos 💙. Entra aquí: ' +
        magicLink;
      const digits = (input.phone ?? '').replace(/[^0-9]/g, '');
      const whatsappLink =
        `https://wa.me/${digits}?text=${encodeURIComponent(text)}`;

      return { token: data.token as string, magicLink, whatsappLink };
    },
  });
}

/** Acepta una invitación por token (requiere sesión iniciada). */
export function useAcceptInvitation() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (token: string): Promise<string> => {
      const { data, error } = await supabase.rpc('accept_invitation', {
        p_token: token,
      });
      if (error) throw error;
      return data as string; // family_id
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['families'] });
      qc.invalidateQueries({ queryKey: ['members'] });
    },
  });
}
