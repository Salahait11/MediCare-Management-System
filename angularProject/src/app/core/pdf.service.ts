import { Injectable } from '@angular/core';
import pdfMake from 'pdfmake/build/pdfmake';
import pdfFonts from 'pdfmake/build/vfs_fonts';

(pdfMake as any).vfs = (pdfFonts as any).pdfMake?.vfs || pdfFonts;

type Content = any;
type TDocumentDefinitions = any;

const PAL = {
  teal:       '#0D9488',
  tealDark:   '#0F7770',
  tealLight:  '#CCF0ED',
  tealBg:     '#F0FDFA',
  dark:       '#0F172A',
  darkAlt:    '#1E293B',
  muted:      '#64748B',
  mutedLight: '#94A3B8',
  lightGray:  '#E2E8F0',
  gray50:     '#F8FAFC',
  gray100:    '#F1F5F9',
  gray200:    '#E2E8F0',
  white:      '#FFFFFF',
  red:        '#B91C1C',
  redBg:      '#FEE2E2',
  redLight:   '#FECACA',
  green:      '#047857',
  greenBg:    '#D1FAE5',
  amber:      '#B45309',
  amberBg:    '#FEF3C7',
  blue:       '#1E40AF',
  blueBg:     '#DBEAFE',
  blueLight:  '#BFDBFE',
  navy:       '#0F172A',
  paper:      '#FAFAF9',
  cream:      '#FFFBEB',
  borderSoft: '#E5E7EB',
};

/* ── Interfaces ─────────────────────────────────────────────────── */
export interface PdfInvoiceHeader {
  clinicName: string;
  invoiceLabel: string;
  invoiceNumber: string | number;
  invoiceDate: string;
  status?: string;
  description?: string;
  amountHt?: number;
  tvaRate?: number;
  amountTva?: number;
  amountTtc?: number;
  clientIce?: string;
  clientIf?: string;
}

export interface PdfInvoicePatient {
  name: string;
  phone?: string;
  email?: string;
  address?: string;
}

export interface PdfInvoiceItem {
  index: number;
  name: string;
  detail1?: string;
  detail2?: string;
  price: string;
}

export interface PdfInvoiceTotals {
  label: string;
  value: string;
  isPaid?: boolean;
  isDue?: boolean;
}

export interface PdfInvoiceFooter {
  thanks?: string;
  note?: string;
}

export interface PdfDocSection {
  heading: string;
  rows: { label: string; value: string }[];
  table?: { columns: string[]; data: string[][] };
}

@Injectable({ providedIn: 'root' })
export class PdfService {

  get colors() { return PAL; }

