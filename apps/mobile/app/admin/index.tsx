import React, { useState } from 'react';
import { ActivityIndicator, Alert, Pressable, ScrollView, View } from 'react-native';
import Constants from 'expo-constants';
import { Badge, Body, Button, Card, H2, H3, Input, Muted, Screen, Title } from '@/components/ui';
import {
  useAddAdmin,
  useAdminOverview,
  useAdmins,
  useAdminUsers,
  useIsPlatformAdmin,
  useRemoveAdmin,
} from '@/features/admin/api';
import { formatDate } from '@/lib/format';
import { colors, radius, spacing } from '@/theme';

type Tab = 'resumen' | 'usuarios' | 'permisos' | 'sistema';

export default function AdminDashboard() {
  const { data: isAdmin, isLoading } = useIsPlatformAdmin();
  const [tab, setTab] = useState<Tab>('resumen');

  if (isLoading) {
    return (
      <Screen style={{ alignItems: 'center', justifyContent: 'center' }}>
        <ActivityIndicator color={colors.primary} />
      </Screen>
    );
  }

  if (!isAdmin) {
    return (
      <Screen style={{ justifyContent: 'center' }}>
        <Title>Acceso restringido</Title>
        <Body style={{ marginTop: spacing.sm }}>
          Esta sección es solo para superadministradores.
        </Body>
      </Screen>
    );
  }

  return (
    <ScrollView style={{ backgroundColor: colors.bg }} contentContainerStyle={{ padding: spacing.lg }}>
      <Title>Panel de administración</Title>
      <Muted>Vista general del sistema AMOR.</Muted>
      <View style={{ height: spacing.md }} />

      <SegmentedControl
        value={tab}
        onChange={setTab}
        options={[
          { key: 'resumen', label: 'Resumen' },
          { key: 'usuarios', label: 'Usuarios' },
          { key: 'permisos', label: 'Permisos' },
          { key: 'sistema', label: 'Sistema' },
        ]}
      />
      <View style={{ height: spacing.md }} />

      {tab === 'resumen' && <ResumenTab />}
      {tab === 'usuarios' && <UsuariosTab />}
      {tab === 'permisos' && <PermisosTab />}
      {tab === 'sistema' && <SistemaTab />}
    </ScrollView>
  );
}

function SegmentedControl({
  value,
  onChange,
  options,
}: {
  value: Tab;
  onChange: (t: Tab) => void;
  options: { key: Tab; label: string }[];
}) {
  return (
    <View
      style={{
        flexDirection: 'row',
        backgroundColor: colors.surfaceAlt,
        borderRadius: radius.md,
        padding: 4,
      }}
    >
      {options.map((o) => {
        const active = o.key === value;
        return (
          <Pressable
            key={o.key}
            onPress={() => onChange(o.key)}
            style={{
              flex: 1,
              paddingVertical: 8,
              borderRadius: radius.sm,
              backgroundColor: active ? colors.surface : 'transparent',
              alignItems: 'center',
            }}
          >
            <Body style={{ fontWeight: active ? '700' : '400', color: active ? colors.primary : colors.textMuted }}>
              {o.label}
            </Body>
          </Pressable>
        );
      })}
    </View>
  );
}

function StatTile({ label, value }: { label: string; value: number | string }) {
  return (
    <View
      style={{
        flexGrow: 1,
        flexBasis: '47%',
        backgroundColor: colors.surface,
        borderRadius: radius.lg,
        borderWidth: 1,
        borderColor: colors.border,
        padding: spacing.lg,
      }}
    >
      <Body style={{ fontSize: 28, fontWeight: '700', color: colors.text }}>{value}</Body>
      <Muted>{label}</Muted>
    </View>
  );
}

function ResumenTab() {
  const { data, isLoading, error } = useAdminOverview(true);
  if (isLoading) return <ActivityIndicator color={colors.primary} />;
  if (error) return <Body>Error: {(error as Error).message}</Body>;
  if (!data) return null;
  return (
    <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: spacing.md }}>
      <StatTile label="Usuarios" value={data.users} />
      <StatTile label="Familias / casos" value={data.families} />
      <StatTile label="Participantes" value={data.members} />
      <StatTile label="Hijos" value={data.children} />
      <StatTile label="Pagos confirmados" value={data.payments_confirmed} />
      <StatTile label="Pagos pendientes" value={data.payments_pending} />
      <StatTile label="Gastos" value={data.expenses} />
      <StatTile label="Visitas" value={data.visits} />
      <StatTile label="Recordatorios activos" value={data.reminders_scheduled} />
      <StatTile label="Superadmins" value={data.admins} />
    </View>
  );
}

