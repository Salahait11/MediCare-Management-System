import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-skeleton',
  template: `
    <ng-container [ngSwitch]="variant">

      <div *ngSwitchCase="'card'" class="skeleton skeleton-card"></div>

      <div *ngSwitchCase="'stat'" class="sk-stat">
        <div class="skeleton sk-stat-icon"></div>
        <div class="skeleton sk-stat-value"></div>
        <div class="skeleton sk-stat-label"></div>
      </div>

      <div *ngSwitchCase="'table-row'" class="sk-table-row">
        <div class="skeleton sk-row-cell" *ngFor="let c of rowCells" [style.flex]="c"></div>
      </div>

      <div *ngSwitchCase="'avatar-row'" class="sk-avatar-row">
        <div class="skeleton sk-avatar-circle"></div>
        <div class="sk-avatar-text">
          <div class="skeleton sk-line-main"></div>
          <div class="skeleton sk-line-sub"></div>
        </div>
      </div>

      <div *ngSwitchCase="'form-field'" class="sk-form-field">
        <div class="skeleton sk-field-label"></div>
        <div class="skeleton sk-field-input"></div>
      </div>

      <div *ngSwitchCase="'list-item'" class="sk-list-item">
        <div class="skeleton sk-list-icon"></div>
        <div class="sk-list-text">
          <div class="skeleton sk-line-main"></div>
          <div class="skeleton sk-line-sub"></div>
        </div>
        <div class="skeleton sk-list-badge"></div>
      </div>

      <ng-container *ngSwitchDefault>
        <div class="skeleton skeleton-line" *ngFor="let w of widths" [style.width]="w"></div>
      </ng-container>

    </ng-container>
  `,
  styles: [`
    .sk-stat { display: flex; flex-direction: column; align-items: center; gap: 0.5rem; padding: 1rem; }
    .sk-stat-icon { width: 2.5rem; height: 2.5rem; border-radius: 50%; }
    .sk-stat-value { width: 60%; height: 1.5rem; }
    .sk-stat-label { width: 80%; height: 0.75rem; }

    .sk-table-row { display: flex; gap: 0.75rem; padding: 0.75rem 0; border-bottom: 1px solid var(--atlas-border, #e2e8f0); }
    .sk-row-cell { height: 1rem; }

    .sk-avatar-row { display: flex; align-items: center; gap: 0.75rem; padding: 0.75rem 0; }
    .sk-avatar-circle { width: 2.5rem; height: 2.5rem; border-radius: 50%; flex-shrink: 0; }
    .sk-avatar-text { flex: 1; display: flex; flex-direction: column; gap: 0.35rem; }

    .sk-form-field { display: flex; flex-direction: column; gap: 0.4rem; margin-bottom: 1rem; }
    .sk-field-label { width: 30%; height: 0.7rem; }
    .sk-field-input { width: 100%; height: 2.5rem; border-radius: 8px; }

    .sk-list-item { display: flex; align-items: center; gap: 0.75rem; padding: 0.65rem 0; }
    .sk-list-icon { width: 2rem; height: 2rem; border-radius: 6px; flex-shrink: 0; }
    .sk-list-text { flex: 1; display: flex; flex-direction: column; gap: 0.3rem; }
    .sk-list-badge { width: 3rem; height: 1.25rem; border-radius: 99px; flex-shrink: 0; }

    .sk-line-main { width: 70%; height: 0.85rem; }
    .sk-line-sub { width: 45%; height: 0.65rem; }
  `]
})
export class SkeletonComponent {
  @Input() variant: 'lines' | 'card' | 'stat' | 'table-row' | 'avatar-row' | 'form-field' | 'list-item' = 'lines';
  @Input() lines = 3;
  @Input() rowCells: string[] = ['2', '3', '1.5', '1'];

  get widths(): string[] {
    const presets = ['100%', '85%', '70%', '55%', '40%'];
    return Array.from({ length: this.lines }, (_, i) => presets[i % presets.length]);
  }
}
