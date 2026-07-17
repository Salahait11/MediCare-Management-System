import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from '../../security/guard/authguard.guard';
import { RoleGuard } from '../../security/guard/role.guard';
import { R } from '../../security/route-roles';
import { DashboardComponent } from '../../shared/dashboard/dashboard.component';
import { ProfilePageComponent } from '../../shared/profile/profile-page.component';
import { ActivitiesComponent } from '../../shared/activities/activities.component';
import { ChngpassComponent } from '../../shared/Settings/chngpass/chngpass.component';
import { LanguageSettingsComponent } from '../../shared/Settings/language-settings/language-settings.component';
import { AppearanceSettingsComponent } from '../../shared/Settings/appearance-settings/appearance-settings.component';
import { VitalsComponent } from '../../Component/nurse/vitals/vitals.component';

/** Absolute paths (parent loadChildren path is ''). */
const routes: Routes = [
  {
    path: 'dashboard',
    component: DashboardComponent,
    canActivate: [AuthGuard],
    data: { animation: 'dashboard' },
  },
  {
    path: 'vitals',
    component: VitalsComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: R.NURSE },
  },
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
  { path: 'patientprofileedit', redirectTo: 'patientprofile', pathMatch: 'full' },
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
  { path: 'salary', redirectTo: 'settings/appearance', pathMatch: 'full' },
  { path: 'leave', redirectTo: 'settings/appearance', pathMatch: 'full' },
  { path: 'payroll', redirectTo: 'settings/appearance', pathMatch: 'full' },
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
  { path: 'settings', redirectTo: 'settings/appearance', pathMatch: 'full' },
  {
    path: 'activities',
    component: ActivitiesComponent,
    canActivate: [AuthGuard],
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class HubRoutingModule {}