  /* ════════════════════════════════════════════════════════════════
     1. INVOICE PDF  —  Professional billing document
     ════════════════════════════════════════════════════════════════ */
  generateInvoicePdf(config: {
    header: PdfInvoiceHeader;
    patient: PdfInvoicePatient;
    items: PdfInvoiceItem[];
    itemHeaders: { num: string; name: string; detail1: string; detail2: string; price: string };
    totals: PdfInvoiceTotals[];
    footer?: PdfInvoiceFooter;
    filename: string;
  }): void {
    const h = config.header;
    const p = config.patient;
    const content: Content[] = [];

    /* ── Full-width teal header ────────────────────────────────── */
    content.push({
      table: {
        widths: ['*'],
        heights: [90],
        body: [[{
          stack: [{
            columns: [
              {
                width: '*',
                stack: [
                  { text: 'CLINIQUE ATLAS SANTÉ', fontSize: 14, bold: true, color: PAL.white, margin: [0, 0, 0, 3] },
                  { text: 'Cabinet Médical & Pharmacie', fontSize: 8, color: PAL.tealLight, margin: [0, 0, 0, 1] },
                  { text: 'Boulevard Mohammed V, Casablanca — Tél: +212 522-000-001', fontSize: 7, color: PAL.tealLight },
                  { text: 'ICE: 002345678000012 | IF: 12345678 | RC: 12345 | CNSS: 9876543', fontSize: 6, color: PAL.tealLight, margin: [0, 3, 0, 0] },
                ],
              },
              {
                width: 190,
                stack: [
                  { text: 'FACTURE', fontSize: 24, bold: true, color: PAL.white, alignment: 'right', margin: [0, 0, 0, 2] },
                  { text: `N° ${h.invoiceNumber}`, fontSize: 12, bold: true, color: PAL.tealLight, alignment: 'right', margin: [0, 0, 0, 4] },
                  { text: `Date : ${h.invoiceDate}`, fontSize: 8, color: PAL.tealLight, alignment: 'right', margin: [0, 0, 0, 0] },
                ],
              },
            ],
          }],
        }]],
      },
      layout: {
        hLineWidth: () => 0, vLineWidth: () => 0,
        fillColor: () => PAL.teal,
        paddingLeft: () => 20, paddingRight: () => 20,
        paddingTop: () => 14, paddingBottom: () => 14,
      },
      margin: [0, 0, 0, 16],
    } as any);

    /* ── Status + Ref strip ─────────────────────────────────────── */
    content.push({
      columns: [
        {
          width: '*',
          stack: [
            { text: [
              { text: 'Référence :  ', fontSize: 8, color: PAL.muted },
              { text: String(h.invoiceNumber), fontSize: 9, bold: true, color: PAL.dark },
            ]},
            ...(h.description ? [{ text: [
              { text: 'Objet :  ', fontSize: 8, color: PAL.muted },
              { text: h.description, fontSize: 8, color: PAL.dark },
            ], margin: [0, 2, 0, 0] }] : []),
          ],
        },
        h.status ? {
          width: 'auto',
          table: {
            widths: ['auto'], heights: [24],
            body: [[{ text: h.status.toUpperCase(), fontSize: 8, bold: true, alignment: 'center', color: this.statusFg(h.status) }]],
          },
          layout: {
            hLineWidth: () => 0, vLineWidth: () => 0,
            fillColor: () => this.statusBg(h.status),
            paddingLeft: () => 12, paddingRight: () => 12,
            paddingTop: () => 5, paddingBottom: () => 5,
          },
        } as any : { width: '*', text: '' },
      ],
      margin: [0, 0, 0, 16],
    } as any);

    /* ── Two-column: Patient info + Fiscal info ─────────────────── */
    const patientCol: Content[] = [
      { text: 'FACTURER À', fontSize: 7, bold: true, color: PAL.teal, margin: [0, 0, 0, 4] },
      { text: p.name, fontSize: 10, bold: true, color: PAL.dark, margin: [0, 0, 0, 3] },
    ];
    if (p.phone) patientCol.push({ text: `Tél : ${p.phone}`, fontSize: 8, color: PAL.muted, margin: [0, 0, 0, 2] });
    if (p.email) patientCol.push({ text: `Email : ${p.email}`, fontSize: 8, color: PAL.muted, margin: [0, 0, 0, 2] });
    if (p.address) patientCol.push({ text: p.address, fontSize: 8, color: PAL.muted });

    const fiscalCol: Content[] = [
      { text: 'INFORMATIONS FISCALES', fontSize: 7, bold: true, color: PAL.teal, margin: [0, 0, 0, 4] },
      { text: [
        { text: 'Devise :  ', fontSize: 8, color: PAL.muted },
        { text: 'MAD (Dirham Marocain)', fontSize: 8, bold: true, color: PAL.dark },
      ], margin: [0, 0, 0, 3] },
    ];
    if (h.clientIce) fiscalCol.push({ text: [
      { text: 'ICE Client :  ', fontSize: 8, color: PAL.muted },
      { text: h.clientIce, fontSize: 8, bold: true, color: PAL.dark },
    ], margin: [0, 0, 0, 2] });
    if (h.clientIf) fiscalCol.push({ text: [
      { text: 'IF Client :  ', fontSize: 8, color: PAL.muted },
      { text: h.clientIf, fontSize: 8, bold: true, color: PAL.dark },
    ], margin: [0, 0, 0, 2] });
    if (h.tvaRate != null) fiscalCol.push({ text: [
      { text: 'TVA :  ', fontSize: 8, color: PAL.muted },
      { text: `${h.tvaRate}%`, fontSize: 8, bold: true, color: PAL.dark },
    ], margin: [0, 0, 0, 2] });

    content.push({
      columns: [
        {
          width: '*',
          stack: patientCol,
          margin: [14, 10, 14, 10],
          style: 'infoCard',
        },
        {
          width: '*',
          stack: fiscalCol,
          margin: [14, 10, 14, 10],
          style: 'infoCard',
        },
      ],
      margin: [0, 0, 0, 16],
    } as any);

    /* ── Items table ───────────────────────────────────────────── */
    if (config.items.length > 0) {
      const hh = config.itemHeaders;
      const tableHeader: Content[] = [
        { text: hh.num, fontSize: 7, bold: true, color: PAL.white },
        { text: hh.name, fontSize: 7, bold: true, color: PAL.white },
        { text: hh.detail1, fontSize: 7, bold: true, color: PAL.white },
        { text: hh.detail2, fontSize: 7, bold: true, color: PAL.white },
        { text: hh.price, fontSize: 7, bold: true, color: PAL.white, alignment: 'right' },
      ];

      const tableBody: Content[][] = [tableHeader];
      config.items.forEach((item, i) => {
        const bg = i % 2 === 1 ? PAL.gray50 : PAL.white;
        tableBody.push([
          { text: String(item.index), fontSize: 8, color: PAL.muted, fillColor: bg },
          { text: item.name, fontSize: 8, bold: true, color: PAL.dark, fillColor: bg },
          { text: item.detail1 || '—', fontSize: 8, color: PAL.muted, fillColor: bg },
          { text: item.detail2 || '—', fontSize: 8, color: PAL.muted, fillColor: bg },
          { text: item.price, fontSize: 8, bold: true, color: PAL.teal, alignment: 'right', fillColor: bg },
        ]);
      });

      content.push({
        table: {
          widths: [30, '*', 110, 110, 80],
          headerRows: 1,
          body: tableBody,
        },
        layout: {
          hLineWidth: (i: number) => i === 0 || i === 1 ? 1.2 : 0.3,
          vLineWidth: () => 0,
          hLineColor: () => PAL.gray200,
          fillColor: (ri: number) => ri === 0 ? PAL.navy : undefined,
          paddingLeft: () => 10, paddingRight: () => 10,
          paddingTop: () => 6, paddingBottom: () => 6,
        },
        margin: [0, 0, 0, 16],
      } as any);
    } else {
      content.push({
        text: 'Aucun article détaillé',
        fontSize: 9, color: PAL.mutedLight, italics: true,
        alignment: 'center',
        margin: [0, 10, 0, 16],
      });
    }

    /* ── Fiscal breakdown + Totals side by side ────────────────── */
    const leftStack: Content[] = [];
    const rightStack: Content[] = [];

    if (h.amountHt != null || h.amountTva != null || h.amountTtc != null) {
      leftStack.push(
        { text: 'DÉCOMPOSITION FISCALE', fontSize: 7, bold: true, color: PAL.teal, margin: [0, 0, 0, 6] },
      );
      const fiscalRows: Content[][] = [];
      if (h.amountHt != null) {
        fiscalRows.push([
          { text: 'Montant HT', fontSize: 8, color: PAL.muted, border: [false, false, false, false] },
          { text: `${this.fmtNum(h.amountHt)} MAD`, fontSize: 8, bold: true, color: PAL.dark, alignment: 'right', border: [false, false, false, false] },
        ]);
      }
      if (h.tvaRate != null && h.amountTva != null) {
        fiscalRows.push([
          { text: `TVA (${h.tvaRate}%)`, fontSize: 8, color: PAL.muted, border: [false, false, false, false] },
          { text: `${this.fmtNum(h.amountTva)} MAD`, fontSize: 8, bold: true, color: PAL.dark, alignment: 'right', border: [false, false, false, false] },
        ]);
      }
      if (h.amountTtc != null) {
        fiscalRows.push([
          { text: 'Montant TTC', fontSize: 9, bold: true, color: PAL.navy, border: [false, false, false, false] },
          { text: `${this.fmtNum(h.amountTtc)} MAD`, fontSize: 9, bold: true, color: PAL.navy, alignment: 'right', border: [false, false, false, false] },
        ]);
      }
      leftStack.push({
        table: { widths: [120, 100], body: fiscalRows },
        layout: {
          hLineWidth: (i: number) => i === 0 ? 0.5 : 0.3, vLineWidth: () => 0,
          hLineColor: () => PAL.gray200,
          paddingLeft: () => 8, paddingRight: () => 8,
          paddingTop: () => 3, paddingBottom: () => 3,
        },
      } as any);
    }

    const totalsBody: Content[][] = [];
    config.totals.forEach((t, i) => {
      const isLast = t.isDue;
      const isFirst = i === 0;
      totalsBody.push([
        { text: t.label, fontSize: isLast ? 11 : 9, bold: isLast || t.isPaid || isFirst, color: isLast ? PAL.red : (t.isPaid ? PAL.tealDark : PAL.dark), border: [false, false, false, false] },
        { text: t.value, fontSize: isLast ? 12 : 9, bold: true, color: isLast ? PAL.red : (t.isPaid ? PAL.tealDark : PAL.dark), alignment: 'right', border: [false, false, false, false] },
      ]);
    });

    rightStack.push({
      table: { widths: ['*', 130], body: totalsBody },
      layout: {
        hLineWidth: (i: number) => i === 0 ? 0.5 : 0.3, vLineWidth: () => 0,
        hLineColor: () => PAL.gray200,
        fillColor: (ri: number) => {
          const t = config.totals[ri];
          if (t?.isDue) return PAL.redBg;
          if (ri % 2 === 1) return PAL.gray50;
          return undefined;
        },
        paddingLeft: () => 8, paddingRight: () => 8,
        paddingTop: () => 4, paddingBottom: () => 4,
      },
    } as any);

    content.push({
      columns: [
        { width: 240, stack: leftStack.length > 0 ? leftStack : [] },
        { width: '*', stack: rightStack },
      ],
      margin: [0, 0, 0, 16],
    } as any);

    /* ── Payment conditions ────────────────────────────────────── */
    const balance = config.totals.find(t => t.isDue);
    if (balance) {
      content.push({
        table: {
          widths: ['*'],
          body: [[{
            stack: [
              { text: 'CONDITIONS DE PAIEMENT', fontSize: 7, bold: true, color: PAL.red, margin: [0, 0, 0, 4] },
              { text: [
                { text: 'Montant dû :  ', fontSize: 9, color: PAL.dark },
                { text: balance.value, fontSize: 11, bold: true, color: PAL.red },
              ], margin: [0, 0, 0, 2] },
              { text: 'Paiement attendu par virement bancaire ou espèces à la réception.', fontSize: 7, color: PAL.muted },
            ],
          }]],
        },
        layout: {
          hLineWidth: () => 0, vLineWidth: () => 0,
          fillColor: () => PAL.redBg,
          paddingLeft: () => 14, paddingRight: () => 14,
          paddingTop: () => 8, paddingBottom: () => 8,
        },
        margin: [0, 0, 0, 16],
      } as any);
    }

    /* ── Footer ────────────────────────────────────────────────── */
    content.push({
      canvas: [{ type: 'line', x1: 0, y1: 0, x2: 515, y2: 0, lineWidth: 0.3, lineColor: PAL.gray200 }],
      margin: [0, 4, 0, 8],
    });
    if (config.footer?.thanks) {
      content.push({
        text: config.footer.thanks,
        fontSize: 10, bold: true, color: PAL.teal,
        alignment: 'center', margin: [0, 0, 0, 3],
      });
    }
    content.push({
      text: 'Clinique Atlas Santé — Paiement par virement : Banque Populaire, RIB: 011 780 0001 234567890123 45',
      fontSize: 6, color: PAL.mutedLight, alignment: 'center', margin: [0, 0, 0, 0],
    });

    /* ── Build document ────────────────────────────────────────── */
    const docDef: TDocumentDefinitions = {
      content,
      defaultStyle: { font: 'Roboto', fontSize: 9, color: PAL.dark },
      header: () => ({
        canvas: [{ type: 'rect', x: 0, y: 0, w: 595.28, h: 3, lineWidth: 0, color: PAL.teal, fillOpacity: 1 }],
      }),
      footer: (cp: number, pg: number) => ({
        columns: [
          { text: 'Clinique Atlas Santé — Facture générée automatiquement', margin: [40, 0, 0, 0], fontSize: 6, color: PAL.mutedLight },
          { text: `Page ${cp} / ${pg}`, alignment: 'right', margin: [0, 0, 40, 0], fontSize: 6, color: PAL.mutedLight },
        ],
      }),
      pageMargins: [40, 30, 40, 50],
    };

    (pdfMake as any).createPdf(docDef).download(`${config.filename}.pdf`);
  }

