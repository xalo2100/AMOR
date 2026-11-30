import React, { useMemo, useState } from 'react';
import { ActivityIndicator, Alert, Image, Pressable, ScrollView, View } from 'react-native';
import * as ImagePicker from 'expo-image-picker';
import { Badge, Body, Button, Card, H2, H3, Input, Label, Muted, Screen, Title } from '@/components/ui';
import { useActiveFamily } from '@/features/family/ActiveFamilyContext';
import { useMembers } from '@/features/family/api';
import { useMyMember } from '@/features/support/useMyMember';
import {
  Expense,
  useApproveExpense,
  useCreateExpense,
  useDisputeExpense,
  useExpenses,
  useMyBalance,
  useSettleMyShares,
} from '@/features/expenses/api';
import { formatCLP, formatDate } from '@/lib/format';
import { colors, radius, spacing } from '@/theme';
import type { ExpenseCategory } from '@amor/types';

const CATS: { key: ExpenseCategory; label: string; emoji: string }[] = [
  { key: 'salud', label: 'Salud', emoji: '🩺' },
  { key: 'colegio', label: 'Colegio', emoji: '🎒' },
  { key: 'actividades', label: 'Actividades', emoji: '⚽' },
  { key: 'otro', label: 'Otro', emoji: '🧾' },
];

function statusLabel(s: string) {
  return s === 'approved' ? 'Aprobado' : s === 'disputed' ? 'En revisión' : s === 'settled' ? 'Saldado' : 'Propuesto';
}
function statusTone(s: string): 'success' | 'warning' | 'info' {
  return s === 'approved' || s === 'settled' ? 'success' : s === 'disputed' ? 'info' : 'warning';
}

export default function Gastos() {
  const { activeFamily, loading } = useActiveFamily();
  const familyId = activeFamily?.id;
  const { data: members = [] } = useMembers(familyId);
  const myMember = useMyMember(familyId);
  const { data: expenses = [], isLoading } = useExpenses(familyId);
  const { data: balance } = useMyBalance(familyId, myMember?.id);
  const settle = useSettleMyShares();
  const [showForm, setShowForm] = useState(false);

  const activeParents = useMemo(
    () => members.filter((m) => (m.role === 'progenitor_a' || m.role === 'progenitor_b') && m.invite_status === 'active'),
    [members],
  );

  if (loading) {
    return (
      <Screen style={{ alignItems: 'center', justifyContent: 'center' }}>
        <ActivityIndicator color={colors.primary} />
      </Screen>
    );
  }
  if (!activeFamily) {
    return (
      <Screen style={{ justifyContent: 'center' }}>
        <Body>Primero crea o selecciona una familia en Inicio.</Body>
      </Screen>
    );
  }

  const onSettle = () => {
    if (!myMember) return;
    Alert.alert('Ponerme al día', '¿Marcar tu parte de los gastos aprobados como pagada?', [
      { text: 'Cancelar', style: 'cancel' },
      {
        text: 'Sí, pagué',
        onPress: () => settle.mutate({ familyId: activeFamily.id, memberId: myMember.id }),
      },
    ]);
  };

  return (
    <ScrollView style={{ backgroundColor: colors.bg }} contentContainerStyle={{ padding: spacing.lg }}>
      <Title>Gastos</Title>
      <Muted>Salud, colegio y actividades, repartidos según el acuerdo.</Muted>
      <View style={{ height: spacing.md }} />

      <Card>
        <H2>Tu saldo</H2>
        <Body style={{ fontSize: 30, fontWeight: '700', color: balance && balance.pending_amount > 0 ? colors.warning : colors.accent }}>
          {formatCLP(balance?.pending_amount ?? 0)}
        </Body>
        <Muted>
          {balance && balance.pending_items > 0
            ? `Tu parte pendiente en ${balance.pending_items} gasto${balance.pending_items === 1 ? '' : 's'}.`
            : 'Estás al día. 🎉'}
        </Muted>
        {balance && balance.pending_amount > 0 && (
          <>
            <View style={{ height: spacing.sm }} />
            <Button title="Ponerme al día" onPress={onSettle} loading={settle.isPending} />
          </>
        )}
      </Card>

      {!showForm ? (
        <Button title="+ Nuevo gasto" onPress={() => setShowForm(true)} />
      ) : (
        <ExpenseForm
          familyId={activeFamily.id}
          byMemberId={myMember?.id}
          members={activeParents}
          onDone={() => setShowForm(false)}
        />
      )}

      <View style={{ height: spacing.lg }} />
      <H3>Historial</H3>
      {isLoading ? (
        <ActivityIndicator color={colors.primary} />
      ) : expenses.length === 0 ? (
        <Muted>Aún no hay gastos registrados.</Muted>
      ) : (
        expenses.map((e) => <ExpenseRow key={e.id} expense={e} mineProposed={e.created_by_member === myMember?.id} />)
      )}
    </ScrollView>
  );
}

