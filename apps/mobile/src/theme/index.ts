// Paleta cálida, limpia y NO institucional. Tonos durazno/terracota + verdes
// suaves, buen contraste. Pensada para bajar la tensión emocional del contexto.
export const colors = {
  // fondos
  bg: '#FFF7F2', // durazno muy claro
  surface: '#FFFFFF',
  surfaceAlt: '#FBEFE8',

  // marca
  primary: '#E8734A', // terracota cálido
  primaryDark: '#C85A35',
  primarySoft: '#FBE3D7',

  // apoyo
  accent: '#3F8E7E', // verde salvia (confianza, calma)
  accentSoft: '#DCEDE8',

  // estados (sin rojo agresivo para "pendiente")
  warning: '#D9A441', // ámbar — "pago pendiente"
  warningSoft: '#F6EAD0',
  success: '#3F8E7E',
  successSoft: '#DCEDE8',
  info: '#5B7DB1',
  infoSoft: '#E1E8F2',

  // texto
  text: '#3A2E29', // café oscuro cálido (no negro)
  textMuted: '#8A7A72',
  textOnPrimary: '#FFFFFF',

  // líneas
  border: '#EADFD7',
  borderStrong: '#D9C8BC',
};

export const spacing = {
  xs: 4,
  sm: 8,
  md: 12,
  lg: 16,
  xl: 24,
  xxl: 32,
};

export const radius = {
  sm: 8,
  md: 12,
  lg: 18,
  pill: 999,
};

export const typography = {
  title: { fontSize: 26, fontWeight: '700' as const, color: colors.text },
  h2: { fontSize: 20, fontWeight: '700' as const, color: colors.text },
  h3: { fontSize: 16, fontWeight: '600' as const, color: colors.text },
  body: { fontSize: 15, fontWeight: '400' as const, color: colors.text },
  muted: { fontSize: 13, fontWeight: '400' as const, color: colors.textMuted },
  label: { fontSize: 13, fontWeight: '600' as const, color: colors.textMuted },
};