  /* ════════════════════════════════════════════════════════════════
     2. PRESCRIPTION PDF  —  Ordonnance médicale
     ════════════════════════════════════════════════════════════════ */
  generatePrescriptionPdf(config: {
    prescriptionId: string | number;
    date: string;
    doctorName: string;
    doctorSpeciality?: string;
    doctorLicense?: string;
    patientName: string;
    patientAge?: string;
    patientGender?: string;
    medicines: { name: string; strength?: string; form?: string; instructions?: string }[];
    notes?: string;
    tests?: { name: string; description?: string }[];
    filename: string;
  }): void {
    const content: Content[] = [];

    /* ── Letterhead ────────────────────────────────────────────── */
    content.push({
      columns: [
        {
          width: '*',
          stack: [
            { text: 'ORDONNANCE MÉDICALE', fontSize: 16, bold: true, color: PAL.navy, margin: [0, 0, 0, 2] },
            { text: 'Clinique Atlas Santé', fontSize: 10, color: PAL.tealDark, margin: [0, 0, 0, 1] },
            { text: 'Cabinet Médical', fontSize: 8, color: PAL.muted, italics: true },
          ],
        },
        {
          width: 160,
          alignment: 'right',
          stack: [
            { text: `Ordonnance N° ${config.prescriptionId}`, fontSize: 9, bold: true, color: PAL.navy, alignment: 'right' },
            { text: config.date, fontSize: 8, color: PAL.muted, alignment: 'right', margin: [0, 2, 0, 0] },
          ],
        },
      ],
      margin: [0, 0, 0, 16],
    });

    /* ── Divider ───────────────────────────────────────────────── */
    content.push({
      canvas: [{ type: 'line', x1: 0, y1: 0, x2: 515, y2: 0, lineWidth: 1.5, lineColor: PAL.teal }],
      margin: [0, 0, 0, 16],
    });

    /* ── Doctor + Patient info side by side ────────────────────── */
    const doctorBlock: Content[] = [
      { text: 'MÉDECIN PRESCRIPTEUR', fontSize: 7, bold: true, color: PAL.teal, margin: [0, 0, 0, 4] },
      { text: config.doctorName, fontSize: 10, bold: true, color: PAL.dark, margin: [0, 0, 0, 2] },
    ];
    if (config.doctorSpeciality) {
      doctorBlock.push({ text: config.doctorSpeciality, fontSize: 8, color: PAL.muted, margin: [0, 0, 0, 1] });
    }
    if (config.doctorLicense) {
      doctorBlock.push({ text: `N° RPPS : ${config.doctorLicense}`, fontSize: 7, color: PAL.mutedLight, margin: [0, 0, 0, 0] });
    }

    const patientBlock: Content[] = [
      { text: 'PATIENT', fontSize: 7, bold: true, color: PAL.teal, margin: [0, 0, 0, 4] },
      { text: config.patientName, fontSize: 10, bold: true, color: PAL.dark, margin: [0, 0, 0, 2] },
    ];
    if (config.patientAge || config.patientGender) {
      const parts = [config.patientAge, config.patientGender].filter(Boolean).join(' · ');
      patientBlock.push({ text: parts, fontSize: 8, color: PAL.muted });
    }

    content.push({
      columns: [
        { width: '*', stack: doctorBlock },
        { width: '*', stack: patientBlock },
      ],
      margin: [0, 0, 0, 20],
    });

    /* ── Divider ───────────────────────────────────────────────── */
    content.push({
      canvas: [{ type: 'line', x1: 0, y1: 0, x2: 515, y2: 0, lineWidth: 0.3, lineColor: PAL.gray200, lineDash: [3, 2] }],
      margin: [0, 0, 0, 16],
    });

    /* ── Medicines heading ─────────────────────────────────────── */
    content.push({
      table: {
        widths: [4, '*'],
        body: [[
          { text: '', fillColor: PAL.teal },
          { text: '  MÉDICAMENTS', fontSize: 10, bold: true, color: PAL.dark, margin: [6, 3, 0, 3] },
        ]],
      },
      layout: {
        hLineWidth: () => 0,
        vLineWidth: () => 0,
        paddingLeft: () => 0,
        paddingRight: () => 0,
        paddingTop: () => 0,
        paddingBottom: () => 0,
      },
      margin: [0, 0, 0, 10],
    } as any);

    /* ── Medicines table ───────────────────────────────────────── */
    const medHeader: Content[] = [
      { text: '#', fontSize: 7, bold: true, color: PAL.white },
      { text: 'DÉSIGNATION', fontSize: 7, bold: true, color: PAL.white },
      { text: 'DOSAGE / FORME', fontSize: 7, bold: true, color: PAL.white },
      { text: 'INSTRUCTIONS', fontSize: 7, bold: true, color: PAL.white },
    ];

    const medBody: Content[][] = [medHeader];
    config.medicines.forEach((m, i) => {
      const bg = i % 2 === 0 ? PAL.white : PAL.gray50;
      medBody.push([
        { text: String(i + 1), fontSize: 8, color: PAL.muted, alignment: 'center', fillColor: bg },
        { text: m.name, fontSize: 9, bold: true, color: PAL.dark, fillColor: bg },
        { text: [m.strength, m.form].filter(Boolean).join(' · ') || '—', fontSize: 8, color: PAL.muted, fillColor: bg },
        { text: m.instructions || '—', fontSize: 8, color: PAL.muted, fillColor: bg },
      ]);
    });

    content.push({
      table: {
        widths: [24, '*', 120, 160],
        headerRows: 1,
        body: medBody,
      },
      layout: {
        hLineWidth: (i: number) => i === 0 || i === 1 ? 1 : 0.3,
        vLineWidth: () => 0,
        hLineColor: () => PAL.gray200,
        fillColor: (ri: number) => ri === 0 ? PAL.navy : undefined,
        paddingLeft: () => 8,
        paddingRight: () => 8,
        paddingTop: () => 5,
        paddingBottom: () => 5,
      },
      margin: [0, 0, 0, 16],
    } as any);

    /* ── Tests (if any) ────────────────────────────────────────── */
    if (config.tests && config.tests.length > 0) {
      content.push({
        table: {
          widths: [4, '*'],
          body: [[
            { text: '', fillColor: PAL.blue },
            { text: '  EXAMENS RECOMMANDÉS', fontSize: 10, bold: true, color: PAL.dark, margin: [6, 3, 0, 3] },
          ]],
        },
        layout: {
          hLineWidth: () => 0,
          vLineWidth: () => 0,
          paddingLeft: () => 0,
          paddingRight: () => 0,
          paddingTop: () => 0,
          paddingBottom: () => 0,
        },
        margin: [0, 0, 0, 10],
      } as any);

      const testHeader: Content[] = [
        { text: '#', fontSize: 7, bold: true, color: PAL.white },
        { text: 'EXAMEN', fontSize: 7, bold: true, color: PAL.white },
        { text: 'DESCRIPTION', fontSize: 7, bold: true, color: PAL.white },
      ];
      const testBody: Content[][] = [testHeader];
      config.tests.forEach((t, i) => {
        const bg = i % 2 === 0 ? PAL.white : PAL.gray50;
        testBody.push([
          { text: String(i + 1), fontSize: 8, color: PAL.muted, alignment: 'center', fillColor: bg },
          { text: t.name, fontSize: 9, bold: true, color: PAL.dark, fillColor: bg },
          { text: t.description || '—', fontSize: 8, color: PAL.muted, fillColor: bg },
        ]);
      });

      content.push({
        table: {
          widths: [24, '*', 280],
          headerRows: 1,
          body: testBody,
        },
        layout: {
          hLineWidth: (i: number) => i === 0 || i === 1 ? 1 : 0.3,
          vLineWidth: () => 0,
          hLineColor: () => PAL.gray200,
          fillColor: (ri: number) => ri === 0 ? PAL.blue : undefined,
          paddingLeft: () => 8,
          paddingRight: () => 8,
          paddingTop: () => 5,
          paddingBottom: () => 5,
        },
        margin: [0, 0, 0, 16],
      } as any);
    }

    /* ── Notes ─────────────────────────────────────────────────── */
    if (config.notes) {
      content.push({
        table: {
          widths: [4, '*'],
          body: [[
            { text: '', fillColor: PAL.amber },
            { text: '  OBSERVATIONS', fontSize: 10, bold: true, color: PAL.dark, margin: [6, 3, 0, 3] },
          ]],
        },
        layout: {
          hLineWidth: () => 0,
          vLineWidth: () => 0,
          paddingLeft: () => 0,
          paddingRight: () => 0,
          paddingTop: () => 0,
          paddingBottom: () => 0,
        },
        margin: [0, 0, 0, 8],
      } as any);

      content.push({
        text: config.notes,
        fontSize: 9,
        color: PAL.dark,
        italics: true,
        margin: [14, 0, 0, 16],
      });
    }

    /* ── Signature ─────────────────────────────────────────────── */
    content.push({ text: '', margin: [0, 30, 0, 0] });
    content.push({
      columns: [
        { width: '*', text: '' },
        {
          width: 200,
          stack: [
            { canvas: [{ type: 'line', x1: 0, y1: 0, x2: 180, y2: 0, lineWidth: 0.8, lineColor: PAL.navy }], margin: [0, 0, 0, 4] },
            { text: config.doctorName, fontSize: 9, bold: true, color: PAL.navy, alignment: 'center', margin: [0, 0, 0, 1] },
            ...(config.doctorSpeciality ? [{ text: config.doctorSpeciality, fontSize: 7, color: PAL.muted, alignment: 'center', margin: [0, 0, 0, 0] }] : []),
            { text: config.date, fontSize: 7, color: PAL.mutedLight, alignment: 'center', margin: [0, 4, 0, 0] },
          ],
        },
      ],
    });

    /* ── Build document ────────────────────────────────────────── */
    const docDef: TDocumentDefinitions = {
      content,
      defaultStyle: { font: 'Roboto', fontSize: 9, color: PAL.dark },
      header: () => ({
        canvas: [
          { type: 'rect', x: 0, y: 0, w: 595.28, h: 3, lineWidth: 0, color: PAL.navy, fillOpacity: 1 },
        ],
      }),
      footer: (cp: number, pg: number) => ({
        columns: [
          { text: 'MediCare — Clinique Atlas Santé', margin: [40, 0, 0, 0], fontSize: 7, color: PAL.mutedLight },
          { text: `${cp} / ${pg}`, alignment: 'right', margin: [0, 0, 40, 0], fontSize: 7, color: PAL.mutedLight },
        ],
      }),
      pageMargins: [40, 30, 40, 50],
    };

    (pdfMake as any).createPdf(docDef).download(`${config.filename}.pdf`);
  }

