import { Component } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../security/service/auth.service';
import { AppLang, LanguageService } from '../../core/language.service';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrl: './login.component.css'
})
export class LoginComponent {
  loginForm: FormGroup;
  errorMessage: string | null = null;

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private authService: AuthService,
    public languageService: LanguageService
  ) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });
  }

  switchLang(lang: AppLang): void {
    this.languageService.setLanguage(lang);
  }

  onSubmit() {
    if (this.loginForm.valid) {
      this.errorMessage = null;
      const { email, password } = this.loginForm.value;
      this.authService.login(email, password).subscribe({
        next: success => {
          if (success) {
            // Apply user preferred language if present
            const user = this.authService.getStoredUser() as any;
            if (user?.preferredLanguage === 'en' || user?.preferredLanguage === 'fr') {
              this.languageService.setLanguage(user.preferredLanguage);
            }
            this.router.navigate(['/dashboard']);
          } else {
            this.errorMessage = this.languageService.instant('LOGIN.ERROR');
          }
        },
        error: () => {
          this.errorMessage = this.languageService.instant('LOGIN.SERVER');
        }
      });
    } else {
      this.errorMessage = this.languageService.instant('LOGIN.REQUIRED');
    }
  }
}
