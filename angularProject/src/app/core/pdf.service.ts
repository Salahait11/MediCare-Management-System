import { Injectable } from '@angular/core';
import { LanguageService } from './language.service';
import jspdf from 'jspdf';
import html2canvas from 'html2canvas';

export interface PdfInvoiceHeader {
  clinicName: string;
  invoiceLabel: string;
  invoiceNumber: string | number;
  invoiceDate: string;
  status?: string;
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

@Injectable({ providedIn: 'root' })
export class PdfService {

  constructor(private lang: LanguageService) {}

  /**
   * Generate a professional A4 PDF invoice from an element capture.
   * Uses html2canvas + jsPDF with a clean teal-themed design.
   */
  generatePdfFromElement(
    elementId: string,
    filename: string,
    options?: { scale?: number; quality?: number }
  ): void {
    const el = document.getElementById(elementId);
    if (!el) return;

    const scale = options?.scale || 2;

    html2canvas(el, {
      scale,
      useCORS: true,
      allowTaint: true,
      backgroundColor: '#ffffff',
      logging: false,
    }).then(canvas => {
      const imgData = canvas.toDataURL('image/png');
      const pdf = new jspdf('p', 'pt', 'a4');
      const pdfWidth = pdf.internal.pageSize.getWidth();
      const pdfHeight = pdf.internal.pageSize.getHeight();
      const margin = 20;
      const usableWidth = pdfWidth - 2 * margin;
      const imgHeight = (canvas.height * usableWidth) / canvas.width;

      if (imgHeight <= pdfHeight - 2 * margin) {
        pdf.addImage(imgData, 'PNG', margin, margin, usableWidth, imgHeight);
      } else {
        let yOffset = 0;
        const pageContentHeight = pdfHeight - 2 * margin;
        while (yOffset < imgHeight) {
          if (yOffset > 0) pdf.addPage();
          pdf.addImage(
            imgData, 'PNG',
            margin, margin - yOffset,
            usableWidth, imgHeight
          );
          yOffset += pageContentHeight;
        }
      }

      pdf.save(`${filename}.pdf`);
    });
  }

  /**
   * Generate a styled PDF invoice programmatically (no DOM capture needed).
   * Used for quick-inline PDF generation from data.
   */
  generateInvoicePdf(config: {
    header: PdfInvoiceHeader;
    patient: PdfInvoicePatient;
    items: PdfInvoiceItem[];
    itemHeaders: { num: string; name: string; detail1: string; detail2: string; price: string };
    totals: PdfInvoiceTotals[];
    footer?: PdfInvoiceFooter;
    filename: string;
  }): void {
    const pdf = new jspdf('p', 'pt', 'a4');
    const pw = pdf.internal.pageSize.getWidth();
    const margin = 40;
    let y = margin;

    const teal = [13, 148, 136] as const;
    const dark = [15, 23, 42] as const;
    const muted = [100, 116, 139] as const;
    const lightGray = [226, 232, 240] as const;
    const white = [255, 255, 255] as const;
    const red = [185, 28, 28] as const;

    // Header bar
    pdf.setFillColor(...teal);
    pdf.rect(0, 0, pw, 60, 'F');
    pdf.setTextColor(...white);
    pdf.setFontSize(18);
    pdf.setFont('helvetica', 'bold');
    pdf.text(config.header.clinicName, margin, 38);
    pdf.setFontSize(10);
    pdf.setFont('helvetica', 'normal');
    pdf.text(config.header.invoiceLabel, pw - margin - 100, 28);
    pdf.text(config.header.invoiceNumber.toString(), pw - margin - 100, 42);
    y = 80;

    // Invoice meta (right side)
    pdf.setTextColor(...dark);
    pdf.setFontSize(9);
    pdf.setFont('helvetica', 'normal');
    pdf.text(`${config.header.invoiceLabel} #:`, margin, y);
    pdf.setFont('helvetica', 'bold');
    pdf.text(String(config.header.invoiceNumber), margin + 80, y);
    y += 16;
    pdf.setFont('helvetica', 'normal');
    pdf.text(`Date: ${config.header.invoiceDate}`, margin, y);
    if (config.header.status) {
      y += 16;
      pdf.text(`Status: ${config.header.status}`, margin, y);
    }
    y += 24;

    // Patient section
    pdf.setFillColor(...[248, 250, 252]);
    pdf.roundedRect(margin, y, pw - 2 * margin, 70, 4, 4, 'F');
    pdf.setDrawColor(...lightGray);
    pdf.roundedRect(margin, y, pw - 2 * margin, 70, 4, 4, 'S');
    y += 16;
    pdf.setTextColor(...teal);
    pdf.setFontSize(10);
    pdf.setFont('helvetica', 'bold');
    pdf.text('PATIENT INFORMATION', margin + 12, y);
    y += 16;
    pdf.setTextColor(...dark);
    pdf.setFontSize(9);
    pdf.setFont('helvetica', 'normal');
    pdf.text(`Name: ${config.patient.name}`, margin + 12, y);
    if (config.patient.phone) {
      pdf.text(`Phone: ${config.patient.phone}`, margin + 260, y);
    }
    y += 14;
    if (config.patient.email) {
      pdf.text(`Email: ${config.patient.email}`, margin + 12, y);
    }
    if (config.patient.address) {
      y += 14;
      pdf.text(`Address: ${config.patient.address}`, margin + 12, y);
    }
    y += 24;

    // Items table header
    const colX = [margin, margin + 40, margin + 220, margin + 360, pw - margin - 60];
    pdf.setFillColor(...teal);
    pdf.rect(margin, y, pw - 2 * margin, 22, 'F');
    pdf.setTextColor(...white);
    pdf.setFontSize(8);
    pdf.setFont('helvetica', 'bold');
    const h = config.itemHeaders;
    pdf.text('#', colX[0] + 4, y + 15);
    pdf.text(h.name, colX[1], y + 15);
    pdf.text(h.detail1, colX[2], y + 15);
    pdf.text(h.detail2, colX[3], y + 15);
    pdf.text(h.price, colX[4] + 40, y + 15, { align: 'right' });
    y += 22;

    // Items rows
    pdf.setFont('helvetica', 'normal');
    pdf.setFontSize(9);
    config.items.forEach((item, i) => {
      const bgColor: [number, number, number] = i % 2 === 0 ? [255, 255, 255] : [248, 250, 252];
      pdf.setFillColor(...bgColor);
      pdf.rect(margin, y, pw - 2 * margin, 20, 'F');
      pdf.setDrawColor(...lightGray);
      pdf.line(margin, y + 20, pw - margin, y + 20);
      pdf.setTextColor(...dark);
      pdf.text(String(item.index), colX[0] + 4, y + 14);
      pdf.setFont('helvetica', 'bold');
      pdf.text(item.name, colX[1], y + 14);
      pdf.setFont('helvetica', 'normal');
      pdf.text(item.detail1 || '—', colX[2], y + 14);
      pdf.text(item.detail2 || '—', colX[3], y + 14);
      pdf.setTextColor(...teal);
      pdf.setFont('helvetica', 'bold');
      pdf.text(item.price, colX[4] + 40, y + 14, { align: 'right' });
      y += 20;
    });
    y += 8;

    // Totals
    const totalsX = pw - margin - 180;
    config.totals.forEach(t => {
      pdf.setFontSize(10);
      pdf.setFont('helvetica', 'normal');
      if (t.isDue) {
        pdf.setTextColor(...red);
        pdf.setFont('helvetica', 'bold');
        pdf.setFontSize(12);
      } else if (t.isPaid) {
        pdf.setTextColor(...teal);
      } else {
        pdf.setTextColor(...dark);
      }
      pdf.text(t.label, totalsX, y);
      pdf.text(t.value, pw - margin, y, { align: 'right' });
      y += 18;
    });
    y += 12;

    // Footer
    if (config.footer) {
      pdf.setDrawColor(...lightGray);
      pdf.line(margin, y, pw - margin, y);
      y += 16;
      pdf.setTextColor(...muted);
      pdf.setFontSize(9);
      pdf.setFont('helvetica', 'normal');
      if (config.footer.thanks) {
        pdf.text(config.footer.thanks, pw / 2, y, { align: 'center' });
        y += 14;
      }
      if (config.footer.note) {
        pdf.setFont('helvetica', 'italic');
        pdf.text(config.footer.note, pw / 2, y, { align: 'center' });
      }
    }

    // Bottom bar
    pdf.setFillColor(...teal);
    pdf.rect(0, pdf.internal.pageSize.getHeight() - 20, pw, 20, 'F');

    pdf.save(`${config.filename}.pdf`);
  }

