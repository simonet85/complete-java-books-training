import { Routes } from '@angular/router';
import { bibliothecaire } from './core/bibliothecaire';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'livres' },
  {
    path: 'livres',
    loadComponent: () => import('./pages/liste').then((m) => m.Liste),
  },
  {
    path: 'livres/:isbn',
    loadComponent: () => import('./pages/detail').then((m) => m.Detail),
  },
  {
    path: 'ajouter',
    canActivate: [bibliothecaire],
    loadComponent: () => import('./pages/ajouter').then((m) => m.Ajouter),
  },
  {
    path: 'connexion',
    loadComponent: () => import('./pages/connexion').then((m) => m.Connexion),
  },
  {
    path: '**',
    loadComponent: () => import('./pages/inconnu').then((m) => m.Inconnu),
  },
];
