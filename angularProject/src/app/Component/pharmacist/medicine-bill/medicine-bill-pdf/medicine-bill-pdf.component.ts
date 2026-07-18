import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ApiResponse } from '../../../../util/api.response.model';
import { MedicineBillService } from '../medicine-bill.service';
import { LanguageService } from '../../../../core/language.service';
import { PdfService } from '../../../../core/pdf.service';

@Component({
  selector: 'app-medicine-bill-pdf',
  templateUrl: './medicine-bill-pdf.component.html',
  styleUrls: ['./medicine-bill-pdf.component.css']
})
export class MedicineBillPdfComponent implements OnInit {
  bill: any = {};
  loading = true;
  apiError: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private billService: MedicineBillService,
    private lang: LanguageService,
    private pdf: PdfService
  ) {}

  ngOnInit(): void {
    this.loading = true;
    const billId = this.route.snapshot.params['id'];
    this.billService.getBillById(billId).subscribe({
      next: (response: ApiResponse) => {
        this.bill = response.data?.['bill'] || response.data || {};
        this.loading = false;
      },
      error: (err) => {
        this.apiError = err?.error?.message || 'Error fetching bill';
        this.loading = false;
      }
    });
  }

  generatePDF(): void {
    const b = this.bill;
    const balance = (b.totalAmount || 0) - (b.amountPaid || 0);
    const items = (b.medicineList || []).map((m: any, i: number) => ({
      index: i + 1,
      name: m.medicineName || m.name || '—',
      detail1: m.medicineStrength || m.dosageForm || '—',
      detail2: m.instructions || '—',
      price: `${m.price ?? 0} MAD`,
    }));
    this.pdf.generateInvoicePdf({
      header: {
        clinicName: 'MediCare',
        invoiceLabel: this.t('BILL.INVOICE'),
        invoiceNumber: b.invoiceNumber || b.id || '—',
        invoiceDate: b.invoiceDate ? new Date(b.invoiceDate).toLocaleDateString('fr-MA') : '—',
        status: b.status || undefined,
        description: b.description || undefined,
        amountHt: b.amountHt || undefined,
        tvaRate: b.tvaRate || undefined,
        amountTva: b.amountTva || undefined,
        amountTtc: b.amountTtc || undefined,
        clientIce: b.clientIce || undefined,
        clientIf: b.clientIf || undefined,
      },
      patient: {
        name: b.name || '—',
        phone: b.phone || undefined,
        email: b.email || undefined,
        address: b.address || undefined,
      },
      items,
      itemHeaders: {
        num: '#',
        name: this.t('BILL.MEDICINE_NAME'),
        detail1: 'Dosage',
        detail2: 'Instructions',
        price: this.t('BILL.PRICE'),
      },
      totals: [
        { label: this.t('BILL.TOTAL'), value: `${b.totalAmount ?? 0} MAD` },
        { label: this.t('BILL.PAID'), value: `${b.amountPaid ?? 0} MAD`, isPaid: true },
        { label: this.t('BILL.BALANCE'), value: `${balance} MAD`, isDue: balance > 0 },
      ],
      footer: {
        thanks: this.t('BILL.THANKS'),
        note: b.description || undefined,
      },
      filename: `invoice-${b.id || 'draft'}`,
    });
  }

  formatDate(d: Date | string | undefined): string {
    if (!d) return '';
    try {
      const locale = this.lang.currentLang === 'en' ? 'en-GB' : 'fr-MA';
      return new Intl.DateTimeFormat(locale, { day: '2-digit', month: 'short', year: 'numeric' }).format(new Date(d));
    } catch {
      return String(d);
    }
  }

  formatPrice(n: number): string {
    try {
      return new Intl.NumberFormat('fr-MA', { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(n || 0) + ' MAD';
    } catch {
      return `${(n || 0).toFixed(2)} MAD`;
    }
  }

  goBack(): void {
    this.router.navigate(['/medicine-bill-list']);
  }

  t(key: string): string {
    return this.lang.instant(key);
  }

  translateBillStatus(status: string | undefined): string {
    if (!status) return '';
    const key = 'BILL.STATUS_' + status;
    const translated = this.lang.instant(key);
    return translated === key ? status : translated;
  }

  get medicines(): any[] {
    return this.bill?.medicineList || [];
  }

  get balance(): number {
    return (this.bill?.totalAmount || 0) - (this.bill?.amountPaid || 0);
  }
}
