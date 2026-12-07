% Angular et Spring Boot
<style>
/* propre à la série : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.4pt; line-height: 1.25; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Angular<br>et Spring Boot</div>
  <div class="s">Composants et signaux, routes et formulaires, Keycloak côté navigateur,<br>intercepteur JWT, CORS, rôles côté serveur, application livrée en un jar</div>
  <div class="rule"></div>
  <div class="m">Angular 22 · Spring Boot 4.2 · Keycloak 26 · Java 17 · Node 22+<br>Projet fil rouge : le catalogue de la bibliothèque, écrit deux fois — une interface, une API — puis réuni</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le seizième de la série. Il se lit en **deux parties**. La première construit, seul, un front **Angular** complet : un catalogue, des fiches, un formulaire, une connexion, des tests. La seconde branche ce front sur l'**API Spring Boot** du tome *Sécurité* (tome 15) : les mêmes écrans, mais les données viennent d'Oracle, le jeton est vérifié par Keycloak, et les rôles sont appliqués par le serveur. À la fin, un seul **jar** sert l'interface et l'API.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Chaque résultat a été obtenu, pas imaginé

Toutes les commandes du livre ont été exécutées sur l'atelier décrit au chapitre 0, et chaque bloc **Résultat** est leur sortie réelle. Les captures d'écran sont prises par un navigateur piloté sur l'application qui tourne. Chez vous, les numéros de version, les tailles de fichiers et les dates différeront : seul le comportement compte.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Node 22 ou plus (le livre a été écrit avec Node 26), Java 17, Docker Desktop, Git Bash, curl et Python 3.12 sous Windows ; Maven est fourni par l'API (`mvnw`). Savoir lire une API Spring Boot (tome 10) et connaître Keycloak (tome 15) aide beaucoup, mais la partie 1 se lit seule. Au premier démarrage, npm télécharge les dépendances Angular et Docker télécharge Oracle et Keycloak : prévoyez une connexion et quelques minutes.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Partie 1 — Angular</p>
<p><span class="n">0</span>L'atelier : Angular 22 et le projet</p>
<p><span class="n">1</span>Une API simulée, un premier catalogue</p>
<p><span class="n">2</span>Naviguer : routes, fiche, page inconnue</p>
<p><span class="n">3</span>Se connecter : Keycloak et le jeton</p>
<p><span class="n">4</span>Un formulaire réactif : ajouter, supprimer</p>
<p><span class="n">5</span>Tester et construire l'application</p>
<p class="tp-part">Partie 2 — Intégration Spring Boot + Angular</p>
<p><span class="n">6</span>Brancher l'API Spring : le refus et le CORS</p>
<p><span class="n">7</span>Le jeton dans chaque requête</p>
<p><span class="n">8</span>Les rôles, du navigateur au serveur</p>
<p><span class="n">9</span>Livrer : le jar qui sert l'application</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : commandes, ports, syntaxe Angular</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

Le projet est dans `code/bibliotheque-angular`. Il contient deux applications et le banc d'exécution qui remplit les sorties de ce livre :

| Dossier | Contenu |
|---|---|
| `web/` | l'application Angular : `src/app` (pages, services, garde, intercepteur), `db.json` (données simulées) |
| `api/` | l'API Spring Boot du tome 15, recopiée, avec Oracle et Keycloak dans `compose.yaml` |
| `chapitres/`, `sorties/` | les commandes de chaque chapitre, et leurs résultats réels |
| `outils.sh`, `lancer.py`, `captures.py`, `executer.py` | le banc : démarrer, attendre, capturer, exécuter |

Les deux parties partagent un choix essentiel : l'API simulée de la partie 1 écoute sur le **même port 8091** que l'API Spring de la partie 2. Le code Angular ne connaît qu'une adresse ; seule la personne qui répond au bout du fil change.

```text
navigateur
    │  HTTP
    ▼
Angular (ng serve :4200, puis jar :8091)
    │  /livres + jeton
    ▼
API Spring Boot :8091  ──JPA──>  Oracle :1523
    ▲
    │  jeton JWT
Keycloak :8180
```

| Port | Qui écoute |
|---|---|
| 4200 | le serveur de développement Angular (`ng serve`) |
| 8091 | l'API simulée (json-server), puis l'API Spring, puis le jar |
| 8180 | Keycloak (realm `bibliotheque`) |
| 1523 | Oracle, lancé par Docker Compose |

</section>

# L'atelier : Angular 22 et le projet {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- connaître les versions de Node, npm et Angular utilisées ;
- repérer les fichiers qui comptent dans un projet Angular moderne ;
- comprendre comment le livre exécute ses commandes et capture ses écrans.
</div>

<div class="box clair" markdown="1">
En clair

**Angular** est un cadre de travail pour construire une application qui s'exécute dans le navigateur : une **application monopage** (SPA). Le serveur ne renvoie plus des pages HTML toutes faites, mais une seule page et du JavaScript ; c'est ce JavaScript qui affiche les écrans, interroge l'API et met à jour la page sans rechargement. Angular fournit les briques : **composants** (un morceau d'écran avec son template), **services** (la logique et les appels HTTP), **routeur** (les adresses), **formulaires** et **tests**.
</div>

## Angular 22, sans jargon

Un projet Angular d'aujourd'hui n'a plus de `NgModule` à écrire : les composants sont **autonomes** (standalone) et déclarent eux-mêmes ce qu'ils utilisent. L'état se décrit avec des **signaux** : une valeur qui prévient l'écran quand elle change. Les templates utilisent les blocs `@if`, `@for`, `@let` à la place des anciennes directives structurelles.

Le projet a été créé avec la commande `ng new`, puis simplifié. Voici les versions réellement installées :

```bash
echo "Node et npm :"
node --version
npm --version
echo
echo "Angular CLI, celle du projet :"
cd web
npx ng version
```

<p class="res">Résultat</p>

```text
Node et npm :
v26.7.0
11.19.0

Angular CLI, celle du projet :

     _                      _                 ____ _     ___
    / \   _ __   __ _ _   _| | __ _ _ __     / ___| |   |_ _|
   / △ \ | '_ \ / _` | | | | |/ _` | '__|   | |   | |    | |
  / ___ \| | | | (_| | |_| | | (_| | |      | |___| |___ | |
 /_/   \_\_| |_|\__, |\__,_|_|\__,_|_|       \____|_____|___|
                |___/
    

Angular CLI       : 22.3.0
Angular           : 22.3.2
Node.js           : 26.7.0
Package Manager   : npm 11.19.0
Operating System  : win32 x64

┌───────────────────────────┬───────────────────┬───────────────────┐
│ Package                   │ Installed Version │ Requested Version │
├───────────────────────────┼───────────────────┼───────────────────┤
│ @angular/build            │ 22.3.0            │ ^22.3.0           │
│ @angular/cli              │ 22.3.0            │ ^22.3.0           │
│ @angular/common           │ 22.3.2            │ ^22.3.0           │
│ @angular/compiler         │ 22.3.2            │ ^22.3.0           │
│ @angular/compiler-cli     │ 22.3.2            │ ^22.3.0           │
│ @angular/core             │ 22.3.2            │ ^22.3.0           │
│ @angular/forms            │ 22.3.2            │ ^22.3.0           │
│ @angular/platform-browser │ 22.3.2            │ ^22.3.0           │
│ @angular/router           │ 22.3.2            │ ^22.3.0           │
│ rxjs                      │ 7.8.2             │ ~7.8.0            │
│ typescript                │ 6.0.3             │ ~6.0.2            │
│ vitest                    │ 5.1.2             │ ^5.0.0            │
└───────────────────────────┴───────────────────┴───────────────────┘
```

La CLI affiche la version d'Angular, celle du compilateur TypeScript et celle de Node. Le numéro de Node compte : Angular 22 exige Node 22 ou plus.

## Ce que contient le projet

```bash
echo "Sources de l'application :"
find web/src -type f | sort
echo
echo "Fichiers de configuration :"
ls web/angular.json web/package.json web/tsconfig.json web/db.json
```

<p class="res">Résultat</p>

```text
Sources de l'application :
web/src/app/app.config.ts
web/src/app/app.css
web/src/app/app.html
web/src/app/app.routes.ts
web/src/app/app.spec.ts
web/src/app/app.ts
web/src/app/core/auth.ts
web/src/app/core/bibliothecaire.ts
web/src/app/core/jeton.ts
web/src/app/core/livre.ts
web/src/app/core/livres.spec.ts
web/src/app/core/livres.ts
web/src/app/pages/ajouter.html
web/src/app/pages/ajouter.ts
web/src/app/pages/connexion.html
web/src/app/pages/connexion.ts
web/src/app/pages/detail.html
web/src/app/pages/detail.ts
web/src/app/pages/inconnu.ts
web/src/app/pages/liste.html
web/src/app/pages/liste.ts
web/src/environments/environment.production.ts
web/src/environments/environment.ts
web/src/index.html
web/src/main.ts
web/src/styles.css

Fichiers de configuration :
web/angular.json
web/db.json
web/package.json
web/tsconfig.json
```

Les fichiers utiles se répartissent en quatre familles :

| Fichier | Rôle |
|---|---|
| `src/main.ts` | le point d'entrée : démarre le composant racine avec sa configuration |
| `src/app/app.config.ts` | les fournisseurs globaux : routeur, client HTTP, intercepteurs |
| `src/app/app.routes.ts` | la table des adresses de l'application |
| `src/app/app.ts`, `app.html`, `app.css` | la coquille : en-tête, navigation, zone des pages |
| `src/app/pages/` | une page par écran : liste, détail, ajouter, connexion, inconnu |
| `src/app/core/` | les services et le modèle : `livres`, `auth`, `livre`, garde, intercepteur |
| `src/environments/` | les adresses de l'API et de Keycloak, par environnement |
| `db.json` | les données de l'API simulée de la partie 1 |
| `angular.json`, `package.json`, `tsconfig.json` | construction, dépendances, options TypeScript |

<div class="box piege" markdown="1">
Piège : le dossier `node_modules`

`node_modules/` contient les milliers de fichiers téléchargés par npm. On ne le lit pas, on ne le modifie pas, on ne le versionne pas : `package.json` et `package-lock.json` décrivent ce qu'il faut installer. Un `npm install` suffit à le reconstruire.
</div>

## Comment le livre fabrique ses résultats

Le banc d'exécution est dans le projet, et il sert à deux choses :

- `executer.py` lance les scripts de `chapitres/chNN/` dans l'ordre, avec `set -e` (le premier échec arrête le chapitre) et enregistre la sortie réelle dans `sorties/` ;
- `captures.py` pilote un navigateur Edge par Playwright, clique comme un utilisateur et enregistre la capture dans `sorties/`.

`outils.sh` fournit les fonctions communes : `demarrer_web`, `demarrer_mock`, `demarrer`, `attendre_keycloak`, `jeton`, `capture`… Les scripts de chapitre s'écrivent alors en quelques lignes, exactement celles que vous lisez dans le livre.

<div class="box piege" markdown="1">
Piège : les serveurs en arrière-plan

Un serveur lancé depuis un script avec `&` garde la sortie du script ouverte, et le script ne se termine jamais. C'est pourquoi `lancer.py` détache les serveurs (option `DETACHED_PROCESS` sous Windows) et écrit leur journal dans `atelier/`. Ce détail a coûté une bonne heure à l'auteur ; il est ici pour que vous ne le payiez pas.
</div>

## TP guidé

Installez les dépendances, puis lancez les deux commandes du chapitre.

```bash
echo "Node et npm :"
node --version
npm --version
echo
echo "Angular CLI, celle du projet :"
cd web
npx ng version
```

```bash
cd web
npm install
```

Le premier `npm install` télécharge Angular et ses outils (quelques minutes). Ensuite, refaites l'inventaire :

```bash
echo "Sources de l'application :"
find web/src -type f | sort
echo
echo "Fichiers de configuration :"
ls web/angular.json web/package.json web/tsconfig.json web/db.json
```

<div class="box test" markdown="1">
Exercices

★ Ouvrez `src/main.ts` et `src/app/app.config.ts`. Quels sont les deux fournisseurs globaux communs à toute l'application ?

★★ Ajoutez un fichier `src/app/core/version.ts` qui exporte une constante `VERSION = '1.0'`, puis affichez-la dans `app.html`, sous le titre « Bibliothèque ». Rechargez : le texte apparaît sans recompiler à la main.

★★★ Expliquez pourquoi l'application utilise des adresses de la forme `http://localhost:4200/#/livres` (avec `#`) et ce qui changerait sans cette option.
</div>

## Mini-projet

Écrivez un script `inventaire.sh` qui affiche, pour chaque dossier de `web/src/app`, le nombre de fichiers `.ts` et `.html`. Comparez avec la sortie de `find` du chapitre.

## À retenir

- Angular 22 construit des applications monopages à composants autonomes ; Node 22 ou plus est requis.
- Un projet Angular se lit par `main.ts`, `app.config.ts`, `app.routes.ts`, puis les dossiers `pages` et `core`.
- Le banc du livre exécute les scripts et capture les écrans : les résultats imprimés sont réels.
- L'API simulée écoute sur le port de l'API définitive (8091) : le code ne changera pas entre les deux parties.

# Une API simulée, un premier catalogue {.chap1}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- servir des données JSON avec json-server, sur le port de l'API réelle ;
- écrire le modèle `Livre` et un service Angular qui charge la liste ;
- afficher un catalogue et un message d'erreur lisible quand l'API manque.
</div>

<div class="box clair" markdown="1">
En clair

Avant d'avoir une API, on utilise un **simulateur** : **json-server** lit un fichier JSON et répond aux URL habituelles (`GET /livres`, `POST /livres`, `DELETE /livres/:isbn`) comme le ferait un vrai serveur. Le front se construit ainsi sans attendre le back. Le jour où l'API Spring arrive, on coupe le simulateur et on démarre l'API sur le même port : aucun écran à réécrire.
</div>

## Les données simulées

```json
{
  "livres": [
    {
      "isbn": "9782070360024",
      "titre": "L'Étranger",
      "auteur": "Albert Camus",
      "genre": "roman",
      "annee": 1942
    },
    {
      "isbn": "9782253004226",
      "titre": "Germinal",
      "auteur": "Émile Zola",
      "genre": "roman",
      "annee": 1885
    },
    {
      "isbn": "9782070408504",
      "titre": "Candide",
      "auteur": "Voltaire",
      "genre": "conte",
      "annee": 1759
    },
    {
      "isbn": "9782253096337",
      "titre": "Les Misérables",
      "auteur": "Victor Hugo",
      "genre": "roman",
      "annee": 1862
    },
    {
      "isbn": "9782253009689",
      "titre": "Notre-Dame de Paris",
      "auteur": "Victor Hugo",
      "genre": "roman",
      "annee": 1831
    }
  ]
}
```

Cinq livres, un identifiant naturel — l'ISBN — déclaré à json-server par l'option `--id isbn`. Les ISBN sont des données d'atelier ; les titres sont des œuvres du domaine public.

## Le modèle et le service

Le modèle est une interface TypeScript, sans code :

```ts
export interface Livre {
  isbn: string;
  titre: string;
  auteur: string;
  genre: string;
  annee: number;
}
```

Le service centralise les appels HTTP et l'état. Il utilise trois **signaux** : `liste` (les livres), `chargement` (un booléen pour l'écran) et `erreur` (un message). Les composants lisent ces signaux ; quand un signal change, Angular rafraîchit les endroits qui l'affichent.

```ts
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
```

L'adresse vient de l'environnement :

```ts
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8091',
  keycloakUrl: 'http://localhost:8180/realms/bibliotheque',
};
```

`charger()` s'abonne à l'observable du client HTTP. `creer()` et `supprimer()` renvoient l'observable au composant et mettent à jour la liste locale avec `tap` : l'écran réagit sans recharger. `messageErreur` traduit une panne réseau (`status 0`) en phrase claire, sinon préfère le champ `detail` des erreurs Spring (format RFC 9457) au code brut.

## Le premier écran

```ts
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
```

```html
<h1>Catalogue</h1>

@if (livres.chargement()) {
  <p class="info">Chargement…</p>
} @else if (livres.erreur(); as erreur) {
  <p class="erreur">{{ erreur }}</p>
  <p><a routerLink="/connexion">Se connecter</a></p>
} @else {
  <table>
    <thead>
      <tr>
        <th>Titre</th>
        <th>Auteur</th>
        <th>Année</th>
        <th></th>
      </tr>
    </thead>
    <tbody>
      @for (livre of livres.liste(); track livre.isbn) {
        <tr>
          <td><a [routerLink]="['/livres', livre.isbn]">{{ livre.titre }}</a></td>
          <td>{{ livre.auteur }}</td>
          <td>{{ livre.annee }}</td>
          <td>
            @if (auth.bibliothecaire()) {
              <button type="button" (click)="supprimer(livre.isbn)">Supprimer</button>
            }
          </td>
        </tr>
      } @empty {
        <tr>
          <td colspan="4">Aucun livre au catalogue.</td>
        </tr>
      }
    </tbody>
  </table>
}
```

Le template enchaîne les cas : chargement, erreur, sinon tableau. `@for` exige un `track` — ici l'ISBN, stable — et prévoit `@empty`. Le bouton Supprimer n'apparaît que pour un bibliothécaire : la condition sera utile au chapitre 3.

## Lancer le simulateur et l'application

```bash
demarrer_mock
echo "json-server répond sur le port de l'API :"
curl -s "$API/livres" | python -c "import sys,json; print(json.dumps(json.load(sys.stdin), indent=2, ensure_ascii=False))"
```

<p class="res">Résultat</p>

```text
json-server répond sur le port de l'API :
[
  {
    "isbn": "9782070360024",
    "titre": "L'Étranger",
    "auteur": "Albert Camus",
    "genre": "roman",
    "annee": 1942
  },
  {
    "isbn": "9782253004226",
    "titre": "Germinal",
    "auteur": "Émile Zola",
    "genre": "roman",
    "annee": 1885
  },
  {
    "isbn": "9782070408504",
    "titre": "Candide",
    "auteur": "Voltaire",
    "genre": "conte",
    "annee": 1759
  },
  {
    "isbn": "9782253096337",
    "titre": "Les Misérables",
    "auteur": "Victor Hugo",
    "genre": "roman",
    "annee": 1862
  },
  {
    "isbn": "9782253009689",
    "titre": "Notre-Dame de Paris",
    "auteur": "Victor Hugo",
    "genre": "roman",
    "annee": 1831
  }
]
```

Le service Angular interroge `http://localhost:8091/livres`, et json-server répond. Le serveur de développement, lui, écoute sur 4200 :

```bash
demarrer_web
echo "Angular est servi sur $DEV ; les données viennent de $API."
capture catalogue ch01/03-catalogue.png
```

<p class="res">Résultat</p>

```text
Angular est servi sur http://localhost:4200 ; les données viennent de http://localhost:8091.
catalogue : 5 livres - L'Étranger | Germinal | Candide | Les Misérables | Notre-Dame de Paris
capture : sorties\ch01\03-catalogue.png
```

<figure><img src="code/bibliotheque-angular/sorties/ch01/03-catalogue.png" alt="Le catalogue, servi par json-server sur le port de l'API"><figcaption>Le catalogue, servi par json-server sur le port de l'API</figcaption></figure>

## Quand l'API ne répond pas

Coupons le simulateur : le navigateur reçoit une erreur réseau, pas un code HTTP. L'écran doit le dire.

```bash
arreter_mock
echo "Mock arrêté : le catalogue signale l'échec réseau."
capture erreur ch01/04-erreur.png
demarrer_mock
echo "Mock relancé."
```

<p class="res">Résultat</p>

```text
Mock arrêté : le catalogue signale l'échec réseau.
message affiché : Catalogue |  | l'API ne répond pas |  | Se connecter
capture : sorties\ch01\04-erreur.png
Mock relancé.
```

<div class="box piege" markdown="1">
Piège : CORS n'existe pas encore ici

json-server autorise toutes les origines : aucun réglage CORS n'est nécessaire. Quand l'API Spring prendra sa place, ce confort disparaîtra (chapitre 6). Autre piège : le port 3000, choisi par défaut par json-server, est souvent déjà occupé par Docker Desktop ; c'est pourquoi l'atelier utilise 8091, le port de l'API.
</div>

## TP guidé

Arrêtez le simulateur, rechargez la page : le message « l'API ne répond pas » apparaît. Relancez-le :

```bash
python lancer.py mock
curl -s http://localhost:8091/livres | head -20
```

## Exercices

<div class="box test" markdown="1">
★ Affichez, sous le titre du catalogue, le nombre de livres : `{{ livres.liste().length }} livres`.

★★ Ajoutez un champ de recherche par titre dans `liste.html`, lié à un signal `recherche`, et filtrez la liste affichée avec un `computed`.

★★★ Écrivez `messageErreur` pour qu'une erreur 500 de Spring affiche « le serveur a échoué (500) » au lieu du code seul, en gardant `detail` prioritaire.
</div>

## Mini-projet

Ajoutez deux livres à `db.json` (un roman et un recueil de poèmes), relancez json-server et constatez qu'ils apparaissent dans le catalogue et que leur fiche sera accessible au chapitre 2.

## À retenir

- json-server simule l'API sur le même port que l'API réelle : le front ignore qui répond.
- Un service Angular garde l'état dans des signaux et centralise les appels HTTP.
- `tap` met à jour la liste locale après une création ou une suppression.
- Une panne réseau (`status 0`) n'est pas une erreur HTTP : le message doit distinguer les deux.

# Naviguer : routes, fiche, page inconnue {.chap2}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- déclarer les routes et charger les pages à la demande ;
- passer l'ISBN par l'URL et le recevoir comme entrée de composant ;
- réagir à un paramètre qui change et gérer une adresse inconnue.
</div>

<div class="box clair" markdown="1">
En clair

Le **routeur** associe une adresse à un composant. Ici, chaque page est chargée **à la demande** (`loadComponent`) : le navigateur ne télécharge le code de la fiche que si l'utilisateur ouvre une fiche. Le mode **hash** (`/#/livres`) évite toute configuration serveur : c'est le fragment de l'URL qui porte la route, et le serveur ne voit toujours que `/`.
</div>

## La table des routes

```ts
import { Routes } from '@angular/router';
import { bibliothecaire } from './core/bibliothecaire';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'livres' },
  {
    path: 'livres',
    loadComponent: () => import('./pages/liste').then((m) => m.Liste),
  },
  {
    path: 'livres/:isbn',
    loadComponent: () => import('./pages/detail').then((m) => m.Detail),
  },
  {
    path: 'ajouter',
    canActivate: [bibliothecaire],
    loadComponent: () => import('./pages/ajouter').then((m) => m.Ajouter),
  },
  {
    path: 'connexion',
    loadComponent: () => import('./pages/connexion').then((m) => m.Connexion),
  },
  {
    path: '**',
    loadComponent: () => import('./pages/inconnu').then((m) => m.Inconnu),
  },
];
```

`''` redirige vers `livres` ; `livres/:isbn` capture le paramètre ; `ajouter` porte une garde (chapitre 3) ; `**` attrape tout le reste. La configuration globale active deux options décisives :

```ts
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { provideRouter, withComponentInputBinding, withHashLocation } from '@angular/router';
import { routes } from './app.routes';
import { jeton } from './core/jeton';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withHashLocation(), withComponentInputBinding()),
    provideHttpClient(withInterceptors([jeton])),
  ],
};
```

`withHashLocation()` produit les URL en `#/...` ; `withComponentInputBinding()` transforme les paramètres de route en entrées du composant. Le client HTTP reçoit l'intercepteur `jeton` — vide pour l'instant, utile au chapitre 7.

## Recevoir l'ISBN

```ts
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
```

`input.required<string>()` déclare une entrée obligatoire, remplie automatiquement par le routeur grâce au binding. Le composant ne s'abonne pas à la main : `toSignal` transforme le flux en signal, `switchMap` annule la requête précédente si l'URL change, `catchError` transforme l'échec en état affichable, `startWith` fournit l'état initial.

```html
@let vue = etat();

@if (vue.erreur; as erreur) {
  <p class="erreur">{{ erreur }}</p>
} @else if (vue.livre; as livre) {
  <h1>{{ livre.titre }}</h1>
  <dl>
    <dt>Auteur</dt>
    <dd>{{ livre.auteur }}</dd>
    <dt>Genre</dt>
    <dd>{{ livre.genre }}</dd>
    <dt>Année</dt>
    <dd>{{ livre.annee }}</dd>
    <dt>ISBN</dt>
    <dd>{{ livre.isbn }}</dd>
  </dl>
  <a routerLink="/livres">Retour au catalogue</a>
} @else {
  <p class="info">Chargement…</p>
}
```

<div class="box piege" markdown="1">
Piège : l'ordre des `@let`

Un `@let` se lit avant d'être défini ? Non : le compilateur refuse (`NG8016`). Placez toujours la déclaration **avant** son premier usage — ici `@let vue = etat();` en première ligne. L'erreur est explicite dans la console de compilation : lisez-la au lieu de renommer au hasard.
</div>

## La coquille et la page inconnue

```html
<header>
  <strong>Bibliothèque</strong>
  <nav>
    <a routerLink="/livres" routerLinkActive="actif">Catalogue</a>
    @if (auth.bibliothecaire()) {
      <a routerLink="/ajouter" routerLinkActive="actif">Ajouter</a>
    }
    @if (auth.compte(); as compte) {
      <span class="compte">{{ compte }}</span>
      <button type="button" (click)="auth.deconnecter()">Déconnexion</button>
    } @else {
      <a routerLink="/connexion" routerLinkActive="actif">Connexion</a>
    }
  </nav>
</header>

<main>
  <router-outlet />
</main>
```

```ts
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
```

## TP guidé

```bash
echo "La fiche d'un livre, atteinte par son ISBN :"
capture detail ch02/01-detail.png
```

<p class="res">Résultat</p>

```text
La fiche d'un livre, atteinte par son ISBN :
L'Étranger | Auteur | Albert Camus | Genre | roman | Année | 1942 | ISBN | 9782070360024 | Retour au catalogue
capture : sorties\ch02\01-detail.png
```

<figure><img src="code/bibliotheque-angular/sorties/ch02/01-detail.png" alt="La fiche, atteinte par son ISBN dans l'URL"><figcaption>La fiche, atteinte par son ISBN dans l'URL</figcaption></figure>

```bash
echo "Une adresse qui n'existe pas :"
capture inconnu ch02/02-inconnu.png
```

<p class="res">Résultat</p>

```text
Une adresse qui n'existe pas :
Page inconnue |  | Cette adresse ne correspond à aucune page du catalogue. |  | Retour au catalogue
capture : sorties\ch02\02-inconnu.png
```

## Exercices

<div class="box test" markdown="1">
★ Ajoutez une route `apropos` avec un composant minimal (titre et paragraphe). Ajoutez le lien dans la navigation.

★★ Depuis la fiche, ajoutez un lien « Voir l'auteur » vers `/livres/:isbn/auteur`, avec une nouvelle page qui affiche l'auteur. Déclarez la route **avant** `livres/:isbn` et expliquez pourquoi l'ordre compte.

★★★ Ouvrez `/#/livres/0000000000000` : json-server répond **404** avec un corps vide `{}`. Quel message la fiche affiche-t-elle, et pourquoi ? Comment obtenir un message plus utile dans la partie 2 ?
</div>

## Mini-projet

Ajoutez une page `/statistiques` qui compte les livres par genre à partir du service `Livres`, et un lien dans l'en-tête. Elle est chargée à la demande comme les autres.

## À retenir

- `loadComponent` découpe l'application en morceaux téléchargés à la demande.
- `withHashLocation` rend le routage indépendant du serveur ; `withComponentInputBinding` remplit les entrées.
- `toSignal` + `switchMap` + `startWith` donnent une page réactive même quand l'URL change.
- La route `**` doit rester la dernière.

# Se connecter : Keycloak et le jeton {.chap3}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- démarrer Keycloak et connaître le realm, les rôles et les comptes ;
- obtenir un jeton par le flux « mot de passe » réservé à l'atelier ;
- stocker le jeton, lire ses rôles, protéger la page d'ajout.
</div>

<div class="box clair" markdown="1">
En clair

L'application ne vérifie aucun mot de passe. Elle les envoie à **Keycloak**, qui répond par un **jeton JWT** signé : un texte en trois parties (en-tête, contenu, signature) où le contenu porte le compte et ses **rôles**. L'écran lit ce contenu pour afficher les bons boutons ; les chapitres 7 et 8 montreront que le serveur, lui, ne croit que sa propre vérification de la signature.
</div>

## Le realm et ses comptes

Keycloak importe au démarrage un **realm** : un espace clos avec ses rôles, ses utilisateurs et ses clients.

```json
"roles": {
  "realm": [
    { "name": "BIBLIOTHECAIRE", "description": "Gère le catalogue et les prêts" },
    { "name": "ADHERENT", "description": "Emprunte des livres pour lui-même" }
  ]
},
```

Trois comptes : `bibliothecaire` (rôle BIBLIOTHECAIRE), `awa` et `koffi` (rôle ADHERENT). Le client, enfin :

```json
  "clients": [
    {
      "clientId": "bibliotheque-api",
      "webOrigins": ["http://localhost:4200", "http://localhost:8091"],
      "name": "API de la bibliothèque",
      "enabled": true,
      "protocol": "openid-connect",
      "publicClient": true,
      "standardFlowEnabled": false,
      "implicitFlowEnabled": false,
      "directAccessGrantsEnabled": true,
      "serviceAccountsEnabled": false,
      "defaultClientScopes": ["profile", "email", "roles"]
    }
  ]
}
```

Le client public `bibliotheque-api` autorise le **flux mot de passe direct** (`directAccessGrantsEnabled`) : l'application envoie le compte et le mot de passe, et reçoit un jeton. Ce flux est commode pour un atelier, interdit en pratique pour une vraie application (voir le Piège).

```bash
echo "Démarrage de Keycloak (realm bibliotheque) :"
demarrer_keycloak
echo
echo "Configuration publiée :"
curl -s "$KEYCLOAK/.well-known/openid-configuration" | python -c "import sys,json; d=json.load(sys.stdin); print('émetteur :', d['issuer']); print('jetons   :', d['token_endpoint'])"
```

<p class="res">Résultat</p>

```text
Démarrage de Keycloak (realm bibliotheque) :
 Container api-keycloak-1 Started 

Configuration publiée :
émetteur : http://localhost:8180/realms/bibliotheque
jetons   : http://localhost:8180/realms/bibliotheque/protocol/openid-connect/token
```

```bash
echo "Rôles portés par chaque jeton :"
for compte in bibliothecaire koffi; do
    jeton "$compte" | python -c "
import sys, json, base64
t = sys.stdin.read().strip()
c = t.split('.')[1]
c += '=' * (-len(c) % 4)
d = json.loads(base64.urlsafe_b64decode(c))
print('$compte : ' + ', '.join(d['realm_access']['roles']))
"
done
```

<p class="res">Résultat</p>

```text
Rôles portés par chaque jeton :
bibliothecaire : BIBLIOTHECAIRE
koffi : ADHERENT
```

Chaque jeton porte son rôle. Le script décode la partie centrale en base64, exactement comme le fera l'application.

## Le service d'authentification

```ts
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
```

Le jeton est gardé dans `sessionStorage` : il survit au rechargement de l'onglet et disparaît à sa fermeture. `contenu()` décode la partie centrale du JWT : il remplace les caractères URL-safe, complète le remplissage, puis `atob`. `compte`, `roles` et `bibliothecaire` sont des signaux dérivés (`computed`).

<div class="box piege" markdown="1">
Piège : décoder un JWT ne le vérifie pas

N'importe qui peut fabriquer un contenu qui annonce « BIBLIOTHECAIRE ». Décoder sert à **afficher** (nom, rôle, menus) ; seule la vérification de signature côté serveur fait **autorité**. D'où la règle de la partie 2 : chaque appel porte le jeton, et l'API décide.

Le flux mot de passe direct, de plus, expose le mot de passe à l'application. Une application réelle utilise le flux **code d'autorisation avec PKCE** : le navigateur est redirigé vers Keycloak, qui ne rend qu'un code. Faire simple en atelier ne dispense pas de le dire.
</div>

## La garde et la page de connexion

```ts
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
```

La garde est une **fonction** : elle injecte les services et renvoie soit `true`, soit un arbre d'URL vers la connexion, en mémorisant l'adresse demandée dans `retour`. L'utilisateur revient donc là où il voulait aller après s'être connecté.

```ts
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
```

```html
@if (auth.compte(); as compte) {
  <h1>Connexion</h1>
  <p>Vous êtes connecté en tant que <strong>{{ compte }}</strong>.</p>
  <p>Rôles : {{ auth.roles().join(', ') }}</p>
  <button type="button" (click)="auth.deconnecter()">Déconnexion</button>
} @else {
  <h1>Connexion</h1>
  <p class="info">Compte bibliothécaire : <code>bibliothecaire</code>, mot de passe <code>bibliothecaire</code>.</p>

  <form [formGroup]="formulaire" (ngSubmit)="connecter()">
    <label>
      Compte
      <input formControlName="compte" autocomplete="username" />
    </label>
    <label>
      Mot de passe
      <input type="password" formControlName="motDePasse" autocomplete="current-password" />
    </label>

    @if (erreur(); as erreur) {
      <p class="erreur">{{ erreur }}</p>
    }

    <button type="submit" [disabled]="enCours()">Se connecter</button>
  </form>
}
```

## TP guidé

Sans jeton, l'adresse `/ajouter` redirige :

```bash
echo "Sans jeton, /ajouter redirige vers la connexion :"
capture garde ch03/03-garde.png
```

<p class="res">Résultat</p>

```text
Sans jeton, /ajouter redirige vers la connexion :
adresse après la garde : http://localhost:4200/#/connexion?retour=%2Fajouter
page affichée : Connexion
capture : sorties\ch03\03-garde.png
```

<figure><img src="code/bibliotheque-angular/sorties/ch03/03-garde.png" alt="La garde renvoie vers la connexion, avec l'adresse de retour"><figcaption>La garde renvoie vers la connexion, avec l'adresse de retour</figcaption></figure>

Connectons le bibliothécaire (`bibliothecaire` / `bibliothecaire`) :

```bash
echo "Connexion du bibliothécaire :"
capture connecte ch03/04-connecte.png
```

<p class="res">Résultat</p>

```text
Connexion du bibliothécaire :
navigation : Catalogue | Ajouter | bibliothecaire | Déconnexion
catalogue : 5 livres, boutons Supprimer : 5
capture : sorties\ch03\04-connecte.png
```

<figure><img src="code/bibliotheque-angular/sorties/ch03/04-connecte.png" alt="Connecté : compte, boutons de suppression et lien Ajouter"><figcaption>Connecté : compte, boutons de suppression et lien Ajouter</figcaption></figure>

## Exercices

<div class="box test" markdown="1">
★ Déconnectez-vous puis connectez-vous avec `awa` / `awa`. Quels éléments de navigation changent ? Pourquoi le lien Ajouter reste-t-il absent ?

★★ Affichez la date d'expiration du jeton (`exp`) dans la page de connexion, au format lisible. Le jeton est-il encore valable une heure après ?

★★★ Écrivez une seconde garde qui exige le rôle ADHERENT **ou** BIBLIOTHECAIRE, et appliquez-la à la fiche d'un livre. Testez les trois cas : anonyme, koffi, bibliothécaire.
</div>

## Mini-projet

Ajoutez une page `/profil` réservée aux utilisateurs connectés (une garde « authentifié »), qui affiche le compte, les rôles et le contenu brut du jeton dans un `<details>`.

## À retenir

- Keycloak délivre le jeton ; l'application ne stocke jamais les mots de passe.
- Un JWT se décode pour l'affichage, jamais pour l'autorisation.
- Une garde fonctionnelle renvoie `true` ou un `UrlTree`, et peut mémoriser l'adresse de retour.
- Le flux mot de passe est un raccourci d'atelier ; la vraie vie utilise le code d'autorisation + PKCE.

# Un formulaire réactif : ajouter, supprimer {.chap4}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- construire un formulaire réactif typé et validé ;
- afficher les messages de validation au bon moment, en français ;
- créer et supprimer un livre, et voir la liste se mettre à jour sans rechargement.
</div>

<div class="box clair" markdown="1">
En clair

Un **formulaire réactif** décrit ses champs dans le composant, pas dans le template : chaque champ est un objet qui porte sa valeur, ses validateurs et son état (touché, valide). Le template relie les champs par `formControlName` et affiche un message quand le champ est invalide **et** touché. Le formulaire non nullable (`nonNullable`) garantit que les valeurs envoyées ne sont jamais `null`.
</div>

## Le composant d'ajout

```ts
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
```

Cinq champs. L'ISBN doit compter exactement treize chiffres (`pattern`) ; l'année est bornée à 1500–2100. `nonNullable.group` rend `getRawValue()` directement envoyable. À la soumission, deux barrières : si le formulaire est invalide, on marque tout comme touché et on s'arrête ; sinon on appelle le service, et on navigue vers la liste en cas de succès. L'erreur du serveur (doublon d'ISBN, refus) s'affiche dans le signal `erreur`.

Chaque champ suit le même schéma — un libellé, la saisie, le message conditionnel :

```html
<label>
  ISBN (13 chiffres)
  <input formControlName="isbn" />
</label>
@if (formulaire.controls.isbn.touched && formulaire.controls.isbn.invalid) {
  <p class="erreur">un ISBN compte 13 chiffres</p>
}
```

Le motif se répète pour le titre, l'auteur, le genre et l'année.

## TP guidé

Soumettre un formulaire vide :

```bash
echo "Enregistrer un formulaire vide :"
capture ajouter-vide ch04/01-vide.png
```

<p class="res">Résultat</p>

```text
Enregistrer un formulaire vide :
erreur de validation : un ISBN compte 13 chiffres
erreur de validation : le titre est obligatoire
erreur de validation : l'auteur est obligatoire
capture : sorties\ch04\01-vide.png
```

<figure><img src="code/bibliotheque-angular/sorties/ch04/01-vide.png" alt="Les cinq messages de validation, en français"><figcaption>Les cinq messages de validation, en français</figcaption></figure>

Créer un livre :

```bash
echo "Création de Bel-Ami :"
capture ajouter-cree ch04/02-cree.png
echo
echo "Vérification du côté de json-server :"
curl -s "$API/livres?isbn=9782253006503" | python -c "import sys,json; print(json.load(sys.stdin)[0]['titre'])"
```

<p class="res">Résultat</p>

```text
Création de Bel-Ami :
ligne créée : Bel-Ami	Guy de Maupassant	1885	Supprimer
capture : sorties\ch04\02-cree.png

Vérification du côté de json-server :
Bel-Ami
```

Puis le supprimer :

```bash
echo "Suppression de Bel-Ami :"
capture supprime ch04/03-supprime.png
echo
echo "Livres au catalogue : $(curl -s "$API/livres" | python -c 'import sys,json; print(len(json.load(sys.stdin)))')"
```

<p class="res">Résultat</p>

```text
Suppression de Bel-Ami :
après suppression : 5 livres - L'Étranger | Germinal | Candide | Les Misérables | Notre-Dame de Paris
capture : sorties\ch04\03-supprime.png

Livres au catalogue : 5
```

<div class="box piege" markdown="1">
Piège : la validation du navigateur n'est pas une sécurité

Le formulaire empêche d'envoyer un ISBN de douze chiffres, mais un client peut appeler l'API directement. La validation Angular est un confort ; la validation qui compte est celle du serveur (Bean Validation, chapitre 6). Les deux doivent exister, et les messages doivent rester cohérents.
</div>

## Exercices

<div class="box test" markdown="1">
★ Ajoutez un champ « Éditeur » facultatif (Facultatif : pas de validateur `required`). Affichez-le sur la fiche.

★★ Rendez le champ Genre obligatoire avec un message « choisissez un genre », et proposez « roman » sélectionné par défaut. Comment le formulaire se comporte-t-il à la soumission vide ?

★★★ Après une création, affichez un message de confirmation sur la liste (« Bel-Ami a été ajouté ») pendant quelques secondes. Où stocker cette information pour qu'elle survive à la navigation ?
</div>

## Mini-projet

Ajoutez une page de modification (`/livres/:isbn/modifier`) qui préremplit le formulaire avec la fiche chargée, envoie un `PUT` et revient à la fiche. La route est protégée par la garde du chapitre 3.

## À retenir

- Un formulaire réactif se décrit dans le composant ; le template ne fait que le relier.
- `markAllAsTouched()` révèle les messages quand l'utilisateur soumet sans rien remplir.
- `tap` met à jour la liste locale après création et suppression.
- La validation côté navigateur complète, mais ne remplace pas, celle du serveur.

# Tester et construire l'application {.chap5}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire des tests de service avec un faux serveur HTTP ;
- tester un composant avec TestBed ;
- produire la version de production et comprendre la sortie `dist/`.
</div>

<div class="box clair" markdown="1">
En clair

Un test unitaire vérifie une petite partie sans navigateur ni vrai réseau. Angular 22 s'appuie sur **Vitest** et **jsdom** : un DOM simulé suffit aux composants. `HttpTestingController` intercepte les requêtes HTTP et permet de répondre à la main : on teste le comportement de l'application, pas la disponibilité du serveur. La **construction** (`ng build`) transforme les sources en fichiers statiques optimisés.
</div>

## Tester le service

```ts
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
```

Deux tests : le chargement remplit la liste ; une panne réseau affiche « l'API ne répond pas ». Le troisième, dans le fichier, vérifie qu'une suppression retire la ligne. `provideHttpClientTesting()` remplace le vrai client ; `afterEach` vérifie qu'aucune requête n'est restée sans réponse.

## Tester le composant

```ts
describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter(routes), provideHttpClient()],
    }).compileComponents();
  });

  it('affiche le titre du catalogue dans la navigation', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Bibliothèque');
  });

  it("n'affiche pas le lien Ajouter sans rôle bibliothécaire", () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).not.toContain('Ajouter');
  });
});
```

TestBed crée le composant racine avec ses dépendances. Le second test vérifie qu'un visiteur anonyme ne voit pas le lien Ajouter : une règle d'interface, testée comme du code.

## Exécuter les tests

```bash
cd web
npm test -- --watch=false 2>&1 | sed -E 's#C:/[^ ]*/bibliotheque-angular/web#web#'
```

<p class="res">Résultat</p>

```text

