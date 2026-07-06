import { Routes } from '@angular/router';
import { adminGuard, authGuard } from './core/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./pages/login/login').then((m) => m.Login),
  },
  {
    path: '',
    loadComponent: () => import('./layout/shell').then((m) => m.Shell),
    canActivate: [authGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'vagas' },
      {
        path: 'vagas',
        loadComponent: () => import('./pages/vagas/vagas-list').then((m) => m.VagasList),
      },
      {
        path: 'vagas/nova',
        canActivate: [adminGuard],
        loadComponent: () => import('./pages/vagas/vaga-form').then((m) => m.VagaForm),
      },
      {
        path: 'vagas/:id/editar',
        canActivate: [adminGuard],
        loadComponent: () => import('./pages/vagas/vaga-form').then((m) => m.VagaForm),
      },
      {
        path: 'vagas/:id/candidaturas',
        canActivate: [adminGuard],
        loadComponent: () =>
          import('./pages/vagas/vaga-candidaturas').then((m) => m.VagaCandidaturas),
      },
      {
        path: 'minhas-candidaturas',
        loadComponent: () =>
          import('./pages/candidaturas/minhas-candidaturas').then((m) => m.MinhasCandidaturas),
      },
      {
        path: 'notificacoes',
        loadComponent: () =>
          import('./pages/notificacoes/notificacoes').then((m) => m.Notificacoes),
      },
    ],
  },
  { path: '**', redirectTo: '' },
];
