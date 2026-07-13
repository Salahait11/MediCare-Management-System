import { Component } from '@angular/core';
import { CLINIC } from '../../core/branding';

/** Local media bundled with the app to avoid runtime external image fetches. */
const A = (fileName: string) => `/assets/img/${fileName}`;

@Component({
  selector: 'app-bodyhome',
  templateUrl: './bodyhome.component.html',
  styleUrls: ['./bodyhome.component.css'],
})
export class BodyhomeComponent {
  clinic = CLINIC;

  /** Hero main photo — local clinic visual. */
  heroPhoto = A('video-call.jpg');

  /** Floating doctor portrait. */
  doctorPhoto = A('user.jpg');

  /** Background video (Pexels — medical staff, muted loop) */
  heroVideo =
    'https://videos.pexels.com/video-files/3571264/3571264-sd_640_360_30fps.mp4';
  heroVideoPoster = A('service-1.jpg');

  /** Tour / about video section poster + same loop source (HD-ish) */
  tourVideo =
    'https://videos.pexels.com/video-files/3571264/3571264-sd_640_360_30fps.mp4';
  tourPoster = A('team-1.jpg');

  services = [
    {
      titleKey: 'HOME.DEPT_CARDIO',
      descKey: 'HOME.SVC_CARDIO_DESC',
      link: '/doctorshome',
      image: A('service-1.jpg'),
      icon: 'pi-heart',
    },
    {
      titleKey: 'HOME.SVC_PEDIATRICS',
      descKey: 'HOME.SVC_PEDIATRICS_DESC',
      link: '/doctorshome',
      image: A('service-2.jpg'),
      icon: 'pi-users',
    },
    {
      titleKey: 'HOME.SVC_LAB',
      descKey: 'HOME.SVC_LAB_DESC',
      link: '/departmenthome',
      image: A('service-3.jpg'),
      icon: 'pi-filter',
    },
    {
      titleKey: 'HOME.SVC_NEURO',
      descKey: 'HOME.SVC_NEURO_DESC',
      link: '/doctorshome',
      image: A('service-4.jpg'),
      icon: 'pi-shield',
    },
  ];

  gallery = [
    {
      src: A('team-1.jpg'),
      altKey: 'HOME.GALLERY_ALT_HALL',
    },
    {
      src: A('team-2.jpg'),
      altKey: 'HOME.GALLERY_ALT_TEAM',
    },
    {
      src: A('team-3.jpg'),
      altKey: 'HOME.GALLERY_ALT_CARE',
    },
    {
      src: A('team-4.jpg'),
      altKey: 'HOME.GALLERY_ALT_CLINIC',
    },
    {
      src: A('testimonial-1.jpg'),
      altKey: 'HOME.GALLERY_ALT_CARDIO',
    },
    {
      src: A('testimonial-2.jpg'),
      altKey: 'HOME.GALLERY_ALT_DOCTOR',
    },
  ];
}
