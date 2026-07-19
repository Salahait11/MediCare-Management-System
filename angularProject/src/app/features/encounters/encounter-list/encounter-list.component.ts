import { Component, OnInit, ViewChild } from '@angular/core';
import { Router } from '@angular/router';
import { Table } from 'primeng/table';
import { ConfirmationService } from 'primeng/api';
import { EncounterService } from '../services/encounter.service';
import { Encounter, EncounterStatusFilter } from '../models/encounter.model';
import { ApiResponse } from '../../../util/api.response.model';
import { ToastService } from '../../../core/toast.service';
import { LanguageService } from '../../../core/language.service';

@Component({
  selector: 'app-encounter-list',
  templateUrl: './encounter-list.component.html',
  styleUrls: ['./encounter-list.component.css'],
  providers: [ConfirmationService]
})
export class EncounterListComponent implements OnInit {
  @ViewChild('dt') table?: Table;

  encounters: Encounter[] = [];
  loading = true;
  error: string | null = null;

  globalFilter = '';
  statusFilter: EncounterStatusFilter = 'ALL';

  readonly statusOptions: { labelKey: string; value: EncounterStatusFilter }[] = [
    { labelKey: 'ENCOUNTER.FILTER_ALL', value: 'ALL' },
    { labelKey: 'ENCOUNTER.FILTER_PLANNED', value: 'PLANNED' },
    { labelKey: 'ENCOUNTER.FILTER_IN_PROGRESS', value: 'IN_PROGRESS' },
    { labelKey: 'ENCOUNTER.FILTER_COMPLETED', value: 'COMPLETED' },
    { labelKey: 'ENCOUNTER.FILTER_CANCELLED', value: 'CANCELLED' }
  ];

  readonly rowsPerPageOptions = [5, 10, 20, 50];

  constructor(
    private encounterService: EncounterService,
    private toast: ToastService,
    private language: LanguageService,
    private confirmation: ConfirmationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadEncounters();
  }

  loadEncounters(): void {
    this.loading = true;
    this.error = null;
    this.encounterService.getAllEncounters().subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.encounters = (response.data?.['encounters'] as Encounter[]) || [];
        } else {
          this.encounters = [];
          this.error = response?.message || this.t('ENCOUNTER.LOAD_ERROR');
        }
        this.loading = false;
      },
      error: err => {
        this.encounters = [];
        this.error = err?.error?.message || this.t('ENCOUNTER.LOAD_ERROR');
        this.loading = false;
      }
    });
  }

  get filteredEncounters(): Encounter[] {
    let list = this.encounters;
    if (this.statusFilter !== 'ALL') {
      list = list.filter(e => e.status === this.statusFilter);
    }
    const q = (this.globalFilter || '').trim().toLowerCase();
    if (q) {
      list = list.filter(e => {
        const hay = [
          e.patientName,
          e.doctorName,
          e.diagnosis,
          e.notes,
          e.encounterDate ? String(e.encounterDate) : '',
          e.type,
          e.status
        ].filter(Boolean).join(' ').toLowerCase();
        return hay.includes(q);
      });
    }
    return list;
  }

  openNew(): void {
    this.router.navigate(['/encounters/new']);
  }

  openEdit(encounter: Encounter): void {
    this.router.navigate(['/encounters', encounter.id, 'edit']);
  }

  viewDetail(encounter: Encounter): void {
    this.router.navigate(['/encounters', encounter.id]);
  }

  clearFilters(): void {
    this.globalFilter = '';
    this.statusFilter = 'ALL';
    this.table?.clear();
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

  private t(key: string, params?: Record<string, string | number>): string {
    return this.language.instant(key, params);
  }
}
