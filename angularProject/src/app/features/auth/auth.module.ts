import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { SharedModule } from '../../shared/shared.module';
import { LoginComponent } from '../../Login-Page/login/login.component';
import { RegisterComponent } from '../../Login-Page/register/register.component';
import { WelcomepageComponent } from '../../Login-Page/welcomepage/welcomepage.component';
import { AuthGuard } from '../../security/guard/authguard.guard';

const routes: Routes = [
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  {
    path: 'welcome',
    component: WelcomepageComponent,
    canActivate: [AuthGuard],
    data: { animation: 'welcome' },
  },
];

@NgModule({
  declarations: [LoginComponent, RegisterComponent, WelcomepageComponent],
  imports: [SharedModule, RouterModule.forChild(routes)],
})
export class AuthModule {}
