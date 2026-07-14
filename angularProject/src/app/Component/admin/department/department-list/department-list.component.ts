import { Component, OnInit, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { ConfirmationService } from 'primeng/api';
import { DepartmentService } from '../department.service';
import { DepartmentModel } from '../department.model';
import { ApiResponse } from '../../../../util/api.response.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { AuthService } from '../../../../security/service/auth.service';
import { Role } from '../../../../user/user.model';

@Component({
  selector: 'app-department-list',
  templateUrl: './department-list.component.html',
  styleUrls: ['./department-list.component.css'],
  providers: [ConfirmationService]
})
export class DepartmentListComponent implements OnInit {
  @ViewChild('dt') table?: Table;

  departments: DepartmentModel[] = [];
  loading = true;
  error: string | null = null;

  globalFilter = '';

  drawerOpen = false;
  editDepartmentId: number | null = null;

  /** Write actions (drawer create/edit/delete) — ADMIN only; MEDICAL sees read-only list. */
  canWrite = false;

  readonly rowsPerPageOptions = [5, 10, 20, 50];

  constructor(
    private departmentService: DepartmentService,
    private toast: ToastService,
    private language: LanguageService,
    private confirmation: ConfirmationService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    const role = String(this.authService.getStoredUser()?.role || '').toUpperCase();
    this.canWrite = role === Role.ADMIN;
    this.loadDepartments();
  }

  loadDepartments(): void {
    this.loading = true;
    this.error = null;
    this.departmentService.getDepartments().subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.departments =
            (response.data?.['departments'] as DepartmentModel[]) ||
            (response.data?.departments as DepartmentModel[]) ||
            [];
        } else {
          this.departments = [];
          const msg = response?.message || this.t('DEPT.LOAD_ERROR');
          if (!/no department/i.test(msg || '')) {
            this.error = msg;
          }
        }
        this.loading = false;
      },
      error: err => {
        this.departments = [];
        this.error = err?.error?.message || this.t('DEPT.LOAD_ERROR');
        this.loading = false;
      }
    });
  }

  get filteredDepartments(): DepartmentModel[] {
    const q = (this.globalFilter || '').trim().toLowerCase();
    if (!q) {
      return this.departments;
    }
    return this.departments.filter(d => {
      const hay = [d.departmentName, d.description, String(d.id ?? '')]
        .filter(Boolean)
        .join(' ')
        .toLowerCase();
      return hay.includes(q);
    });
  }

  staffCount(d: DepartmentModel | any): number {
    return d.staffCount ?? (Array.isArray(d?.users) ? d.users.length : 0);
  }

  openCreate(): void {
    if (!this.canWrite) {
      return;
    }
    this.editDepartmentId = null;
    this.drawerOpen = true;
  }

  openEdit(dept: DepartmentModel): void {
    if (!this.canWrite) {
      return;
    }
    this.editDepartmentId = dept.id;
    this.drawerOpen = true;
  }

  closeDrawer(): void {
    this.drawerOpen = false;
    this.editDepartmentId = null;
  }

  onFormSaved(): void {
    this.closeDrawer();
    this.loadDepartments();
  }

  confirmDelete(dept: DepartmentModel): void {
    if (!this.canWrite) {
      return;
    }
    this.confirmation.confirm({
      message: this.t('DEPT.DELETE_CONFIRM', { name: dept.departmentName || String(dept.id) }),
      header: this.t('DEPT.DELETE'),
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      rejectButtonStyleClass: 'p-button-text',
      acceptLabel: this.t('DEPT.DELETE'),
      rejectLabel: this.t('COMMON.CANCEL'),
      accept: () => this.deleteDepartment(dept.id)
    });
  }

  private deleteDepartment(id: number): void {
    this.departmentService.deleteDepartment(id).subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.toast.success(this.t('DEPT.DELETE_OK'));
          this.loadDepartments();
        } else {
          let msg = response?.message || this.t('DEPT.DELETE_ERROR');
          if (msg.startsWith('ERROR_DEPT_HAS_STAFF:')) {
            const count = msg.split(':')[1];
            msg = this.t('DEPT.ERROR_HAS_STAFF', { count: count });
          }
          this.toast.error(msg);
        }
      },
      error: err => {
        this.toast.error(err?.error?.message || this.t('DEPT.DELETE_ERROR'));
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
