import { Component, OnInit, ViewChild } from '@angular/core';
import { Router } from '@angular/router';
import { Table } from 'primeng/table';
import { ConfirmationService } from 'primeng/api';
import { MedicineBillService } from '../medicine-bill.service';
import { MedicineBill } from '../medicine-bill.model';
import { ApiResponse } from '../../../../util/api.response.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { AuthService } from '../../../../security/service/auth.service';
import { Role } from '../../../../user/user.model';
import { BillStatus } from '../medicine-bill-status';

export type BillStatusFilter = 'ALL' | BillStatus.PAID | BillStatus.PENDING;

@Component({
  selector: 'app-medicine-bill-list',
  templateUrl: './medicine-bill-list.component.html',
  styleUrls: ['./medicine-bill-list.component.css'],
  providers: [ConfirmationService],
})
export class MedicineBillListComponent implements OnInit {
  @ViewChild('dt') table?: Table;

  bills: MedicineBill[] = [];
  loading = true;
  error: string | null = null;

  globalFilter = '';
  statusFilter: BillStatusFilter = 'ALL';

  drawerOpen = false;
  editBillId: number | null = null;

  canWrite = false;

  readonly statusOptions: { labelKey: string; value: BillStatusFilter }[] = [
    { labelKey: 'BILL.FILTER_ALL', value: 'ALL' },
    { labelKey: 'BILL.PAID_STATUS', value: BillStatus.PAID },
    { labelKey: 'BILL.PENDING', value: BillStatus.PENDING },
  ];

  readonly rowsPerPageOptions = [5, 10, 20, 50];

  constructor(
    private billService: MedicineBillService,
    private toast: ToastService,
    private language: LanguageService,
    private confirmation: ConfirmationService,
    private authService: AuthService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    const role = String(
      this.authService.getStoredUser()?.role || '',
    ).toUpperCase();
    this.canWrite = role === Role.ADMIN || role === Role.PHARMACIST;
    this.loadBills();
  }

