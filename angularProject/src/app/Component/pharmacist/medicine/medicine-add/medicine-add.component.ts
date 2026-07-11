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
import { MedicineService } from '../medicine.service';
import { ManufacturerService } from '../../../admin/manufacturer/manufacturer.service';
import { Manufacturer } from '../../../admin/manufacturer/manufacturer.model';
import { Medicine } from '../medicine.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { ApiResponse } from '../../../../util/api.response.model';

@Component({
  selector: 'app-medicine-add',
  templateUrl: './medicine-add.component.html',
  styleUrls: ['./medicine-add.component.css']
})
export class MedicineAddComponent implements OnInit, OnChanges {
  @Input() embedded = false;
  @Input() medicineId: number | null = null;

  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  manufacturers: Manufacturer[] = [];
  medicine: Medicine = this.emptyMedicine();

  id?: number;
  manufacturerId: number | null = null;

  loading = false;
  saving = false;
  submitted = false;
  formError: string | null = null;

  constructor(
    private medicineService: MedicineService,
    private manufacturerService: ManufacturerService,
    private toast: ToastService,
    private language: LanguageService
  ) {}

  ngOnInit(): void {
    this.loadManufacturers();
    if (this.embedded) {
      this.applyEmbeddedId();
    } else {
      this.resetForm();
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (this.embedded && (changes['medicineId'] || changes['embedded'])) {
      this.applyEmbeddedId();
    }
  }

  private applyEmbeddedId(): void {
    if (this.medicineId != null) {
      this.id = this.medicineId;
      this.loadMedicine(this.medicineId);
    } else {
      this.id = undefined;
      this.resetForm();
    }
  }

  private emptyMedicine(): Medicine {
    const m = new Medicine();
    m.medicineName = '';
    m.dosageForm = '';
    m.instructions = '';
    m.medicineStrength = '';
    m.price = 0;
    m.stock = 0;
    m.manufacturer = { id: 0, name: '' };
    return m;
  }

  private resetForm(): void {
    this.medicine = this.emptyMedicine();
    this.manufacturerId = null;
    this.submitted = false;
    this.formError = null;
  }

  private loadManufacturers(): void {
    this.manufacturerService.getManufacturers().subscribe({
      next: response => {
        if (response?.successful) {
          this.manufacturers = (response.data?.['manufacturers'] as Manufacturer[]) || [];
        }
      },
      error: () => {
        /* non-blocking */
      }
    });
  }

  private loadMedicine(id: number): void {
    this.loading = true;
    this.formError = null;
    this.medicineService.getMedicineById(id).subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful && response.data?.['medicine']) {
          const raw = response.data['medicine'] as any;
          this.medicine = { ...this.emptyMedicine(), ...raw };
          this.manufacturerId = raw?.manufacturer?.id ?? null;
          if (!this.medicine.manufacturer) {
            this.medicine.manufacturer = { id: 0, name: '' };
          }
        } else {
          this.formError = response?.message || this.t('MED.LOAD_ERROR');
          this.toast.error(this.formError!);
        }
        this.loading = false;
      },
      error: err => {
        this.formError = err?.error?.message || this.t('MED.LOAD_ERROR');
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
    if (!this.manufacturerId) {
      this.formError = this.t('MED.MANUFACTURER_REQUIRED');
      this.toast.warning(this.formError);
      return;
    }

    this.medicine.manufacturer = {
      id: Number(this.manufacturerId),
      name: this.manufacturers.find(m => m.id === Number(this.manufacturerId))?.manufacturerName || ''
    };

    this.saving = true;
    const req = this.id
      ? this.medicineService.updateMedicine(this.id, this.medicine)
      : this.medicineService.addMedicine({
          id: 0,
          medicineName: this.medicine.medicineName,
          dosageForm: this.medicine.dosageForm,
          instructions: this.medicine.instructions,
          medicineStrength: this.medicine.medicineStrength,
          price: Number(this.medicine.price) || 0,
          stock: Number(this.medicine.stock) || 0,
          manufacturer: { id: Number(this.manufacturerId) }
        });

    req.subscribe({
      next: (response: ApiResponse) => {
        this.saving = false;
        if (response?.successful) {
          this.toast.success(response?.message || this.t('MED.SAVE_OK'));
          if (this.embedded) {
            this.saved.emit();
          } else {
            this.resetForm();
            form.resetForm();
          }
        } else {
          this.formError = response?.message || this.t('MED.SAVE_ERROR');
          this.toast.error(this.formError!);
        }
      },
      error: err => {
        this.saving = false;
        this.formError = err?.error?.message || this.t('MED.SAVE_ERROR');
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
