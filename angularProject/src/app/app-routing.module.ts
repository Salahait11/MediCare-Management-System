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
import { ContacthomeComponent } from './Home-Page/contacthome/contacthome.component';
import { OrthopedicsdepartmentComponent } from './Home-Page/DoctorsDepartment/orthopedicsdepartment/orthopedicsdepartment.component';
import { AuthGuard } from './security/guard/authguard.guard';
import { RoleGuard } from './security/guard/role.guard';
import { WelcomepageComponent } from './Login-Page/welcomepage/welcomepage.component';
import { UserListComponent } from './user/user-list/user-list.component';
import { RegisterComponent } from './Login-Page/register/register.component';
import { AppointmentCreateComponent } from './Component/receptionist/appointment/appointment-create/appointment-create.component';
import { SalarysettingsComponent } from './shared/Settings/salarysettings/salarysettings.component';
import { LeavetypeComponent } from './shared/Settings/leavetype/leavetype.component';
import { ChngpassComponent } from './shared/Settings/chngpass/chngpass.component';
import { AdminpayrollComponent } from './shared/payroll/adminpayroll.component';
import { AppointmentListComponent } from './Component/receptionist/appointment/appointment-list/appointment-list.component';
import { DepartmentListComponent } from './Component/admin/department/department-list/department-list.component';
import { ManufacturerListComponent } from './Component/admin/manufacturer/manufacturer-list/manufacturer-list.component';
import { MedicineListComponent } from './Component/pharmacist/medicine/medicine-list/medicine-list.component';
import { MedicineBillPdfComponent } from './Component/pharmacist/medicine-bill/medicine-bill-pdf/medicine-bill-pdf.component';
import { MedicineBillListComponent } from './Component/pharmacist/medicine-bill/medicine-bill-list/medicine-bill-list.component';
import { ReportCreateComponent } from './Component/laboratorist/report/report-create/report-create.component';
import { ReportListComponent } from './Component/laboratorist/report/report-list/report-list.component';
import { ReportUpdateComponent } from './Component/laboratorist/report/report-update/report-update.component';
import { TestListComponent } from './Component/laboratorist/test/test-list/test-list.component';
import { ReportViewComponent } from './Component/laboratorist/report/report-view/report-view.component';
import { PrescriptionCreateComponent } from './Component/doctor/prescription/prescription-create/prescription-create.component';
import { PrescriptionListComponent } from './Component/doctor/prescription/prescription-list/prescription-list.component';
import { PrescriptionViewComponent } from './Component/doctor/prescription/prescription-view/prescription-view.component';
import { LanguageSettingsComponent } from './shared/Settings/language-settings/language-settings.component';
import { AppearanceSettingsComponent } from './shared/Settings/appearance-settings/appearance-settings.component';
import { DashboardComponent } from './shared/dashboard/dashboard.component';
import { ProfilePageComponent } from './shared/profile/profile-page.component';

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
  AUTH: [
    'ADMIN',
    'DOCTOR',
    'NURSE',
    'RECEPTIONIST',
    'PHARMACIST',
    'LAB',
    'PATIENT',
  ],
};

