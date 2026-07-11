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
    }
  }

  closeMobile(): void {
    this.mobileOpenSubject.next(false);
  }
}
