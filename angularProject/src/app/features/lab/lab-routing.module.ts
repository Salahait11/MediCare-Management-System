import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from '../../security/guard/authguard.guard';
import { RoleGuard } from '../../security/guard/role.guard';
import { ReportListComponent } from '../../Component/laboratorist/report/report-list/report-list.component';
import { ReportViewComponent } from '../../Component/laboratorist/report/report-view/report-view.component';
import { TestListComponent } from '../../Component/laboratorist/test/test-list/test-list.component';
import { ResultEntryComponent } from '../../Component/laboratorist/result-entry/result-entry.component';

const routes: Routes = [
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
  {
    path: 'tests',
    component: TestListComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'LAB', 'DOCTOR'] },
  },
  { path: 'tests/create', redirectTo: 'tests', pathMatch: 'full' },
  { path: 'tests/update/:id', redirectTo: 'tests', pathMatch: 'full' },
  {
    path: 'result-entry/:testId',
    component: ResultEntryComponent,
    canActivate: [AuthGuard, RoleGuard],
    data: { roles: ['ADMIN', 'LAB'] },
  },
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule],
})
export class LabRoutingModule {}