> web@0.0.0 test
> ng test --watch=false

❯ Building...
✔ Building...
Application bundle generation complete. [1.411 seconds] - 2026-12-07T12:48:11.527Z

 RUN  v5.1.2 web

 ✓ |web| src/app/core/livres.spec.ts (3 tests) 18ms
 ✓ |web| src/app/app.spec.ts (2 tests) 49ms

 Test Files  2 passed (2)
      Tests  5 passed (5)
   Start at  12:48:11
   Duration  1.76s (environment 63%, setup 30%, import 3%, transform 2%, tests 2%, worker 1%)
```

## Construire pour la production

```bash
cd web
npm run build 2>&1 | sed -E 's#^Output location: .*\\web\\#Output location: #'
```

<p class="res">Résultat</p>

```text

> web@0.0.0 build
> ng build

❯ Building...
✔ Building...
Initial chunk files | Names         |  Raw size | Estimated transfer size
main-K7YH6KX4.js    | main          | 275.88 kB |                74.26 kB
styles-ALMOU7XL.css | styles        | 718 bytes |               718 bytes

                    | Initial total | 276.60 kB |                74.98 kB

Lazy chunk files    | Names         |  Raw size | Estimated transfer size
chunk-X-e_IIUc.js   | -             |  47.05 kB |                10.17 kB
chunk-ni4xsbuu.js   | ajouter       |   2.93 kB |                 1.17 kB
chunk-IFEVJH4C.js   | connexion     |   2.54 kB |                 1.15 kB
chunk-CqkoOggD.js   | detail        |   2.21 kB |                 1.08 kB
chunk-CNwcK5oB.js   | liste         |   1.87 kB |               891 bytes
chunk-B9dHqp_S.js   | inconnu       | 482 bytes |               482 bytes

