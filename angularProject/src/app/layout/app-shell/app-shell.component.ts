import { Component } from '@angular/core';
import { LayoutService } from '../../core/layout.service';

/**
 * Phase B — Authenticated application shell.
 * Desktop: fixed sidebar. Mobile: PrimeNG Drawer.
 */
@Component({
  selector: 'app-shell',
  templateUrl: './app-shell.component.html',
  styleUrl: './app-shell.component.scss'
})
export class AppShellComponent {
  constructor(public layout: LayoutService) {}

  get mobileOpen(): boolean {
    return this.layout.mobileOpen;
  }

  set mobileOpen(value: boolean) {
    this.layout.setMobileOpen(value);
  }

  onMobileNavigate(): void {
    this.layout.closeMobile();
  }
}
