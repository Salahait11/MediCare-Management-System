import { Component } from '@angular/core';
import { CLINIC } from '../../core/branding';

@Component({
  selector: 'app-contacthome',
  templateUrl: './contacthome.component.html',
  styleUrls: ['./contacthome.component.css'],
})
export class ContacthomeComponent {
  clinic = CLINIC;
}
