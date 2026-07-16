import { Component, OnInit } from '@angular/core';
import { CalendarOptions, EventInput } from '@fullcalendar/core';
import dayGridPlugin from '@fullcalendar/daygrid';
import timeGridPlugin from '@fullcalendar/timegrid';
import interactionPlugin from '@fullcalendar/interaction';
import frLocale from '@fullcalendar/core/locales/fr';
import { AppointmentService } from '../appointment.service';
import { UserService } from '../../../../user/user.service';
import { UserModel } from '../../../../user/user.model';
import { AppointmentModel, AppointmentStatus } from '../appointment.model';
import { LanguageService } from '../../../../core/language.service';
import { AuthService } from '../../../../security/service/auth.service';
import { ApiResponse } from '../../../../util/api.response.model';

@Component({
  selector: 'app-doctor-agenda',
  templateUrl: './doctor-agenda.component.html',
  styleUrls: ['./doctor-agenda.component.css']
})
export class DoctorAgendaComponent implements OnInit {

  // ─── Données ───
  doctors: UserModel[] = [];
  selectedDoctorId: number | null = null;
  loading = false;
  events: EventInput[] = [];
  allAppointments: AppointmentModel[] = [];
  currentFilter: string = 'ALL';

  // ─── Langue courante ───
  get currentLang(): string {
    return this.language.currentLang;
  }

  // ─── Dialogue détail ───
  showEventDialog = false;
  selectedAppointment: AppointmentModel | null = null;

  // ─── Date du jour ───
  get today(): Date { return new Date(); }

  // ─── Compteurs par statut ───
  get statusCounts(): { status: string; count: number; label: string; color: string; icon: string }[] {
    const map = new Map<string, number>();
    for (const a of this.events) {
      const s = a.extendedProps?.['status'] ?? 'UNKNOWN';
      map.set(s, (map.get(s) || 0) + 1);
    }
    return [
      { status: 'VERY_URGENT', count: map.get('VERY_URGENT') || 0, label: 'APPT.STATUS_VERY_URGENT', color: '#dc2626', icon: 'pi pi-exclamation-triangle' },
      { status: 'URGENT', count: map.get('URGENT') || 0, label: 'APPT.STATUS_URGENT', color: '#f97316', icon: 'pi pi-exclamation-circle' },
      { status: 'CONFIRMED', count: map.get('CONFIRMED') || 0, label: 'AGENDA.FILTER_CONFIRMED', color: '#0ea5e9', icon: 'pi pi-check-circle' },
      { status: 'PENDING',   count: map.get('PENDING') || 0,   label: 'AGENDA.FILTER_PENDING',   color: '#f59e0b', icon: 'pi pi-clock' },
      { status: 'ARRIVED',   count: map.get('ARRIVED') || 0,   label: 'AGENDA.FILTER_ARRIVED',   color: '#22c55e', icon: 'pi pi-user-check' },
      { status: 'WAITING',   count: map.get('WAITING') || 0,   label: 'APPT.STATUS_WAITING',   color: '#3b82f6', icon: 'pi pi-chair' },
      { status: 'IN_CONSULTATION', count: map.get('IN_CONSULTATION') || 0, label: 'APPT.STATUS_IN_CONSULTATION', color: '#8b5cf6', icon: 'pi pi-stethoscope' },
      { status: 'COMPLETED', count: map.get('COMPLETED') || 0, label: 'AGENDA.FILTER_COMPLETED', color: '#64748b', icon: 'pi pi-check' },
      { status: 'LATE',      count: map.get('LATE') || 0,      label: 'APPT.STATUS_LATE',      color: '#f59e0b', icon: 'pi pi-clock' },
      { status: 'NO_SHOW',   count: map.get('NO_SHOW') || 0,   label: 'APPT.STATUS_NO_SHOW',   color: '#ef4444', icon: 'pi pi-user-minus' },
      { status: 'CANCELLED', count: map.get('CANCELLED') || 0, label: 'AGENDA.FILTER_CANCELLED', color: '#ef4444', icon: 'pi pi-times-circle' },
    ];
  }

  // ─── Options FullCalendar ───
  calendarOptions: CalendarOptions = {
    plugins: [dayGridPlugin, timeGridPlugin, interactionPlugin],
    initialView: 'dayGridMonth',
    locale: this.language.currentLang === 'en' ? undefined : frLocale,

    // ── Barre d'outils ──
    headerToolbar: {
      left:   'prev,next today',
      center: 'title',
      right:  'dayGridMonth,timeGridWeek,timeGridDay'
    },

    // ── Boutons traduits ──
    buttonText: this.getButtonText(),

    // ── Horaires & affichage ──
    weekends:     false,
    slotMinTime:  '08:00:00',
    slotMaxTime:  '20:00:00',
    allDaySlot:   false,
    height:       'auto',
    dayMaxEvents: true,

    // ── Grille horaire ──
    slotDuration: '00:30:00',
    slotLabelInterval: '01:00:00',

    // ── Événements ──
    events: [],
    eventContent:  this.renderEventContent.bind(this),
    eventClick:    this.handleEventClick.bind(this),

    // ── Accessibilité & formatage ──
    nowIndicator:  true,
    expandRows:    true,
  };

  isDoctor = false;

  getDoctorName(): string {
    if (!this.selectedDoctorId) return '';
    const doctor = this.doctors.find(d => d.id === this.selectedDoctorId);
    return doctor?.name ?? '';
  }

