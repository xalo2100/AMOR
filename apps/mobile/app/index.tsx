import { Redirect } from 'expo-router';

// La redirección real la maneja AuthGate; por defecto vamos a las tabs.
export default function Index() {
  return <Redirect href="/(tabs)" />;
}
