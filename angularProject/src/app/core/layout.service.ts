import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class LayoutService {
  private readonly sidebarOpenSubject = new BehaviorSubject<boolean>(true);
  private readonly mobileOpenSubject = new BehaviorSubject<boolean>(false);

  readonly sidebarOpen$ = this.sidebarOpenSubject.asObservable();
  readonly mobileOpen$ = this.mobileOpenSubject.asObservable();

  get sidebarOpen(): boolean {
    return this.sidebarOpenSubject.value;
  }

  get mobileOpen(): boolean {
    return this.mobileOpenSubject.value;
  }

  toggleSidebar(): void {
    if (typeof window !== 'undefined' && window.innerWidth < 992) {
      this.mobileOpenSubject.next(!this.mobileOpenSubject.value);
    } else {
      this.sidebarOpenSubject.next(!this.sidebarOpenSubject.value);
      // After CSS transition, force reflow (Chart.js, grids, etc.)
      this.notifyContentResize();
    }
  }

  /**
   * Dispatch window resize after sidebar width animation so charts/layout
   * recompute against the new main content width.
   */
  notifyContentResize(): void {
    if (typeof window === 'undefined') {
      return;
    }
    // Mid-transition + after transition (0.25s)
    setTimeout(() => window.dispatchEvent(new Event('resize')), 50);
    setTimeout(() => window.dispatchEvent(new Event('resize')), 280);
  }

  closeMobile(): void {
    this.mobileOpenSubject.next(false);
  }

  /** Explicit mobile drawer open/close (PrimeNG p-drawer two-way binding). */
  setMobileOpen(open: boolean): void {
    this.mobileOpenSubject.next(!!open);
  }

  openMobile(): void {
    this.mobileOpenSubject.next(true);
  }
}
