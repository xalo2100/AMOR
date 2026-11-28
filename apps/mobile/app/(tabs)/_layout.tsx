import React from 'react';
import { Text } from 'react-native';
import { Tabs } from 'expo-router';
import { colors } from '@/theme';

// Íconos simples con emoji para no depender de assets en el scaffold.
function Icon({ emoji, color }: { emoji: string; color: string }) {
  return <Text style={{ fontSize: 20, color }}>{emoji}</Text>;
}

export default function TabsLayout() {
  return (
    <Tabs
      screenOptions={{
        headerStyle: { backgroundColor: colors.bg },
        headerShadowVisible: false,
        headerTitleStyle: { color: colors.text },
        tabBarActiveTintColor: colors.primary,
        tabBarInactiveTintColor: colors.textMuted,
        tabBarStyle: { backgroundColor: colors.surface, borderTopColor: colors.border },
      }}
    >
      <Tabs.Screen
        name="index"
        options={{
          title: 'Inicio',
          tabBarIcon: ({ color }) => <Icon emoji="🏠" color={color} />,
        }}
      />
      <Tabs.Screen
        name="pension"
        options={{
          title: 'Pensión',
          tabBarIcon: ({ color }) => <Icon emoji="💙" color={color} />,
        }}
      />
      <Tabs.Screen
        name="gastos"
        options={{
          title: 'Gastos',
          tabBarIcon: ({ color }) => <Icon emoji="🧾" color={color} />,
        }}
      />
      <Tabs.Screen
        name="calendario"
        options={{
          title: 'Visitas',
          tabBarIcon: ({ color }) => <Icon emoji="📅" color={color} />,
        }}
      />
      <Tabs.Screen
        name="hijos"
        options={{
          title: 'Hijos',
          tabBarIcon: ({ color }) => <Icon emoji="🧒" color={color} />,
        }}
      />
    </Tabs>
  );
}
