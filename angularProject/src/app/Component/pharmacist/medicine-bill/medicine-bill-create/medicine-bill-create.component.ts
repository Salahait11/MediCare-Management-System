import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnInit,
  Output,
  SimpleChanges,
} from '@angular/core';
import { NgForm } from '@angular/forms';
import { MedicineBillService } from '../medicine-bill.service';
import { MedicineService } from '../../medicine/medicine.service';
import { MedicineBill } from '../medicine-bill.model';
import { Medicine } from '../../medicine/medicine.model';
import { ApiResponse } from '../../../../util/api.response.model';
import { ToastService } from '../../../../core/toast.service';
import { LanguageService } from '../../../../core/language.service';
import { AuthService } from '../../../../security/service/auth.service';
import { UserModel } from '../../../../user/user.model';
import { BillStatus } from '../medicine-bill-status';

@Component({
  selector: 'app-medicine-bill-create',
  templateUrl: './medicine-bill-create.component.html',
  styleUrls: ['./medicine-bill-create.component.css'],
})
export class MedicineBillCreateComponent implements OnInit, OnChanges {
  @Input() embedded = false;
  @Input() billId: number | null = null;

  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  bill: MedicineBill = new MedicineBill();
  availableMedicines: Medicine[] = [];
  selectedMedicines: Medicine[] = [];
  totalAmount = 0;

  id?: number;
  loading = false;
  saving = false;
  submitted = false;
  formError: string | null = null;
  invoiceDateInput = '';

  constructor(
    private billService: MedicineBillService,
    private medicineService: MedicineService,
    private toast: ToastService,
    private language: LanguageService,
    private authService: AuthService,
  ) {}

  ngOnInit(): void {
    this.loadMedicines();
    if (this.embedded) {
      this.applyEmbeddedId();
    } else {
      this.resetForm();
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (this.embedded && (changes['billId'] || changes['embedded'])) {
      this.applyEmbeddedId();
    }
  }

  private applyEmbeddedId(): void {
    if (this.billId != null) {
      this.id = this.billId;
      this.loadBill(this.billId);
    } else {
      this.id = undefined;
      this.resetForm();
    }
  }

  private resetForm(): void {
    this.bill = new MedicineBill();
    this.bill.status = BillStatus.PENDING;
    this.bill.amountPaid = 0;
    this.bill.currency = 'MAD';
    this.selectedMedicines = [];
    this.totalAmount = 0;
    this.invoiceDateInput = this.toInputDate(new Date());
    this.submitted = false;
    this.formError = null;
  }

  private loadMedicines(): void {
    this.medicineService.getAllMedicines().subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful || response?.data?.['medicines']) {
          this.availableMedicines =
            (response.data?.['medicines'] as Medicine[]) || [];
        }
      },
      error: () => {
        /* non-blocking */
      },
    });
  }

  private loadBill(id: number): void {
    this.loading = true;
    this.formError = null;
    this.billService.getBillById(id).subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful && response.data?.['bill']) {
          const raw = response.data['bill'] as any;
          this.bill = { ...new MedicineBill(), ...raw };
          this.selectedMedicines = Array.isArray(raw.medicineList)
            ? raw.medicineList.map((m: Medicine) => ({ ...m }))
            : [];
          if (raw.invoiceDate) {
            this.invoiceDateInput = this.toInputDate(new Date(raw.invoiceDate));
          }
          this.calculateTotal();
        } else {
          this.formError = response?.message || this.t('BILL.LOAD_ERROR');
          this.toast.error(this.formError!);
        }
        this.loading = false;
      },
      error: (err) => {
        this.formError = err?.error?.message || this.t('BILL.LOAD_ERROR');
        this.toast.error(this.formError!);
        this.loading = false;
      },
    });
  }

  addMedicine(): void {
    this.selectedMedicines.push(new Medicine());
    this.calculateTotal();
  }

  onMedicineSelect(row: Medicine, event: Event): void {
    const selectedId = +(event.target as HTMLSelectElement).value;
    const found = this.availableMedicines.find((m) => m.id === selectedId);
    if (found) {
      row.id = found.id;
      row.medicineName = found.medicineName;
      row.price = found.price;
      row.dosageForm = found.dosageForm;
      row.medicineStrength = found.medicineStrength;
    }
    this.calculateTotal();
  }

  removeMedicine(index: number): void {
    this.selectedMedicines.splice(index, 1);
    this.calculateTotal();
  }

  calculateTotal(): void {
    this.totalAmount = this.selectedMedicines.reduce(
      (sum, m) => sum + (Number(m.price) || 0),
      0,
    );
    this.bill.totalAmount = this.totalAmount;
    this.bill.balance = this.calculateBalance();
  }

  calculateBalance(): number {
    const paid = Number(this.bill.amountPaid) || 0;
    const total = Number(this.bill.totalAmount) || 0;
    return Math.max(0, total - paid);
  }

  onPaidChange(): void {
    this.bill.balance = this.calculateBalance();
    if (this.bill.balance <= 0 && this.totalAmount > 0) {
      this.bill.status = BillStatus.PAID;
    } else if (this.bill.status === BillStatus.PAID && this.bill.balance > 0) {
      this.bill.status = BillStatus.PENDING;
    }
  }

  createOrUpdate(form: NgForm): void {
    this.submitted = true;
    this.formError = null;
    this.calculateTotal();
    this.bill.balance = this.calculateBalance();

    if (form.invalid) {
      this.toast.warning(this.t('USER.VALIDATION_REQUIRED'));
      return;
    }
    if (
      !this.selectedMedicines.length ||
      this.selectedMedicines.every((m) => !m.id)
    ) {
      this.formError = this.t('BILL.MEDICINES_REQUIRED');
      this.toast.warning(this.formError);
      return;
    }

    if (this.invoiceDateInput) {
      this.bill.invoiceDate = this.invoiceDateInput as any;
    }

    this.bill.medicineList = this.selectedMedicines.filter((m) => !!m.id);
    this.bill.currency = this.bill.currency || 'MAD';

    // Attach pharmacist if logged in
    const user = this.authService.getStoredUser();
    if (user?.id && !this.id) {
      const ph = new UserModel();
      ph.id = user.id;
      (this.bill as any).pharmacist = ph;
    }

    this.saving = true;
    const req = this.id
      ? this.billService.updateBill(this.id, this.bill)
      : this.billService.createBill(this.bill);

    req.subscribe({
      next: (response: ApiResponse) => {
        this.saving = false;
        if (response?.successful || response?.message) {
          this.toast.success(response?.message || this.t('BILL.SAVE_OK'));
          if (this.embedded) {
            this.saved.emit();
          } else {
            this.resetForm();
            form.resetForm();
          }
        } else {
          this.formError = response?.message || this.t('BILL.SAVE_ERROR');
          this.toast.error(this.formError!);
        }
      },
      error: (err) => {
        this.saving = false;
        this.formError = err?.error?.message || this.t('BILL.SAVE_ERROR');
        this.toast.error(this.formError!);
      },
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

  private toInputDate(d: Date): string {
    const y = d.getFullYear();
    const m = String(d.getMonth() + 1).padStart(2, '0');
    const day = String(d.getDate()).padStart(2, '0');
    return `${y}-${m}-${day}`;
  }

  private t(key: string): string {
    return this.language.instant(key);
  }

  /** Legacy template alias */
  onSubmit(form: NgForm): void {
    this.createOrUpdate(form);
  }
}
