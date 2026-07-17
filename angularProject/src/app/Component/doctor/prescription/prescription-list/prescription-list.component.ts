import { Component, OnInit, ViewChild } from '@angular/core';
import { Router } from '@angular/router';
import { Table } from 'primeng/table';
import { ConfirmationService } from 'primeng/api';
import { PrescriptionService } from '../prescription.service';
import { Prescription } from '../prescription.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { AuthService } from '../../../../security/service/auth.service';
import { Role } from '../../../../user/user.model';
import { PdfService } from '../../../../core/pdf.service';

@Component({
  selector: 'app-prescription-list',
  templateUrl: './prescription-list.component.html',
  styleUrls: ['./prescription-list.component.css'],
  providers: [ConfirmationService]
})
export class PrescriptionListComponent implements OnInit {
  @ViewChild('dt') table?: Table;

  prescriptions: Prescription[] = [];
  loading = true;
  error: string | null = null;
  globalFilter = '';

  canWrite = false;
  canCreate = false;

  readonly rowsPerPageOptions = [5, 10, 20, 50];

  constructor(
    private prescriptionService: PrescriptionService,
    private router: Router,
    private toast: ToastService,
    private language: LanguageService,
    private confirmation: ConfirmationService,
    private authService: AuthService,
    private pdf: PdfService
  ) {}

  ngOnInit(): void {
    const role = String(this.authService.getStoredUser()?.role || '').toUpperCase();
    this.canCreate = role === Role.ADMIN || role === Role.DOCTOR;
    this.canWrite = this.canCreate;
    this.loadPrescriptions();
  }

  loadPrescriptions(): void {
    this.loading = true;
    this.error = null;
    this.prescriptionService.listPrescriptions().subscribe({
      next: list => {
        this.prescriptions = list || [];
        this.loading = false;
      },
      error: err => {
        this.prescriptions = [];
        this.error = err?.error?.message || this.t('RX.LOAD_ERROR');
        this.loading = false;
      }
    });
  }

  get filtered(): Prescription[] {
    const q = (this.globalFilter || '').trim().toLowerCase();
    if (!q) {
      return this.prescriptions;
    }
    return this.prescriptions.filter(p => {
      const patient = this.patientName(p);
      const doctor = this.doctorName(p);
      const meds = this.medicineNames(p);
      const hay = [patient, doctor, meds, p.notes, String(p.id ?? '')].join(' ').toLowerCase();
      return hay.includes(q);
    });
  }

  patientName(p: any): string {
    return p?.patient?.name || p?.user?.name || '—';
  }

  doctorName(p: any): string {
    return p?.doctor?.name || '—';
  }

  medicineNames(p: any): string {
    const list = p?.medicines || p?.medicine || [];
    if (!Array.isArray(list) || !list.length) {
      return '—';
    }
    return list.map((m: any) => m.medicineName || m.name).filter(Boolean).join(', ');
  }

  medicineCount(p: any): number {
    const list = p?.medicines || p?.medicine || [];
    return Array.isArray(list) ? list.length : 0;
  }

  openCreate(): void {
    if (!this.canCreate) {
      return;
    }
    this.router.navigate(['/prescriptions/create']);
  }

  viewPrescription(id: number): void {
    this.router.navigate([`/prescriptions/${id}`]);
  }

  printPrescription(prescription: any): void {
    this.pdf.generateDocumentPdf({
      title: `${this.t('RX.DETAILS')} #${prescription.id}`,
      subtitle: this.formatDate(prescription.prescriptionDate || prescription.createdAt),
      sections: [
        {
          heading: this.t('RX.PATIENT_INFO'),
          rows: [
            { label: this.t('RX.PATIENT_NAME'), value: this.patientName(prescription) },
            { label: this.t('RX.DOCTOR'), value: this.doctorName(prescription) },
          ]
        },
        {
          heading: this.t('RX.MEDICINES'),
          rows: this.extractMedicines(prescription).map(m => ({
            label: m.name,
            value: `${m.strength || ''} ${m.form || ''}`.trim() || '—'
          }))
        },
        {
          heading: this.t('RX.NOTES'),
          rows: [{ label: this.t('RX.NOTES'), value: prescription.notes || '—' }]
        }
      ],
      filename: `prescription-${prescription.id || 'draft'}`
    });
  }

  private extractMedicines(prescription: any): { name: string; strength?: string; form?: string }[] {
    const list = prescription?.medicines || prescription?.medicine || [];
    if (!Array.isArray(list)) return [];
    return list.map((m: any) => ({
      name: m.medicineName || m.name || '—',
      strength: m.medicineStrength,
      form: m.dosageForm,
    }));
  }

  private formatDate(d: Date | string | undefined): string {
    if (!d) return '';
    try {
      const locale = this.language.currentLang === 'en' ? 'en-GB' : 'fr-MA';
      return new Intl.DateTimeFormat(locale, { day: '2-digit', month: 'short', year: 'numeric' }).format(new Date(d));
    } catch {
      return String(d);
    }
  }

  confirmDelete(p: any): void {
    if (!this.canWrite) {
      return;
    }
    this.confirmation.confirm({
      message: this.t('RX.DELETE_CONFIRM', { name: this.patientName(p) }),
      header: this.t('RX.DELETE'),
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      rejectButtonStyleClass: 'p-button-text',
      acceptLabel: this.t('RX.DELETE'),
      rejectLabel: this.t('COMMON.CANCEL'),
      accept: () => this.deletePrescription(p.id)
    });
  }

  private deletePrescription(id: number): void {
    this.prescriptionService.deletePrescription(id).subscribe({
      next: () => {
        this.toast.success(this.t('RX.DELETE_OK'));
        this.loadPrescriptions();
      },
      error: err => {
        this.toast.error(err?.error?.message || this.t('RX.DELETE_ERROR'));
      }
    });
  }

  clearFilters(): void {
    this.globalFilter = '';
    this.table?.clear();
  }

  private t(key: string, params?: Record<string, string | number>): string {
    return this.language.instant(key, params);
  }
}
