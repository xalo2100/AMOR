import React, { useState } from 'react';
import { View } from 'react-native';
import { Body, Button, Card, H2, Input, Label } from '@/components/ui';
import { colors, radius, spacing } from '@/theme';
import { useCreateFamily } from './api';

// Crear el "caso". El modo arranca en 'colaborativo' (fase 1: solo en datos).
export function CreateFamilyCard() {
  const createFamily = useCreateFamily();
  const [name, setName] = useState('');
  const [displayName, setDisplayName] = useState('');
  const [error, setError] = useState<string | null>(null);

  const onSubmit = async () => {
    setError(null);
    if (!displayName.trim() || !name.trim()) {
      setError('Completa tu nombre y el nombre de la familia.');
      return;
    }
    try {
      await createFamily.mutateAsync({ name: name.trim(), displayName: displayName.trim() });
      // Al crear, ActiveFamilyContext la selecciona y la pantalla cambia sola.
    } catch (e: any) {
      setError(e?.message ?? 'No se pudo crear. Intenta de nuevo.');
    }
  };

  return (
    <Card>
      <H2>Crea tu familia</H2>
      <Body style={{ marginTop: 4, marginBottom: 16 }}>
        Un espacio neutral para organizar lo de tus hijos. Luego invitas al otro
        progenitor.
      </Body>

      {error && (
        <View
          style={{
            backgroundColor: colors.warningSoft,
            borderColor: colors.warning,
            borderWidth: 1,
            borderRadius: radius.md,
            padding: spacing.md,
            marginBottom: spacing.md,
          }}
        >
          <Body style={{ color: colors.warning }}>{error}</Body>
        </View>
      )}

      <Label>Tu nombre</Label>
      <Input placeholder="Ej: Camila" value={displayName} onChangeText={setDisplayName} />

      <Label>Nombre de la familia o caso</Label>
      <Input placeholder="Ej: Familia de Mateo y Sofía" value={name} onChangeText={setName} />

      <Button title="Crear familia" onPress={onSubmit} loading={createFamily.isPending} />
    </Card>
  );
}
