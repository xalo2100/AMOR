import React, { useState } from 'react';
import { Alert, View } from 'react-native';
import { useLocalSearchParams, useRouter } from 'expo-router';
import { Body, Button, Input, Label, Muted, Screen, Title } from '@/components/ui';
import { useAuth } from '@/features/auth/AuthContext';
import { useAcceptInvitation } from '@/features/family/api';
import { spacing } from '@/theme';

// Flujo del invitado (otro progenitor): entra por el magic link de WhatsApp,
// confirma su correo con un código y queda vinculado a la familia sin tener
// que crear una cuenta completa por separado.
export default function InvitationScreen() {
  const { token } = useLocalSearchParams<{ token: string }>();
  const { session, signInWithOtp, verifyOtp } = useAuth();
  const accept = useAcceptInvitation();
  const router = useRouter();

  const [email, setEmail] = useState('');
  const [code, setCode] = useState('');
  const [sent, setSent] = useState(false);
  const [loading, setLoading] = useState(false);

  const doAccept = async () => {
    setLoading(true);
    try {
      await accept.mutateAsync(token!);
      Alert.alert('¡Listo!', 'Te uniste a la familia.', [
        { text: 'Continuar', onPress: () => router.replace('/(tabs)') },
      ]);
    } catch (e: any) {
      Alert.alert('No se pudo aceptar', e.message ?? 'La invitación puede haber expirado.');
    } finally {
      setLoading(false);
    }
  };

  const sendCode = async () => {
    if (!email.includes('@')) {
      Alert.alert('Correo inválido', 'Ingresa un correo válido.');
      return;
    }
    setLoading(true);
    try {
      await signInWithOtp(email);
      setSent(true);
    } catch (e: any) {
      Alert.alert('Error', e.message);
    } finally {
      setLoading(false);
    }
  };

  const verifyAndAccept = async () => {
    setLoading(true);
    try {
      await verifyOtp(email, code);
      await accept.mutateAsync(token!);
      router.replace('/(tabs)');
    } catch (e: any) {
      Alert.alert('No se pudo completar', e.message ?? 'Intenta de nuevo.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <Screen style={{ justifyContent: 'center' }}>
      <Title>Te invitaron a AMOR 💙</Title>
      <Body style={{ marginTop: spacing.sm, marginBottom: spacing.xl }}>
        Únete para organizar juntos la pensión, los gastos y las visitas de tus
        hijos. Cada quien haciéndose cargo de su parte.
      </Body>

      {session ? (
        <Button title="Unirme a la familia" onPress={doAccept} loading={loading} />
      ) : !sent ? (
        <>
          <Label>Tu correo</Label>
          <Input
            placeholder="tucorreo@ejemplo.cl"
            autoCapitalize="none"
            keyboardType="email-address"
            value={email}
            onChangeText={setEmail}
          />
          <Button title="Enviar código" onPress={sendCode} loading={loading} />
          <View style={{ height: spacing.sm }} />
          <Muted>Solo necesitas tu correo. No hace falta crear nada más.</Muted>
        </>
      ) : (
        <>
          <Label>Código enviado a {email}</Label>
          <Input
            placeholder="123456"
            keyboardType="number-pad"
            value={code}
            onChangeText={setCode}
            maxLength={6}
          />
          <Button title="Entrar y unirme" onPress={verifyAndAccept} loading={loading} />
        </>
      )}
    </Screen>
  );
}
