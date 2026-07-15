import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { BodyhomeComponent } from '../../Home-Page/bodyhome/bodyhome.component';
import { AppointmenthomeComponent } from '../../Home-Page/appointmenthome/appointmenthome.component';
import { ContacthomeComponent } from '../../Home-Page/contacthome/contacthome.component';
import { DepartmenthomeComponent } from '../../Home-Page/departmenthome/departmenthome.component';
import { DoctorshomeComponent } from '../../Home-Page/DoctorsDepartment/doctorshome/doctorshome.component';

import { GuestGuard } from '../../security/guard/guest.guard';

/**
 * Absolute paths from root (parent loadChildren path is '').
 * Legacy Square Hospital department pages redirect to the unified doctors list.
 */
const routes: Routes = [
  { path: 'home', component: BodyhomeComponent, canActivate: [GuestGuard] },
  { path: 'contact', component: ContacthomeComponent },
  { path: 'appointment', component: AppointmenthomeComponent },
  { path: 'departmenthome', component: DepartmenthomeComponent },
  { path: 'doctorshome', component: DoctorshomeComponent },
  // Legacy template routes (cardiac / pedia / general / neuro / ortho) → single doctors hub
  { path: 'cardiac', redirectTo: 'doctorshome', pathMatch: 'full' },
  { path: 'childdepart', redirectTo: 'doctorshome', pathMatch: 'full' },
  { path: 'generaldepart', redirectTo: 'doctorshome', pathMatch: 'full' },
  { path: 'neurodepart', redirectTo: 'doctorshome', pathMatch: 'full' },
  { path: 'orthodepart', redirectTo: 'doctorshome', pathMatch: 'full' },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class PublicRoutingModule {}
