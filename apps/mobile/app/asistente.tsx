import React, { useState } from 'react';
import { ScrollView, View } from 'react-native';
import { Stack } from 'expo-router';
import { Body, Button, Card, H3, Input, Muted, Title } from '@/components/ui';
import { useRewriteTone } from '@/features/ai/api';
import { colors, radius, spacing } from '@/theme';

// Asistente de tono: reescribe un mensaje de forma neutral y respetuosa.
// Solo se envía el texto que la persona escribe aquí (opt-in). La IA no
// accede a datos de la familia, pagos ni fichas.
export default function Asistente() {
  const rewrite = useRewriteTone();
  const [text, setText] = useState('');
  const [result, setResult] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);

  const onRewrite = async () => {
    setError(null);
    setResult(null);
    if (!text.trim()) return setError('Escribe el mensaje que quieres mejorar.');
    try {
      const r = await rewrite.mutateAsync(text.trim());
      setResult(r.text);
    } catch (e: any) {
      setError(e?.message ?? 'No se pudo reformular.');
    }
  };

  return (
    <>
      <Stack.Screen options={{ title: 'Asistente de tono', headerStyle: { backgroundColor: colors.bg }, headerTintColor: colors.text, headerShadowVisible: false }} />
      <ScrollView style={{ backgroundColor: colors.bg }} contentContainerStyle={{ padding: spacing.lg }}>
        <Title>Reformular con respeto</Title>
        <Muted>
          Pega un mensaje y te propongo una versión clara y neutral, pensada en el bienestar
          de los niños. Tú decides si lo usas.
        </Muted>
        <View style={{ height: spacing.md }} />

        <Input
          placeholder="Escribe o pega aquí el mensaje…"
          value={text}
          onChangeText={setText}
          multiline
          style={{ minHeight: 120, textAlignVertical: 'top', paddingTop: 12 }}
        />
        <Button title="Reformular" onPress={onRewrite} loading={rewrite.isPending} />

        {error && (
          <View style={{ marginTop: spacing.md, backgroundColor: colors.warningSoft, borderRadius: radius.md, padding: spacing.md, borderWidth: 1, borderColor: colors.warning }}>
            <Body style={{ color: colors.warning }}>{error}</Body>
          </View>
        )}

        {result && (
          <Card style={{ marginTop: spacing.md, borderColor: colors.accent, backgroundColor: colors.accentSoft }}>
            <H3>Propuesta</H3>
            <Body style={{ marginTop: spacing.sm }}>{result}</Body>
          </Card>
        )}

        <View style={{ height: spacing.xl }} />
        <Muted>
          🔒 Privacidad: solo se envía el texto de arriba, a un proveedor que no entrena con
          tus datos. La IA no ve la ficha de tus hijos, pagos ni visitas.
        </Muted>
      </ScrollView>
    </>
  );
}
