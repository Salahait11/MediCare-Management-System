import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnInit,
  Output,
  SimpleChanges
} from '@angular/core';
import { NgForm } from '@angular/forms';
import { AppointmentModel, AppointmentStatus, AppointmentPriority } from '../appointment.model';
import { AppointmentService } from '../appointment.service';
import { AuthService } from '../../../../security/service/auth.service';
import { UserModel } from '../../../../user/user.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { ApiResponse } from '../../../../util/api.response.model';
import { DepartmentModel } from '../../../admin/department/department.model';
import { DepartmentService } from '../../../admin/department/department.service';
import { UserService } from '../../../../user/user.service';
import { EncounterService } from '../../../../features/encounters/services/encounter.service';

@Component({
  selector: 'app-appointment-create',
  templateUrl: './appointment-create.component.html',
  styleUrls: ['./appointment-create.component.css']
})
export class AppointmentCreateComponent implements OnInit, OnChanges {
  /** Drawer mode (staff list) vs full page (public /doappointment). */
  @Input() embedded = false;
  @Input() appointmentId: number | null = null;
  /** Doctors for assignment (provided by list when embedded). */
  @Input() doctors: UserModel[] = [];

  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  appointmentModel: AppointmentModel = new AppointmentModel();
  id?: number;

  availableDates: Date[] = [];
  availableTimes: string[] = [];
  selectedDate?: Date;
  selectedTime?: string;
  /** ISO yyyy-MM-dd for embedded date input */
  dateInput = '';
  timeInput = '';

  bookedTimes: string[] = [];
  originalTime?: string;
  originalDate?: string;

  /** Available doctors with slots for selected department/date */
  availableDoctors: any[] = [];
  loadingDoctors = false;
  showDoctorSelection = false;

  departments: DepartmentModel[] = [];
  selectedDepartmentId: number | null = null;
  publicDoctors: UserModel[] = []; // for non-embedded mode

  /** Patients list for existing patient selection */
  patients: UserModel[] = [];
  selectedPatientId: number | null = null;
  loadingPatients = false;

  loading = false;
  saving = false;
  submitted = false;
  formError: string | null = null;
  /** Public page: show success panel after submit. */
  successMessage: string | null = null;

  readonly genderOptions = [
    { labelKey: 'COMMON.MALE', value: 'Male' },
    { labelKey: 'COMMON.FEMALE', value: 'Female' },
    { labelKey: 'COMMON.OTHER', value: 'Other' }
  ];

  readonly statusOptions = [
    { labelKey: 'APPT.STATUS_PENDING', value: AppointmentStatus.PENDING },
    { labelKey: 'APPT.STATUS_CONFIRMED', value: AppointmentStatus.CONFIRMED },
    { labelKey: 'APPT.STATUS_ARRIVED', value: AppointmentStatus.ARRIVED },
    { labelKey: 'APPT.STATUS_WAITING', value: AppointmentStatus.WAITING },
    { labelKey: 'APPT.STATUS_IN_CONSULTATION', value: AppointmentStatus.IN_CONSULTATION },
    { labelKey: 'APPT.STATUS_COMPLETED', value: AppointmentStatus.COMPLETED },
    { labelKey: 'APPT.STATUS_CANCELLED', value: AppointmentStatus.CANCELLED },
    { labelKey: 'APPT.STATUS_NO_SHOW', value: AppointmentStatus.NO_SHOW },
    { labelKey: 'APPT.STATUS_LATE', value: AppointmentStatus.LATE }
  ];

  readonly priorityOptions = [
    { labelKey: 'APPT.PRIORITY_NORMAL', value: AppointmentPriority.NORMAL },
    { labelKey: 'APPT.PRIORITY_URGENT', value: AppointmentPriority.URGENT },
    { labelKey: 'APPT.PRIORITY_VERY_URGENT', value: AppointmentPriority.VERY_URGENT }
  ];

  currentStep = 1;
  maxSteps = 4;
  stepDirection: 'forward' | 'backward' = 'forward';

  nextStep(): void {
    if (this.currentStep < this.maxSteps) {
      this.stepDirection = 'forward';
      this.currentStep++;
    }
  }

  prevStep(): void {
    if (this.currentStep > 1) {
      this.stepDirection = 'backward';
      this.currentStep--;
    }
  }

  goToStep(step: number): void {
    if (step >= 1 && step <= this.maxSteps && step < this.currentStep) {
      this.stepDirection = 'backward';
      this.currentStep = step;
    }
  }

