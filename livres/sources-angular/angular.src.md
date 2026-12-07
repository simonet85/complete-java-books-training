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

@@cmd ch00/01-versions@@

La CLI affiche la version d'Angular, celle du compilateur TypeScript et celle de Node. Le numéro de Node compte : Angular 22 exige Node 22 ou plus.

## Ce que contient le projet

@@cmd ch00/02-structure@@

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

@@sh ch00/01-versions@@

```bash
cd web
npm install
```

Le premier `npm install` télécharge Angular et ses outils (quelques minutes). Ensuite, refaites l'inventaire :

@@sh ch00/02-structure@@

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

@@file json web/db.json@@

Cinq livres, un identifiant naturel — l'ISBN — déclaré à json-server par l'option `--id isbn`. Les ISBN sont des données d'atelier ; les titres sont des œuvres du domaine public.

## Le modèle et le service

Le modèle est une interface TypeScript, sans code :

@@file ts web/src/app/core/livre.ts@@

Le service centralise les appels HTTP et l'état. Il utilise trois **signaux** : `liste` (les livres), `chargement` (un booléen pour l'écran) et `erreur` (un message). Les composants lisent ces signaux ; quand un signal change, Angular rafraîchit les endroits qui l'affichent.

@@frag ts web/src/app/core/livres.ts|@Injectable|EOF@@

L'adresse vient de l'environnement :

@@file ts web/src/environments/environment.ts@@

`charger()` s'abonne à l'observable du client HTTP. `creer()` et `supprimer()` renvoient l'observable au composant et mettent à jour la liste locale avec `tap` : l'écran réagit sans recharger. `messageErreur` traduit une panne réseau (`status 0`) en phrase claire, sinon préfère le champ `detail` des erreurs Spring (format RFC 9457) au code brut.

## Le premier écran

@@file ts web/src/app/pages/liste.ts@@

@@file html web/src/app/pages/liste.html@@

Le template enchaîne les cas : chargement, erreur, sinon tableau. `@for` exige un `track` — ici l'ISBN, stable — et prévoit `@empty`. Le bouton Supprimer n'apparaît que pour un bibliothécaire : la condition sera utile au chapitre 3.

## Lancer le simulateur et l'application

@@cmd ch01/01-mock@@

Le service Angular interroge `http://localhost:8091/livres`, et json-server répond. Le serveur de développement, lui, écoute sur 4200 :

@@cmd ch01/02-dev@@

@@img code/bibliotheque-angular/sorties/ch01/03-catalogue.png|Le catalogue, servi par json-server sur le port de l'API@@

## Quand l'API ne répond pas

Coupons le simulateur : le navigateur reçoit une erreur réseau, pas un code HTTP. L'écran doit le dire.

@@cmd ch01/03-erreur@@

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

@@file ts web/src/app/app.routes.ts@@

`''` redirige vers `livres` ; `livres/:isbn` capture le paramètre ; `ajouter` porte une garde (chapitre 3) ; `**` attrape tout le reste. La configuration globale active deux options décisives :

@@file ts web/src/app/app.config.ts@@

`withHashLocation()` produit les URL en `#/...` ; `withComponentInputBinding()` transforme les paramètres de route en entrées du composant. Le client HTTP reçoit l'intercepteur `jeton` — vide pour l'instant, utile au chapitre 7.

## Recevoir l'ISBN

@@frag ts web/src/app/pages/detail.ts|interface Etat|EOF@@

`input.required<string>()` déclare une entrée obligatoire, remplie automatiquement par le routeur grâce au binding. Le composant ne s'abonne pas à la main : `toSignal` transforme le flux en signal, `switchMap` annule la requête précédente si l'URL change, `catchError` transforme l'échec en état affichable, `startWith` fournit l'état initial.

@@file html web/src/app/pages/detail.html@@

<div class="box piege" markdown="1">
Piège : l'ordre des `@let`

Un `@let` se lit avant d'être défini ? Non : le compilateur refuse (`NG8016`). Placez toujours la déclaration **avant** son premier usage — ici `@let vue = etat();` en première ligne. L'erreur est explicite dans la console de compilation : lisez-la au lieu de renommer au hasard.
</div>

