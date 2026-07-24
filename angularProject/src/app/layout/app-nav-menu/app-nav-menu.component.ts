import { Component, EventEmitter, OnInit, Output, inject } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { Observable, BehaviorSubject, of, forkJoin } from 'rxjs';
import { filter, map, shareReplay, switchMap, catchError } from 'rxjs/operators';
import { AuthService } from '../../security/service/auth.service';
import { Role } from '../../user/user.model';
import { AppointmentService } from '../../Component/receptionist/appointment/appointment.service';
import { PrescriptionService } from '../../Component/doctor/prescription/prescription.service';
import { ReportService } from '../../Component/laboratorist/report/report.service';
import { UserService } from '../../user/user.service';

export interface NavItem {
  labelKey: string;
  icon: string;
  route: string;
  badge?: number;
}

export interface NavGroup {
  titleKey: string;
  items: NavItem[];
}

const ROLE_NAV: Record<Role, NavGroup[]> = {
  [Role.ADMIN]: [
    {
      titleKey: 'NAV.OVERVIEW',
      items: [
        { labelKey: 'MENU.DASHBOARD', icon: 'pi pi-chart-bar', route: '/dashboard' },
      ],
    },
    {
      titleKey: 'NAV.WORK',
      items: [
        { labelKey: 'MENU.USERS', icon: 'pi pi-users', route: '/user-list' },
        { labelKey: 'MENU.DEPARTMENTS', icon: 'pi pi-sitemap', route: '/departments' },
        { labelKey: 'MENU.MANUFACTURERS', icon: 'pi pi-building', route: '/manufacturers' },
        { labelKey: 'MENU.FISCAL_CONFIG', icon: 'pi pi-receipt', route: '/fiscal-profile' },
      ],
    },
    {
      titleKey: 'NAV.CLINICAL',
      items: [
        { labelKey: 'MENU.ENCOUNTERS', icon: 'pi pi-comments', route: '/encounters' },
        { labelKey: 'MENU.APPOINTMENT', icon: 'pi pi-calendar', route: '/appointment-list' },
        { labelKey: 'APPT.AGENDA_TITLE', icon: 'pi pi-calendar-plus', route: '/doctor-agenda' },
        { labelKey: 'MENU.PRESCRIPTION', icon: 'pi pi-file-edit', route: '/prescriptions' },
        { labelKey: 'MENU.REPORTS', icon: 'pi pi-file', route: '/reports' },
        { labelKey: 'MENU.TESTS', icon: 'pi pi-flask', route: '/tests' },
      ],
    },
    {
      titleKey: 'NAV.PHARMACY',
      items: [
        { labelKey: 'MENU.MEDICINES', icon: 'pi pi-box', route: '/medicines' },
        { labelKey: 'MENU.MEDICINE_BILLS', icon: 'pi pi-wallet', route: '/medicine-bill-list' },
      ],
    },
    {
      titleKey: 'MENU.PROFILE',
      items: [
        { labelKey: 'MENU.PROFILE', icon: 'pi pi-user', route: '/adminprofile' },
      ],
    },
  ],

  [Role.DOCTOR]: [
    {
      titleKey: 'NAV.TODAY',
      items: [
        { labelKey: 'MENU.DASHBOARD', icon: 'pi pi-chart-bar', route: '/dashboard' },
      ],
    },
    {
      titleKey: 'NAV.PATIENTS',
      items: [
        { labelKey: 'MENU.APPOINTMENT', icon: 'pi pi-calendar', route: '/appointment-list' },
        { labelKey: 'APPT.AGENDA_TITLE', icon: 'pi pi-calendar-plus', route: '/doctor-agenda' },
        { labelKey: 'MENU.DEPARTMENTS', icon: 'pi pi-building', route: '/departments' },
      ],
    },
    {
      titleKey: 'NAV.CLINICAL_WORK',
      items: [
        { labelKey: 'MENU.ENCOUNTERS', icon: 'pi pi-comments', route: '/encounters' },
        { labelKey: 'MENU.PRESCRIPTION', icon: 'pi pi-file-edit', route: '/prescriptions' },
        { labelKey: 'MENU.MEDICINES_LIST', icon: 'pi pi-box', route: '/medicines' },
        { labelKey: 'MENU.MEDICINE_BILLS', icon: 'pi pi-wallet', route: '/medicine-bill-list' },
        { labelKey: 'MENU.REPORTS', icon: 'pi pi-file', route: '/reports' },
        { labelKey: 'MENU.TESTS', icon: 'pi pi-flask', route: '/tests' },
      ],
    },
    {
      titleKey: 'MENU.PROFILE',
      items: [
        { labelKey: 'MENU.PROFILE', icon: 'pi pi-user', route: '/adminprofile' },
      ],
    },
  ],

  [Role.NURSE]: [
    {
      titleKey: 'NAV.TODAY',
      items: [
        { labelKey: 'MENU.DASHBOARD', icon: 'pi pi-chart-bar', route: '/dashboard' },
      ],
    },
    {
      titleKey: 'NAV.PATIENTS',
      items: [
        { labelKey: 'MENU.APPOINTMENT', icon: 'pi pi-calendar', route: '/appointment-list' },
        { labelKey: 'MENU.DEPARTMENTS', icon: 'pi pi-building', route: '/departments' },
      ],
    },
    {
      titleKey: 'NAV.CLINICAL',
      items: [
        { labelKey: 'MENU.PRESCRIPTION', icon: 'pi pi-file-edit', route: '/prescriptions' },
      ],
    },
    {
      titleKey: 'MENU.PROFILE',
      items: [
        { labelKey: 'MENU.PROFILE', icon: 'pi pi-user', route: '/nurseprofile' },
      ],
    },
  ],

  [Role.RECEPTIONIST]: [
    {
      titleKey: 'NAV.FRONT_DESK',
      items: [
        { labelKey: 'MENU.DASHBOARD', icon: 'pi pi-chart-bar', route: '/dashboard' },
        { labelKey: 'MENU.USERS', icon: 'pi pi-users', route: '/user-list' },
      ],
    },
    {
      titleKey: 'NAV.SCHEDULE',
      items: [
        { labelKey: 'MENU.ENCOUNTERS', icon: 'pi pi-comments', route: '/encounters' },
        { labelKey: 'MENU.APPOINTMENT', icon: 'pi pi-calendar', route: '/appointment-list' },
        { labelKey: 'APPT.AGENDA_TITLE', icon: 'pi pi-calendar-plus', route: '/doctor-agenda' },
        { labelKey: 'MENU.DEPARTMENTS', icon: 'pi pi-building', route: '/departments' },
      ],
    },
    {
      titleKey: 'NAV.BILLING',
      items: [
        { labelKey: 'MENU.BILLING_DASHBOARD', icon: 'pi pi-wallet', route: '/billing-dashboard' },
        { labelKey: 'MENU.MEDICINE_BILLS', icon: 'pi pi-file', route: '/medicine-bill-list' },
      ],
    },
    {
      titleKey: 'MENU.PROFILE',
      items: [
        { labelKey: 'MENU.PROFILE', icon: 'pi pi-user', route: '/receptionist-profile' },
      ],
    },
  ],

  [Role.PHARMACIST]: [
    {
      titleKey: 'NAV.DISPENSING',
      items: [
        { labelKey: 'MENU.DASHBOARD', icon: 'pi pi-chart-bar', route: '/dashboard' },
        { labelKey: 'MENU.PRESCRIPTION', icon: 'pi pi-file-edit', route: '/prescriptions' },
      ],
    },
    {
      titleKey: 'NAV.INVENTORY',
      items: [
        { labelKey: 'MENU.MEDICINES', icon: 'pi pi-box', route: '/medicines' },
        { labelKey: 'MENU.MANUFACTURERS', icon: 'pi pi-building', route: '/manufacturers' },
      ],
    },
    {
      titleKey: 'NAV.BILLING',
      items: [
        { labelKey: 'MENU.MEDICINE_BILLS', icon: 'pi pi-wallet', route: '/medicine-bill-list' },
      ],
    },
    {
      titleKey: 'MENU.PROFILE',
      items: [],
    },
  ],

  [Role.LAB]: [
    {
      titleKey: 'NAV.WORK',
      items: [
        { labelKey: 'MENU.DASHBOARD', icon: 'pi pi-chart-bar', route: '/dashboard' },
        { labelKey: 'MENU.TESTS', icon: 'pi pi-flask', route: '/tests' },
        { labelKey: 'MENU.REPORTS', icon: 'pi pi-file', route: '/reports' },
      ],
    },
    {
      titleKey: 'MENU.PROFILE',
      items: [],
    },
  ],

  [Role.PATIENT]: [
    {
      titleKey: 'NAV.MY_CARE',
      items: [
        { labelKey: 'MENU.DASHBOARD', icon: 'pi pi-chart-bar', route: '/dashboard' },
        { labelKey: 'MENU.APPOINTMENT', icon: 'pi pi-calendar', route: '/appointment-list' },
      ],
    },
    {
      titleKey: 'NAV.MY_HEALTH',
      items: [
        { labelKey: 'MENU.PRESCRIPTION', icon: 'pi pi-file', route: '/prescriptions' },
        { labelKey: 'MENU.REPORTS', icon: 'pi pi-flask', route: '/reports' },
      ],
    },
    {
      titleKey: 'MENU.PROFILE',
      items: [
        { labelKey: 'MENU.PROFILE', icon: 'pi pi-user', route: '/patientprofile' },
      ],
    },
  ],
};

