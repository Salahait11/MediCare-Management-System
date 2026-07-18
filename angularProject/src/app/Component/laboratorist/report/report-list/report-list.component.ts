import { Component, OnInit, ViewChild } from '@angular/core';
import { Router } from '@angular/router';
import { Table } from 'primeng/table';
import { ConfirmationService } from 'primeng/api';
import { ReportService } from '../report.service';
import { Report } from '../report.model';
import { ApiResponse } from '../../../../util/api.response.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { AuthService } from '../../../../security/service/auth.service';
import { Role } from '../../../../user/user.model';

@Component({
  selector: 'app-report-list',
  templateUrl: './report-list.component.html',
  styleUrls: ['./report-list.component.css'],
  providers: [ConfirmationService]
})
export class ReportListComponent implements OnInit {
  @ViewChild('dt') table?: Table;

  reports: Report[] = [];
  loading = true;
  error: string | null = null;
  globalFilter = '';

  drawerOpen = false;
  editReportId: number | null = null;

  canWrite = false;

  readonly rowsPerPageOptions = [5, 10, 20, 50];

  constructor(
    private reportService: ReportService,
    private toast: ToastService,
    private language: LanguageService,
    private confirmation: ConfirmationService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const role = String(this.authService.getStoredUser()?.role || '').toUpperCase();
    this.canWrite = role === Role.ADMIN || role === Role.LAB;
    this.loadReports();
  }

  loadReports(): void {
    this.loading = true;
    this.error = null;
    this.reportService.getReports().subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.reports = (response.data?.['reports'] as Report[]) || [];
        } else {
          this.reports = [];
          const msg = response?.message || this.t('LAB.LOAD_ERROR');
          if (!/no report/i.test(msg || '')) {
            this.error = msg;
          }
        }
        this.loading = false;
      },
      error: err => {
        this.reports = [];
        this.error = err?.error?.message || this.t('LAB.LOAD_ERROR');
        this.loading = false;
      }
    });
  }

  get filteredReports(): Report[] {
    const q = (this.globalFilter || '').trim().toLowerCase();
    if (!q) {
      return this.reports;
    }
    return this.reports.filter(r => {
      const patient = (r as any).patient || (r as any).user;
      const hay = [
        r.reportName,
        r.description,
        r.sampleId,
        r.reportResult,
        r.interpretation,
        patient?.name,
        String(r.id ?? '')
      ]
        .filter(Boolean)
        .join(' ')
        .toLowerCase();
      return hay.includes(q);
    });
  }

  patientName(r: Report): string {
    const p = (r as any).patient || (r as any).user;
    return p?.name || '—';
  }

  openCreate(): void {
    if (!this.canWrite) {
      return;
    }
    this.editReportId = null;
    this.drawerOpen = true;
  }

  openEdit(r: Report): void {
    if (!this.canWrite) {
      return;
    }
    this.editReportId = r.id;
    this.drawerOpen = true;
  }

  closeDrawer(): void {
    this.drawerOpen = false;
    this.editReportId = null;
  }

  onFormSaved(): void {
    this.closeDrawer();
    this.loadReports();
  }

  viewReport(r: Report): void {
    this.router.navigate(['/reports', r.id]);
  }

  confirmDelete(r: Report): void {
    if (!this.canWrite) {
      return;
    }
    this.confirmation.confirm({
      message: this.t('LAB.DELETE_CONFIRM', { name: r.reportName || String(r.id) }),
      header: this.t('LAB.DELETE'),
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      rejectButtonStyleClass: 'p-button-text',
      acceptLabel: this.t('LAB.DELETE'),
      rejectLabel: this.t('COMMON.CANCEL'),
      accept: () => this.deleteReport(r.id)
    });
  }

  private deleteReport(id: number): void {
    this.reportService.deleteReport(id).subscribe({
      next: () => {
        this.toast.success(this.t('LAB.DELETE_OK'));
        this.loadReports();
      },
      error: err => {
        this.toast.error(err?.error?.message || this.t('LAB.DELETE_ERROR'));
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
