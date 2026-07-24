import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from '../../security/guard/authguard.guard';
import { RoleGuard } from '../../security/guard/role.guard';
import { R } from '../../security/route-roles';
import { UserListComponent } from '../../user/user-list/user-list.component';
import { DepartmentListComponent } from '../../Component/admin/department/department-list/department-list.component';
import { ManufacturerListComponent } from '../../Component/admin/manufacturer/manufacturer-list/manufacturer-list.component';
import { FiscalProfileComponent } from '../../Component/admin/fiscal-profile/fiscal-profile.component';

const routes: Routes = [
  {
    path: 'user-list',
    component: UserListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'RECEPTIONIST'] },
  },
  { path: 'user-add', redirectTo: 'user-list', pathMatch: 'full' },
  { path: 'user-update/:id', redirectTo: 'user-list', pathMatch: 'full' },
  { path: 'userForm', redirectTo: 'user-list', pathMatch: 'full' },
  {
    path: 'departments',
    component: DepartmentListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.MEDICAL },
  },
  { path: 'departments/add', redirectTo: 'departments', pathMatch: 'full' },
  { path: 'departments/update/:id', redirectTo: 'departments', pathMatch: 'full' },
  { path: 'departmentR', redirectTo: 'departments', pathMatch: 'full' },
  {
    path: 'manufacturers',
    component: ManufacturerListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'PHARMACIST'] },
  },
  { path: 'manufacturers/add', redirectTo: 'manufacturers', pathMatch: 'full' },
  { path: 'manufacturers/update/:id', redirectTo: 'manufacturers', pathMatch: 'full' },
  {
    path: 'fiscal-profile',
    component: FiscalProfileComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN },
  }
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class AdminRoutingModule {}
