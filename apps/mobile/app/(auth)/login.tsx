import React, { useState } from 'react';
import { Alert, KeyboardAvoidingView, Platform, View } from 'react-native';
import { useRouter } from 'expo-router';
import { Body, Button, Input, Label, Muted, Screen, Title } from '@/components/ui';
import { useAuth } from '@/features/auth/AuthContext';
import { spacing } from '@/theme';

export default function Login() {
  const { signInWithOtp, verifyOtp } = useAuth();
  const router = useRouter();
  const [email, setEmail] = useState('');
  const [code, setCode] = useState('');
  const [sent, setSent] = useState(false);
  const [loading, setLoading] = useState(false);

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
      Alert.alert('No se pudo enviar', e.message ?? 'Intenta de nuevo.');
    } finally {
      setLoading(false);
    }
  };

  const verify = async () => {
    setLoading(true);
    try {
      await verifyOtp(email, code);
      router.replace('/(tabs)');
    } catch (e: any) {
      Alert.alert('Código incorrecto', e.message ?? 'Revisa el código e intenta otra vez.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <KeyboardAvoidingView
      style={{ flex: 1 }}
      behavior={Platform.OS === 'ios' ? 'padding' : undefined}
    >
      <Screen style={{ justifyContent: 'center' }}>
        <View style={{ marginBottom: spacing.xl }}>
          <Title>AMOR</Title>
          <Body style={{ marginTop: spacing.sm }}>
            Organiza con tranquilidad lo importante para tus hijos. Juntos,
            cada quien haciéndose cargo.
          </Body>
        </View>

        {!sent ? (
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
            <View style={{ height: spacing.md }} />
            <Muted>Te enviaremos un código de 6 dígitos a tu correo.</Muted>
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
            <Button title="Entrar" onPress={verify} loading={loading} />
            <View style={{ height: spacing.md }} />
            <Button title="Cambiar correo" variant="ghost" onPress={() => setSent(false)} />
          </>
        )}
      </Screen>
    </KeyboardAvoidingView>
  );
}