const routes: Routes = [
  // ---- Profiles (unified PrimeNG page + Drawer; real User API) ----
  {
    path: 'adminprofile',
    component: ProfilePageComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN, hintKey: 'PROFILE.ADMIN_HINT' },
  },
  { path: 'adminprofileedit', redirectTo: 'adminprofile', pathMatch: 'full' },
  {
    path: 'nurseprofile',
    component: ProfilePageComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.NURSE, hintKey: 'PROFILE.NURSE_HINT' },
  },
  { path: 'nurseprofileedit', redirectTo: 'nurseprofile', pathMatch: 'full' },
  {
    path: 'patientprofile',
    component: ProfilePageComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.PATIENT, hintKey: 'PROFILE.PATIENT_HINT' },
  },
  {
    path: 'patientprofileedit',
    redirectTo: 'patientprofile',
    pathMatch: 'full',
  },
  {
    path: 'receptionist-profile',
    component: ProfilePageComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.RECEPTION, hintKey: 'PROFILE.RECEPTIONIST_HINT' },
  },
  {
    path: 'receptionist-profile-edit',
    redirectTo: 'receptionist-profile',
    pathMatch: 'full',
  },

  // ---- Public marketing / home ----
  { path: 'cardiac', component: CardiacdepartmentComponent },
  { path: 'childdepart', component: ChilddepartmentComponent },
  { path: 'generaldepart', component: GeneraldepartmentComponent },
  { path: 'neurodepart', component: NeurodepartmentComponent },
  { path: 'orthodepart', component: OrthopedicsdepartmentComponent },
  { path: 'home', component: BodyhomeComponent },
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  { path: 'contact', component: ContacthomeComponent },
  { path: 'appointment', component: AppointmenthomeComponent },
  { path: 'departmenthome', component: DepartmenthomeComponent },
  { path: 'doctorshome', component: DoctorshomeComponent },

  // ---- Authenticated hub / KPI dashboard ----
  {
    path: 'dashboard',
    component: DashboardComponent,
    canActivate: [AuthGuard],
    data: { animation: 'dashboard' },
  },
  {
    path: 'welcome',
    component: WelcomepageComponent,
    canActivate: [AuthGuard],
    data: { animation: 'welcome' },
  },

  // ---- Settings (no empty payroll/salary/leave in demos) ----
  {
    path: 'salary',
    redirectTo: 'settings/appearance',
    pathMatch: 'full',
  },
  {
    path: 'leave',
    redirectTo: 'settings/appearance',
    pathMatch: 'full',
  },
  {
    path: 'payroll',
    redirectTo: 'settings/appearance',
    pathMatch: 'full',
  },
  {
    path: 'changepassword',
    component: ChngpassComponent,
    canActivate: [AuthGuard],
  },
  {
    path: 'settings/language',
    component: LanguageSettingsComponent,
    canActivate: [AuthGuard],
  },
  {
    path: 'settings/appearance',
    component: AppearanceSettingsComponent,
    canActivate: [AuthGuard],
  },
  {
    path: 'settings',
    redirectTo: 'settings/appearance',
    pathMatch: 'full',
  },
  {
    path: 'activities',
    component: ActivitiesComponent,
    canActivate: [AuthGuard],
  },

  // Public appointment form (landing) + staff create
  { path: 'doappointment', component: AppointmentCreateComponent },

  // Legacy MEDICAL departments view → unified PrimeNG list (read-only for non-ADMIN)
  { path: 'departmentR', redirectTo: 'departments', pathMatch: 'full' },

  // ---- Admin: users (add/edit via Drawer on user-list — Phase D) ----
  {
    path: 'user-list',
    component: UserListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.ADMIN },
  },
  // Legacy deep-links → list (form is Drawer-only)
  { path: 'user-add', redirectTo: 'user-list', pathMatch: 'full' },
  { path: 'user-update/:id', redirectTo: 'user-list', pathMatch: 'full' },
  { path: 'userForm', redirectTo: 'user-list', pathMatch: 'full' },

  // ---- Departments (PrimeNG): MEDICAL can read; write UI/API = ADMIN only ----
  {
    path: 'departments',
    component: DepartmentListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.MEDICAL },
  },
  { path: 'departments/add', redirectTo: 'departments', pathMatch: 'full' },
  {
    path: 'departments/update/:id',
    redirectTo: 'departments',
    pathMatch: 'full',
  },

  // ---- Auth (public) ----
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },

  // ---- Appointments list (staff) ----
  {
    path: 'appointment-list',
    component: AppointmentListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.MEDICAL },
  },

  // ---- Manufacturers (PrimeNG): ADMIN write, PHARMACIST read ----
  {
    path: 'manufacturers',
    component: ManufacturerListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'PHARMACIST'] },
  },
  // Form is Drawer-only on list
  { path: 'manufacturers/add', redirectTo: 'manufacturers', pathMatch: 'full' },
  {
    path: 'manufacturers/update/:id',
    redirectTo: 'manufacturers',
    pathMatch: 'full',
  },

  // ---- Pharmacy ----
  {
    path: 'medicines',
    component: MedicineListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'PHARMACIST', 'DOCTOR'] },
  },
  // Form is Drawer-only on list (Phase E.2)
  { path: 'medicines/add', redirectTo: 'medicines', pathMatch: 'full' },
  { path: 'medicines/update/:id', redirectTo: 'medicines', pathMatch: 'full' },
  {
    path: 'medicine-bill-list',
    component: MedicineBillListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'PHARMACIST', 'DOCTOR'] },
  },
  // Form is Drawer-only on list (Phase E.2b)
  {
    path: 'medicine-bill',
    redirectTo: 'medicine-bill-list',
    pathMatch: 'full',
  },
  {
    path: 'medicine-bill/invoice/:id',
    component: MedicineBillPdfComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'PHARMACIST', 'DOCTOR', 'PATIENT'] },
  },

  // ---- Laboratory (list + drawer; create/update redirect) ----
  {
    path: 'reports',
    component: ReportListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'LAB', 'DOCTOR', 'PATIENT'] },
  },
  { path: 'reports/create', redirectTo: 'reports', pathMatch: 'full' },
  { path: 'reports/update/:id', redirectTo: 'reports', pathMatch: 'full' },
  {
    path: 'reports/:id',
    component: ReportViewComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'LAB', 'DOCTOR', 'PATIENT'] },
  },
  // ---- Lab tests (PrimeNG): ADMIN+LAB write, DOCTOR read ----
  {
    path: 'tests',
    component: TestListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'LAB', 'DOCTOR'] },
  },
  { path: 'tests/create', redirectTo: 'tests', pathMatch: 'full' },
  { path: 'tests/update/:id', redirectTo: 'tests', pathMatch: 'full' },

  // ---- Prescriptions (doctor) ----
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
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule],
})
export class AppRoutingModule {}
