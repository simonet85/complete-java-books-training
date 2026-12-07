import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, input } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { catchError, map, of, startWith, switchMap } from 'rxjs';
import { Livre } from '../core/livre';
import { Livres, messageErreur } from '../core/livres';

interface Etat {
  livre: Livre | null;
  erreur: string | null;
}

const DEPART: Etat = { livre: null, erreur: null };

@Component({
  selector: 'app-detail',
  templateUrl: './detail.html',
})
export class Detail {
  private readonly livres = inject(Livres);
  readonly isbn = input.required<string>();

  readonly etat = toSignal(
    toObservable(this.isbn).pipe(
      switchMap((isbn) =>
        this.livres.trouver(isbn).pipe(
          map((livre): Etat => ({ livre, erreur: null })),
          catchError((e: HttpErrorResponse) => of({ livre: null, erreur: messageErreur(e) })),
          startWith(DEPART),
        ),
      ),
    ),
    { initialValue: DEPART },
  );
}