Application bundle generation complete. [2.219 seconds] - 2026-12-07T12:50:27.732Z

Output location: dist\web
```

```bash
python - <<'PY'
from pathlib import Path
for fichier in sorted(Path("web/dist/web/browser").iterdir()):
    print(f"{fichier.stat().st_size:>8}  {fichier.name}")
PY
```

<p class="res">Résultat</p>

```text
     482  chunk-B9dHqp_S.js
    1871  chunk-CNwcK5oB.js
    2207  chunk-CqkoOggD.js
    2538  chunk-IFEVJH4C.js
    2931  chunk-ni4xsbuu.js
   47054  chunk-X-e_IIUc.js
   15086  favicon.ico
     854  index.html
  275879  main-K7YH6KX4.js
     718  styles-ALMOU7XL.css
```

La construction de production applique une substitution de fichier : `environment.production.ts` remplace `environment.ts`. C'est là que l'adresse de l'API changera, au chapitre 9.

<div class="box piege" markdown="1">
Piège : des tests qui dépendent du réseau

Si un test appelle `http://localhost:8091`, il échoue dès que l'API est éteinte. `provideHttpClientTesting` coupe le réseau : les URL des tests peuvent ressembler aux vraies, aucune requête ne sort. Un test doit être reproductible sur une machine sans serveur.
</div>

