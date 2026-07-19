import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { EncounterListComponent } from './encounter-list/encounter-list.component';
import { EncounterFormComponent } from './encounter-form/encounter-form.component';
import { EncounterDetailComponent } from './encounter-detail/encounter-detail.component';

const routes: Routes = [
  { path: '', component: EncounterListComponent },
  { path: 'new', component: EncounterFormComponent },
  { path: ':id/edit', component: EncounterFormComponent },
  { path: ':id', component: EncounterDetailComponent }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class EncountersRoutingModule { }
