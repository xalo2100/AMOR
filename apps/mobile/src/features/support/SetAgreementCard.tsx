import React, { useState } from 'react';
import { Alert } from 'react-native';
import { Body, Button, Card, H2, Input, Label, Muted } from '@/components/ui';
import { useSetSupportAgreement } from './api';

// Define el acuerdo base de pensión: monto mensual (CLP) y día de pago.
export function SetAgreementCard({ familyId }: { familyId: string }) {
  const setAgreement = useSetSupportAgreement();
  const [amount, setAmount] = useState('');
  const [dueDay, setDueDay] = useState('5');

  const onSave = async () => {
    const amt = parseInt(amount.replace(/\D/g, ''), 10);
    const day = parseInt(dueDay, 10);
    if (!amt || amt <= 0) {
      Alert.alert('Monto inválido', 'Ingresa el monto mensual acordado.');
      return;
    }
    if (!day || day < 1 || day > 31) {
      Alert.alert('Día inválido', 'El día de pago debe estar entre 1 y 31.');
      return;
    }
    try {
      await setAgreement.mutateAsync({ familyId, amount: amt, dueDay: day });
    } catch (e: any) {
      Alert.alert('No se pudo guardar', e.message ?? 'Intenta de nuevo.');
    }
  };

  return (
    <Card>
      <H2>Acuerdo de pensión</H2>
      <Body style={{ marginTop: 4, marginBottom: 16 }}>
        Registren juntos el monto mensual y el día de pago. Esto es un acuerdo
        operativo dentro de la app (no reemplaza el acuerdo legal).
      </Body>

      <Label>Monto mensual (CLP)</Label>
      <Input
        placeholder="Ej: 250000"
        keyboardType="number-pad"
        value={amount}
        onChangeText={setAmount}
      />

      <Label>Día de pago (1–31)</Label>
      <Input
        placeholder="5"
        keyboardType="number-pad"
        value={dueDay}
        onChangeText={setDueDay}
        maxLength={2}
      />

      <Button title="Guardar acuerdo" onPress={onSave} loading={setAgreement.isPending} />
      <Muted>Según Ley 14.908 · reajuste referencial IPC (por validar).</Muted>
    </Card>
  );
}
