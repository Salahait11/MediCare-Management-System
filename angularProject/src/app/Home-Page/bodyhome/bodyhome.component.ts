import { Component } from '@angular/core';
import { CLINIC } from '../../core/branding';

@Component({
  selector: 'app-bodyhome',
  templateUrl: './bodyhome.component.html',
  styleUrls: ['./bodyhome.component.css']
})
export class BodyhomeComponent {
  clinic = CLINIC;
}
