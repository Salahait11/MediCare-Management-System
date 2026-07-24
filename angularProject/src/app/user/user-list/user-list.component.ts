import { Component, OnInit, ViewChild } from '@angular/core';
import { Table } from 'primeng/table';
import { ConfirmationService } from 'primeng/api';
import { UserModel, Role, UserRoleMap } from '../user.model';
import { UserService } from '../user.service';
import { ApiResponse } from '../../util/api.response.model';
import { ToastService } from '../../core/toast.service';
import { LanguageService } from '../../core/language.service';
import { AuthService } from '../../security/service/auth.service';

@Component({
  selector: 'app-user-list',
  templateUrl: './user-list.component.html',
  styleUrls: ['./user-list.component.css'],
  providers: [ConfirmationService]
})
export class UserListComponent implements OnInit {
  @ViewChild('dt') table?: Table;

  users: UserModel[] = [];
  loading = true;
  error: string | null = null;

  /** Server-side pagination */
  totalRecords = 0;
  pageIndex = 0;
  pageSize = 10;

  /** Toolbar filters */
  globalFilter = '';
  roleFilter: Role | null = null;

  /** Tab state */
  activeTab = 'ALL';

  readonly roleTabs = UserRoleMap.map(r => ({
    labelKey: `ROLE.${r.value}`,
    value: r.value as Role
  }));

  readonly allTabs = [
    { labelKey: 'USER.FILTER_ALL_ROLES', value: 'ALL' },
    ...this.roleTabs
  ];

  /** Drawer form (Phase D pilot) */
  drawerOpen = false;
  editUserId: number | null = null;

  readonly rowsPerPageOptions = [5, 10, 20, 50];

  constructor(
    private userService: UserService,
    private toast: ToastService,
    private language: LanguageService,
    private confirmation: ConfirmationService,
    public authService: AuthService
  ) {}

  get isAdmin(): boolean {
    return this.authService.hasAnyRole(['ADMIN']);
  }

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(page = this.pageIndex, size = this.pageSize): void {
    this.loading = true;
    this.error = null;
    this.pageIndex = page;
    this.pageSize = size;

    const request$ = this.activeTab === 'ALL'
      ? this.userService.findAllUsers({ page, size })
      : this.userService.findUsersByRole(this.activeTab, { page, size });

    request$.subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.users = (response.data?.['users'] as UserModel[]) || [];
          this.totalRecords = Number(response.data?.['totalElements'] ?? this.users.length);
        } else {
          this.users = [];
          this.totalRecords = 0;
          this.error = response?.message || this.t('USER.LOAD_ERROR');
          if (/no users/i.test(this.error || '')) {
            this.error = null;
          }
        }
        this.loading = false;
      },
      error: err => {
        this.users = [];
        this.totalRecords = 0;
        this.error = err?.error?.message || this.t('USER.LOAD_ERROR');
        this.loading = false;
      }
    });
  }


  onPage(event: { first?: number | null; rows?: number | null }): void {
    const rows = event.rows ?? this.pageSize;
    const first = event.first ?? 0;
    const page = rows > 0 ? Math.floor(first / rows) : 0;
    this.loadUsers(page, rows);
  }

  get filteredUsers(): UserModel[] {
    let list = this.users;
    if (this.roleFilter) {
      list = list.filter(u => String(u.role).toUpperCase() === String(this.roleFilter).toUpperCase());
    }
    const q = (this.globalFilter || '').trim().toLowerCase();
    if (q) {
      list = list.filter(u => {
        const hay = [u.name, u.email, u.cell, u.cin, u.role, u.address]
          .filter(Boolean)
          .join(' ')
          .toLowerCase();
        return hay.includes(q);
      });
    }
    return list;
  }

  openCreate(): void {
    this.editUserId = null;
    this.drawerOpen = true;
  }

  openEdit(user: UserModel): void {
    this.editUserId = user.id;
    this.drawerOpen = true;
  }

  closeDrawer(): void {
    this.drawerOpen = false;
    this.editUserId = null;
  }

  onFormSaved(): void {
    this.closeDrawer();
    this.loadUsers();
  }

  confirmDelete(user: UserModel): void {
    this.confirmation.confirm({
      message: this.t('USER.DELETE_CONFIRM', { name: user.name || user.email || String(user.id) }),
      header: this.t('USER.DELETE'),
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      rejectButtonStyleClass: 'p-button-text',
      acceptLabel: this.t('USER.DELETE'),
      rejectLabel: this.t('COMMON.CANCEL'),
      accept: () => this.deleteUser(user.id)
    });
  }

  private deleteUser(id: number): void {
    this.userService.deleteUser(id).subscribe({
      next: (response: ApiResponse) => {
        if (response?.successful) {
          this.toast.success(response.message || this.t('USER.DELETE_OK'));
          this.loadUsers();
        } else {
          this.toast.error(response?.message || this.t('USER.DELETE_ERROR'));
        }
      },
      error: err => {
        this.toast.error(err?.error?.message || this.t('USER.DELETE_ERROR'));
      }
    });
  }

  onTabSelect(value: string): void {
    this.activeTab = value;
    this.roleFilter = value === 'ALL' ? null : (value as Role);
    this.loadUsers(0, this.pageSize);
  }

  clearFilters(): void {
    this.globalFilter = '';
    this.onTabSelect('ALL');
    this.table?.clear();
  }

  roleSeverity(role: string | Role | null | undefined): 'success' | 'info' | 'warn' | 'danger' | 'secondary' | 'contrast' {
    switch (String(role || '').toUpperCase()) {
      case Role.ADMIN:
        return 'danger';
      case Role.DOCTOR:
        return 'info';
      case Role.NURSE:
        return 'success';
      case Role.PHARMACIST:
        return 'warn';
      case Role.LAB:
        return 'secondary';
      case Role.RECEPTIONIST:
        return 'contrast';
      case Role.PATIENT:
        return 'success';
      default:
        return 'secondary';
    }
  }

  /** Status is not in DB — derive a lightweight UI signal (no mock invent: incomplete profile vs active). */
  userStatus(user: UserModel): 'ACTIVE' | 'INCOMPLETE' {
    const hasCore = !!(user?.email && user?.name && user?.role);
    return hasCore ? 'ACTIVE' : 'INCOMPLETE';
  }

  statusSeverity(user: UserModel): 'success' | 'warn' {
    return this.userStatus(user) === 'ACTIVE' ? 'success' : 'warn';
  }

  statusLabelKey(user: UserModel): string {
    return this.userStatus(user) === 'ACTIVE' ? 'USER.STATUS_ACTIVE' : 'USER.STATUS_INCOMPLETE';
  }

  roleLabelKey(role: string | Role): string {
    return `ROLE.${role}`;
  }

  private t(key: string, params?: Record<string, string | number>): string {
    return this.language.instant(key, params);
  }
}
