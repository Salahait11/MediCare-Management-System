import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin, Subscription } from 'rxjs';
import { switchMap, catchError, map } from 'rxjs/operators';
import { of } from 'rxjs';
import { UserService } from '../../../user/user.service';
import { AppointmentService } from '../../receptionist/appointment/appointment.service';
import { AppointmentModel } from '../../receptionist/appointment/appointment.model';
import { PrescriptionService } from '../prescription/prescription.service';
import { Prescription } from '../prescription/prescription.model';
import { ReportService } from '../../laboratorist/report/report.service';
import { Report } from '../../laboratorist/report/report.model';
import { UserModel } from '../../../user/user.model';
import { LanguageService } from '../../../core/language.service';

export interface EncounterPatient extends UserModel {
  allergies?: { substance: string; reaction: string }[];
  medicalHistory?: { condition: string; diagnosisDate: string; notes: string }[];
}

@Component({
  selector: 'app-encounter',
  templateUrl: './encounter.component.html',
  styleUrls: ['./encounter.component.css']
})
export class EncounterComponent implements OnInit, OnDestroy {
  patientId: number = 0;
  patient: EncounterPatient | null = null;
  appointment: AppointmentModel | null = null;
  prescriptions: Prescription[] = [];
  reports: Report[] = [];
  visitHistory: AppointmentModel[] = [];
  clinicalNotes: string = '';
  loading = true;
  error: string | null = null;
  saving = false;

  private subs = new Subscription();

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private userService: UserService,
    private appointmentService: AppointmentService,
    private prescriptionService: PrescriptionService,
    private reportService: ReportService,
    private lang: LanguageService
  ) {}

  ngOnInit(): void {
    this.subs.add(
      this.route.paramMap.pipe(
        switchMap(params => {
          this.patientId = Number(params.get('patientId'));
          this.loading = true;
          this.error = null;
          return this.loadPatientData();
        })
      ).subscribe({
        next: () => {
          this.loading = false;
        },
        error: err => {
          this.error = err?.message || 'Failed to load patient data';
          this.loading = false;
        }
      })
    );
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  private loadPatientData() {
    return forkJoin({
      patient: this.userService.findById(this.patientId).pipe(
        map(res => res?.successful ? (res.data as any)?.user as EncounterPatient || (res.data as any) as EncounterPatient : null),
        catchError(() => of(null))
      ),
      prescriptions: this.prescriptionService.getPrescriptionsByPatient(this.patientId).pipe(
        map(res => res?.successful ? (res.data?.['prescriptions'] as Prescription[]) || [] : []),
        catchError(() => of([]))
      ),
      reports: this.reportService.getReports(0, 100).pipe(
        map(res => {
          const all = res?.data?.['reports'] as Report[] || [];
          return all.filter((r: Report) => r.patient?.id === this.patientId);
        }),
        catchError(() => of([]))
      ),
      visits: this.appointmentService.getAppointmentsByUserId(this.patientId).pipe(
        map(res => {
          const all = (res?.data?.['appointments'] as AppointmentModel[]) || [];
          return all
            .filter((a: AppointmentModel) => a.status === 'COMPLETED')
            .sort((a: AppointmentModel, b: AppointmentModel) =>
              new Date(b.date).getTime() - new Date(a.date).getTime()
            )
            .slice(0, 10);
        }),
        catchError(() => of([]))
      )
    }).pipe(
      switchMap(result => {
        this.patient = result.patient;
        this.prescriptions = result.prescriptions;
        this.reports = result.reports;
        this.visitHistory = result.visits;
        return of(true);
      })
    );
  }

  t(key: string): string {
    return this.lang.instant(key);
  }

  formatDate(d: Date | string | undefined): string {
    if (!d) return '';
    try {
      const locale = this.lang.currentLang === 'en' ? 'en-GB' : 'fr-MA';
      return new Intl.DateTimeFormat(locale, { day: '2-digit', month: 'short', year: 'numeric' }).format(new Date(d));
    } catch {
      return String(d);
    }
  }

  getPatientAge(): number {
    if (!this.patient?.birthday) return this.patient?.age || 0;
    try {
      const dob = new Date(this.patient.birthday);
      const today = new Date();
      let age = today.getFullYear() - dob.getFullYear();
      const m = today.getMonth() - dob.getMonth();
      if (m < 0 || (m === 0 && today.getDate() < dob.getDate())) age--;
      return age;
    } catch {
      return this.patient?.age || 0;
    }
  }

  completeEncounter(): void {
    if (!this.appointment) return;
    this.saving = true;
    this.subs.add(
      this.appointmentService.completeConsultation(this.appointment.id).subscribe({
        next: () => {
          this.saving = false;
          this.router.navigate(['/doctor-agenda']);
        },
        error: () => {
          this.saving = false;
        }
      })
    );
  }

  newPrescription(): void {
    this.router.navigate(['/prescriptions']);
  }

  orderLabs(): void {
    this.router.navigate(['/tests']);
  }

  goBack(): void {
    this.router.navigate(['/doctor-agenda']);
  }
}
