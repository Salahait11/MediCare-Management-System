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
import { ReportService } from '../report.service';
import { Report } from '../report.model';
import { Role, UserModel } from '../../../../user/user.model';
import { Test } from '../../test/test.model';
import { UserService } from '../../../../user/user.service';
import { TestService } from '../../test/test.service';
import { ApiResponse } from '../../../../util/api.response.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';

@Component({
  selector: 'app-report-create',
  templateUrl: './report-create.component.html',
  styleUrls: ['./report-create.component.css']
})
export class ReportCreateComponent implements OnInit, OnChanges {
  @Input() embedded = false;
  @Input() reportId: number | null = null;
  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  patients: UserModel[] = [];
  tests: Test[] = [];
  selectedPatientId: number | null = null;
  selectedTestId: number | null = null;

  reportName = '';
  reportResult = '';
  sampleId = '';
  description = '';
  interpretation = '';

  id?: number;
  loading = false;
  saving = false;
  submitted = false;
  formError: string | null = null;

  reportResults: string[] = [
    'RBC: within normal range',
    'Glucose: normal',
    'Cholesterol: normal',
    'Urine protein: normal',
    'BUN: normal',
    'Creatinine: normal',
    'Electrolytes: normal'
  ];

  constructor(
    private userService: UserService,
    private testService: TestService,
    private reportService: ReportService,
    private toast: ToastService,
    private language: LanguageService
  ) {}

  ngOnInit(): void {
    this.loadPatients();
    this.loadTests();
    if (this.embedded) {
      this.applyEmbeddedId();
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (this.embedded && (changes['reportId'] || changes['embedded'])) {
      this.applyEmbeddedId();
    }
  }

  private applyEmbeddedId(): void {
    if (this.reportId != null) {
      this.id = this.reportId;
      this.loadReport(this.reportId);
    } else {
      this.id = undefined;
      this.resetForm();
    }
  }

  private resetForm(): void {
    this.reportName = '';
    this.reportResult = '';
    this.sampleId = '';
    this.description = '';
    this.interpretation = '';
    this.selectedPatientId = null;
    this.selectedTestId = null;
    this.submitted = false;
    this.formError = null;
  }

  private loadPatients(): void {
    this.userService.findUsersByRole('PATIENT').subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.patients =
            (response.data?.['users'] as UserModel[]) ||
            (response.data?.['PATIENT'] as UserModel[]) ||
            [];
        }
      }
    });
  }

  private loadTests(): void {
    this.testService.getAllTests().subscribe({
      next: (response: ApiResponse) => {
        if (response?.data?.['tests']) {
          this.tests = response.data['tests'] as Test[];
        }
      }
    });
  }

  private loadReport(id: number): void {
    this.loading = true;
    this.reportService.getById(String(id)).subscribe({
      next: (response: any) => {
        const raw = response?.data?.report || response?.data?.['report'] || response;
        if (raw && raw.id) {
          this.reportName = raw.reportName || '';
          this.reportResult = raw.reportResult || '';
          this.sampleId = raw.sampleId || '';
          this.description = raw.description || '';
          this.interpretation = raw.interpretation || '';
          this.selectedPatientId = raw.patient?.id || raw.user?.id || null;
          this.selectedTestId = raw.testEntity?.id || raw.test?.id || null;
        }
        this.loading = false;
      },
      error: () => {
        this.formError = this.t('LAB.LOAD_ERROR');
        this.loading = false;
      }
    });
  }

  onTestChange(): void {
    const t = this.tests.find(x => x.id === this.selectedTestId);
    if (t) {
      this.reportName = 'Report - ' + t.testName;
    }
  }

  createOrUpdate(form: NgForm): void {
    this.submitted = true;
    if (form.invalid || !this.selectedPatientId || !this.selectedTestId) {
      this.toast.warning(this.t('USER.VALIDATION_REQUIRED'));
      return;
    }

    const patient = new UserModel();
    patient.id = this.selectedPatientId;
    const test: any = { id: this.selectedTestId };

    const payload: any = {
      id: this.id || 0,
      reportName: this.reportName,
      description: this.description,
      sampleId: this.sampleId,
      reportResult: this.reportResult,
      interpretation: this.interpretation,
      testDate: new Date(),
      patient,
      testEntity: test,
      user: patient,
      test
    };

    this.saving = true;
    const req = this.id
      ? this.reportService.updateReport(payload)
      : this.reportService.createReport(payload);

    req.subscribe({
      next: () => {
        this.saving = false;
        this.toast.success(this.t('LAB.SAVE_OK'));
        if (this.embedded) {
          this.saved.emit();
        } else {
          this.resetForm();
        }
      },
      error: err => {
        this.saving = false;
        this.formError = err?.error?.message || this.t('LAB.SAVE_ERROR');
        this.toast.error(this.formError!);
      }
    });
  }

  cancel(): void {
    if (this.embedded) {
      this.cancelled.emit();
    } else {
      this.resetForm();
    }
  }

  private t(key: string): string {
    return this.language.instant(key);
  }

  protected readonly Role = Role;
}
