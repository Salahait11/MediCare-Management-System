import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from '../../security/guard/authguard.guard';
import { RoleGuard } from '../../security/guard/role.guard';
import { R } from '../../security/route-roles';
import { AppointmentListComponent } from '../../Component/receptionist/appointment/appointment-list/appointment-list.component';
import { AppointmentCreateComponent } from '../../Component/receptionist/appointment/appointment-create/appointment-create.component';

const routes: Routes = [
  // Public + staff appointment form (landing deep-link)
  { path: 'doappointment', component: AppointmentCreateComponent },
  {
    path: 'appointment-list',
    component: AppointmentListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.MEDICAL },
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class AppointmentsRoutingModule {}
