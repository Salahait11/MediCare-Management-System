import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { SharedModule } from '../../shared/shared.module';
import { LoginComponent } from '../../Login-Page/login/login.component';
import { RegisterComponent } from '../../Login-Page/register/register.component';
import { WelcomepageComponent } from '../../Login-Page/welcomepage/welcomepage.component';
import { AuthGuard } from '../../security/guard/authguard.guard';
import { GuestGuard } from '../../security/guard/guest.guard';

const routes: Routes = [
  { path: 'login', component: LoginComponent, canActivate: [GuestGuard] },
  { path: 'register', component: RegisterComponent, canActivate: [GuestGuard] },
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
