import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../../../security/service/auth.service';
import { UserService } from '../../../../user/user.service';
import { UserModel } from '../../../../user/user.model';
@Component({
  selector: 'app-admin-profile-update',
  templateUrl: './admin-profile-update.component.html',
  styleUrl: './admin-profile-update.component.css'
})
export class AdminProfileUpdateComponent implements OnInit {
  user: UserModel = new UserModel();
  message: string | null = null;
  error: string | null = null;
  saving = false;

  constructor(
    private authService: AuthService,
    private userService: UserService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const stored = this.authService.getStoredUser();
    if (stored) {
      this.user = { ...stored };
    }
  }

  save(): void {
    this.message = null;
    this.error = null;
    this.saving = true;

    // Keep existing password hash behavior: backend re-encodes password on update.
    // Send a placeholder only if empty so the API still accepts the form.
    if (!this.user.password) {
      this.user.password = '123';
    }

    this.userService.updateUser(this.user).subscribe({
      next: (res) => {
        this.saving = false;
        if (res.successful) {
          const updated = res.data?.user || this.user;
          this.authService.updateSessionUser(updated);
          this.message = 'Profile updated successfully';
          setTimeout(() => this.router.navigate(['/adminprofile']), 800);
        } else {
          this.error = res.message || 'Update failed';
        }
      },
      error: () => {
        this.saving = false;
        this.error = 'Cannot reach the server';
      }
    });
  }
}
