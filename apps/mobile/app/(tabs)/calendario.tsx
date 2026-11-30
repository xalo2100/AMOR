import React, { useState } from 'react';
import { ActivityIndicator, Alert, ScrollView, View } from 'react-native';
import { Badge, Body, Button, Card, H2, H3, Input, Label, Muted, Screen, Title } from '@/components/ui';
import { useActiveFamily } from '@/features/family/ActiveFamilyContext';
import { useMembers } from '@/features/family/api';
import { useMyMember } from '@/features/support/useMyMember';
import { Visit, useCreateVisit, useSetVisitStatus, useVisits } from '@/features/visits/api';
import { formatDateTime, TIMEZONE } from '@/lib/format';
import { colors, spacing } from '@/theme';

function statusLabel(s: string) {
  return (
    { scheduled: 'Agendada', confirmed: 'Confirmada', requested: 'Cambio solicitado', rejected: 'Rechazada', completed: 'Realizada' } as Record<string, string>
  )[s] ?? s;
}
function statusTone(s: string): 'success' | 'warning' | 'info' {
  return s === 'confirmed' || s === 'completed' ? 'success' : s === 'requested' || s === 'rejected' ? 'info' : 'warning';
}

// Convierte "AAAA-MM-DD" + "HH:MM" (hora de Chile) a ISO UTC.
function toISO(date: string, time: string): string | null {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(date) || !/^\d{2}:\d{2}$/.test(time)) return null;
  // Interpreta como hora local de Chile usando el offset actual.
  const d = new Date(`${date}T${time}:00`);
  if (isNaN(d.getTime())) return null;
  return d.toISOString();
}

export default function Calendario() {
  const { activeFamily, loading } = useActiveFamily();
  const familyId = activeFamily?.id;
  const { data: members = [] } = useMembers(familyId);
  const myMember = useMyMember(familyId);
  const { data: visits = [], isLoading } = useVisits(familyId);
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

  const now = Date.now();
  const upcoming = visits.filter((v) => new Date(v.ends_at).getTime() >= now);
  const past = visits.filter((v) => new Date(v.ends_at).getTime() < now).reverse();

  return (
    <ScrollView style={{ backgroundColor: colors.bg }} contentContainerStyle={{ padding: spacing.lg }}>
      <Title>Visitas</Title>
      <Muted>Régimen, cambios y confirmaciones (hora de Chile).</Muted>
      <View style={{ height: spacing.md }} />

      {!showForm ? (
        <Button title="+ Nueva visita" onPress={() => setShowForm(true)} />
      ) : (
        <VisitForm familyId={activeFamily.id} members={members} myMemberId={myMember?.id} onDone={() => setShowForm(false)} />
      )}

      <View style={{ height: spacing.lg }} />
      <H3>Próximas</H3>
      {isLoading ? (
        <ActivityIndicator color={colors.primary} />
      ) : upcoming.length === 0 ? (
        <Muted>No hay visitas próximas.</Muted>
      ) : (
        upcoming.map((v) => <VisitRow key={v.id} visit={v} members={members} myMemberId={myMember?.id} />)
      )}

      {past.length > 0 && (
        <>
          <View style={{ height: spacing.lg }} />
          <H3>Anteriores</H3>
          {past.map((v) => <VisitRow key={v.id} visit={v} members={members} myMemberId={myMember?.id} />)}
        </>
      )}
      <View style={{ height: spacing.xl }} />
    </ScrollView>
  );
}

