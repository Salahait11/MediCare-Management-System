import { Component, OnInit, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { ConfirmationService } from 'primeng/api';
import { Medicine } from '../medicine.model';
import { MedicineService } from '../medicine.service';
import { ApiResponse } from '../../../../util/api.response.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { AuthService } from '../../../../security/service/auth.service';
import { Role } from '../../../../user/user.model';

export type StockFilter = 'ALL' | 'OK' | 'LOW';

@Component({
  selector: 'app-medicine-list',
  templateUrl: './medicine-list.component.html',
  styleUrls: ['./medicine-list.component.css'],
  providers: [ConfirmationService]
})
export class MedicineListComponent implements OnInit {
  @ViewChild('dt') table?: Table;

  readonly lowStockThreshold = 10;

  medicines: Medicine[] = [];
  loading = true;
  error: string | null = null;

  globalFilter = '';
  stockFilter: StockFilter = 'ALL';

  drawerOpen = false;
  editMedicineId: number | null = null;

  /** Stock adjust dialog */
  stockDialogOpen = false;
  stockTarget: Medicine | null = null;
  stockQty = 1;
  stockBusy = false;

  canWrite = false;

  readonly stockOptions: { labelKey: string; value: StockFilter }[] = [
    { labelKey: 'MED.FILTER_ALL', value: 'ALL' },
    { labelKey: 'MED.FILTER_OK', value: 'OK' },
    { labelKey: 'MED.FILTER_LOW', value: 'LOW' }
  ];

  readonly rowsPerPageOptions = [5, 10, 20, 50];

  constructor(
    private medicineService: MedicineService,
    private toast: ToastService,
    private language: LanguageService,
    private confirmation: ConfirmationService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    const role = String(this.authService.getStoredUser()?.role || '').toUpperCase();
    this.canWrite = role === Role.ADMIN || role === Role.PHARMACIST;
    this.loadMedicines();
  }

  loadMedicines(): void {
    this.loading = true;
    this.error = null;
    this.medicineService.getAllMedicines().subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.medicines = (response.data?.['medicines'] as Medicine[]) || [];
        } else {
          this.medicines = [];
          const msg = response?.message || this.t('MED.LOAD_ERROR');
          if (!/no medicine/i.test(msg || '')) {
            this.error = msg;
          }
        }
        this.loading = false;
      },
      error: err => {
        this.medicines = [];
        this.error = err?.error?.message || this.t('MED.LOAD_ERROR');
        this.loading = false;
      }
    });
  }

  get filteredMedicines(): Medicine[] {
    let list = this.medicines;

    if (this.stockFilter === 'LOW') {
      list = list.filter(m => (m.stock ?? 0) <= this.lowStockThreshold);
    } else if (this.stockFilter === 'OK') {
      list = list.filter(m => (m.stock ?? 0) > this.lowStockThreshold);
    }

    const q = (this.globalFilter || '').trim().toLowerCase();
    if (q) {
      list = list.filter(m => {
        const hay = [
          m.medicineName,
          m.dosageForm,
          m.medicineStrength,
          m.instructions,
          m.manufacturer?.name,
          String(m.price ?? ''),
          String(m.stock ?? '')
        ]
          .filter(Boolean)
          .join(' ')
          .toLowerCase();
        return hay.includes(q);
      });
    }
    return list;
  }

  isLowStock(m: Medicine): boolean {
    return (m?.stock ?? 0) <= this.lowStockThreshold;
  }

  openCreate(): void {
    if (!this.canWrite) {
      return;
    }
    this.editMedicineId = null;
    this.drawerOpen = true;
  }

  openEdit(m: Medicine): void {
    if (!this.canWrite) {
      return;
    }
    this.editMedicineId = m.id;
    this.drawerOpen = true;
  }

  closeDrawer(): void {
    this.drawerOpen = false;
    this.editMedicineId = null;
  }

  onFormSaved(): void {
    this.closeDrawer();
    this.loadMedicines();
  }

  openStockDialog(m: Medicine): void {
    if (!this.canWrite) {
      return;
    }
    this.stockTarget = m;
    this.stockQty = 1;
    this.stockDialogOpen = true;
  }

  applyStock(deltaSign: 1 | -1): void {
    if (!this.stockTarget || this.stockQty == null || this.stockQty <= 0) {
      this.toast.warning(this.t('MED.STOCK_QTY_INVALID'));
      return;
    }
    const id = this.stockTarget.id;
    const qty = Math.abs(Number(this.stockQty));
    this.stockBusy = true;
    const req =
      deltaSign > 0
        ? this.medicineService.addStock(id, qty)
        : this.medicineService.subtractStock(id, qty);

    req.subscribe({
      next: (response: ApiResponse) => {
        this.stockBusy = false;
        if (response?.successful) {
          this.toast.success(response.message || this.t('MED.STOCK_OK'));
          this.stockDialogOpen = false;
          this.loadMedicines();
        } else {
          this.toast.error(response?.message || this.t('MED.STOCK_ERROR'));
        }
      },
      error: err => {
        this.stockBusy = false;
        this.toast.error(err?.error?.message || this.t('MED.STOCK_ERROR'));
      }
    });
  }

  confirmDelete(m: Medicine): void {
    if (!this.canWrite) {
      return;
    }
    this.confirmation.confirm({
      message: this.t('MED.DELETE_CONFIRM', { name: m.medicineName || String(m.id) }),
      header: this.t('MED.DELETE'),
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      rejectButtonStyleClass: 'p-button-text',
      acceptLabel: this.t('MED.DELETE'),
      rejectLabel: this.t('COMMON.CANCEL'),
      accept: () => this.deleteMedicine(m.id)
    });
  }

  private deleteMedicine(id: number): void {
    this.medicineService.deleteMedicine(id).subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.toast.success(response.message || this.t('MED.DELETE_OK'));
          this.loadMedicines();
        } else {
          this.toast.error(response?.message || this.t('MED.DELETE_ERROR'));
        }
      },
      error: err => {
        this.toast.error(err?.error?.message || this.t('MED.DELETE_ERROR'));
      }
    });
  }

  clearFilters(): void {
    this.globalFilter = '';
    this.stockFilter = 'ALL';
    this.table?.clear();
  }

  manufacturerName(m: Medicine): string {
    const mf = m?.manufacturer as { name?: string; manufacturerName?: string } | undefined;
    return mf?.manufacturerName || mf?.name || '—';
  }

  private t(key: string, params?: Record<string, string | number>): string {
    return this.language.instant(key, params);
  }
}
