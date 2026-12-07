import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { Livres } from './livres';

const CAMUS = {
  isbn: '9782070360024',
  titre: "L'Étranger",
  auteur: 'Albert Camus',
  genre: 'roman',
  annee: 1942,
};

describe('Livres', () => {
  let livres: Livres;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    livres = TestBed.inject(Livres);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('charge le catalogue dans la liste', () => {
    livres.charger();
    expect(livres.chargement()).toBe(true);

    http.expectOne('http://localhost:8091/livres').flush([CAMUS]);

    expect(livres.chargement()).toBe(false);
    expect(livres.liste()).toEqual([CAMUS]);
  });

  it("retient le message d'erreur quand l'API ne répond pas", () => {
    livres.charger();
    http
      .expectOne('http://localhost:8091/livres')
      .error(new ProgressEvent('erreur'), { status: 0 });

    expect(livres.chargement()).toBe(false);
    expect(livres.erreur()).toBe("l'API ne répond pas");
  });

  it('retire de la liste le livre supprimé', () => {
    livres.charger();
    http.expectOne('http://localhost:8091/livres').flush([CAMUS, { ...CAMUS, isbn: '9782070408504' }]);

    livres.supprimer('9782070408504').subscribe();
    http.expectOne('http://localhost:8091/livres/9782070408504').flush(null);

    expect(livres.liste().map((l) => l.isbn)).toEqual(['9782070360024']);
  });
});
