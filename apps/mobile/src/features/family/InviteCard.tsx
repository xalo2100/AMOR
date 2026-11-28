import React, { useState } from 'react';
import { Alert, Linking, View } from 'react-native';
import { Body, Button, Card, H3, Input, Label, Muted } from '@/components/ui';
import { useCreateInvitation } from './api';
import { spacing } from '@/theme';

// Invita al otro progenitor por WhatsApp. Si el teléfono va vacío, abre
// WhatsApp para elegir contacto. El invitado entra por magic link sin cuenta.
export function InviteCard({ familyId }: { familyId: string }) {
  const createInvite = useCreateInvitation();
  const [phone, setPhone] = useState('');

  const onInvite = async () => {
    try {
      const { whatsappLink, magicLink } = await createInvite.mutateAsync({
        familyId,
        phone: phone.trim() || undefined,
      });
      const ok = await Linking.canOpenURL(whatsappLink);
      if (ok) {
        await Linking.openURL(whatsappLink);
      } else {
        Alert.alert('Link de invitación', magicLink);
      }
    } catch (e: any) {
      Alert.alert('No se pudo invitar', e.message ?? 'Intenta de nuevo.');
    }
  };

  return (
    <Card>
      <H3>Invita al otro progenitor</H3>
      <Body style={{ marginTop: 4, marginBottom: 12 }}>
        Comparte el acceso por WhatsApp. Podrá confirmar pagos sin crear una
        cuenta completa.
      </Body>
      <Label>Teléfono (opcional)</Label>
      <Input
        placeholder="+56 9 1234 5678"
        keyboardType="phone-pad"
        value={phone}
        onChangeText={setPhone}
      />
      <Button
        title="Invitar por WhatsApp"
        onPress={onInvite}
        loading={createInvite.isPending}
      />
      <View style={{ height: spacing.sm }} />
      <Muted>El link expira en 14 días.</Muted>
    </Card>
  );
}
