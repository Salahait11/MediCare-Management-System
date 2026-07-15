import { Component, OnInit, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { ConfirmationService } from 'primeng/api';
import { AppointmentService } from '../appointment.service';
import { UserService } from '../../../../user/user.service';
import { AppointmentModel } from '../appointment.model';
import { UserModel } from '../../../../user/user.model';
import { ApiResponse } from '../../../../util/api.response.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { AuthService } from '../../../../security/service/auth.service';
import { Router } from '@angular/router';

export type ApptStatusFilter = 'ALL' | 'ASSIGNED' | 'UNASSIGNED';

@Component({
  selector: 'app-appointment-list',
  templateUrl: './appointment-list.component.html',
  styleUrls: ['./appointment-list.component.css'],
  providers: [ConfirmationService]
})
export class AppointmentListComponent implements OnInit {
  @ViewChild('dt') table?: Table;

  appointments: AppointmentModel[] = [];
  doctors: UserModel[] = [];
  loading = true;
  error: string | null = null;

  totalRecords = 0;
  pageIndex = 0;
  pageSize = 10;

  globalFilter = '';
  statusFilter: ApptStatusFilter = 'ALL';

  drawerOpen = false;
  editAppointmentId: number | null = null;

  readonly statusOptions: { labelKey: string; value: ApptStatusFilter }[] = [
    { labelKey: 'APPT.FILTER_ALL', value: 'ALL' },
    { labelKey: 'APPT.FILTER_ASSIGNED', value: 'ASSIGNED' },
    { labelKey: 'APPT.FILTER_UNASSIGNED', value: 'UNASSIGNED' }
  ];

  readonly rowsPerPageOptions = [5, 10, 20, 50];

  constructor(
    private appointmentService: AppointmentService,
    private userService: UserService,
    private toast: ToastService,
    private language: LanguageService,
    private confirmation: ConfirmationService,
    private authService: AuthService,
    private router: Router
  ) {}

  get isPatient(): boolean {
    return this.authService.getStoredUser()?.role === 'PATIENT';
  }

  ngOnInit(): void {
    this.loadAppointments();
    this.loadDoctors();
  }

  loadAppointments(page = this.pageIndex, size = this.pageSize): void {
    this.loading = true;
    this.error = null;
    this.pageIndex = page;
    this.pageSize = size;
    this.appointmentService.getAllAppointments({ page, size }).subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.appointments = (response.data?.['appointments'] as AppointmentModel[]) || [];
          this.totalRecords = Number(response.data?.['totalElements'] ?? this.appointments.length);
        } else {
          this.appointments = [];
          this.totalRecords = 0;
          const msg = response?.message || this.t('APPT.LOAD_ERROR');
          if (!/no appointment/i.test(msg || '')) {
            this.error = msg;
          }
        }
        this.loading = false;
      },
      error: err => {
        this.appointments = [];
        this.totalRecords = 0;
        this.error = err?.error?.message || this.t('APPT.LOAD_ERROR');
        this.loading = false;
      }
    });
  }

  onPage(event: { first?: number | null; rows?: number | null }): void {
    const rows = event.rows ?? this.pageSize;
    const first = event.first ?? 0;
    const page = rows > 0 ? Math.floor(first / rows) : 0;
    this.loadAppointments(page, rows);
  }

  loadDoctors(): void {
    this.userService.findUsersByRole('DOCTOR', { page: 0, size: 100 }).subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.doctors = (response.data?.['users'] as UserModel[]) || [];
        }
      },
      error: () => {
        /* non-blocking */
      }
    });
  }

  get filteredAppointments(): AppointmentModel[] {
    let list = this.appointments;

    if (this.statusFilter === 'ASSIGNED') {
      list = list.filter(a => this.isAssigned(a));
    } else if (this.statusFilter === 'UNASSIGNED') {
      list = list.filter(a => !this.isAssigned(a));
    }

    const q = (this.globalFilter || '').trim().toLowerCase();
    if (q) {
      list = list.filter(a => {
        const hay = [
          a.name,
          a.email,
          a.phone,
          a.notes,
          a.doctor?.name,
          a.date ? String(a.date) : '',
          a.time
        ]
          .filter(Boolean)
          .join(' ')
          .toLowerCase();
        return hay.includes(q);
      });
    }
    return list;
  }

  isAssigned(a: AppointmentModel): boolean {
    return !!(a?.doctor && a.doctor.id);
  }

  openCreate(): void {
    if (this.isPatient) {
      this.router.navigate(['/doappointment']);
    } else {
      this.editAppointmentId = null;
      this.drawerOpen = true;
    }
  }

  openEdit(appt: AppointmentModel): void {
    this.editAppointmentId = appt.id;
    this.drawerOpen = true;
  }

  closeDrawer(): void {
    this.drawerOpen = false;
    this.editAppointmentId = null;
  }

  onFormSaved(): void {
    this.closeDrawer();
    this.loadAppointments();
  }

  confirmDelete(appt: AppointmentModel): void {
    this.confirmation.confirm({
      message: this.t('APPT.DELETE_CONFIRM', { name: appt.name || String(appt.id) }),
      header: this.t('APPT.DELETE'),
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      rejectButtonStyleClass: 'p-button-text',
      acceptLabel: this.t('APPT.DELETE'),
      rejectLabel: this.t('COMMON.CANCEL'),
      accept: () => this.deleteAppointment(appt.id)
    });
  }

  private deleteAppointment(id: number): void {
    this.appointmentService.deleteAppointment(id).subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.toast.success(response.message || this.t('APPT.DELETE_OK'));
          this.loadAppointments();
        } else {
          this.toast.error(response?.message || this.t('APPT.DELETE_ERROR'));
        }
      },
      error: err => {
        this.toast.error(err?.error?.message || this.t('APPT.DELETE_ERROR'));
      }
    });
  }

  clearFilters(): void {
    this.globalFilter = '';
    this.statusFilter = 'ALL';
    this.table?.clear();
  }

  statusSeverity(a: AppointmentModel): any {
    switch (a.status) {
      case 'ARRIVED': return 'success';
      case 'CONFIRMED': return 'info';
      case 'COMPLETED': return 'secondary';
      case 'CANCELLED': return 'danger';
      case 'PENDING': return 'warn';
      default:
        return this.isAssigned(a) ? 'success' : 'warn';
    }
  }

  statusLabelKey(a: AppointmentModel): string {
    switch (a.status) {
      case 'ARRIVED': return 'APPT.STATUS_ARRIVED';
      case 'CONFIRMED': return 'APPT.STATUS_CONFIRMED';
      case 'COMPLETED': return 'APPT.STATUS_COMPLETED';
      case 'CANCELLED': return 'APPT.STATUS_CANCELLED';
      case 'PENDING': return 'APPT.STATUS_PENDING';
      default:
        return this.isAssigned(a) ? 'APPT.STATUS_ASSIGNED' : 'APPT.STATUS_PENDING';
    }
  }

  doctorName(a: AppointmentModel): string {
    return a?.doctor?.name || this.t('APPT.NOT_ASSIGNED');
  }

  private t(key: string, params?: Record<string, string | number>): string {
    return this.language.instant(key, params);
  }
}
