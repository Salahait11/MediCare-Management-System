import { NgModule } from '@angular/core';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';
import { EncountersRoutingModule } from './encounters-routing.module';
import { SharedModule } from '../../shared/shared.module';
import { EncounterListComponent } from './encounter-list/encounter-list.component';
import { EncounterFormComponent } from './encounter-form/encounter-form.component';
import { EncounterDetailComponent } from './encounter-detail/encounter-detail.component';

@NgModule({
  declarations: [
    EncounterListComponent,
    EncounterFormComponent,
    EncounterDetailComponent
  ],
  imports: [
    FormsModule,
    ReactiveFormsModule,
    EncountersRoutingModule,
    SharedModule
  ]
})
export class EncountersModule {}
