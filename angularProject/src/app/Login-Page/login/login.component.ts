import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../security/service/auth.service';
import { AppLang, LanguageService } from '../../core/language.service';
import { ThemeService } from '../../core/theme.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css'],
})
export class LoginComponent {
  loginForm: FormGroup;
  errorMessage: string | null = null;
  loading = false;
  showPassword = false;
  submitted = false;

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private authService: AuthService,
    public languageService: LanguageService,
    public theme: ThemeService,
  ) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required],
      totpCode: [''],
    });
  }

  get showEmailError(): boolean {
    const c = this.loginForm.get('email');
    return !!(this.submitted && c && c.invalid);
  }

  get showPasswordError(): boolean {
    const c = this.loginForm.get('password');
    return !!(this.submitted && c && c.invalid);
  }

  switchLang(lang: AppLang): void {
    this.languageService.setLanguage(lang);
  }

  toggleTheme(): void {
    this.theme.toggle();
  }

  onSubmit(): void {
    this.submitted = true;
    this.errorMessage = null;

    if (this.loginForm.invalid) {
      this.errorMessage = this.languageService.instant('LOGIN.REQUIRED');
      return;
    }

    this.loading = true;
    const { email, password, totpCode } = this.loginForm.value;
    this.authService
      .login(email, password, totpCode?.trim() || undefined)
      .subscribe({
        next: (success) => {
          this.loading = false;
          if (success) {
            const user = this.authService.getStoredUser() as any;
            if (
              user?.preferredLanguage === 'en' ||
              user?.preferredLanguage === 'fr'
            ) {
              this.languageService.setLanguage(user.preferredLanguage);
            }
            this.router.navigate(['/dashboard']);
          } else {
            this.errorMessage = this.languageService.instant('LOGIN.ERROR');
          }
        },
        error: () => {
          this.loading = false;
          this.errorMessage = this.languageService.instant('LOGIN.SERVER');
        },
      });
  }
}
