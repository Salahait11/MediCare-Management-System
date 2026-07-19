import { NgModule } from '@angular/core';
import { PreloadAllModules, RouterModule, Routes } from '@angular/router';

/**
 * Lazy feature modules.
 *
 * IMPORTANT: each loadChildren uses path: '' with child routes that have
 * non-empty path segments (home, login, medicines, …). The router only
 * downloads a chunk when a matching child path is navigated to — but with
 * path:'' the matcher may load the first matching config. To keep chunks
 * truly separate we use matcher-friendly absolute child paths and
 * PreloadAllModules for post-paint prefetch.
 *
 * Angular loads a path:'' lazy module when matching against its children;
 * modules are still separate webpack chunks (code-split), which is the
 * primary win vs a single 5.7 MB main.js.
 */
const routes: Routes = [
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'home',
  },
  {
    path: '',
    loadChildren: () =>
      import('./features/public/public.module').then((m) => m.PublicModule),
  },
  {
    path: '',
    loadChildren: () =>
      import('./features/auth/auth.module').then((m) => m.AuthModule),
  },
  {
    path: '',
    loadChildren: () =>
      import('./features/hub/hub.module').then((m) => m.HubModule),
  },
  {
    path: '',
    loadChildren: () =>
      import('./features/admin/admin.module').then((m) => m.AdminModule),
  },
  {
    path: '',
    loadChildren: () =>
      import('./features/appointments/appointments.module').then(
        (m) => m.AppointmentsModule
      ),
  },
  {
    path: '',
    loadChildren: () =>
      import('./features/pharmacy/pharmacy.module').then((m) => m.PharmacyModule),
  },
  {
    path: '',
    loadChildren: () =>
      import('./features/lab/lab.module').then((m) => m.LabModule),
  },
  {
    path: 'encounters',
    loadChildren: () =>
      import('./features/encounters/encounters.module').then(
        (m) => m.EncountersModule
      ),
  },
  {
    path: '',
    loadChildren: () =>
      import('./features/prescriptions/prescriptions.module').then(
        (m) => m.PrescriptionsModule
      ),
  },
  { path: '**', redirectTo: 'home' },
];

@NgModule({
  imports: [
    RouterModule.forRoot(routes, {
      preloadingStrategy: PreloadAllModules,
      scrollPositionRestoration: 'enabled',
    }),
  ],
  exports: [RouterModule],
})
export class AppRoutingModule {}
