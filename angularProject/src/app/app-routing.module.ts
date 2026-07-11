import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ActivitiesComponent } from './shared/activities/activities.component';
import { BodyhomeComponent } from './Home-Page/bodyhome/bodyhome.component';
import { AppointmenthomeComponent } from './Home-Page/appointmenthome/appointmenthome.component';
import { LoginComponent } from './Login-Page/login/login.component';
import { DepartmenthomeComponent } from './Home-Page/departmenthome/departmenthome.component';
import { DoctorshomeComponent } from './Home-Page/DoctorsDepartment/doctorshome/doctorshome.component';
import { CardiacdepartmentComponent } from './Home-Page/DoctorsDepartment/cardiacdepartment/cardiacdepartment.component';
import { ChilddepartmentComponent } from './Home-Page/DoctorsDepartment/childdepartment/childdepartment.component';
import { GeneraldepartmentComponent } from './Home-Page/DoctorsDepartment/generaldepartment/generaldepartment.component';
import { NeurodepartmentComponent } from './Home-Page/DoctorsDepartment/neurodepartment/neurodepartment.component';
import {
  OrthopedicsdepartmentComponent
} from './Home-Page/DoctorsDepartment/orthopedicsdepartment/orthopedicsdepartment.component';
import { AuthGuard } from './security/guard/authguard.guard';
import { RoleGuard } from './security/guard/role.guard';
import { WelcomepageComponent } from './Login-Page/welcomepage/welcomepage.component';
import { UserFormComponent } from "./user/user-form/user-form.component";
import { UserListComponent } from "./user/user-list/user-list.component";
import { RegisterComponent } from './Login-Page/register/register.component';
import { AppointmentCreateComponent } from './Component/receptionist/appointment/appointment-create/appointment-create.component';
import { SalarysettingsComponent } from "./shared/Settings/salarysettings/salarysettings.component";
import { LeavetypeComponent } from "./shared/Settings/leavetype/leavetype.component";
import { ChngpassComponent } from "./shared/Settings/chngpass/chngpass.component";
import { AdminpayrollComponent } from "./shared/payroll/adminpayroll.component";
import { MyprofilenrsComponent } from "./Component/nurse/NurseProfile/myprofilenrs/myprofilenrs.component";
import { EditprofilenrsComponent } from "./Component/nurse/NurseProfile/editprofilenrs/editprofilenrs.component";
import { MyprofilepntComponent } from "./Component/patient/PatientProfile/myprofilepnt/myprofilepnt.component";
import {
  EditprofilepntComponent
} from "./Component/patient/PatientProfile/editprofilepnt/editprofilepnt.component";
import {
  MyprofilerecepComponent
} from "./Component/receptionist/ReceptionistProfile/myprofilerecep/myprofilerecep.component";
import {
  EditprofilerecepComponent
} from "./Component/receptionist/ReceptionistProfile/editprofilerecep/editprofilerecep.component";
import { AppointmentListComponent } from './Component/receptionist/appointment/appointment-list/appointment-list.component';
import { DepartmentUpdateComponent } from "./Component/admin/department/department-update/department-update.component";
import { DepartmentAddComponent } from "./Component/admin/department/department-add/department-add.component";
import { DepartmentListComponent } from "./Component/admin/department/department-list/department-list.component";
import {
  ManufacturerListComponent
} from "./Component/admin/manufacturer/manufacturer-list/manufacturer-list.component";
import {
  ManufacturerUpdateComponent
} from "./Component/admin/manufacturer/manufacturer-update/manufacturer-update.component";
import {
  ManufacturerAddComponent
} from "./Component/admin/manufacturer/manufacturer-add/manufacturer-add.component";
import { MedicineListComponent } from "./Component/pharmacist/medicine/medicine-list/medicine-list.component";
import { MedicineAddComponent } from "./Component/pharmacist/medicine/medicine-add/medicine-add.component";
import { MedicineUpdateComponent } from "./Component/pharmacist/medicine/medicine-update/medicine-update.component";
import {
  MedicineBillCreateComponent
} from "./Component/pharmacist/medicine-bill/medicine-bill-create/medicine-bill-create.component";
import {
  MedicineBillPdfComponent
} from "./Component/pharmacist/medicine-bill/medicine-bill-pdf/medicine-bill-pdf.component";
import {
  MedicineBillListComponent
} from "./Component/pharmacist/medicine-bill/medicine-bill-list/medicine-bill-list.component";
import { ReportCreateComponent } from './Component/laboratorist/report/report-create/report-create.component';
import { ReportListComponent } from './Component/laboratorist/report/report-list/report-list.component';
import { ReportUpdateComponent } from './Component/laboratorist/report/report-update/report-update.component';
import { TestCreateComponent } from './Component/laboratorist/test/test-create/test-create.component';
import { TestListComponent } from './Component/laboratorist/test/test-list/test-list.component';
import { TestUpdateComponent } from './Component/laboratorist/test/test-update/test-update.component';
import { ReportViewComponent } from './Component/laboratorist/report/report-view/report-view.component';
import { PrescriptionCreateComponent } from './Component/doctor/prescription/prescription-create/prescription-create.component';
import { PrescriptionListComponent } from './Component/doctor/prescription/prescription-list/prescription-list.component';
import { PrescriptionViewComponent } from './Component/doctor/prescription/prescription-view/prescription-view.component';
import { DepartmentComponent } from './Component/receptionist/department/department.component';
import { AdminProfileComponent } from './Component/admin/Profile/admin-profile/admin-profile.component';
import { AdminProfileUpdateComponent } from './Component/admin/Profile/admin-profile-update/admin-profile-update.component';
import { LanguageSettingsComponent } from './shared/Settings/language-settings/language-settings.component';
import { AppearanceSettingsComponent } from './shared/Settings/appearance-settings/appearance-settings.component';
import { DashboardComponent } from './shared/dashboard/dashboard.component';

