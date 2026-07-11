import { Component, HostListener } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../security/service/auth.service';
import { Role } from '../../user/user.model';
import { AppLang, LanguageService } from '../../core/language.service';
import { ThemeService } from '../../core/theme.service';
import { LayoutService } from '../../core/layout.service';

@Component({
  selector: 'app-header',
  templateUrl: './app-header.component.html',
  styleUrl: './app-header.component.scss'
})
export class AppHeaderComponent {
  menuOpen = false;

  constructor(
    protected authService: AuthService,
    private router: Router,
    public languageService: LanguageService,
    public theme: ThemeService,
    public layout: LayoutService
  ) {}

  @HostListener('document:click')
  onDocClick(): void {
    this.menuOpen = false;
  }

  toggleMenu(event: Event): void {
    event.stopPropagation();
    this.menuOpen = !this.menuOpen;
  }

  switchLang(lang: AppLang): void {
    this.languageService.setLanguage(lang);
  }

  toggleTheme(): void {
    this.theme.toggle();
  }

  toggleSidebar(): void {
    this.layout.toggleSidebar();
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  roleLabelKey(role: Role | string | null): string {
    if (!role) {
      return 'ROLE.ADMIN';
    }
    return `ROLE.${role}`;
  }

  profileLink(role: Role | string | null): string {
    switch (role) {
      case Role.ADMIN:
        return '/adminprofile';
      case Role.NURSE:
        return '/nurseprofile';
      case Role.PATIENT:
        return '/patientprofile';
      case Role.RECEPTIONIST:
        return '/receptionist-profile';
      default:
        return '/dashboard';
    }
  }

  userName(): string {
    return this.authService.getStoredUser()?.name || '';
  }

  protected readonly Role = Role;
}
