import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-inconnu',
  imports: [RouterLink],
  template: `
    <h1>Page inconnue</h1>
    <p>Cette adresse ne correspond à aucune page du catalogue.</p>
    <a routerLink="/livres">Retour au catalogue</a>
  `,
})
export class Inconnu {}