  constructor(
    private appointmentService: AppointmentService,
    private userService: UserService,
    private language: LanguageService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    const currentUser = this.authService.getStoredUser();
    this.isDoctor = currentUser?.role === 'DOCTOR';
    this.loadDoctors(currentUser);
  }

  // ─── Chargement des médecins ───
  loadDoctors(currentUser?: UserModel | null): void {
    this.userService.findUsersByRole('DOCTOR', { page: 0, size: 100 }).subscribe({
      next: (res: ApiResponse) => {
        if (res?.successful && res.data?.['users']) {
          this.doctors = res.data['users'];
          if (currentUser && currentUser.role === 'DOCTOR') {
            const match = this.doctors.find(d => d.id === currentUser.id);
            if (match) {
              this.selectedDoctorId = match.id;
              this.loadAppointments();
            }
          }
        }
      }
    });
  }

  // ─── Changement de médecin sélectionné ───
  onDoctorChange(): void {
    if (!this.selectedDoctorId) {
      this.events = [];
      this.updateCalendar();
      return;
    }
    this.currentFilter = 'ALL';
    this.loadAppointments();
  }

  // ─── Chargement des rendez-vous ───
  loadAppointments(): void {
    if (!this.selectedDoctorId) return;
    this.loading = true;
    this.appointmentService.getAppointmentsByDoctorId(this.selectedDoctorId).subscribe({
      next: (res: ApiResponse) => {
        if (res?.successful && res.data?.['appointments']) {
          this.allAppointments = res.data['appointments'];
          this.applyFilter();
        }
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  // ─── Filtres par statut ───
  setFilter(status: string): void {
    this.currentFilter = status;
    this.applyFilter();
  }

  applyFilter(): void {
    if (!this.selectedDoctorId) return;

    let filtered = this.allAppointments.filter(a => a.doctor?.id === this.selectedDoctorId);

    if (this.currentFilter !== 'ALL') {
      filtered = filtered.filter(a => a.status === this.currentFilter);
    }

    this.events = filtered.map(a => {
      const startStr = `${this.formatDate(a.date)}T${a.time}`;
      const endStr   = this.calculateEndTime(startStr);
      return {
        id:    String(a.id),
        title: a.name ?? '',
        start: startStr,
        end:   endStr,
        color: this.getEventColor(a.status),
        extendedProps: {
          status:          a.status,
          patientName:     a.name,
          fullAppointment: a
        }
      };
    });

    this.updateCalendar();
  }

  // ─── Clic sur un événement ───
  handleEventClick(clickInfo: any): void {
    const appt = clickInfo.event.extendedProps.fullAppointment;
    if (appt) {
      this.selectedAppointment = appt;
      this.showEventDialog = true;
    }
  }

  // ─── Mise à jour du calendrier (immutable pattern) ───
  updateCalendar(): void {
    this.calendarOptions = { ...this.calendarOptions, events: this.events };
  }

  // ─── Utilitaires de date ───
  private formatDate(dateStr: string | Date | undefined): string {
    if (!dateStr) return '';
    const d = new Date(dateStr);
    if (isNaN(d.getTime())) return '';
    const y   = d.getFullYear();
    const m   = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }

  private calculateEndTime(startStr: string): string {
    const d = new Date(startStr);
    if (isNaN(d.getTime())) return startStr;
    d.setMinutes(d.getMinutes() + 30);
    const y   = d.getFullYear();
    const m   = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    const hr  = String(d.getHours()).padStart(2, '0');
    const min = String(d.getMinutes()).padStart(2, '0');
    return `${y}-${m}-${day}T${hr}:${min}:00`;
  }

  // ─── Couleur selon statut ───
  private getEventColor(status?: string): string {
    switch (status) {
      case 'CONFIRMED': return '#0ea5e9';
      case 'ARRIVED':   return '#22c55e';
      case 'COMPLETED': return '#64748b';
      case 'CANCELLED': return '#ef4444';
      case 'PENDING':   return '#f59e0b';
      default:          return '#3b82f6';
    }
  }

  // ─── Traduction du statut via la clé APPT.STATUS_* ───
  translateStatus(status: string | undefined): string {
    if (!status) return '';
    const key = 'APPT.STATUS_' + status;
    return this.language.instant(key);
  }

  // ─── Texte des boutons FullCalendar selon la langue ───
  private getButtonText() {
    return this.language.currentLang === 'en'
      ? { today: 'Today', month: 'Month', week: 'Week', day: 'Day', list: 'List' }
      : { today: "Aujourd'hui", month: 'Mois', week: 'Semaine', day: 'Jour', list: 'Liste' };
  }

  // ─── Rendu custom des événements ───
  renderEventContent(eventInfo: any) {
    const status      = eventInfo.event.extendedProps.status as string;
    const patientName = eventInfo.event.extendedProps.patientName as string;
    const timeText    = eventInfo.timeText as string;

    let iconClass = 'pi pi-calendar';
    switch (status) {
      case 'CONFIRMED': iconClass = 'pi pi-check-circle'; break;
      case 'ARRIVED':   iconClass = 'pi pi-user';         break;
      case 'COMPLETED': iconClass = 'pi pi-check';        break;
      case 'CANCELLED': iconClass = 'pi pi-times-circle'; break;
      case 'PENDING':   iconClass = 'pi pi-clock';        break;
    }

    return {
      html: `
        <div class="custom-event-content">
          <div class="event-time"><i class="${iconClass}"></i> ${timeText ?? ''}</div>
          <div class="event-title">${patientName ?? ''}</div>
        </div>
      `
    };
  }
}
