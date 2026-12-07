import { HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { environment } from '../../environments/environment';
import { Auth } from './auth';

export const jeton: HttpInterceptorFn = (requete, suite) => {
  const jeton = inject(Auth).jeton();
  const versApi = environment.apiUrl
    ? requete.url.startsWith(environment.apiUrl)
    : requete.url.startsWith('/') && !requete.url.startsWith('//');
  if (jeton && versApi) {
    return suite(requete.clone({ setHeaders: { Authorization: `Bearer ${jeton}` } }));
  }
  return suite(requete);
};
