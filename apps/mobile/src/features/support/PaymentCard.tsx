import React, { useState } from 'react';
import { Alert, Image, View } from 'react-native';
import * as ImagePicker from 'expo-image-picker';
import { Badge, Body, Button, Card, H3, Input, Muted } from '@/components/ui';
import { formatCLP, formatPeriod, paymentStatusLabel } from '@/lib/format';
import { colors, spacing } from '@/theme';
import type { Member, SupportPayment } from '@amor/types';
import {
  useConfirmPayment,
  useDisputePayment,
  useReportPayment,
} from './api';

function tone(status: string): 'warning' | 'success' | 'info' {
  if (status === 'confirmed') return 'success';
  if (status === 'disputed') return 'info';
  return 'warning';
}

export function PaymentCard({
  payment,
  myMember,
}: {
  payment: SupportPayment;
  myMember?: Member;
}) {
  const report = useReportPayment();
  const confirm = useConfirmPayment();
  const dispute = useDisputePayment();

  const [amount, setAmount] = useState(String(payment.expected_amount));
  const [receiptUri, setReceiptUri] = useState<string | undefined>();
  const [showReport, setShowReport] = useState(false);
  const [showDispute, setShowDispute] = useState(false);
  const [reason, setReason] = useState('');

  const iReported = payment.reported_by && payment.reported_by === myMember?.id;

  const pickReceipt = async () => {
    const perm = await ImagePicker.requestMediaLibraryPermissionsAsync();
    if (!perm.granted) {
      Alert.alert('Permiso necesario', 'Habilita el acceso a tus fotos para adjuntar el comprobante.');
      return;
    }
    const res = await ImagePicker.launchImageLibraryAsync({
      mediaTypes: ['images'],
      quality: 0.6,
    });
    if (!res.canceled) setReceiptUri(res.assets[0].uri);
  };

  const submitReport = async () => {
    if (!myMember) return;
    const amt = parseInt(amount.replace(/\D/g, ''), 10);
    if (!amt || amt <= 0) {
      Alert.alert('Monto inválido', 'Ingresa el monto pagado.');
      return;
    }
    try {
      await report.mutateAsync({ payment, memberId: myMember.id, amount: amt, receiptUri });
      setShowReport(false);
      setReceiptUri(undefined);
    } catch (e: any) {
      Alert.alert('No se pudo registrar', e.message ?? 'Intenta de nuevo.');
    }
  };

  const submitConfirm = async () => {
    if (!myMember) return;
    try {
      await confirm.mutateAsync({ payment, memberId: myMember.id });
    } catch (e: any) {
      Alert.alert('Error', e.message);
    }
  };

  const submitDispute = async () => {
    if (!reason.trim()) {
      Alert.alert('Falta el detalle', 'Cuéntanos qué hay que revisar, sin acusar.');
      return;
    }
    try {
      await dispute.mutateAsync({ payment, reason: reason.trim() });
      setShowDispute(false);
      setReason('');
    } catch (e: any) {
      Alert.alert('Error', e.message);
    }
  };

  return (
    <Card>
      <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }}>
        <H3>{formatPeriod(payment.period)}</H3>
        <Badge label={paymentStatusLabel(payment.status)} tone={tone(payment.status)} />
      </View>

      <View style={{ marginTop: spacing.sm }}>
        <Muted>Monto acordado</Muted>
        <Body style={{ fontSize: 20, fontWeight: '700' }}>{formatCLP(payment.expected_amount)}</Body>
        {payment.paid_amount != null && payment.status !== 'pending' && (
          <Muted>Registrado: {formatCLP(payment.paid_amount)}</Muted>
        )}
        <Muted>Vence el día {payment.due_day}</Muted>
        {payment.status === 'disputed' && payment.dispute_reason && (
          <Body style={{ marginTop: 6, color: colors.info }}>En revisión: {payment.dispute_reason}</Body>
        )}
      </View>

      {/* Acciones */}
      {payment.status === 'pending' && !showReport && (
        <View style={{ marginTop: spacing.md }}>
          <Button title="Registrar pago" onPress={() => setShowReport(true)} />
        </View>
      )}

      {showReport && (
        <View style={{ marginTop: spacing.md }}>
          <Input
            placeholder="Monto pagado"
            keyboardType="number-pad"
            value={amount}
            onChangeText={setAmount}
          />
          {receiptUri ? (
            <Image
              source={{ uri: receiptUri }}
              style={{ height: 160, borderRadius: 12, marginBottom: spacing.md }}
              resizeMode="cover"
            />
          ) : null}
          <Button
            title={receiptUri ? 'Cambiar comprobante' : 'Adjuntar comprobante (foto)'}
            variant="secondary"
            onPress={pickReceipt}
          />
          <View style={{ height: spacing.sm }} />
          <Button title="Confirmar registro" onPress={submitReport} loading={report.isPending} />
          <View style={{ height: spacing.sm }} />
          <Button title="Cancelar" variant="ghost" onPress={() => setShowReport(false)} />
        </View>
      )}

      {/* Confirmar/cuestionar: lo hace el otro progenitor, no quien registró */}
      {payment.status === 'reported' && !iReported && !showDispute && (
        <View style={{ marginTop: spacing.md, flexDirection: 'row', gap: spacing.sm }}>
          <Button title="Confirmar" onPress={submitConfirm} loading={confirm.isPending} style={{ flex: 1 }} />
          <Button title="Cuestionar" variant="secondary" onPress={() => setShowDispute(true)} style={{ flex: 1 }} />
        </View>
      )}

      {payment.status === 'reported' && iReported && (
        <Muted>Esperando confirmación del otro progenitor.</Muted>
      )}

      {showDispute && (
        <View style={{ marginTop: spacing.md }}>
          <Input
            placeholder="¿Qué hay que revisar? (sin acusar)"
            value={reason}
            onChangeText={setReason}
            multiline
          />
          <Button title="Enviar a revisión" onPress={submitDispute} loading={dispute.isPending} />
          <View style={{ height: spacing.sm }} />
          <Button title="Cancelar" variant="ghost" onPress={() => setShowDispute(false)} />
        </View>
      )}
    </Card>
  );
}
