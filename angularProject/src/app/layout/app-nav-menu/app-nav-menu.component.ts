import { Component, EventEmitter, OnInit, Output } from '@angular/core';
import { NavigationEnd, Router } from '@angular/router';
import { Observable } from 'rxjs';
import { filter, map, shareReplay } from 'rxjs/operators';
import { AuthService } from '../../security/service/auth.service';
import { Role } from '../../user/user.model';

@Component({
  selector: 'app-nav-menu',
  templateUrl: './app-nav-menu.component.html',
  styleUrl: './app-nav-menu.component.scss'
})
export class AppNavMenuComponent implements OnInit {
  @Output() navigated = new EventEmitter<void>();

  openMenus: Record<string, boolean> = {};
  currentUrl = '';

  /** Single subscription for the template (avoids N× async pipes). */
  readonly role$: Observable<Role | null> = this.authService.getRole().pipe(
    map(r => this.authService.normalizeRole(r)),
    shareReplay({ bufferSize: 1, refCount: true })
  );

  constructor(
    protected authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.currentUrl = this.router.url;
    this.router.events
      .pipe(filter((e): e is NavigationEnd => e instanceof NavigationEnd))
      .subscribe(e => {
        this.currentUrl = e.urlAfterRedirects;
      });
  }

  toggleMenu(key: string, event?: Event): void {
    event?.preventDefault();
    event?.stopPropagation();
    this.openMenus[key] = !this.openMenus[key];
  }

  isOpen(key: string): boolean {
    return !!this.openMenus[key];
  }

  onNavigate(): void {
    this.navigated.emit();
  }

  is(role: Role | null, expected: Role): boolean {
    return role === expected;
  }

  protected readonly Role = Role;
}