/**
 * Badge route → service method mapping.
 * Each role maps a nav route to an observable count.
 */
type BadgeFetcher = (services: {
  appointmentService: AppointmentService;
  prescriptionService: PrescriptionService;
  reportService: ReportService;
  userService: UserService;
}) => Observable<number>;

const BADGE_FETCHERS: Partial<Record<Role, Record<string, BadgeFetcher>>> = {
  [Role.RECEPTIONIST]: {
    '/dashboard': (s) =>
      s.appointmentService.getAllAppointments({ page: 0, size: 1 }).pipe(
        map(r => Number(r.data?.['totalElements'] ?? 0)),
        catchError(() => of(0))
      ),
  },
  [Role.PHARMACIST]: {
    '/prescriptions': (s) =>
      s.prescriptionService.getAllPrescriptions(0, 1).pipe(
        map(r => Number(r.data?.['totalElements'] ?? 0)),
        catchError(() => of(0))
      ),
  },
  [Role.LAB]: {
    '/reports': (s) =>
      s.reportService.getReports(0, 1).pipe(
        map(r => {
          const reports = r.data?.['reports'];
          return Array.isArray(reports) ? reports.length : Number(r.data?.['totalElements'] ?? 0);
        }),
        catchError(() => of(0))
      ),
  },
  [Role.ADMIN]: {
    '/user-list': (s) =>
      s.userService.findAllUsers({ page: 0, size: 1 }).pipe(
        map(r => Number(r.data?.['totalElements'] ?? 0)),
        catchError(() => of(0))
      ),
  },
};

