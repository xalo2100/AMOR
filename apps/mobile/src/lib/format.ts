// Formato es-CL: moneda CLP (sin decimales) y fechas en America/Santiago.
import { format } from 'date-fns';
import { es } from 'date-fns/locale';
import { formatInTimeZone } from 'date-fns-tz';

export const TIMEZONE = 'America/Santiago';

const clp = new Intl.NumberFormat('es-CL', {
  style: 'currency',
  currency: 'CLP',
  maximumFractionDigits: 0,
});

/** 12500 -> "$12.500" */
export function formatCLP(amount: number | null | undefined): string {
  if (amount == null) return '—';
  return clp.format(amount);
}

/** Fecha corta en hora de Chile: "28 nov 2026" */
export function formatDate(date: string | Date): string {
  return formatInTimeZone(new Date(date), TIMEZONE, "d MMM yyyy", { locale: es });
}

/** Mes y año del período: "noviembre 2026" */
export function formatPeriod(date: string | Date): string {
  return formatInTimeZone(new Date(date), TIMEZONE, 'MMMM yyyy', { locale: es });
}

/** Fecha+hora local: "28 nov, 09:00" */
export function formatDateTime(date: string | Date): string {
  return formatInTimeZone(new Date(date), TIMEZONE, "d MMM, HH:mm", {
    locale: es,
  });
}

export function capitalize(s: string): string {
  return s.charAt(0).toUpperCase() + s.slice(1);
}

/** Etiqueta neutral de estado de pago — NUNCA "deudor". */
export function paymentStatusLabel(status: string): string {
  switch (status) {
    case 'pending':
      return 'Pago pendiente';
    case 'reported':
      return 'Registrado, por confirmar';
    case 'confirmed':
      return 'Confirmado';
    case 'disputed':
      return 'En revisión';
    default:
      return status;
  }
}

export { format, es };
