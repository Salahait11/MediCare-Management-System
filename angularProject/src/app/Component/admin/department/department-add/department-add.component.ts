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
import { DepartmentService } from '../department.service';
import { DepartmentModel } from '../department.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { ApiResponse } from '../../../../util/api.response.model';

@Component({
  selector: 'app-department-add',
  templateUrl: './department-add.component.html',
  styleUrls: ['./department-add.component.css']
})
export class DepartmentAddComponent implements OnInit, OnChanges {
  @Input() embedded = false;
  @Input() departmentId: number | null = null;

  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  department: DepartmentModel = new DepartmentModel();
  id?: number;

  loading = false;
  saving = false;
  submitted = false;
  formError: string | null = null;

  constructor(
    private departmentService: DepartmentService,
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
    if (this.embedded && (changes['departmentId'] || changes['embedded'])) {
      this.applyEmbeddedId();
    }
  }

  private applyEmbeddedId(): void {
    if (this.departmentId != null) {
      this.id = this.departmentId;
      this.loadDepartment(this.departmentId);
    } else {
      this.id = undefined;
      this.resetForm();
    }
  }

  private resetForm(): void {
    this.department = new DepartmentModel();
    this.department.departmentName = '';
    this.department.description = '';
    this.submitted = false;
    this.formError = null;
  }

  private loadDepartment(id: number): void {
    this.loading = true;
    this.formError = null;
    this.departmentService.getDepartmentById(id).subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful && (response.data?.['department'] || response.data?.department)) {
          const raw = (response.data['department'] || response.data.department) as DepartmentModel;
          this.department = { ...new DepartmentModel(), ...raw };
        } else {
          this.formError = response?.message || this.t('DEPT.LOAD_ERROR');
          this.toast.error(this.formError!);
        }
        this.loading = false;
      },
      error: err => {
        this.formError = err?.error?.message || this.t('DEPT.LOAD_ERROR');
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
      ? this.departmentService.updateDepartment(this.id, this.department)
      : this.departmentService.addDepartment(this.department);

    req.subscribe({
      next: (response: ApiResponse) => {
        this.saving = false;
        if (response?.successful) {
          this.toast.success(response.message || this.t('DEPT.SAVE_OK'));
          if (this.embedded) {
            this.saved.emit();
          } else {
            this.resetForm();
            form.resetForm();
          }
        } else {
          this.formError = response?.message || this.t('DEPT.SAVE_ERROR');
          this.toast.error(this.formError!);
        }
      },
      error: err => {
        this.saving = false;
        this.formError = err?.error?.message || this.t('DEPT.SAVE_ERROR');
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

  /** Legacy alias */
  onSubmit(form: NgForm): void {
    this.createOrUpdate(form);
  }
}