@Component({
  selector: 'app-nav-menu',
  templateUrl: './app-nav-menu.component.html',
  styleUrl: './app-nav-menu.component.scss'
})
export class AppNavMenuComponent implements OnInit {
  @Output() navigated = new EventEmitter<void>();

  openMenus: Record<string, boolean> = {};
  currentUrl = '';

  private appointmentService = inject(AppointmentService);
  private prescriptionService = inject(PrescriptionService);
  private reportService = inject(ReportService);
  private userService = inject(UserService);

  private badgeCounts$ = new BehaviorSubject<Record<string, number>>({});

  readonly role$: Observable<Role | null> = this.authService.getRole().pipe(
    map(r => this.authService.normalizeRole(r)),
    shareReplay({ bufferSize: 1, refCount: true })
  );

  readonly navGroups$: Observable<NavGroup[]> = this.role$.pipe(
    switchMap(role => {
      const base = role ? (ROLE_NAV[role] ?? []) : [];
      const fetchers = role ? (BADGE_FETCHERS[role] ?? {}) : {};

      if (Object.keys(fetchers).length === 0) {
        return of(base);
      }

      const services = {
        appointmentService: this.appointmentService,
        prescriptionService: this.prescriptionService,
        reportService: this.reportService,
        userService: this.userService,
      };

      const count$Entries = Object.entries(fetchers).map(([route, fetcher]) =>
        fetcher(services).pipe(map(count => [route, count] as const))
      );

      return forkJoin(count$Entries).pipe(
        map(results => {
          const counts: Record<string, number> = {};
          results.forEach(([route, count]) => { counts[route] = count; });
          return base.map(group => ({
            ...group,
            items: group.items.map(item => ({
              ...item,
              badge: counts[item.route],
            })),
          }));
        })
      );
    }),
    shareReplay({ bufferSize: 1, refCount: true })
  );

  constructor(
    protected authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.currentUrl = this.router.url;
    this.router.events
      .pipe(filter((e): e is NavigationEnd => e instanceof NavigationEnd))
      .subscribe(e => {
        this.currentUrl = e.urlAfterRedirects;
      });
  }

  toggleMenu(key: string, event?: Event): void {
    event?.preventDefault();
    event?.stopPropagation();
    this.openMenus[key] = !this.openMenus[key];
  }

  isOpen(key: string): boolean {
    return !!this.openMenus[key];
  }

  onNavigate(): void {
    this.navigated.emit();
  }

  protected readonly Role = Role;
}