function UsuariosTab() {
  const { data = [], isLoading, error } = useAdminUsers(true);
  if (isLoading) return <ActivityIndicator color={colors.primary} />;
  if (error) return <Body>Error: {(error as Error).message}</Body>;
  return (
    <View>
      <Muted>{data.length} usuarios</Muted>
      <View style={{ height: spacing.sm }} />
      {data.map((u) => (
        <Card key={u.id}>
          <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }}>
            <H3>{u.email}</H3>
            {u.is_admin && <Badge label="Superadmin" tone="info" />}
          </View>
          <Muted>
            {u.memberships} familia{u.memberships === 1 ? '' : 's'} · alta {formatDate(u.created_at)}
          </Muted>
          {u.last_sign_in_at && <Muted>Último ingreso: {formatDate(u.last_sign_in_at)}</Muted>}
        </Card>
      ))}
    </View>
  );
}

function PermisosTab() {
  const { data = [], isLoading } = useAdmins(true);
  const addAdmin = useAddAdmin();
  const removeAdmin = useRemoveAdmin();
  const [email, setEmail] = useState('');

  const onAdd = async () => {
    if (!email.includes('@')) {
      Alert.alert('Correo inválido', 'Ingresa un correo válido.');
      return;
    }
    try {
      await addAdmin.mutateAsync(email.trim());
      setEmail('');
    } catch (e: any) {
      Alert.alert('Error', e.message);
    }
  };

  const onRemove = (mail: string) => {
    Alert.alert('Quitar superadmin', `¿Quitar acceso de admin a ${mail}?`, [
      { text: 'Cancelar', style: 'cancel' },
      {
        text: 'Quitar',
        style: 'destructive',
        onPress: async () => {
          try {
            await removeAdmin.mutateAsync(mail);
          } catch (e: any) {
            Alert.alert('No se pudo', e.message);
          }
        },
      },
    ]);
  };

  return (
    <View>
      <Card>
        <H3>Agregar superadmin</H3>
        <Body style={{ marginTop: 4, marginBottom: 12 }}>
          El acceso se activa cuando esa persona inicia sesión con ese correo.
        </Body>
        <Input
          placeholder="correo@ejemplo.cl"
          autoCapitalize="none"
          keyboardType="email-address"
          value={email}
          onChangeText={setEmail}
        />
        <Button title="Agregar" onPress={onAdd} loading={addAdmin.isPending} />
      </Card>

      {isLoading ? (
        <ActivityIndicator color={colors.primary} />
      ) : (
        data.map((a) => (
          <Card key={a.email}>
            <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }}>
              <View style={{ flex: 1 }}>
                <H3>{a.email}</H3>
                <Muted>{a.registered ? 'Registrado' : 'Pendiente de primer ingreso'}</Muted>
              </View>
              <Button title="Quitar" variant="ghost" onPress={() => onRemove(a.email)} />
            </View>
          </Card>
        ))
      )}
    </View>
  );
}

function SistemaTab() {
  const extra = Constants.expoConfig?.extra ?? {};
  const rows: { k: string; v: string }[] = [
    { k: 'Backend', v: 'Supabase (Postgres + Auth + Storage)' },
    { k: 'Proyecto', v: String(extra.supabaseUrl ?? '—') },
    { k: 'País por defecto', v: String(extra.defaultCountry ?? 'CL') },
    { k: 'Moneda', v: String(extra.defaultCurrency ?? 'CLP') },
    { k: 'Zona horaria', v: String(extra.defaultTimezone ?? 'America/Santiago') },
    { k: 'App', v: `v${Constants.expoConfig?.version ?? '—'}` },
  ];
  return (
    <View>
      <Card>
        <H2>Configuración del sistema</H2>
        <View style={{ height: spacing.sm }} />
        {rows.map((r) => (
          <View
            key={r.k}
            style={{
              flexDirection: 'row',
              justifyContent: 'space-between',
              paddingVertical: 8,
              borderBottomWidth: 1,
              borderBottomColor: colors.border,
            }}
          >
            <Muted>{r.k}</Muted>
            <Body style={{ flexShrink: 1, textAlign: 'right', marginLeft: spacing.md }}>{r.v}</Body>
          </View>
        ))}
      </Card>

      <Card>
        <H3>APIs y servicios</H3>
        <Body style={{ marginTop: 4 }}>
          Las claves secretas (service_role, SMTP, integraciones) se administran en el
          panel de Supabase y Vercel, nunca desde el cliente, por seguridad.
        </Body>
        <View style={{ height: spacing.sm }} />
        <Muted>
          Fase 2: conexión bancaria (Ley Fintec 21.521) e IA de tono se listarán aquí.
        </Muted>
      </Card>
    </View>
  );
}
