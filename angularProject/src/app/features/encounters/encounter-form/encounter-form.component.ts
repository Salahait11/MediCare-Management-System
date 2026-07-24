import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { EncounterService } from '../services/encounter.service';
import { Encounter } from '../models/encounter.model';
import { UserService } from '../../../user/user.service';
import { UserModel } from '../../../user/user.model';
import { ApiResponse } from '../../../util/api.response.model';
import { ToastService } from '../../../core/toast.service';
import { LanguageService } from '../../../core/language.service';
import { AuthService } from '../../../security/service/auth.service';

@Component({
  selector: 'app-encounter-form',
  templateUrl: './encounter-form.component.html',
  styleUrls: ['./encounter-form.component.css']
})
export class EncounterFormComponent implements OnInit {
  form!: FormGroup;
  isEdit = false;
  encounterId: number | null = null;
  saving = false;
  loading = false;
  formError: string | null = null;

  patients: UserModel[] = [];
  doctors: UserModel[] = [];

  readonly typeOptions: { labelKey: string; value: string }[] = [
    { labelKey: 'ENCOUNTER.TYPE_INITIAL', value: 'INITIAL' },
    { labelKey: 'ENCOUNTER.TYPE_FOLLOW_UP', value: 'FOLLOW_UP' },
    { labelKey: 'ENCOUNTER.TYPE_EMERGENCY', value: 'EMERGENCY' }
  ];

  readonly statusOptions: { labelKey: string; value: string }[] = [
    { labelKey: 'ENCOUNTER.STATUS_PLANNED', value: 'PLANNED' },
    { labelKey: 'ENCOUNTER.STATUS_IN_PROGRESS', value: 'IN_PROGRESS' },
    { labelKey: 'ENCOUNTER.STATUS_COMPLETED', value: 'COMPLETED' },
    { labelKey: 'ENCOUNTER.STATUS_CANCELLED', value: 'CANCELLED' }
  ];