  /* ════════════════════════════════════════════════════════════════
     3. REPORT PDF  —  Rapport d'analyse
     ════════════════════════════════════════════════════════════════ */
  generateReportPdf(config: {
    reportId: string | number;
    reportName: string;
    date: string;
    sampleId?: string;
    patientName: string;
    patientAge?: string;
    patientGender?: string;
    testName: string;
    testDescription?: string;
    result: string;
    interpretation?: string;
    description?: string;
    filename: string;
  }): void {
    const content: Content[] = [];

    /* ── Letterhead ────────────────────────────────────────────── */
    content.push({
      columns: [
        {
          width: '*',
          stack: [
            { text: 'RAPPORT D\'ANALYSE', fontSize: 16, bold: true, color: PAL.navy, margin: [0, 0, 0, 2] },
            { text: 'Clinique Atlas Santé — Laboratoire', fontSize: 10, color: PAL.tealDark, margin: [0, 0, 0, 1] },
            { text: 'Service de Biologie Médicale', fontSize: 8, color: PAL.muted, italics: true },
          ],
        },
        {
          width: 160,
          alignment: 'right',
          stack: [
            { text: `Rapport N° ${config.reportId}`, fontSize: 9, bold: true, color: PAL.navy, alignment: 'right' },
            { text: config.date, fontSize: 8, color: PAL.muted, alignment: 'right', margin: [0, 2, 0, 0] },
            ...(config.sampleId ? [{ text: `Échantillon : ${config.sampleId}`, fontSize: 7, color: PAL.mutedLight, alignment: 'right', margin: [0, 2, 0, 0] }] : []),
          ],
        },
      ],
      margin: [0, 0, 0, 16],
    });

    /* ── Divider ───────────────────────────────────────────────── */
    content.push({
      canvas: [{ type: 'line', x1: 0, y1: 0, x2: 515, y2: 0, lineWidth: 1.5, lineColor: PAL.teal }],
      margin: [0, 0, 0, 16],
    });

    /* ── Patient info + Test info side by side ─────────────────── */
    const patientBlock: Content[] = [
      { text: 'PATIENT', fontSize: 7, bold: true, color: PAL.teal, margin: [0, 0, 0, 4] },
      { text: config.patientName, fontSize: 10, bold: true, color: PAL.dark, margin: [0, 0, 0, 2] },
    ];
    if (config.patientAge || config.patientGender) {
      const parts = [config.patientAge, config.patientGender].filter(Boolean).join(' · ');
      patientBlock.push({ text: parts, fontSize: 8, color: PAL.muted });
    }

    const testBlock: Content[] = [
      { text: 'EXAMEN', fontSize: 7, bold: true, color: PAL.teal, margin: [0, 0, 0, 4] },
      { text: config.testName, fontSize: 10, bold: true, color: PAL.dark, margin: [0, 0, 0, 2] },
    ];
    if (config.testDescription) {
      testBlock.push({ text: config.testDescription, fontSize: 8, color: PAL.muted });
    }

    content.push({
      columns: [
        { width: '*', stack: patientBlock },
        { width: '*', stack: testBlock },
      ],
      margin: [0, 0, 0, 20],
    });

    /* ── Divider ───────────────────────────────────────────────── */
    content.push({
      canvas: [{ type: 'line', x1: 0, y1: 0, x2: 515, y2: 0, lineWidth: 0.3, lineColor: PAL.gray200, lineDash: [3, 2] }],
      margin: [0, 0, 0, 16],
    });

    /* ── Results heading ───────────────────────────────────────── */
    content.push({
      table: {
        widths: [4, '*'],
        body: [[
          { text: '', fillColor: PAL.green },
          { text: '  RÉSULTATS', fontSize: 10, bold: true, color: PAL.dark, margin: [6, 3, 0, 3] },
        ]],
      },
      layout: {
        hLineWidth: () => 0,
        vLineWidth: () => 0,
        paddingLeft: () => 0,
        paddingRight: () => 0,
        paddingTop: () => 0,
        paddingBottom: () => 0,
      },
      margin: [0, 0, 0, 10],
    } as any);

    /* ── Result block ──────────────────────────────────────────── */
    content.push({
      table: {
        widths: ['*'],
        body: [[{
          text: config.result || '—',
          fontSize: 11,
          bold: true,
          color: PAL.dark,
        }]],
      },
      layout: {
        hLineWidth: () => 0,
        vLineWidth: () => 0,
        fillColor: () => PAL.greenBg,
        paddingLeft: () => 14,
        paddingRight: () => 14,
        paddingTop: () => 10,
        paddingBottom: () => 10,
      },
      margin: [0, 0, 0, 16],
    } as any);

    /* ── Interpretation (if any) ───────────────────────────────── */
    if (config.interpretation) {
      content.push({
        table: {
          widths: [4, '*'],
          body: [[
            { text: '', fillColor: PAL.blue },
            { text: '  INTERPRÉTATION', fontSize: 10, bold: true, color: PAL.dark, margin: [6, 3, 0, 3] },
          ]],
        },
        layout: {
          hLineWidth: () => 0,
          vLineWidth: () => 0,
          paddingLeft: () => 0,
          paddingRight: () => 0,
          paddingTop: () => 0,
          paddingBottom: () => 0,
        },
        margin: [0, 0, 0, 8],
      } as any);

      content.push({
        text: config.interpretation,
        fontSize: 9,
        color: PAL.dark,
        margin: [14, 0, 0, 16],
      });
    }

    /* ── Description (if any) ──────────────────────────────────── */
    if (config.description) {
      content.push({
        table: {
          widths: [4, '*'],
          body: [[
            { text: '', fillColor: PAL.amber },
            { text: '  DÉTAILS', fontSize: 10, bold: true, color: PAL.dark, margin: [6, 3, 0, 3] },
          ]],
        },
        layout: {
          hLineWidth: () => 0,
          vLineWidth: () => 0,
          paddingLeft: () => 0,
          paddingRight: () => 0,
          paddingTop: () => 0,
          paddingBottom: () => 0,
        },
        margin: [0, 0, 0, 8],
      } as any);

      content.push({
        text: config.description,
        fontSize: 9,
        color: PAL.muted,
        italics: true,
        margin: [14, 0, 0, 16],
      });
    }

    /* ── Signature ─────────────────────────────────────────────── */
    content.push({ text: '', margin: [0, 30, 0, 0] });
    content.push({
      columns: [
        { width: '*', text: '' },
        {
          width: 200,
          stack: [
            { canvas: [{ type: 'line', x1: 0, y1: 0, x2: 180, y2: 0, lineWidth: 0.8, lineColor: PAL.navy }], margin: [0, 0, 0, 4] },
            { text: 'Technicien de Laboratoire', fontSize: 9, bold: true, color: PAL.navy, alignment: 'center', margin: [0, 0, 0, 1] },
            { text: 'Clinique Atlas Santé', fontSize: 7, color: PAL.muted, alignment: 'center', margin: [0, 0, 0, 0] },
            { text: config.date, fontSize: 7, color: PAL.mutedLight, alignment: 'center', margin: [0, 4, 0, 0] },
          ],
        },
      ],
    });

    /* ── Build document ────────────────────────────────────────── */
    const docDef: TDocumentDefinitions = {
      content,
      defaultStyle: { font: 'Roboto', fontSize: 9, color: PAL.dark },
      header: () => ({
        canvas: [
          { type: 'rect', x: 0, y: 0, w: 595.28, h: 3, lineWidth: 0, color: PAL.green, fillOpacity: 1 },
        ],
      }),
      footer: (cp: number, pg: number) => ({
        columns: [
          { text: 'MediCare — Clinique Atlas Santé — Laboratoire', margin: [40, 0, 0, 0], fontSize: 7, color: PAL.mutedLight },
          { text: `${cp} / ${pg}`, alignment: 'right', margin: [0, 0, 40, 0], fontSize: 7, color: PAL.mutedLight },
        ],
      }),
      pageMargins: [40, 30, 40, 50],
    };

    (pdfMake as any).createPdf(docDef).download(`${config.filename}.pdf`);
  }

