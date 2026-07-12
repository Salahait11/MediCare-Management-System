import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { CLINIC } from '../../core/branding';
import { ToastService } from '../../core/toast.service';
import { LanguageService } from '../../core/language.service';

/**
 * Public appointment entry — redirects to the real SPA form (/doappointment)
 * instead of a decorative non-wired form.
 */
@Component({
  selector: 'app-appointmenthome',
  templateUrl: './appointmenthome.component.html',
  styleUrl: './appointmenthome.component.css',
})
export class AppointmenthomeComponent {
  clinic = CLINIC;
  heroImage =
    'https://images.unsplash.com/photo-1576091160399-112ba8d25d1d?auto=format&fit=crop&w=960&q=80';
  heroVideo =
    'https://videos.pexels.com/video-files/3571264/3571264-sd_640_360_30fps.mp4';
  heroVideoPoster =
    'https://images.unsplash.com/photo-1519494026892-80bbd2d6fd0d?auto=format&fit=crop&w=1200&q=80';

  constructor(
    private router: Router,
    private toast: ToastService,
    private language: LanguageService,
  ) {}

  goToForm(): void {
    this.toast.info(this.language.instant('UI.RDV_HINT'));
    this.router.navigate(['/doappointment']);
  }
}
