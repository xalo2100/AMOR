import React, { useState } from 'react';
import { ActivityIndicator, Alert, Pressable, ScrollView, View } from 'react-native';
import { useRouter } from 'expo-router';
import { Body, Button, Card, H3, Input, Label, Muted, Screen, Title } from '@/components/ui';
import { useActiveFamily } from '@/features/family/ActiveFamilyContext';
import { ageFromBirthdate, useChildren, useCreateChild } from '@/features/children/api';
import { colors, radius, spacing } from '@/theme';

export default function Hijos() {
  const { activeFamily, loading } = useActiveFamily();
  const router = useRouter();
  const { data: children = [], isLoading } = useChildren(activeFamily?.id);
  const [showForm, setShowForm] = useState(false);

  if (loading) {
    return (
      <Screen style={{ alignItems: 'center', justifyContent: 'center' }}>
        <ActivityIndicator color={colors.primary} />
      </Screen>
    );
  }
  if (!activeFamily) {
    return (
      <Screen style={{ justifyContent: 'center' }}>
        <Body>Primero crea o selecciona una familia en Inicio.</Body>
      </Screen>
    );
  }

  return (
    <ScrollView style={{ backgroundColor: colors.bg }} contentContainerStyle={{ padding: spacing.lg }}>
      <Title>Hijos</Title>
      <Muted>Ficha compartida: salud, colegio, contactos y más.</Muted>
      <View style={{ height: spacing.md }} />

      {isLoading ? (
        <ActivityIndicator color={colors.primary} />
      ) : children.length === 0 ? (
        <Muted>Aún no hay hijos registrados.</Muted>
      ) : (
        children.map((c) => (
          <Pressable key={c.id} onPress={() => router.push(`/hijo/${c.id}`)}>
            <Card>
              <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }}>
                <View>
                  <H3>{c.first_name} {c.last_name ?? ''}</H3>
                  <Muted>
                    {ageFromBirthdate(c.birthdate) || 'Sin fecha de nacimiento'}
                    {c.allergies?.length ? ` · ${c.allergies.length} alergia(s)` : ''}
                  </Muted>
                </View>
                <Body style={{ color: colors.primary }}>Ver ›</Body>
              </View>
            </Card>
          </Pressable>
        ))
      )}

      {!showForm ? (
        <Button title="+ Agregar hijo/a" onPress={() => setShowForm(true)} />
      ) : (
        <AddChildForm familyId={activeFamily.id} onDone={() => setShowForm(false)} />
      )}
    </ScrollView>
  );
}

function AddChildForm({ familyId, onDone }: { familyId: string; onDone: () => void }) {
  const create = useCreateChild();
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [birthdate, setBirthdate] = useState('');

  const submit = async () => {
    if (!firstName.trim()) return Alert.alert('Falta el nombre', 'Ingresa el nombre del hijo/a.');
    if (birthdate && !/^\d{4}-\d{2}-\d{2}$/.test(birthdate)) {
      return Alert.alert('Fecha inválida', 'Usa el formato AAAA-MM-DD.');
    }
    try {
      await create.mutateAsync({
        familyId,
        first_name: firstName.trim(),
        last_name: lastName.trim() || undefined,
        birthdate: birthdate || undefined,
      });
      onDone();
    } catch (e: any) {
      Alert.alert('No se pudo', e.message ?? 'Intenta de nuevo.');
    }
  };

  return (
    <Card style={{ borderColor: colors.primary, borderRadius: radius.lg }}>
      <H3>Nuevo hijo/a</H3>
      <Label>Nombre</Label>
      <Input placeholder="Ej: Mateo" value={firstName} onChangeText={setFirstName} />
      <Label>Apellido (opcional)</Label>
      <Input placeholder="Ej: Soto" value={lastName} onChangeText={setLastName} />
      <Label>Fecha de nacimiento (AAAA-MM-DD, opcional)</Label>
      <Input placeholder="2018-05-14" value={birthdate} onChangeText={setBirthdate} />
      <Button title="Guardar" onPress={submit} loading={create.isPending} />
      <View style={{ height: spacing.sm }} />
      <Button title="Cancelar" variant="ghost" onPress={onDone} />
    </Card>
  );
}
