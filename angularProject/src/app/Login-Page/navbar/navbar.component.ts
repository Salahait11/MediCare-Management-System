import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../security/service/auth.service';
import { Router } from '@angular/router';
import { Role } from '../../user/user.model';
import { AppLang, LanguageService } from '../../core/language.service';

@Component({
  selector: 'app-navbar',
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.css']
})
export class NavbarComponent implements OnInit {

  constructor(
    protected authService: AuthService,
    private router: Router,
    public languageService: LanguageService
  ) { }

  ngOnInit(): void {}

  switchLang(lang: AppLang): void {
    this.languageService.setLanguage(lang);
  }

  logout() {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  roleLabelKey(role: Role | string | null): string {
    if (!role) {
      return 'ROLE.ADMIN';
    }
    return `ROLE.${role}`;
  }

  protected readonly Role = Role;
}
