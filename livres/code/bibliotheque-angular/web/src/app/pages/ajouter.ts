import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Livres, messageErreur } from '../core/livres';

@Component({
  selector: 'app-ajouter',
  imports: [ReactiveFormsModule],
  templateUrl: './ajouter.html',
})
export class Ajouter {
  private readonly livres = inject(Livres);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);

  readonly formulaire = this.fb.nonNullable.group({
    isbn: ['', [Validators.required, Validators.pattern(/^[0-9]{13}$/)]],
    titre: ['', Validators.required],
    auteur: ['', Validators.required],
    genre: ['roman', Validators.required],
    annee: [2026, [Validators.required, Validators.min(1500), Validators.max(2100)]],
  });

  readonly erreur = signal<string | null>(null);

  enregistrer(): void {
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }
    this.erreur.set(null);
    this.livres.creer(this.formulaire.getRawValue()).subscribe({
      next: () => this.router.navigate(['/livres']),
      error: (e: HttpErrorResponse) => this.erreur.set(messageErreur(e)),
    });
  }
}
