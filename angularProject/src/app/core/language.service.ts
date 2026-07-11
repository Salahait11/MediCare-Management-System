import { Injectable } from '@angular/core';
import { BehaviorSubject, Observable } from 'rxjs';
import { HttpClient } from '@angular/common/http';
import { StorageUtil } from '../util/storage.util';

export type AppLang = 'fr' | 'en';

const STORAGE_KEY = 'appLang';
const DEFAULT_LANG: AppLang = 'fr';

/**
 * Runtime i18n (FR / EN). Preference is stored in localStorage
 * and can be changed from Settings → Language.
 */
@Injectable({ providedIn: 'root' })
export class LanguageService {
  private readonly langSubject = new BehaviorSubject<AppLang>(this.readStoredLang());
  private readonly dictSubject = new BehaviorSubject<Record<string, string>>({});
  private cache: Partial<Record<AppLang, Record<string, string>>> = {};

  readonly lang$: Observable<AppLang> = this.langSubject.asObservable();
  readonly dict$: Observable<Record<string, string>> = this.dictSubject.asObservable();

  constructor(private http: HttpClient) {
    this.load(this.langSubject.value);
  }

  get currentLang(): AppLang {
    return this.langSubject.value;
  }

  setLanguage(lang: AppLang): void {
    if (lang !== 'fr' && lang !== 'en') {
      return;
    }
    StorageUtil.saveToLocalStorage(STORAGE_KEY, lang);
    this.langSubject.next(lang);
    this.load(lang);
    if (typeof document !== 'undefined') {
      document.documentElement.lang = lang;
    }
  }

  instant(key: string, params?: Record<string, string | number>): string {
    const dict = this.dictSubject.value;
    let value = dict[key] ?? key;
    if (params) {
      Object.keys(params).forEach(k => {
        value = value.replace(new RegExp(`{{\\s*${k}\\s*}}`, 'g'), String(params[k]));
      });
    }
    return value;
  }

  private readStoredLang(): AppLang {
    const stored = StorageUtil.getFromLocalStorage(STORAGE_KEY);
    if (stored === 'en' || stored === 'fr') {
      return stored;
    }
    return DEFAULT_LANG;
  }

  private load(lang: AppLang): void {
    if (this.cache[lang]) {
      this.dictSubject.next(this.cache[lang]!);
      return;
    }
    this.http.get<Record<string, string>>(`assets/i18n/${lang}.json`).subscribe({
      next: dict => {
        this.cache[lang] = dict;
        this.dictSubject.next(dict);
      },
      error: () => {
        console.warn(`i18n: could not load assets/i18n/${lang}.json`);
        this.dictSubject.next({});
      }
    });
  }
}
