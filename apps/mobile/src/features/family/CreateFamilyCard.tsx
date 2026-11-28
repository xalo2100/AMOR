import React, { useState } from 'react';
import { Alert } from 'react-native';
import { Body, Button, Card, H2, Input, Label } from '@/components/ui';
import { useCreateFamily } from './api';

// Crear el "caso". El modo arranca en 'colaborativo' (fase 1: solo en datos).
export function CreateFamilyCard() {
  const createFamily = useCreateFamily();
  const [name, setName] = useState('');
  const [displayName, setDisplayName] = useState('');

  const onSubmit = async () => {
    if (!name.trim() || !displayName.trim()) {
      Alert.alert('Faltan datos', 'Completa tu nombre y el nombre de la familia.');
      return;
    }
    try {
      await createFamily.mutateAsync({ name: name.trim(), displayName: displayName.trim() });
    } catch (e: any) {
      Alert.alert('No se pudo crear', e.message ?? 'Intenta de nuevo.');
    }
  };

  return (
    <Card>
      <H2>Crea tu familia</H2>
      <Body style={{ marginTop: 4, marginBottom: 16 }}>
        Un espacio neutral para organizar lo de tus hijos. Luego invitas al otro
        progenitor.
      </Body>

      <Label>Tu nombre</Label>
      <Input placeholder="Ej: Camila" value={displayName} onChangeText={setDisplayName} />

      <Label>Nombre de la familia o caso</Label>
      <Input placeholder="Ej: Familia de Mateo y Sofía" value={name} onChangeText={setName} />

      <Button title="Crear familia" onPress={onSubmit} loading={createFamily.isPending} />
    </Card>
  );
}
