// Sistema de diseño "Serene Co-Parenting": verde salvia + terracota, base
// marfil/arena, Plus Jakarta Sans, formas muy redondeadas y sombras cálidas.
// De-escalatorio: sin rojos punitivos; estados en menta y ámbar suave.

export const fonts = {
  regular: 'PlusJakartaSans_400Regular',
  medium: 'PlusJakartaSans_500Medium',
  semibold: 'PlusJakartaSans_600SemiBold',
  bold: 'PlusJakartaSans_700Bold',
};

export const colors = {
  // fondos
  bg: '#F9F8F5', // marfil base
  surface: '#FFFFFF', // blanco cálido
  surfaceAlt: '#F2EFE9', // arena cálida

  // marca
  primary: '#4E7D6B', // salvia
  primaryDark: '#356453',
  primarySoft: '#EAF2EE', // wash salvia

  // secundario (terracota) — destacados y temas del niño
  secondary: '#E07A5F',
  secondarySoft: '#FDF4F1',
  secondaryText: '#B24E35',

  // apoyo (alias de salvia para compatibilidad)
  accent: '#4E7D6B',
  accentSoft: '#EAF2EE',

  // estados de-escalatorios
  success: '#2D7A54', // texto menta
  successSoft: '#E8F6EF',
  warning: '#9A721D', // texto ámbar
  warningSoft: '#FEF7E6',
  info: '#B24E35', // terracota (eventos del niño)
  infoSoft: '#FDF4F1',

  // texto
  text: '#2B303A', // pizarra cálida
  textMuted: '#6C757D', // grafito apagado
  textOnPrimary: '#FFFFFF',

  // líneas (trazos cálidos de baja opacidad)
  border: 'rgba(43,48,58,0.08)',
  borderStrong: 'rgba(43,48,58,0.14)',
};

export const spacing = {
  xs: 4,
  sm: 8,
  md: 16,
  lg: 24,
  xl: 32,
  xxl: 40,
};

export const radius = {
  sm: 12,
  md: 18,
  lg: 28, // tarjetas (rounded-3xl)
  pill: 9999,
};

// Sombra cálida ambiental (no negros fríos).
export const shadow = {
  shadowColor: '#2B303A',
  shadowOpacity: 0.06,
  shadowRadius: 18,
  shadowOffset: { width: 0, height: 8 },
  elevation: 2,
};

export const typography = {
  title: { fontFamily: fonts.bold, fontSize: 28, letterSpacing: -0.5, color: colors.text },
  h2: { fontFamily: fonts.semibold, fontSize: 20, color: colors.text },
  h3: { fontFamily: fonts.semibold, fontSize: 17, color: colors.text },
  body: { fontFamily: fonts.regular, fontSize: 16, lineHeight: 24, color: colors.text },
  muted: { fontFamily: fonts.regular, fontSize: 13, lineHeight: 19, color: colors.textMuted },
  label: { fontFamily: fonts.semibold, fontSize: 13, color: colors.textMuted },
};