/** Role shortcuts for route data */
const R = {
  ADMIN: ['ADMIN'],
  STAFF_ADMIN: ['ADMIN'],
  DOCTOR: ['ADMIN', 'DOCTOR'],
  NURSE: ['ADMIN', 'NURSE'],
  RECEPTION: ['ADMIN', 'RECEPTIONIST'],
  PHARMA: ['ADMIN', 'PHARMACIST'],
  LAB: ['ADMIN', 'LAB'],
  PATIENT: ['ADMIN', 'PATIENT'],
  MEDICAL: ['ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST'],
  CLINICAL_READ: ['ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST', 'PATIENT'],
  ALL_STAFF: ['ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST', 'PHARMACIST', 'LAB'],
  AUTH: ['ADMIN', 'DOCTOR', 'NURSE', 'RECEPTIONIST', 'PHARMACIST', 'LAB', 'PATIENT'],
};

const routes: Routes = [

  // ---- Profiles (role-scoped) ----
  {
    path: 'adminprofile',
    component: AdminProfileComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN }
  },
  {
    path: 'adminprofileedit',
    component: AdminProfileUpdateComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN }
  },
  {
    path: 'nurseprofile',
    component: MyprofilenrsComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.NURSE }
  },
  {
    path: 'nurseprofileedit',
    component: EditprofilenrsComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.NURSE }
  },
  {
    path: 'patientprofile',
    component: MyprofilepntComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.PATIENT }
  },
  {
    path: 'patientprofileedit',
    component: EditprofilepntComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.PATIENT }
  },
  {
    path: 'receptionist-profile',
    component: MyprofilerecepComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.RECEPTION }
  },
  {
    path: 'receptionist-profile-edit',
    component: EditprofilerecepComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.RECEPTION }
  },

  // ---- Public marketing / home ----
  { path: 'cardiac', component: CardiacdepartmentComponent },
  { path: 'childdepart', component: ChilddepartmentComponent },
  { path: 'generaldepart', component: GeneraldepartmentComponent },
  { path: 'neurodepart', component: NeurodepartmentComponent },
  { path: 'orthodepart', component: OrthopedicsdepartmentComponent },
  { path: 'home', component: BodyhomeComponent },
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'appointment', component: AppointmenthomeComponent },
  { path: 'departmenthome', component: DepartmenthomeComponent },
  { path: 'doctorshome', component: DoctorshomeComponent },

  // ---- Authenticated hub / KPI dashboard ----
  {
    path: 'dashboard',
    component: DashboardComponent,
    canActivate: [AuthGuard],
    data: { animation: 'dashboard' }
  },
  {
    path: 'welcome',
    component: WelcomepageComponent,
    canActivate: [AuthGuard],
    data: { animation: 'welcome' }
  },

  // ---- Settings (no empty payroll/salary/leave in demos) ----
  {
    path: 'salary',
    redirectTo: 'settings/appearance',
    pathMatch: 'full'
  },
  {
    path: 'leave',
    redirectTo: 'settings/appearance',
    pathMatch: 'full'
  },
  {
    path: 'payroll',
    redirectTo: 'settings/appearance',
    pathMatch: 'full'
  },
  {
    path: 'changepassword',
    component: ChngpassComponent,
    canActivate: [AuthGuard]
  },
  {
    path: 'settings/language',
    component: LanguageSettingsComponent,
    canActivate: [AuthGuard]
  },
  {
    path: 'settings/appearance',
    component: AppearanceSettingsComponent,
    canActivate: [AuthGuard]
  },
  {
    path: 'settings',
    redirectTo: 'settings/appearance',
    pathMatch: 'full'
  },
  {
    path: 'activities',
    component: ActivitiesComponent,
    canActivate: [AuthGuard]
  },

  // Public appointment form (landing) + staff create
  { path: 'doappointment', component: AppointmentCreateComponent },

  {
    path: 'departmentR',
    component: DepartmentComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.MEDICAL }
  },

  // ---- Admin: users ----
  {
    path: 'user-add',
    component: UserFormComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN }
  },
  {
    path: 'user-update/:id',
    component: UserFormComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN }
  },
  {
    path: 'user-list',
    component: UserListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN }
  },
  {
    path: 'userForm',
    component: UserFormComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN }
  },

  // ---- Admin: departments ----
  {
    path: 'departments',
    component: DepartmentListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN }
  },
  {
    path: 'departments/add',
    component: DepartmentAddComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN }
  },
  {
    path: 'departments/update/:id',
    component: DepartmentUpdateComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN }
  },

  // ---- Auth (public) ----
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  // ---- Appointments list (staff) ----
  {
    path: 'appointment-list',
    component: AppointmentListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.MEDICAL }
  },

  // ---- Manufacturers (admin + pharmacist read/write UI) ----
  {
    path: 'manufacturers',
    component: ManufacturerListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'PHARMACIST'] }
  },
  {
    path: 'manufacturers/add',
    component: ManufacturerAddComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN }
  },
  {
    path: 'manufacturers/update/:id',
    component: ManufacturerUpdateComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN }
  },

  // ---- Pharmacy ----
  {
    path: 'medicines',
    component: MedicineListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'PHARMACIST', 'DOCTOR'] }
  },
  {
    path: 'medicines/add',
    component: MedicineAddComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.PHARMA }
  },
  {
    path: 'medicines/update/:id',
    component: MedicineUpdateComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.PHARMA }
  },
  {
    path: 'medicine-bill',
    component: MedicineBillCreateComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.PHARMA }
  },
  {
    path: 'medicine-bill-list',
    component: MedicineBillListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'PHARMACIST', 'DOCTOR'] }
  },
  {
    path: 'medicine-bill/invoice/:id',
    component: MedicineBillPdfComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'PHARMACIST', 'DOCTOR', 'PATIENT'] }
  },

  // ---- Laboratory ----
  {
    path: 'reports',
    component: ReportListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'LAB', 'DOCTOR', 'PATIENT'] }
  },
  {
    path: 'reports/create',
    component: ReportCreateComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.LAB }
  },
  {
    path: 'reports/update/:id',
    component: ReportUpdateComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.LAB }
  },
  {
    path: 'reports/:id',
    component: ReportViewComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'LAB', 'DOCTOR', 'PATIENT'] }
  },
  {
    path: 'tests',
    component: TestListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'LAB', 'DOCTOR'] }
  },
  {
    path: 'tests/create',
    component: TestCreateComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.LAB }
  },
  {
    path: 'tests/update/:id',
    component: TestUpdateComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.LAB }
  },

  // ---- Prescriptions (doctor) ----
  {
    path: 'prescriptions/create',
    component: PrescriptionCreateComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.DOCTOR }
  },
  {
    path: 'prescriptions',
    component: PrescriptionListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'DOCTOR', 'PHARMACIST', 'PATIENT', 'NURSE'] }
  },
  {
    path: 'prescriptions/:id',
    component: PrescriptionViewComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'DOCTOR', 'PHARMACIST', 'PATIENT', 'NURSE'] }
  },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule {
}
