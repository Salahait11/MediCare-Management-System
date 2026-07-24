import { Component, OnInit, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { ConfirmationService } from 'primeng/api';
import { AppointmentService } from '../appointment.service';
import { UserService } from '../../../../user/user.service';
import { AppointmentModel, AppointmentStatus } from '../appointment.model';
import { UserModel } from '../../../../user/user.model';
import { ApiResponse } from '../../../../util/api.response.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { AuthService } from '../../../../security/service/auth.service';
import { EncounterService } from '../../../../features/encounters/services/encounter.service';
import { Router } from '@angular/router';

export type ApptStatusFilter = 'ALL' | 'ASSIGNED' | 'UNASSIGNED' | 'PENDING' | 'CONFIRMED' | 'ARRIVED' | 'WAITING' | 'IN_CONSULTATION' | 'COMPLETED' | 'CANCELLED' | 'NO_SHOW' | 'LATE';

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
    { labelKey: 'APPT.FILTER_UNASSIGNED', value: 'UNASSIGNED' },
    { labelKey: 'APPT.FILTER_PENDING', value: 'PENDING' },
    { labelKey: 'APPT.FILTER_CONFIRMED', value: 'CONFIRMED' },
    { labelKey: 'APPT.FILTER_ARRIVED', value: 'ARRIVED' },
    { labelKey: 'APPT.FILTER_WAITING', value: 'WAITING' },
    { labelKey: 'APPT.FILTER_IN_CONSULTATION', value: 'IN_CONSULTATION' },
    { labelKey: 'APPT.FILTER_COMPLETED', value: 'COMPLETED' },
    { labelKey: 'APPT.FILTER_CANCELLED', value: 'CANCELLED' },
    { labelKey: 'APPT.FILTER_NO_SHOW', value: 'NO_SHOW' },
    { labelKey: 'APPT.FILTER_LATE', value: 'LATE' }
  ];

  readonly rowsPerPageOptions = [5, 10, 20, 50];

  constructor(
    private appointmentService: AppointmentService,
    private userService: UserService,
    private encounterService: EncounterService,
    private toast: ToastService,
    private language: LanguageService,
    private confirmation: ConfirmationService,
    private authService: AuthService,
    private router: Router
  ) {}

  get isPatient(): boolean {
    return this.authService.getStoredUser()?.role === 'PATIENT';
  }

  patients: UserModel[] = [];

  ngOnInit(): void {
    this.loadAppointments();
    this.loadDoctors();
    this.loadPatients();
  }

  loadPatients(): void {
    this.userService.findUsersByRole('PATIENT', { page: 0, size: 500 }).subscribe({
      next: (res: ApiResponse) => {
        if (res?.successful) {
          const list = res.data?.['users'] || res.data?.['PATIENT'];
          if (Array.isArray(list)) {
            this.patients = list;
          }
        }
      }
    });
  }

  resolvePatientId(appt: AppointmentModel): number | null {
    if (appt.requestedBy?.id && appt.requestedBy.role === 'PATIENT') {
      return appt.requestedBy.id;
    }
    if (appt.email) {
      const match = this.patients.find(p => p.email?.toLowerCase() === appt.email.toLowerCase());
      if (match) return match.id;
    }
    if (appt.name) {
      const match = this.patients.find(p => p.name?.toLowerCase() === appt.name.toLowerCase());
      if (match) return match.id;
    }
    return (appt.requestedBy?.role === 'PATIENT' ? appt.requestedBy?.id : null) || (this.patients.length ? this.patients[0].id : null);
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
      case AppointmentStatus.ARRIVED: return 'success';
      case AppointmentStatus.WAITING: return 'info';
      case AppointmentStatus.IN_CONSULTATION: return 'info';
      case AppointmentStatus.CONFIRMED: return 'info';
      case AppointmentStatus.COMPLETED: return 'secondary';
      case AppointmentStatus.CANCELLED: return 'danger';
      case AppointmentStatus.NO_SHOW: return 'danger';
      case AppointmentStatus.LATE: return 'warn';
      case AppointmentStatus.PENDING: return 'warn';
      case AppointmentStatus.URGENT: return 'danger';
      case AppointmentStatus.VERY_URGENT: return 'danger';
      default:
        return this.isAssigned(a) ? 'success' : 'warn';
    }
  }

  statusLabelKey(a: AppointmentModel): string {
    switch (a.status) {
      case AppointmentStatus.ARRIVED: return 'APPT.STATUS_ARRIVED';
      case AppointmentStatus.WAITING: return 'APPT.STATUS_WAITING';
      case AppointmentStatus.IN_CONSULTATION: return 'APPT.STATUS_IN_CONSULTATION';
      case AppointmentStatus.CONFIRMED: return 'APPT.STATUS_CONFIRMED';
      case AppointmentStatus.COMPLETED: return 'APPT.STATUS_COMPLETED';
      case AppointmentStatus.CANCELLED: return 'APPT.STATUS_CANCELLED';
      case AppointmentStatus.NO_SHOW: return 'APPT.STATUS_NO_SHOW';
      case AppointmentStatus.LATE: return 'APPT.STATUS_LATE';
      case AppointmentStatus.PENDING: return 'APPT.STATUS_PENDING';
      case AppointmentStatus.URGENT: return 'APPT.STATUS_URGENT';
      case AppointmentStatus.VERY_URGENT: return 'APPT.STATUS_VERY_URGENT';
      default:
        return this.isAssigned(a) ? 'APPT.STATUS_ASSIGNED' : 'APPT.STATUS_PENDING';
    }
  }

  doctorName(a: AppointmentModel): string {
    return a?.doctor?.name || this.t('APPT.NOT_ASSIGNED');
  }

  startConsultation(appt: AppointmentModel): void {
    const patientId = this.resolvePatientId(appt);
    const doctorId = appt.doctor?.id || this.authService.getStoredUser()?.id;

    if (appt.status !== AppointmentStatus.IN_CONSULTATION) {
      appt.status = AppointmentStatus.IN_CONSULTATION;
      this.appointmentService.updateAppointment(appt).subscribe({
        next: () => {
          this.toast.info('Rendez-vous marqué comme En Consultation');
        }
      });
    }

    if (patientId && doctorId) {
      this.encounterService.createEncounter({
        patientId: patientId,
        doctorId: doctorId,
        appointmentId: appt.id,
        encounterDate: new Date().toISOString(),
        status: 'IN_PROGRESS',
        type: 'INITIAL',
        notes: appt.notes || ''
      }).subscribe({
        next: (res: ApiResponse) => {
          if (res?.successful) {
            this.toast.success('Consultation démarrée avec succès !');
            const createdEncounter = res.data?.['encounter'];
            if (createdEncounter?.id) {
              this.router.navigate(['/encounters/edit', createdEncounter.id]);
            } else {
              this.router.navigate(['/encounters/new'], {
                queryParams: { patientId, doctorId, appointmentId: appt.id }
              });
            }
          } else {
            this.router.navigate(['/encounters/new'], {
              queryParams: { patientId, doctorId, appointmentId: appt.id }
            });
          }
        },
        error: () => {
          this.router.navigate(['/encounters/new'], {
            queryParams: { patientId, doctorId, appointmentId: appt.id }
          });
        }
      });
    } else {
      this.router.navigate(['/encounters/new'], {
        queryParams: { patientId: patientId || null, doctorId: doctorId || null, appointmentId: appt.id }
      });
    }
  }

  goToPrescription(appt: AppointmentModel): void {
    const patientId = appt.requestedBy?.id;
    if (patientId) {
      this.router.navigate(['/prescriptions/create'], { queryParams: { patientId } });
    } else {
      this.router.navigate(['/prescriptions/create']);
    }
  }

  private t(key: string, params?: Record<string, string | number>): string {
    return this.language.instant(key, params);
  }
}
