import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from '../../security/guard/authguard.guard';
import { RoleGuard } from '../../security/guard/role.guard';
import { R } from '../../security/route-roles';
import { PrescriptionCreateComponent } from '../../Component/doctor/prescription/prescription-create/prescription-create.component';
import { PrescriptionListComponent } from '../../Component/doctor/prescription/prescription-list/prescription-list.component';
import { PrescriptionViewComponent } from '../../Component/doctor/prescription/prescription-view/prescription-view.component';

const routes: Routes = [
  {
    path: 'prescriptions/create',
    component: PrescriptionCreateComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.DOCTOR },
  },
  {
    path: 'prescriptions',
    component: PrescriptionListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'DOCTOR', 'PHARMACIST', 'PATIENT', 'NURSE'] },
  },
  {
    path: 'prescriptions/:id',
    component: PrescriptionViewComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'DOCTOR', 'PHARMACIST', 'PATIENT', 'NURSE'] },
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class PrescriptionsRoutingModule {}