  constructor(
    private fb: FormBuilder,
    private encounterService: EncounterService,
    private userService: UserService,
    private authService: AuthService,
    private toast: ToastService,
    private language: LanguageService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.loadPatients();
    this.loadDoctors();

    const queryPatientId = this.route.snapshot.queryParamMap.get('patientId');
    if (queryPatientId) {
      this.form.patchValue({ patientId: Number(queryPatientId) });
    }
    const queryDoctorId = this.route.snapshot.queryParamMap.get('doctorId');
    if (queryDoctorId) {
      this.form.patchValue({ doctorId: Number(queryDoctorId) });
    }

    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam && this.route.snapshot.url.some(s => s.path === 'edit')) {
      this.isEdit = true;
      this.encounterId = Number(idParam);
      this.loadEncounter(this.encounterId);
    } else if (idParam && !this.route.snapshot.url.some(s => s.path === 'new')) {
      this.isEdit = true;
      this.encounterId = Number(idParam);
      this.loadEncounter(this.encounterId);
    }
  }

  private initForm(): void {
    const today = new Date().toISOString().slice(0, 16);
    const currentUser = this.authService.getStoredUser();
    const defaultDoctorId = (currentUser && this.authService.hasAnyRole(['DOCTOR'])) ? currentUser.id : null;

    this.form = this.fb.group({
      patientId: [null, Validators.required],
      doctorId: [defaultDoctorId, Validators.required],
      encounterDate: [today, Validators.required],
      type: ['INITIAL', Validators.required],
      status: ['PLANNED', Validators.required],
      notes: [''],
      diagnosis: ['']
    });
  }

  loadPatients(): void {
    this.userService.findUsersByRole('PATIENT', { page: 0, size: 500 }).subscribe({
      next: (res: ApiResponse) => {
        if (res?.successful) {
          this.patients = (res.data?.['users'] as UserModel[]) || [];
        }
      },
      error: () => {}
    });
  }

  loadDoctors(): void {
    this.userService.findUsersByRole('DOCTOR', { page: 0, size: 500 }).subscribe({
      next: (res: ApiResponse) => {
        if (res?.successful) {
          this.doctors = (res.data?.['users'] as UserModel[]) || [];
          if (!this.isEdit && !this.form.get('doctorId')?.value) {
            const currentUser = this.authService.getStoredUser();
            if (currentUser && this.authService.hasAnyRole(['DOCTOR'])) {
              const matched = this.doctors.find(d => d.id === currentUser.id);
              if (matched) {
                this.form.patchValue({ doctorId: matched.id });
              }
            }
          }
        }
      },
      error: () => {}
    });
  }

  loadEncounter(id: number): void {
    this.loading = true;
    this.encounterService.getEncounterById(id).subscribe({
      next: (res: ApiResponse) => {
        if (res?.successful && res.data?.['encounter']) {
          const enc = res.data['encounter'] as Encounter;
          this.form.patchValue({
            patientId: enc.patientId,
            doctorId: enc.doctorId,
            encounterDate: enc.encounterDate ? enc.encounterDate.slice(0, 16) : '',
            type: enc.type,
            status: enc.status,
            notes: enc.notes || '',
            diagnosis: enc.diagnosis || ''
          });
        } else {
          this.formError = res?.message || this.t('ENCOUNTER.LOAD_ERROR');
          this.toast.error(this.formError || 'Unknown error');
        }
        this.loading = false;
      },
      error: err => {
        this.formError = err?.error?.message || this.t('ENCOUNTER.LOAD_ERROR');
        this.toast.error(this.formError || 'Unknown error');
        this.loading = false;
      }
    });
  }

  onSubmit(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.toast.warning(this.t('ENCOUNTER.VALIDATION_REQUIRED'));
      return;
    }

    this.saving = true;
    this.formError = null;
    const val = this.form.value;

    const payload: Partial<Encounter> = {
      patientId: Number(val.patientId),
      doctorId: Number(val.doctorId),
      encounterDate: val.encounterDate,
      type: val.type,
      status: val.status,
      notes: val.notes || '',
      diagnosis: val.diagnosis || ''
    };

    const req = this.isEdit && this.encounterId
      ? this.encounterService.updateEncounter(this.encounterId, payload)
      : this.encounterService.createEncounter(payload);

    req.subscribe({
      next: (res: ApiResponse) => {
        this.saving = false;
        if (res?.successful) {
          this.toast.success(res.message || this.t('ENCOUNTER.SAVE_OK'));
          // Notify admin that the invoice was auto-generated
          const enc = res.data?.['encounter'];
          if (val.status === 'COMPLETED' && enc?.invoiceNumber) {
            this.toast.info(
              `✅ Facture générée automatiquement : ${enc.invoiceNumber} | TTC: ${enc.invoiceAmountTtc ?? 360} MAD (TVA 20%)`
            );
          }
          this.router.navigate(['/encounters']);
        } else {
          this.formError = res?.message || this.t('ENCOUNTER.SAVE_ERROR');
          this.toast.error(this.formError);
        }
      },
      error: err => {
        this.saving = false;
        this.formError = err?.error?.message || this.t('ENCOUNTER.SAVE_ERROR');
        this.toast.error(this.formError || 'Unknown error');
      }
    });
  }

  cancel(): void {
    this.router.navigate(['/encounters']);
  }

  onSubmitAndCreatePrescription(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.toast.warning(this.t('ENCOUNTER.VALIDATION_REQUIRED'));
      return;
    }

    this.saving = true;
    this.formError = null;
    const val = this.form.value;

    const payload: Partial<Encounter> = {
      patientId: Number(val.patientId),
      doctorId: Number(val.doctorId),
      encounterDate: val.encounterDate,
      type: val.type,
      status: 'COMPLETED',
      notes: val.notes || '',
      diagnosis: val.diagnosis || ''
    };

    const req = this.isEdit && this.encounterId
      ? this.encounterService.updateEncounter(this.encounterId, payload)
      : this.encounterService.createEncounter(payload);

    req.subscribe({
      next: (res: ApiResponse) => {
        this.saving = false;
        if (res?.successful) {
          this.toast.success('Consultation terminée. Redirection vers l\'ordonnance...');
          const pId = payload.patientId;
          this.router.navigate(['/prescriptions/create'], { queryParams: { patientId: pId } });
        } else {
          this.formError = res?.message || this.t('ENCOUNTER.SAVE_ERROR');
          this.toast.error(this.formError);
        }
      },
      error: err => {
        this.saving = false;
        this.formError = err?.error?.message || this.t('ENCOUNTER.SAVE_ERROR');
        this.toast.error(this.formError || 'Unknown error');
      }
    });
  }

  get f() {
    return this.form.controls;
  }

  private t(key: string, params?: Record<string, string | number>): string {
    return this.language.instant(key, params);
  }
}