## Exercices

<div class="box test" markdown="1">
★ Ajoutez un test qui vérifie que la liste est vide au départ.

★★ Testez `creer` : une réponse 201 doit ajouter le livre à la liste locale.

★★★ Testez le garde `bibliothecaire` avec un faux `Auth` : anonyme (redirection vers `/connexion` avec `retour`), puis bibliothécaire (`true`).
</div>

## Mini-projet

Ajoutez un test de composant pour la page Ajouter : soumettre un formulaire vide doit afficher exactement cinq messages d'erreur.

## À retenir

- `provideHttpClientTesting` et `HttpTestingController` remplacent le réseau par un faux.
- Un test de composant crée le composant par TestBed et lit son DOM.
- `ng build` produit `dist/web/browser`, prêt à être servi par un serveur statique.
- La configuration de production substitue l'environnement : même code, adresses différentes.

<div class="box clair" markdown="1">
Fin de la partie 1

L'application Angular est complète : catalogue, fiche, routes, connexion, formulaire, tests, construction. Elle parle à un simulateur. La partie 2 remplace le simulateur par la vraie API Spring Boot, sans changer les écrans — seulement la façon dont les requêtes sont acceptées, signées et autorisées.
</div>

# Brancher l'API Spring : le refus et le CORS {.chap6}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- remplacer le simulateur par l'API Spring, sur le même port ;
- lire un refus 401 au format ProblemDetail ;
- comprendre le pré-vol CORS entre le serveur de développement (4200) et l'API (8091).
</div>

