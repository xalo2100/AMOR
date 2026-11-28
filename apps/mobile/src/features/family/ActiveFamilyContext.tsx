// Familia/caso activo seleccionado. Persistido localmente.
import React, { createContext, useContext, useEffect, useState } from 'react';
import AsyncStorage from '@react-native-async-storage/async-storage';
import { useFamilies } from './api';
import type { Family } from '@amor/types';

const KEY = 'amor.activeFamilyId';

type Ctx = {
  activeFamily: Family | null;
  families: Family[];
  loading: boolean;
  setActiveFamilyId: (id: string) => void;
};

const ActiveFamilyCtx = createContext<Ctx | undefined>(undefined);

export function ActiveFamilyProvider({ children }: { children: React.ReactNode }) {
  const { data: families = [], isLoading } = useFamilies();
  const [activeId, setActiveId] = useState<string | null>(null);
  const [hydrated, setHydrated] = useState(false);

  useEffect(() => {
    AsyncStorage.getItem(KEY).then((v) => {
      setActiveId(v);
      setHydrated(true);
    });
  }, []);

  // Autoselecciona la primera familia si no hay una guardada válida.
  useEffect(() => {
    if (!hydrated || isLoading) return;
    const valid = activeId && families.some((f) => f.id === activeId);
    if (!valid && families.length > 0) {
      setActiveId(families[0].id);
      AsyncStorage.setItem(KEY, families[0].id);
    }
  }, [hydrated, isLoading, families, activeId]);

  const setActiveFamilyId = (id: string) => {
    setActiveId(id);
    AsyncStorage.setItem(KEY, id);
  };

  const activeFamily = families.find((f) => f.id === activeId) ?? null;

  return (
    <ActiveFamilyCtx.Provider
      value={{ activeFamily, families, loading: isLoading || !hydrated, setActiveFamilyId }}
    >
      {children}
    </ActiveFamilyCtx.Provider>
  );
}

export function useActiveFamily() {
  const ctx = useContext(ActiveFamilyCtx);
  if (!ctx) throw new Error('useActiveFamily debe usarse dentro de <ActiveFamilyProvider>');
  return ctx;
}