function ExpenseForm({
  familyId,
  byMemberId,
  members,
  onDone,
}: {
  familyId: string;
  byMemberId?: string;
  members: ReturnType<typeof useMembers>['data'];
  onDone: () => void;
}) {
  const create = useCreateExpense();
  const [category, setCategory] = useState<ExpenseCategory>('salud');
  const [description, setDescription] = useState('');
  const [amount, setAmount] = useState('');
  const [pctForA, setPctForA] = useState('50');
  const [receiptUri, setReceiptUri] = useState<string | undefined>();

  const pick = async () => {
    const perm = await ImagePicker.requestMediaLibraryPermissionsAsync();
    if (!perm.granted) return Alert.alert('Permiso necesario', 'Habilita el acceso a tus fotos.');
    const res = await ImagePicker.launchImageLibraryAsync({ mediaTypes: ['images'], quality: 0.6 });
    if (!res.canceled) setReceiptUri(res.assets[0].uri);
  };

  const submit = async () => {
    const amt = parseInt(amount.replace(/\D/g, ''), 10);
    const pct = parseInt(pctForA, 10);
    if (!description.trim()) return Alert.alert('Falta descripción', 'Describe el gasto.');
    if (!amt || amt <= 0) return Alert.alert('Monto inválido', 'Ingresa el monto.');
    if (isNaN(pct) || pct < 0 || pct > 100) return Alert.alert('% inválido', 'Debe estar entre 0 y 100.');
    if (!byMemberId) return;
    try {
      await create.mutateAsync({
        familyId,
        byMemberId,
        members: members ?? [],
        category,
        description: description.trim(),
        amount: amt,
        pctForA: pct,
        receiptUri,
      });
      onDone();
    } catch (e: any) {
      Alert.alert('No se pudo', e.message ?? 'Intenta de nuevo.');
    }
  };

  return (
    <Card>
      <H3>Nuevo gasto</H3>
      <Label>Categoría</Label>
      <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: spacing.sm, marginBottom: spacing.md }}>
        {CATS.map((c) => {
          const active = c.key === category;
          return (
            <Pressable
              key={c.key}
              onPress={() => setCategory(c.key)}
              style={{
                paddingVertical: 8,
                paddingHorizontal: 14,
                borderRadius: radius.pill,
                backgroundColor: active ? colors.primarySoft : colors.surfaceAlt,
                borderWidth: 1,
                borderColor: active ? colors.primary : colors.border,
              }}
            >
              <Body style={{ color: active ? colors.primaryDark : colors.textMuted }}>
                {c.emoji} {c.label}
              </Body>
            </Pressable>
          );
        })}
      </View>

      <Label>Descripción</Label>
      <Input placeholder="Ej: Control dentista" value={description} onChangeText={setDescription} />
      <Label>Monto (CLP)</Label>
      <Input placeholder="Ej: 35000" keyboardType="number-pad" value={amount} onChangeText={setAmount} />
      <Label>Tu parte / del otro (% progenitor A)</Label>
      <Input placeholder="50" keyboardType="number-pad" value={pctForA} onChangeText={setPctForA} maxLength={3} />
      <Muted>Por defecto 50/50. Ajusta según el acuerdo.</Muted>

      {receiptUri ? (
        <Image source={{ uri: receiptUri }} style={{ height: 140, borderRadius: 12, marginVertical: spacing.md }} resizeMode="cover" />
      ) : null}
      <View style={{ height: spacing.sm }} />
      <Button title={receiptUri ? 'Cambiar comprobante' : 'Adjuntar comprobante'} variant="secondary" onPress={pick} />
      <View style={{ height: spacing.sm }} />
      <Button title="Proponer gasto" onPress={submit} loading={create.isPending} />
      <View style={{ height: spacing.sm }} />
      <Button title="Cancelar" variant="ghost" onPress={onDone} />
    </Card>
  );
}

function ExpenseRow({ expense, mineProposed }: { expense: Expense; mineProposed: boolean }) {
  const approve = useApproveExpense();
  const dispute = useDisputeExpense();
  const cat = CATS.find((c) => c.key === expense.category);
  return (
    <Card>
      <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }}>
        <H3>{cat?.emoji} {expense.description}</H3>
        <Badge label={statusLabel(expense.status)} tone={statusTone(expense.status)} />
      </View>
      <Body style={{ fontSize: 20, fontWeight: '700', marginTop: 4 }}>{formatCLP(expense.amount)}</Body>
      <Muted>{cat?.label} · {formatDate(expense.incurred_on)}</Muted>

      {expense.status === 'proposed' && !mineProposed && (
        <View style={{ flexDirection: 'row', gap: spacing.sm, marginTop: spacing.md }}>
          <Button title="Aprobar" onPress={() => approve.mutate({ expense })} loading={approve.isPending} style={{ flex: 1 }} />
          <Button title="Cuestionar" variant="secondary" onPress={() => dispute.mutate({ expense })} loading={dispute.isPending} style={{ flex: 1 }} />
        </View>
      )}
      {expense.status === 'proposed' && mineProposed && <Muted>Esperando aprobación del otro progenitor.</Muted>}
    </Card>
  );
}
