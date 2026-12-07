import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject, signal } from '@angular/core';
import { Observable, tap } from 'rxjs';
import { environment } from '../../environments/environment';
import { Livre } from './livre';

@Injectable({ providedIn: 'root' })
export class Livres {
  private readonly http = inject(HttpClient);
  private readonly adresse = `${environment.apiUrl}/livres`;

  readonly liste = signal<Livre[]>([]);
  readonly chargement = signal(false);
  readonly erreur = signal<string | null>(null);

  charger(): void {
    this.chargement.set(true);
    this.erreur.set(null);
    this.http.get<Livre[]>(this.adresse).subscribe({
      next: (livres) => {
        this.liste.set(livres);
        this.chargement.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.erreur.set(messageErreur(e));
        this.chargement.set(false);
      },
    });
  }

  trouver(isbn: string): Observable<Livre> {
    return this.http.get<Livre>(`${this.adresse}/${isbn}`);
  }

  creer(livre: Livre): Observable<Livre> {
    return this.http
      .post<Livre>(this.adresse, livre)
      .pipe(tap((cree) => this.liste.update((livres) => [...livres, cree])));
  }

  supprimer(isbn: string): Observable<void> {
    return this.http
      .delete<void>(`${this.adresse}/${isbn}`)
      .pipe(tap(() => this.liste.update((livres) => livres.filter((l) => l.isbn !== isbn))));
  }
}

export function messageErreur(e: HttpErrorResponse): string {
  if (e.status === 0) {
    return "l'API ne répond pas";
  }
  return e.error?.detail ?? `erreur ${e.status}`;
}
