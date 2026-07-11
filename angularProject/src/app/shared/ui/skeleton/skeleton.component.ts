import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-skeleton',
  template: `
    <div class="skeleton skeleton-card" *ngIf="variant === 'card'"></div>
    <ng-container *ngIf="variant === 'lines'">
      <div class="skeleton skeleton-line" *ngFor="let w of widths" [style.width]="w"></div>
    </ng-container>
  `
})
export class SkeletonComponent {
  @Input() variant: 'lines' | 'card' = 'lines';
  @Input() lines = 3;

  get widths(): string[] {
    const presets = ['100%', '85%', '70%', '55%', '40%'];
    return Array.from({ length: this.lines }, (_, i) => presets[i % presets.length]);
  }
}
