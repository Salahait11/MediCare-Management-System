import { Component, OnInit, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { ConfirmationService } from 'primeng/api';
import { Manufacturer } from '../manufacturer.model';
import { ManufacturerService } from '../manufacturer.service';
import { ApiResponse } from '../../../../util/api.response.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { AuthService } from '../../../../security/service/auth.service';
import { Role } from '../../../../user/user.model';

@Component({
  selector: 'app-manufacturer-list',
  templateUrl: './manufacturer-list.component.html',
  styleUrls: ['./manufacturer-list.component.css'],
  providers: [ConfirmationService]
})
export class ManufacturerListComponent implements OnInit {
  @ViewChild('dt') table?: Table;

  manufacturers: Manufacturer[] = [];
  loading = true;
  error: string | null = null;

  globalFilter = '';

  drawerOpen = false;
  editManufacturerId: number | null = null;

  /** Write = ADMIN only (API mutators ADMIN; PHARMACIST read-only). */
  canWrite = false;

  readonly rowsPerPageOptions = [5, 10, 20, 50];

  constructor(
    private manufacturerService: ManufacturerService,
    private toast: ToastService,
    private language: LanguageService,
    private confirmation: ConfirmationService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    const role = String(this.authService.getStoredUser()?.role || '').toUpperCase();
    this.canWrite = role === Role.ADMIN;
    this.loadManufacturers();
  }

  loadManufacturers(): void {
    this.loading = true;
    this.error = null;
    this.manufacturerService.getManufacturers().subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.manufacturers =
            (response.data?.['manufacturers'] as Manufacturer[]) ||
            (response.data?.manufacturers as Manufacturer[]) ||
            [];
        } else {
          this.manufacturers = [];
          const msg = response?.message || this.t('MFG.LOAD_ERROR');
          if (!/no manufacturer/i.test(msg || '')) {
            this.error = msg;
          }
        }
        this.loading = false;
      },
      error: err => {
        this.manufacturers = [];
        this.error = err?.error?.message || this.t('MFG.LOAD_ERROR');
        this.loading = false;
      }
    });
  }

  get filteredManufacturers(): Manufacturer[] {
    const q = (this.globalFilter || '').trim().toLowerCase();
    if (!q) {
      return this.manufacturers;
    }
    return this.manufacturers.filter(m => {
      const hay = [
        m.manufacturerName,
        m.address,
        m.contactNumber,
        m.email,
        String(m.id ?? '')
      ]
        .filter(Boolean)
        .join(' ')
        .toLowerCase();
      return hay.includes(q);
    });
  }

  openCreate(): void {
    if (!this.canWrite) {
      return;
    }
    this.editManufacturerId = null;
    this.drawerOpen = true;
  }

  openEdit(m: Manufacturer): void {
    if (!this.canWrite) {
      return;
    }
    this.editManufacturerId = m.id;
    this.drawerOpen = true;
  }

  closeDrawer(): void {
    this.drawerOpen = false;
    this.editManufacturerId = null;
  }

  onFormSaved(): void {
    this.closeDrawer();
    this.loadManufacturers();
  }

  confirmDelete(m: Manufacturer): void {
    if (!this.canWrite) {
      return;
    }
    this.confirmation.confirm({
      message: this.t('MFG.DELETE_CONFIRM', { name: m.manufacturerName || String(m.id) }),
      header: this.t('MFG.DELETE'),
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      rejectButtonStyleClass: 'p-button-text',
      acceptLabel: this.t('MFG.DELETE'),
      rejectLabel: this.t('COMMON.CANCEL'),
      accept: () => this.deleteManufacturer(m.id)
    });
  }

  private deleteManufacturer(id: number): void {
    this.manufacturerService.deleteManufacturer(id).subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.toast.success(response.message || this.t('MFG.DELETE_OK'));
          this.loadManufacturers();
        } else {
          this.toast.error(response?.message || this.t('MFG.DELETE_ERROR'));
        }
      },
      error: err => {
        this.toast.error(err?.error?.message || this.t('MFG.DELETE_ERROR'));
      }
    });
  }

  clearFilters(): void {
    this.globalFilter = '';
    this.table?.clear();
  }

  private t(key: string, params?: Record<string, string | number>): string {
    return this.language.instant(key, params);
  }
}
