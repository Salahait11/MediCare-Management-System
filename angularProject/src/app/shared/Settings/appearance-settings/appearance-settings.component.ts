import { Component } from '@angular/core';
import { ThemeService } from '../../../core/theme.service';
import { AppLang, LanguageService } from '../../../core/language.service';
import { CLINIC } from '../../../core/branding';
import { ToastService } from '../../../core/toast.service';

@Component({
  selector: 'app-appearance-settings',
  templateUrl: './appearance-settings.component.html',
  styleUrl: './appearance-settings.component.css'
})
export class AppearanceSettingsComponent {
  clinic = CLINIC;

  constructor(
    public theme: ThemeService,
    public language: LanguageService,
    private toast: ToastService
  ) {}

  setLang(lang: AppLang): void {
    this.language.setLanguage(lang);
    this.toast.success(this.language.instant('SETTINGS.SAVED'));
  }

  setTheme(mode: 'light' | 'dark'): void {
    this.theme.setTheme(mode);
    this.toast.info(this.language.instant('UI.THEME_APPLIED'));
  }
}
