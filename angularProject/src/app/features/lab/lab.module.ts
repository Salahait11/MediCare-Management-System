import { NgModule } from '@angular/core';
import { SharedModule } from '../../shared/shared.module';
import { LabRoutingModule } from './lab-routing.module';
import { ReportListComponent } from '../../Component/laboratorist/report/report-list/report-list.component';
import { ReportCreateComponent } from '../../Component/laboratorist/report/report-create/report-create.component';
import { ReportViewComponent } from '../../Component/laboratorist/report/report-view/report-view.component';
import { TestListComponent } from '../../Component/laboratorist/test/test-list/test-list.component';
import { TestCreateComponent } from '../../Component/laboratorist/test/test-create/test-create.component';
import { ResultEntryComponent } from '../../Component/laboratorist/result-entry/result-entry.component';

@NgModule({
  declarations: [
    ReportListComponent,
    ReportCreateComponent,
    ReportViewComponent,
    TestListComponent,
    TestCreateComponent,
    ResultEntryComponent,
  ],
  imports: [SharedModule, LabRoutingModule],
})
export class LabModule {}