## La coquille et la page inconnue

@@file html web/src/app/app.html@@

@@file ts web/src/app/pages/inconnu.ts@@

## TP guidé

@@cmd ch02/01-detail@@

@@img code/bibliotheque-angular/sorties/ch02/01-detail.png|La fiche, atteinte par son ISBN dans l'URL@@

@@cmd ch02/02-inconnu@@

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

@@frag json api/keycloak/realm-bibliotheque.json|"roles"|"users"@@

Trois comptes : `bibliothecaire` (rôle BIBLIOTHECAIRE), `awa` et `koffi` (rôle ADHERENT). Le client, enfin :

@@frag json api/keycloak/realm-bibliotheque.json|"clients"|EOF@@

Le client public `bibliotheque-api` autorise le **flux mot de passe direct** (`directAccessGrantsEnabled`) : l'application envoie le compte et le mot de passe, et reçoit un jeton. Ce flux est commode pour un atelier, interdit en pratique pour une vraie application (voir le Piège).

@@cmd ch03/01-keycloak@@

@@cmd ch03/02-jetons@@

Chaque jeton porte son rôle. Le script décode la partie centrale en base64, exactement comme le fera l'application.

## Le service d'authentification

@@frag ts web/src/app/core/auth.ts|@Injectable|EOF@@

Le jeton est gardé dans `sessionStorage` : il survit au rechargement de l'onglet et disparaît à sa fermeture. `contenu()` décode la partie centrale du JWT : il remplace les caractères URL-safe, complète le remplissage, puis `atob`. `compte`, `roles` et `bibliothecaire` sont des signaux dérivés (`computed`).

<div class="box piege" markdown="1">
Piège : décoder un JWT ne le vérifie pas

N'importe qui peut fabriquer un contenu qui annonce « BIBLIOTHECAIRE ». Décoder sert à **afficher** (nom, rôle, menus) ; seule la vérification de signature côté serveur fait **autorité**. D'où la règle de la partie 2 : chaque appel porte le jeton, et l'API décide.

Le flux mot de passe direct, de plus, expose le mot de passe à l'application. Une application réelle utilise le flux **code d'autorisation avec PKCE** : le navigateur est redirigé vers Keycloak, qui ne rend qu'un code. Faire simple en atelier ne dispense pas de le dire.
</div>

## La garde et la page de connexion

@@file ts web/src/app/core/bibliothecaire.ts@@

La garde est une **fonction** : elle injecte les services et renvoie soit `true`, soit un arbre d'URL vers la connexion, en mémorisant l'adresse demandée dans `retour`. L'utilisateur revient donc là où il voulait aller après s'être connecté.

@@frag ts web/src/app/pages/connexion.ts|readonly retour|EOF@@

@@file html web/src/app/pages/connexion.html@@

## TP guidé

Sans jeton, l'adresse `/ajouter` redirige :

@@cmd ch03/03-garde@@

@@img code/bibliotheque-angular/sorties/ch03/03-garde.png|La garde renvoie vers la connexion, avec l'adresse de retour@@

Connectons le bibliothécaire (`bibliothecaire` / `bibliothecaire`) :

@@cmd ch03/04-connexion@@

@@img code/bibliotheque-angular/sorties/ch03/04-connecte.png|Connecté : compte, boutons de suppression et lien Ajouter@@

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

@@frag ts web/src/app/pages/ajouter.ts|readonly formulaire|EOF@@

