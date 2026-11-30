import React, { useEffect, useState } from 'react';
import { ActivityIndicator, Alert, Pressable, ScrollView, View } from 'react-native';
import { Stack, useLocalSearchParams } from 'expo-router';
import { Body, Button, Card, H2, H3, Input, Label, Muted, Screen } from '@/components/ui';
import { useActiveFamily } from '@/features/family/ActiveFamilyContext';
import {
  AuthorizedPerson,
  useAddAuthorizedPerson,
  useAuthorizedPeople,
  useChild,
  useRemoveAuthorizedPerson,
  useUpdateChild,
} from '@/features/children/api';
import { colors, radius, spacing } from '@/theme';

export default function ChildDetail() {
  const { id } = useLocalSearchParams<{ id: string }>();
  const { activeFamily } = useActiveFamily();
  const { data: child, isLoading } = useChild(id);
  const update = useUpdateChild();

  // Estado editable
  const [firstName, setFirstName] = useState('');
  const [lastName, setLastName] = useState('');
  const [birthdate, setBirthdate] = useState('');
  const [bloodType, setBloodType] = useState('');
  const [conditions, setConditions] = useState('');
  const [allergies, setAllergies] = useState<string[]>([]);
  const [newAllergy, setNewAllergy] = useState('');
  const [school, setSchool] = useState('');
  const [grade, setGrade] = useState('');
  const [clothes, setClothes] = useState('');
  const [shoes, setShoes] = useState('');
  const [contacts, setContacts] = useState<{ name: string; phone?: string }[]>([]);
  const [cName, setCName] = useState('');
  const [cPhone, setCPhone] = useState('');

  useEffect(() => {
    if (!child) return;
    setFirstName(child.first_name ?? '');
    setLastName(child.last_name ?? '');
    setBirthdate(child.birthdate ?? '');
    setBloodType((child.health?.blood_type as string) ?? '');
    setConditions((child.health?.conditions as string) ?? '');
    setAllergies(Array.isArray(child.allergies) ? child.allergies : []);
    setSchool((child.school?.name as string) ?? '');
    setGrade((child.school?.grade as string) ?? '');
    setClothes((child.sizes?.clothes as string) ?? '');
    setShoes((child.sizes?.shoes as string) ?? '');
    setContacts(Array.isArray(child.contacts) ? (child.contacts as any) : []);
  }, [child]);

  if (isLoading) {
    return (
      <Screen style={{ alignItems: 'center', justifyContent: 'center' }}>
        <ActivityIndicator color={colors.primary} />
      </Screen>
    );
  }
  if (!child) {
    return (
      <Screen style={{ justifyContent: 'center' }}>
        <Body>No se encontró la ficha.</Body>
      </Screen>
    );
  }

  const save = async () => {
    if (!firstName.trim()) return Alert.alert('Falta el nombre', 'El nombre no puede ir vacío.');
    if (birthdate && !/^\d{4}-\d{2}-\d{2}$/.test(birthdate)) {
      return Alert.alert('Fecha inválida', 'Usa AAAA-MM-DD.');
    }
    try {
      await update.mutateAsync({
        id: child.id,
        patch: {
          first_name: firstName.trim(),
          last_name: lastName.trim() || null,
          birthdate: birthdate || null,
          health: { blood_type: bloodType, conditions },
          allergies,
          school: { name: school, grade },
          sizes: { clothes, shoes },
          contacts,
        } as any,
      });
      Alert.alert('Guardado', 'La ficha se actualizó.');
    } catch (e: any) {
      Alert.alert('No se pudo', e.message ?? 'Intenta de nuevo.');
    }
  };

  return (
    <>
      <Stack.Screen
        options={{
          title: `${child.first_name} ${child.last_name ?? ''}`.trim(),
          headerStyle: { backgroundColor: colors.bg },
          headerTintColor: colors.text,
          headerShadowVisible: false,
        }}
      />
      <ScrollView style={{ backgroundColor: colors.bg }} contentContainerStyle={{ padding: spacing.lg }}>
        <Card>
          <H2>Datos básicos</H2>
          <Label>Nombre</Label>
          <Input value={firstName} onChangeText={setFirstName} />
          <Label>Apellido</Label>
          <Input value={lastName} onChangeText={setLastName} />
          <Label>Fecha de nacimiento (AAAA-MM-DD)</Label>
          <Input placeholder="2018-05-14" value={birthdate} onChangeText={setBirthdate} />
        </Card>

        <Card>
          <H2>Salud</H2>
          <Label>Grupo sanguíneo</Label>
          <Input placeholder="Ej: O+" value={bloodType} onChangeText={setBloodType} />
          <Label>Condiciones / notas médicas</Label>
          <Input placeholder="Ej: asma leve" value={conditions} onChangeText={setConditions} multiline />

          <Label>Alergias</Label>
          <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: spacing.sm, marginBottom: spacing.sm }}>
            {allergies.map((a, i) => (
              <Pressable
                key={`${a}-${i}`}
                onPress={() => setAllergies(allergies.filter((_, j) => j !== i))}
                style={{ backgroundColor: colors.warningSoft, borderRadius: radius.pill, paddingVertical: 6, paddingHorizontal: 12 }}
              >
                <Body style={{ color: colors.warning }}>{a} ✕</Body>
              </Pressable>
            ))}
          </View>
          <View style={{ flexDirection: 'row', gap: spacing.sm }}>
            <Input placeholder="Agregar alergia" value={newAllergy} onChangeText={setNewAllergy} style={{ flex: 1, marginBottom: 0 }} />
            <Button
              title="+"
              variant="secondary"
              onPress={() => {
                if (newAllergy.trim()) {
                  setAllergies([...allergies, newAllergy.trim()]);
                  setNewAllergy('');
                }
              }}
              style={{ width: 56 }}
            />
          </View>
        </Card>

        <Card>
          <H2>Colegio</H2>
          <Label>Establecimiento</Label>
          <Input value={school} onChangeText={setSchool} />
          <Label>Curso</Label>
          <Input placeholder="Ej: 2° básico" value={grade} onChangeText={setGrade} />
        </Card>

        <Card>
          <H2>Tallas</H2>
          <Label>Ropa</Label>
          <Input placeholder="Ej: 6 años / S" value={clothes} onChangeText={setClothes} />
          <Label>Zapatos</Label>
          <Input placeholder="Ej: 28" value={shoes} onChangeText={setShoes} />
        </Card>

        <Card>
          <H2>Contactos de emergencia</H2>
          {contacts.map((c, i) => (
            <View key={i} style={{ flexDirection: 'row', justifyContent: 'space-between', paddingVertical: 6 }}>
              <Body>{c.name}{c.phone ? ` · ${c.phone}` : ''}</Body>
              <Pressable onPress={() => setContacts(contacts.filter((_, j) => j !== i))}>
                <Body style={{ color: colors.warning }}>Quitar</Body>
              </Pressable>
            </View>
          ))}
          <View style={{ flexDirection: 'row', gap: spacing.sm, marginTop: spacing.sm }}>
            <Input placeholder="Nombre" value={cName} onChangeText={setCName} style={{ flex: 1, marginBottom: 0 }} />
            <Input placeholder="Teléfono" keyboardType="phone-pad" value={cPhone} onChangeText={setCPhone} style={{ flex: 1, marginBottom: 0 }} />
          </View>
          <View style={{ height: spacing.sm }} />
          <Button
            title="Agregar contacto"
            variant="secondary"
            onPress={() => {
              if (cName.trim()) {
                setContacts([...contacts, { name: cName.trim(), phone: cPhone.trim() || undefined }]);
                setCName('');
                setCPhone('');
              }
            }}
          />
        </Card>

        <Button title="Guardar ficha" onPress={save} loading={update.isPending} />

        <View style={{ height: spacing.lg }} />
        <AuthorizedSection familyId={activeFamily?.id} childId={child.id} />
        <View style={{ height: spacing.xl }} />
      </ScrollView>
    </>
  );
}