  get selectedDoctorName(): string {
    return this.appointmentModel.doctor?.name || '—';
  }

  get selectedDepartmentName(): string {
    const dept = this.departments.find(d => d.id === this.selectedDepartmentId);
    return dept?.departmentName || '—';
  }

  get formattedDate(): string {
    if (!this.selectedDate) return '—';
    return this.selectedDate.toLocaleDateString(this.currentLang === 'fr' ? 'fr-FR' : 'en-US', {
      weekday: 'long', year: 'numeric', month: 'long', day: 'numeric'
    });
  }

  get genderDisplay(): string {
    const found = this.genderOptions.find(g => g.value === this.appointmentModel.gender);
    return found ? this.t(found.labelKey) : this.appointmentModel.gender || '—';
  }

  constructor(
    private appointmentService: AppointmentService,
    private encounterService: EncounterService,
    private authService: AuthService,
    private toast: ToastService,
    private language: LanguageService,
    private departmentService: DepartmentService,
    private userService: UserService
  ) {}

  ngOnInit(): void {
    this.generateAvailableDates();
    this.loadPatients();
    if (this.embedded) {
      this.applyEmbeddedId();
    } else {
      this.resetForm();
      this.prefillFromSession();
      this.loadDepartments();
      this.loadPublicDoctors();
    }
  }

  loadPatients(): void {
    this.loadingPatients = true;
    this.userService.findUsersByRole('PATIENT', { page: 0, size: 500 }).subscribe({
      next: (res: ApiResponse) => {
        if (res?.successful) {
          this.patients = (res.data?.['users'] as UserModel[]) || [];
        }
        this.loadingPatients = false;
      },
      error: () => {
        this.loadingPatients = false;
      }
    });
  }

  onPatientSelect(patientId: number | null): void {
    this.selectedPatientId = patientId;
    if (!patientId) {
      return;
    }
    const patient = this.patients.find(p => p.id === patientId);
    if (patient) {
      this.appointmentModel.name = patient.name || '';
      this.appointmentModel.email = patient.email || '';
      this.appointmentModel.phone = patient.cell || '';
      if (patient.gender) {
        const g = String(patient.gender);
        this.appointmentModel.gender = /female|f|femme/i.test(g) ? 'Female' : /male|m|homme/i.test(g) ? 'Male' : 'Other';
      }
      if (patient.age != null) {
        this.appointmentModel.age = patient.age;
      }
      this.appointmentModel.requestedBy = patient;
    }
  }

  clearSelectedPatient(): void {
    this.selectedPatientId = null;
    this.appointmentModel.name = '';
    this.appointmentModel.email = '';
    this.appointmentModel.phone = '';
    this.appointmentModel.gender = 'Male';
  }

