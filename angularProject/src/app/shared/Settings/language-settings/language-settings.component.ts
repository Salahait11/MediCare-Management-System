import { Component } from '@angular/core';
import { AppLang, LanguageService } from '../../../core/language.service';
import { CLINIC } from '../../../core/branding';

@Component({
  selector: 'app-language-settings',
  templateUrl: './language-settings.component.html',
  styleUrl: './language-settings.component.css'
})
export class LanguageSettingsComponent {
  clinic = CLINIC;
  selected: AppLang;
  savedMessage = false;

  constructor(public languageService: LanguageService) {
    this.selected = languageService.currentLang;
  }

  apply(): void {
    this.languageService.setLanguage(this.selected);
    this.savedMessage = true;
    setTimeout(() => (this.savedMessage = false), 2500);
  }
}
