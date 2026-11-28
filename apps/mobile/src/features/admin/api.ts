// Panel de superadmin: resumen del sistema, usuarios y permisos.
// Todo pasa por RPCs SECURITY DEFINER que verifican is_platform_admin().
import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { supabase } from '@/lib/supabase';

export function useIsPlatformAdmin() {
  return useQuery({
    queryKey: ['is_platform_admin'],
    queryFn: async (): Promise<boolean> => {
      const { data, error } = await supabase.rpc('is_platform_admin');
      if (error) throw error;
      return !!data;
    },
  });
}

export type AdminOverview = {
  users: number;
  families: number;
  members: number;
  children: number;
  payments_total: number;
  payments_confirmed: number;
  payments_pending: number;
  expenses: number;
  visits: number;
  reminders_scheduled: number;
  admins: number;
};

export function useAdminOverview(enabled: boolean) {
  return useQuery({
    queryKey: ['admin_overview'],
    enabled,
    queryFn: async (): Promise<AdminOverview> => {
      const { data, error } = await supabase.rpc('admin_overview');
      if (error) throw error;
      return data as AdminOverview;
    },
  });
}

export type AdminUser = {
  id: string;
  email: string;
  created_at: string;
  last_sign_in_at: string | null;
  memberships: number;
  is_admin: boolean;
};

export function useAdminUsers(enabled: boolean) {
  return useQuery({
    queryKey: ['admin_users'],
    enabled,
    queryFn: async (): Promise<AdminUser[]> => {
      const { data, error } = await supabase.rpc('admin_list_users', { p_limit: 200 });
      if (error) throw error;
      return (data as AdminUser[]) ?? [];
    },
  });
}

export type AdminEntry = {
  email: string;
  role: string;
  registered: boolean;
  created_at: string;
};

export function useAdmins(enabled: boolean) {
  return useQuery({
    queryKey: ['admin_admins'],
    enabled,
    queryFn: async (): Promise<AdminEntry[]> => {
      const { data, error } = await supabase.rpc('admin_list_admins');
      if (error) throw error;
      return (data as AdminEntry[]) ?? [];
    },
  });
}

export function useAddAdmin() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (email: string) => {
      const { error } = await supabase.rpc('admin_add_admin', { p_email: email });
      if (error) throw error;
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin_admins'] });
      qc.invalidateQueries({ queryKey: ['admin_overview'] });
    },
  });
}

export function useRemoveAdmin() {
  const qc = useQueryClient();
  return useMutation({
    mutationFn: async (email: string) => {
      const { error } = await supabase.rpc('admin_remove_admin', { p_email: email });
      if (error) throw error;
    },
    onSuccess: () => {
      qc.invalidateQueries({ queryKey: ['admin_admins'] });
      qc.invalidateQueries({ queryKey: ['admin_overview'] });
    },
  });
}
