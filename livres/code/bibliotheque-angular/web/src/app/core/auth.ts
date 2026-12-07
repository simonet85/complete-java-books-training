import { HttpClient, HttpErrorResponse, HttpParams } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { Observable, catchError, tap, throwError } from 'rxjs';
import { environment } from '../../environments/environment';
import { messageErreur } from './livres';

interface ReponseJeton {
  access_token: string;
  expires_in: number;
  token_type: string;
}

interface ContenuJeton {
  preferred_username?: string;
  realm_access?: { roles?: string[] };
}

@Injectable({ providedIn: 'root' })
export class Auth {
  private readonly http = inject(HttpClient);
  private readonly adresse = `${environment.keycloakUrl}/protocol/openid-connect/token`;

  readonly jeton = signal<string | null>(sessionStorage.getItem('jeton'));
  readonly compte = computed(() => this.contenu()?.preferred_username ?? null);
  readonly roles = computed(() => this.contenu()?.realm_access?.roles ?? []);
  readonly bibliothecaire = computed(() => this.roles().includes('BIBLIOTHECAIRE'));

  private contenu(): ContenuJeton | null {
    const jeton = this.jeton();
    if (!jeton) {
      return null;
    }
    const corps = jeton.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
    return JSON.parse(atob(corps)) as ContenuJeton;
  }

  connecter(nom: string, motDePasse: string): Observable<ReponseJeton> {
    const corps = new HttpParams()
      .set('grant_type', 'password')
      .set('client_id', 'bibliotheque-api')
      .set('username', nom)
      .set('password', motDePasse)
      .set('scope', 'openid')
      .toString();
    return this.http
      .post<ReponseJeton>(this.adresse, corps, {
        headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
      })
      .pipe(
        tap((reponse) => {
          sessionStorage.setItem('jeton', reponse.access_token);
          this.jeton.set(reponse.access_token);
        }),
        catchError((e: HttpErrorResponse) => throwError(() => new Error(messageErreur(e)))),
      );
  }

  deconnecter(): void {
    sessionStorage.removeItem('jeton');
    this.jeton.set(null);
  }
}
