import React, { useState } from 'react';
import {
  Alert,
  KeyboardAvoidingView,
  Platform,
  Pressable,
  ScrollView,
  Text,
  View,
} from 'react-native';
import { useRouter } from 'expo-router';
import { Body, Button, Input, Label, Muted, Title } from '@/components/ui';
import { useAuth } from '@/features/auth/AuthContext';
import { colors, radius, spacing } from '@/theme';

type Mode = 'password' | 'otp';

export default function Login() {
  const {
    signInWithPassword,
    signUpWithPassword,
    signInWithGoogle,
    signInWithOtp,
    verifyOtp,
  } = useAuth();
  const router = useRouter();

  const [mode, setMode] = useState<Mode>('password');
  const [isSignUp, setIsSignUp] = useState(false);
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [code, setCode] = useState('');
  const [otpSent, setOtpSent] = useState(false);
  const [loading, setLoading] = useState(false);

  const done = () => router.replace('/(tabs)');

  const submitPassword = async () => {
    if (!email.includes('@')) return Alert.alert('Correo inválido', 'Ingresa un correo válido.');
    if (password.length < 6) return Alert.alert('Contraseña corta', 'Mínimo 6 caracteres.');
    setLoading(true);
    try {
      if (isSignUp) {
        if (!displayName.trim()) {
          setLoading(false);
          return Alert.alert('Falta tu nombre', 'Ingresa tu nombre.');
        }
        const { needsConfirmation } = await signUpWithPassword(email, password, displayName);
        if (needsConfirmation) {
          Alert.alert(
            'Confirma tu correo',
            'Te enviamos un enlace de confirmación. Ábrelo y luego inicia sesión.',
          );
          setIsSignUp(false);
        } else {
          done();
        }
      } else {
        await signInWithPassword(email, password);
        done();
      }
    } catch (e: any) {
      Alert.alert('No se pudo', e.message ?? 'Revisa tus datos e intenta otra vez.');
    } finally {
      setLoading(false);
    }
  };

  const google = async () => {
    setLoading(true);
    try {
      await signInWithGoogle();
      // En web, el navegador redirige; en nativo, al volver ya hay sesión.
      if (Platform.OS !== 'web') done();
    } catch (e: any) {
      Alert.alert('Google', e.message ?? 'No se pudo iniciar sesión con Google.');
    } finally {
      setLoading(false);
    }
  };

  const sendOtp = async () => {
    if (!email.includes('@')) return Alert.alert('Correo inválido', 'Ingresa un correo válido.');
    setLoading(true);
    try {
      await signInWithOtp(email);
      setOtpSent(true);
    } catch (e: any) {
      Alert.alert('Error', e.message);
    } finally {
      setLoading(false);
    }
  };

  const verify = async () => {
    setLoading(true);
    try {
      await verifyOtp(email, code);
      done();
    } catch (e: any) {
      Alert.alert('Código incorrecto', e.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <KeyboardAvoidingView style={{ flex: 1 }} behavior={Platform.OS === 'ios' ? 'padding' : undefined}>
      <ScrollView
        style={{ backgroundColor: colors.bg }}
        contentContainerStyle={{ padding: spacing.lg, flexGrow: 1, justifyContent: 'center' }}
      >
        <View style={{ marginBottom: spacing.xl }}>
          <Title>AMOR</Title>
          <Body style={{ marginTop: spacing.sm }}>
            Organiza con tranquilidad lo importante para tus hijos. Juntos, cada quien
            haciéndose cargo.
          </Body>
        </View>

        {mode === 'password' ? (
          <>
            {isSignUp && (
              <>
                <Label>Tu nombre</Label>
                <Input placeholder="Ej: Camila" value={displayName} onChangeText={setDisplayName} />
              </>
            )}
            <Label>Correo</Label>
            <Input
              placeholder="tucorreo@ejemplo.cl"
              autoCapitalize="none"
              keyboardType="email-address"
              value={email}
              onChangeText={setEmail}
            />
            <Label>Contraseña</Label>
            <Input placeholder="••••••••" secureTextEntry value={password} onChangeText={setPassword} />

            <Button
              title={isSignUp ? 'Crear cuenta' : 'Iniciar sesión'}
              onPress={submitPassword}
              loading={loading}
            />
            <View style={{ height: spacing.sm }} />
            <Button
              title={isSignUp ? 'Ya tengo cuenta' : 'Crear una cuenta nueva'}
              variant="ghost"
              onPress={() => setIsSignUp((v) => !v)}
            />

            <Divider />

            <GoogleButton onPress={google} loading={loading} />

            <View style={{ height: spacing.md }} />
            <Pressable onPress={() => setMode('otp')}>
              <Text style={{ color: colors.primary, textAlign: 'center', fontWeight: '600' }}>
                Entrar con código por correo
              </Text>
            </Pressable>
          </>
        ) : (
          <>
            {!otpSent ? (
              <>
                <Label>Tu correo</Label>
                <Input
                  placeholder="tucorreo@ejemplo.cl"
                  autoCapitalize="none"
                  keyboardType="email-address"
                  value={email}
                  onChangeText={setEmail}
                />
                <Button title="Enviar código" onPress={sendOtp} loading={loading} />
                <Muted>Te enviaremos un código de 6 dígitos.</Muted>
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
              </>
            )}
            <View style={{ height: spacing.md }} />
            <Pressable onPress={() => { setMode('password'); setOtpSent(false); }}>
              <Text style={{ color: colors.primary, textAlign: 'center', fontWeight: '600' }}>
                Volver a correo y contraseña
              </Text>
            </Pressable>
          </>
        )}
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

function Divider() {
  return (
    <View style={{ flexDirection: 'row', alignItems: 'center', marginVertical: spacing.lg }}>
      <View style={{ flex: 1, height: 1, backgroundColor: colors.border }} />
      <Muted>  o  </Muted>
      <View style={{ flex: 1, height: 1, backgroundColor: colors.border }} />
    </View>
  );
}

function GoogleButton({ onPress, loading }: { onPress: () => void; loading?: boolean }) {
  return (
    <Pressable
      onPress={onPress}
      disabled={loading}
      style={({ pressed }) => ({
        height: 50,
        borderRadius: radius.md,
        borderWidth: 1,
        borderColor: colors.borderStrong,
        backgroundColor: colors.surface,
        flexDirection: 'row',
        alignItems: 'center',
        justifyContent: 'center',
        gap: 10,
        opacity: pressed || loading ? 0.85 : 1,
      })}
    >
      <Text style={{ fontSize: 18, fontWeight: '700', color: '#4285F4' }}>G</Text>
      <Text style={{ fontSize: 16, fontWeight: '600', color: colors.text }}>
        Continuar con Google
      </Text>
    </Pressable>
  );
}
