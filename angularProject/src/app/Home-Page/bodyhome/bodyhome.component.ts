import { Component } from '@angular/core';
import { CLINIC } from '../../core/branding';

/** Free stock media (Unsplash / Pexels) — medical / clinic theme */
const U = (id: string, w = 900) =>
  `https://images.unsplash.com/${id}?auto=format&fit=crop&w=${w}&q=80`;

@Component({
  selector: 'app-bodyhome',
  templateUrl: './bodyhome.component.html',
  styleUrls: ['./bodyhome.component.css'],
})
export class BodyhomeComponent {
  clinic = CLINIC;

  /** Hero main photo — modern hospital corridor */
  heroPhoto = U('photo-1519494026892-80bbd2d6fd0d', 960);

  /** Floating doctor portrait */
  doctorPhoto = U('photo-1559839734-2b71ea197ec2', 200);

  /** Background video (Pexels — medical staff, muted loop) */
  heroVideo =
    'https://videos.pexels.com/video-files/3571264/3571264-sd_640_360_30fps.mp4';
  heroVideoPoster = U('photo-1576091160399-112ba8d25d1d', 1280);

  /** Tour / about video section poster + same loop source (HD-ish) */
  tourVideo =
    'https://videos.pexels.com/video-files/3571264/3571264-sd_640_360_30fps.mp4';
  tourPoster = U('photo-1666214280557-f1b5022eb634', 1200);

  services = [
    {
      titleKey: 'HOME.DEPT_CARDIO',
      descKey: 'HOME.SVC_CARDIO_DESC',
      link: '/doctorshome',
      image: U('photo-1579684385127-1ef15d508118', 700),
      icon: 'pi-heart',
    },
    {
      titleKey: 'HOME.SVC_PEDIATRICS',
      descKey: 'HOME.SVC_PEDIATRICS_DESC',
      link: '/doctorshome',
      image: U('photo-1631217868264-e5b90bb7e133', 700),
      icon: 'pi-users',
    },
    {
      titleKey: 'HOME.SVC_LAB',
      descKey: 'HOME.SVC_LAB_DESC',
      link: '/departmenthome',
      image: U('photo-1579154204601-01588f351e67', 700),
      icon: 'pi-filter',
    },
    {
      titleKey: 'HOME.SVC_NEURO',
      descKey: 'HOME.SVC_NEURO_DESC',
      link: '/doctorshome',
      image: U('photo-1559757175-5700dde675bc', 700),
      icon: 'pi-shield',
    },
  ];

  gallery = [
    {
      src: U('photo-1519494026892-80bbd2d6fd0d', 800),
      altKey: 'HOME.GALLERY_ALT_HALL',
    },
    {
      src: U('photo-1576091160399-112ba8d25d1d', 800),
      altKey: 'HOME.GALLERY_ALT_TEAM',
    },
    {
      src: U('photo-1666214280557-f1b5022eb634', 800),
      altKey: 'HOME.GALLERY_ALT_CARE',
    },
    {
      src: U('photo-1631815588090-d4bfec5b1ccb', 800),
      altKey: 'HOME.GALLERY_ALT_CLINIC',
    },
    {
      src: U('photo-1579684385127-1ef15d508118', 800),
      altKey: 'HOME.GALLERY_ALT_CARDIO',
    },
    {
      src: U('photo-1559839734-2b71ea197ec2', 800),
      altKey: 'HOME.GALLERY_ALT_DOCTOR',
    },
  ];
}