<div class="box clair" markdown="1">
En clair

Le simulateur répondait à tout le monde. L'**API Spring** est un **resource server** OAuth2 : elle exige un jeton JWT émis par Keycloak sur **chaque** requête. Sans jeton, elle répond **401** avec un corps `application/problem+json`. Et comme le navigateur charge l'application depuis `localhost:4200` mais appelle `localhost:8091`, il applique la règle de **CORS** : le serveur doit autoriser explicitement cette autre origine, y compris pour la requête de contrôle « pré-vol ».
</div>

## Le même port, la vraie API

`arreter_mock` tue json-server. Le port 8091 se libère, et plus personne ne répond :

```bash
arreter_mock
echo "Mock arrêté. Le catalogue Angular n'a plus personne à qui parler :"
curl -s -o /dev/null -w "curl -> HTTP %{http_code}\n" "$API/livres" || true
```

<p class="res">Résultat</p>

```text
Mock arrêté. Le catalogue Angular n'a plus personne à qui parler :
curl -> HTTP 000
```

L'API a besoin d'Oracle pour les données, et de Keycloak pour vérifier les jetons. Spring Boot ne démarre Docker Compose que si le projet n'est pas déjà lancé ; Oracle ayant été démarré à part, le script démarre aussi Keycloak et attend les deux :

```bash
demarrer_oracle
demarrer_keycloak
echo "Oracle et Keycloak sont prêts :"
docker inspect --format '{{.State.Health.Status}}' api-oracle-1
curl -s "$KEYCLOAK/.well-known/openid-configuration" |
    python -c "import sys,json; print('realm exposé :', json.load(sys.stdin)['issuer'])"
```

<p class="res">Résultat</p>

```text
 Container api-oracle-1 Started 
 Container api-keycloak-1 Started 
Oracle et Keycloak sont prêts :
healthy
realm exposé : http://localhost:8180/realms/bibliotheque
```

Puis l'application Spring démarre en arrière-plan, et le banc attend sa sonde de disponibilité :

```bash
demarrer
echo "Journal de démarrage :"
journal 'Tomcat started'
echo
echo "Santé de l'API : $(curl -s "$API/actuator/health/readiness" | python -c 'import sys,json; print(json.load(sys.stdin)["status"])')"
```

<p class="res">Résultat</p>

```text
Journal de démarrage :
2026-12-07T12:29:58.882Z  INFO 98872 --- [bibliotheque-angular] [main] o.s.boot.tomcat.TomcatWebServer          : Tomcat started on port 8091 (http) with context path '/'

Santé de l'API : UP
```

Le journal confirme Tomcat sur 8091 ; `actuator/health/readiness` répond `UP` quand l'application est prête à servir.

## La chaîne de sécurité

```java
@Bean
SecurityFilterChain chaine(HttpSecurity http, RefusSecurite refus) throws Exception {
    http
        // API sans navigateur ni session : un jeton par requête, pas de cookie
        .csrf(csrf -> csrf.disable())
        // en développement, Angular tourne sur http://localhost:4200 : autre origine
        .cors(withDefaults())
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .authorizeHttpRequests(requetes -> requetes
            // l'application Angular (fichiers statiques) est publique ; l'API ne l'est pas
            .requestMatchers("/", "/index.html", "/*.js", "/*.css", "/*.ico", "/*.svg", "/*.png")
            .permitAll()
            // la sonde de sante reste ouverte (Docker, orchestrateurs)
            .requestMatchers("/actuator/health", "/actuator/health/**").permitAll()
            // les autres points Actuator demandent le role bibliothecaire (dont l'arret)
            .requestMatchers("/actuator/**").hasRole("BIBLIOTHECAIRE")
            // la gestion du catalogue et des membres est un geste de bibliothecaire
            .requestMatchers(HttpMethod.POST, "/livres").hasRole("BIBLIOTHECAIRE")
            .requestMatchers(HttpMethod.PUT, "/livres/*").hasRole("BIBLIOTHECAIRE")
            .requestMatchers(HttpMethod.DELETE, "/livres/*").hasRole("BIBLIOTHECAIRE")
            .requestMatchers("/membres", "/membres/**").hasRole("BIBLIOTHECAIRE")
            // tout le reste (consultation, emprunts) demande au moins un jeton valide
            .anyRequest().authenticated())
        // l'API est un resource server : elle valide les JWT emis par Keycloak
        .oauth2ResourceServer(oauth -> oauth
            .jwt(jwt -> jwt.jwtAuthenticationConverter(convertisseur()))
            .authenticationEntryPoint(refus)
            .accessDeniedHandler(refus));
    return http.build();
}
```

Trois idées à retenir. D'abord, les **fichiers statiques** et la **sonde de santé** sont publics : le reste ne l'est pas. Ensuite, les écritures (`POST`, `PUT`, `DELETE`) et les membres exigent le rôle BIBLIOTHECAIRE au niveau de la chaîne, et `@PreAuthorize` affinera au niveau des méthodes. Enfin, `oauth2ResourceServer` fait vérifier chaque JWT par l'API elle-même, avec l'adresse du realm comme seule configuration. Les origines admises par le navigateur viennent d'un second bean :

```java
@Bean
CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(List.of("http://localhost:4200"));
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE"));
    configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
}
```

## Sans jeton : 401

```bash
echo "Sans jeton :"
curl -s -i "$API/livres" | grep -E "^HTTP/|^WWW-Authenticate|^Content-Type"
echo
curl -s "$API/livres" | python -c "import sys,json; print(json.dumps(json.load(sys.stdin), indent=2, ensure_ascii=False))"
```

<p class="res">Résultat</p>

```text
Sans jeton :
HTTP/1.1 401 
WWW-Authenticate: Bearer
Content-Type: application/problem+json

{
  "detail": "un jeton d'acces valide est necessaire",
  "instance": "/livres",
  "status": 401,
  "title": "authentification requise"
}
```

Deux en-têtes comptent : `WWW-Authenticate: Bearer` dit comment s'authentifier, et le corps **ProblemDetail** (RFC 9457) porte un titre, un détail et l'instance demandée. Les refus de sécurité parlent donc la même langue que les erreurs métier.

```java
@Override
public void commence(HttpServletRequest requete, HttpServletResponse reponse,
                     AuthenticationException e) throws IOException {
    reponse.setHeader("WWW-Authenticate", "Bearer");       // dit au client comment s'authentifier
    ecrire(requete, reponse, HttpStatus.UNAUTHORIZED, "authentification requise",
            "un jeton d'acces valide est necessaire");
}

@Override
public void handle(HttpServletRequest requete, HttpServletResponse reponse,
                   org.springframework.security.access.AccessDeniedException e) throws IOException {
    ecrire(requete, reponse, HttpStatus.FORBIDDEN, "acces refuse",
            "vos droits ne permettent pas cette operation");
}
```

## Le pré-vol CORS

Le navigateur n'envoie pas directement une requête portant `Authorization` vers une autre origine : il demande d'abord l'autorisation par un `OPTIONS`.

```bash
echo "Pré-vol CORS, comme le ferait le navigateur depuis $DEV :"
curl -s -i -X OPTIONS "$API/livres" \
     -H "Origin: $DEV" \
     -H "Access-Control-Request-Method: GET" \
     -H "Access-Control-Request-Headers: authorization" \
| grep -iE "^HTTP/|^access-control"
```

<p class="res">Résultat</p>

```text
Pré-vol CORS, comme le ferait le navigateur depuis http://localhost:4200 :
HTTP/1.1 200 
Access-Control-Allow-Origin: http://localhost:4200
Access-Control-Allow-Methods: GET,POST,PUT,DELETE
Access-Control-Allow-Headers: authorization
```

La réponse autorise l'origine `http://localhost:4200`, les méthodes d'écriture et l'en-tête `Authorization`. Sans cela, le navigateur bloquerait l'appel avant même que l'API le voie. Le bean `corsConfigurationSource()`, plus haut dans ce chapitre, fournit ces valeurs.

## Ce que voit l'utilisateur

```bash
echo "Le catalogue Angular, maintenant que json-server a disparu :"
capture erreur-401 ch06/06-erreur-401.png
```

<p class="res">Résultat</p>

```text
Le catalogue Angular, maintenant que json-server a disparu :
message affiché : Catalogue |  | un jeton d'acces valide est necessaire |  | Se connecter
capture : sorties\ch06\06-erreur-401.png
```

<figure><img src="code/bibliotheque-angular/sorties/ch06/06-erreur-401.png" alt="Le catalogue, sans jeton : le détail du 401 et le chemin vers la connexion"><figcaption>Le catalogue, sans jeton : le détail du 401 et le chemin vers la connexion</figcaption></figure>

L'application affiche le `detail` du ProblemDetail, pas un code nu. Le lien « Se connecter » prépare le chapitre suivant.

<div class="box piege" markdown="1">
Piège : 401 n'est pas 403, et CORS n'est pas une sécurité

**401** : je ne sais pas qui vous êtes (jeton absent ou invalide). **403** : je sais qui vous êtes, mais vous n'avez pas le droit. Confondre les deux rend le diagnostic impossible. Et CORS protège le navigateur, pas l'API : `curl` ignore CORS. Seule la vérification du jeton protège réellement les données.
</div>

## Exercices

<div class="box test" markdown="1">
★ Avec `curl`, obtenez un jeton de `koffi` (fonction `jeton koffi`), puis appelez `GET /livres` avec et sans `Authorization`. Quels codes HTTP ?

★★ Appelez `POST /livres` avec le jeton de koffi. Pourquoi 403 et non 401 ?

