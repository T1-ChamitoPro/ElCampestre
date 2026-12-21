import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: '',
    loadComponent: () =>
      import('./features/public/home/home').then((m) => m.Home)
  },

  {
    path: 'login',
    loadComponent: () =>
      import('./features/auth/login/login').then((m) => m.Login)
  },

  {
    path: 'admin',
    canActivate: [authGuard],
    loadComponent: () =>
      import('./features/admin/dashboard/dashboard').then((m) => m.Dashboard),
    children: [
      { path: '', redirectTo: 'sedes', pathMatch: 'full' },
      {
        path: 'sedes',
        loadComponent: () =>
          import('./features/admin/sedes/sedes').then((m) => m.Sedes)
      },
      {
        path: 'menu',
        loadComponent: () =>
          import('./features/admin/menu/menu').then((m) => m.Menu)
      },
      {
        path: 'aliados',
        loadComponent: () =>
          import('./features/admin/aliados/aliados').then((m) => m.Aliados)
      },
      {
        path: 'perfil',
        loadComponent: () =>
          import('./features/admin/perfil/perfil').then((m) => m.Perfil)
      }
    ]
  },

  { path: '**', redirectTo: '' }
];
