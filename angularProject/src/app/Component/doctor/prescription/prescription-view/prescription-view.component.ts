import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription } from 'rxjs';
import { switchMap, catchError, map } from 'rxjs/operators';
import { of } from 'rxjs';
import { Prescription } from '../prescription.model';
import { PrescriptionService } from '../prescription.service';
import { UserService } from '../../../../user/user.service';
import { LanguageService } from '../../../../core/language.service';
import { PdfService } from '../../../../core/pdf.service';

@Component({
  selector: 'app-prescription-view',
  templateUrl: './prescription-view.component.html',
  styleUrls: ['./prescription-view.component.css']
})
export class PrescriptionViewComponent implements OnInit, OnDestroy {
  prescription: Prescription | null = null;
  patient: any = null;
  loading = true;
  error: string | null = null;

  private subs = new Subscription();

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private prescriptionService: PrescriptionService,
    private userService: UserService,
    private lang: LanguageService,
    private pdf: PdfService
  ) {}

  ngOnInit(): void {
    this.subs.add(
      this.route.paramMap.pipe(
        switchMap(params => {
          const id = Number(params.get('id'));
          this.loading = true;
          this.error = null;
          return this.prescriptionService.getPrescriptionById(id).pipe(
            map(res => {
              if (res?.successful && res.data?.['prescription']) {
                this.prescription = res.data['prescription'] as Prescription;
                if (this.prescription?.patient?.id) {
                  this.userService.findById(this.prescription.patient.id).pipe(
                    catchError(() => of(null))
                  ).subscribe(userRes => {
                    this.patient = userRes?.data;
                  });
                }
              } else if ((res as any)?.id) {
                this.prescription = res as unknown as Prescription;
              } else {
                this.error = 'Prescription not found';
              }
              return of(true);
            })
          );
        }),
        catchError(err => {
          this.error = err?.message || 'Failed to load prescription';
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

  get medicines(): any[] {
    if (!this.prescription) return [];
    const p = this.prescription as any;
    return p.medicines || p.medicine || [];
  }

  get tests(): any[] {
    if (!this.prescription) return [];
    const p = this.prescription as any;
    if (Array.isArray(p.testEntityList) && p.testEntityList.length) {
      return p.testEntityList;
    }
    if (Array.isArray(p.tests) && p.tests.length) {
      return p.tests;
    }
    return p.test ? [p.test] : [];
  }

  get totalPrice(): number {
    return this.medicines.reduce((sum, m) => sum + (m.price || 0), 0);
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

  formatPrice(n: number): string {
    try {
      return new Intl.NumberFormat('fr-MA', { minimumFractionDigits: 2, maximumFractionDigits: 2 }).format(n || 0) + ' MAD';
    } catch {
      return `${(n || 0).toFixed(2)} MAD`;
    }
  }

  printView(): void {
    if (!this.prescription) return;
    const meds = this.medicines.map((m: any) => ({
      name: m.medicineName || m.name || '—',
      strength: m.medicineStrength || undefined,
      form: m.dosageForm || undefined,
      instructions: m.instructions || undefined,
    }));
    const p = this.patient || {};
    this.pdf.generatePrescriptionPdf({
      prescriptionId: this.prescription.id || '—',
      date: this.formatDate(this.prescription.prescriptionDate || this.prescription.createdAt),
      doctorName: this.prescription?.doctor?.name || '—',
      doctorSpeciality: this.prescription?.doctor?.doctorSpeciality || undefined,
      doctorLicense: this.prescription?.doctor?.doctorLicense || undefined,
      patientName: p.name || this.prescription?.patient?.name || '—',
      patientAge: p.age ? `${p.age} ans` : undefined,
      patientGender: p.gender || undefined,
      medicines: meds,
      notes: this.prescription.notes || undefined,
      tests: this.tests.length > 0 ? this.tests.map((t: any) => ({ name: t.testName || '—', description: t.description || undefined })) : undefined,
      filename: `prescription-${this.prescription.id || 'draft'}`,
    });
  }

  goBack(): void {
    this.router.navigate(['/prescriptions']);
  }

  t(key: string): string {
    return this.lang.instant(key);
  }

  translateRxStatus(status: string | undefined): string {
    if (!status) return '';
    const key = 'RX.STATUS_' + status;
    const translated = this.lang.instant(key);
    return translated === key ? status : translated;
  }
}
