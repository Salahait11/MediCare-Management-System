import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { ToastService } from '../../core/toast.service';
import { LanguageService } from '../../core/language.service';

/**
 * Public appointment entry — redirects to the real SPA form (/doappointment)
 * instead of a decorative non-wired form.
 */
@Component({
  selector: 'app-appointmenthome',
  templateUrl: './appointmenthome.component.html',
  styleUrl: './appointmenthome.component.css'
})
export class AppointmenthomeComponent {
  constructor(
    private router: Router,
    private toast: ToastService,
    private language: LanguageService
  ) {}

  goToForm(): void {
    this.toast.info(this.language.instant('UI.RDV_HINT'));
    this.router.navigate(['/doappointment']);
  }
}
