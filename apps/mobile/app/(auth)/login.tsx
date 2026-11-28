import React, { useState } from 'react';
import {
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
type Msg = { type: 'error' | 'info'; text: string } | null;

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
  const [msg, setMsg] = useState<Msg>(null);

  const done = () => router.replace('/(tabs)');
  const err = (text: string) => setMsg({ type: 'error', text });
  const info = (text: string) => setMsg({ type: 'info', text });

  const submitPassword = async () => {
    setMsg(null);
    if (!email.includes('@')) return err('Ingresa un correo válido.');
    if (password.length < 6) return err('La contraseña debe tener al menos 6 caracteres.');
    setLoading(true);
    try {
      if (isSignUp) {
        if (!displayName.trim()) {
          setLoading(false);
          return err('Ingresa tu nombre.');
        }
        const { needsConfirmation } = await signUpWithPassword(email, password, displayName);
        if (needsConfirmation) {
          setIsSignUp(false);
          info('Cuenta creada. Te enviamos un correo para confirmar; ábrelo y luego inicia sesión. (Si no llega, avísanos para activar el envío de correos.)');
        } else {
          done();
        }
      } else {
        await signInWithPassword(email, password);
        done();
      }
    } catch (e: any) {
      const m = e?.message ?? '';
      if (/invalid login credentials/i.test(m))
        err('Correo o contraseña incorrectos. ¿Aún no tienes cuenta? Crea una.');
      else if (/email not confirmed/i.test(m))
        err('Tu correo aún no está confirmado. Revisa tu bandeja o usa "Entrar con código".');
      else if (/user already registered/i.test(m))
        err('Ese correo ya tiene cuenta. Inicia sesión en vez de crearla.');
      else err(m || 'No se pudo. Intenta de nuevo.');
    } finally {
      setLoading(false);
    }
  };

  const google = async () => {
    setMsg(null);
    setLoading(true);
    try {
      await signInWithGoogle();
      if (Platform.OS !== 'web') done();
    } catch (e: any) {
      err(e?.message ?? 'No se pudo iniciar sesión con Google.');
    } finally {
      setLoading(false);
    }
  };

  const sendOtp = async () => {
    setMsg(null);
    if (!email.includes('@')) return err('Ingresa un correo válido.');
    setLoading(true);
    try {
      await signInWithOtp(email);
      setOtpSent(true);
      info('Te enviamos un código de 6 dígitos a ' + email + '.');
    } catch (e: any) {
      const m = e?.message ?? '';
      if (/rate limit|too many|seconds/i.test(m))
        err('Demasiados intentos de correo. Espera un momento y vuelve a intentar (o usa contraseña).');
      else err(m || 'No se pudo enviar el código.');
    } finally {
      setLoading(false);
    }
  };

  const verify = async () => {
    setMsg(null);
    setLoading(true);
    try {
      await verifyOtp(email, code);
      done();
    } catch (e: any) {
      err(e?.message ?? 'Código incorrecto o vencido.');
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

        {msg && <Banner msg={msg} />}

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
              onPress={() => { setIsSignUp((v) => !v); setMsg(null); }}
            />

            <Divider />
            <GoogleButton onPress={google} loading={loading} />

            <View style={{ height: spacing.md }} />
            <Pressable onPress={() => { setMode('otp'); setMsg(null); }}>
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
            <Pressable onPress={() => { setMode('password'); setOtpSent(false); setMsg(null); }}>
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

function Banner({ msg }: { msg: { type: 'error' | 'info'; text: string } }) {
  const isErr = msg.type === 'error';
  return (
    <View
      style={{
        backgroundColor: isErr ? colors.warningSoft : colors.accentSoft,
        borderColor: isErr ? colors.warning : colors.accent,
        borderWidth: 1,
        borderRadius: radius.md,
        padding: spacing.md,
        marginBottom: spacing.md,
      }}
    >
      <Text style={{ color: isErr ? colors.warning : colors.accent, fontWeight: '600' }}>
        {msg.text}
      </Text>
    </View>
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
