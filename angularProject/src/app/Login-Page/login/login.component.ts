import {ChangeDetectorRef, Component} from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../security/service/auth.service';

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
    private authService: AuthService
  ) {
    this.loginForm = this.fb.group({
      email: ['', [Validators.required, Validators.email]],
      password: ['', Validators.required]
    });
  }

  onSubmit() {
    if (this.loginForm.valid) {
      this.errorMessage = null;
      const { email, password } = this.loginForm.value;
      this.authService.login(email, password)
        .subscribe({
          next: success => {
            if (success) {
              this.router.navigate(['/welcome']);
            } else {
              this.errorMessage = 'Invalid login credentials';
            }
          },
          error: () => {
            this.errorMessage = 'Cannot reach the server. Please try again.';
          }
        });
    } else {
      this.errorMessage = 'Please fill in all required fields correctly';
    }
  }
}
