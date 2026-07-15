import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import {
  HTTP_INTERCEPTORS,
  provideHttpClient,
  withFetch,
  withInterceptorsFromDi,
} from '@angular/common/http';
import { providePrimeNG } from 'primeng/config';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';
import { SharedModule } from './shared/shared.module';

import { registerLocaleData } from '@angular/common';
import localeFr from '@angular/common/locales/fr';
import localeEn from '@angular/common/locales/en';
registerLocaleData(localeFr, 'fr');
registerLocaleData(localeEn, 'en');
import { atlasPrimeNGConfig } from './core/primeng.config';
import { AuthInterceptor } from './security/interceptor/auth.interceptor';
import { StorageUtil } from './util/storage.util';
import { AuthService } from './security/service/auth.service';

import { ToastContainerComponent } from './shared/ui/toast-container/toast-container.component';
import { FooterhomeComponent } from './Home-Page/footerhome/footerhome.component';
import { NavbarhomeComponent } from './Home-Page/navbarhome/navbarhome.component';
import { AppShellComponent } from './layout/app-shell/app-shell.component';
import { AppHeaderComponent } from './layout/app-header/app-header.component';
import { AppNavMenuComponent } from './layout/app-nav-menu/app-nav-menu.component';

/**
 * Root module — shell only.
 * Feature screens live in lazy-loaded modules under `features/`.
 * Dead legacy profile/payroll components are not declared (tree-shaken out).
 */
@NgModule({
  declarations: [
    AppComponent,
    ToastContainerComponent,
    AppShellComponent,
    AppHeaderComponent,
    AppNavMenuComponent,
    NavbarhomeComponent,
    FooterhomeComponent,
  ],
  imports: [
    BrowserModule,
    BrowserAnimationsModule,
    SharedModule,
    AppRoutingModule,
  ],
  providers: [
    provideHttpClient(withFetch(), withInterceptorsFromDi()),
    providePrimeNG(atlasPrimeNGConfig),
    AuthService,
    StorageUtil,
    { provide: HTTP_INTERCEPTORS, useClass: AuthInterceptor, multi: true },
  ],
  bootstrap: [AppComponent],
})
export class AppModule {}
