// Informe PDF de evidencia (pensión) para mediación/tribunal.
// Se genera en el dispositivo: los datos NO se envían a ningún servidor.
// En nativo usa expo-print + compartir; en web abre una ventana imprimible.
import { Platform } from 'react-native';
import * as Print from 'expo-print';
import * as Sharing from 'expo-sharing';
import type { Family, SupportPayment } from '@amor/types';
import { formatCLP, formatDate, formatPeriod, paymentStatusLabel } from '@/lib/format';

function esc(s: unknown): string {
  return String(s ?? '').replace(/[&<>]/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;' }[c] as string));
}

export function buildReportHtml(family: Family, payments: SupportPayment[]): string {
  const total = payments.length;
  const confirmados = payments.filter((p) => p.status === 'confirmed').length;
  const cumplimiento = total ? Math.round((confirmados / total) * 100) : 0;

  const rows = payments
    .map(
      (p) => `<tr>
        <td>${esc(formatPeriod(p.period))}</td>
        <td style="text-align:right">${esc(formatCLP(p.expected_amount))}</td>
        <td style="text-align:right">${esc(p.paid_amount != null ? formatCLP(p.paid_amount) : '—')}</td>
        <td>${esc(paymentStatusLabel(p.status))}</td>
        <td>${esc(p.paid_at ? formatDate(p.paid_at) : '—')}</td>
      </tr>`,
    )
    .join('');

  return `<!DOCTYPE html><html lang="es"><head><meta charset="utf-8"/>
  <style>
    body{font-family:-apple-system,Segoe UI,Roboto,sans-serif;color:#3A2E29;padding:32px;}
    h1{font-size:22px;margin:0;}
    .muted{color:#8A7A72;font-size:12px;}
    .kpi{font-size:34px;font-weight:700;color:#3F8E7E;margin:8px 0;}
    table{width:100%;border-collapse:collapse;margin-top:16px;font-size:13px;}
    th,td{border-bottom:1px solid #EADFD7;padding:8px;text-align:left;}
    th{color:#8A7A72;font-weight:600;}
    .foot{margin-top:28px;font-size:11px;color:#8A7A72;}
  </style></head><body>
    <h1>AMOR — Informe de pensión de alimentos</h1>
    <div class="muted">Caso: ${esc(family.name)} · Generado: ${esc(formatDate(new Date()))} · ${esc(family.timezone)}</div>
    <div class="kpi">${cumplimiento}% de cumplimiento</div>
    <div class="muted">${confirmados} de ${total} períodos confirmados.</div>
    <table>
      <thead><tr><th>Período</th><th style="text-align:right">Acordado</th><th style="text-align:right">Registrado</th><th>Estado</th><th>Fecha pago</th></tr></thead>
      <tbody>${rows || '<tr><td colspan="5">Sin registros.</td></tr>'}</tbody>
    </table>
    <p class="foot">Documento generado por AMOR a partir de los registros ingresados por las partes.
    Referencia: Ley 14.908. No constituye asesoría legal; su validez probatoria debe ser evaluada por un profesional.</p>
  </body></html>`;
}

export async function exportSupportReport(family: Family, payments: SupportPayment[]): Promise<void> {
  const html = buildReportHtml(family, payments);

  if (Platform.OS === 'web') {
    const w = window.open('', '_blank');
    if (!w) throw new Error('Habilita las ventanas emergentes para ver el informe.');
    w.document.write(html);
    w.document.close();
    w.focus();
    setTimeout(() => w.print(), 400);
    return;
  }

  const { uri } = await Print.printToFileAsync({ html });
  if (await Sharing.isAvailableAsync()) {
    await Sharing.shareAsync(uri, { mimeType: 'application/pdf', dialogTitle: 'Informe de pensión' });
  }
}
