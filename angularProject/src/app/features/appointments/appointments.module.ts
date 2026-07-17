import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { AppointmentsRoutingModule } from './appointments-routing.module';
import { AppointmentListComponent } from '../../Component/receptionist/appointment/appointment-list/appointment-list.component';
import { AppointmentCreateComponent } from '../../Component/receptionist/appointment/appointment-create/appointment-create.component';

import { DoctorAgendaComponent } from '../../Component/receptionist/appointment/doctor-agenda/doctor-agenda.component';
import { FullCalendarModule } from '@fullcalendar/angular';
import { EncounterComponent } from '../../Component/doctor/encounter/encounter.component';

@NgModule({
  declarations: [AppointmentListComponent, AppointmentCreateComponent, DoctorAgendaComponent, EncounterComponent],
  imports: [SharedModule, AppointmentsRoutingModule, FullCalendarModule],
})
export class AppointmentsModule {}
