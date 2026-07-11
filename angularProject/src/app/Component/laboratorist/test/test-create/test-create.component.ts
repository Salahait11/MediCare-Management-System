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
import { TestService } from '../test.service';
import { Test } from '../test.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';

@Component({
  selector: 'app-test-create',
  templateUrl: './test-create.component.html',
  styleUrls: ['./test-create.component.css']
})
export class TestCreateComponent implements OnInit, OnChanges {
  @Input() embedded = false;
  @Input() testId: number | null = null;

  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  test: Test = new Test();
  id?: number;

  loading = false;
  saving = false;
  submitted = false;
  formError: string | null = null;

  constructor(
    private testService: TestService,
    private toast: ToastService,
    private language: LanguageService
  ) {}

  ngOnInit(): void {
    if (this.embedded) {
      this.applyEmbeddedId();
    } else {
      this.resetForm();
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (this.embedded && (changes['testId'] || changes['embedded'])) {
      this.applyEmbeddedId();
    }
  }

  private applyEmbeddedId(): void {
    if (this.testId != null) {
      this.id = this.testId;
      this.loadTest(this.testId);
    } else {
      this.id = undefined;
      this.resetForm();
    }
  }

  private resetForm(): void {
    this.test = new Test();
    this.test.testName = '';
    this.test.description = '';
    this.test.result = '';
    this.test.instructions = '';
    this.submitted = false;
    this.formError = null;
  }

  private loadTest(id: number): void {
    this.loading = true;
    this.formError = null;
    this.testService.getTestById(id).subscribe({
      next: (response: any) => {
        const raw =
          response?.data?.test ||
          response?.data ||
          (response?.id != null ? response : null);
        if (raw && (raw.id != null || raw.testName != null)) {
          this.test = { ...new Test(), ...raw };
        } else {
          this.formError = response?.message || this.t('TEST.LOAD_ERROR');
          this.toast.error(this.formError!);
        }
        this.loading = false;
      },
      error: err => {
        this.formError = err?.error?.message || this.t('TEST.LOAD_ERROR');
        this.toast.error(this.formError!);
        this.loading = false;
      }
    });
  }

  createOrUpdate(form: NgForm): void {
    this.submitted = true;
    this.formError = null;

    if (form.invalid) {
      this.toast.warning(this.t('USER.VALIDATION_REQUIRED'));
      return;
    }

    this.saving = true;
    const req = this.id
      ? this.testService.updateTest(this.id, this.test)
      : this.testService.createTest(this.test);

    req.subscribe({
      next: (response: any) => {
        this.saving = false;
        if (response?.successful === false) {
          this.formError = response?.message || this.t('TEST.SAVE_ERROR');
          this.toast.error(this.formError!);
          return;
        }
        this.toast.success(response?.message || this.t('TEST.SAVE_OK'));
        if (this.embedded) {
          this.saved.emit();
        } else {
          this.resetForm();
          form.resetForm();
        }
      },
      error: err => {
        this.saving = false;
        this.formError = err?.error?.message || this.t('TEST.SAVE_ERROR');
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

  invalid(form: NgForm, name: string): boolean {
    const c = form.controls[name];
    return !!(this.submitted && c && c.invalid);
  }

  private t(key: string): string {
    return this.language.instant(key);
  }
}