★★★ Lisez la réponse 401 complète (`curl -s`). Quels champs ProblemDetail sont présents ? Lequel l'application affiche-t-elle ?
</div>

## Mini-projet

Écrivez un script `verifier-api.sh` qui, pour chaque compte (`bibliothecaire`, `awa`, `koffi`), affiche le code d'un `GET`, d'un `POST` et d'un `DELETE` sur `/livres`. Le tableau obtenu résume la matrice des droits.

## À retenir

- Le simulateur et l'API partagent le port 8091 : le front ne change pas.
- L'API est un resource server : chaque requête porte un JWT, vérifié par Spring.
- Sans jeton, 401 ProblemDetail ; avec un jeton sans le rôle, 403.
- CORS autorise le navigateur à appeler une autre origine ; le pré-vol `OPTIONS` précède l'appel réel.

# Le jeton dans chaque requête {.chap7}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire un intercepteur HTTP fonctionnel qui ajoute le jeton aux seuls appels de l'API ;
- autoriser le navigateur à demander un jeton à Keycloak (CORS du fournisseur) ;
- se connecter depuis Angular et constater l'en-tête `Authorization` réel.
</div>

<div class="box clair" markdown="1">
En clair

Un **intercepteur** est une étape entre le client HTTP et le réseau : il voit chaque requête, peut la modifier, puis la laisse partir. Le nôtre ajoute `Authorization: Bearer <jeton>` si un jeton existe **et** si l'adresse visée est celle de l'API. Rien à faire dans les services : tous les appels passent par le client configuré.
</div>

## L'intercepteur

```ts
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
```

La condition `versApi` mérite un détour. En développement, `apiUrl` vaut `http://localhost:8091` : seules les URL qui commencent par cette adresse reçoivent le jeton. En production, `apiUrl` vaut la chaîne vide : l'API est servie par la même origine, et `versApi` reconnaît les chemins relatifs (`/livres`) sans confondre les URL absolues (`http://localhost:8180/...`). L'appel de connexion à Keycloak ne reçoit donc jamais un ancien jeton — ce serait un joli mélange.

## Keycloak autorise le navigateur

Le navigateur appelle directement le point d'émission des jetons, sur une autre origine. Le client Keycloak doit donc lister l'origine de l'application :

```bash
attendre_keycloak
echo "Demande de jeton avec l'origine du navigateur :"
curl -s -i -X POST "$KEYCLOAK/protocol/openid-connect/token" \
     -H "Origin: $DEV" \
     -d grant_type=password -d client_id="$CLIENT" \
     -d username=bibliothecaire -d password=bibliothecaire -d scope=openid \
| grep -iE "^HTTP/|^access-control-allow-origin|^content-type"
```

<p class="res">Résultat</p>

```text
Demande de jeton avec l'origine du navigateur :
HTTP/1.1 200 OK
Access-Control-Allow-Origin: http://localhost:4200
Content-Type: application/json
```

La réponse porte `Access-Control-Allow-Origin: http://localhost:4200` : c'est le `webOrigins` du realm, préparé pour le port du développement et pour celui du jar (chapitre 9).

## Se connecter, puis lire

```bash
echo "Connexion, puis catalogue servi par Spring :"
capture connecte-api ch07/02-connecte.png
```

<p class="res">Résultat</p>

```text
Connexion, puis catalogue servi par Spring :
catalogue via Spring : 5 livres - Candide | Germinal | Les Misérables | L'Étranger | Notre-Dame de Paris
capture : sorties\ch07\02-connecte.png
```

<figure><img src="code/bibliotheque-angular/sorties/ch07/02-connecte.png" alt="Le catalogue, servi par l'API Spring, avec un jeton de bibliothécaire"><figcaption>Le catalogue, servi par l'API Spring, avec un jeton de bibliothécaire</figcaption></figure>

Les données ne viennent plus de `db.json` : elles viennent d'Oracle, à travers JPA, et l'API n'a répondu que parce que la requête portait un jeton valide. Le navigateur a enregistré la requête : on peut lire l'en-tête réellement envoyé.

```bash
echo "En-tête envoyé par l'intercepteur :"
capture entete ch07/03-entete.png
```

<p class="res">Résultat</p>

```text
En-tête envoyé par l'intercepteur :
GET http://localhost:8091/livres
Authorization : Bearer eyJhbGciOiJSUzI1NiIsInR5c... (1074 caractères)
capture : sorties\ch07\03-entete.png
```

Même une fiche, chargée à la demande, est authentifiée :

```bash
echo "La fiche d'un livre, lue authentifiée :"
capture detail-api ch07/04-detail.png
```

<p class="res">Résultat</p>

```text
La fiche d'un livre, lue authentifiée :
L'Étranger | Auteur | Albert Camus | Genre | roman | Année | 1942 | ISBN | 9782070360024 | Retour au catalogue
capture : sorties\ch07\04-detail.png
```

<div class="box piege" markdown="1">
Piège : où garder le jeton, et combien de temps

`sessionStorage` disparaît avec l'onglet et limite l'exposition ; `localStorage` survit plus longtemps mais reste lisible par tout script de la page (XSS). Le jeton expire (`exp`) : l'application ne le rafraîchit pas ici. À l'expiration, l'API répondra 401 et l'écran proposera de se reconnecter. Ne journalisez jamais un jeton : c'est un mot de passe temporaire.
</div>

## Exercices

<div class="box test" markdown="1">
★ Connectez-vous avec `awa`, puis ouvrez la console du navigateur : le jeton apparaît-il dans `sessionStorage` ? Sous quelle clé ?

★★ Testez l'intercepteur avec `HttpTestingController` : un faux `Auth` renvoie un jeton, un `GET` vers l'API doit porter l'en-tête, un `GET` vers Keycloak ne doit pas le porter.

★★★ Faites expirer la session (rechargez après suppression manuelle de la clé) et décrivez le chemin complet : 401, message, lien de connexion, retour à la page demandée.
</div>

## Mini-projet

Ajoutez une déconnexion automatique : un minuteur lit `exp` à la connexion et vide la session à l'échéance, en affichant « session expirée, reconnectez-vous ». Testez avec un jeton de courte durée dans Keycloak.

## À retenir

- Un intercepteur fonctionnel se déclare dans `provideHttpClient(withInterceptors([...]))`.
- On clone la requête (`setHeaders`) au lieu de la modifier.
- Le jeton ne part que vers l'API, jamais vers Keycloak ni vers un autre site.
- Le fournisseur d'identité doit autoriser l'origine du navigateur (`webOrigins`).

# Les rôles, du navigateur au serveur {.chap8}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- montrer les trois barrières d'un même droit : interface, garde, serveur ;
- convertir les rôles Keycloak en autorités Spring ;
- vérifier qu'un adhérent est refusé (403) même avec un jeton valide.
</div>

<div class="box clair" markdown="1">
En clair

Cacher un bouton n'est pas interdire une action. Un droit se défend en **profondeur** : l'interface n'affiche pas ce qui est interdit (confort), la garde empêche de naviguer vers la page (parcours), et le serveur refuse l'appel (sécurité). Les trois s'appuient sur la même information : le rôle porté par le jeton, `BIBLIOTHECAIRE`.
</div>

## Du rôle Keycloak à l'autorité Spring

Keycloak range les rôles dans `realm_access.roles`. Spring attend des autorités, avec le préfixe `ROLE_` pour `hasRole`.

```java
public class ConvertisseurAutorites implements Converter<Jwt, Collection<GrantedAuthority>> {

    private final JwtGrantedAuthoritiesConverter portees = new JwtGrantedAuthoritiesConverter();

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Set<GrantedAuthority> autorites = new LinkedHashSet<>(portees.convert(jwt));
        if (jwt.getClaim("realm_access") instanceof Map<?, ?> realm
                && realm.get("roles") instanceof Collection<?> roles) {
            for (Object role : roles) {
                autorites.add(new SimpleGrantedAuthority("ROLE_" + role));
            }
        }
        return autorites;
    }
}
```

`@PreAuthorize` sur les méthodes d'écriture complète la chaîne (POST et PUT ici ; DELETE suit le même motif) :

```java
@PostMapping
@PreAuthorize("hasRole('BIBLIOTHECAIRE')")
@Transactional
public ResponseEntity<LivreDto> creer(@Valid @RequestBody LivreDto dto) {
    if (livres.existsByIsbn(dto.isbn())) {
        throw new RegleMetierException("un livre avec l'ISBN " + dto.isbn() + " existe déjà");
    }
    Livre livre = livres.save(dto.versEntite());
    return ResponseEntity.created(URI.create("/livres/" + livre.getIsbn())).body(LivreDto.depuis(livre));
}

@PutMapping("/{isbn}")
@PreAuthorize("hasRole('BIBLIOTHECAIRE')")
@Transactional
public LivreDto modifier(@PathVariable String isbn, @Valid @RequestBody LivreDto dto) {
    Livre livre = charger(isbn);
    dto.copierDans(livre);          // entité « gérée » : enregistrée à la fin de la transaction
    return LivreDto.depuis(livre);
}
```

## Les trois barrières en action

Koffi est **adhérent**. Il se connecte : aucun bouton Supprimer, aucun lien Ajouter.

```bash
echo "Koffi (adhérent) se connecte :"
capture koffi ch08/01-koffi.png
```

<p class="res">Résultat</p>

```text
Koffi (adhérent) se connecte :
navigation : Catalogue | koffi | Déconnexion
boutons Supprimer affichés : 0
capture : sorties\ch08\01-koffi.png
```

<figure><img src="code/bibliotheque-angular/sorties/ch08/01-koffi.png" alt="Koffi connecté : ni Ajouter, ni Supprimer"><figcaption>Koffi connecté : ni Ajouter, ni Supprimer</figcaption></figure>

Il tente l'adresse `/ajouter` à la main : la garde le renvoie vers la connexion, qui lui rappelle qu'il est déjà connecté — mais sans le rôle demandé.

```bash
echo "Koffi demande directement /ajouter :"
capture garde-koffi ch08/02-garde.png
```

<p class="res">Résultat</p>

```text
Koffi demande directement /ajouter :
adresse après la garde : http://localhost:4200/#/connexion?retour=%2Fajouter
page affichée : Connexion
navigation : Catalogue | koffi | Déconnexion
capture : sorties\ch08\02-garde.png
```

<figure><img src="code/bibliotheque-angular/sorties/ch08/02-garde.png" alt="La garde refuse le rôle insuffisant, même connecté"><figcaption>La garde refuse le rôle insuffisant, même connecté</figcaption></figure>

Il contourne l'interface et appelle l'API directement : le serveur refuse.

```bash
KOFFI=$(jeton koffi)
echo "POST avec le jeton de koffi (adhérent) :"
curl -s -i -X POST "$API/livres" -H "Authorization: Bearer $KOFFI" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus", "genre": "roman", "annee": 1947}' \
| grep -E "^HTTP/|^Content-Type"
echo
curl -s -X POST "$API/livres" -H "Authorization: Bearer $KOFFI" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus", "genre": "roman", "annee": 1947}' \
| python -c "import sys,json; print(json.dumps(json.load(sys.stdin), indent=2, ensure_ascii=False))"
```

<p class="res">Résultat</p>

```text
POST avec le jeton de koffi (adhérent) :
HTTP/1.1 403 
Content-Type: application/problem+json

{
  "detail": "vos droits ne permettent pas cette operation",
  "instance": "/livres",
  "status": 403,
  "title": "acces refuse"
}
```

