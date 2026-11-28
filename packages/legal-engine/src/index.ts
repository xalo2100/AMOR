// Motor legal POR PAÍS. Ninguna regla chilena se hardcodea en la app:
// la app pregunta al motor y el motor lee el ruleset del país (fase 3 lo
// cargará desde `country_ruleset` en la DB). Fase 1 trae CL embebido.

export interface CountryRules {
  country_code: string;
  currency: string;
  timezone: string;
  support: {
    law: string;
    reajuste: string;
    reminderOffsetsDays: number[];
  };
  ui: {
    forbiddenTerms: string[];
    pendingLabel: string;
  };
}

const CHILE: CountryRules = {
  country_code: 'CL',
  currency: 'CLP',
  timezone: 'America/Santiago',
  support: {
    law: 'Ley 14.908',
    reajuste: 'IPC', // POR VALIDAR con abogado/a
    reminderOffsetsDays: [-5, 0, 1, 3, 7, 15],
  },
  ui: {
    forbiddenTerms: ['deudor', 'moroso'],
    pendingLabel: 'pago pendiente',
  },
};

const REGISTRY: Record<string, CountryRules> = {
  CL: CHILE,
};

export function getCountryRules(countryCode = 'CL'): CountryRules {
  return REGISTRY[countryCode] ?? CHILE;
}

/** Fechas de recordatorio escalonado a partir de la fecha de vencimiento. */
export function reminderDates(dueDate: Date, countryCode = 'CL'): Date[] {
  const { support } = getCountryRules(countryCode);
  return support.reminderOffsetsDays.map((offset) => {
    const d = new Date(dueDate);
    d.setDate(d.getDate() + offset);
    return d;
  });
}

/** Reparte un gasto según el % acordado por progenitor. */
export function splitExpense(
  amount: number,
  pctA: number,
): { a: number; b: number } {
  const a = Math.round((amount * pctA) / 100);
  return { a, b: amount - a };
}