function AuthorizedSection({ familyId, childId }: { familyId?: string; childId: string }) {
  const { data: people = [] } = useAuthorizedPeople(childId);
  const add = useAddAuthorizedPerson();
  const remove = useRemoveAuthorizedPerson();
  const [name, setName] = useState('');
  const [rel, setRel] = useState('');
  const [phone, setPhone] = useState('');

  const onAdd = async () => {
    if (!familyId || !name.trim()) return;
    try {
      await add.mutateAsync({ familyId, childId, full_name: name.trim(), relationship: rel.trim() || undefined, phone: phone.trim() || undefined, can_pickup: true });
      setName(''); setRel(''); setPhone('');
    } catch (e: any) {
      Alert.alert('No se pudo', e.message);
    }
  };

  return (
    <Card>
      <H2>Terceros autorizados</H2>
      <Muted>Quién puede retirar o es contacto autorizado del niño/a.</Muted>
      <View style={{ height: spacing.sm }} />
      {people.map((p: AuthorizedPerson) => (
        <View key={p.id} style={{ flexDirection: 'row', justifyContent: 'space-between', paddingVertical: 6 }}>
          <View>
            <Body>{p.full_name}</Body>
            <Muted>{[p.relationship, p.phone].filter(Boolean).join(' · ')}{p.can_pickup ? ' · puede retirar' : ''}</Muted>
          </View>
          <Pressable onPress={() => remove.mutate({ id: p.id, childId })}>
            <Body style={{ color: colors.warning }}>Quitar</Body>
          </Pressable>
        </View>
      ))}
      <Label>Nombre completo</Label>
      <Input value={name} onChangeText={setName} />
      <Label>Relación (opcional)</Label>
      <Input placeholder="Ej: abuela" value={rel} onChangeText={setRel} />
      <Label>Teléfono (opcional)</Label>
      <Input keyboardType="phone-pad" value={phone} onChangeText={setPhone} />
      <Button title="Agregar persona autorizada" variant="secondary" onPress={onAdd} loading={add.isPending} />
    </Card>
  );
}
