import { Component, inject, input, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { Auth } from '../core/auth';

@Component({
  selector: 'app-connexion',
  imports: [ReactiveFormsModule],
  templateUrl: './connexion.html',
})
export class Connexion {
  private readonly auth = inject(Auth);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);

  readonly retour = input<string>();

  readonly formulaire = this.fb.nonNullable.group({
    compte: ['', Validators.required],
    motDePasse: ['', Validators.required],
  });

  readonly erreur = signal<string | null>(null);
  readonly enCours = signal(false);

  connecter(): void {
    if (this.formulaire.invalid) {
      this.formulaire.markAllAsTouched();
      return;
    }
    this.enCours.set(true);
    this.erreur.set(null);
    const { compte, motDePasse } = this.formulaire.getRawValue();
    this.auth.connecter(compte, motDePasse).subscribe({
      next: () => {
        this.enCours.set(false);
        this.router.navigateByUrl(this.retour() ?? '/livres');
      },
      error: (e: Error) => {
        this.erreur.set(e.message);
        this.enCours.set(false);
      },
    });
  }
}
