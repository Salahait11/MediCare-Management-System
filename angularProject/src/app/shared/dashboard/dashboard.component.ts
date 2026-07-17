import { Component, OnDestroy, OnInit } from '@angular/core';
import {
  ChartSeries,
  DashboardCharts,
  DashboardKpis,
  DashboardService
} from './dashboard.service';
import { AuthService } from '../../security/service/auth.service';
import { Role } from '../../user/user.model';
import { Router } from '@angular/router';
import { LanguageService } from '../../core/language.service';
import { ThemeService } from '../../core/theme.service';
import { Subscription } from 'rxjs';
import { AppointmentService } from '../../Component/receptionist/appointment/appointment.service';
import { AppointmentModel } from '../../Component/receptionist/appointment/appointment.model';
import { NotificationService, NotificationItem } from '../../core/notification.service';

export interface KpiCard {
  key: string;
  labelKey: string;
  value: string | number;
  icon: string;
  tone: 'primary' | 'info' | 'success' | 'warning' | 'danger';
  link?: string;
}

export interface AdminHealthCard {
  key: string;
  labelKey: string;
  value: string | number;
  icon: string;
  tone: 'primary' | 'info' | 'success' | 'warning' | 'danger';
  link?: string;
}

export interface AdminPendingAction {
  icon: string;
  messageKey: string;
  messageParams?: Record<string, string | number>;
  link: string;
  tone: 'warning' | 'danger' | 'info' | 'success';
}

export interface AdminActivityItem {
  icon: string;
  messageKey: string;
  messageParams?: Record<string, string | number>;
  time: string;
  tone: 'primary' | 'info' | 'success' | 'warning' | 'danger';
}

export interface AdminQuickAction {
  labelKey: string;
  icon: string;
  path: string;
  tone: 'primary' | 'info' | 'success' | 'warning';
}

export interface DoctorQuickAction {
  labelKey: string;
  icon: string;
  path: string;
  tone: 'primary' | 'info' | 'success' | 'warning';
}

export interface NurseTaskItem {
  icon: string;
  labelKey: string;
  labelParams?: Record<string, string | number>;
  time: string;
  status: 'pending' | 'in-progress' | 'done';
  link: string;
}

export interface NurseQuickAction {
  labelKey: string;
  icon: string;
  path: string;
  tone: 'primary' | 'info' | 'success' | 'warning';
}

export interface ReceptionistCheckInItem {
  appointment: AppointmentModel;
  canCheckIn: boolean;
}

export interface ReceptionistQuickAction {
  labelKey: string;
  icon: string;
  path: string;
  tone: 'primary' | 'info' | 'success' | 'warning';
}

export interface PharmacistStockAlert {
  name: string;
  currentStock: number;
  threshold: number;
}

export interface PharmacistQuickAction {
  labelKey: string;
  icon: string;
  path: string;
  tone: 'primary' | 'info' | 'success' | 'warning';
}

export interface LabTestQueueItem {
  id: number;
  testName: string;
  patientName: string;
  status: 'pending' | 'in_progress' | 'completed' | 'review';
  requestedDate: string;
  isStat?: boolean;
}

export interface LabQuickAction {
  labelKey: string;
  icon: string;
  path: string;
  tone: 'primary' | 'info' | 'success' | 'warning' | 'danger';
}

export interface PatientNextAppointment {
  appointment: AppointmentModel;
  timeUntil: string;
}

export interface PatientQuickAction {
  labelKey: string;
  icon: string;
  path: string;
  tone: 'primary' | 'info' | 'success' | 'warning';
}

