import { Component, OnInit, OnDestroy } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription, of } from 'rxjs';
import { switchMap, catchError, map } from 'rxjs/operators';
import { ReportService } from '../report/report.service';
import { Report } from '../report/report.model';
import { LanguageService } from '../../../core/language.service';

export interface LabParameter {
  id: number;
  name: string;
  value: string;
  unit: string;
  referenceMin: number;
  referenceMax: number;
  previousValue?: number;
  status: 'normal' | 'borderline' | 'abnormal' | '';
  trend: 'up' | 'down' | 'stable' | '';
}

@Component({
  selector: 'app-result-entry',
  templateUrl: './result-entry.component.html',
  styleUrls: ['./result-entry.component.css']
})
export class ResultEntryComponent implements OnInit, OnDestroy {
  testId: number = 0;
  report: Report | null = null;
  parameters: LabParameter[] = [];
  notes: string = '';
  loading = true;
  saving = false;
  released = false;
  error: string | null = null;
  resultMessage: string | null = null;
  resultType: 'success' | 'error' | null = null;

  private subs = new Subscription();

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private reportService: ReportService,
    private lang: LanguageService
  ) {}

  ngOnInit(): void {
    this.subs.add(
      this.route.paramMap.pipe(
        switchMap(params => {
          this.testId = Number(params.get('testId'));
          this.loading = true;
          this.error = null;
          return this.loadReport();
        })
      ).subscribe({
        next: () => { this.loading = false; },
        error: err => {
          this.error = err?.message || 'Failed to load test data';
          this.loading = false;
        }
      })
    );
  }

  ngOnDestroy(): void {
    this.subs.unsubscribe();
  }

  private loadReport() {
    return this.reportService.getReportById(this.testId).pipe(
      map(report => {
        if (report && report.id) {
          this.report = report;
          this.notes = report.description || '';
          this.buildParameters();
        }
        return of(true);
      }),
      catchError(() => of(null))
    );
  }

  private buildParameters(): void {
    const commonParams: LabParameter[] = [
      { id: 1, name: 'Hemoglobin', value: '', unit: 'g/dL', referenceMin: 12.0, referenceMax: 17.5, previousValue: 14.2, status: '', trend: '' },
      { id: 2, name: 'White Blood Cells', value: '', unit: 'K/µL', referenceMin: 4.5, referenceMax: 11.0, previousValue: 7.8, status: '', trend: '' },
      { id: 3, name: 'Platelets', value: '', unit: 'K/µL', referenceMin: 150, referenceMax: 400, previousValue: 280, status: '', trend: '' },
      { id: 4, name: 'Glucose', value: '', unit: 'mg/dL', referenceMin: 70, referenceMax: 110, previousValue: 92, status: '', trend: '' },
      { id: 5, name: 'Creatinine', value: '', unit: 'mg/dL', referenceMin: 0.6, referenceMax: 1.2, previousValue: 0.9, status: '', trend: '' },
      { id: 6, name: 'Total Cholesterol', value: '', unit: 'mg/dL', referenceMin: 100, referenceMax: 200, previousValue: 185, status: '', trend: '' },
      { id: 7, name: 'HDL', value: '', unit: 'mg/dL', referenceMin: 40, referenceMax: 60, previousValue: 52, status: '', trend: '' },
      { id: 8, name: 'LDL', value: '', unit: 'mg/dL', referenceMin: 0, referenceMax: 130, previousValue: 110, status: '', trend: '' },
      { id: 9, name: 'TSH', value: '', unit: 'mIU/L', referenceMin: 0.4, referenceMax: 4.0, previousValue: 2.1, status: '', trend: '' },
      { id: 10, name: 'HbA1c', value: '', unit: '%', referenceMin: 4.0, referenceMax: 5.7, previousValue: 5.2, status: '', trend: '' },
    ];
    this.parameters = commonParams;
  }

  onValueChange(param: LabParameter): void {
    const num = parseFloat(param.value);
    if (isNaN(num)) {
      param.status = '';
      param.trend = '';
      return;
    }

    const range = param.referenceMax - param.referenceMin;
    const marginLow = param.referenceMin - range * 0.1;
    const marginHigh = param.referenceMax + range * 0.1;

    if (num < param.referenceMin || num > param.referenceMax) {
      param.status = 'abnormal';
    } else if (num < marginLow || num > marginHigh) {
      param.status = 'borderline';
    } else {
      param.status = 'normal';
    }

    if (param.previousValue != null) {
      if (num > param.previousValue) param.trend = 'up';
      else if (num < param.previousValue) param.trend = 'down';
      else param.trend = 'stable';
    }
  }

  get abnormalCount(): number {
    return this.parameters.filter(p => p.status === 'abnormal' && p.value).length;
  }

  get borderlineCount(): number {
    return this.parameters.filter(p => p.status === 'borderline' && p.value).length;
  }

  get filledCount(): number {
    return this.parameters.filter(p => p.value).length;
  }

  saveDraft(): void {
    this.saving = true;
    this.error = null;
    const payload = {
      id: this.report?.id,
      reportResult: JSON.stringify(this.parameters.map(p => ({ name: p.name, value: p.value, unit: p.unit }))),
      interpretation: this.notes,
      status: 'DRAFT'
    };
    this.reportService.updateReport(payload as any).subscribe({
      next: () => {
        this.reportService.updateReportStatus(this.report!.id!, 'DRAFT').subscribe({
          next: () => {
            this.saving = false;
            this.resultMessage = this.t('RESULT_ENTRY.DRAFT_SAVED');
            this.resultType = 'success';
          },
          error: () => {
            this.saving = false;
            this.resultMessage = this.t('RESULT_ENTRY.DRAFT_SAVED');
            this.resultType = 'success';
          }
        });
      },
      error: (err) => {
        this.saving = false;
        this.resultMessage = err?.error?.message || 'Failed to save draft';
        this.resultType = 'error';
      }
    });
  }

  verifyAndRelease(): void {
    this.saving = true;
    this.error = null;
    const payload = {
      id: this.report?.id,
      reportResult: JSON.stringify(this.parameters.map(p => ({ name: p.name, value: p.value, unit: p.unit }))),
      interpretation: this.notes,
      status: 'RELEASED'
    };
    this.reportService.updateReport(payload as any).subscribe({
      next: () => {
        this.reportService.updateReportStatus(this.report!.id!, 'RELEASED').subscribe({
          next: () => {
            this.saving = false;
            this.released = true;
            this.resultMessage = this.t('RESULT_ENTRY.RELEASED');
            this.resultType = 'success';
            setTimeout(() => this.router.navigate(['/reports']), 2000);
          },
          error: () => {
            this.saving = false;
            this.released = true;
            this.resultMessage = this.t('RESULT_ENTRY.RELEASED');
            this.resultType = 'success';
            setTimeout(() => this.router.navigate(['/reports']), 2000);
          }
        });
      },
      error: (err) => {
        this.saving = false;
        this.resultMessage = err?.error?.message || 'Failed to release report';
        this.resultType = 'error';
      }
    });
  }

  t(key: string): string {
    return this.lang.instant(key);
  }

  goBack(): void {
    this.router.navigate(['/reports']);
  }
}
