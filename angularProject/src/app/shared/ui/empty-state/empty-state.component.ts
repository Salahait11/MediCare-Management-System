import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-empty-state',
  template: `
    <div class="atlas-empty-state">
      <div class="atlas-empty-icon">
        <i class="pi" [ngClass]="icon"></i>
      </div>
      <h4 class="atlas-empty-title">{{ title | t }}</h4>
      <p class="atlas-empty-desc" *ngIf="description">{{ description | t }}</p>
      <p-button
        *ngIf="actionLabel"
        [label]="actionLabel | t"
        [icon]="actionIcon"
        (onClick)="action.emit()"
        [outlined]="true"
        [rounded]="true"
        size="small"
        styleClass="mt-3"
      ></p-button>
    </div>
  `,
  styles: [`
    .atlas-empty-state {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 3rem 1.5rem;
      text-align: center;
    }
    .atlas-empty-icon {
      width: 80px;
      height: 80px;
      border-radius: 50%;
      background: var(--atlas-surface-alt);
      display: flex;
      align-items: center;
      justify-content: center;
      margin-bottom: 1.25rem;
    }
    .atlas-empty-icon i {
      font-size: 2rem;
      color: var(--atlas-text-muted);
    }
    .atlas-empty-title {
      font-family: var(--atlas-font-heading);
      font-weight: 600;
      font-size: 1.1rem;
      color: var(--atlas-text);
      margin: 0 0 0.35rem;
    }
    .atlas-empty-desc {
      font-size: 0.875rem;
      color: var(--atlas-text-muted);
      max-width: 360px;
      margin: 0;
      line-height: 1.5;
    }
  `]
})
export class EmptyStateComponent {
  @Input() icon = 'pi-inbox';
  @Input() title = 'EMPTY.DEFAULT_TITLE';
  @Input() description = '';
  @Input() actionLabel = '';
  @Input() actionIcon = 'pi pi-plus';
  @Output() action = new EventEmitter<void>();
}