  /* ════════════════════════════════════════════════════════════════
     4. DOCUMENT PDF  —  Generic (kept for backwards compat)
     ════════════════════════════════════════════════════════════════ */
  generateDocumentPdf(config: {
    title: string;
    subtitle?: string;
    sections: PdfDocSection[];
    filename: string;
  }): void {
    const content: Content[] = [];

    content.push({
      columns: [
        {
          width: '*',
          stack: [
            { text: config.title, style: 'docTitle' },
            ...(config.subtitle ? [{ text: config.subtitle, style: 'docSubtitle' }] : []),
          ],
        },
        {
          width: 140,
          alignment: 'right',
          stack: [
            { text: 'MediCare', style: 'brandSmall' },
            { text: 'Clinique Atlas Santé', style: 'brandSubSmall' },
          ],
        },
      ],
      margin: [0, 0, 0, 16],
    });

    config.sections.forEach(section => {
      content.push({
        table: {
          widths: [4, '*'],
          body: [[
            { text: '', fillColor: PAL.teal },
            { text: section.heading.toUpperCase(), style: 'sectionHeading', margin: [8, 2, 0, 2] },
          ]],
        },
        layout: {
          hLineWidth: () => 0,
          vLineWidth: () => 0,
          paddingLeft: () => 0,
          paddingRight: () => 0,
          paddingTop: () => 0,
          paddingBottom: () => 0,
        },
        margin: [0, 0, 0, 6],
      } as any);

      if (section.table) {
        const tableHeader = section.table.columns.map(col => ({
          text: col,
          style: 'miniTableHeader' as const,
        }));
        const tableBody: Content[][] = [tableHeader];
        section.table.data.forEach((row, ri) => {
          const bg = ri % 2 === 1 ? PAL.gray50 : undefined;
          tableBody.push(row.map(cell => ({
            text: cell || '—',
            style: 'miniTableCell' as const,
            fillColor: bg,
          })));
        });
        content.push({
          table: {
            widths: section.table.columns.map(() => '*'),
            body: tableBody,
          },
          layout: {
            hLineWidth: (i: number) => i === 0 || i === 1 ? 1 : 0.3,
            vLineWidth: () => 0,
            hLineColor: () => PAL.gray200,
            fillColor: (ri: number) => ri === 0 ? PAL.tealDark : (ri % 2 === 0 ? undefined : PAL.gray50),
            paddingLeft: () => 8,
            paddingRight: () => 8,
            paddingTop: () => 5,
            paddingBottom: () => 5,
          },
          margin: [0, 0, 0, 12],
        } as any);
      } else {
        const rows: Content[][] = [];
        section.rows.forEach(row => {
          rows.push([
            { text: row.label, fontSize: 8, color: PAL.muted, border: [false, false, false, true] },
            { text: row.value || '—', fontSize: 9, bold: true, color: PAL.dark, border: [false, false, false, true] },
          ]);
        });
        content.push({
          table: {
            widths: [140, '*'],
            body: rows,
          },
          layout: {
            hLineWidth: (i: number) => i === 0 ? 0.5 : 0.3,
            vLineWidth: () => 0,
            hLineColor: () => PAL.gray200,
            fillColor: () => PAL.gray50,
            paddingLeft: () => 10,
            paddingRight: () => 10,
            paddingTop: () => 5,
            paddingBottom: () => 5,
          },
          margin: [8, 0, 0, 12],
        } as any);
      }
    });

    content.push({ text: '', margin: [0, 20, 0, 0] });
    content.push({
      columns: [
        { width: '*', text: '' },
        {
          width: 200,
          stack: [
            { canvas: [{ type: 'line', x1: 0, y1: 0, x2: 180, y2: 0, lineWidth: 0.8, lineColor: PAL.muted }], margin: [0, 0, 0, 4] },
            { text: 'Authorized Signature', alignment: 'center', fontSize: 8, color: PAL.muted },
            { text: this.todayStr(), alignment: 'center', fontSize: 8, color: PAL.mutedLight },
          ],
        },
      ],
      margin: [0, 0, 0, 8],
    });

    const docDef: TDocumentDefinitions = {
      content,
      defaultStyle: { font: 'Roboto', fontSize: 9, color: PAL.dark },
      header: () => ({
        canvas: [{ type: 'rect', x: 0, y: 0, w: 595.28, h: 4, lineWidth: 0, color: PAL.teal, fillOpacity: 1 }],
      }),
      footer: (cp: number, pg: number) => ({
        columns: [
          { text: 'MediCare — Clinique Atlas Santé', margin: [40, 0, 0, 0], fontSize: 7, color: PAL.mutedLight },
          { text: `${cp} / ${pg}`, alignment: 'right', margin: [0, 0, 40, 0], fontSize: 7, color: PAL.mutedLight },
        ],
      }),
      pageMargins: [40, 40, 40, 50],
    };

    (pdfMake as any).createPdf(docDef).download(`${config.filename}.pdf`);
  }

