import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { AdminRoutingModule } from './admin-routing.module';
import { UserListComponent } from '../../user/user-list/user-list.component';
import { UserFormComponent } from '../../user/user-form/user-form.component';
import { DepartmentListComponent } from '../../Component/admin/department/department-list/department-list.component';
import { DepartmentAddComponent } from '../../Component/admin/department/department-add/department-add.component';
import { ManufacturerListComponent } from '../../Component/admin/manufacturer/manufacturer-list/manufacturer-list.component';
import { ManufacturerAddComponent } from '../../Component/admin/manufacturer/manufacturer-add/manufacturer-add.component';
import { FiscalProfileComponent } from '../../Component/admin/fiscal-profile/fiscal-profile.component';

@NgModule({
  declarations: [
    UserListComponent,
    UserFormComponent,
    DepartmentListComponent,
    DepartmentAddComponent,
    ManufacturerListComponent,
    ManufacturerAddComponent,
    FiscalProfileComponent,
  ],
  imports: [SharedModule, AdminRoutingModule],
})
export class AdminModule {}
