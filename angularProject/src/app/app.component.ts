import { Component, OnInit } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { AuthService } from './security/service/auth.service';
import { LanguageService } from './core/language.service';
import { ThemeService } from './core/theme.service';
import { LayoutService } from './core/layout.service';
import { CLINIC } from './core/branding';
import { routeAnimations } from './core/route-animations';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrl: './app.component.css',
  animations: [routeAnimations]
})
export class AppComponent implements OnInit {
  title = CLINIC.name;

  constructor(
    protected authService: AuthService,
    private languageService: LanguageService,
    private themeService: ThemeService,
    public layout: LayoutService
  ) {}

  ngOnInit(): void {
    void this.languageService;
    void this.themeService;
    if (typeof document !== 'undefined') {
      document.title = CLINIC.name;
    }
  }

  prepareRoute(outlet: RouterOutlet | null): string {
    if (!outlet?.isActivated) {
      return '';
    }
    const data = outlet.activatedRouteData?.['animation'];
    if (data) {
      return String(data);
    }
    return outlet.activatedRoute?.snapshot?.routeConfig?.path || '';
  }
}
