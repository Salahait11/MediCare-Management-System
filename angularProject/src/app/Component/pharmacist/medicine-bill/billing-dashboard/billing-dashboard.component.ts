import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { MedicineBillService } from '../medicine-bill.service';
import { MedicineBill } from '../medicine-bill.model';
import { BillStatus } from '../medicine-bill-status';
import { ApiResponse } from '../../../../util/api.response.model';
import { LanguageService } from '../../../../core/language.service';

interface BillingStat {
  icon: string;
  label: string;
  value: string;
  color: string;
}

@Component({
  selector: 'app-billing-dashboard',
  templateUrl: './billing-dashboard.component.html',
  styleUrls: ['./billing-dashboard.component.css']
})
export class BillingDashboardComponent implements OnInit {
  loading = true;
  bills: MedicineBill[] = [];
  todayBills: MedicineBill[] = [];

  stats: BillingStat[] = [];

  totalRevenue = 0;
  todayRevenue = 0;
  pendingAmount = 0;
  paidToday = 0;
  todayCount = 0;
  pendingCount = 0;

  constructor(
    private billService: MedicineBillService,
    private router: Router,
    private language: LanguageService
  ) {}

  ngOnInit(): void {
    this.loadBills();
  }

  loadBills(): void {
    this.loading = true;
    this.billService.getAllBills(0, 200).subscribe({
      next: (res: ApiResponse) => {
        if (res?.successful && res.data?.['bills']) {
          this.bills = res.data['bills'];
        } else {
          this.bills = [];
        }
        this.computeStats();
        this.loading = false;
      },
      error: () => {
        this.bills = [];
        this.computeStats();
        this.loading = false;
      }
    });
  }

  private computeStats(): void {
    const today = new Date();
    const todayStr = today.toISOString().slice(0, 10);

    this.todayBills = this.bills.filter(b => {
      const d = new Date(b.invoiceDate);
      return d.toISOString().slice(0, 10) === todayStr;
    });

    this.totalRevenue = this.bills
      .filter(b => b.status === BillStatus.PAID)
      .reduce((sum, b) => sum + (b.totalAmount || 0), 0);

    this.todayRevenue = this.todayBills
      .filter(b => b.status === BillStatus.PAID)
      .reduce((sum, b) => sum + (b.totalAmount || 0), 0);

    this.pendingAmount = this.bills
      .filter(b => b.status === BillStatus.PENDING || b.status === BillStatus.DRAFT)
      .reduce((sum, b) => sum + (b.balance || b.totalAmount || 0), 0);

    this.paidToday = this.todayBills
      .filter(b => b.status === BillStatus.PAID)
      .reduce((sum, b) => sum + (b.totalAmount || 0), 0);

    this.todayCount = this.todayBills.length;
    this.pendingCount = this.bills.filter(b => b.status === BillStatus.PENDING || b.status === BillStatus.DRAFT).length;

    this.stats = [
      { icon: 'pi pi-calendar', label: this.t('BILLING.TODAY_BILLS'), value: String(this.todayCount), color: 'var(--atlas-primary)' },
      { icon: 'pi pi-check-circle', label: this.t('BILLING.PAID_TODAY'), value: this.formatPrice(this.paidToday), color: 'var(--atlas-success)' },
      { icon: 'pi pi-clock', label: this.t('BILLING.PENDING'), value: String(this.pendingCount), color: 'var(--atlas-warning)' },
      { icon: 'pi pi-wallet', label: this.t('BILLING.PENDING_AMOUNT'), value: this.formatPrice(this.pendingAmount), color: 'var(--atlas-info)' },
    ];
  }

  statusSeverity(status: BillStatus): 'success' | 'warn' | 'secondary' | 'info' | 'danger' | 'contrast' {
    const map: Record<string, 'success' | 'warn' | 'secondary' | 'info' | 'danger' | 'contrast'> = {
      PAID: 'success', PENDING: 'warn', DRAFT: 'secondary', ISSUED: 'info'
    };
    return map[status] || 'secondary';
  }

  statusLabel(status: BillStatus): string {
    return this.t('BILLING.STATUS_' + status);
  }

  formatPrice(val: number): string {
    return val.toLocaleString(this.language.currentLang === 'fr' ? 'fr-MA' : 'en-MA', {
      minimumFractionDigits: 2,
      maximumFractionDigits: 2
    }) + ' MAD';
  }

  formatDate(d: any): string {
    if (!d) return '—';
    return new Date(d).toLocaleDateString(this.language.currentLang === 'fr' ? 'fr-FR' : 'en-US', {
      year: 'numeric', month: 'short', day: 'numeric'
    });
  }

  goToNewBill(): void {
    this.router.navigate(['/medicine-bill-list']);
  }

  goToAllBills(): void {
    this.router.navigate(['/medicine-bill-list']);
  }

  goToInvoice(bill: MedicineBill): void {
    this.router.navigate(['/medicine-bill/invoice', bill.id]);
  }

  private t(key: string): string {
    return this.language.instant(key);
  }
}
