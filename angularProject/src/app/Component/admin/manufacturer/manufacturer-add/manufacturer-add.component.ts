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
import { Manufacturer } from '../manufacturer.model';
import { ManufacturerService } from '../manufacturer.service';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { ApiResponse } from '../../../../util/api.response.model';

@Component({
  selector: 'app-manufacturer-add',
  templateUrl: './manufacturer-add.component.html',
  styleUrls: ['./manufacturer-add.component.css']
})
export class ManufacturerAddComponent implements OnInit, OnChanges {
  @Input() embedded = false;
  @Input() manufacturerId: number | null = null;

  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  manufacturer: Manufacturer = new Manufacturer();
  id?: number;

  loading = false;
  saving = false;
  submitted = false;
  formError: string | null = null;

  constructor(
    private manufacturerService: ManufacturerService,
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
    if (this.embedded && (changes['manufacturerId'] || changes['embedded'])) {
      this.applyEmbeddedId();
    }
  }

  private applyEmbeddedId(): void {
    if (this.manufacturerId != null) {
      this.id = this.manufacturerId;
      this.loadManufacturer(this.manufacturerId);
    } else {
      this.id = undefined;
      this.resetForm();
    }
  }

  private resetForm(): void {
    this.manufacturer = new Manufacturer();
    this.manufacturer.manufacturerName = '';
    this.manufacturer.address = '';
    this.manufacturer.contactNumber = '';
    this.manufacturer.email = '';
    this.submitted = false;
    this.formError = null;
  }

  private loadManufacturer(id: number): void {
    this.loading = true;
    this.formError = null;
    this.manufacturerService.getManufacturerById(id).subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful && (response.data?.['manufacturer'] || response.data?.manufacturer)) {
          const raw = (response.data['manufacturer'] || response.data.manufacturer) as Manufacturer;
          this.manufacturer = { ...new Manufacturer(), ...raw };
        } else {
          this.formError = response?.message || this.t('MFG.LOAD_ERROR');
          this.toast.error(this.formError!);
        }
        this.loading = false;
      },
      error: err => {
        this.formError = err?.error?.message || this.t('MFG.LOAD_ERROR');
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
      ? this.manufacturerService.updateManufacturer(this.id, this.manufacturer)
      : this.manufacturerService.createManufacturer(this.manufacturer);

    req.subscribe({
      next: (response: ApiResponse) => {
        this.saving = false;
        if (response?.successful) {
          this.toast.success(response.message || this.t('MFG.SAVE_OK'));
          if (this.embedded) {
            this.saved.emit();
          } else {
            this.resetForm();
            form.resetForm();
          }
        } else {
          this.formError = response?.message || this.t('MFG.SAVE_ERROR');
          this.toast.error(this.formError!);
        }
      },
      error: err => {
        this.saving = false;
        this.formError = err?.error?.message || this.t('MFG.SAVE_ERROR');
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