Le bibliothécaire, lui, crée un livre dans l'interface :

```bash
echo "Le bibliothécaire crée La Peste dans l'interface :"
capture biblio-cree ch08/04-cree.png
echo
echo "Vérification par l'API :"
curl -s "$API/livres/9782070368228" -H "Authorization: Bearer $(jeton bibliothecaire)" | python -c "import sys,json; d=json.load(sys.stdin); print(d['titre'], '-', d['auteur'])"
```

<p class="res">Résultat</p>

```text
Le bibliothécaire crée La Peste dans l'interface :
ligne créée : La Peste	Albert Camus	1947	Supprimer
capture : sorties\ch08\04-cree.png

Vérification par l'API :
La Peste - Albert Camus
```

Puis le supprime :

```bash
echo "Puis il supprime La Peste :"
capture supprime-api ch08/05-supprime.png
echo
echo "Livres au catalogue : $(curl -s "$API/livres" -H "Authorization: Bearer $(jeton bibliothecaire)" | python -c 'import sys,json; print(len(json.load(sys.stdin)))')"
```

<p class="res">Résultat</p>

```text
Puis il supprime La Peste :
après suppression : 5 livres - Candide | Germinal | Les Misérables | L'Étranger | Notre-Dame de Paris
capture : sorties\ch08\05-supprime.png

Livres au catalogue : 5
```

<div class="box piege" markdown="1">
Piège : un adhérent n'est pas un bibliothécaire

Les comptes `awa` et `koffi` portent ADHERENT, pas BIBLIOTHECAIRE. Un `POST` avec leur jeton donne 403, pas 401 : le jeton est valide, les droits ne suffisent pas. Si votre test échoue avec 401, cherchez le jeton (absent, expiré, mauvais realm) ; avec 403, cherchez le rôle.
</div>

## Exercices

<div class="box test" markdown="1">
★ Avec le jeton de `awa`, appelez `DELETE /livres/9782070360024`. Quel code ? Le livre est-il supprimé ?

★★ Écrivez un test d'intégration Spring (`@SpringBootTest` + `MockMvc`) qui appelle `POST /livres` avec un jeton simulé portant ADHERENT, et attend 403.

★★★ Ajoutez un rôle `GESTIONNAIRE` qui peut modifier (`PUT`) mais pas supprimer. Modifiez le realm, la chaîne et `@PreAuthorize`, puis vérifiez les trois comptes.
</div>

## Mini-projet

Créez une directive `*appSiRole` qui affiche un élément seulement si le jeton porte un rôle donné, et remplacez les `@if (auth.bibliothecaire())` de la liste et de l'en-tête par cette directive.

## À retenir

- Un même droit se défend à trois niveaux : interface, garde, serveur.
- Seul le serveur fait autorité : il vérifie la signature et lit les rôles vérifiés.
- Keycloak publie `realm_access.roles` ; un convertisseur en fait des `ROLE_*`.
- 403 signifie « rôle insuffisant » ; l'interface ne doit jamais être la seule barrière.

# Livrer : le jar qui sert l'application {.chap9}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- construire l'application Angular en mode production ;
- copier les fichiers statiques dans l'API et fabriquer le jar exécutable ;
- servir l'interface et l'API depuis la même origine, et vérifier que l'API reste protégée.
</div>

<div class="box clair" markdown="1">
En clair

En production, inutile de faire tourner deux serveurs : Spring Boot sert les fichiers statiques placés dans `src/main/resources/static`, et l'API sous `/livres`. Le navigateur charge la page et appelle l'API **sur la même origine** : plus de pré-vol CORS pour l'API. Le jar contient tout : code serveur, dépendances, et l'application Angular compilée.
</div>

## Deux environnements

Au chapitre 1, `environment.ts` portait `apiUrl: 'http://localhost:8091'`. La construction de production le remplace par ce fichier :

```ts
export const environment = {
  production: true,
  apiUrl: '',
  keycloakUrl: 'http://localhost:8180/realms/bibliotheque',
};
```

`ng build` (configuration de production par défaut) applique cette substitution :

```json
"fileReplacements": [
  {
    "replace": "src/environments/environment.ts",
    "with": "src/environments/environment.production.ts"
  }
],
```

L'API devient donc un chemin relatif (`/livres`), et l'intercepteur du chapitre 7 le reconnaît sans ambiguïté. Keycloak reste à son adresse absolue : le navigateur lui parle directement.

## Construire, copier, empaqueter

```bash
cd web
npm run build 2>&1 | sed -E 's#^Output location: .*\\web\\#Output location: #'
```

<p class="res">Résultat</p>

```text

> web@0.0.0 build
> ng build

❯ Building...
✔ Building...
Initial chunk files | Names         |  Raw size | Estimated transfer size
main-K7YH6KX4.js    | main          | 275.88 kB |                74.26 kB
styles-ALMOU7XL.css | styles        | 718 bytes |               718 bytes

                    | Initial total | 276.60 kB |                74.98 kB

Lazy chunk files    | Names         |  Raw size | Estimated transfer size
chunk-X-e_IIUc.js   | -             |  47.05 kB |                10.17 kB
chunk-ni4xsbuu.js   | ajouter       |   2.93 kB |                 1.17 kB
chunk-IFEVJH4C.js   | connexion     |   2.54 kB |                 1.15 kB
chunk-CqkoOggD.js   | detail        |   2.21 kB |                 1.08 kB
chunk-CNwcK5oB.js   | liste         |   1.87 kB |               891 bytes
chunk-B9dHqp_S.js   | inconnu       | 482 bytes |               482 bytes

Application bundle generation complete. [1.991 seconds] - 2026-12-07T12:47:45.212Z

Output location: dist\web
```

```bash
rm -rf api/src/main/resources/static
mkdir -p api/src/main/resources/static
cp -r web/dist/web/browser/. api/src/main/resources/static/
echo "Fichiers remis à Spring :"
ls api/src/main/resources/static
```

<p class="res">Résultat</p>

```text
Fichiers remis à Spring :
chunk-B9dHqp_S.js
chunk-CNwcK5oB.js
chunk-CqkoOggD.js
chunk-IFEVJH4C.js
chunk-X-e_IIUc.js
chunk-ni4xsbuu.js
favicon.ico
index.html
main-K7YH6KX4.js
styles-ALMOU7XL.css
```

```bash
cd api
./mvnw -B -q -DskipTests package
ls -lh target/*.jar | awk '{print $5, $9}'
```

<p class="res">Résultat</p>

```text
66M target/bibliotheque-angular-0.0.1-SNAPSHOT.jar
```

Le jar embarque les fichiers de `static/` : à l'exécution, Tomcat les sert avant tout contrôleur. Le lancement doit fournir l'adresse d'Oracle : le module Docker Compose de Spring ne s'active pas dans un jar empaqueté.

```bash
arreter_api
demarrer_jar
echo "Le jar répond ; santé : $(curl -s "$API/actuator/health/readiness" | python -c 'import sys,json; print(json.load(sys.stdin)["status"])')"
```

<p class="res">Résultat</p>

```text
Le jar répond ; santé : UP
```

## Vérifier l'ensemble

```bash
echo "Page d'accueil servie par Spring :"
curl -s -o /dev/null -w "GET /       -> HTTP %{http_code}\n" "$API/"
curl -s "$API/" | grep -o "<title>[^<]*</title>"
echo
echo "L'API, elle, reste protégée :"
curl -s -o /dev/null -w "GET /livres -> HTTP %{http_code}\n" "$API/livres"
```

<p class="res">Résultat</p>

```text
Page d'accueil servie par Spring :
GET /       -> HTTP 200
<title>Bibliothèque</title>

L'API, elle, reste protégée :
GET /livres -> HTTP 401
```

La page d'accueil est publique (c'est l'application), mais `/livres` sans jeton reste 401 : servir l'interface n'ouvre pas les données. Dans le navigateur, la connexion passe par Keycloak (origine 8091 autorisée), puis le catalogue s'affiche depuis Oracle.

```bash
echo "L'application complète, servie par le jar sur le port 8091 :"
capture livre ch09/06-spa.png
```

<p class="res">Résultat</p>

```text
L'application complète, servie par le jar sur le port 8091 :
application servie par Spring : 5 livres - Candide | Germinal | Les Misérables | L'Étranger | Notre-Dame de Paris
capture : sorties\ch09\06-spa.png
```

<figure><img src="code/bibliotheque-angular/sorties/ch09/06-spa.png" alt="L'application complète, servie par le jar sur le port 8091"><figcaption>L'application complète, servie par le jar sur le port 8091</figcaption></figure>

<div class="box piege" markdown="1">
Piège : trois réglages que le jar ne devine pas

1. **La base** : sans `SPRING_DATASOURCE_URL`, le jar cherche une base par défaut et échoue. L'atelier passe l'URL d'Oracle, le compte et le mot de passe par l'environnement (voir `lancer.py`, mode `jar`).
2. **Keycloak** : le jar valide les jetons auprès de `http://localhost:8180/realms/bibliotheque`. Si Keycloak est arrêté, la connexion échoue même si l'API tourne.
3. **Les fichiers statiques** : ils sont copiés **avant** `mvn package`. Reconstruire l'interface sans recopier ni repaqueter laisse l'ancienne version dans le jar.
</div>

## Exercices

<div class="box test" markdown="1">
★ Pourquoi `apiUrl` vaut-il la chaîne vide en production ? Que se passerait-il avec `http://localhost:8091` ?

★★ Servez l'application sur un autre port (par exemple 8099) en changeant `server.port`, et vérifiez que la connexion fonctionne toujours. Pourquoi l'origine 8099 doit-elle être ajoutée à Keycloak ?

★★★ Appelez `POST /actuator/shutdown` sans jeton, puis avec le jeton du bibliothécaire. Pourquoi ce point est-il protégé par un rôle ?
</div>

## Mini-projet

Écrivez un `Dockerfile` à deux étapes : la première construit l'interface et le jar (Node puis Maven), la seconde ne garde que le jar et un JRE 17. Lancez le conteneur avec Oracle et Keycloak sur le réseau Docker, et vérifiez le catalogue.

## À retenir

- `ng build` produit `dist/web/browser` ; on le copie dans `api/src/main/resources/static`.
- Le jar sert l'interface et l'API depuis la même origine ; CORS ne concerne plus l'API.
- L'intercepteur distingue les chemins relatifs de l'API et les URL absolues de Keycloak.
- Un jar a besoin qu'on lui donne la base ; Keycloak doit tourner pour que la connexion marche.

# Annexe A — Corrigés des exercices et des mini-projets

Les corrigés donnent la piste et le point délicat ; les mini-projets se vérifient en exécutant, pas en recopiant.

## Chapitre 0

★ Les deux fournisseurs globaux communs sont le **routeur** (`provideRouter`) et le **client HTTP** (`provideHttpClient`), auxquels s'ajoute l'écoute des erreurs globales du navigateur.

★★ Une constante `VERSION = '1.0'` dans `core/version.ts`, importée et exposée par un champ `readonly version = VERSION`, puis affichée dans l'en-tête avec `{{ version }}`.

★★★ Le `#` place la route dans le **fragment** de l'URL : le serveur ne reçoit que `/`, et le routeur Angular lit `#/livres`. Sans `withHashLocation`, il faudrait configurer le serveur pour renvoyer `index.html` sur toutes les routes inconnues (réécriture côté serveur), sinon un rechargement sur `/livres/123` donnerait 404.

