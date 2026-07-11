import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../security/service/auth.service';
import { Role } from '../../user/user.model';
import { LayoutService } from '../../core/layout.service';
import { Router, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs/operators';

@Component({
  selector: 'app-sidebar',
  templateUrl: './sidebar.component.html',
  styleUrl: './sidebar.component.css'
})
export class SidebarComponent implements OnInit {
  openMenus: Record<string, boolean> = {};
  currentUrl = '';

  constructor(
    protected authService: AuthService,
    public layout: LayoutService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.currentUrl = this.router.url;
    this.router.events
      .pipe(filter((e): e is NavigationEnd => e instanceof NavigationEnd))
      .subscribe(e => {
        this.currentUrl = e.urlAfterRedirects;
        this.layout.closeMobile();
      });
  }

  toggleMenu(key: string, event?: Event): void {
    event?.preventDefault();
    this.openMenus[key] = !this.openMenus[key];
  }

  isOpen(key: string): boolean {
    return !!this.openMenus[key];
  }

  isActive(path: string): boolean {
    return this.currentUrl === path || this.currentUrl.startsWith(path + '/');
  }

  protected readonly Role = Role;
}
