import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { Auth } from './auth';

export const bibliothecaire: CanActivateFn = (_route, etat) => {
  const auth = inject(Auth);
  const router = inject(Router);
  if (auth.bibliothecaire()) {
    return true;
  }
  return router.createUrlTree(['/connexion'], {
    queryParams: { retour: etat.url },
  });
};
