import { Component } from '@angular/core';
import { CLINIC } from '../../core/branding';

@Component({
  selector: 'app-footerhome',
  templateUrl: './footerhome.component.html',
  styleUrl: './footerhome.component.css'
})
export class FooterhomeComponent {
  clinic = CLINIC;
}
