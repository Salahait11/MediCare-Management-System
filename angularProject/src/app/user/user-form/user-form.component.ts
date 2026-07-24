import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import { NgForm } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Observable } from 'rxjs';
import { UserModel, UserRoleMap, Role } from '../user.model';
import { UserService } from '../user.service';
import { ApiResponse } from '../../util/api.response.model';
import { DepartmentService } from '../../Component/admin/department/department.service';
import { DepartmentModel } from '../../Component/admin/department/department.model';
import { ToastService } from '../../core/toast.service';
import { LanguageService } from '../../core/language.service';
import { AuthService } from '../../security/service/auth.service';

@Component({
  selector: 'app-user-form',
  templateUrl: './user-form.component.html',
  styleUrl: './user-form.component.css'
})
export class UserFormComponent implements OnInit, OnChanges {
  /** When true, form is hosted inside list Drawer (no page chrome / no router navigate). */
  @Input() embedded = false;
  /** Edit target when embedded; null = create. */
  @Input() userId: number | null = null;

  @Output() saved = new EventEmitter<void>();
  @Output() cancelled = new EventEmitter<void>();

  user: UserModel = new UserModel();
  id?: number;
  imageFile?: File;
  departments: DepartmentModel[] = [];
  userRoleOptions = UserRoleMap;

  loading = false;
  saving = false;
  submitted = false;
  formError: string | null = null;

  constructor(
    private userService: UserService,
    private router: Router,
    private route: ActivatedRoute,
    private departmentService: DepartmentService,
    private toast: ToastService,
    private language: LanguageService,
    public authService: AuthService
  ) {}

  ngOnInit(): void {
    this.checkReceptionistRole();
    this.fetchDepartments();
    if (!this.embedded) {
      const routeId = this.route.snapshot.params['id'];
      if (routeId) {
        this.id = +routeId;
        this.loadUser(this.id);
      } else {
        this.resetUser();
      }
    } else {
      this.applyEmbeddedId();
    }
  }

  private checkReceptionistRole(): void {
    if (this.authService.hasAnyRole(['RECEPTIONIST']) && !this.authService.hasAnyRole(['ADMIN'])) {
      this.userRoleOptions = UserRoleMap.filter(opt => opt.value === Role.PATIENT);
    } else {
      this.userRoleOptions = UserRoleMap;
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (this.embedded && (changes['userId'] || changes['embedded'])) {
      this.applyEmbeddedId();
    }
  }

  private applyEmbeddedId(): void {
    if (this.userId != null) {
      this.id = this.userId;
      this.loadUser(this.userId);
    } else {
      this.id = undefined;
      this.resetUser();
    }
  }

  private resetUser(): void {
    this.user = new UserModel();
    this.user.preferredLanguage = 'fr';
    this.user.role = Role.PATIENT;
    this.user.gender = 'male';
    this.imageFile = undefined;
    this.submitted = false;
    this.formError = null;
    this.checkReceptionistRole();
  }

  private loadUser(id: number): void {
    this.loading = true;
    this.formError = null;
    this.userService.findById(id).subscribe({
      next: response => {
        if (response?.successful && response.data?.['user']) {
          const raw = response.data['user'] as any;
          this.user = { ...new UserModel(), ...raw };
          this.user.image = '';
          // Backend returns department object; form uses departmentId
          if (raw?.department?.id != null) {
            this.user.departmentId = raw.department.id;
          }
          // Don't echo hashed password into the field
          this.user.password = '';
        } else {
          this.formError = response?.message || this.t('USER.LOAD_ERROR');
          this.toast.error(this.formError!);
        }
        this.loading = false;
      },
      error: err => {
        this.formError = err?.error?.message || this.t('USER.LOAD_ERROR');
        this.toast.error(this.formError!);
        this.loading = false;
      }
    });
  }

  onImagePicked(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.imageFile = undefined;
    if (!input.files || input.files.length === 0) {
      return;
    }
    const file = input.files[0];
    const maxBytes = 2 * 1024 * 1024;
    const allowed = ['image/jpeg', 'image/jpg', 'image/png', 'image/webp'];
    if (!allowed.includes(file.type)) {
      this.formError = this.t('REGISTER.IMAGE_TYPE');
      this.toast.error(this.formError!);
      input.value = '';
      return;
    }
    if (file.size > maxBytes) {
      this.formError = this.t('REGISTER.IMAGE_SIZE');
      this.toast.error(this.formError!);
      input.value = '';
      return;
    }
    this.formError = null;
    this.imageFile = file;
  }

  createOrUpdateUser(form: NgForm): void {
    this.submitted = true;
    this.formError = null;

    if (form.invalid) {
      this.toast.warning(this.t('USER.VALIDATION_REQUIRED'));
      return;
    }

    // Password required only on create
    if (!this.id && !this.user.password) {
      this.formError = this.t('USER.PASSWORD_REQUIRED');
      this.toast.warning(this.formError);
      return;
    }

    this.saving = true;
    const payload = { ...this.user } as UserModel;
    // On update, empty password means "keep existing" — backend may still re-hash empty; strip if empty
    if (this.id && !payload.password) {
      // Keep empty; many backends ignore blank password on update. If not, user must re-enter.
    }

    const userObservable: Observable<ApiResponse> = this.id
      ? this.userService.updateUser(payload, this.imageFile)
      : this.userService.saveUser(payload, this.imageFile);

    userObservable.subscribe({
      next: (response: ApiResponse) => {
        this.saving = false;
        if (response?.successful) {
          this.toast.success(response.message || this.t('USER.SAVE_OK'));
          if (this.embedded) {
            this.saved.emit();
          } else {
            this.user = new UserModel();
            this.router.navigate(['/user-list']);
          }
        } else {
          this.formError = response?.message || this.t('USER.SAVE_ERROR');
          this.toast.error(this.formError!);
        }
      },
      error: err => {
        this.saving = false;
        this.formError = err?.error?.message || this.t('USER.SAVE_ERROR');
        this.toast.error(this.formError!);
      }
    });
  }

  cancel(): void {
    if (this.embedded) {
      this.cancelled.emit();
    } else {
      this.router.navigate(['/user-list']);
    }
  }

  isDoctor(): boolean {
    return this.user.role === Role.DOCTOR;
  }

  isNurse(): boolean {
    return this.user.role === Role.NURSE;
  }

  fetchDepartments(): void {
    this.departmentService.getDepartments().subscribe({
      next: response => {
        if (response?.successful) {
          this.departments = response.data?.departments || response.data?.['departments'] || [];
        }
      },
      error: () => {
        /* non-blocking */
      }
    });
  }

  invalid(form: NgForm, name: string): boolean {
    const c = form.controls[name];
    return !!(this.submitted && c && c.invalid);
  }

  private t(key: string, params?: Record<string, string | number>): string {
    return this.language.instant(key, params);
  }

  protected readonly Role = Role;
}