## Chapitre 1

★ `{{ livres.liste().length }} livres` sous le titre.

★★ Un signal `recherche` lié à un `<input>` et un `computed` qui filtre `livres.liste()` sur le titre, affiché par un `@for` sur le résultat.

★★★

```ts
export function messageErreur(e: HttpErrorResponse): string {
  if (e.status === 0) return "l'API ne répond pas";
  if (e.error?.detail) return e.error.detail;
  if (e.status >= 500) return `le serveur a échoué (${e.status})`;
  return `erreur ${e.status}`;
}
```

## Chapitre 2

★ Route `{ path: 'apropos', loadComponent: () => import('./pages/apropos').then((m) => m.Apropos) }` et lien `routerLink="/apropos"`.

★★ Pour `/livres/123/auteur` aucune ambiguïté ; pour une adresse à un seul segment (`/livres/auteur`), `livres/:isbn` capturerait `auteur` si elle était déclarée avant. Angular prend la **première** route qui correspond : la plus spécifique d'abord, la générique ensuite.

★★★ json-server répond 404 pour un identifiant inconnu, avec un corps vide : `messageErreur` retombe sur « erreur 404 ». L'API Spring, elle, renvoie un ProblemDetail (`detail` explicite), donc un message lisible ; c'est l'un des gains de la partie 2.

## Chapitre 3

★ Awa voit le catalogue et les fiches, mais ni Ajouter ni Supprimer ; la navigation affiche son compte et Déconnexion. La garde exige `BIBLIOTHECAIRE`, absent de son jeton.

★★

```ts
const contenu = this.contenu();
if (contenu?.exp) {
  console.log('expire le', new Date(contenu.exp * 1000).toLocaleString('fr-FR'));
}
```

★★★

```ts
export const authentifie: CanActivateFn = (_route, etat) => {
  const auth = inject(Auth);
  const router = inject(Router);
  return auth.compte() ? true : router.createUrlTree(['/connexion'], { queryParams: { retour: etat.url } });
};
```

Anonyme : redirection. koffi et bibliothécaire : accès.

## Chapitre 4

★ Ajoutez `editeur: ['']` au groupe, un `<input formControlName="editeur">`, et affichez `livre.editeur` sur la fiche (champ facultatif : `Livre` accepte `editeur?: string`).

★★ `genre: ['', Validators.required]` et un message sous le `select`. À la soumission vide, le formulaire est invalide : `markAllAsTouched()` affiche aussi l'erreur du genre.

★★★ Un signal `confirmation` dans le service `Livres`, posé par `creer`, lu par la liste, effacé par `setTimeout`. Le service survit à la navigation ; un signal de composant ne survivrait pas.

## Chapitre 5

★ `expect(livres.liste()).toEqual([]);` avant tout chargement.

★★

```ts
it('ajoute le livre créé', () => {
  livres.creer(CAMUS).subscribe();
  http.expectOne({ method: 'POST', url: 'http://localhost:8091/livres' }).flush(CAMUS);
  expect(livres.liste()).toEqual([CAMUS]);
});
```

★★★

```ts
it('redirige un anonyme vers la connexion', () => {
  TestBed.configureTestingModule({
    providers: [provideRouter(routes), { provide: Auth, useValue: { bibliothecaire: () => false } }],
  });
  const resultat = TestBed.runInInjectionContext(() =>
    bibliothecaire({} as ActivatedRouteSnapshot, { url: '/ajouter' } as RouterStateSnapshot));
  expect(resultat).not.toBe(true);
  expect(String(resultat)).toContain('/connexion');
});
```

## Chapitre 6

★ Sans jeton : 401. Avec le jeton de koffi : 200 (la lecture est ouverte à tout compte authentifié).

★★ Le jeton est valide (Keycloak l'a signé, l'API l'a vérifié) : l'identité est connue, donc pas 401. Le rôle BIBLIOTHECAIRE manque, donc 403.

★★★ Champs `type`, `title`, `status`, `detail`, `instance` ; l'application affiche `detail`.

## Chapitre 7

★ Clé `jeton`, valeur JWT complète (`eyJ...`). Elle disparaît à la fermeture de l'onglet.

★★

```ts
TestBed.configureTestingModule({
  providers: [
    provideHttpClient(withInterceptors([jeton])), provideHttpClientTesting(),
    { provide: Auth, useValue: { jeton: () => 'abc' } },
  ],
});
const http = TestBed.inject(HttpClient);
const controleur = TestBed.inject(HttpTestingController);
http.get('http://localhost:8091/livres').subscribe();
controleur.expectOne('http://localhost:8091/livres').request.headers.get('Authorization') === 'Bearer abc';
http.get('http://localhost:8180/realms/bibliotheque/protocol/openid-connect/token').subscribe();
expect(controleur.expectOne((r) => r.url.includes('8180')).request.headers.has('Authorization')).toBe(false);
```

★★★ Le 401 produit le message du ProblemDetail et le lien ; la garde a mémorisé `retour`, et la connexion ramène à la page initialement demandée.

## Chapitre 8

★ 403 ; le livre reste. Le rôle ADHERENT ne permet pas les écritures.

★★ Un test `@SpringBootTest` + `MockMvc` avec `jwt()` portant `realm_access` ADHERENT attend `status().isForbidden()`.

★★★ Ajoutez GESTIONNAIRE au realm, à l'utilisateur de test, au convertisseur (automatique), puis `@PreAuthorize("hasAnyRole('BIBLIOTHECAIRE','GESTIONNAIRE')")` sur `modifier` uniquement ; `supprimer` reste réservé.

## Chapitre 9

★ Une chaîne vide fait appeler `/livres` sur l'origine de la page : même origine, pas de pré-vol, et un seul serveur à déployer. Avec `http://localhost:8091`, un navigateur distant appellerait sa propre machine et échouerait.

★★ Il faut ajouter `http://localhost:8099` à `webOrigins` du client Keycloak, car le navigateur demande le jeton depuis cette origine-là.

★★★ Sans jeton : 401. Avec le jeton du bibliothécaire : 200 et l'application s'arrête. Ce point arrête le serveur : le laisser ouvert permettrait à n'importe qui de couper la production.

# Annexe B — Aide-mémoire : commandes, ports, syntaxe Angular

## Commandes de l'atelier

| Commande | Effet |
|---|---|
| `python lancer.py mock` | json-server sur 8091 (partie 1) |
| `python lancer.py web` | `ng serve` sur 4200 |
| `python lancer.py api` | API Spring (Oracle et Keycloak via compose) |
| `python lancer.py jar` | le jar empaqueté, avec l'URL d'Oracle |
| `python executer.py ch03 ch04` | exécute des chapitres, écrit `sorties/` |
| `python sources-angular/assemble.py sources-angular/angular.src.md angular.md` | remplit les marqueurs |
| `python build.py angular.md Angular_et_Spring_Boot.pdf` | construit le PDF |

Les fonctions de `outils.sh` : `demarrer_mock`, `demarrer_web`, `demarrer_keycloak`, `demarrer_oracle`, `demarrer`, `demarrer_jar`, `arreter_mock`, `arreter_web`, `arreter_api`, `attendre_keycloak`, `jeton COMPTE`, `journal MOTIF`, `capture SCENARIO FICHIER`.

## Ports

| Port | Service |
|---|---|
| 4200 | serveur de développement Angular |
| 8091 | API simulée, API Spring, jar |
| 8180 | Keycloak, realm `bibliotheque` |
| 1523 | Oracle (Docker Compose) |

## Syntaxe Angular 22 employée

| Élément | Exemple |
|---|---|
| Composant autonome | `@Component({ selector, imports, templateUrl })` |
| Signal | `readonly liste = signal<Livre[]>([])` |
| Signal dérivé | `readonly bibliothecaire = computed(() => ...)` |
| Entrée obligatoire | `readonly isbn = input.required<string>()` |
| Condition | `@if (x(); as valeur) { ... } @else { ... }` |
| Boucle | `@for (l of liste(); track l.isbn) { ... } @empty { ... }` |
| Variable locale | `@let vue = etat();` (avant tout usage) |
| Formulaire | `fb.nonNullable.group({ isbn: ['', Validators.required] })` |
| Observable vers signal | `toSignal(source, { initialValue })` |
| Garde | `CanActivateFn` renvoyant `true` ou `router.createUrlTree(...)` |
| Intercepteur | `HttpInterceptorFn` avec `requete.clone({ setHeaders })` |
| Route paresseuse | `loadComponent: () => import('./pages/liste').then((m) => m.Liste)` |

## Points clés de Keycloak et de l'API

| Élément | Valeur |
|---|---|
| Realm | `bibliotheque` |
| Client public | `bibliotheque-api` |
| Jeton | `POST /realms/bibliotheque/protocol/openid-connect/token` |
| Flux d'atelier | `grant_type=password`, `client_id`, `username`, `password`, `scope=openid` |
| Rôles | `BIBLIOTHECAIRE`, `ADHERENT` (claim `realm_access.roles`) |
| Comptes | `bibliothecaire` / `bibliothecaire`, `awa` / `awa`, `koffi` / `koffi` |
| API | `GET/POST /livres`, `GET/PUT/DELETE /livres/{isbn}` |
| Santé | `GET /actuator/health/readiness` (public) |
| Arrêt | `POST /actuator/shutdown` (rôle BIBLIOTHECAIRE) |

## Codes HTTP à ne pas confondre

| Code | Sens | Cause fréquente |
|---|---|---|
| 401 | non authentifié | jeton absent, expiré, mauvaise signature/realm |
| 403 | authentifié, non autorisé | rôle manquant |
| 404 | ressource absente | ISBN inconnu (ProblemDetail côté Spring) |
| 0 (Angular) | pas de réponse | serveur arrêté, port faux, réseau |

# Annexe C — Sources

- **Angular**, documentation officielle — composants, signaux, routeur, formulaires, HTTP, tests : <https://angular.dev>.
- **Spring Boot**, référence — application, servlet, actuator, empaquetage : <https://docs.spring.io/spring-boot/reference/>.
- **Spring Security**, référence — resource server JWT, `@PreAuthorize`, CORS : <https://docs.spring.io/spring-security/reference/>.
- **Keycloak**, documentation — realms, clients, rôles, flux OAuth2/OpenID Connect : <https://www.keycloak.org/documentation>.
- **json-server**, dépôt et documentation — API REST simulée à partir d'un fichier JSON : <https://github.com/typicode/json-server>.
- **Playwright for Python**, documentation — pilotage du navigateur, captures : <https://playwright.dev/python/>.
- **RFC 7519**, JSON Web Token : <https://www.rfc-editor.org/rfc/rfc7519>.
- **RFC 9457**, Problem Details for HTTP APIs : <https://www.rfc-editor.org/rfc/rfc9457>.
- **RFC 8414**, OAuth 2.0 Authorization Server Metadata (le suffixe `/.well-known/openid-configuration`) : <https://www.rfc-editor.org/rfc/rfc8414>.
- Duldulao, Devlin Basilan. *Spring Boot and Angular*. Le couple front/back de ce livre a inspiré le découpage de ce tome ; aucun texte, exemple ni jeu de données n'en est reproduit : l'application, l'API et les données sont celles de la série.
- Les tomes de la série *COMPLETE_INTRODUCTION_JAVA_EE* : *Spring Boot* (tome 10) pour l'API, *Sécurité* (tome 15) pour Keycloak et les jetons, *JPA* (tome 6) pour Oracle.

