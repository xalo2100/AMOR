import React from 'react';
import { View } from 'react-native';
import { Body, Muted, Screen, Title } from '@/components/ui';
import { spacing } from '@/theme';

export function ComingSoon({ title, description }: { title: string; description: string }) {
  return (
    <Screen style={{ justifyContent: 'center' }}>
      <View style={{ alignItems: 'center' }}>
        <Title>{title}</Title>
        <Body style={{ textAlign: 'center', marginTop: spacing.md }}>{description}</Body>
        <Muted>Próximamente en esta fase del MVP.</Muted>
      </View>
    </Screen>
  );
}
