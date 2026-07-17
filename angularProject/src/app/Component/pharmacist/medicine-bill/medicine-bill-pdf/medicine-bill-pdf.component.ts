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
        this.bill = response.data || {};
        this.loading = false;
      },
      error: (err) => {
        this.apiError = err?.error?.message || 'Error fetching bill';
        this.loading = false;
      }
    });
  }

  generatePDF(): void {
    this.pdf.generatePdfFromElement('invoice', `invoice-${this.bill.id || 'draft'}`);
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

  get medicines(): any[] {
    return this.bill?.medicineList || [];
  }

  get balance(): number {
    return (this.bill?.totalAmount || 0) - (this.bill?.amountPaid || 0);
  }
}