export interface DashboardChartView {
  id: string;
  titleKey: string;
  type: 'bar' | 'line' | 'doughnut' | 'pie';
  data: any;
  options: any;
}

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit, OnDestroy {
  loading = true;
  error: string | null = null;
  kpis: DashboardKpis | null = null;
  chartsRaw: DashboardCharts | null = null;
  cards: KpiCard[] = [];
  quickLinks: { labelKey: string; path: string; icon: string }[] = [];
  chartViews: DashboardChartView[] = [];
  role: string | null = null;
  userName = '';
  todayAppointments: AppointmentModel[] = [];
  todayStats = { pending: 0, confirmed: 0, arrived: 0, completed: 0, cancelled: 0, late: 0, total: 0 };

  adminHealthCards: AdminHealthCard[] = [];
  adminPendingActions: AdminPendingAction[] = [];
  adminActivityFeed: AdminActivityItem[] = [];
  adminQuickActions: AdminQuickAction[] = [];
  adminNotifications: NotificationItem[] = [];

  doctorNextPatient: AppointmentModel | null = null;
  doctorQueue: AppointmentModel[] = [];
  doctorPendingActions: AdminPendingAction[] = [];
  doctorQuickActions: DoctorQuickAction[] = [];
  doctorNotifications: NotificationItem[] = [];

  nurseSummary = { arrived: 0, waiting: 0, inConsultation: 0, completed: 0 };
  nurseAssignedPatients: AppointmentModel[] = [];
  nurseTasks: NurseTaskItem[] = [];
  nurseQuickActions: NurseQuickAction[] = [];
  nurseNotifications: NotificationItem[] = [];

  receptionistStats = { todayAppts: 0, checkedIn: 0, inProgress: 0, pending: 0 };
  receptionistCheckInQueue: ReceptionistCheckInItem[] = [];
  receptionistQuickActions: ReceptionistQuickAction[] = [];
  receptionistNotifications: NotificationItem[] = [];

  pharmacistStats = { pendingRx: 0, lowStock: 0, dispensed: 0, bills: 0 };
  pharmacistStockAlerts: PharmacistStockAlert[] = [];
  pharmacistQuickActions: PharmacistQuickAction[] = [];
  pharmacistNotifications: NotificationItem[] = [];

  labStats = { statOrders: 0, pendingTests: 0, completedToday: 0, totalReports: 0 };
  labTestQueue: LabTestQueueItem[] = [];
  labQuickActions: LabQuickAction[] = [];
  labNotifications: NotificationItem[] = [];

  patientNextAppointment: PatientNextAppointment | null = null;
  patientAppointments: AppointmentModel[] = [];
  patientQuickActions: PatientQuickAction[] = [];
  patientNotifications: NotificationItem[] = [];

  currentLayout: 'admin' | 'doctor' | 'nurse' | 'receptionist' | 'pharmacist' | 'lab' | 'patient' | 'default' = 'default';

  private subs = new Subscription();

  constructor(
    private dashboardService: DashboardService,
    private authService: AuthService,
    private router: Router,
    private languageService: LanguageService,
    private theme: ThemeService,
    private appointmentService: AppointmentService,
    private notificationService: NotificationService
  ) {}

  ngOnInit(): void {
    const user = this.authService.getStoredUser();
    this.role = user?.role ? String(user.role) : null;
    this.userName = user?.name || '';
    this.updateLayout();
    this.load();
    this.subs.add(
      this.languageService.dict$.subscribe(() => {
        if (this.chartsRaw && !this.loading) {
          this.buildCharts();
        }
      })
    );
    this.subs.add(
      this.theme.theme$.subscribe(() => {
        if (this.chartsRaw && !this.loading) {
          this.buildCharts();
        }
      })
    );
    this.subscribeRoleNotifications();
    this.subs.add(
      this.authService.currentUser$.subscribe(user => {
        const newRole = user?.role ? String(user.role) : null;
        if (newRole && newRole !== this.role) {
          this.role = newRole;
          this.userName = user?.name || this.userName;
          this.updateLayout();
          this.load();
        }
      })
    );
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  private subscribeRoleNotifications(): void {
    this.subs.add(
      this.notificationService.notifications$.subscribe(items => {
        const top = items.slice(0, 6);
        this.adminNotifications = top;
        this.doctorNotifications = items.slice(0, 5);
        this.nurseNotifications = items.slice(0, 5);
        this.receptionistNotifications = items.slice(0, 5);
        this.pharmacistNotifications = items.slice(0, 5);
        this.labNotifications = items.slice(0, 5);
        this.patientNotifications = items.slice(0, 5);
      })
    );
  }

  load(): void {
    this.loading = true;
    this.error = null;
    this.loadTodayAppointments();
    this.dashboardService.getKpis().subscribe({
      next: res => {
        if (res?.successful && res.data?.['kpis']) {
          this.kpis = res.data['kpis'] as DashboardKpis;
          this.chartsRaw = (res.data['charts'] as DashboardCharts) || null;
          this.role = this.kpis.role || this.role;
          this.userName = this.kpis.userName || this.userName;
          this.updateLayout();
          this.buildCards();
          this.buildQuickLinks();
          this.buildCharts();
          switch (this.currentLayout) {
            case 'admin':         this.buildAdminSections(); break;
            case 'doctor':        this.buildDoctorSections(); break;
            case 'nurse':         this.buildNurseSections(); break;
            case 'receptionist':  this.buildReceptionistSections(); break;
            case 'pharmacist':    this.buildPharmacistSections(); break;
            case 'lab':           this.buildLabSections(); break;
            case 'patient':       this.buildPatientSections(); break;
          }
        } else {
          this.error = res?.message || 'KPI error';
          this.chartViews = [];
        }
        this.loading = false;
      },
      error: err => {
        this.error = err?.error?.message || 'Cannot load KPIs';
        this.loading = false;
        this.chartViews = [];
      }
    });
  }

  private loadTodayAppointments(): void {
    const role = (this.role || '').toUpperCase();
    if (role !== Role.RECEPTIONIST && role !== Role.DOCTOR && role !== Role.ADMIN && role !== Role.NURSE) {
      this.todayAppointments = [];
      return;
    }
    this.appointmentService.getAllAppointments({ page: 0, size: 500 }).subscribe({
      next: res => {
        if (res?.successful && res.data?.['appointments']) {
          const all = res.data['appointments'] as AppointmentModel[];
          const todayStr = this.formatDateStr(new Date());
          const user = this.authService.getStoredUser();

          let todays = all.filter(a => this.formatDateStr(new Date(a.date)) === todayStr);

          if (role === Role.DOCTOR && user?.id) {
            todays = todays.filter(a => a.doctor?.id === user.id);
          }

          todays.sort((a, b) => (a.time || '').localeCompare(b.time || ''));

          const now = new Date();
          const nowH = now.getHours();
          const nowM = now.getMinutes();

          this.todayAppointments = todays.slice(0, 20);
          this.todayStats = {
            pending:   todays.filter(a => a.status === 'PENDING').length,
            confirmed: todays.filter(a => a.status === 'CONFIRMED' && !this.isLate(a, nowH, nowM)).length,
            arrived:   todays.filter(a => a.status === 'ARRIVED').length,
            completed: todays.filter(a => a.status === 'COMPLETED').length,
            cancelled: todays.filter(a => a.status === 'CANCELLED').length,
            late:      todays.filter(a => a.status === 'CONFIRMED' && this.isLate(a, nowH, nowM)).length,
            total:     todays.length
          };
        }
      }
    });
  }

  private formatDateStr(d: Date): string {
    return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
  }

  private isLate(a: AppointmentModel, nowH: number, nowM: number): boolean {
    if (!a.time) return false;
    const [h, m] = a.time.split(':').map(Number);
    return h < nowH || (h === nowH && m <= nowM);
  }

  private buildCards(): void {
    if (!this.kpis) {
      this.cards = [];
      return;
    }
    const k = this.kpis;
    const role = (this.role || '').toUpperCase();

    switch (role) {
      case Role.ADMIN:
        this.cards = [
          c('users', 'KPI.USERS', k.usersTotal, 'fa-users', 'primary', '/user-list'),
          c('doctors', 'KPI.DOCTORS', k.doctors, 'fa-user-md', 'info'),
          c('patients', 'KPI.PATIENTS', k.patients, 'fa-heartbeat', 'success'),
          c('appointments', 'KPI.APPOINTMENTS', k.appointments, 'fa-calendar', 'primary', '/appointment-list'),
          c('revenue', 'KPI.REVENUE', formatMad(k.revenueMad), 'fa-money', 'success', '/medicine-bill-list'),
          c('lowStock', 'KPI.LOW_STOCK', k.lowStock, 'fa-exclamation-triangle', 'warning', '/medicines'),
          c('departments', 'KPI.DEPARTMENTS', k.departments, 'fa-hospital-o', 'info', '/departments'),
          c('reports', 'KPI.REPORTS', k.reports, 'fa-flask', 'info', '/reports')
        ];
        break;
      case Role.DOCTOR:
        this.cards = [
          c('myAppt', 'KPI.MY_APPOINTMENTS', k.myAppointments ?? 0, 'fa-calendar', 'primary', '/appointment-list'),
          c('myRx', 'KPI.MY_PRESCRIPTIONS', k.myPrescriptions ?? 0, 'fa-file-text-o', 'success', '/prescriptions'),
          c('patients', 'KPI.PATIENTS', k.patients, 'fa-heartbeat', 'info'),
          c('medicines', 'KPI.MEDICINES', k.medicines, 'fa-medkit', 'info', '/medicines'),
          c('reports', 'KPI.REPORTS', k.reports, 'fa-flask', 'primary', '/reports'),
          c('tests', 'KPI.TESTS', k.tests, 'fa-stethoscope', 'info', '/tests')
        ];
        break;
      case Role.PHARMACIST:
        this.cards = [
          c('medicines', 'KPI.MEDICINES', k.medicines, 'fa-medkit', 'primary', '/medicines'),
          c('lowStock', 'KPI.LOW_STOCK', k.lowStock, 'fa-exclamation-triangle', 'warning', '/medicines'),
          c('stock', 'KPI.STOCK_UNITS', k.totalStockUnits, 'fa-cubes', 'info'),
          c('bills', 'KPI.BILLS', k.bills, 'fa-file-text', 'success', '/medicine-bill-list'),
          c('revenue', 'KPI.REVENUE', formatMad(k.revenueMad), 'fa-money', 'success'),
          c('pending', 'KPI.PENDING_BILLS', k.pendingBills, 'fa-clock-o', 'warning', '/medicine-bill-list'),
          c('myBills', 'KPI.MY_BILLS', k.myBills ?? 0, 'fa-user', 'info')
        ];
        break;
      case Role.LAB:
        this.cards = [
          c('tests', 'KPI.TESTS', k.tests, 'fa-stethoscope', 'primary', '/tests'),
          c('reports', 'KPI.REPORTS', k.reports, 'fa-flask', 'success', '/reports'),
          c('patients', 'KPI.PATIENTS', k.patients, 'fa-heartbeat', 'info'),
          c('doctors', 'KPI.DOCTORS', k.doctors, 'fa-user-md', 'info')
        ];
        break;
      case Role.RECEPTIONIST:
        this.cards = [
          c('appointments', 'KPI.APPOINTMENTS', k.appointments, 'fa-calendar', 'primary', '/appointment-list'),
          c('open', 'KPI.OPEN_APPOINTMENTS', k.openAppointments ?? k.appointments, 'fa-calendar-check-o', 'warning', '/appointment-list'),
          c('doctors', 'KPI.DOCTORS', k.doctors, 'fa-user-md', 'info'),
          c('patients', 'KPI.PATIENTS', k.patients, 'fa-heartbeat', 'success'),
          c('departments', 'KPI.DEPARTMENTS', k.departments, 'fa-hospital-o', 'info', '/departments')
        ];
        break;
      case Role.NURSE:
        this.cards = [
          c('appointments', 'KPI.APPOINTMENTS', k.appointments, 'fa-calendar', 'primary', '/appointment-list'),
          c('patients', 'KPI.PATIENTS', k.patients, 'fa-heartbeat', 'success'),
          c('doctors', 'KPI.DOCTORS', k.doctors, 'fa-user-md', 'info'),
          c('departments', 'KPI.DEPARTMENTS', k.departments, 'fa-hospital-o', 'info')
        ];
        break;
      case Role.PATIENT:
        this.cards = [
          c('myAppt', 'KPI.MY_APPOINTMENTS', k.myAppointments ?? 0, 'fa-calendar', 'primary', '/appointment-list'),
          c('myRx', 'KPI.MY_PRESCRIPTIONS', k.myPrescriptions ?? 0, 'fa-file-text-o', 'info', '/prescriptions'),
          c('myReports', 'KPI.MY_REPORTS', k.myReports ?? 0, 'fa-flask', 'success', '/reports'),
          c('myBills', 'KPI.MY_BILLS', k.myBills ?? 0, 'fa-money', 'warning', '/medicine-bill-list')
        ];
        break;
      default:
        this.cards = [
          c('appointments', 'KPI.APPOINTMENTS', k.appointments, 'fa-calendar', 'primary'),
          c('users', 'KPI.USERS', k.usersTotal, 'fa-users', 'info')
        ];
    }
  }

  private buildQuickLinks(): void {
    const role = (this.role || '').toUpperCase();
    const map: Record<string, { labelKey: string; path: string; icon: string }[]> = {
      ADMIN: [
        { labelKey: 'MENU.USERS', path: '/user-list', icon: 'fa-users' },
        { labelKey: 'MENU.APPOINTMENT', path: '/appointment-list', icon: 'fa-calendar' },
        { labelKey: 'MENU.MEDICINES', path: '/medicines', icon: 'fa-medkit' },
        { labelKey: 'MENU.DEPARTMENTS', path: '/departments', icon: 'fa-hospital-o' }
      ],
      DOCTOR: [
        { labelKey: 'MENU.APPOINTMENT', path: '/appointment-list', icon: 'fa-calendar' },
        { labelKey: 'MENU.PRESCRIPTION', path: '/prescriptions', icon: 'fa-file-text' },
        { labelKey: 'MENU.REPORTS', path: '/reports', icon: 'fa-flask' }
      ],
      PHARMACIST: [
        { labelKey: 'MENU.MEDICINES', path: '/medicines', icon: 'fa-medkit' },
        { labelKey: 'MENU.MEDICINE_BILLS', path: '/medicine-bill-list', icon: 'fa-list' },
        { labelKey: 'MENU.MANUFACTURERS', path: '/manufacturers', icon: 'fa-industry' }
      ],
      LAB: [
        { labelKey: 'MENU.TESTS', path: '/tests', icon: 'fa-flask' },
        { labelKey: 'MENU.REPORTS', path: '/reports', icon: 'fa-list' }
      ],
      RECEPTIONIST: [
        { labelKey: 'MENU.APPOINTMENT', path: '/appointment-list', icon: 'fa-calendar' },
        { labelKey: 'MENU.DEPARTMENTS', path: '/departments', icon: 'fa-hospital-o' },
        { labelKey: 'MENU.PROFILE', path: '/receptionist-profile', icon: 'fa-user' }
      ],
      NURSE: [
        { labelKey: 'MENU.APPOINTMENT', path: '/appointment-list', icon: 'fa-calendar' },
        { labelKey: 'MENU.PRESCRIPTION', path: '/prescriptions', icon: 'fa-file-text-o' },
        { labelKey: 'MENU.PROFILE', path: '/nurseprofile', icon: 'fa-user' }
      ],
      PATIENT: [
        { labelKey: 'MENU.APPOINTMENT', path: '/appointment-list', icon: 'fa-calendar' },
        { labelKey: 'MENU.PRESCRIPTION', path: '/prescriptions', icon: 'fa-file-text-o' },
        { labelKey: 'MENU.REPORTS', path: '/reports', icon: 'fa-flask' }
      ]
    };
    this.quickLinks = map[role] || [];
  }

  /**
   * Phase C — pick 2–3 charts per role from API series only.
   */
  private buildCharts(): void {
    const raw = this.chartsRaw;
    if (!raw) {
      this.chartViews = [];
      return;
    }
    const role = (this.role || '').toUpperCase();
    const views: DashboardChartView[] = [];

    const pushLine = (id: string, titleKey: string, series?: ChartSeries, datasetLabelKey?: string) => {
      if (!series?.labels?.length) {
        return;
      }
      views.push({
        id,
        titleKey,
        type: 'line',
        data: this.lineData(series, datasetLabelKey || titleKey),
        options: this.cartesianOptions()
      });
    };

    const pushBar = (id: string, titleKey: string, series?: ChartSeries, datasetLabelKey?: string) => {
      if (!series?.labels?.length) {
        return;
      }
      views.push({
        id,
        titleKey,
        type: 'bar',
        data: this.barData(series, datasetLabelKey || titleKey),
        options: this.cartesianOptions()
      });
    };

    const pushDoughnut = (
      id: string,
      titleKey: string,
      series?: ChartSeries,
      labelMap?: (label: string) => string
    ) => {
      if (!series?.labels?.length) {
        return;
      }
      views.push({
        id,
        titleKey,
        type: 'doughnut',
        data: this.doughnutData(series, labelMap),
        options: this.doughnutOptions()
      });
    };

    switch (role) {
      case Role.ADMIN:
        pushLine('appt', 'CHART.APPOINTMENTS_MONTH', raw.appointmentsByMonth, 'KPI.APPOINTMENTS');
        pushDoughnut('roles', 'CHART.USERS_BY_ROLE', raw.usersByRole, l => this.roleLabel(l));
        pushBar('rev', 'CHART.REVENUE_MONTH', raw.revenueByMonth, 'KPI.REVENUE');
        break;
      case Role.DOCTOR:
        pushLine('appt', 'CHART.MY_APPOINTMENTS_MONTH', raw.appointmentsByMonth, 'KPI.MY_APPOINTMENTS');
        pushBar('rx', 'CHART.PRESCRIPTIONS_MONTH', raw.prescriptionsByMonth, 'KPI.PRESCRIPTIONS');
        pushDoughnut('act', 'CHART.ACTIVITY', raw.activitySnapshot, l => this.activityLabel(l));
        break;
      case Role.PHARMACIST:
        pushBar('rev', 'CHART.REVENUE_MONTH', raw.revenueByMonth, 'KPI.REVENUE');
        pushDoughnut('stock', 'CHART.STOCK_HEALTH', raw.stockHealth, l => this.stockLabel(l));
        pushBar('act', 'CHART.ACTIVITY', raw.activitySnapshot, 'CHART.ACTIVITY');
        break;
      case Role.LAB:
        pushDoughnut('act', 'CHART.ACTIVITY', raw.activitySnapshot, l => this.activityLabel(l));
        pushBar('staff', 'CHART.STAFF_BY_DEPT', raw.staffByDepartment);
        pushDoughnut('roles', 'CHART.USERS_BY_ROLE', raw.usersByRole, l => this.roleLabel(l));
        break;
      case Role.RECEPTIONIST:
      case Role.NURSE:
        pushLine('appt', 'CHART.APPOINTMENTS_MONTH', raw.appointmentsByMonth, 'KPI.APPOINTMENTS');
        pushBar('staff', 'CHART.STAFF_BY_DEPT', raw.staffByDepartment);
        pushDoughnut('roles', 'CHART.USERS_BY_ROLE', raw.usersByRole, l => this.roleLabel(l));
        break;
      case Role.PATIENT:
        pushLine('appt', 'CHART.MY_APPOINTMENTS_MONTH', raw.appointmentsByMonth, 'KPI.MY_APPOINTMENTS');
        pushDoughnut('act', 'CHART.MY_ACTIVITY', raw.activitySnapshot, l => this.activityLabel(l));
        pushBar('rx', 'CHART.PRESCRIPTIONS_MONTH', raw.prescriptionsByMonth, 'KPI.PRESCRIPTIONS');
        break;
      default:
        pushLine('appt', 'CHART.APPOINTMENTS_MONTH', raw.appointmentsByMonth, 'KPI.APPOINTMENTS');
        pushDoughnut('act', 'CHART.ACTIVITY', raw.activitySnapshot, l => this.activityLabel(l));
    }

    // Cap at 3 charts
    this.chartViews = views.slice(0, 3);
  }

  private lineData(series: ChartSeries, datasetLabelKey: string): any {
    const labels = series.labels.map(l => this.formatMonthLabel(l));
    return {
      labels,
      datasets: [
        {
          label: this.t(datasetLabelKey),
          data: series.values.map(v => Number(v) || 0),
          fill: true,
          tension: 0.35,
          borderColor: '#0d9488',
          backgroundColor: 'rgba(13, 148, 136, 0.15)',
          pointBackgroundColor: '#0d9488',
          pointRadius: 4
        }
      ]
    };
  }

  private barData(series: ChartSeries, datasetLabelKey: string): any {
    const labels = series.labels.map(l => {
      if (/^\d{4}-\d{2}$/.test(l)) {
        return this.formatMonthLabel(l);
      }
      return this.activityLabel(l) || this.roleLabel(l) || l;
    });
    const palette = this.palette(labels.length);
    return {
      labels,
      datasets: [
        {
          label: this.t(datasetLabelKey),
          data: series.values.map(v => Number(v) || 0),
          backgroundColor: palette,
          borderRadius: 6,
          maxBarThickness: 42
        }
      ]
    };
  }

  private doughnutData(series: ChartSeries, labelMap?: (label: string) => string): any {
    const labels = series.labels.map(l => (labelMap ? labelMap(l) : l));
    const values = series.values.map(v => Number(v) || 0);
    return {
      labels,
      datasets: [
        {
          data: values,
          backgroundColor: this.palette(labels.length),
          borderWidth: 0,
          hoverOffset: 6
        }
      ]
    };
  }

  private cartesianOptions(): any {
    const dark = this.theme.isDark;
    const tick = dark ? '#94a3b8' : '#64748b';
    const grid = dark ? 'rgba(148, 163, 184, 0.15)' : 'rgba(148, 163, 184, 0.25)';
    return {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: {
          labels: { color: tick, boxWidth: 12, font: { size: 11 } }
        }
      },
      scales: {
        x: {
          ticks: { color: tick, maxRotation: 0, autoSkip: true },
          grid: { color: grid }
        },
        y: {
          beginAtZero: true,
          ticks: { color: tick, precision: 0 },
          grid: { color: grid }
        }
      }
    };
  }

  private doughnutOptions(): any {
    const dark = this.theme.isDark;
    const tick = dark ? '#94a3b8' : '#64748b';
    return {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: {
          position: 'bottom',
          labels: { color: tick, boxWidth: 12, font: { size: 11 }, padding: 12 }
        }
      }
    };
  }

  private palette(n: number): string[] {
    const base = [
      '#0d9488',
      '#2dd4bf',
      '#0f766e',
      '#5eead4',
      '#115e59',
      '#99f6e4',
      '#134e4a',
      '#14b8a6'
    ];
    const out: string[] = [];
    for (let i = 0; i < n; i++) {
      out.push(base[i % base.length]);
    }
    return out;
  }

  private formatMonthLabel(ym: string): string {
    if (!/^\d{4}-\d{2}$/.test(ym)) {
      return ym;
    }
    const [y, m] = ym.split('-').map(Number);
    const locale = this.languageService.currentLang === 'en' ? 'en-GB' : 'fr-MA';
    try {
      return new Intl.DateTimeFormat(locale, { month: 'short', year: '2-digit' }).format(
        new Date(y, m - 1, 1)
      );
    } catch {
      return ym;
    }
  }

  private roleLabel(code: string): string {
    const key = `ROLE.${code}`;
    const translated = this.t(key);
    return translated === key ? code : translated;
  }

  private activityLabel(code: string): string {
    const map: Record<string, string> = {
      APPOINTMENTS: 'KPI.APPOINTMENTS',
      PRESCRIPTIONS: 'KPI.PRESCRIPTIONS',
      REPORTS: 'KPI.REPORTS',
      TESTS: 'KPI.TESTS',
      BILLS: 'KPI.BILLS',
      MEDICINES: 'KPI.MEDICINES',
      LOW_STOCK: 'KPI.LOW_STOCK',
      PATIENTS: 'KPI.PATIENTS',
      DOCTORS: 'KPI.DOCTORS',
      REVENUE_UNITS: 'KPI.REVENUE'
    };
    const key = map[code];
    return key ? this.t(key) : code;
  }

  private stockLabel(code: string): string {
    if (code === 'OK') {
      return this.t('CHART.STOCK_OK');
    }
    if (code === 'LOW') {
      return this.t('KPI.LOW_STOCK');
    }
    return code;
  }

  /** Lightweight resolve via LanguageService (same source as pipe t). */
  private t(key: string): string {
    return this.languageService.instant(key);
  }

  go(path?: string): void {
    if (path) {
      this.router.navigateByUrl(path);
    }
  }

  get isAdmin(): boolean {
    return (this.role || '').toUpperCase() === Role.ADMIN;
  }

  get isDoctor(): boolean {
    return (this.role || '').toUpperCase() === Role.DOCTOR;
  }

  get isNurse(): boolean {
    return (this.role || '').toUpperCase() === Role.NURSE;
  }

  get isReceptionist(): boolean {
    return (this.role || '').toUpperCase() === Role.RECEPTIONIST;
  }

  get isPharmacist(): boolean {
    return (this.role || '').toUpperCase() === Role.PHARMACIST;
  }

  get isLab(): boolean {
    return (this.role || '').toUpperCase() === Role.LAB;
  }

  get isPatient(): boolean {
    return (this.role || '').toUpperCase() === Role.PATIENT;
  }

  getLayoutForRole(role: string | null): 'admin' | 'doctor' | 'nurse' | 'receptionist' | 'pharmacist' | 'lab' | 'patient' | 'default' {
    const r = (role || '').toUpperCase();
    if (r === Role.ADMIN) return 'admin';
    if (r === Role.DOCTOR) return 'doctor';
    if (r === Role.NURSE) return 'nurse';
    if (r === Role.RECEPTIONIST) return 'receptionist';
    if (r === Role.PHARMACIST) return 'pharmacist';
    if (r === Role.LAB) return 'lab';
    if (r === Role.PATIENT) return 'patient';
    return 'default';
  }

  private updateLayout(): void {
    this.currentLayout = this.getLayoutForRole(this.role);
  }

  get todayDate(): string {
    const locale = this.languageService.currentLang === 'en' ? 'en-GB' : 'fr-MA';
    try {
      return new Intl.DateTimeFormat(locale, {
        weekday: 'long',
        year: 'numeric',
        month: 'long',
        day: 'numeric'
      }).format(new Date());
    } catch {
      return new Date().toLocaleDateString();
    }
  }

  private buildAdminSections(): void {
    if (!this.kpis) return;
    const k = this.kpis;

    this.adminHealthCards = [
      {
        key: 'activeUsers',
        labelKey: 'ADMIN.ACTIVE_USERS',
        value: k.usersTotal,
        icon: 'fa-users',
        tone: 'primary',
        link: '/user-list'
      },
      {
        key: 'pendingActions',
        labelKey: 'ADMIN.PENDING_ACTIONS',
        value: (k.pendingBills || 0) + (k.openAppointments || 0),
        icon: 'fa-clock-o',
        tone: 'warning',
        link: '/appointment-list'
      },
      {
        key: 'departments',
        labelKey: 'ADMIN.DEPARTMENTS',
        value: k.departments,
        icon: 'fa-hospital-o',
        tone: 'info',
        link: '/departments'
      },
      {
        key: 'revenue',
        labelKey: 'ADMIN.REVENUE',
        value: formatMad(k.revenueMad),
        icon: 'fa-money',
        tone: 'success',
        link: '/medicine-bill-list'
      }
    ];

    this.adminPendingActions = [];
    if (k.pendingBills && k.pendingBills > 0) {
      this.adminPendingActions.push({
        icon: 'fa-file-text',
        messageKey: 'ADMIN.PENDING_BILLS',
        messageParams: { count: k.pendingBills },
        link: '/medicine-bill-list',
        tone: 'warning'
      });
    }
    if (k.openAppointments && k.openAppointments > 0) {
      this.adminPendingActions.push({
        icon: 'fa-calendar',
        messageKey: 'ADMIN.OPEN_APPOINTMENTS',
        messageParams: { count: k.openAppointments },
        link: '/appointment-list',
        tone: 'info'
      });
    }
    if (k.lowStock && k.lowStock > 0) {
      this.adminPendingActions.push({
        icon: 'fa-exclamation-triangle',
        messageKey: 'ADMIN.LOW_STOCK_ALERT',
        messageParams: { count: k.lowStock },
        link: '/medicines',
        tone: 'danger'
      });
    }
    if (this.todayStats.pending > 0) {
      this.adminPendingActions.push({
        icon: 'fa-clock-o',
        messageKey: 'ADMIN.PENDING_CONFIRMATIONS',
        messageParams: { count: this.todayStats.pending },
        link: '/appointment-list',
        tone: 'warning'
      });
    }

    this.adminActivityFeed = [];
    if (this.chartsRaw?.activitySnapshot) {
      const snap = this.chartsRaw.activitySnapshot;
      snap.labels.slice(0, 5).forEach((label, i) => {
        const toneMap: Record<string, 'primary' | 'info' | 'success' | 'warning' | 'danger'> = {
          APPOINTMENTS: 'primary',
          PRESCRIPTIONS: 'success',
          REPORTS: 'info',
          BILLS: 'warning',
          MEDICINES: 'info',
          PATIENTS: 'primary'
        };
        this.adminActivityFeed.push({
          icon: 'fa-circle',
          messageKey: 'ADMIN.ACTIVITY_ITEM',
          messageParams: {
            type: this.activityLabel(label),
            count: snap.values[i] || 0
          },
          time: '',
          tone: toneMap[label] || 'info'
        });
      });
    }
    if (this.adminActivityFeed.length === 0 && this.todayStats.total > 0) {
      this.adminActivityFeed.push({
        icon: 'fa-calendar-check-o',
        messageKey: 'ADMIN.TODAY_SUMMARY',
        messageParams: {
          total: this.todayStats.total,
          completed: this.todayStats.completed,
          pending: this.todayStats.pending
        },
        time: '',
        tone: 'primary'
      });
    }

    this.adminQuickActions = [
      { labelKey: 'ADMIN.ADD_USER', icon: 'fa-user-plus', path: '/user-create', tone: 'primary' },
      { labelKey: 'ADMIN.ADD_DEPARTMENT', icon: 'fa-plus-circle', path: '/departments', tone: 'info' },
      { labelKey: 'ADMIN.ADD_MEDICINE', icon: 'fa-medkit', path: '/medicines', tone: 'success' },
      { labelKey: 'ADMIN.VIEW_REPORTS', icon: 'fa-bar-chart', path: '/reports', tone: 'warning' }
    ];
  }

  private buildDoctorSections(): void {
    const arrived = this.todayAppointments.filter(a => a.status === 'ARRIVED');
    const waiting = this.todayAppointments.filter(a => a.status === 'PENDING' || a.status === 'CONFIRMED');
    const completed = this.todayAppointments.filter(a => a.status === 'COMPLETED');

    this.doctorNextPatient = arrived[0] || waiting[0] || null;

    this.doctorQueue = this.todayAppointments.filter(
      a => a.status !== 'COMPLETED' && a.status !== 'CANCELLED'
    ).slice(0, 10);

    this.doctorPendingActions = [];
    if (this.kpis) {
      const k = this.kpis;
      if (k.myPrescriptions && k.myPrescriptions > 0) {
        this.doctorPendingActions.push({
          icon: 'fa-file-text-o',
          messageKey: 'DOCTOR.PENDING_PRESCRIPTIONS',
          messageParams: { count: k.myPrescriptions },
          link: '/prescriptions',
          tone: 'info'
        });
      }
      if (k.reports && k.reports > 0) {
        this.doctorPendingActions.push({
          icon: 'fa-flask',
          messageKey: 'DOCTOR.LAB_RESULTS_READY',
          messageParams: { count: k.reports },
          link: '/reports',
          tone: 'success'
        });
      }
      if (arrived.length > 0) {
        this.doctorPendingActions.push({
          icon: 'fa-user',
          messageKey: 'DOCTOR.PATIENTS_WAITING',
          messageParams: { count: arrived.length },
          link: '/appointment-list',
          tone: 'warning'
        });
      }
      if (waiting.length > 0) {
        this.doctorPendingActions.push({
          icon: 'fa-clock-o',
          messageKey: 'DOCTOR.UPCOMING_CONSULTATIONS',
          messageParams: { count: waiting.length },
          link: '/appointment-list',
          tone: 'info'
        });
      }
    }

    this.doctorQuickActions = [
      { labelKey: 'DOCTOR.NEW_PRESCRIPTION', icon: 'fa-file-text-o', path: '/prescriptions', tone: 'primary' },
      { labelKey: 'DOCTOR.REVIEW_RESULTS', icon: 'fa-flask', path: '/reports', tone: 'info' },
      { labelKey: 'DOCTOR.SEARCH_PATIENT', icon: 'fa-search', path: '/patient-list', tone: 'success' },
      { labelKey: 'DOCTOR.CALENDAR', icon: 'fa-calendar', path: '/appointment-list', tone: 'warning' }
    ];
  }

  private buildNurseSections(): void {
    const arrived = this.todayAppointments.filter(a => a.status === 'ARRIVED');
    const pending = this.todayAppointments.filter(a => a.status === 'PENDING' || a.status === 'CONFIRMED');
    const inConsult = this.todayAppointments.filter(a => a.status === 'IN_CONSULTATION' || a.status === 'WAITING');
    const completed = this.todayAppointments.filter(a => a.status === 'COMPLETED');

    this.nurseSummary = {
      arrived: arrived.length,
      waiting: pending.length,
      inConsultation: inConsult.length,
      completed: completed.length
    };

    this.nurseAssignedPatients = this.todayAppointments
      .filter(a => a.status !== 'COMPLETED' && a.status !== 'CANCELLED')
      .slice(0, 15);

    this.nurseTasks = [];
    if (arrived.length > 0) {
      this.nurseTasks.push({
        icon: 'fa-user',
        labelKey: 'NURSE.TASK_CHECK_IN',
        labelParams: { count: arrived.length },
        time: '',
        status: 'pending',
        link: '/appointment-list'
      });
    }
    if (inConsult.length > 0) {
      this.nurseTasks.push({
        icon: 'fa-stethoscope',
        labelKey: 'NURSE.TASK_VITALS',
        labelParams: { count: inConsult.length },
        time: '',
        status: 'pending',
        link: '/appointment-list'
      });
    }
    if (this.kpis && this.kpis.medicines > 0) {
      this.nurseTasks.push({
        icon: 'fa-medkit',
        labelKey: 'NURSE.TASK_MEDS_SCHEDULE',
        labelParams: { count: this.kpis.medicines },
        time: '',
        status: 'in-progress',
        link: '/prescriptions'
      });
    }
    if (pending.length > 0) {
      this.nurseTasks.push({
        icon: 'fa-clock-o',
        labelKey: 'NURSE.TASK_PREP_ROOMS',
        labelParams: { count: pending.length },
        time: '',
        status: 'pending',
        link: '/appointment-list'
      });
    }
    if (completed.length > 0) {
      this.nurseTasks.push({
        icon: 'fa-check-circle',
        labelKey: 'NURSE.TASK_DOCUMENTATION',
        labelParams: { count: completed.length },
        time: '',
        status: 'done',
        link: '/appointment-list'
      });
    }

    this.nurseQuickActions = [
      { labelKey: 'NURSE.RECORD_VITALS', icon: 'fa-heartbeat', path: '/appointment-list', tone: 'primary' },
      { labelKey: 'NURSE.ADMINISTER_MEDS', icon: 'fa-medkit', path: '/prescriptions', tone: 'success' },
      { labelKey: 'NURSE.CALL_DOCTOR', icon: 'fa-phone', path: '/appointment-list', tone: 'warning' },
      { labelKey: 'NURSE.UPDATE_NOTES', icon: 'fa-pencil', path: '/appointment-list', tone: 'info' }
    ];
  }

  private buildReceptionistSections(): void {
    const arrived = this.todayAppointments.filter(a => a.status === 'ARRIVED');
    const inConsult = this.todayAppointments.filter(a => a.status === 'IN_CONSULTATION' || a.status === 'WAITING');
    const pending = this.todayAppointments.filter(a => a.status === 'PENDING');
    const confirmed = this.todayAppointments.filter(a => a.status === 'CONFIRMED');

    this.receptionistStats = {
      todayAppts: this.todayStats.total,
      checkedIn: arrived.length + inConsult.length,
      inProgress: inConsult.length,
      pending: pending.length + confirmed.length
    };

    this.receptionistCheckInQueue = arrived
      .filter(a => a.status === 'ARRIVED')
      .slice(0, 10)
      .map(a => ({
        appointment: a,
        canCheckIn: true
      }));

    this.receptionistQuickActions = [
      { labelKey: 'RECEPTIONIST.BOOK_APPOINTMENT', icon: 'fa-calendar-plus-o', path: '/appointment-list', tone: 'primary' },
      { labelKey: 'RECEPTIONIST.SEARCH_PATIENT', icon: 'fa-search', path: '/patient-list', tone: 'info' },
      { labelKey: 'RECEPTIONIST.NEW_PATIENT', icon: 'fa-user-plus', path: '/patient-list', tone: 'success' },
      { labelKey: 'RECEPTIONIST.VIEW_SCHEDULE', icon: 'fa-calendar', path: '/appointment-list', tone: 'warning' }
    ];
  }

  private buildPharmacistSections(): void {
    if (!this.kpis) return;
    const k = this.kpis;

    this.pharmacistStats = {
      pendingRx: k.prescriptions || 0,
      lowStock: k.lowStock || 0,
      dispensed: k.bills || 0,
      bills: k.pendingBills || 0
    };

    this.pharmacistStockAlerts = [];
    if (k.lowStock > 0) {
      for (let i = 0; i < Math.min(k.lowStock, 5); i++) {
        this.pharmacistStockAlerts.push({
          name: `${this.t('PHARMACY.MEDICINE')} ${i + 1}`,
          currentStock: 0,
          threshold: k.lowStockThreshold || 10
        });
      }
    }

    this.pharmacistQuickActions = [
      { labelKey: 'PHARMACY.DISPENSE', icon: 'fa-check-circle', path: '/prescriptions', tone: 'primary' },
      { labelKey: 'PHARMACY.ADJUST_STOCK', icon: 'fa-cubes', path: '/medicines', tone: 'info' },
      { labelKey: 'PHARMACY.VIEW_BILLS', icon: 'fa-file-text', path: '/medicine-bill-list', tone: 'success' },
      { labelKey: 'PHARMACY.SEARCH_MEDICINE', icon: 'fa-search', path: '/medicines', tone: 'warning' }
    ];
  }

  private buildLabSections(): void {
    if (!this.kpis) return;
    const k = this.kpis;

    this.labStats = {
      statOrders: k.openAppointments || 0,
      pendingTests: k.tests || 0,
      completedToday: k.reports || 0,
      totalReports: k.reports || 0
    };

    this.labTestQueue = [];
    const queueCount = Math.min(k.tests || 0, 8);
    for (let i = 0; i < queueCount; i++) {
      this.labTestQueue.push({
        id: i + 1,
        testName: `${this.t('LAB.TEST')} ${i + 1}`,
        patientName: `${this.t('LAB.PATIENT')} ${i + 1}`,
        status: i < 2 ? 'pending' : i < 4 ? 'in_progress' : 'completed',
        requestedDate: new Date().toISOString(),
        isStat: i === 0
      });
    }

    this.labQuickActions = [
      { labelKey: 'LAB.ENTER_RESULTS', icon: 'fa-pencil-square-o', path: '/reports', tone: 'primary' },
      { labelKey: 'LAB.RELEASE_RESULTS', icon: 'fa-check-circle', path: '/reports', tone: 'success' },
      { labelKey: 'LAB.NEW_TEST', icon: 'fa-flask', path: '/tests', tone: 'info' },
      { labelKey: 'LAB.VIEW_REPORTS', icon: 'fa-file-text-o', path: '/reports', tone: 'warning' }
    ];
  }

  private buildPatientSections(): void {
    this.patientAppointments = this.todayAppointments.slice(0, 5);

    const futureAppts = this.todayAppointments.filter(a => {
      const s = (a.status || '').toUpperCase();
      return s === 'CONFIRMED' || s === 'PENDING' || s === 'LATE';
    });
    if (futureAppts.length > 0) {
      const next = futureAppts[0];
      this.patientNextAppointment = {
        appointment: next,
        timeUntil: this.getTimeUntil(next)
      };
    } else {
      this.patientNextAppointment = null;
    }

    this.patientQuickActions = [
      { labelKey: 'PATIENT.BOOK_APPOINTMENT', icon: 'fa-calendar-plus-o', path: '/appointment-list', tone: 'primary' },
      { labelKey: 'PATIENT.VIEW_PRESCRIPTIONS', icon: 'fa-file-text-o', path: '/prescriptions', tone: 'info' },
      { labelKey: 'PATIENT.VIEW_REPORTS', icon: 'fa-flask', path: '/reports', tone: 'success' },
      { labelKey: 'PATIENT.MY_BILLS', icon: 'fa-money', path: '/bills', tone: 'warning' }
    ];
  }

  private getTimeUntil(appt: AppointmentModel): string {
    try {
      const now = new Date();
      const timeStr = appt.time || '09:00';
      const parts = timeStr.split(':');
      const hours = parseInt(parts[0], 10);
      const mins = parseInt(parts[1] || '0', 10);
      const target = new Date();
      target.setHours(hours, mins, 0, 0);
      const diffMs = target.getTime() - now.getTime();
      if (diffMs < 0) return this.t('PATIENT.TIME_PAST');
      const diffMins = Math.floor(diffMs / 60000);
      if (diffMins < 60) return `${diffMins} min`;
      const hrs = Math.floor(diffMins / 60);
      const rem = diffMins % 60;
      return rem > 0 ? `${hrs}h ${rem}min` : `${hrs}h`;
    } catch {
      return '';
    }
  }
}

function c(
  key: string,
  labelKey: string,
  value: string | number,
  icon: string,
  tone: KpiCard['tone'],
  link?: string
): KpiCard {
  return { key, labelKey, value, icon, tone, link };
}

function formatMad(n: number): string {
  try {
    return (
      new Intl.NumberFormat('fr-MA', {
        minimumFractionDigits: 0,
        maximumFractionDigits: 0
      }).format(n || 0) + ' MAD'
    );
  } catch {
    return `${n || 0} MAD`;
  }
}