  /**
   * Generate a simple styled PDF document (prescriptions, reports, etc.)
   * from structured data without DOM capture.
   */
  generateDocumentPdf(config: {
    title: string;
    subtitle?: string;
    sections: { heading: string; rows: { label: string; value: string }[] }[];
    filename: string;
  }): void {
    const pdf = new jspdf('p', 'pt', 'a4');
    const pw = pdf.internal.pageSize.getWidth();
    const margin = 40;
    let y = margin;

    const teal = [13, 148, 136] as const;
    const dark = [15, 23, 42] as const;
    const muted = [100, 116, 139] as const;
    const lightGray = [226, 232, 240] as const;
    const white = [255, 255, 255] as const;

    // Header bar
    pdf.setFillColor(...teal);
    pdf.rect(0, 0, pw, 50, 'F');
    pdf.setTextColor(...white);
    pdf.setFontSize(16);
    pdf.setFont('helvetica', 'bold');
    pdf.text(config.title, margin, 32);
    if (config.subtitle) {
      pdf.setFontSize(9);
      pdf.setFont('helvetica', 'normal');
      pdf.text(config.subtitle, pw - margin, 32, { align: 'right' });
    }
    y = 70;

    // Sections
    config.sections.forEach(section => {
      pdf.setTextColor(...teal);
      pdf.setFontSize(11);
      pdf.setFont('helvetica', 'bold');
      pdf.text(section.heading, margin, y);
      y += 4;
      pdf.setDrawColor(...teal);
      pdf.setLineWidth(0.5);
      pdf.line(margin, y, pw - margin, y);
      y += 14;

      section.rows.forEach(row => {
        pdf.setTextColor(...muted);
        pdf.setFontSize(9);
        pdf.setFont('helvetica', 'normal');
        pdf.text(row.label, margin + 8, y);
        pdf.setTextColor(...dark);
        pdf.setFont('helvetica', 'bold');
        pdf.text(row.value || '—', margin + 180, y);
        y += 16;
      });
      y += 12;
    });

    // Footer bar
    pdf.setFillColor(...teal);
    pdf.rect(0, pdf.internal.pageSize.getHeight() - 20, pw, 20, 'F');

    pdf.save(`${config.filename}.pdf`);
  }
}
