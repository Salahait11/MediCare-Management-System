import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';
import { StorageUtil } from '../util/storage.util';

export type ThemeMode = 'light' | 'dark';

const KEY = 'appTheme';

@Injectable({ providedIn: 'root' })
export class ThemeService {
  private readonly themeSubject = new BehaviorSubject<ThemeMode>(this.read());
  readonly theme$ = this.themeSubject.asObservable();

  constructor() {
    this.apply(this.themeSubject.value);
  }

  get current(): ThemeMode {
    return this.themeSubject.value;
  }

  get isDark(): boolean {
    return this.current === 'dark';
  }

  setTheme(mode: ThemeMode): void {
    StorageUtil.saveToLocalStorage(KEY, mode);
    this.themeSubject.next(mode);
    this.apply(mode);
  }

  toggle(): void {
    this.setTheme(this.isDark ? 'light' : 'dark');
  }

  private read(): ThemeMode {
    const v = StorageUtil.getFromLocalStorage(KEY);
    return v === 'dark' ? 'dark' : 'light';
  }

  private apply(mode: ThemeMode): void {
    if (typeof document === 'undefined') {
      return;
    }
    document.documentElement.setAttribute('data-theme', mode);
  }
}
