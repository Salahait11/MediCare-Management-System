import { Component, OnDestroy, OnInit } from '@angular/core';
import { NavigationEnd, Router, RouterOutlet } from '@angular/router';
import { Subscription, filter } from 'rxjs';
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
  animations: [routeAnimations],
})
export class AppComponent implements OnInit, OnDestroy {
  title = CLINIC.name;
  /** Hide public marketing chrome on full-bleed auth pages. */
  showPublicChrome = true;
  private sub?: Subscription;

  constructor(
    protected authService: AuthService,
    private languageService: LanguageService,
    private themeService: ThemeService,
    public layout: LayoutService,
    private router: Router,
  ) {}

  ngOnInit(): void {
    void this.languageService;
    void this.themeService;
    if (typeof document !== 'undefined') {
      document.title = CLINIC.name;
    }
    // Restore SPA session from HttpOnly cookie (no JWT in localStorage)
    if (this.authService.isLoggedIn()) {
      this.authService.restoreSession().subscribe();
    }
    this.updatePublicChrome(this.router.url);
    this.sub = this.router.events
      .pipe(filter((e): e is NavigationEnd => e instanceof NavigationEnd))
      .subscribe((e) => this.updatePublicChrome(e.urlAfterRedirects || e.url));
  }

  ngOnDestroy(): void {
    this.sub?.unsubscribe();
  }

  private updatePublicChrome(url: string): void {
    const path = (url || '').split('?')[0];
    this.showPublicChrome = !['/login', '/register'].includes(path);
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
