import { Component } from '@angular/core';
import { CLINIC } from '../../core/branding';

const U = (id: string, w = 900) =>
  `https://images.unsplash.com/${id}?auto=format&fit=crop&w=${w}&q=80`;

@Component({
  selector: 'app-contacthome',
  templateUrl: './contacthome.component.html',
  styleUrls: ['./contacthome.component.css'],
})
export class ContacthomeComponent {
  clinic = CLINIC;
  heroImage = U('photo-1516549655169-df83a0774514', 1200);
  heroVideo =
    'https://videos.pexels.com/video-files/3571264/3571264-sd_640_360_30fps.mp4';
  heroVideoPoster = U('photo-1576091160399-112ba8d25d1d', 1200);
}
