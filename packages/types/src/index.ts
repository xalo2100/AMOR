// Tipos de dominio compartidos entre app y edge functions.
// Los tipos generados por Supabase van en ./database.types.ts
// (ejecutar `npm run db:types` desde la raíz).

export type MemberRole = 'progenitor_a' | 'progenitor_b' | 'tercero_autorizado';
export type InviteStatus = 'pending' | 'active' | 'guest';
export type RelationshipMode =
  | 'colaborativo'
  | 'estructurado'
  | 'protegido'
  | 'individual';
export type AgreementStatus = 'draft' | 'active' | 'superseded';
// 'pending' se muestra como "pago pendiente" — nunca "deudor".
export type PaymentStatus = 'pending' | 'reported' | 'confirmed' | 'disputed';
export type ExpenseCategory = 'salud' | 'colegio' | 'actividades' | 'otro';
export type ExpenseStatus = 'proposed' | 'approved' | 'disputed' | 'settled';
export type VisitType = 'recurring' | 'vacation' | 'special' | 'change_request';
export type VisitStatus =
  | 'scheduled'
  | 'confirmed'
  | 'requested'
  | 'rejected'
  | 'completed';
export type DocumentKind = 'receipt' | 'school' | 'health' | 'legal' | 'other';

export interface Family {
  id: string;
  name: string;
  country_code: string;
  currency: string;
  timezone: string;
  relationship_mode: RelationshipMode;
  created_by: string;
  created_at: string;
  updated_at: string;
}

export interface Member {
  id: string;
  family_id: string;
  user_id: string | null;
  role: MemberRole;
  display_name: string;
  phone: string | null;
  invite_status: InviteStatus;
  created_at: string;
  updated_at: string;
}

export interface SupportPayment {
  id: string;
  family_id: string;
  agreement_id: string | null;
  period: string;
  expected_amount: number;
  due_day: number;
  paid_amount: number | null;
  status: PaymentStatus;
  payer_member_id: string | null;
  receipt_document_id: string | null;
  reported_by: string | null;
  confirmed_by: string | null;
  dispute_reason: string | null;
  paid_at: string | null;
  created_at: string;
  updated_at: string;
}

export interface Agreement {
  id: string;
  family_id: string;
  status: AgreementStatus;
  terms: AgreementTerms;
  effective_from: string;
  created_by: string;
  created_at: string;
  updated_at: string;
}

export interface AgreementTerms {
  support?: {
    amount: number;
    due_day: number;
    payer_member_id?: string;
    reajuste?: string;
  };
  expense_split?: Partial<
    Record<ExpenseCategory, { a: number; b: number }>
  >;
  visits?: Record<string, unknown>;
}

export const REMINDER_OFFSETS_DAYS = [-5, 0, 1, 3, 7, 15] as const;
