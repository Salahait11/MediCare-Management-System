import { Component } from '@angular/core';
import { CLINIC } from '../../core/branding';
import { AppLang, LanguageService } from '../../core/language.service';
import { ThemeService } from '../../core/theme.service';

@Component({
  selector: 'app-navbarhome',
  templateUrl: './navbarhome.component.html',
  styleUrl: './navbarhome.component.css'
})
export class NavbarhomeComponent {
  clinic = CLINIC;

  constructor(
    public languageService: LanguageService,
    public theme: ThemeService
  ) {}

  switchLang(lang: AppLang): void {
    this.languageService.setLanguage(lang);
  }

  toggleTheme(): void {
    this.theme.toggle();
  }
}
