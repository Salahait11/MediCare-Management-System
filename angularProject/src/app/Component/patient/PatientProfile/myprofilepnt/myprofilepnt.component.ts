import { Component, OnInit } from '@angular/core';
import { NgForm } from '@angular/forms';
import { AuthService } from '../../../../security/service/auth.service';
import { UserService } from '../../../../user/user.service';
import { UserModel } from '../../../../user/user.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { ApiResponse } from '../../../../util/api.response.model';
import { environment } from '../../../../../environments/environment';
import { AppointmentService, PageQuery } from '../../../receptionist/appointment/appointment.service';
import { PrescriptionService } from '../../../doctor/prescription/prescription.service';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-myprofilepnt',
  templateUrl: './myprofilepnt.component.html',
  styleUrls: ['./myprofilepnt.component.css']
})
export class MyprofilepntComponent implements OnInit {
  user: UserModel | null = null;
  loading = true;
  error: string | null = null;

  drawerOpen = false;
  editUser: UserModel = new UserModel();
  saving = false;
  submitted = false;
  formError: string | null = null;

  activeTab = 0;
  loadingData = false;

  recentAppointments: any[] = [];
  upcomingAppointments: any[] = [];
  prescriptions: any[] = [];
  totalAppointments = 0;
  totalPrescriptions = 0;

  readonly genderOptions = [
    { label: 'Male', value: 'male' },
    { label: 'Female', value: 'female' },
    { label: 'Other', value: 'other' }
  ];

  readonly langOptions = [
    { label: 'Français', value: 'fr' },
    { label: 'English', value: 'en' }
  ];

  constructor(
    private authService: AuthService,
    private userService: UserService,
    private toast: ToastService,
    private language: LanguageService,
    private appointmentService: AppointmentService,
    private prescriptionService: PrescriptionService
  ) {}

  ngOnInit(): void {
    this.loadProfile();
  }

  loadProfile(): void {
    this.loading = true;
    this.error = null;
    const stored = this.authService.getStoredUser();
    if (!stored?.id) {
      this.user = null;
      this.error = this.t('PROFILE.LOAD_ERROR');
      this.loading = false;
      return;
    }

    this.userService.findById(stored.id).subscribe({
      next: (res: ApiResponse) => {
        if (res?.successful && (res.data?.['user'] || res.data?.user)) {
          const raw = (res.data['user'] || res.data.user) as UserModel;
          this.user = { ...new UserModel(), ...raw };
          this.authService.updateSessionUser(this.user);
        } else {
          this.user = { ...stored };
          if (!res?.successful) {
            this.error = res?.message || null;
          }
        }
        this.loading = false;
        this.loadPortalData(stored.id);
      },
      error: err => {
        this.user = stored ? { ...stored } : null;
        this.error = err?.error?.message || this.t('PROFILE.LOAD_ERROR');
        this.loading = false;
      }
    });
  }

  private loadPortalData(userId: number): void {
    this.loadingData = true;
    forkJoin({
      appointments: this.appointmentService.getAppointmentsByUserId(userId),
      prescriptions: this.prescriptionService.getPrescriptionsByPatient(userId)
    }).subscribe({
      next: ({ appointments, prescriptions }) => {
        const allAppts = this.extractList(appointments, 'appointments');
        const now = new Date();
        this.upcomingAppointments = allAppts
          .filter((a: any) => new Date(a.date) >= now && a.status !== 'CANCELLED' && a.status !== 'COMPLETED')
          .slice(0, 5);
        this.recentAppointments = allAppts
          .filter((a: any) => a.status === 'COMPLETED' || new Date(a.date) < now)
          .slice(0, 5);
        this.totalAppointments = allAppts.length;

        const rxList = this.extractList(prescriptions, 'prescriptions');
        this.prescriptions = rxList.slice(0, 5);
        this.totalPrescriptions = rxList.length;

        this.loadingData = false;
      },
      error: () => {
        this.loadingData = false;
      }
    });
  }

  private extractList(res: ApiResponse, key: string): any[] {
    if (res?.successful && res.data?.[key]) {
      return Array.isArray(res.data[key]) ? res.data[key] : [];
    }
    return [];
  }

  avatarUrl(user: UserModel | null): string {
    if (!user?.image) {
      return 'assets/img/user.jpg';
    }
    if (user.image.startsWith('http') || user.image.startsWith('assets/')) {
      return user.image;
    }
    // Backend stores paths like "imagesDir/xxx.jpg"
    const base = environment.apiBaseUrl?.replace(/\/$/, '') || '';
    return `${base}/${user.image.replace(/^\/+/, '')}`;
  }

  openEdit(): void {
    if (!this.user) {
      return;
    }
    this.editUser = { ...this.user, password: '' as any };
    this.submitted = false;
    this.formError = null;
    this.drawerOpen = true;
  }

  closeDrawer(): void {
    this.drawerOpen = false;
    this.formError = null;
  }

  save(form: NgForm): void {
    this.submitted = true;
    this.formError = null;
    if (form.invalid || !this.editUser?.id) {
      this.toast.warning(this.t('USER.VALIDATION_REQUIRED'));
      return;
    }

    this.saving = true;
    const payload = { ...this.editUser } as UserModel;
    if (!payload.password) {
      payload.password = '' as any;
    }

    this.userService.updateUser(payload).subscribe({
      next: (res: ApiResponse) => {
        this.saving = false;
        if (res?.successful) {
          const updated = (res.data?.['user'] || res.data?.user || payload) as UserModel;
          // Don't keep password in session
          const sessionUser = { ...updated, password: undefined as any };
          this.authService.updateSessionUser(sessionUser);
          this.user = sessionUser;
          this.toast.success(res.message || this.t('PROFILE.SAVE_OK'));
          this.closeDrawer();
          this.loadProfile();
        } else {
          this.formError = res?.message || this.t('PROFILE.SAVE_ERROR');
          this.toast.error(this.formError!);
        }
      },
      error: err => {
        this.saving = false;
        this.formError = err?.error?.message || this.t('PROFILE.SAVE_ERROR');
        this.toast.error(this.formError!);
      }
    });
  }

  invalid(form: NgForm, name: string): boolean {
    const c = form.controls[name];
    return !!(this.submitted && c && c.invalid);
  }

  private t(key: string): string {
    return this.language.instant(key);
  }

  statusSeverity(status: string): string {
    const map: Record<string, string> = {
      PENDING: 'warn', CONFIRMED: 'info', ARRIVED: 'info', WAITING: 'warn',
      IN_CONSULTATION: 'success', COMPLETED: 'success', CANCELLED: 'danger',
      NO_SHOW: 'danger', LATE: 'warn'
    };
    return map[status] || 'secondary';
  }

  statusLabel(status: string): string {
    const key = `APPT.STATUS_${status}`;
    const label = this.t(key);
    return label !== key ? label : status;
  }

  formatDate(d: any): string {
    if (!d) return '—';
    return new Date(d).toLocaleDateString(this.language.currentLang === 'fr' ? 'fr-FR' : 'en-US', {
      year: 'numeric', month: 'short', day: 'numeric'
    });
  }

  get allergies(): string[] {
    return [];
  }

  get medicalHistory(): string[] {
    return [];
  }
}
