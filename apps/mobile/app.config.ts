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
    backgroundColor: '#FFF7F2',
  },
  ios: {
    supportsTablet: true,
    bundleIdentifier: 'app.amor.coparentalidad',
  },
  android: {
    package: 'app.amor.coparentalidad',
    adaptiveIcon: { backgroundColor: '#FFF7F2' },
  },
  web: {
    bundler: 'metro',
    output: 'single', // SPA: un index.html para la vista de pruebas en Vercel
  },
  plugins: ['expo-router', 'expo-secure-store', 'expo-image-picker'],
  experiments: { typedRoutes: true },
  extra: {
    supabaseUrl: process.env.EXPO_PUBLIC_SUPABASE_URL,
    supabaseAnonKey: process.env.EXPO_PUBLIC_SUPABASE_ANON_KEY,
    defaultCountry: process.env.EXPO_PUBLIC_DEFAULT_COUNTRY ?? 'CL',
    defaultCurrency: process.env.EXPO_PUBLIC_DEFAULT_CURRENCY ?? 'CLP',
    defaultTimezone:
      process.env.EXPO_PUBLIC_DEFAULT_TIMEZONE ?? 'America/Santiago',
  },
};

export default config;
