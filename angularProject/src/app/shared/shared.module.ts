import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';

import { TranslatePipe } from '../core/translate.pipe';
import { MadCurrencyPipe } from '../core/mad-currency.pipe';
import { SkeletonComponent } from './ui/skeleton/skeleton.component';
import { EmptyStateComponent } from './ui/empty-state/empty-state.component';
import { NotificationDropdownComponent } from './ui/notification-dropdown/notification-dropdown.component';

import { ButtonModule } from 'primeng/button';
import { DrawerModule } from 'primeng/drawer';
import { AvatarModule } from 'primeng/avatar';
import { TooltipModule } from 'primeng/tooltip';
import { RippleModule } from 'primeng/ripple';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { InputTextModule } from 'primeng/inputtext';
import { SelectModule } from 'primeng/select';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ToolbarModule } from 'primeng/toolbar';
import { DialogModule } from 'primeng/dialog';
import { MessageModule } from 'primeng/message';
import { TextareaModule } from 'primeng/textarea';
import { InputNumberModule } from 'primeng/inputnumber';
import { TabsModule } from 'primeng/tabs';
import { CheckboxModule } from 'primeng/checkbox';
import { IconFieldModule } from 'primeng/iconfield';
import { InputIconModule } from 'primeng/inputicon';
import { InputGroupModule } from 'primeng/inputgroup';
import { InputGroupAddonModule } from 'primeng/inputgroupaddon';

/**
 * Shared UI/pipes/PrimeNG used across feature modules.
 * ChartModule is intentionally NOT here (lazy with dashboard only).
 */
@NgModule({
  declarations: [TranslatePipe, MadCurrencyPipe, SkeletonComponent, EmptyStateComponent, NotificationDropdownComponent],
  imports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    RouterModule,
    ButtonModule,
    DrawerModule,
    AvatarModule,
    TooltipModule,
    RippleModule,
    TableModule,
    TagModule,
    InputTextModule,
    SelectModule,
    ConfirmDialogModule,
    ToolbarModule,
    DialogModule,
    MessageModule,
    TextareaModule,
    InputNumberModule,
    TabsModule,
    CheckboxModule,
    IconFieldModule,
    InputIconModule,
    InputGroupModule,
    InputGroupAddonModule,
  ],
  exports: [
    CommonModule,
    FormsModule,
    ReactiveFormsModule,
    RouterModule,
    TranslatePipe,
    MadCurrencyPipe,
    SkeletonComponent,
    EmptyStateComponent,
    NotificationDropdownComponent,
    ButtonModule,
    DrawerModule,
    AvatarModule,
    TooltipModule,
    RippleModule,
    TableModule,
    TagModule,
    InputTextModule,
    SelectModule,
    ConfirmDialogModule,
    ToolbarModule,
    DialogModule,
    MessageModule,
    TextareaModule,
    InputNumberModule,
    TabsModule,
    CheckboxModule,
    IconFieldModule,
    InputIconModule,
    InputGroupModule,
    InputGroupAddonModule,
  ],
})
export class SharedModule {}
