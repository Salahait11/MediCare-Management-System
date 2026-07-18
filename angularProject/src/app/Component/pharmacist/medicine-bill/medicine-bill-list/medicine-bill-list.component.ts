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
import { PdfService } from '../../../../core/pdf.service';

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
    private pdf: PdfService,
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
    const balance = (bill.totalAmount || 0) - (bill.amountPaid || 0);
    this.pdf.generateInvoicePdf({
      header: {
        clinicName: 'MediCare',
        invoiceLabel: this.t('BILL.INVOICE'),
        invoiceNumber: (bill as any).invoiceNumber || bill.id || '—',
        invoiceDate: bill.invoiceDate ? new Date(bill.invoiceDate as any).toLocaleDateString('fr-MA') : '—',
        status: bill.status || undefined,
        description: bill.description || undefined,
        amountHt: (bill as any).amountHt || undefined,
        tvaRate: (bill as any).tvaRate || undefined,
        amountTva: (bill as any).amountTva || undefined,
        amountTtc: (bill as any).amountTtc || undefined,
        clientIce: (bill as any).clientIce || undefined,
        clientIf: (bill as any).clientIf || undefined,
      },
      patient: {
        name: bill.name || '—',
        phone: bill.phone || undefined,
        email: bill.email || undefined,
        address: bill.address || undefined,
      },
      items: ((bill as any).medicineList || []).map((m: any, i: number) => ({
        index: i + 1,
        name: m.medicineName || m.name || '—',
        detail1: [m.medicineStrength, m.dosageForm].filter(Boolean).join(' · ') || '—',
        detail2: m.instructions || '—',
        price: `${m.price ?? 0} MAD`,
      })),
      itemHeaders: {
        num: '#',
        name: this.t('BILL.MEDICINE_NAME'),
        detail1: this.t('BILL.PHONE'),
        detail2: this.t('BILL.STATUS'),
        price: this.t('BILL.PRICE'),
      },
      totals: [
        { label: this.t('BILL.TOTAL'), value: `${bill.totalAmount ?? 0} MAD` },
        { label: this.t('BILL.PAID'), value: `${bill.amountPaid ?? 0} MAD`, isPaid: true },
        { label: this.t('BILL.BALANCE'), value: `${balance} MAD`, isDue: balance > 0 },
      ],
      footer: {
        thanks: this.t('BILL.THANKS'),
        note: bill.description || undefined,
      },
      filename: `invoice-${bill.id || 'draft'}`,
    });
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
