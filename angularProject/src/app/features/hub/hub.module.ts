import { NgModule } from '@angular/core';
import { ChartModule } from 'primeng/chart';
import { SharedModule } from '../../shared/shared.module';
import { HubRoutingModule } from './hub-routing.module';
import { DashboardComponent } from '../../shared/dashboard/dashboard.component';
import { ProfilePageComponent } from '../../shared/profile/profile-page.component';
import { ActivitiesComponent } from '../../shared/activities/activities.component';
import { ChngpassComponent } from '../../shared/Settings/chngpass/chngpass.component';
import { LanguageSettingsComponent } from '../../shared/Settings/language-settings/language-settings.component';
import { AppearanceSettingsComponent } from '../../shared/Settings/appearance-settings/appearance-settings.component';
import { VitalsComponent } from '../../Component/nurse/vitals/vitals.component';

/** Authenticated hub: dashboard (Chart.js), profile, settings — lazy loaded. */
@NgModule({
  declarations: [
    DashboardComponent,
    ProfilePageComponent,
    ActivitiesComponent,
    ChngpassComponent,
    LanguageSettingsComponent,
    AppearanceSettingsComponent,
    VitalsComponent,
  ],
  imports: [SharedModule, ChartModule, HubRoutingModule],
})
export class HubModule {}
