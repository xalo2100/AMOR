import React from 'react';
import { ActivityIndicator, StyleSheet, View } from 'react-native';
import { Slot, useRouter, useSegments } from 'expo-router';
import { StatusBar } from 'expo-status-bar';
import { SafeAreaProvider } from 'react-native-safe-area-context';
import { QueryClientProvider } from '@tanstack/react-query';
import {
  useFonts,
  PlusJakartaSans_400Regular,
  PlusJakartaSans_500Medium,
  PlusJakartaSans_600SemiBold,
  PlusJakartaSans_700Bold,
} from '@expo-google-fonts/plus-jakarta-sans';
import { queryClient } from '@/lib/queryClient';
import { AuthProvider, useAuth } from '@/features/auth/AuthContext';
import { ActiveFamilyProvider } from '@/features/family/ActiveFamilyContext';
import { colors } from '@/theme';

function AuthGate() {
  const { session, loading } = useAuth();
  const segments = useSegments();
  const router = useRouter();

  const inAuth = segments[0] === '(auth)';
  const inInvite = segments[0] === 'invitacion';
  // Sin sesión y en una ruta protegida → hay que redirigir al login.
  const mustRedirectToLogin = !session && !inAuth && !inInvite;

  React.useEffect(() => {
    if (loading) return;
    if (mustRedirectToLogin) {
      router.replace('/(auth)/login');
    } else if (session && inAuth) {
      router.replace('/(tabs)');
    }
  }, [session, loading, mustRedirectToLogin, inAuth, router]);

  // IMPORTANTE: siempre renderizar <Slot/> para que el navegador esté montado
  // (si no, router.replace lanza "navigate before mounting"). Para que el menú
  // inferior no se vea mientras no hay sesión, cubrimos todo con un loader.
  const showOverlay = loading || mustRedirectToLogin;
  return (
    <View style={{ flex: 1, backgroundColor: colors.bg }}>
      <Slot />
      {showOverlay && (
        <View style={[StyleSheet.absoluteFillObject, { alignItems: 'center', justifyContent: 'center', backgroundColor: colors.bg }]}>
          <ActivityIndicator color={colors.primary} />
        </View>
      )}
    </View>
  );
}

export default function RootLayout() {
  const [fontsLoaded] = useFonts({
    PlusJakartaSans_400Regular,
    PlusJakartaSans_500Medium,
    PlusJakartaSans_600SemiBold,
    PlusJakartaSans_700Bold,
  });

  if (!fontsLoaded) {
    return (
      <View style={{ flex: 1, alignItems: 'center', justifyContent: 'center', backgroundColor: colors.bg }}>
        <ActivityIndicator color={colors.primary} />
      </View>
    );
  }

  return (
    <SafeAreaProvider>
      <QueryClientProvider client={queryClient}>
        <AuthProvider>
          <ActiveFamilyProvider>
            <StatusBar style="dark" />
            <AuthGate />
          </ActiveFamilyProvider>
        </AuthProvider>
      </QueryClientProvider>
    </SafeAreaProvider>
  );
}
