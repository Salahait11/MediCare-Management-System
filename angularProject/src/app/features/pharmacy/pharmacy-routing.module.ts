import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from '../../security/guard/authguard.guard';
import { RoleGuard } from '../../security/guard/role.guard';
import { MedicineListComponent } from '../../Component/pharmacist/medicine/medicine-list/medicine-list.component';
import { MedicineBillListComponent } from '../../Component/pharmacist/medicine-bill/medicine-bill-list/medicine-bill-list.component';
import { MedicineBillPdfComponent } from '../../Component/pharmacist/medicine-bill/medicine-bill-pdf/medicine-bill-pdf.component';

const routes: Routes = [
  {
    path: 'medicines',
    component: MedicineListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'PHARMACIST', 'DOCTOR'] },
  },
  { path: 'medicines/add', redirectTo: 'medicines', pathMatch: 'full' },
  { path: 'medicines/update/:id', redirectTo: 'medicines', pathMatch: 'full' },
  {
    path: 'medicine-bill-list',
    component: MedicineBillListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'PHARMACIST', 'DOCTOR'] },
  },
  { path: 'medicine-bill', redirectTo: 'medicine-bill-list', pathMatch: 'full' },
  {
    path: 'medicine-bill/invoice/:id',
    component: MedicineBillPdfComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'PHARMACIST', 'DOCTOR', 'PATIENT'] },
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class PharmacyRoutingModule {}