Cinq champs. L'ISBN doit compter exactement treize chiffres (`pattern`) ; l'année est bornée à 1500–2100. `nonNullable.group` rend `getRawValue()` directement envoyable. À la soumission, deux barrières : si le formulaire est invalide, on marque tout comme touché et on s'arrête ; sinon on appelle le service, et on navigue vers la liste en cas de succès. L'erreur du serveur (doublon d'ISBN, refus) s'affiche dans le signal `erreur`.

Chaque champ suit le même schéma — un libellé, la saisie, le message conditionnel :

@@frag html web/src/app/pages/ajouter.html|  <label>|  <label>@@

Le motif se répète pour le titre, l'auteur, le genre et l'année.

## TP guidé

Soumettre un formulaire vide :

@@cmd ch04/01-vide@@

@@img code/bibliotheque-angular/sorties/ch04/01-vide.png|Les cinq messages de validation, en français@@

Créer un livre :

@@cmd ch04/02-cree@@

Puis le supprimer :

@@cmd ch04/03-supprime@@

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

@@frag ts web/src/app/core/livres.spec.ts|it('charge le catalogue|it('retire de la liste@@

Deux tests : le chargement remplit la liste ; une panne réseau affiche « l'API ne répond pas ». Le troisième, dans le fichier, vérifie qu'une suppression retire la ligne. `provideHttpClientTesting()` remplace le vrai client ; `afterEach` vérifie qu'aucune requête n'est restée sans réponse.

## Tester le composant

@@frag ts web/src/app/app.spec.ts|describe('App'|EOF@@

TestBed crée le composant racine avec ses dépendances. Le second test vérifie qu'un visiteur anonyme ne voit pas le lien Ajouter : une règle d'interface, testée comme du code.

## Exécuter les tests

@@cmd ch05/01-tests@@

## Construire pour la production

@@cmd ch05/02-build@@

@@cmd ch05/03-dist@@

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

@@cmd ch06/01-arret-mock@@

L'API a besoin d'Oracle pour les données, et de Keycloak pour vérifier les jetons. Spring Boot ne démarre Docker Compose que si le projet n'est pas déjà lancé ; Oracle ayant été démarré à part, le script démarre aussi Keycloak et attend les deux :

@@cmd ch06/02-conteneurs@@

Puis l'application Spring démarre en arrière-plan, et le banc attend sa sonde de disponibilité :

@@cmd ch06/03-api@@

Le journal confirme Tomcat sur 8091 ; `actuator/health/readiness` répond `UP` quand l'application est prête à servir.

## La chaîne de sécurité

@@frag java api/src/main/java/fr/exemple/bibliotheque/securite/SecuriteConfiguration.java|@Bean\n    SecurityFilterChain chaine|    /**@@

Trois idées à retenir. D'abord, les **fichiers statiques** et la **sonde de santé** sont publics : le reste ne l'est pas. Ensuite, les écritures (`POST`, `PUT`, `DELETE`) et les membres exigent le rôle BIBLIOTHECAIRE au niveau de la chaîne, et `@PreAuthorize` affinera au niveau des méthodes. Enfin, `oauth2ResourceServer` fait vérifier chaque JWT par l'API elle-même, avec l'adresse du realm comme seule configuration. Les origines admises par le navigateur viennent d'un second bean :

@@frag java api/src/main/java/fr/exemple/bibliotheque/securite/SecuriteConfiguration.java|@Bean\n    CorsConfigurationSource corsConfigurationSource|    private JwtAuthenticationConverter@@

## Sans jeton : 401

@@cmd ch06/04-anonyme@@

Deux en-têtes comptent : `WWW-Authenticate: Bearer` dit comment s'authentifier, et le corps **ProblemDetail** (RFC 9457) porte un titre, un détail et l'instance demandée. Les refus de sécurité parlent donc la même langue que les erreurs métier.

@@frag java api/src/main/java/fr/exemple/bibliotheque/securite/RefusSecurite.java|    @Override|\n    private void ecrire@@

## Le pré-vol CORS

Le navigateur n'envoie pas directement une requête portant `Authorization` vers une autre origine : il demande d'abord l'autorisation par un `OPTIONS`.

@@cmd ch06/05-cors@@

La réponse autorise l'origine `http://localhost:4200`, les méthodes d'écriture et l'en-tête `Authorization`. Sans cela, le navigateur bloquerait l'appel avant même que l'API le voie. Le bean `corsConfigurationSource()`, plus haut dans ce chapitre, fournit ces valeurs.

## Ce que voit l'utilisateur

@@cmd ch06/06-erreur@@

@@img code/bibliotheque-angular/sorties/ch06/06-erreur-401.png|Le catalogue, sans jeton : le détail du 401 et le chemin vers la connexion@@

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

@@file ts web/src/app/core/jeton.ts@@

La condition `versApi` mérite un détour. En développement, `apiUrl` vaut `http://localhost:8091` : seules les URL qui commencent par cette adresse reçoivent le jeton. En production, `apiUrl` vaut la chaîne vide : l'API est servie par la même origine, et `versApi` reconnaît les chemins relatifs (`/livres`) sans confondre les URL absolues (`http://localhost:8180/...`). L'appel de connexion à Keycloak ne reçoit donc jamais un ancien jeton — ce serait un joli mélange.

## Keycloak autorise le navigateur

Le navigateur appelle directement le point d'émission des jetons, sur une autre origine. Le client Keycloak doit donc lister l'origine de l'application :

@@cmd ch07/01-jeton-cors@@

La réponse porte `Access-Control-Allow-Origin: http://localhost:4200` : c'est le `webOrigins` du realm, préparé pour le port du développement et pour celui du jar (chapitre 9).

## Se connecter, puis lire

@@cmd ch07/02-connexion@@

@@img code/bibliotheque-angular/sorties/ch07/02-connecte.png|Le catalogue, servi par l'API Spring, avec un jeton de bibliothécaire@@

Les données ne viennent plus de `db.json` : elles viennent d'Oracle, à travers JPA, et l'API n'a répondu que parce que la requête portait un jeton valide. Le navigateur a enregistré la requête : on peut lire l'en-tête réellement envoyé.

@@cmd ch07/03-entete@@

Même une fiche, chargée à la demande, est authentifiée :

@@cmd ch07/04-detail@@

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

@@frag java api/src/main/java/fr/exemple/bibliotheque/securite/ConvertisseurAutorites.java|public class ConvertisseurAutorites|EOF@@

`@PreAuthorize` sur les méthodes d'écriture complète la chaîne (POST et PUT ici ; DELETE suit le même motif) :

@@frag java api/src/main/java/fr/exemple/bibliotheque/livre/LivreController.java|    @PostMapping|\n    @DeleteMapping@@

## Les trois barrières en action

Koffi est **adhérent**. Il se connecte : aucun bouton Supprimer, aucun lien Ajouter.

@@cmd ch08/01-koffi@@

@@img code/bibliotheque-angular/sorties/ch08/01-koffi.png|Koffi connecté : ni Ajouter, ni Supprimer@@

Il tente l'adresse `/ajouter` à la main : la garde le renvoie vers la connexion, qui lui rappelle qu'il est déjà connecté — mais sans le rôle demandé.

@@cmd ch08/02-garde@@

@@img code/bibliotheque-angular/sorties/ch08/02-garde.png|La garde refuse le rôle insuffisant, même connecté@@

Il contourne l'interface et appelle l'API directement : le serveur refuse.

@@cmd ch08/03-refus@@

Le bibliothécaire, lui, crée un livre dans l'interface :

@@cmd ch08/04-cree@@

Puis le supprime :

@@cmd ch08/05-supprime@@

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

@@file ts web/src/environments/environment.production.ts@@

`ng build` (configuration de production par défaut) applique cette substitution :

@@frag json web/angular.json|"fileReplacements"|"budgets"@@

L'API devient donc un chemin relatif (`/livres`), et l'intercepteur du chapitre 7 le reconnaît sans ambiguïté. Keycloak reste à son adresse absolue : le navigateur lui parle directement.

## Construire, copier, empaqueter

@@cmd ch09/01-build@@

@@cmd ch09/02-copier@@

@@cmd ch09/03-package@@

Le jar embarque les fichiers de `static/` : à l'exécution, Tomcat les sert avant tout contrôleur. Le lancement doit fournir l'adresse d'Oracle : le module Docker Compose de Spring ne s'active pas dans un jar empaqueté.

@@cmd ch09/04-jar@@

## Vérifier l'ensemble

@@cmd ch09/05-accueil@@

La page d'accueil est publique (c'est l'application), mais `/livres` sans jeton reste 401 : servir l'interface n'ouvre pas les données. Dans le navigateur, la connexion passe par Keycloak (origine 8091 autorisée), puis le catalogue s'affiche depuis Oracle.

@@cmd ch09/06-spa@@

@@img code/bibliotheque-angular/sorties/ch09/06-spa.png|L'application complète, servie par le jar sur le port 8091@@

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

