import { Component, OnInit } from '@angular/core';
import { NgForm } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { AuthService } from '../../security/service/auth.service';
import { UserService } from '../../user/user.service';
import { Role, UserModel } from '../../user/user.model';
import { ToastService } from '../../core/toast.service';
import { LanguageService } from '../../core/language.service';
import { ApiResponse } from '../../util/api.response.model';
import { environment } from '../../../environments/environment';

@Component({
  selector: 'app-profile-page',
  templateUrl: './profile-page.component.html',
  styleUrls: ['./profile-page.component.css']
})
export class ProfilePageComponent implements OnInit {
  user: UserModel | null = null;
  loading = true;
  error: string | null = null;

  drawerOpen = false;
  editUser: UserModel = new UserModel();
  saving = false;
  submitted = false;
  formError: string | null = null;

  /** i18n key for page subtitle (from route data). */
  hintKey = 'PROFILE.HINT_DEFAULT';

  readonly genderOptions = [
    { label: 'Male', value: 'male' },
    { label: 'Female', value: 'female' },
    { label: 'Other', value: 'other' }
  ];

  readonly langOptions = [
    { label: 'Français', value: 'fr' },
    { label: 'English', value: 'en' }
  ];

  constructor(
    private authService: AuthService,
    private userService: UserService,
    private toast: ToastService,
    private language: LanguageService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.hintKey = this.route.snapshot.data['hintKey'] || 'PROFILE.HINT_DEFAULT';
    this.loadProfile();
  }

  get isNurse(): boolean {
    return String(this.user?.role || '').toUpperCase() === Role.NURSE;
  }

  get isDoctor(): boolean {
    return String(this.user?.role || '').toUpperCase() === Role.DOCTOR;
  }

  loadProfile(): void {
    this.loading = true;
    this.error = null;
    const stored = this.authService.getStoredUser();
    if (!stored?.id) {
      this.user = null;
      this.error = this.t('PROFILE.LOAD_ERROR');
      this.loading = false;
      return;
    }

    this.userService.findById(stored.id).subscribe({
      next: (res: ApiResponse) => {
        if (res?.successful && (res.data?.['user'] || res.data?.user)) {
          const raw = (res.data['user'] || res.data.user) as UserModel;
          this.user = { ...new UserModel(), ...raw };
          this.authService.updateSessionUser({ ...this.user, password: undefined as any });
        } else {
          this.user = { ...stored };
          if (!res?.successful) {
            this.error = res?.message || null;
          }
        }
        this.loading = false;
      },
      error: err => {
        this.user = stored ? { ...stored } : null;
        this.error = err?.error?.message || this.t('PROFILE.LOAD_ERROR');
        this.loading = false;
      }
    });
  }

  avatarUrl(user: UserModel | null): string {
    if (!user?.image) {
      return 'assets/img/user.jpg';
    }
    if (user.image.startsWith('http') || user.image.startsWith('assets/')) {
      return user.image;
    }
    const base = environment.apiBaseUrl?.replace(/\/$/, '') || '';
    return `${base}/${user.image.replace(/^\/+/, '')}`;
  }

  openEdit(): void {
    if (!this.user) {
      return;
    }
    this.editUser = { ...this.user, password: '' as any };
    if (this.editUser.birthday) {
      const dateVal = new Date(this.editUser.birthday);
      if (!isNaN(dateVal.getTime())) {
        const year = dateVal.getFullYear();
        const month = String(dateVal.getMonth() + 1).padStart(2, '0');
        const day = String(dateVal.getDate()).padStart(2, '0');
        this.editUser.birthday = `${year}-${month}-${day}` as any;
      }
    }
    this.submitted = false;
    this.formError = null;
    this.drawerOpen = true;
  }

  closeDrawer(): void {
    this.drawerOpen = false;
    this.formError = null;
  }

  save(form: NgForm): void {
    this.submitted = true;
    this.formError = null;
    if (form.invalid || !this.editUser?.id) {
      this.toast.warning(this.t('USER.VALIDATION_REQUIRED'));
      return;
    }

    this.saving = true;
    const payload = { ...this.editUser } as UserModel;
    if (!payload.password) {
      payload.password = '' as any;
    }

    this.userService.updateUser(payload).subscribe({
      next: (res: ApiResponse) => {
        this.saving = false;
        if (res?.successful) {
          const updated = (res.data?.['user'] || res.data?.user || payload) as UserModel;
          const sessionUser = { ...updated, password: undefined as any };
          this.authService.updateSessionUser(sessionUser);
          this.user = sessionUser;
          this.toast.success(res.message || this.t('PROFILE.SAVE_OK'));
          this.closeDrawer();
          this.loadProfile();
        } else {
          this.formError = res?.message || this.t('PROFILE.SAVE_ERROR');
          this.toast.error(this.formError!);
        }
      },
      error: err => {
        this.saving = false;
        this.formError = err?.error?.message || this.t('PROFILE.SAVE_ERROR');
        this.toast.error(this.formError!);
      }
    });
  }

  invalid(form: NgForm, name: string): boolean {
    const c = form.controls[name];
    return !!(this.submitted && c && c.invalid);
  }

  private t(key: string): string {
    return this.language.instant(key);
  }
}
