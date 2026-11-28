import { useMembers } from '@/features/family/api';
import { useAuth } from '@/features/auth/AuthContext';
import type { Member } from '@amor/types';

/** El member que corresponde al usuario actual dentro de una familia. */
export function useMyMember(familyId?: string): Member | undefined {
  const { session } = useAuth();
  const { data: members = [] } = useMembers(familyId);
  return members.find((m) => m.user_id === session?.user.id);
}