  /** Prefill patient fields when logged-in user books via /doappointment. */
  private prefillFromSession(): void {
    if (!this.authService.isLoggedIn()) {
      return;
    }
    const u = this.authService.getStoredUser();
    if (!u || u.role !== 'PATIENT') {
      return;
    }
    if (u.name) {
      this.appointmentModel.name = u.name;
    }
    if (u.email) {
      this.appointmentModel.email = u.email;
    }
    if (u.cell) {
      this.appointmentModel.phone = u.cell;
    }
    if (u.age != null) {
      this.appointmentModel.age = u.age;
    }
    if (u.gender) {
      const g = String(u.gender);
      const mapped =
        /female|f|femme/i.test(g) ? 'Female' : /male|m|homme/i.test(g) ? 'Male' : 'Other';
      this.appointmentModel.gender = mapped;
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (this.embedded && (changes['appointmentId'] || changes['embedded'])) {
      this.applyEmbeddedId();
    }
  }

  private applyEmbeddedId(): void {
    if (this.appointmentId != null) {
      this.id = this.appointmentId;
      this.loadAppointment(this.appointmentId);
    } else {
      this.id = undefined;
      this.resetForm();
    }
  }

  private resetForm(): void {
    this.appointmentModel = new AppointmentModel();
    this.appointmentModel.gender = 'Male';
    this.appointmentModel.status = AppointmentStatus.PENDING;
    this.appointmentModel.priority = AppointmentPriority.NORMAL;
    this.selectedDate = undefined;
    this.selectedTime = undefined;
    this.dateInput = '';
    this.timeInput = '';
    this.availableTimes = [];
    this.bookedTimes = [];
    this.originalTime = undefined;
    this.originalDate = undefined;
    this.submitted = false;
    this.formError = null;
    this.successMessage = null;
    this.generateAvailableTimes();
  }

  private loadAppointment(id: number): void {
    this.loading = true;
    this.formError = null;
    this.appointmentService.getAppointmentById(id).subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful && response.data?.['appointment']) {
          const raw = response.data['appointment'] as any;
          this.appointmentModel = { ...new AppointmentModel(), ...raw };
          if (!this.appointmentModel.doctor) {
            this.appointmentModel.doctor = new UserModel();
          }
          if (!this.appointmentModel.requestedBy) {
            this.appointmentModel.requestedBy = new UserModel();
          }
          // date / time hydrate
          if (raw.date) {
            const d = new Date(raw.date);
            this.selectedDate = d;
            this.dateInput = this.toInputDate(d);
            this.originalDate = this.dateInput;
          }
          if (raw.time) {
            const t = String(raw.time).slice(0, 5);
            this.selectedTime = t;
            this.timeInput = t;
            this.originalTime = t;
          }
          this.fetchBookedTimes();
        } else {
          this.formError = response?.message || this.t('APPT.LOAD_ERROR');
          this.toast.error(this.formError!);
        }
        this.loading = false;
      },
      error: err => {
        this.formError = err?.error?.message || this.t('APPT.LOAD_ERROR');
        this.toast.error(this.formError!);
        this.loading = false;
      }
    });
  }

  generateAvailableDates(): void {
    this.availableDates = [];
    const today = new Date();
    today.setHours(0, 0, 0, 0);

    let i = 1;
    let added = 0;
    while (added < 14) {
      const date = new Date(today);
      date.setDate(today.getDate() + i);
      const day = date.getDay();
      
      if (day !== 0 && day !== 6) {
        this.availableDates.push(date);
        added++;
      }
      i++;
    }
  }

  generateAvailableTimes(): void {
    this.availableTimes = [];
    const intervals = [
      { start: 9, end: 12 },
      { start: 15, end: 18 } // Exclude 12-14 (lunch) implicitly
    ];
    
    const now = new Date();
    const isToday = this.selectedDate && 
                    this.selectedDate.getDate() === now.getDate() &&
                    this.selectedDate.getMonth() === now.getMonth() &&
                    this.selectedDate.getFullYear() === now.getFullYear();

    intervals.forEach(interval => {
      for (let hour = interval.start; hour < interval.end; hour++) {
        const timeWhole = `${hour.toString().padStart(2, '0')}:00`;
        const timeHalf = `${hour.toString().padStart(2, '0')}:30`;

        if (!isToday || (hour > now.getHours())) {
          this.addTimeIfNotBooked(timeWhole);
        } else if (isToday && hour === now.getHours() && now.getMinutes() < 0) {
           // Not letting book if it's the exact same hour and past top of hour
           this.addTimeIfNotBooked(timeWhole);
        }

        if (!isToday || (hour > now.getHours() || (hour === now.getHours() && now.getMinutes() < 30))) {
          this.addTimeIfNotBooked(timeHalf);
        }
      }
    });
  }

  private addTimeIfNotBooked(time: string): void {
    if (this.bookedTimes.includes(time)) {
      if (this.id && this.originalTime === time && this.originalDate === this.toInputDate(this.selectedDate!)) {
        this.availableTimes.push(time);
      }
    } else {
      this.availableTimes.push(time);
    }
  }

  fetchBookedTimes(): void {
    if (!this.selectedDoctorId || !this.selectedDate) {
      this.bookedTimes = [];
      this.generateAvailableTimes();
      return;
    }
    const d = this.toInputDate(this.selectedDate);
    this.appointmentService.getBookedTimes(this.selectedDoctorId, d).subscribe({
      next: (res) => {
        if (res.successful && res.data?.['times']) {
          this.bookedTimes = res.data['times'];
        } else {
          this.bookedTimes = [];
        }
        this.generateAvailableTimes();
      },
      error: () => {
        this.bookedTimes = [];
        this.generateAvailableTimes();
      }
    });
  }

  onTimeSelect(time: string): void {
    this.selectedTime = time;
    this.timeInput = time;
  }

  loadDepartments(): void {
    this.departmentService.getDepartments().subscribe({
      next: (res) => {
        if (res.successful && res.data?.['departments']) {
          this.departments = res.data['departments'];
        }
      }
    });
  }

  loadPublicDoctors(): void {
    this.userService.findUsersByRole('DOCTOR', { page: 0, size: 1000 }).subscribe({
      next: (res) => {
        if (res.successful && res.data?.['users']) {
          this.publicDoctors = res.data['users'];
        }
      }
    });
  }

  get filteredPublicDoctors(): UserModel[] {
    if (!this.selectedDepartmentId) {
      return this.publicDoctors;
    }
    return this.publicDoctors.filter(d => 
      d.departmentId === Number(this.selectedDepartmentId) || 
      (d as any).department?.id === Number(this.selectedDepartmentId)
    );
  }

  filterReservable(depts: DepartmentModel[]): DepartmentModel[] {
    const nonReservable = [
      'urgences', 'pharmacie', 'laboratoire', 'radiologie', 'scanner', 
      'irm', 'bloc opératoire', 'banque de sang', 'réanimation', 
      'administration', 'comptabilité', 'cuisine', 'maintenance'
    ];
    return depts.filter(d => {
      const name = d.departmentName.toLowerCase();
      return !nonReservable.some(blocked => name.includes(blocked));
    });
  }

  get currentLang(): string {
    return this.language.currentLang;
  }

  onDepartmentChange(): void {
    this.appointmentModel.doctor = new UserModel();
    this.selectedDoctorId = null;
    this.selectedDate = undefined;
    this.selectedTime = undefined;
    this.availableDoctors = [];
    this.showDoctorSelection = true;
  }

  onDateSelect(date: Date): void {
    this.selectedDate = date;
    this.dateInput = this.toInputDate(date);
    if (this.selectedDepartmentId && this.showDoctorSelection) {
      this.loadAvailableDoctors();
    } else {
      this.fetchBookedTimes();
    }
  }

  onDateInputChange(): void {
    if (this.dateInput) {
      this.selectedDate = new Date(this.dateInput + 'T00:00:00');
      if (this.selectedDepartmentId && this.showDoctorSelection) {
        this.loadAvailableDoctors();
      } else {
        this.fetchBookedTimes();
      }
    }
  }

  loadAvailableDoctors(): void {
    if (!this.selectedDepartmentId || !this.selectedDate) {
      return;
    }
    this.loadingDoctors = true;
    const d = this.toInputDate(this.selectedDate);
    const priority = this.appointmentModel.priority || 'NORMAL';
    this.appointmentService.getAvailableDoctors(this.selectedDepartmentId, d, priority).subscribe({
      next: (res) => {
        if (res.successful && res.data?.['doctors']) {
          this.availableDoctors = res.data['doctors'];
        } else {
          this.availableDoctors = [];
        }
        this.loadingDoctors = false;
      },
      error: () => {
        this.availableDoctors = [];
        this.loadingDoctors = false;
      }
    });
  }

  onAvailableDoctorSelect(doctor: any): void {
    const doc = new UserModel();
    doc.id = doctor.id;
    doc.name = doctor.name;
    this.appointmentModel.doctor = doc;
    this.selectedDoctorId = doctor.id;
    this.fetchBookedTimes();
  }

  onTimeInputChange(): void {
    this.selectedTime = this.timeInput;
  }

  onDoctorChange(doctorId: number | string | null): void {
    if (doctorId == null || doctorId === '') {
      this.appointmentModel.doctor = new UserModel();
      this.selectedDate = undefined;
      this.selectedTime = undefined;
      return;
    }
    const doc = new UserModel();
    doc.id = Number(doctorId);
    const found = this.doctors.find(d => d.id === doc.id) || this.publicDoctors.find(d => d.id === doc.id);
    if (found) {
      doc.name = found.name;
    }
    this.appointmentModel.doctor = doc;
    this.selectedDate = undefined;
    this.selectedTime = undefined;
    this.timeInput = '';
    this.dateInput = '';
    this.fetchBookedTimes();
  }

  get selectedDoctorId(): number | null {
    return this.appointmentModel?.doctor?.id ?? null;
  }

  set selectedDoctorId(id: number | null) {
    this.onDoctorChange(id);
  }

  createOrUpdateAppointment(form: NgForm): void {
    this.submitted = true;
    this.formError = null;

    const dateVal = this.selectedDate || (this.dateInput ? new Date(this.dateInput + 'T00:00:00') : null);
    const timeVal = this.selectedTime || this.timeInput;

    if (!dateVal) {
      this.formError = this.t('APPT.DATE_REQUIRED');
      this.toast.warning(this.formError);
      return;
    }
    if (!timeVal) {
      this.formError = this.t('APPT.TIME_REQUIRED');
      this.toast.warning(this.formError);
      return;
    }
    if (form.invalid) {
      this.toast.warning(this.t('USER.VALIDATION_REQUIRED'));
      return;
    }

    this.appointmentModel.date = dateVal;
    const t = timeVal.length === 5 ? timeVal + ':00' : timeVal;
    this.appointmentModel.time = t;

    if (!this.id && this.authService.isLoggedIn()) {
      const storedUser = this.authService.getStoredUser();
      if (storedUser && storedUser.role === 'PATIENT') {
        const userModel = new UserModel();
        userModel.id = storedUser.id;
        this.appointmentModel.requestedBy = userModel;
      }
    }

    if (!this.appointmentModel.requestedBy?.id || this.appointmentModel.requestedBy.role !== 'PATIENT') {
      if (this.selectedPatientId) {
        const userModel = new UserModel();
        userModel.id = this.selectedPatientId;
        this.appointmentModel.requestedBy = userModel;
      } else if (this.appointmentModel.email) {
        const match = this.patients.find(p => p.email?.toLowerCase() === this.appointmentModel.email?.toLowerCase());
        if (match) {
          const userModel = new UserModel();
          userModel.id = match.id;
          this.appointmentModel.requestedBy = userModel;
        }
      }
    }

    // Ensure doctor empty object if none (backend nulls id-null doctor)
    if (!this.appointmentModel.doctor?.id) {
      this.appointmentModel.doctor = new UserModel();
    }

    this.saving = true;
    const payload = this.buildPayload();
    const req = this.id
      ? this.appointmentService.updateAppointment(payload)
      : this.appointmentService.createAppointment(payload);

    req.subscribe({
      next: (response: ApiResponse) => {
        this.saving = false;
        if (response?.successful) {
          const okMsg = response.message || this.t('APPT.SAVE_OK');
          this.toast.success(okMsg);

          if (payload.status === AppointmentStatus.IN_CONSULTATION) {
            const pId = payload.requestedBy?.id;
            const dId = payload.doctor?.id;
            if (pId && dId) {
              this.encounterService.createEncounter({
                patientId: pId,
                doctorId: dId,
                appointmentId: payload.id,
                encounterDate: new Date().toISOString(),
                status: 'IN_PROGRESS',
                type: 'INITIAL',
                notes: payload.notes || ''
              }).subscribe();
            }
          }

          if (this.embedded) {
            this.saved.emit();
          } else {
            this.successMessage = okMsg;
            this.resetForm();
            form.resetForm({ gender: 'Male' });
            this.appointmentModel = new AppointmentModel();
            this.appointmentModel.gender = 'Male';
            this.prefillFromSession();
            // Keep success banner after reset
            this.successMessage = okMsg;
          }
        } else {
          this.formError = response?.message || this.t('APPT.SAVE_ERROR');
          this.toast.error(this.formError!);
        }
      },
      error: err => {
        this.saving = false;
        this.formError = err?.error?.message || this.t('APPT.SAVE_ERROR');
        this.toast.error(this.formError!);
      }
    });
  }

  bookAnother(): void {
    this.successMessage = null;
    this.currentStep = 1;
  }

  genderLabel(opt: { labelKey: string; value: string }): string {
    return this.t(opt.labelKey);
  }

  cancel(): void {
    if (this.embedded) {
      this.cancelled.emit();
    } else {
      this.resetForm();
    }
  }

  /** Avoid sending empty nested users that break backend null checks. */
  private buildPayload(): AppointmentModel {
    const payload = { ...this.appointmentModel } as AppointmentModel;
    if (this.id) {
      payload.id = this.id;
    }
    if (!payload.doctor?.id) {
      payload.doctor = undefined;
    }
    if (!payload.requestedBy?.id) {
      payload.requestedBy = new UserModel();
    }
    return payload;
  }

  invalid(form: NgForm, name: string): boolean {
    const c = form.controls[name];
    return !!(this.submitted && c && c.invalid);
  }

  private toInputDate(d: Date): string {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }

  private t(key: string, params?: Record<string, string | number>): string {
    return this.language.instant(key, params);
  }

  /** Legacy public page still uses createAppointment name via template binding — alias. */
  createAppointment(form: NgForm): void {
    this.createOrUpdateAppointment(form);
  }
}