  /* ════════════════════════════════════════════════════════════════
     5. ELEMENT CAPTURE PDF  —  DOM snapshot fallback
     ════════════════════════════════════════════════════════════════ */
  generatePdfFromElement(elementId: string, filename: string, options?: { scale?: number }): void {
    import('html2canvas').then(({ default: html2canvas }) => {
      const el = document.getElementById(elementId);
      if (!el) return;

      html2canvas(el, {
        scale: options?.scale || 3,
        useCORS: true,
        allowTaint: true,
        backgroundColor: '#ffffff',
        logging: false,
      }).then(canvas => {
        const imgData = canvas.toDataURL('image/png', 0.95);

        const docDef: TDocumentDefinitions = {
          content: [{
            image: imgData,
            width: 515,
            fit: [515, 800],
          }],
          pageMargins: [16, 16, 16, 16],
          header: () => ({
            canvas: [{ type: 'rect', x: 0, y: 0, w: 595.28, h: 3, lineWidth: 0, color: PAL.teal, fillOpacity: 1 }],
          }),
          footer: (cp: number, pg: number) => ({
            columns: [
              { text: 'MediCare', margin: [40, 0, 0, 0], fontSize: 7, color: PAL.mutedLight },
              { text: `${cp} / ${pg}`, alignment: 'right', margin: [0, 0, 40, 0], fontSize: 7, color: PAL.mutedLight },
            ],
          }),
        };

        (pdfMake as any).createPdf(docDef).download(`${filename}.pdf`);
      });
    });
  }

