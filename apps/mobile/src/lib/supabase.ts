import 'react-native-url-polyfill/auto';
import { Platform } from 'react-native';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { createClient } from '@supabase/supabase-js';
import Constants from 'expo-constants';

const extra = Constants.expoConfig?.extra ?? {};
const supabaseUrl = extra.supabaseUrl as string | undefined;
const supabaseAnonKey = extra.supabaseAnonKey as string | undefined;

if (!supabaseUrl || !supabaseAnonKey) {
  // Mensaje claro en desarrollo: falta configurar .env
  console.warn(
    '[AMOR] Falta EXPO_PUBLIC_SUPABASE_URL / EXPO_PUBLIC_SUPABASE_ANON_KEY. ' +
      'Copia .env.example a apps/mobile/.env y corre `supabase start`.',
  );
}

export const supabase = createClient(
  supabaseUrl ?? 'http://127.0.0.1:54321',
  supabaseAnonKey ?? 'anon-key-no-configurada',
  {
    auth: {
      // En web usamos localStorage (AsyncStorage apunta a él); en nativo, AsyncStorage.
      storage: AsyncStorage,
      autoRefreshToken: true,
      persistSession: true,
      // En web hay que detectar el token en la URL de retorno del OAuth (Google).
      detectSessionInUrl: Platform.OS === 'web',
      flowType: 'pkce',
    },
  },
);
