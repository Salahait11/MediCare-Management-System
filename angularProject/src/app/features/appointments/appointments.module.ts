import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { AppointmentsRoutingModule } from './appointments-routing.module';
import { AppointmentListComponent } from '../../Component/receptionist/appointment/appointment-list/appointment-list.component';
import { AppointmentCreateComponent } from '../../Component/receptionist/appointment/appointment-create/appointment-create.component';

@NgModule({
  declarations: [AppointmentListComponent, AppointmentCreateComponent],
  imports: [SharedModule, AppointmentsRoutingModule],
})
export class AppointmentsModule {}
