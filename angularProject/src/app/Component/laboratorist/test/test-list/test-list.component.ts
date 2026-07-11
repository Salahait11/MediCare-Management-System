import { Component, OnInit, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { ConfirmationService } from 'primeng/api';
import { TestService } from '../test.service';
import { Test } from '../test.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { AuthService } from '../../../../security/service/auth.service';
import { Role } from '../../../../user/user.model';

@Component({
  selector: 'app-test-list',
  templateUrl: './test-list.component.html',
  styleUrls: ['./test-list.component.css'],
  providers: [ConfirmationService]
})
export class TestListComponent implements OnInit {
  @ViewChild('dt') table?: Table;

  tests: Test[] = [];
  loading = true;
  error: string | null = null;

  globalFilter = '';

  drawerOpen = false;
  editTestId: number | null = null;

  /** Write = ADMIN + LAB (DOCTOR read-only on list). */
  canWrite = false;

  readonly rowsPerPageOptions = [5, 10, 20, 50];

  constructor(
    private testService: TestService,
    private toast: ToastService,
    private language: LanguageService,
    private confirmation: ConfirmationService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    const role = String(this.authService.getStoredUser()?.role || '').toUpperCase();
    this.canWrite = role === Role.ADMIN || role === Role.LAB;
    this.loadTests();
  }

  loadTests(): void {
    this.loading = true;
    this.error = null;
    this.testService.getAllTests().subscribe({
      next: (response: any) => {
        if (response?.successful === false) {
          this.tests = [];
          this.error = response?.message || this.t('TEST.LOAD_ERROR');
        } else if (Array.isArray(response?.data)) {
          this.tests = response.data;
        } else if (response?.data?.tests) {
          this.tests = response.data.tests;
        } else if (Array.isArray(response)) {
          this.tests = response;
        } else {
          this.tests = [];
        }
        this.loading = false;
      },
      error: err => {
        this.tests = [];
        this.error = err?.error?.message || this.t('TEST.LOAD_ERROR');
        this.loading = false;
      }
    });
  }

  get filteredTests(): Test[] {
    const q = (this.globalFilter || '').trim().toLowerCase();
    if (!q) {
      return this.tests;
    }
    return this.tests.filter(t => {
      const hay = [
        t.testName,
        t.description,
        t.result,
        t.instructions,
        String(t.id ?? '')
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
    this.editTestId = null;
    this.drawerOpen = true;
  }

  openEdit(test: Test): void {
    if (!this.canWrite) {
      return;
    }
    this.editTestId = test.id;
    this.drawerOpen = true;
  }

  closeDrawer(): void {
    this.drawerOpen = false;
    this.editTestId = null;
  }

  onFormSaved(): void {
    this.closeDrawer();
    this.loadTests();
  }

  confirmDelete(test: Test): void {
    if (!this.canWrite) {
      return;
    }
    this.confirmation.confirm({
      message: this.t('TEST.DELETE_CONFIRM', { name: test.testName || String(test.id) }),
      header: this.t('TEST.DELETE'),
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      rejectButtonStyleClass: 'p-button-text',
      acceptLabel: this.t('TEST.DELETE'),
      rejectLabel: this.t('COMMON.CANCEL'),
      accept: () => this.deleteTest(test.id)
    });
  }

  private deleteTest(id: number): void {
    this.testService.deleteTest(id).subscribe({
      next: (response: any) => {
        if (response?.successful === false) {
          this.toast.error(response?.message || this.t('TEST.DELETE_ERROR'));
          return;
        }
        this.toast.success(response?.message || this.t('TEST.DELETE_OK'));
        this.loadTests();
      },
      error: err => {
        this.toast.error(err?.error?.message || this.t('TEST.DELETE_ERROR'));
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
