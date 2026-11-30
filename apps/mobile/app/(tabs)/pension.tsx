import React, { useEffect } from 'react';
import { ActivityIndicator, Alert, ScrollView, View } from 'react-native';
import { Body, Button, Card, H2, Muted, Screen, Title } from '@/components/ui';
import { exportSupportReport } from '@/features/report/pdf';
import { useActiveFamily } from '@/features/family/ActiveFamilyContext';
import {
  complianceRate,
  useActiveAgreement,
  useEnsureCurrentPeriod,
  useSupportPayments,
} from '@/features/support/api';
import { SetAgreementCard } from '@/features/support/SetAgreementCard';
import { PaymentCard } from '@/features/support/PaymentCard';
import { useMyMember } from '@/features/support/useMyMember';
import { colors, spacing } from '@/theme';

export default function Pension() {
  const { activeFamily, loading } = useActiveFamily();
  const familyId = activeFamily?.id;
  const myMember = useMyMember(familyId);
  const { data: agreement, isLoading: loadingAgreement } = useActiveAgreement(familyId);
  const { data: payments = [], isLoading: loadingPayments } = useSupportPayments(familyId);
  const ensurePeriod = useEnsureCurrentPeriod();

  // Al tener acuerdo activo, asegura el período del mes actual.
  useEffect(() => {
    if (familyId && agreement && !payments.some((p) => isCurrentMonth(p.period))) {
      ensurePeriod.mutate({ familyId, agreement });
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [familyId, agreement?.id, payments.length]);

  if (loading || loadingAgreement) {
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

  const rate = complianceRate(payments);

  return (
    <ScrollView style={{ backgroundColor: colors.bg }} contentContainerStyle={{ padding: spacing.lg }}>
      <Title>Pensión</Title>
      <Muted>Registro conjunto, sin juicios. Cada aporte suma.</Muted>
      <View style={{ height: spacing.lg }} />

      {!agreement ? (
        <SetAgreementCard familyId={activeFamily.id} />
      ) : (
        <>
          <Card>
            <H2>Cumplimiento</H2>
            <Body style={{ fontSize: 32, fontWeight: '700', color: colors.accent }}>{rate}%</Body>
            <Muted>
              {payments.filter((p) => p.status === 'confirmed').length} de {payments.length} períodos
              confirmados.
            </Muted>
            <View style={{ height: spacing.sm }} />
            <Button
              title="Exportar informe (PDF)"
              variant="secondary"
              onPress={async () => {
                try {
                  await exportSupportReport(activeFamily, payments);
                } catch (e: any) {
                  Alert.alert('No se pudo exportar', e?.message ?? 'Intenta de nuevo.');
                }
              }}
            />
          </Card>

          {loadingPayments ? (
            <ActivityIndicator color={colors.primary} />
          ) : (
            payments.map((p) => <PaymentCard key={p.id} payment={p} myMember={myMember} />)
          )}
        </>
      )}
    </ScrollView>
  );
}

function isCurrentMonth(period: string): boolean {
  const d = new Date(period);
  const now = new Date();
  return d.getFullYear() === now.getFullYear() && d.getMonth() === now.getMonth();
}
