import { Component, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { Auth } from '../core/auth';
import { Livres } from '../core/livres';

@Component({
  selector: 'app-liste',
  imports: [RouterLink],
  templateUrl: './liste.html',
})
export class Liste implements OnInit {
  readonly livres = inject(Livres);
  readonly auth = inject(Auth);

  ngOnInit(): void {
    this.livres.charger();
  }

  supprimer(isbn: string): void {
    this.livres.supprimer(isbn).subscribe();
  }
}
