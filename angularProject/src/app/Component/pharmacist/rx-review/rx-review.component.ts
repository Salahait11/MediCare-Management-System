import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin, Subscription, of } from 'rxjs';
import { switchMap, catchError, map } from 'rxjs/operators';
import { Prescription } from '../../doctor/prescription/prescription.model';
import { PrescriptionService } from '../../doctor/prescription/prescription.service';
import { Medicine } from '../medicine/medicine.model';
import { MedicineService } from '../medicine/medicine.service';
import { UserService } from '../../../user/user.service';
import { LanguageService } from '../../../core/language.service';

export interface ReviewChecklistItem {
  labelKey: string;
  checked: boolean;
  required: boolean;
}

@Component({
  selector: 'app-rx-review',
  templateUrl: './rx-review.component.html',
  styleUrls: ['./rx-review.component.css']
})
export class RxReviewComponent implements OnInit, OnDestroy {
  prescriptionId: number = 0;
  prescription: Prescription | null = null;
  patient: any = null;
  loading = true;
  error: string | null = null;
  processing = false;
  resultMessage: string | null = null;
  resultType: 'success' | 'error' | null = null;

  checklist: ReviewChecklistItem[] = [
    { labelKey: 'RX_REVIEW.CHECK_PATIENT', checked: false, required: true },
    { labelKey: 'RX_REVIEW.CHECK_DRUG', checked: false, required: true },
    { labelKey: 'RX_REVIEW.CHECK_DOSE', checked: false, required: true },
    { labelKey: 'RX_REVIEW.CHECK_ALLERGIES', checked: false, required: true },
    { labelKey: 'RX_REVIEW.CHECK_STOCK', checked: false, required: true },
    { labelKey: 'RX_REVIEW.CHECK_INTERACTIONS', checked: false, required: false },
  ];

  private subs = new Subscription();

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private prescriptionService: PrescriptionService,
    private medicineService: MedicineService,
    private userService: UserService,
    private lang: LanguageService
  ) {}

  ngOnInit(): void {
    this.subs.add(
      this.route.paramMap.pipe(
        switchMap(params => {
          this.prescriptionId = Number(params.get('id'));
          this.loading = true;
          this.error = null;
          return this.loadPrescription();
        })
      ).subscribe({
        next: () => { this.loading = false; },
        error: err => {
          this.error = err?.message || 'Failed to load prescription';
          this.loading = false;
        }
      })
    );
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  private loadPrescription() {
    return this.prescriptionService.getPrescriptionById(this.prescriptionId).pipe(
      map(res => {
        if (res?.successful) {
          this.prescription = res.data as Prescription;
          if (this.prescription?.patient?.id) {
            this.userService.findById(this.prescription.patient.id).pipe(
              catchError(() => of(null))
            ).subscribe(userRes => {
              this.patient = userRes?.data;
            });
          }
        }
        return of(true);
      }),
      catchError(err => {
        this.error = err?.message || 'Prescription not found';
        return of(null);
      })
    );
  }

  get allRequiredChecked(): boolean {
    return this.checklist.filter(c => c.required).every(c => c.checked);
  }

  get medicines(): Medicine[] {
    if (!this.prescription) return [];
    const p = this.prescription as any;
    return p.medicines || p.medicine || [];
  }

  get totalPrice(): number {
    return this.medicines.reduce((sum, m) => sum + (m.price || 0), 0);
  }

  get hasStockIssue(): boolean {
    return this.medicines.some(m => (m.stock || 0) <= 0);
  }

  dispenseAndBill(): void {
    if (!this.allRequiredChecked) return;
    this.processing = true;
    this.prescriptionService.updatePrescriptionStatus(this.prescriptionId, 'DISPENSED').subscribe({
      next: (res) => {
        this.processing = false;
        if (res?.successful) {
          this.resultMessage = this.t('RX_REVIEW.DISPENSE_SUCCESS');
          this.resultType = 'success';
          setTimeout(() => this.router.navigate(['/medicine-bill-list']), 2000);
        } else {
          this.resultMessage = res?.message || 'Failed to dispense';
          this.resultType = 'error';
        }
      },
      error: (err) => {
        this.processing = false;
        this.resultMessage = err?.error?.message || 'Network error. Please try again.';
        this.resultType = 'error';
      }
    });
  }

  reject(): void {
    this.processing = true;
    this.prescriptionService.updatePrescriptionStatus(this.prescriptionId, 'REJECTED').subscribe({
      next: (res) => {
        this.processing = false;
        if (res?.successful) {
          this.resultMessage = this.t('RX_REVIEW.REJECTED');
          this.resultType = 'error';
          setTimeout(() => this.router.navigate(['/prescriptions']), 2000);
        } else {
          this.resultMessage = res?.message || 'Failed to reject';
          this.resultType = 'error';
        }
      },
      error: (err) => {
        this.processing = false;
        this.resultMessage = err?.error?.message || 'Network error. Please try again.';
        this.resultType = 'error';
      }
    });
  }

  hold(): void {
    this.processing = true;
    this.prescriptionService.updatePrescriptionStatus(this.prescriptionId, 'ON_HOLD').subscribe({
      next: (res) => {
        this.processing = false;
        if (res?.successful) {
          this.resultMessage = this.t('RX_REVIEW.ON_HOLD');
          this.resultType = 'success';
          setTimeout(() => this.router.navigate(['/prescriptions']), 2000);
        } else {
          this.resultMessage = res?.message || 'Failed to hold';
          this.resultType = 'error';
        }
      },
      error: (err) => {
        this.processing = false;
        this.resultMessage = err?.error?.message || 'Network error. Please try again.';
        this.resultType = 'error';
      }
    });
  }

  t(key: string): string {
    return this.lang.instant(key);
  }

  formatPrice(n: number): string {
    try {
      return new Intl.NumberFormat('fr-MA', { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(n || 0) + ' MAD';
    } catch {
      return `${(n || 0).toFixed(2)} MAD`;
    }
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

  goBack(): void {
    this.router.navigate(['/prescriptions']);
  }
}
