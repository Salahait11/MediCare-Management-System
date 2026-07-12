import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { PublicRoutingModule } from './public-routing.module';
import { BodyhomeComponent } from '../../Home-Page/bodyhome/bodyhome.component';
import { AppointmenthomeComponent } from '../../Home-Page/appointmenthome/appointmenthome.component';
import { ContacthomeComponent } from '../../Home-Page/contacthome/contacthome.component';
import { DepartmenthomeComponent } from '../../Home-Page/departmenthome/departmenthome.component';
import { DoctorshomeComponent } from '../../Home-Page/DoctorsDepartment/doctorshome/doctorshome.component';

/**
 * Public marketing / home feature module.
 * Legacy department page components (Cardiac/Child/…) are no longer declared —
 * routes redirect to DoctorshomeComponent (see public-routing).
 */
@NgModule({
  declarations: [
    BodyhomeComponent,
    AppointmenthomeComponent,
    ContacthomeComponent,
    DepartmenthomeComponent,
    DoctorshomeComponent,
  ],
  imports: [SharedModule, PublicRoutingModule],
})
export class PublicModule {}
