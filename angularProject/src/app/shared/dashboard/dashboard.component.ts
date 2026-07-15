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

export interface KpiCard {
  key: string;
  labelKey: string;
  value: string | number;
  icon: string;
  tone: 'primary' | 'info' | 'success' | 'warning' | 'danger';
  link?: string;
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

  private subs = new Subscription();

  constructor(
    private dashboardService: DashboardService,
    private authService: AuthService,
    private router: Router,
    private languageService: LanguageService,
    private theme: ThemeService,
    private appointmentService: AppointmentService
  ) {}

  ngOnInit(): void {
    const user = this.authService.getStoredUser();
    this.role = user?.role ? String(user.role) : null;
    this.userName = user?.name || '';
    this.load();
    // Rebuild chart labels/colors when lang or theme changes (same API data)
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
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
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
          this.buildCards();
          this.buildQuickLinks();
          this.buildCharts();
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
