import { Component, OnInit, OnDestroy } from '@angular/core';
import { Router } from '@angular/router';
import { Subscription, forkJoin, of } from 'rxjs';
import { switchMap, catchError, map } from 'rxjs/operators';
import { VitalsEntry, VITALS_RANGES } from './vitals.model';
import { VitalsService } from './vitals.service';
import { AppointmentService } from '../../receptionist/appointment/appointment.service';
import { AppointmentModel } from '../../receptionist/appointment/appointment.model';
import { UserService } from '../../../user/user.service';
import { AuthService } from '../../../security/service/auth.service';
import { LanguageService } from '../../../core/language.service';

@Component({
  selector: 'app-vitals',
  templateUrl: './vitals.component.html',
  styleUrls: ['./vitals.component.css']
})
export class VitalsComponent implements OnInit, OnDestroy {
  patientId: number = 0;
  patientName: string = '';
  vitals: VitalsEntry = { patientId: 0 };
  previousVitals: VitalsEntry | null = null;
  loading = true;
  saving = false;
  saved = false;
  error: string | null = null;

  ranges = VITALS_RANGES;
  private subs = new Subscription();

  constructor(
    private router: Router,
    private appointmentService: AppointmentService,
    private vitalsService: VitalsService,
    private userService: UserService,
    private authService: AuthService,
    private lang: LanguageService
  ) {}

  ngOnInit(): void {
    this.loading = true;
    this.subs.add(
      this.appointmentService.getWaitingRoom(this.authService.getStoredUser()?.id || 0).pipe(
        switchMap(res => {
          const patients = (res?.data as any) || [];
          const arrived = Array.isArray(patients) ? patients.find((p: any) => p.status === 'ARRIVED' || p.status === 'WAITING') : null;
          if (arrived) {
            this.patientId = arrived.id;
            this.patientName = arrived.patientName || arrived.name || '';
            this.vitals.patientId = arrived.id;
            return this.vitalsService.getLatestVitals(arrived.id).pipe(
              map(vRes => {
                const latest = vRes?.data?.['vitals'];
                if (latest) {
                  this.previousVitals = {
                    patientId: latest.patient?.id || arrived.id,
                    systolic: latest.systolic,
                    diastolic: latest.diastolic,
                    temperature: latest.temperature,
                    weight: latest.weight,
                    heartRate: latest.heartRate,
                    oxygenSaturation: latest.oxygenSaturation,
                    respiratoryRate: latest.respiratoryRate
                  };
                }
                return of(true);
              }),
              catchError(() => of(null))
            );
          }
          return of(null);
        }),
        catchError(() => {
          this.loading = false;
          return of(null);
        })
      ).subscribe(() => {
        this.loading = false;
      })
    );
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  isAbnormal(field: string, value: number | undefined): boolean {
    if (value == null) return false;
    const range = this.ranges[field];
    if (!range) return false;
    return value < range.min || value > range.max;
  }

  getComparisonDelta(field: string): string {
    if (!this.previousVitals) return '';
    const current = (this.vitals as any)[field] as number | undefined;
    const previous = (this.previousVitals as any)[field] as number | undefined;
    if (current == null || previous == null) return '';
    const diff = current - previous;
    if (diff === 0) return '=';
    return diff > 0 ? `+${diff}` : `${diff}`;
  }

  save(): void {
    if (!this.patientId) return;
    this.saving = true;
    this.error = null;

    const entry: any = {
      patient: { id: this.patientId },
      systolic: this.vitals.systolic,
      diastolic: this.vitals.diastolic,
      temperature: this.vitals.temperature,
      weight: this.vitals.weight,
      heartRate: this.vitals.heartRate,
      oxygenSaturation: this.vitals.oxygenSaturation,
      respiratoryRate: this.vitals.respiratoryRate,
      notes: this.vitals.notes,
      recordedAt: new Date().toISOString()
    };

    this.vitalsService.saveVitals(entry).subscribe({
      next: (res) => {
        this.saving = false;
        if (res?.successful) {
          this.saved = true;
          setTimeout(() => this.router.navigate(['/dashboard']), 1500);
        } else {
          this.error = res?.message || 'Failed to save vitals';
        }
      },
      error: (err) => {
        this.saving = false;
        this.error = err?.error?.message || 'Network error. Please try again.';
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/dashboard']);
  }

  t(key: string): string {
    return this.lang.instant(key);
  }
}
