import { Injectable, OnDestroy, NgZone } from '@angular/core';
import { BehaviorSubject, Observable, interval, Subscription } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { AppointmentService } from '../Component/receptionist/appointment/appointment.service';
import { AuthService } from '../security/service/auth.service';
import { AppointmentModel } from '../Component/receptionist/appointment/appointment.model';
import { LanguageService } from './language.service';

export interface NotificationItem {
  id: string;
  type: 'pending' | 'late' | 'today' | 'upcoming' | 'arrived' | 'confirmed' | 'info';
  messageKey: string;
  messageParams?: Record<string, string | number>;
  appointmentId?: number;
  patientName?: string;
  time?: string;
  timestamp: Date;
  read: boolean;
  link?: string;
}

const POLL_INTERVAL = 60_000;

@Injectable({ providedIn: 'root' })
export class NotificationService implements OnDestroy {
  private readonly notificationsSubject = new BehaviorSubject<NotificationItem[]>([]);
  private readonly unreadCountSubject = new BehaviorSubject<number>(0);
  private subs = new Subscription();

  readonly notifications$: Observable<NotificationItem[]> = this.notificationsSubject.asObservable();
  readonly unreadCount$: Observable<number> = this.unreadCountSubject.asObservable();

  constructor(
    private appointmentService: AppointmentService,
    private authService: AuthService,
    private language: LanguageService,
    private zone: NgZone
  ) {
    this.startPolling();
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  private startPolling(): void {
    this.zone.runOutsideAngular(() => {
      this.subs.add(
        interval(POLL_INTERVAL).pipe(
          switchMap(() => this.fetchAndProcess())
        ).subscribe()
      );
    });
    this.refresh();
  }

  refresh(): void {
    this.fetchAndProcess().subscribe();
  }

  private fetchAndProcess() {
    return new Observable<void>(observer => {
      const user = this.authService.getStoredUser();
      if (!user) {
        observer.next();
        observer.complete();
        return;
      }
      this.appointmentService.getAllAppointments({ page: 0, size: 500 }).subscribe({
        next: res => {
          if (res?.successful && res.data?.['appointments']) {
            const all = res.data['appointments'] as AppointmentModel[];
            this.zone.run(() => this.processNotifications(all, user.role));
          }
          observer.next();
          observer.complete();
        },
        error: () => {
          observer.next();
          observer.complete();
        }
      });
    });
  }

  private processNotifications(appointments: AppointmentModel[], role: string): void {
    const now = new Date();
    const todayStr = this.formatDate(now);
    const items: NotificationItem[] = [];
    let counter = 0;

    const todayAppts = appointments.filter(a => this.formatDate(new Date(a.date)) === todayStr);
    const pendingApps = appointments.filter(a => a.status === 'PENDING');
    const lateApps = todayAppts.filter(a => {
      if (a.status !== 'CONFIRMED') return false;
      const [h, m] = (a.time || '00:00').split(':').map(Number);
      const apptTime = new Date(now.getFullYear(), now.getMonth(), now.getDate(), h, m);
      return apptTime < now;
    });
    const upcomingApps = todayAppts.filter(a => {
      if (a.status !== 'CONFIRMED') return false;
      const [h, m] = (a.time || '00:00').split(':').map(Number);
      const apptTime = new Date(now.getFullYear(), now.getMonth(), now.getDate(), h, m);
      const diff = apptTime.getTime() - now.getTime();
      return diff > 0 && diff <= 30 * 60 * 1000;
    });
    const arrivedApps = todayAppts.filter(a => a.status === 'ARRIVED');
    const completedApps = todayAppts.filter(a => a.status === 'COMPLETED');

    if (pendingApps.length > 0) {
      items.push({
        id: `pending-${counter++}`,
        type: 'pending',
        messageKey: 'NOTIF.PENDING_COUNT',
        messageParams: { count: pendingApps.length },
        timestamp: now,
        read: false,
        link: '/appointment-list'
      });
    }

    if (lateApps.length > 0) {
      items.push({
        id: `late-${counter++}`,
        type: 'late',
        messageKey: 'NOTIF.LATE_COUNT',
        messageParams: { count: lateApps.length },
        timestamp: now,
        read: false,
        link: '/appointment-list'
      });
    }

    if (upcomingApps.length > 0) {
      items.push({
        id: `upcoming-${counter++}`,
        type: 'upcoming',
        messageKey: 'NOTIF.UPCOMING_COUNT',
        messageParams: { count: upcomingApps.length },
        timestamp: now,
        read: false,
        link: '/appointment-list'
      });
    }

    const roleStr = (role || '').toUpperCase();
    if (roleStr === 'RECEPTIONIST' || roleStr === 'ADMIN') {
      todayAppts.sort((a, b) => (a.time || '').localeCompare(b.time || '')).slice(0, 5).forEach((a, i) => {
        if (a.status === 'PENDING' || a.status === 'CONFIRMED' || a.status === 'ARRIVED') {
          items.push({
            id: `appt-${counter++}`,
            type: a.status === 'PENDING' ? 'pending' : a.status === 'ARRIVED' ? 'arrived' : 'today',
            messageKey: a.status === 'PENDING' ? 'NOTIF.PENDING_APPT' :
                        a.status === 'ARRIVED' ? 'NOTIF.ARRIVED_APPT' : 'NOTIF.TODAY_APPT',
            messageParams: { name: a.name || '', time: a.time || '' },
            appointmentId: a.id,
            patientName: a.name,
            time: a.time,
            timestamp: now,
            read: false,
            link: '/appointment-list'
          });
        }
      });
    }

    if (roleStr === 'DOCTOR' || roleStr === 'ADMIN') {
      arrivedApps.slice(0, 5).forEach((a, i) => {
        items.push({
          id: `arrived-dr-${counter++}`,
          type: 'arrived',
          messageKey: 'NOTIF.ARRIVED_PATIENT',
          messageParams: { name: a.name || '', time: a.time || '' },
          appointmentId: a.id,
          patientName: a.name,
          time: a.time,
          timestamp: now,
          read: false,
          link: '/appointment-list'
        });
      });

      upcomingApps.slice(0, 3).forEach((a, i) => {
        items.push({
          id: `upcoming-dr-${counter++}`,
          type: 'upcoming',
          messageKey: 'NOTIF.UPCOMING_PATIENT',
          messageParams: { name: a.name || '', time: a.time || '' },
          appointmentId: a.id,
          patientName: a.name,
          time: a.time,
          timestamp: now,
          read: false,
          link: '/appointment-list'
        });
      });
    }

    const totalToday = todayAppts.length;
    const totalCompleted = completedApps.length;
    items.unshift({
      id: `summary-${counter++}`,
      type: 'info',
      messageKey: 'NOTIF.TODAY_SUMMARY',
      messageParams: { total: totalToday, completed: totalCompleted },
      timestamp: now,
      read: false,
      link: '/doctor-agenda'
    });

    this.notificationsSubject.next(items);
    this.unreadCountSubject.next(items.filter(n => !n.read).length);
  }

  markAsRead(id: string): void {
    const updated = this.notificationsSubject.value.map(n =>
      n.id === id ? { ...n, read: true } : n
    );
    this.notificationsSubject.next(updated);
    this.unreadCountSubject.next(updated.filter(n => !n.read).length);
  }

  markAllRead(): void {
    const updated = this.notificationsSubject.value.map(n => ({ ...n, read: true }));
    this.notificationsSubject.next(updated);
    this.unreadCountSubject.next(0);
  }

  dismiss(id: string): void {
    const updated = this.notificationsSubject.value.filter(n => n.id !== id);
    this.notificationsSubject.next(updated);
    this.unreadCountSubject.next(updated.filter(n => !n.read).length);
  }

  private formatDate(d: Date): string {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }
}
