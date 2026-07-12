import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { PharmacyRoutingModule } from './pharmacy-routing.module';
import { MedicineListComponent } from '../../Component/pharmacist/medicine/medicine-list/medicine-list.component';
import { MedicineAddComponent } from '../../Component/pharmacist/medicine/medicine-add/medicine-add.component';
import { MedicineBillListComponent } from '../../Component/pharmacist/medicine-bill/medicine-bill-list/medicine-bill-list.component';
import { MedicineBillCreateComponent } from '../../Component/pharmacist/medicine-bill/medicine-bill-create/medicine-bill-create.component';
import { MedicineBillPdfComponent } from '../../Component/pharmacist/medicine-bill/medicine-bill-pdf/medicine-bill-pdf.component';

/** Pharmacy feature — jspdf/html2canvas only loaded when this chunk is requested. */
@NgModule({
  declarations: [
    MedicineListComponent,
    MedicineAddComponent,
    MedicineBillListComponent,
    MedicineBillCreateComponent,
    MedicineBillPdfComponent,
  ],
  imports: [SharedModule, PharmacyRoutingModule],
})
export class PharmacyModule {}