function VisitForm({
  familyId,
  members,
  myMemberId,
  onDone,
}: {
  familyId: string;
  members: ReturnType<typeof useMembers>['data'];
  myMemberId?: string;
  onDone: () => void;
}) {
  const create = useCreateVisit();
  const [date, setDate] = useState('');
  const [start, setStart] = useState('10:00');
  const [end, setEnd] = useState('18:00');
  const [withMember, setWithMember] = useState<string | undefined>();
  const [note, setNote] = useState('');

  const parents = (members ?? []).filter((m) => m.role === 'progenitor_a' || m.role === 'progenitor_b');

  const submit = async () => {
    const s = toISO(date, start);
    const e = toISO(date, end);
    if (!s || !e) return Alert.alert('Datos inválidos', 'Revisa fecha (AAAA-MM-DD) y horas (HH:MM).');
    if (new Date(e) <= new Date(s)) return Alert.alert('Horario inválido', 'La hora de término debe ser mayor.');
    try {
      await create.mutateAsync({
        familyId,
        withMember,
        startsAt: s,
        endsAt: e,
        note: note.trim() || undefined,
        requestedBy: myMemberId,
      });
      onDone();
    } catch (err: any) {
      Alert.alert('No se pudo', err.message ?? 'Intenta de nuevo.');
    }
  };

  return (
    <Card>
      <H3>Nueva visita</H3>
      <Label>Fecha (AAAA-MM-DD)</Label>
      <Input placeholder="2026-12-20" value={date} onChangeText={setDate} />
      <View style={{ flexDirection: 'row', gap: spacing.sm }}>
        <View style={{ flex: 1 }}>
          <Label>Desde (HH:MM)</Label>
          <Input placeholder="10:00" value={start} onChangeText={setStart} />
        </View>
        <View style={{ flex: 1 }}>
          <Label>Hasta (HH:MM)</Label>
          <Input placeholder="18:00" value={end} onChangeText={setEnd} />
        </View>
      </View>
      <Label>Con</Label>
      <View style={{ flexDirection: 'row', flexWrap: 'wrap', gap: spacing.sm, marginBottom: spacing.md }}>
        {parents.map((m) => {
          const active = withMember === m.id;
          return (
            <Button
              key={m.id}
              title={m.display_name}
              variant={active ? 'primary' : 'secondary'}
              onPress={() => setWithMember(active ? undefined : m.id)}
            />
          );
        })}
      </View>
      <Label>Nota (opcional)</Label>
      <Input placeholder="Ej: cumpleaños de la abuela" value={note} onChangeText={setNote} multiline />
      <Button title="Agendar" onPress={submit} loading={create.isPending} />
      <View style={{ height: spacing.sm }} />
      <Button title="Cancelar" variant="ghost" onPress={onDone} />
    </Card>
  );
}

function VisitRow({
  visit,
  members,
  myMemberId,
}: {
  visit: Visit;
  members: ReturnType<typeof useMembers>['data'];
  myMemberId?: string;
}) {
  const setStatus = useSetVisitStatus();
  const withName = (members ?? []).find((m) => m.id === visit.with_member)?.display_name;
  const iRequested = visit.requested_by && visit.requested_by === myMemberId;

  return (
    <Card>
      <View style={{ flexDirection: 'row', justifyContent: 'space-between', alignItems: 'center' }}>
        <H3>{formatDateTime(visit.starts_at)}</H3>
        <Badge label={statusLabel(visit.status)} tone={statusTone(visit.status)} />
      </View>
      <Muted>
        Hasta {formatDateTime(visit.ends_at)}
        {withName ? ` · con ${withName}` : ''}
      </Muted>
      {visit.note ? <Body style={{ marginTop: 4 }}>{visit.note}</Body> : null}

      {(visit.status === 'scheduled' || visit.status === 'requested') && !iRequested && (
        <View style={{ flexDirection: 'row', gap: spacing.sm, marginTop: spacing.md }}>
          <Button title="Confirmar" onPress={() => setStatus.mutate({ visit, status: 'confirmed' })} loading={setStatus.isPending} style={{ flex: 1 }} />
          <Button title="Rechazar" variant="secondary" onPress={() => setStatus.mutate({ visit, status: 'rejected' })} style={{ flex: 1 }} />
        </View>
      )}
      {(visit.status === 'scheduled' || visit.status === 'requested') && iRequested && (
        <Muted>Esperando confirmación del otro progenitor.</Muted>
      )}
      {visit.status === 'confirmed' && new Date(visit.ends_at).getTime() < Date.now() && (
        <View style={{ marginTop: spacing.sm }}>
          <Button title="Marcar como realizada" variant="secondary" onPress={() => setStatus.mutate({ visit, status: 'completed' })} />
        </View>
      )}
    </Card>
  );
}
