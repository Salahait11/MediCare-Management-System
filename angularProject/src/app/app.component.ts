import { Component, OnInit } from '@angular/core';
import { AuthService } from './security/service/auth.service';
import { Router } from '@angular/router';
import { LanguageService } from './core/language.service';
import { CLINIC } from './core/branding';

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrl: './app.component.css'
})
export class AppComponent implements OnInit {

  title = CLINIC.name;

  constructor(
    protected authService: AuthService,
    private router: Router,
    private languageService: LanguageService
  ) { }

  ngOnInit(): void {
    // Ensure language dictionary is loaded (service constructor already loads)
    if (typeof document !== 'undefined') {
      document.documentElement.lang = this.languageService.currentLang;
      document.title = CLINIC.name;
    }
  }
}
