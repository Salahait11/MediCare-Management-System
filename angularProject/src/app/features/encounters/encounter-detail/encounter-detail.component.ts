import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { EncounterService } from '../services/encounter.service';
import { Encounter } from '../models/encounter.model';
import { ApiResponse } from '../../../util/api.response.model';
import { ToastService } from '../../../core/toast.service';
import { LanguageService } from '../../../core/language.service';
import { PdfService } from '../../../core/pdf.service';

@Component({
  selector: 'app-encounter-detail',
  templateUrl: './encounter-detail.component.html',
  styleUrls: ['./encounter-detail.component.css']
})
export class EncounterDetailComponent implements OnInit {
  encounter: Encounter | null = null;
  loading = true;
  error: string | null = null;

  constructor(
    private encounterService: EncounterService,
    private toast: ToastService,
    private language: LanguageService,
    private route: ActivatedRoute,
    private router: Router,
    private pdf: PdfService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadEncounter(Number(id));
    } else {
      this.router.navigate(['/encounters']);
    }
  }

  loadEncounter(id: number): void {
    this.loading = true;
    this.error = null;
    this.encounterService.getEncounterById(id).subscribe({
      next: (res: ApiResponse) => {
        if (res?.successful && res.data?.['encounter']) {
          this.encounter = res.data['encounter'] as Encounter;
        } else {
          this.error = res?.message || this.t('ENCOUNTER.LOAD_ERROR');
        this.toast.error(this.error || 'Unknown error');
        }
        this.loading = false;
      },
      error: err => {
        this.error = err?.error?.message || this.t('ENCOUNTER.LOAD_ERROR');
        this.toast.error(this.error || 'Unknown error');
        this.loading = false;
      }
    });
  }

  editEncounter(): void {
    if (this.encounter?.id) {
      this.router.navigate(['/encounters', this.encounter.id, 'edit']);
    }
  }

  goBack(): void {
    this.router.navigate(['/encounters']);
  }

  statusSeverity(status: string): any {
    switch (status) {
      case 'PLANNED': return 'warn';
      case 'IN_PROGRESS': return 'info';
      case 'COMPLETED': return 'success';
      case 'CANCELLED': return 'danger';
      default: return 'secondary';
    }
  }

  statusLabelKey(status: string): string {
    switch (status) {
      case 'PLANNED': return 'ENCOUNTER.STATUS_PLANNED';
      case 'IN_PROGRESS': return 'ENCOUNTER.STATUS_IN_PROGRESS';
      case 'COMPLETED': return 'ENCOUNTER.STATUS_COMPLETED';
      case 'CANCELLED': return 'ENCOUNTER.STATUS_CANCELLED';
      default: return 'ENCOUNTER.STATUS_UNKNOWN';
    }
  }

  typeLabelKey(type: string): string {
    switch (type) {
      case 'INITIAL': return 'ENCOUNTER.TYPE_INITIAL';
      case 'FOLLOW_UP': return 'ENCOUNTER.TYPE_FOLLOW_UP';
      case 'EMERGENCY': return 'ENCOUNTER.TYPE_EMERGENCY';
      default: return type;
    }
  }

  printInvoice(): void {
    if (!this.encounter || !this.encounter.invoiceId) {
      return;
    }
    const enc = this.encounter;
    const invoiceDate = enc.encounterDate
      ? new Date(enc.encounterDate).toLocaleDateString('fr-MA')
      : new Date().toLocaleDateString('fr-MA');

    this.pdf.generateInvoicePdf({
      header: {
        clinicName: 'MediCare',
        invoiceLabel: 'FACTURE DE CONSULTATION',
        invoiceNumber: enc.invoiceNumber || enc.invoiceId || '—',
        invoiceDate,
        status: enc.invoiceStatus || undefined,
        description: `Consultation Médicale — ${enc.patientName || 'Patient'} — Médecin: ${enc.doctorName || '—'}`,
        amountHt: enc.invoiceAmountHt,
        tvaRate: enc.invoiceTvaRate,
        amountTva: enc.invoiceAmountTva,
        amountTtc: enc.invoiceAmountTtc,
      },
      patient: {
        name: enc.patientName || '—',
      },
      items: [{
        index: 1,
        name: 'Consultation Médicale',
        detail1: enc.type || '—',
        detail2: enc.diagnosis || '—',
        price: `${enc.invoiceAmountHt ?? 300} MAD HT`,
      }],
      itemHeaders: {
        num: '#',
        name: 'Prestation',
        detail1: 'Type',
        detail2: 'Diagnostic',
        price: 'Montant HT',
      },
      totals: [
        { label: 'Montant HT',     value: `${enc.invoiceAmountHt  ?? 300} MAD` },
        { label: 'TVA (20%)',       value: `${enc.invoiceAmountTva ?? 60}  MAD` },
        { label: 'Total TTC',       value: `${enc.invoiceAmountTtc ?? 360} MAD`, isDue: true },
      ],
      footer: {
        thanks: 'Merci pour votre confiance.',
        note: 'Facture générée automatiquement lors de la clôture de la consultation.',
      },
      filename: `facture-consultation-${enc.id || 'draft'}`,
    });
  }

  private t(key: string, params?: Record<string, string | number>): string {
    return this.language.instant(key, params);
  }
}