  /* ═════════════════════════════════════════════════════════════════
     PRIVATE — Styles & Helpers
     ═════════════════════════════════════════════════════════════════ */

  private invoiceStyles(): Record<string, any> {
    return {
      docTitle:         { fontSize: 18, bold: true, color: PAL.dark },
      docSubtitle:      { fontSize: 9, color: PAL.muted, margin: [0, 4, 0, 0] },
      brandSmall:       { fontSize: 10, bold: true, color: PAL.teal, alignment: 'right' },
      brandSubSmall:    { fontSize: 7, color: PAL.muted, alignment: 'right', margin: [0, 2, 0, 0] },
      sectionHeading:   { fontSize: 10, bold: true, color: PAL.dark },
      miniTableHeader:  { fontSize: 7, bold: true, color: PAL.white },
      miniTableCell:    { fontSize: 8, color: PAL.dark },
      infoCard: {
        fillColor: PAL.gray50,
        hLineWidth: () => 0, vLineWidth: () => 0,
        hLineColor: () => PAL.gray200,
        paddingLeft: () => 14, paddingRight: () => 14,
        paddingTop: () => 10, paddingBottom: () => 10,
      },
      patientCard: {
        fillColor: PAL.gray50,
        hLineWidth: () => 0, vLineWidth: () => 0,
        hLineColor: () => PAL.gray200,
        paddingLeft: () => 14, paddingRight: () => 14,
        paddingTop: () => 12, paddingBottom: () => 12,
      },
    };
  }

  private fmtNum(n: number): string {
    return new Intl.NumberFormat('fr-MA', { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(n);
  }

  private statusFg(status?: string): string {
    const s = (status || '').toUpperCase();
    if (s === 'PAID' || s === 'DISPENSED' || s === 'RELEASED' || s === 'ISSUED') return PAL.green;
    if (s === 'PENDING' || s === 'ON_HOLD') return PAL.amber;
    if (s === 'REJECTED' || s === 'CANCELLED') return PAL.red;
    return PAL.muted;
  }

  private statusBg(status?: string): string {
    const s = (status || '').toUpperCase();
    if (s === 'PAID' || s === 'DISPENSED' || s === 'RELEASED' || s === 'ISSUED') return PAL.greenBg;
    if (s === 'PENDING' || s === 'ON_HOLD') return PAL.amberBg;
    if (s === 'REJECTED' || s === 'CANCELLED') return PAL.redBg;
    return PAL.gray100;
  }

  private todayStr(): string {
    return new Intl.DateTimeFormat('en-GB', { day: '2-digit', month: 'short', year: 'numeric' }).format(new Date());
  }
}
