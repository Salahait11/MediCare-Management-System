import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { PrescriptionsRoutingModule } from './prescriptions-routing.module';
import { PrescriptionCreateComponent } from '../../Component/doctor/prescription/prescription-create/prescription-create.component';
import { PrescriptionListComponent } from '../../Component/doctor/prescription/prescription-list/prescription-list.component';
import { PrescriptionViewComponent } from '../../Component/doctor/prescription/prescription-view/prescription-view.component';

@NgModule({
  declarations: [
    PrescriptionCreateComponent,
    PrescriptionListComponent,
    PrescriptionViewComponent,
  ],
  imports: [SharedModule, PrescriptionsRoutingModule],
})
export class PrescriptionsModule {}
