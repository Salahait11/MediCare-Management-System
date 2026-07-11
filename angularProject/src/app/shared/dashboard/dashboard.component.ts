import { Component, OnInit } from '@angular/core';
import { DashboardKpis, DashboardService } from './dashboard.service';
import { AuthService } from '../../security/service/auth.service';
import { Role } from '../../user/user.model';
import { Router } from '@angular/router';

export interface KpiCard {
  key: string;
  labelKey: string;
  value: string | number;
  icon: string;
  tone: 'primary' | 'info' | 'success' | 'warning' | 'danger';
  link?: string;
}

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.css'
})
export class DashboardComponent implements OnInit {
  loading = true;
  error: string | null = null;
  kpis: DashboardKpis | null = null;
  cards: KpiCard[] = [];
  quickLinks: { labelKey: string; path: string; icon: string }[] = [];
  role: string | null = null;
  userName = '';

  constructor(
    private dashboardService: DashboardService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const user = this.authService.getStoredUser();
    this.role = user?.role ? String(user.role) : null;
    this.userName = user?.name || '';
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = null;
    this.dashboardService.getKpis().subscribe({
      next: res => {
        if (res?.successful && res.data?.['kpis']) {
          this.kpis = res.data['kpis'] as DashboardKpis;
          this.role = this.kpis.role || this.role;
          this.userName = this.kpis.userName || this.userName;
          this.buildCards();
          this.buildQuickLinks();
        } else {
          this.error = res?.message || 'KPI error';
        }
        this.loading = false;
      },
      error: err => {
        this.error = err?.error?.message || 'Cannot load KPIs';
        this.loading = false;
      }
    });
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
          c('departments', 'KPI.DEPARTMENTS', k.departments, 'fa-hospital-o', 'info', '/departmentR')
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
          c('myAppt', 'KPI.MY_APPOINTMENTS', k.myAppointments ?? 0, 'fa-calendar', 'primary', '/doappointment'),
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
        { labelKey: 'MENU.USER_LIST', path: '/user-list', icon: 'fa-users' },
        { labelKey: 'MENU.DEPARTMENTS', path: '/departments', icon: 'fa-hospital-o' },
        { labelKey: 'MENU.ASSIGN_APPOINTMENT', path: '/appointment-list', icon: 'fa-calendar' },
        { labelKey: 'UI.APPEARANCE', path: '/settings/appearance', icon: 'fa-paint-brush' }
      ],
      DOCTOR: [
        { labelKey: 'MENU.CREATE_PRESCRIPTION', path: '/prescriptions/create', icon: 'fa-plus' },
        { labelKey: 'MENU.PRESCRIPTION_LIST', path: '/prescriptions', icon: 'fa-list' },
        { labelKey: 'MENU.APPOINTMENT', path: '/doappointment', icon: 'fa-calendar' }
      ],
      PHARMACIST: [
        { labelKey: 'MENU.ADD_MEDICINE', path: '/medicines/add', icon: 'fa-plus' },
        { labelKey: 'MENU.CREATE_BILL', path: '/medicine-bill', icon: 'fa-file-text' },
        { labelKey: 'MENU.LIST_BILLS', path: '/medicine-bill-list', icon: 'fa-list' }
      ],
      LAB: [
        { labelKey: 'MENU.CREATE_REPORT', path: '/reports/create', icon: 'fa-plus' },
        { labelKey: 'MENU.TESTS', path: '/tests', icon: 'fa-flask' },
        { labelKey: 'MENU.LIST_REPORT', path: '/reports', icon: 'fa-list' }
      ],
      RECEPTIONIST: [
        { labelKey: 'MENU.CREATE_APPOINTMENT', path: '/doappointment', icon: 'fa-plus' },
        { labelKey: 'MENU.ASSIGN_APPOINTMENT', path: '/appointment-list', icon: 'fa-list' }
      ],
      NURSE: [
        { labelKey: 'MENU.APPOINTMENT', path: '/appointment-list', icon: 'fa-calendar' },
        { labelKey: 'NAV.PROFILE', path: '/nurseprofile', icon: 'fa-user' }
      ],
      PATIENT: [
        { labelKey: 'MENU.APPOINTMENT', path: '/doappointment', icon: 'fa-calendar' },
        { labelKey: 'MENU.PRESCRIPTION', path: '/prescriptions', icon: 'fa-file-text-o' },
        { labelKey: 'MENU.REPORTS', path: '/reports', icon: 'fa-flask' }
      ]
    };
    this.quickLinks = map[role] || [];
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
    return new Intl.NumberFormat('fr-MA', {
      minimumFractionDigits: 0,
      maximumFractionDigits: 0
    }).format(n || 0) + ' MAD';
  } catch {
    return `${n || 0} MAD`;
  }
}
