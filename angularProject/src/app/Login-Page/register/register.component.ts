import { Component } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { NgForm } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiResponse } from '../../util/api.response.model';
import { environment } from '../../../environments/environment';
import { AppLang, LanguageService } from '../../core/language.service';
import { ThemeService } from '../../core/theme.service';
import { ToastService } from '../../core/toast.service';

@Component({
  selector: 'app-register',
  templateUrl: './register.component.html',
  styleUrls: ['./register.component.css']
})
export class RegisterComponent {
  selectedFile: File | null = null;
  loading = false;
  submitted = false;
  errorMessage: string | null = null;
  successMessage: string | null = null;

  constructor(
    private http: HttpClient,
    private router: Router,
    public languageService: LanguageService,
    public theme: ThemeService,
    private toast: ToastService
  ) {}

  switchLang(lang: AppLang): void {
    this.languageService.setLanguage(lang);
  }

  toggleTheme(): void {
    this.theme.toggle();
  }

  onFileChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files && input.files.length ? input.files[0] : null;
    this.selectedFile = null;
    this.errorMessage = null;

    if (!file) {
      return;
    }

    const maxBytes = 2 * 1024 * 1024;
    const allowed = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp'];
    if (!allowed.includes(file.type)) {
      this.errorMessage = this.languageService.instant('REGISTER.IMAGE_TYPE');
      this.toast.error(this.errorMessage!);
      input.value = '';
      return;
    }
    if (file.size > maxBytes) {
      this.errorMessage = this.languageService.instant('REGISTER.IMAGE_SIZE');
      this.toast.error(this.errorMessage!);
      input.value = '';
      return;
    }
    this.selectedFile = file;
  }

  onSubmit(form: NgForm): void {
    this.submitted = true;
    this.errorMessage = null;
    this.successMessage = null;

    if (form.invalid) {
      this.errorMessage = this.languageService.instant('LOGIN.REQUIRED');
      return;
    }

    const userData = {
      ...form.value,
      role: 'PATIENT',
      cell: String(form.value.cell ?? ''),
      preferredLanguage: form.value.preferredLanguage || this.languageService.currentLang
    };

    const formData = new FormData();
    formData.append('user', new Blob([JSON.stringify(userData)], { type: 'application/json' }));
    if (this.selectedFile) {
      formData.append('imageFile', this.selectedFile, this.selectedFile.name);
    }

    this.loading = true;
    this.http
      .post<ApiResponse>(`${environment.apiBaseUrl}/api/user/saveUser`, formData, {
        withCredentials: true,
      })
      .subscribe({
      next: res => {
        this.loading = false;
        if (res?.successful === false) {
          this.errorMessage = res.message || this.languageService.instant('REGISTER.FAIL');
          this.toast.error(this.errorMessage!);
          return;
        }
        this.successMessage = this.languageService.instant('REGISTER.SUCCESS');
        this.toast.success(this.successMessage);
        setTimeout(() => this.router.navigate(['/login']), 900);
      },
      error: err => {
        this.loading = false;
        this.errorMessage = err?.error?.message || this.languageService.instant('REGISTER.FAIL');
        this.toast.error(this.errorMessage!);
      }
    });
  }
}
