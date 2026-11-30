import { ExpoConfig } from 'expo/config';

const config: ExpoConfig = {
  name: 'AMOR',
  slug: 'amor',
  version: '0.1.0',
  orientation: 'portrait',
  scheme: 'amor', // deep links: amor://invitacion/<token>
  userInterfaceStyle: 'automatic',
  newArchEnabled: true,
  splash: {
    resizeMode: 'contain',
    backgroundColor: '#F9F8F5',
  },
  ios: {
    supportsTablet: true,
    bundleIdentifier: 'app.amor.coparentalidad',
  },
  android: {
    package: 'app.amor.coparentalidad',
    adaptiveIcon: { backgroundColor: '#F9F8F5' },
  },
  web: {
    bundler: 'metro',
    output: 'single', // SPA: un index.html para la vista de pruebas en Vercel
  },
  plugins: ['expo-router', 'expo-secure-store', 'expo-image-picker'],
  experiments: { typedRoutes: true },
  extra: {
    // Fallback al proyecto Supabase en la nube (anon key = pública por diseño,
    // protegida por RLS). En local, .env la sobrescribe para apuntar al stack local.
    supabaseUrl:
      process.env.EXPO_PUBLIC_SUPABASE_URL ?? 'https://fztzceqgkhanlpyagchu.supabase.co',
    supabaseAnonKey:
      process.env.EXPO_PUBLIC_SUPABASE_ANON_KEY ??
      'eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImZ6dHpjZXFna2hhbmxweWFnY2h1Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTU4NzI3NDksImV4cCI6MjExMTQ0ODc0OX0.hSkJECxd0aEiS8Atl_CzDRE4oZjAYbu8h62avMHIee0',
    defaultCountry: process.env.EXPO_PUBLIC_DEFAULT_COUNTRY ?? 'CL',
    defaultCurrency: process.env.EXPO_PUBLIC_DEFAULT_CURRENCY ?? 'CLP',
    defaultTimezone:
      process.env.EXPO_PUBLIC_DEFAULT_TIMEZONE ?? 'America/Santiago',
  },
};

export default config;
