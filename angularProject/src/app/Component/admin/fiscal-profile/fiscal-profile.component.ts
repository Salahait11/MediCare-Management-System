import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { FiscalService } from './fiscal.service';
import { FiscalProfileModel } from './fiscal.model';
import { ToastService } from '../../../core/toast.service';
import { LanguageService } from '../../../core/language.service';
import { ApiResponse } from '../../../util/api.response.model';

@Component({
  selector: 'app-fiscal-profile',
  templateUrl: './fiscal-profile.component.html',
  styleUrls: ['./fiscal-profile.component.css']
})
export class FiscalProfileComponent implements OnInit {
  fiscalForm!: FormGroup;
  loading = false;
  saving = false;
  error: string | null = null;

  constructor(
    private fb: FormBuilder,
    private fiscalService: FiscalService,
    private toast: ToastService,
    private language: LanguageService
  ) {}

  ngOnInit(): void {
    this.initForm();
    this.loadProfile();
  }

  initForm(): void {
    this.fiscalForm = this.fb.group({
      id: [null],
      legalName: ['', Validators.required],
      tradeName: [''],
      ice: [''],
      ifTaxId: [''],
      rc: [''],
      patente: [''],
      cnss: [''],
      addressLine: [''],
      city: [''],
      postalCode: [''],
      country: [''],
      phone: [''],
      email: [''],
      website: [''],
      capitalMad: [0],
      defaultTvaRate: [0],
      invoicePrefix: [''],
      legalFooter: [''],
      bankRib: [''],
      bankName: [''],
      currency: ['MAD'],
      active: [true]
    });
  }

  loadProfile(): void {
    this.loading = true;
    this.error = null;
    this.fiscalService.getProfile().subscribe({
      next: (res: ApiResponse) => {
        if (res.successful && res.data) {
          const profile = res.data['profile'] || res.data;
          this.fiscalForm.patchValue(profile);
        }
        this.loading = false;
      },
      error: err => {
        this.error = err?.error?.message || this.t('COMMON.ERROR');
        this.loading = false;
      }
    });
  }

  onSubmit(): void {
    if (this.fiscalForm.invalid) {
      this.fiscalForm.markAllAsTouched();
      return;
    }

    this.saving = true;
    const profile: FiscalProfileModel = this.fiscalForm.value;

    this.fiscalService.updateProfile(profile).subscribe({
      next: (res: ApiResponse) => {
        if (res.successful) {
          this.toast.success(this.t('FISCAL.UPDATE_SUCCESS'));
          if (res.data) {
             const updatedProfile = res.data['profile'] || res.data;
             this.fiscalForm.patchValue(updatedProfile);
          }
        } else {
          this.toast.error(res.message || this.t('COMMON.ERROR'));
        }
        this.saving = false;
      },
      error: err => {
        this.toast.error(err?.error?.message || this.t('COMMON.ERROR'));
        this.saving = false;
      }
    });
  }

  t(key: string): string {
    return this.language.instant(key);
  }
}
