import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from '../../security/guard/authguard.guard';
import { RoleGuard } from '../../security/guard/role.guard';
import { R } from '../../security/route-roles';
import { AppointmentListComponent } from '../../Component/receptionist/appointment/appointment-list/appointment-list.component';
import { AppointmentCreateComponent } from '../../Component/receptionist/appointment/appointment-create/appointment-create.component';
import { DoctorAgendaComponent } from '../../Component/receptionist/appointment/doctor-agenda/doctor-agenda.component';
import { EncounterComponent } from '../../Component/doctor/encounter/encounter.component';

const routes: Routes = [
  { 
    path: 'doappointment', 
    component: AppointmentCreateComponent,
    canActivate: [AuthGuard]
  },
  {
    path: 'appointment-list',
    component: AppointmentListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.CLINICAL_READ },
  },
  {
    path: 'doctor-agenda',
    component: DoctorAgendaComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.CLINICAL_READ },
  },
  {
    path: 'encounter/:patientId',
    component: EncounterComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.DOCTOR },
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class AppointmentsRoutingModule {}