  loadBills(): void {
    this.loading = true;
    this.error = null;
    this.billService.getAllBills().subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful || response?.data?.['bills']) {
          this.bills = (response.data?.['bills'] as MedicineBill[]) || [];
        } else {
          this.bills = [];
          const msg = response?.message || this.t('BILL.LOAD_ERROR');
          if (!/no bill/i.test(msg || '')) {
            this.error = msg;
          }
        }
        this.loading = false;
      },
      error: (err) => {
        this.bills = [];
        this.error = err?.error?.message || this.t('BILL.LOAD_ERROR');
        this.loading = false;
      },
    });
  }

  get filteredBills(): MedicineBill[] {
    let list = this.bills;

    if (this.statusFilter !== 'ALL') {
      list = list.filter(
        (b) =>
          String(b.status || '').toLowerCase() ===
          String(this.statusFilter).toLowerCase(),
      );
    }

    const q = (this.globalFilter || '').trim().toLowerCase();
    if (q) {
      list = list.filter((b) => {
        const hay = [
          b.name,
          b.email,
          b.phone,
          b.status,
          b.description,
          String(b.id ?? ''),
          String(b.totalAmount ?? ''),
          b.invoiceDate ? String(b.invoiceDate) : '',
        ]
          .filter(Boolean)
          .join(' ')
          .toLowerCase();
        return hay.includes(q);
      });
    }
    return list;
  }

  isPaid(b: MedicineBill): boolean {
    return String(b?.status || '').toUpperCase() === BillStatus.PAID;
  }

  statusSeverity(b: MedicineBill): 'success' | 'warn' | 'secondary' {
    const s = String(b?.status || '').toUpperCase();
    if (s === BillStatus.PAID) {
      return 'success';
    }
    if (s === BillStatus.PENDING) {
      return 'warn';
    }
    return 'secondary';
  }

  statusLabelKey(b: MedicineBill): string {
    return this.isPaid(b) ? 'BILL.PAID_STATUS' : 'BILL.PENDING';
  }

  openCreate(): void {
    if (!this.canWrite) {
      return;
    }
    this.editBillId = null;
    this.drawerOpen = true;
  }

  openEdit(bill: MedicineBill): void {
    if (!this.canWrite) {
      return;
    }
    this.editBillId = bill.id;
    this.drawerOpen = true;
  }

  closeDrawer(): void {
    this.drawerOpen = false;
    this.editBillId = null;
  }

  onFormSaved(): void {
    this.closeDrawer();
    this.loadBills();
  }

  viewInvoice(bill: MedicineBill): void {
    this.router.navigate(['/medicine-bill/invoice', bill.id]);
  }

  printBill(bill: MedicineBill): void {
    const title = this.t('BILL.INVOICE');
    const printContent = `
      <style>
        body { font-family: system-ui, sans-serif; margin: 24px; color: #0f172a; }
        h2 { color: #0d9488; margin-bottom: 0.5rem; }
        .meta { color: #64748b; font-size: 0.9rem; margin-bottom: 1.25rem; }
        .card { border: 1px solid #e2e8f0; border-radius: 10px; padding: 1rem 1.25rem; margin-bottom: 1rem; }
        .row { display: flex; justify-content: space-between; margin: 0.35rem 0; }
        .label { color: #64748b; }
        .val { font-weight: 600; }
        .total { font-size: 1.1rem; color: #0d9488; }
      </style>
      <h2>${title} #${bill.id}</h2>
      <div class="meta">${bill.invoiceDate ? new Date(bill.invoiceDate as any).toLocaleDateString() : ''}</div>
      <div class="card">
        <div class="row"><span class="label">${this.t('BILL.PATIENT_NAME')}</span><span class="val">${bill.name || '—'}</span></div>
        <div class="row"><span class="label">${this.t('BILL.PHONE')}</span><span class="val">${bill.phone || '—'}</span></div>
        <div class="row"><span class="label">${this.t('BILL.EMAIL')}</span><span class="val">${bill.email || '—'}</span></div>
      </div>
      <div class="card">
        <div class="row"><span class="label">${this.t('BILL.TOTAL')}</span><span class="val total">${bill.totalAmount ?? 0} MAD</span></div>
        <div class="row"><span class="label">${this.t('BILL.PAID')}</span><span class="val">${bill.amountPaid ?? 0} MAD</span></div>
        <div class="row"><span class="label">${this.t('BILL.BALANCE')}</span><span class="val">${bill.balance ?? 0} MAD</span></div>
        <div class="row"><span class="label">${this.t('BILL.STATUS')}</span><span class="val">${bill.status || '—'}</span></div>
      </div>
    `;
    const w = window.open('', '_blank', 'width=720,height=800');
    if (w) {
      w.document.write(
        `<html><head><title>${title}</title></head><body>${printContent}</body></html>`,
      );
      w.document.close();
      w.focus();
      w.print();
    }
  }

  confirmDelete(bill: MedicineBill): void {
    if (!this.canWrite) {
      return;
    }
    this.confirmation.confirm({
      message: this.t('BILL.DELETE_CONFIRM', {
        name: bill.name || String(bill.id),
      }),
      header: this.t('BILL.DELETE'),
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      rejectButtonStyleClass: 'p-button-text',
      acceptLabel: this.t('BILL.DELETE'),
      rejectLabel: this.t('COMMON.CANCEL'),
      accept: () => this.deleteBill(bill.id),
    });
  }

  private deleteBill(id: number): void {
    this.billService.deleteBill(id).subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful !== false) {
          this.toast.success(response?.message || this.t('BILL.DELETE_OK'));
          this.loadBills();
        } else {
          this.toast.error(response?.message || this.t('BILL.DELETE_ERROR'));
        }
      },
      error: (err) => {
        this.toast.error(err?.error?.message || this.t('BILL.DELETE_ERROR'));
      },
    });
  }

  clearFilters(): void {
    this.globalFilter = '';
    this.statusFilter = 'ALL';
    this.table?.clear();
  }

  private t(key: string, params?: Record<string, string | number>): string {
    return this.language.instant(key, params);
  }
}
