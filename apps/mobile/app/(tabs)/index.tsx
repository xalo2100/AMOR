import React from 'react';
import { ActivityIndicator, ScrollView, View } from 'react-native';
import { useRouter } from 'expo-router';
import { Badge, Body, Button, Card, H2, Muted, Screen, Title } from '@/components/ui';
import { useAuth } from '@/features/auth/AuthContext';
import { useActiveFamily } from '@/features/family/ActiveFamilyContext';
import { useMembers } from '@/features/family/api';
import { useIsPlatformAdmin } from '@/features/admin/api';
import { CreateFamilyCard } from '@/features/family/CreateFamilyCard';
import { InviteCard } from '@/features/family/InviteCard';
import { colors, spacing } from '@/theme';

const MODE_LABEL: Record<string, string> = {
  colaborativo: 'Colaborativo',
  estructurado: 'Estructurado',
  protegido: 'Protegido',
  individual: 'Individual',
};

export default function Inicio() {
  const { signOut } = useAuth();
  const router = useRouter();
  const { activeFamily, families, loading } = useActiveFamily();
  const { data: members = [] } = useMembers(activeFamily?.id);
  const { data: isAdmin } = useIsPlatformAdmin();

  if (loading) {
    return (
      <Screen style={{ alignItems: 'center', justifyContent: 'center' }}>
        <ActivityIndicator color={colors.primary} />
      </Screen>
    );
  }

  if (families.length === 0) {
    return (
      <ScrollView style={{ backgroundColor: colors.bg }} contentContainerStyle={{ padding: spacing.lg }}>
        <Title>Bienvenida/o 💙</Title>
        <Body style={{ marginTop: spacing.sm, marginBottom: spacing.lg }}>
          Empecemos creando tu familia.
        </Body>
        <CreateFamilyCard />
        {isAdmin && (
          <Button title="Abrir panel de administración" variant="secondary" onPress={() => router.push('/admin')} />
        )}
        <View style={{ height: spacing.lg }} />
        <Button title="Cerrar sesión" variant="ghost" onPress={signOut} />
      </ScrollView>
    );
  }

  const hasSecondParent = members.some(
    (m) => m.role === 'progenitor_b' && m.invite_status === 'active',
  );

  return (
    <ScrollView style={{ backgroundColor: colors.bg }} contentContainerStyle={{ padding: spacing.lg }}>
      <Title>{activeFamily?.name}</Title>
      <View style={{ flexDirection: 'row', gap: spacing.sm, marginTop: spacing.sm }}>
        <Badge label={MODE_LABEL[activeFamily?.relationship_mode ?? 'colaborativo']} tone="info" />
        <Badge label={`${members.length} participante${members.length === 1 ? '' : 's'}`} tone="success" />
      </View>

      <View style={{ height: spacing.lg }} />

      <Card>
        <H2>Participantes</H2>
        {members.map((m) => (
          <View
            key={m.id}
            style={{
              flexDirection: 'row',
              justifyContent: 'space-between',
              paddingVertical: 8,
            }}
          >
            <Body>{m.display_name}</Body>
            <Muted>
              {m.role === 'progenitor_a'
                ? 'Progenitor/a A'
                : m.role === 'progenitor_b'
                  ? 'Progenitor/a B'
                  : 'Tercero autorizado'}
              {m.invite_status !== 'active' ? ' · pendiente' : ''}
            </Muted>
          </View>
        ))}
      </Card>

      {!hasSecondParent && activeFamily && <InviteCard familyId={activeFamily.id} />}

      <Card style={{ borderColor: colors.accent, backgroundColor: colors.accentSoft }}>
        <H2>Asistente de tono</H2>
        <Body style={{ marginTop: 4, marginBottom: 12 }}>
          ¿Un mensaje difícil? Te ayudo a decirlo claro y sin conflicto, pensando en los niños.
        </Body>
        <Button title="Reformular un mensaje" variant="secondary" onPress={() => router.push('/asistente')} />
      </Card>

      {isAdmin && (
        <Card style={{ borderColor: colors.info, backgroundColor: colors.infoSoft }}>
          <H2>Panel de administración</H2>
          <Body style={{ marginTop: 4, marginBottom: 12 }}>
            Tienes acceso de superadministrador: usuarios, permisos y configuración del sistema.
          </Body>
          <Button title="Abrir panel" onPress={() => router.push('/admin')} />
        </Card>
      )}

      <View style={{ height: spacing.xl }} />
      <Button title="Cerrar sesión" variant="ghost" onPress={signOut} />
    </ScrollView>
  );
}
