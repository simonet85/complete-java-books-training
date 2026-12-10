% Flutter et Dart
<style>
html { font-size: 9.8pt; line-height: 1.37; }
/* propre à la série : étiquette « Résultat », sorties et captures de téléphone */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: auto; page-break-inside: auto; }
.hl { break-inside: auto; page-break-inside: auto; }
.hl pre { font-size: 8.1pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.3pt; line-height: 1.24; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
table { break-inside: avoid; }
figure.schema { margin: 2mm 0 4mm; }
figure img { max-height: 135mm; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Flutter<br>et Dart</div>
  <div class="s">Une application mobile pour la bibliothèque :<br>Dart 3, Material 3, HTTP, états, tests, build web et Android</div>
  <div class="rule"></div>
  <div class="m">Flutter 3.50 · Dart 3.14 · Material 3 · API JSON · Android 36 · Keycloak · Edge · Playwright<br>Projet fil rouge : catalogue, fiche, emprunts, notifications, livraison, cibles réelles</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le trente et unième de la série. Il construit une **application mobile** pour le fil rouge de la bibliothèque : consulter le catalogue, ouvrir une fiche, emprunter un livre, voir ses prêts, ses pénalités et ses notifications. L'application est écrite en **Flutter** et **Dart 3**, parle à l'**API JSON** du tome 10, et se livre comme un build web que l'on peut ouvrir dans un navigateur.

Le parcours suit une seule application, en onze chapitres. Les trois premiers posent l'atelier et le langage ; le chapitre 2 audite une version **volontairement imparfaite** et la reprend ; les chapitres 3 à 5 construisent le modèle, le client HTTP et les premiers écrans ; les chapitres 6 et 7 ajoutent l'emprunt, le retour et la veille ; les chapitres 8 et 9 mesurent la qualité et livrent le build ; le chapitre 10 branche la même application sur l'**API Spring sécurisée** du tome 15, sur **Keycloak** et sur un **émulateur Android**, captures à l'appui.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Chaque résultat a été obtenu, pas imaginé

Toutes les commandes du livre ont été exécutées sur l'atelier décrit au chapitre 0, et chaque bloc **Résultat** est leur sortie réelle. Les captures d'écran web sont prises par Playwright sur l'application qui tourne réellement ; celles du chapitre 10 sont prises sur l'émulateur Android par `adb exec-out screencap`. Chez vous, les durées, les tailles et les numéros de build différeront : les versions, les compteurs et les comportements sont reproductibles.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Windows 11, Git Bash, Python 3.12, Flutter 3.50 (Dart 3.14) et Edge. Le SDK Flutter est dans `C:\tools\flutter` ; le script `outils.sh` l'ajoute au `PATH` s'il manque. Les chapitres 0 à 9 se prouvent par le **build web**, piloté par Playwright. Le chapitre 10 ajoute trois services : Docker Desktop, l'API Spring sécurisée du tome 15 avec Keycloak et Oracle, et un **émulateur Android** (SDK 36, AVD `demo36`). Visual Studio manque toujours : la cible Windows de bureau reste non mesurée, et le livre ne prétend pas le contraire.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Installation et langage</p>
<p><span class="n">0</span>L'atelier : Flutter 3.50, Dart 3.14 et le projet</p>
<p><span class="n">1</span>Dart 3 : collections, motifs, asynchronisme</p>
<p><span class="n">2</span>L'application d'avant : mesurée, puis reprise</p>
<p class="tp-part">Modèle et données</p>
<p><span class="n">3</span>Du JSON au modèle : valider, dater, formater</p>
<p><span class="n">4</span>L'API et son client : HTTP, erreurs, conflits</p>
<p class="tp-part">Écrans et gestes</p>
<p><span class="n">5</span>Le premier écran : catalogue, fiche, recherche</p>
<p><span class="n">6</span>Emprunter : un geste, trois états synchronisés</p>
<p><span class="n">7</span>Emprunts, notifications et veille</p>
<p class="tp-part">Qualité et livraison</p>
<p><span class="n">8</span>Qualité : formatage, tests, couverture</p>
<p><span class="n">9</span>Livrer : la porte, le build web, le service</p>
<p class="tp-part">Cibles réelles</p>
<p><span class="n">10</span>Émulateur Android, API Spring et Keycloak</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : commandes, ports, syntaxe</p>
<p><span class="n">C</span>Sources et reproductibilité</p>
</div>

## Le projet fil rouge

Tout le code est dans `code/bibliotheque-flutter`. L'application consomme l'API de démonstration du tome 10, enrichie de deux besoins mobiles : le champ `disponible` et la liste des emprunts d'un membre. Le chapitre 10 la branche sur l'API Spring sécurisée du tome 15, protégée par des jetons Keycloak.

| Dossier | Contenu |
|---|---|
| `lib/domaine/` | `Livre`, `Emprunt`, `Alerte`, `Dates` : du Dart pur, sans Flutter |
| `lib/donnees/` | le contrat `ClientBibliotheque`, son implémentation HTTP et l'échange Keycloak |
| `lib/etat/` | trois `ChangeNotifier` : catalogue, emprunts, alertes |
| `lib/ui/` | coquille à trois onglets, catalogue, fiche, emprunts, notifications |
| `test/` | domaine, client HTTP, authentification, états, écrans ; 47 tests au total |
| `tool/` | l'API de démonstration et une fiche JSON en ligne de commande |
| `android/`, `web/` | les cibles créées par `flutter create` |
| `chapitres/`, `sorties/` | les scripts de chaque chapitre et leurs sorties réelles |
| `outils.sh`, `executer.py`, `outils/` | le banc : démarrer, attendre, capturer, résumer |

<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="800" height="340" viewBox="0 0 800 340" role="img">
<defs>
<marker id="ch-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ch-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ch-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ch-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ch-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ch-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ch-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="ch-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs>
<rect x="0.0" y="0.0" width="800.0" height="340.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/>
<text x="400.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Du fichier Dart à l'écran, puis à l'API</text>
<rect x="20.0" y="52.0" width="210.0" height="212.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.7"/>
<text x="125.0" y="76.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#0f3a5f" font-weight="700" text-anchor="middle">code de l'application</text>
<text x="38.0" y="100.0" font-family="Consolas, 'Courier New', monospace" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="start">lib/main.dart</text>
<text x="38.0" y="118.0" font-family="Consolas, 'Courier New', monospace" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="start">lib/app.dart</text>
<text x="38.0" y="136.0" font-family="Consolas, 'Courier New', monospace" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="start">lib/domaine/…</text>
<text x="38.0" y="154.0" font-family="Consolas, 'Courier New', monospace" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="start">lib/donnees/…</text>
<text x="38.0" y="172.0" font-family="Consolas, 'Courier New', monospace" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="start">lib/etat/…</text>
<text x="38.0" y="190.0" font-family="Consolas, 'Courier New', monospace" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="start">lib/ui/…</text>
<text x="38.0" y="208.0" font-family="Consolas, 'Courier New', monospace" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="start">test/…</text>
<text x="38.0" y="226.0" font-family="Consolas, 'Courier New', monospace" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="start">exemples/dart/…</text>
<text x="125.0" y="254.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.0" fill="#2e9b4f" font-weight="600" text-anchor="middle">1 525 lignes · analyze : 0 problème</text>
<line x1="232.0" y1="158.0" x2="268.0" y2="158.0" stroke="#0f3a5f" stroke-width="2" marker-end="url(#ch-a)"/>
<rect x="270.0" y="52.0" width="222.0" height="212.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.7"/>
<text x="381.0" y="76.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#2f7ed8" font-weight="700" text-anchor="middle">Flutter 3.50 · Dart 3.14</text>
<text x="381.0" y="102.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="middle">widgets → canvas natif</text>
<text x="381.0" y="124.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="middle">flutter test → VM</text>
<text x="381.0" y="146.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="middle">build web → JavaScript</text>
<text x="381.0" y="168.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="middle">material_ui 1.13</text>
<text x="381.0" y="190.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="middle">DevTools 2.61</text>
<text x="381.0" y="240.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="600" text-anchor="middle">la cible change, pas le code</text>
<line x1="494.0" y1="128.0" x2="530.0" y2="112.0" stroke="#2e9b4f" stroke-width="2" marker-end="url(#ch-g)"/>
<rect x="533.0" y="45.0" width="247.0" height="102.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.7"/>
<text x="656.0" y="68.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#2e9b4f" font-weight="700" text-anchor="middle">écran 430 × 932</text>
<text x="656.0" y="90.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="middle">Material 3</text>
<text x="656.0" y="108.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.0" fill="#1f2328" font-weight="400" text-anchor="middle">sémantique activée pour les tests</text>
<text x="656.0" y="130.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.0" fill="#8a96a3" font-weight="400" text-anchor="middle">catalogue · fiche · emprunts</text>
<rect x="533.0" y="172.0" width="247.0" height="92.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.7"/>
<text x="656.0" y="196.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.4" fill="#c26a00" font-weight="700" text-anchor="middle">API de démonstration :8093</text>
<text x="656.0" y="218.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="middle">JSON · CORS · 12 livres</text>
<text x="656.0" y="238.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">mémoire remise à zéro par /admin/reset</text>
<line x1="656.0" y1="149.0" x2="656.0" y2="169.0" stroke="#c26a00" stroke-width="1.8" marker-end="url(#ch-o)"/>
<text x="634.0" y="163.0" font-family="Consolas, 'Courier New', monospace" font-size="7.4" fill="#c26a00" font-weight="600" text-anchor="end">http.get</text>
<text x="400.0" y="300.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.0" fill="#1f2328" font-weight="600" text-anchor="middle">Le même code Dart sert le mobile, le web et les tests : seule la cible change.</text>
<text x="400.0" y="322.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">Les sorties du livre viennent de cette chaîne, pas d'une maquette.</text>
</svg>
<figcaption>Le trajet réel : le code Dart est compilé, rendu à l'écran, et parle à l'API de démonstration sur le port 8093.</figcaption>
</figure>

Les cibles ne sont pas équivalentes dans ce tome. La colonne « preuve » indique ce qui a réellement été exécuté.

| Cible | État de l'atelier | Preuve dans ce livre |
|---|---|---|
| Web (Edge) | disponible, `flutter doctor` coche Chrome | build release, service local, 7 captures Playwright |
| Android (émulateur) | SDK 36, AVD `demo36` connecté | APK debug installé, 5 captures natives (chapitre 10) |
| API Spring et Keycloak | Docker, Oracle 21c, Keycloak 26.4 | jeton OAuth2, 200/401, données réelles (chapitre 10) |
| Windows desktop | Visual Studio absent | non mesuré : build impossible ici |

Cette transparence fait partie du contrat de la série : une case verte dans `flutter doctor` ne vaut pas une exécution. Le chapitre 9 détaille le web ; le chapitre 10 mesure Android, l'API Spring et Keycloak.

</section>

# L'atelier : Flutter 3.50, Dart 3.14 et le projet {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- vérifier le SDK, comprendre ce que `flutter doctor` mesure et ne mesure pas ;
- lire l'arborescence du projet, son `pubspec.yaml` et sa configuration de compilation ;
- exécuter la première porte statique, `flutter analyze`, et savoir ce qu'elle garantit.
</div>

<div class="box clair" markdown="1">
En clair

**Flutter** est un framework d'interface : on décrit l'écran avec des **widgets**, et le SDK dessine lui-même chaque pixel sur la cible (Android, iOS, web, Windows). **Dart** est le langage : compilé, typé, avec une bibliothèque asynchrone. Un projet Flutter est donc un projet Dart avec une couche d'interface. Les tests unitaires et les tests de widgets s'exécutent sur la machine, sans appareil.
</div>

## Vérifier le SDK

```bash
flutter --version
echo
dart --version
echo
flutter doctor
```

<p class="res">Résultat</p>

```text
Flutter 3.50.2 • channel stable • https://github.com/flutter/flutter.git
Framework • revision 7ba05ddf9b (5 days ago) • 2026-12-04 15:16:04 -0800
Engine • hash 30b324ad2b91dcbebcffcb12b29235730e06170e (revision 243fd89367) (7 days ago) • 2026-12-02 22:13:26.000Z
Tools • Dart 3.14.2 • DevTools 2.61.0

Dart SDK version: 3.14.2 (stable) (Tue Dec 1 00:07:37 2026 -0800) on "windows_x64"

Doctor summary (to see all details, run flutter doctor -v):
[√] Flutter (Channel stable, 3.50.2, on Microsoft Windows [version 10.0.26200.9974], locale fr-CI)
[√] Windows Version (Windows 11 or higher, 25H2, 2009)
[√] Android toolchain - develop for Android devices (Android SDK version 36.0.0)
[√] Chrome - develop for the web
[X] Visual Studio - develop Windows apps
    X Visual Studio not installed; this is necessary to develop Windows apps.
      Download at https://visualstudio.microsoft.com/downloads/.
      Please install the "Desktop development with C++" workload, including all of its default components
[√] Connected device (3 available)
[√] Network resources

! Doctor found issues in 1 category.
```

Trois lignes comptent. Flutter 3.50.2 et Dart 3.14.2 sont les versions de la campagne ; `flutter doctor` coche le SDK, la chaîne Android et Chrome. Il marque **Visual Studio** absent : c'est nécessaire pour compiler une application Windows de bureau, pas pour le web, Android ni les tests. À ce stade, la cible de preuve est le web ; le SDK Android est déclaré mais aucun émulateur n'est lancé. Le chapitre 10 démarrera l'AVD `demo36` et produira l'APK.

<div class="box piege" markdown="1">
Piège : confondre « installé » et « mesuré »

`flutter doctor` vérifie des chaînes d'outils, pas des applications. Android coché ne signifie pas qu'un APK a été construit ni testé sur un téléphone. Visual Studio manquant ne bloque pas ce livre, mais interdit le build Windows. Chaque affirmation de la série doit nommer la cible réellement exécutée : c'est pourquoi le chapitre 10 installe l'APK et capture l'écran natif.
</div>

## Lire le projet

```bash
flutter pub get
echo
echo "Sources de l'application :"
find lib -name '*.dart' | sort
echo
find lib -name '*.dart' | xargs wc -l | tail -1
```

<p class="res">Résultat</p>

```text
Resolving dependencies...
Downloading packages...
  flutter_lints 5.0.0 (6.0.0 available)
  lints 5.1.1 (6.1.0 available)
  material_color_utilities 0.13.0 (0.13.1 available)
  test_api 0.7.14 (0.7.16 available)
  vector_math 2.4.3 (2.4.4 available)
Got dependencies!
5 packages have newer versions incompatible with dependency constraints.
Try `flutter pub outdated` for more information.

Sources de l'application :
lib/app.dart
lib/config.dart
lib/domaine/alerte.dart
lib/domaine/dates.dart
lib/domaine/emprunt.dart
lib/domaine/livre.dart
lib/donnees/api_bibliotheque.dart
lib/donnees/client_bibliotheque.dart
lib/etat/alertes_etat.dart
lib/etat/catalogue_etat.dart
lib/etat/emprunts_etat.dart
lib/main.dart
lib/ui/alertes_ecran.dart
lib/ui/catalogue_ecran.dart
lib/ui/coquille.dart
lib/ui/detail_ecran.dart
lib/ui/emprunts_ecran.dart
lib/ui/theme.dart
lib/ui/widgets/carte_livre.dart
lib/ui/widgets/etats.dart

 1525 total
```

`flutter pub get` résout les dépendances et écrit `pubspec.lock` ; les avertissements « newer versions » sont normaux. Les 21 fichiers de `lib/` se lisent par couches : `domaine` ne dépend de rien, `donnees` traduit le JSON, `etat` porte les règles d'écran, `ui` dessine. Cette séparation rend le domaine testable sans widget et l'interface testable avec une doublure de l'API.

```yaml
name: bibliotheque_mobile
description: Application mobile de la bibliothèque du fil rouge (tome 31).
publish_to: none
version: 1.1.0+31

environment:
  sdk: ^3.9.0

dependencies:
  flutter:
    sdk: flutter
  http: ^1.2.0
  material_ui: ^1.13.0

dev_dependencies:
  flutter_test:
    sdk: flutter
  flutter_lints: ^5.0.0

flutter:
  uses-material-design: true
```

Le point notable est `material_ui: ^1.13.0`. Depuis Flutter 3.47, `package:flutter/material.dart` est déprécié au profit de `package:material_ui/material_ui.dart` ; le projet importe donc ce paquet partout. L'ancien import fonctionne encore mais produit un avertissement, et le chapitre 2 le mesure sur la version « avant ».

```dart
/// Paramètres d'exécution, fixés à la compilation par --dart-define.
class Config {
  static final Uri apiBaseUrl = Uri.parse(
    const String.fromEnvironment(
      'API_BASE_URL',
      defaultValue: 'http://127.0.0.1:8093',
    ),
  );

  static const int idMembre = int.fromEnvironment('ID_MEMBRE', defaultValue: 1);

  /// Authentification Keycloak (vide en mode démonstration).
  static const String keycloakUrl = String.fromEnvironment('KEYCLOAK_URL');
  static const String keycloakRealm = String.fromEnvironment(
    'KEYCLOAK_REALM',
    defaultValue: 'bibliotheque',
  );
  static const String keycloakClient = String.fromEnvironment(
    'KEYCLOAK_CLIENT',
    defaultValue: 'bibliotheque-api',
  );
  static const String keycloakUtilisateur = String.fromEnvironment(
    'KEYCLOAK_USER',
  );
  static const String keycloakMotDePasse = String.fromEnvironment(
    'KEYCLOAK_PASSWORD',
  );

  static bool get authentification => keycloakUrl.isNotEmpty;

  /// Active l'arbre d'accessibilité : nécessaire pour piloter l'application web
  /// depuis Playwright (le rendu Flutter web est un canvas sans DOM sinon).
  static const bool semantique = bool.fromEnvironment(
    'ACTIVER_SEMANTIQUE',
    defaultValue: false,
  );

  static const Duration delaiHttp = Duration(seconds: 5);
  static const Duration periodeVeille = Duration(seconds: 30);
}
```

`String.fromEnvironment` et `bool.fromEnvironment` sont évalués à la **compilation**, pas à l'exécution. C'est ce qui permet au même code de viser `127.0.0.1:8093` en atelier et une autre adresse en production, sans fichier de configuration secret. La sémantique est activée seulement pour les captures : le rendu Flutter web est un canvas, et Playwright a besoin de l'arbre d'accessibilité pour voir les libellés.

## La première porte

```bash
flutter analyze
```

<p class="res">Résultat</p>

```text
Analyzing bibliotheque-flutter...                               
No issues found! (ran in 1.5s)
```

`flutter analyze` combine l'analyse statique du langage et les règles de `flutter_lints`. « No issues found! » signifie : aucun avertissement connu, aucune erreur de type, aucun import mort. Cela ne prouve ni le comportement, ni le rendu, ni les appels réseau : c'est une porte **nécessaire**, pas suffisante.

## Comment le livre fabrique ses résultats

`executer.py` lance les scripts de `chapitres/chNN/` dans l'ordre, avec `set -e -o pipefail` : le premier échec arrête la campagne. La sortie de chaque script est enregistrée dans `sorties/`, puis `assemble.py` la recopie dans le Markdown. Les captures sont produites par `outils/captures.py`, qui pilote Edge en mode sans interface, remet l'API à zéro, clique sur les vrais boutons et lit le texte réellement affiché.

```text
chapitres/chNN/NN-nom.sh  ──executer.py──>  sorties/chNN/NN-nom.txt
                                              │
sources-flutter/flutter.src.md ──assemble.py──┴──> flutter.md ──build.py──> PDF
```

Les scripts utilisent deux fonctions de `outils.sh` : `demarrer_api` attend que le port 8093 réponde, `servir_web` sert `build/web` sur 8094. `arreter_api` et `arreter_web` nettoient les processus, y compris après un échec.

## TP guidé

1. Exécutez les trois scripts du chapitre depuis le projet :

```bash
cd code/bibliotheque-flutter
flutter --version
flutter doctor
flutter analyze
```

2. Ouvrez `lib/main.dart`, `lib/app.dart` et `lib/config.dart`. Repérez le seul endroit où `runApp` est appelé et la seule construction de `ApiBibliotheque`.
3. Ajoutez dans `Config` une constante `version = '1.1.0'`, puis affichez-la dans le titre de la fiche du livre (`lib/ui/detail_ecran.dart`). Relancez `flutter analyze` : aucune erreur.

<div class="box test" markdown="1">
Exercices

★ D'où vient l'adresse par défaut de l'API ? Que se passe-t-il si `--dart-define=API_BASE_URL=...` est absent au build ?

★★ Ajoutez `static const String version = '1.1.0';` dans `Config` et utilisez-la dans un test de widget pour vérifier que la fiche affiche la version.

★★★ Pourquoi `main.dart` ne contient-il presque aucune logique ? Quels avantages et quels inconvénients voyez-vous à ce découpage ?
</div>

## Mini-projet

Écrivez `outils/inventaire.sh` qui affiche, pour chaque dossier de `lib/`, le nombre de fichiers `.dart` et le total de lignes. Le script doit échouer si `lib/` est absent. Comparez avec la sortie de `find` du chapitre.

## À retenir

- Flutter dessine l'interface ; Dart fournit le langage, les types et l'asynchronisme.
- `flutter doctor` décrit des chaînes d'outils, pas des preuves d'exécution.
- Le projet sépare domaine, données, état et interface ; seul `ui/` importe `material_ui`.
- Les paramètres `--dart-define` sont figés à la compilation.
- `flutter analyze` est une porte statique : elle ne remplace ni les tests ni les captures.

# Dart 3 : collections, motifs, asynchronisme {.chap1}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- manipuler les collections et les **records** de Dart 3 ;
- utiliser `sealed`, le `switch` exhaustif et la déconstruction ;
- comprendre `Future`, `Future.wait`, `Stream` et la propagation des exceptions ;
- relier ces outils aux modèles et aux états du projet.
</div>

<div class="box clair" markdown="1">
En clair

Dart 3 ajoute au langage des outils qui, ailleurs, demandent une bibliothèque : les **records** pour retourner plusieurs valeurs, les **classes scellées** pour fermer une famille de cas, le **pattern matching** pour traiter chaque cas sans `else`, et une **null safety** stricte. L'asynchronisme repose sur une boucle d'événements : `await` ne bloque pas le thread, il rend la main à la boucle.
</div>

<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="820" height="340" viewBox="0 0 820 340" role="img">
<defs>
<marker id="d3-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="d3-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="d3-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="d3-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="d3-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="d3-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="d3-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="d3-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs>
<rect x="0.0" y="0.0" width="820.0" height="340.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/>
<text x="410.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Dart 3 : quatre outils qui simplifient le projet</text>
<rect x="20.0" y="52.0" width="182.0" height="190.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.7"/>
<text x="111.0" y="76.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">records</text>
<text x="111.0" y="102.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#1f2328" font-weight="600" text-anchor="middle">({String titre,</text>
<text x="111.0" y="117.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#1f2328" font-weight="600" text-anchor="middle">int annee})</text>
<text x="111.0" y="148.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">déstructuration</text>
<text x="111.0" y="168.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">champs nommés</text>
<text x="111.0" y="188.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">sans classe</text>
<line x1="36.0" y1="205.0" x2="186.0" y2="205.0" stroke="#e6eef6" stroke-width="1.2"/>
<rect x="216.0" y="52.0" width="182.0" height="190.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.7"/>
<text x="307.0" y="76.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#c26a00" font-weight="700" text-anchor="middle">sealed</text>
<text x="307.0" y="102.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#1f2328" font-weight="600" text-anchor="middle">sealed class Etat</text>
<text x="307.0" y="148.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">switch exhaustif</text>
<text x="307.0" y="168.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">pas de else</text>
<text x="307.0" y="188.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">le compilateur vérifie</text>
<line x1="232.0" y1="205.0" x2="382.0" y2="205.0" stroke="#e6eef6" stroke-width="1.2"/>
<rect x="412.0" y="52.0" width="182.0" height="190.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.7"/>
<text x="503.0" y="76.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">null safety</text>
<text x="503.0" y="102.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#1f2328" font-weight="600" text-anchor="middle">String? genre</text>
<text x="503.0" y="148.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">annee est int</text>
<text x="503.0" y="168.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">?? valeur par défaut</text>
<text x="503.0" y="188.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">pas de null imprévu</text>
<line x1="428.0" y1="205.0" x2="578.0" y2="205.0" stroke="#e6eef6" stroke-width="1.2"/>
<rect x="608.0" y="52.0" width="182.0" height="190.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.7"/>
<text x="699.0" y="76.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#7b4bb3" font-weight="700" text-anchor="middle">async</text>
<text x="699.0" y="102.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#1f2328" font-weight="600" text-anchor="middle">Future.wait([...])</text>
<text x="699.0" y="148.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">Stream async*</text>
<text x="699.0" y="168.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">await / yield</text>
<text x="699.0" y="188.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">try / on FormatException</text>
<line x1="624.0" y1="205.0" x2="774.0" y2="205.0" stroke="#e6eef6" stroke-width="1.2"/>
<text x="410.0" y="278.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.0" fill="#0f3a5f" font-weight="600" text-anchor="middle">Collections, motifs et asynchronisme : les modèles et les états du projet en vivent.</text>
<text x="410.0" y="302.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">exemples/dart/collections.dart et async.dart, exécutés au chapitre 1.</text>
<text x="410.0" y="324.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">Aucun de ces outils n'exige une bibliothèque externe.</text>
</svg>
<figcaption>Quatre outils du langage, utilisés dans tout le projet ; les deux fichiers d'exemple sont exécutés ci-dessous.</figcaption>
</figure>

## Collections et motifs

```dart
// ignore_for_file: avoid_print
sealed class Etat {
  const Etat();
}

class Chargement extends Etat {
  const Chargement();
}

class Pret extends Etat {
  const Pret(this.livres);

  final List<String> livres;
}

class Erreur extends Etat {
  const Erreur(this.message);

  final String message;
}

typedef Fiche = ({String titre, int annee});

void main() {
  const fiches = <Fiche>[
    (titre: 'L\'Étranger', annee: 1942),
    (titre: 'Germinal', annee: 1885),
    (titre: 'Candide', annee: 1759),
  ];

  final modernes = [
    for (final f in fiches)
      if (f.annee >= 1900) f.titre,
  ];
  print('modernes : $modernes');

  final parAnnee = {for (final f in fiches) f.titre: f.annee};
  print('index : $parAnnee');

  final (premier, dernier) = (fiches.first, fiches.last);
  print('bord : ${premier.titre} … ${dernier.titre}');

  for (final etat in [
    const Chargement(),
    const Pret(['Candide']),
    const Erreur('réseau injoignable'),
  ]) {
    print(switch (etat) {
      Chargement() => 'chargement…',
      Pret(:final livres) => '${livres.length} livre(s) disponible(s)',
      Erreur(:final message) => 'erreur : $message',
    });
  }
}
```

```bash
dart run exemples/dart/collections.dart
```

<p class="res">Résultat</p>

```text
modernes : [L'Étranger]
index : {L'Étranger: 1942, Germinal: 1885, Candide: 1759}
bord : L'Étranger … Candide
chargement…
1 livre(s) disponible(s)
erreur : réseau injoignable
```

Le fichier illustre quatre gestes. `for` et `if` dans une liste construisent `modernes` sans boucle impérative. La **collection-map** `{for (...) titre: annee}` indexe les fiches. Le **record** `(titre, annee)` se déstructure en `final (premier, dernier)`. Enfin, `sealed class Etat` ferme la famille `Chargement`, `Pret`, `Erreur` : le `switch` couvre les trois cas et le compilateur refuse un `else` oublié ou un cas manquant. Chaque `print` ci-dessus est une sortie réelle.

## L'asynchronisme

```dart
// ignore_for_file: avoid_print
Future<int> delai(int millisecondes, int valeur) async {
  await Future<void>.delayed(Duration(milliseconds: millisecondes));
  return valeur;
}

Stream<int> compte() async* {
  for (var i = 1; i <= 3; i++) {
    await Future<void>.delayed(const Duration(milliseconds: 20));
    yield i;
  }
}

Future<void> main() async {
  final chrono = Stopwatch()..start();
  final resultats = await Future.wait([
    delai(120, 1),
    delai(120, 2),
    delai(120, 3),
  ]);
  print(
    'trois appels de 120 ms : ${chrono.elapsedMilliseconds} ms, résultat $resultats',
  );

  await for (final n in compte()) {
    print('flux : $n');
  }

  try {
    await Future<int>.error(const FormatException('ISBN inconnu'));
  } on FormatException catch (e) {
    print('échec attendu : ${e.message}');
  }
}
```

```bash
dart run exemples/dart/async.dart
```

<p class="res">Résultat</p>

```text
trois appels de 120 ms : 126 ms, résultat [1, 2, 3]
flux : 1
flux : 2
flux : 3
échec attendu : ISBN inconnu
```

Trois appels de 120 ms lancés avec `Future.wait` terminent en **126 ms**, pas en 360 : ils attendent en parallèle. `Stream<int> compte() async*` produit trois valeurs avec `yield` ; `await for` les consomme dans l'ordre. `Future.error` suivi de `try / on FormatException` montre qu'une erreur asynchrone se rattrape comme une erreur synchrone, à condition d'être dans la même chaîne d'`await`.

<div class="box piege" markdown="1">
Piège : `async` ne veut pas dire « thread »

Dart exécute le code utilisateur sur un seul thread par isolate. `await` suspend la fonction et rend la main à la boucle ; il ne crée pas de parallélisme. Un calcul long sans `await` bloque l'interface. Pour du calcul lourd, on utilise `Isolate.run`. Autre piège : une `Future` non attendue (`unawaited`) peut échouer sans que personne ne voie l'erreur ; le projet l'utilise seulement pour des rafraîchissements dont l'échec est déjà affiché par l'état.
</div>

## Ce que le projet en fait

Les modèles du chapitre 3 utilisent les records pour les données dérivées, les classes scellées pour les niveaux d'alerte, et `Future` partout dans le client HTTP. Les états du chapitre 5 emploient `ChangeNotifier` et des versions de requête pour ignorer une réponse ancienne. Rien de tout cela n'est propre à Flutter : les quatorze tests de domaine s'exécutent sans écran.

Les quatorze tests de domaine s'exécutent sur la Dart VM, sans écran. Leurs noms sont détaillés au chapitre 3 : ils couvrent la lecture d'une fiche, les refus, les dates et les retards. Un test de widget, lui, construit un arbre hors écran ; le chapitre 2 montre ce que ces tests attrapent — et ce qu'ils laissent passer.

## TP guidé

1. Exécutez les deux exemples et retrouvez chaque ligne de sortie dans le code :

```bash
dart run exemples/dart/collections.dart
dart run exemples/dart/async.dart
```

2. Ajoutez dans `collections.dart` un record `({String titre, bool disponible})` et une liste `disponibles` construite avec un `if` de collection.
3. Ajoutez dans `async.dart` un quatrième appel de 60 ms et vérifiez que le total de `Future.wait` reste proche de 130 ms, pas de 480.

<div class="box test" markdown="1">
Exercices

★ Que renvoie `Future.wait` ? Pourquoi les trois délais de 120 ms ne s'additionnent-ils pas ?

★★ Ajoutez un cas `EnPause` à la classe scellée `Etat`, puis un traitement dans le `switch`. Que fait le compilateur avant que vous complétiez le `switch` ?

★★★ Expliquez la différence entre `Future` et `Stream` avec un exemple du projet. Pourquoi un flux de notifications serait-il plus adapté qu'un `Timer` ? Quels inconvénients ?
</div>

## Mini-projet

Écrivez `exemples/dart/fiches.dart` : une liste de records `(titre, annee, disponible)`, une fonction `List<String> titresRecents(int depuis)` et une fonction `Map<String, int> parDecennie()`. Ajoutez trois tests dans `test/domaine/` (ou un fichier séparé) et exécutez-les avec `flutter test`.

## À retenir

- Les records nommés remplacent les petites classes de transport.
- `sealed` + `switch` rendent les cas exhaustifs vérifiés à la compilation.
- `await` libère la boucle d'événements ; il ne crée pas de thread.
- `Future.wait` lance en parallèle et rend les résultats dans l'ordre.
- Les tests de domaine ne dépendent ni de Flutter ni de l'API.

# L'application d'avant : mesurée, puis reprise {.chap2}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire une application Flutter « legacy » de 75 lignes et nommer ses défauts ;
- mesurer ces défauts avec `flutter analyze` et `flutter test`, codes de sortie compris ;
- reprendre le code et obtenir une porte verte, sans remplacer les tests par l'analyse.
</div>

<div class="box clair" markdown="1">
En clair

Une revue commence par une **mesure**, pas une opinion. La version « avant » est une petite application qui compile et affiche un catalogue, mais elle viole dix règles de lint, n'a aucun test, avale les erreurs HTTP et utilise un `BuildContext` après un `await`. 
</div>

## Le code d'avant

```dart
class EcranAvant extends StatefulWidget {
  @override
  _EcranAvantState createState() => _EcranAvantState();
}

class _EcranAvantState extends State<EcranAvant> {
  var livres = [];
  var chargement = false;

  @override
  void initState() {
    super.initState();
    charger();
  }

  void charger() async {
    this.chargement = true;
    var reponse = await http.get(Uri.parse('http://127.0.0.1:8093/livres'));
    if (reponse.statusCode != 200) return;
    this.livres = jsonDecode(reponse.body);
    setState(() {
      chargement = false;
    });
  }

  void emprunter(String isbn) async {
    await http.post(
      Uri.parse('http://127.0.0.1:8093/emprunts'),
      body: jsonEncode({'isbn': isbn, 'idMembre': 1}),
    );
    print('emprunt envoyé pour $isbn');
    Navigator.pop(context);
  }

  void detail(String isbn) async {
    await Future<void>.delayed(const Duration(milliseconds: 200));
    Navigator.push(
      context,
      MaterialPageRoute(builder: (_) => EcranAvant()),
    );
  }
```

Le fichier tient en 75 lignes et illustre, sans le dire, les pièges d'une application Flutter amateur : aucun test, erreurs silencieuses, `Navigator` après un délai, `print` en production.

## La mesure

```bash
cd exemples/avant
flutter pub get
set +e
flutter analyze
code=$?
set -e
echo
echo "code de sortie : $code"
```

<p class="res">Résultat</p>

```text
Resolving dependencies...
Downloading packages...
  flutter_lints 5.0.0 (6.0.0 available)
  lints 5.1.1 (6.1.0 available)
  material_color_utilities 0.13.0 (0.13.1 available)
Got dependencies!
3 packages have newer versions incompatible with dependency constraints.
Try `flutter pub outdated` for more information.
Analyzing avant...                                              

   info - 'package:flutter/material.dart' is deprecated and shouldn't be used. Use package:material_ui/material_ui.dart instead. This feature was deprecated after v3.47.0-0.0.pre. Try replacing the use of the deprecated member with the replacement - lib\main.dart:3:1 - deprecated_member_use
   info - Constructors for public widgets should have a named 'key' parameter. Try adding a named parameter to the constructor - lib\main.dart:10:7 - use_key_in_widget_constructors
   info - Invalid use of a private type in a public API. Try making the private type public, or making the API that uses the private type also be private - lib\main.dart:12:3 - library_private_types_in_public_api
   info - Unnecessary 'this.' qualifier. Try removing 'this.' - lib\main.dart:26:5 - unnecessary_this
   info - Local variables should be final. Try making the variable final - lib\main.dart:27:5 - prefer_final_locals
   info - Unnecessary 'this.' qualifier. Try removing 'this.' - lib\main.dart:29:5 - unnecessary_this
   info - Don't invoke 'print' in production code. Try using a logging framework - lib\main.dart:40:5 - avoid_print
   info - Don't use 'BuildContext's across async gaps. Try rewriting the code to not use the 'BuildContext', or guard the use with a 'mounted' check - lib\main.dart:41:19 - use_build_context_synchronously
   info - Don't use 'BuildContext's across async gaps. Try rewriting the code to not use the 'BuildContext', or guard the use with a 'mounted' check - lib\main.dart:47:7 - use_build_context_synchronously
   info - Use interpolation to compose strings and values. Try using string interpolation to build the composite string - lib\main.dart:64:23 - prefer_interpolation_to_compose_strings

10 issues found. (ran in 0.9s)

code de sortie : 1
```

Dix avertissements, et un **code de sortie 1**. Les scripts utilisent `set +e` pour capturer le code sans arrêter la campagne : c'est une mesure, pas un échec du banc.

```bash
cd exemples/avant
set +e
flutter test
code=$?
set -e
echo
echo "code de sortie : $code"
```

<p class="res">Résultat</p>

```text
Test directory "test" not found.

code de sortie : 1
```

`flutter test` ne trouve aucun dossier `test` : code de sortie 1. L'application n'a donc **aucune preuve de comportement**. Le tableau ci-dessous relie chaque mesure à sa correction dans la version propre.

| Lint mesuré | Cause | Correction |
|---|---|---|
| `deprecated_member_use` | `package:flutter/material.dart` | importer `material_ui` |
| `use_key_in_widget_constructors` | constructeur sans `super.key` | `const EcranAvant({super.key});` |
| `library_private_types_in_public_api` | `createState` expose `_Etat` | `State<EcranAvant>` public |
| `unnecessary_this` | `this.champ` | supprimer `this.` |
| `prefer_final_locals` | `var reponse` | `final reponse` |
| `avoid_print` | `print('emprunt envoyé')` | SnackBar, journal, ou test |
| `use_build_context_synchronously` | `Navigator` après `await` | `if (!mounted) return;` |
| `prefer_interpolation_to_compose_strings` | `a + ' - ' + b` | `'$a · $b'` |
| pas de test | dossier `test/` absent | tests de domaine et de widgets |
| erreur avalée | `if (statusCode != 200) return;` | `ErreurApi` + bandeau |

## La reprise

La version propre garde la même intention mais change les fondations. Le point d'entrée reste minuscule : il initialise la sémantique si demandé, puis confie l'application à `BibliothequeApp`.

```dart
SemanticsHandle? _semantique;

void main() {
  WidgetsFlutterBinding.ensureInitialized();
  if (Config.semantique) {
    _semantique = SemanticsBinding.instance.ensureSemantics();
  }
  final auth = Config.authentification
      ? AuthKeycloak(
          base: Uri.parse(Config.keycloakUrl),
          realm: Config.keycloakRealm,
          clientId: Config.keycloakClient,
          utilisateur: Config.keycloakUtilisateur,
          motDePasse: Config.keycloakMotDePasse,
        )
      : null;
  runApp(
    BibliothequeApp(
      client: ApiBibliotheque(
        base: Config.apiBaseUrl,
        delai: Config.delaiHttp,
        jeton: auth?.jeton,
      ),
      idMembre: Config.idMembre,
    ),
  );
}
```

Le bouton et la fiche appliquent les règles de façon visible : un livre indisponible désactive l'action, un double envoi est empêché, une erreur du serveur devient un message lisible. Le résultat de la porte est net :

```bash
flutter analyze
echo
flutter test test/ui/catalogue_test.dart --reporter json > resultats-tests.json
python outils/resume_tests.py resultats-tests.json --noms
```

<p class="res">Résultat</p>

```text
Analyzing bibliotheque-flutter...                               
No issues found! (ran in 1.4s)

tests : 7 réussis, 0 échecs, 0 ignorés
durée : 5.3 s
   affiche les livres et leur disponibilité
   recherche un titre auprès de l'API
   affiche l'erreur puis réessaie
   ouvre la fiche d'un livre
   désactive l'emprunt d'un livre indisponible
   emprunte un livre et rafraîchit le catalogue
   affiche le message de conflit du serveur
```

L'analyse ne trouve plus rien et les **sept tests d'interface** passent. Le nom des tests est plus important que le compteur : « désactive l'emprunt d'un livre indisponible » et « affiche le message de conflit du serveur » décrivent des comportements que l'analyse statique ne peut pas voir.

<div class="box piege" markdown="1">
Piège : croire qu'« analyze 0 » suffit

La version d'avant compile et affiche un catalogue quand l'API répond. Ses défauts sont comportementaux : une erreur 500 laisse l'écran vide sans message, un livre déjà emprunté reste cliquable, un retour arrière après un délai peut lever une exception. Aucun de ces bugs n'est un avertissement du compilateur. La porte verte du chapitre 9 combine analyse, tests et couverture pour cette raison.
</div>

## TP guidé

1. Reproduisez les deux mesures :

```bash
cd exemples/avant
flutter pub get
flutter analyze; echo "code : $?"
flutter test; echo "code : $?"
```

2. Choisissez trois lints du tableau et corrigez-les dans `exemples/avant/lib/main.dart`. Remesurez : le compteur doit baisser, pas disparaître d'un coup.
3. Ouvrez `test/ui/catalogue_test.dart` et lisez les sept noms de tests. Pour chacun, dites quel bug de la version « avant » il aurait attrapé.

<div class="box test" markdown="1">
Exercices

★ Citez trois lints de la version « avant » et la correction correspondante.

★★ Pourquoi `Navigator.pop(context)` après un `await` déclenche-t-il `use_build_context_synchronously` ? Réécrivez le code correctement.

★★★ Donnez deux bugs de comportement de la version « avant » qu'aucun lint ne signale. Pour chacun, écrivez le test qui l'aurait révélé.
</div>

## Mini-projet

Transformez `exemples/avant` en une application testable : extrayez le chargement dans une classe, injectez un client, ajoutez un test de widget qui vérifie l'état d'erreur.

## À retenir

- Une revue commence par une mesure reproductible et un code de sortie.
- Dix lints corrigés ne valent pas un test de comportement.
- `set +e` permet de mesurer un échec sans arrêter la campagne.

# Du JSON au modèle : valider, dater, formater {.chap3}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- transformer une réponse JSON en objets typés, avec validation aux frontières ;
- distinguer `FormatException`, `TypeError` et erreur métier ;
- calculer des retards et formater dates et montants en français ;
- couvrir le domaine par des tests sans écran.
</div>

<div class="box clair" markdown="1">
En clair

`jsonDecode` rend des `Map<String, dynamic>` : le compilateur ne connaît ni les champs ni leurs types. La **frontière** est l'endroit où l'on convertit ce monde non typé en objets du domaine. Une fiche sans ISBN valide ne doit pas entrer dans l'application : elle est refusée tout de suite, avec un message qui nomme le champ. Ensuite, tout le reste du code manipule des `Livre` sûrs.
</div>

## Lire une fiche

```dart
// ignore_for_file: avoid_print
import 'dart:convert';

import 'package:bibliotheque_mobile/domaine/livre.dart';

void main(List<String> args) {
  const texte =
      '{"isbn":"9782253096337","titre":"Les Misérables",'
      '"auteur":"Victor Hugo","genre":"roman","annee":1862,"disponible":true}';
  final livre = Livre.depuisJson(jsonDecode(texte) as Map<String, dynamic>);
  print('titre : ${livre.titre}');
  print('auteur : ${livre.auteur} (${livre.annee})');
  print('genre : ${livre.genre}');
  print('disponible : ${livre.disponible}');

  if (args.contains('--invalide')) {
    try {
      Livre.depuisJson({
        'isbn': '978',
        'titre': 'Court',
        'auteur': 'Inconnu',
        'annee': 2020,
      });
    } on FormatException catch (e) {
      print('refus : ${e.message}');
    }
  }
}
```

```bash
dart run tool/fiche_demo.dart
```

<p class="res">Résultat</p>

```text
titre : Les Misérables
auteur : Victor Hugo (1862)
genre : roman
disponible : true
```

Le même programme, lancé avec `--invalide`, montre le refus :

```bash
dart run tool/fiche_demo.dart --invalide
```

<p class="res">Résultat</p>

```text
titre : Les Misérables
auteur : Victor Hugo (1862)
genre : roman
disponible : true
refus : ISBN attendu : 13 chiffres
```

```dart
class Livre {
  const Livre({
    required this.isbn,
    required this.titre,
    required this.auteur,
    required this.annee,
    this.genre,
    this.disponible = true,
  });

  final String isbn;
  final String titre;
  final String auteur;
  final int annee;
  final String? genre;
  final bool disponible;
```

```dart
factory Livre.depuisJson(Map<String, dynamic> json) {
  final isbn = json['isbn'];
  final titre = json['titre'];
  final auteur = json['auteur'];
  final annee = json['annee'];
  if (isbn is! String || !_isbn13.hasMatch(isbn)) {
    throw const FormatException('ISBN attendu : 13 chiffres');
  }
  if (titre is! String || titre.trim().isEmpty) {
    throw const FormatException('titre absent');
  }
  if (auteur is! String || auteur.trim().isEmpty) {
    throw const FormatException('auteur absent');
  }
  if (annee is! int || annee <= 0) {
    throw const FormatException('année invalide');
  }
  return Livre(
    isbn: isbn,
    titre: titre,
    auteur: auteur,
    annee: annee,
    genre: json['genre'] as String?,
    disponible: json['disponible'] as bool? ?? true,
  );
}
```

`Livre.depuisJson` vérifie d'abord les types (`is! String`, `is! int`), puis les règles (treize chiffres, titre non vide, année positive). Elle lève `FormatException` avec un message court. `disponible` a une valeur par défaut : le champ peut manquer sans rendre la fiche inutilisable. `avecDisponibilite` produit une copie, ce qui évite de muter un objet partagé. `==` et `hashCode` comparent les valeurs : deux fiches identiques sont égales, ce qui simplifie les tests.

<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="820" height="350" viewBox="0 0 820 350" role="img">
<defs>
<marker id="md-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="md-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="md-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="md-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="md-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="md-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="md-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="md-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs>
<rect x="0.0" y="0.0" width="820.0" height="350.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/>
<text x="410.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Le domaine : quatre classes, aucun widget</text>
<rect x="20.0" y="58.0" width="205.0" height="200.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.6"/>
<text x="122.0" y="82.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.4" fill="#8a96a3" font-weight="700" text-anchor="middle">réponse de l'API</text>
<text x="40.0" y="108.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#1f2328" font-weight="400" text-anchor="start">{ isbn, titre,</text>
<text x="40.0" y="126.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#1f2328" font-weight="400" text-anchor="start">auteur, annee,</text>
<text x="40.0" y="144.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#1f2328" font-weight="400" text-anchor="start">genre, disponible }</text>
<text x="40.0" y="162.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#1f2328" font-weight="400" text-anchor="start">{ id, debut,</text>
<text x="40.0" y="180.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#1f2328" font-weight="400" text-anchor="start">finPrevue, retour }</text>
<text x="40.0" y="198.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#1f2328" font-weight="400" text-anchor="start">dates ISO 8601</text>
<text x="40.0" y="216.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#1f2328" font-weight="400" text-anchor="start">UTF-8</text>
<text x="122.0" y="246.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">jsonDecode puis depuisJson</text>
<line x1="227.0" y1="150.0" x2="260.0" y2="120.0" stroke="#0f3a5f" stroke-width="1.8" marker-end="url(#md-a)"/>
<line x1="227.0" y1="158.0" x2="260.0" y2="178.0" stroke="#0f3a5f" stroke-width="1.8" marker-end="url(#md-a)"/>
<line x1="227.0" y1="166.0" x2="260.0" y2="238.0" stroke="#0f3a5f" stroke-width="1.8" marker-end="url(#md-a)"/>
<text x="243.0" y="142.0" font-family="Consolas, 'Courier New', monospace" font-size="7.2" fill="#0f3a5f" font-weight="600" text-anchor="start">depuisJson</text>
<rect x="262.0" y="52.0" width="255.0" height="64.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.7"/>
<text x="389.0" y="74.0" font-family="Consolas, 'Courier New', monospace" font-size="9.6" fill="#0f3a5f" font-weight="700" text-anchor="middle">Livre</text>
<text x="389.0" y="92.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#1f2328" font-weight="400" text-anchor="middle">isbn · titre · auteur · annee</text>
<text x="389.0" y="107.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">genre? · disponible · ==</text>
<rect x="262.0" y="132.0" width="255.0" height="64.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.7"/>
<text x="389.0" y="154.0" font-family="Consolas, 'Courier New', monospace" font-size="9.6" fill="#c26a00" font-weight="700" text-anchor="middle">Emprunt</text>
<text x="389.0" y="172.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#1f2328" font-weight="400" text-anchor="middle">id · isbn · idMembre</text>
<text x="389.0" y="187.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">debut · finPrevue · retour?</text>
<rect x="262.0" y="212.0" width="255.0" height="64.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.7"/>
<text x="389.0" y="234.0" font-family="Consolas, 'Courier New', monospace" font-size="9.6" fill="#7b4bb3" font-weight="700" text-anchor="middle">Alerte</text>
<text x="389.0" y="252.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#1f2328" font-weight="400" text-anchor="middle">id · niveau · message</text>
<text x="389.0" y="267.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">date · isbn?</text>
<rect x="550.0" y="132.0" width="250.0" height="76.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.7"/>
<text x="675.0" y="156.0" font-family="Consolas, 'Courier New', monospace" font-size="9.6" fill="#2e9b4f" font-weight="700" text-anchor="middle">Dates</text>
<text x="675.0" y="176.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="middle">court() · euros() · joursEntre()</text>
<text x="675.0" y="194.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">formatage français, sans dépendance</text>
<line x1="520.0" y1="154.0" x2="546.0" y2="160.0" stroke="#2e9b4f" stroke-width="1.4" stroke-dasharray="4 4" marker-end="url(#md-g)"/>
<line x1="520.0" y1="234.0" x2="546.0" y2="190.0" stroke="#2e9b4f" stroke-width="1.4" stroke-dasharray="4 4" marker-end="url(#md-g)"/>
<text x="410.0" y="300.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#1f2328" font-weight="600" text-anchor="middle">Une FormatException nomme le champ refusé ; le modèle ne devine jamais.</text>
<text x="410.0" y="322.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.4" fill="#8a96a3" font-weight="400" text-anchor="middle">14 tests de domaine, sans écran ni serveur.</text>
</svg>
<figcaption>Le domaine convertit le JSON à la frontière, puis reste typé ; `Dates` centralise le formatage français.</figcaption>
</figure>

## Dates et prêts

```dart
static DateTime jour(DateTime d) => DateTime(d.year, d.month, d.day);

static int joursEntre(DateTime debut, DateTime fin) =>
    jour(fin).difference(jour(debut)).inDays;

static String court(DateTime d) => '${d.day} ${_mois[d.month - 1]} ${d.year}';
```

`Dates.jour` supprime l'heure pour que la différence en jours ne dépende pas de l'heure d'exécution. `joursEntre` compte des jours calendaires, pas des millisecondes. `court` produit « 10 déc. 2026 » et `euros` produit « 4,50 € » : le formatage est une règle du domaine, pas une décoration d'écran.

```dart
bool get enCours => retour == null;

int joursDeRetard(DateTime maintenant) {
  if (!enCours) return 0;
  final jours = Dates.joursEntre(finPrevue, maintenant);
  return jours > 0 ? jours : 0;
}
```

Un emprunt rendu n'est jamais en retard, même si sa date d'échéance est passée. Un emprunt en cours compte les jours entre l'échéance et aujourd'hui, sans valeur négative. Les dates arrivent en ISO 8601 (`2026-12-01`) et `DateTime.parse` les lit directement.

```dart
/// Gravité d'une notification affichée à l'adhérent.
enum NiveauAlerte {
  info,
  avertissement,
  retard;

  static NiveauAlerte depuis(String? valeur) => switch (valeur) {
    'retard' => NiveauAlerte.retard,
    'avertissement' => NiveauAlerte.avertissement,
    _ => NiveauAlerte.info,
  };

  String get libelle => switch (this) {
    NiveauAlerte.info => 'Information',
    NiveauAlerte.avertissement => 'Échéance proche',
    NiveauAlerte.retard => 'Retard',
  };
}
```

Le niveau d'alerte est un `enum` enrichi : `depuis` traduit la chaîne de l'API, `libelle` fournit le texte français. Le `switch` est exhaustif : ajouter un niveau sans mettre à jour `libelle` ne compile pas. C'est exactement l'usage de `sealed`/`switch` du chapitre 1, ici sur un `enum`.

## Les tests du domaine

```bash
flutter test test/domaine --reporter json > resultats-tests.json
python outils/resume_tests.py resultats-tests.json --noms
```

<p class="res">Résultat</p>

```text
tests : 14 réussis, 0 échecs, 0 ignorés
durée : 2.5 s
   Alerte lit les trois niveaux
   Alerte nomme les niveaux pour l'écran
   Dates écrit une date courte en français
   Dates écrit un montant avec la virgule et le symbole euro
   Dates compte les jours entre deux dates sans l'heure
   Emprunt compte neuf jours de retard au 10 décembre
   Emprunt ne compte pas de retard avant l'échéance
   Emprunt un emprunt rendu n'est jamais en retard
   Emprunt lit les dates ISO et un retour absent
   Livre lit la fiche publiée par l'API
   Livre disponible vaut vrai quand le champ manque
   Livre refuse un ISBN qui n'a pas treize chiffres
   Livre refuse une année absente ou nulle
   Livre deux fiches identiques sont égales
```

Les quatorze tests couvrent la lecture d'une fiche, les valeurs par défaut, les refus d'ISBN et d'année, l'égalité, le retard, les dates ISO et le formatage. `throwsA(isA<FormatException>())` vérifie le **type** de l'erreur, ce qui empêche un `TypeError` accidentel de passer pour une validation. `flutter_test` sert de lanceur ; aucun widget n'est construit.

<div class="box piege" markdown="1">
Piège : les conversions qui échouent au mauvais moment

`json['annee'] as int` lève un `TypeError` si le champ vaut `"1862"` ; ce n'est pas une `FormatException` et le message est illisible. Le projet teste le type avant de convertir. Autre piège : `DateTime.parse('2026-12-01')` crée une date **locale** à minuit ; comparer deux dates à des heures différentes fausse le compte de jours, d'où `Dates.jour`. Enfin, `toStringAsFixed(2)` arrondit : ne l'utilisez pas pour des calculs monétaires, seulement pour l'affichage.
</div>

## TP guidé

1. Exécutez les deux formes du programme et les tests :

```bash
dart run tool/fiche_demo.dart
dart run tool/fiche_demo.dart --invalide
flutter test test/domaine
```

2. Ajoutez dans `Livre.depuisJson` un refus quand `genre` dépasse 40 caractères. Ajoutez le test correspondant.
3. Modifiez `Dates.euros` pour afficher « EUR » au lieu de « € ». Quels tests échouent ? Pourquoi est-ce rassurant ?

<div class="box test" markdown="1">
Exercices

★ Pourquoi `response.body` peut-il abîmer les accents, et que fait `utf8.decode(bodyBytes)` ?

★★ Ajoutez une validation de longueur sur `genre` et un test qui vérifie le message.

★★★ Quelle différence entre `TypeError` et `FormatException` quand un champ JSON a le mauvais type ? Comment le client HTTP du chapitre 4 traduit-il les deux ?
</div>

## Mini-projet

Ajoutez à `Livre` une méthode `String get cote` qui produit `RO-1942-CAM` (deux lettres du genre, année, trois lettres de l'auteur, sans accents), puis testez trois cas dont un genre absent. Utilisez `Dates` ou une petite fonction de normalisation, sans dépendance externe.

## À retenir

- La conversion JSON → objet est une frontière : on valide une fois, puis on fait confiance au type.
- `FormatException` porte un message métier ; `TypeError` est un bug de conversion.
- `Dates.jour` rend les différences de jours stables.
- Le formatage français appartient au domaine, pas au widget.
- Quatorze tests de domaine protègent les règles sans lancer l'application.

# L'API et son client : HTTP, erreurs, conflits {.chap4}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- interroger l'API de démonstration et lire ses réponses JSON ;
- écrire un client HTTP qui traduit les erreurs en deux exceptions seulement ;
- tester le client avec `MockClient`, sans serveur ;
- comprendre qu'un 409 est une réponse métier, pas une panne.
</div>

<div class="box clair" markdown="1">
En clair

L'application ne parle jamais directement à `http` : elle dépend d'un **contrat** (`ClientBibliotheque`) et reçoit une implémentation. Le client HTTP a trois responsabilités : construire l'URL, décoder le corps en UTF-8, traduire chaque issue en un objet que l'interface sait afficher. Une réponse 2xx devient un modèle ; un 4xx/5xx devient `ErreurApi` avec le `detail` du serveur ; un délai devient `DelaiDepasse` ; une connexion refusée devient `ErreurApi` sans statut.
</div>

## L'API de démonstration

```bash
demarrer_api
echo "recherche « etranger » (sans accent) :"
curl -s 'http://127.0.0.1:8093/livres?titre=etranger' | python -m json.tool --no-ensure-ascii
echo
echo "pénalités du membre 1 :"
curl -s http://127.0.0.1:8093/emprunts/penalites/1 | python -m json.tool --no-ensure-ascii
```

<p class="res">Résultat</p>

```text
recherche « etranger » (sans accent) :
[
    {
        "isbn": "9782070360024",
        "titre": "L'Étranger",
        "auteur": "Albert Camus",
        "genre": "roman",
        "annee": 1942,
        "disponible": false
    }
]

pénalités du membre 1 :
{
    "idMembre": 1,
    "montant": 4.5
}
```

L'API écoute sur 8093 et vit en mémoire. Sa date est fixée au **10 décembre 2026** : les retards et les échéances sont donc reproductibles. Elle connaît douze livres, deux membres, quatre prêts initiaux, et applique les règles du fil rouge : 21 jours de prêt, trois emprunts maximum, 0,50 € par jour de retard. La recherche sur `titre` ignore les accents : « etranger » trouve « L'Étranger ». `POST /admin/reset` remet l'état initial ; les scripts l'appellent avant chaque scénario.

| Méthode et chemin | Réponse | Usage |
|---|---|---|
| `GET /livres?titre=` | liste de livres avec `disponible` | catalogue, recherche |
| `GET /livres/{isbn}` | un livre ou 404 | fiche |
| `GET /emprunts/membre/{id}` | prêts du membre | écran Emprunts |
| `POST /emprunts` | 201 + `Location`, ou 409 | emprunter |
| `POST /emprunts/{id}/retour` | 200, ou 409 si déjà rendu | rendre |
| `GET /emprunts/penalites/{id}` | `{idMembre, montant}` | pénalités |
| `GET /notifications?idMembre=` | alertes triées | badge et écran |
| `POST /admin/reset` | 204 | remise à zéro |

## Le contrat

```dart
abstract interface class ClientBibliotheque {
  Future<List<Livre>> listerLivres({String? recherche});

  Future<Livre> trouverLivre(String isbn);

  Future<List<Emprunt>> empruntsDuMembre(int idMembre);

  Future<Emprunt> emprunter(String isbn, int idMembre);

  Future<Emprunt> rendre(int idEmprunt);

  Future<double> penalites(int idMembre);

  Future<List<Alerte>> alertes(int idMembre);
}
```

Sept méthodes, deux exceptions. `ErreurApi` porte un statut **nullable** : `null` signifie que la requête n'a pas abouti (réseau, réponse illisible). `DelaiDepasse` porte le délai pour que le message soit explicite. L'interface ne connaît que ces types ; elle n'a jamais à interpréter un code HTTP ni un texte de socket.

## Le client HTTP

```dart
class ApiBibliotheque implements ClientBibliotheque {
  ApiBibliotheque({
    required Uri base,
    http.Client? client,
    this.jeton,
    Duration delai = const Duration(seconds: 5),
  }) : _base = base,
       _http = client ?? http.Client(),
       _delai = delai;

  final Uri _base;
  final http.Client _http;
  final Future<String?> Function()? jeton;
  final Duration _delai;

  Future<Map<String, String>> _entetes({bool json = false}) async {
    final entetes = <String, String>{};
    if (json) {
      entetes['Content-Type'] = 'application/json; charset=utf-8';
    }
    final valeur = await jeton?.call();
    if (valeur != null) {
      entetes['Authorization'] = 'Bearer $valeur';
    }
    return entetes;
  }

  Uri _uri(String chemin, [Map<String, String>? requete]) =>
      _base.replace(path: chemin, queryParameters: requete);

  Future<dynamic> _obtenir(
    String chemin, {
    Map<String, String>? requete,
  }) async {
    try {
      final reponse = await _http
          .get(_uri(chemin, requete), headers: await _entetes())
          .timeout(_delai);
      return _lire(reponse);
    } on TimeoutException {
      throw DelaiDepasse(_delai);
    } on http.ClientException catch (e) {
      throw ErreurApi(null, 'API injoignable : ${e.message}');
    }
  }

  Future<dynamic> _envoyer(String chemin, Map<String, Object?> corps) async {
    try {
      final reponse = await _http
          .post(
            _uri(chemin),
            headers: await _entetes(json: true),
            body: jsonEncode(corps),
          )
          .timeout(_delai);
      return _lire(reponse);
    } on TimeoutException {
      throw DelaiDepasse(_delai);
    } on http.ClientException catch (e) {
      throw ErreurApi(null, 'API injoignable : ${e.message}');
    }
  }
```

Le constructeur accepte un `http.Client` : en production, il en crée un ; en test, on injecte `MockClient`. Le paramètre s'appelle `client` et non `http`, pour ne pas masquer le préfixe de bibliothèque. `_uri` remplace le chemin et les paramètres sur l'URL de base, ce qui évite les concaténations fragiles. `_obtenir` et `_envoyer` appliquent le même délai et traduisent les deux familles d'échec réseau.

```dart
dynamic _lire(http.Response reponse) {
  final corps = utf8.decode(reponse.bodyBytes);
  dynamic json;
  try {
    json = corps.isEmpty ? null : jsonDecode(corps);
  } on FormatException {
    throw ErreurApi(reponse.statusCode, 'réponse illisible du serveur');
  }
  if (reponse.statusCode < 200 || reponse.statusCode >= 300) {
    final message = json is Map && json['detail'] is String
        ? json['detail'] as String
        : 'HTTP ${reponse.statusCode}';
    throw ErreurApi(reponse.statusCode, message);
  }
  return json;
}
```

`_lire` décode toujours `bodyBytes` en UTF-8, même si le serveur annonce un autre jeu de caractères. Si le corps n'est pas du JSON, l'erreur devient « réponse illisible du serveur ». Si le statut n'est pas 2xx, le `detail` du ProblemDetail (RFC 9457) est préféré au code nu. `_liste` vérifie que la réponse est bien une liste et transforme chaque élément, en traduisant `FormatException` et `TypeError` en `ErreurApi` : aucune exception de bas niveau ne remonte à l'écran.

<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="840" height="360" viewBox="0 0 840 360" role="img">
<defs>
<marker id="ht-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ht-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ht-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ht-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ht-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ht-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ht-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="ht-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs>
<rect x="0.0" y="0.0" width="840.0" height="360.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/>
<text x="420.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Un client, deux exceptions, aucun message technique à l'écran</text>
<rect x="20.0" y="58.0" width="240.0" height="175.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.7"/>
<text x="140.0" y="82.0" font-family="Consolas, 'Courier New', monospace" font-size="9.4" fill="#0f3a5f" font-weight="700" text-anchor="middle">ApiBibliotheque</text>
<text x="38.0" y="108.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="start">listerLivres()</text>
<text x="38.0" y="127.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="start">trouverLivre(isbn)</text>
<text x="38.0" y="146.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="start">emprunter() · rendre()</text>
<text x="38.0" y="165.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="start">penalites()</text>
<text x="38.0" y="184.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="start">alertes()</text>
<text x="140.0" y="220.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">délai 5 s · UTF-8</text>
<line x1="262.0" y1="145.0" x2="298.0" y2="145.0" stroke="#0f3a5f" stroke-width="2" marker-end="url(#ht-a)"/>
<rect x="300.0" y="120.0" width="150.0" height="50.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.6"/>
<text x="375.0" y="150.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#2f7ed8" font-weight="700" text-anchor="middle">http.Client</text>
<line x1="452.0" y1="130.0" x2="520.0" y2="82.0" stroke="#2e9b4f" stroke-width="1.8" marker-end="url(#ht-g)"/>
<line x1="452.0" y1="140.0" x2="520.0" y2="150.0" stroke="#c26a00" stroke-width="1.8" marker-end="url(#ht-o)"/>
<line x1="452.0" y1="152.0" x2="520.0" y2="222.0" stroke="#d9472b" stroke-width="1.8" marker-end="url(#ht-r)"/>
<line x1="452.0" y1="162.0" x2="520.0" y2="292.0" stroke="#7b4bb3" stroke-width="1.8" marker-end="url(#ht-p)"/>
<rect x="522.0" y="48.0" width="290.0" height="58.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/>
<text x="667.0" y="70.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#2e9b4f" font-weight="700" text-anchor="middle">2xx</text>
<text x="667.0" y="90.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.0" fill="#1f2328" font-weight="400" text-anchor="middle">JSON → Livre, Emprunt, Alerte</text>
<rect x="522.0" y="116.0" width="290.0" height="68.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.6"/>
<text x="667.0" y="138.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#c26a00" font-weight="700" text-anchor="middle">4xx / 5xx</text>
<text x="667.0" y="158.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.0" fill="#1f2328" font-weight="400" text-anchor="middle">detail du ProblemDetail → ErreurApi</text>
<text x="667.0" y="174.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">jamais « HTTP 409 » nu</text>
<rect x="522.0" y="194.0" width="290.0" height="58.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.6"/>
<text x="667.0" y="216.0" font-family="Consolas, 'Courier New', monospace" font-size="9.2" fill="#d9472b" font-weight="700" text-anchor="middle">TimeoutException</text>
<text x="667.0" y="236.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.0" fill="#1f2328" font-weight="400" text-anchor="middle">→ DelaiDepasse(5 s)</text>
<rect x="522.0" y="264.0" width="290.0" height="58.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.6"/>
<text x="667.0" y="286.0" font-family="Consolas, 'Courier New', monospace" font-size="9.0" fill="#7b4bb3" font-weight="700" text-anchor="middle">http.ClientException</text>
<text x="667.0" y="306.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="middle">→ ErreurApi(null, « API injoignable »)</text>
<text x="420.0" y="342.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.6" fill="#1f2328" font-weight="600" text-anchor="middle">utf8.decode(bodyBytes) : les accents ne dépendent pas de l'en-tête du serveur.</text>
</svg>
<figcaption>Quatre issues, deux exceptions : le reste de l'application n'a pas à connaître HTTP.</figcaption>
</figure>

## Les tests du client

```bash
flutter test test/donnees --reporter json > resultats-tests.json
python outils/resume_tests.py resultats-tests.json --noms
```

<p class="res">Résultat</p>

```text
tests : 7 réussis, 0 échecs, 0 ignorés
durée : 2.0 s
   liste les livres et transmet la recherche
   traduit un 404 et son ProblemDetail
   traduit un 409 d'emprunt
   refuse une réponse qui n'est pas du JSON
   abandonne après le délai
   lit les pénalités et les notifications
   signale une API injoignable
```

`MockClient` remplace le transport : la requête ne sort pas de la machine. Le premier test vérifie l'URL et le paramètre `titre`. Le test 404 vérifie le statut et le message du `detail`. Le test 409 vérifie aussi le corps **envoyé** (`isbn`, `idMembre`). Les tests suivants couvrent une réponse non JSON, un délai de 30 ms face à une réponse de 200 ms, les pénalités et notifications, et une `ClientException`. Sept tests, aucun serveur.

<div class="box piege" markdown="1">
Piège : un 409 n'est pas une panne

Quand le serveur répond 409 « déjà emprunté », le réseau fonctionne, l'API fonctionne, la règle métier s'applique. L'interface doit afficher le message et laisser l'utilisateur revenir au catalogue ; elle ne doit ni réessayer automatiquement, ni proposer « Réessayer » comme pour une panne. Le code distingue les deux par le statut : `409` pour un conflit métier, `null` pour une requête qui n'a pas abouti. Cette distinction vient d'être testée.
</div>

## Le conflit, de bout en bout

```bash
demarrer_api
curl -s -X POST http://127.0.0.1:8093/admin/reset -o /dev/null
echo "premier emprunt d'un livre libre :"
curl -s -X POST -H 'Content-Type: application/json' \
    -d '{"isbn":"9782070612758","idMembre":1}' \
    -w '\nHTTP %{http_code}\n' http://127.0.0.1:8093/emprunts
echo
echo "deuxième emprunt du même livre :"
curl -s -X POST -H 'Content-Type: application/json' \
    -d '{"isbn":"9782070612758","idMembre":1}' \
    -w '\nHTTP %{http_code}\n' http://127.0.0.1:8093/emprunts
curl -s -X POST http://127.0.0.1:8093/admin/reset -o /dev/null
```

<p class="res">Résultat</p>

```text
premier emprunt d'un livre libre :
{"id":5,"isbn":"9782070612758","idMembre":1,"debut":"2026-12-10","finPrevue":"2026-12-31","retour":null,"titre":"Le Petit Prince"}
HTTP 201

deuxième emprunt du même livre :
{"type":"about:blank","title":"Conflit","status":409,"detail":"« Le Petit Prince » est déjà emprunté"}
HTTP 409
```

Le premier emprunt renvoie **201** avec un identifiant, une date de début et une échéance à 21 jours. Le second renvoie **409** avec un ProblemDetail dont le `detail` est directement affichable. Le script remet l'API à zéro à la fin : la campagne suivante repart d'un état connu.

## TP guidé

1. Lancez l'API et interrogez-la à la main :

```bash
dart run tool/serveur_demo.dart --port 8093 &
curl -s 'http://127.0.0.1:8093/livres?titre=etranger' | python -m json.tool
curl -s http://127.0.0.1:8093/emprunts/penalites/1
```

2. Provoquez un 404 avec un ISBN inconnu, puis un 400 avec un corps vide. Notez les `detail`.
3. Dans `test/donnees/api_bibliotheque_test.dart`, ajoutez un test qui vérifie qu'une réponse 500 sans `detail` produit le message `HTTP 500`.

<div class="box test" markdown="1">
Exercices

★ Listez les quatre issues d'une requête et l'exception ou l'état d'écran correspondant.

★★ Pourquoi `Uri.replace(path:)` est-il plus sûr qu'une concaténation de chaînes ? Que se passe-t-il si l'URL de base contient déjà un chemin `/api` ?

★★★ Pourquoi un 409 ne doit-il pas être réessayé automatiquement ? Décrivez le comportement attendu de l'écran dans les deux cas (409 et API injoignable).
</div>

## Mini-projet

Ajoutez à l'API de démonstration une route `GET /livres/genre/{genre}` qui renvoie les livres du genre, sans accents, puis une méthode `listerParGenre` au contrat et au client. Testez-la avec `MockClient` et avec `curl`. Vous venez d'étendre un contrat sans toucher à l'interface.

## À retenir

- L'interface dépend d'un contrat, pas de `http`.
- Le client traduit chaque issue en `ErreurApi` ou `DelaiDepasse`.
- `bodyBytes` + `utf8.decode` protège les accents.
- Le `detail` d'un ProblemDetail est le message à afficher.
- Un 409 est une règle métier ; une panne réseau n'a pas de statut.
- `MockClient` teste le client sans serveur et sans attente réelle.

# Le premier écran : catalogue, fiche, recherche {.chap5}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- assembler l'application : `MaterialApp`, routes, coquille à trois onglets ;
- brancher un `ChangeNotifier` sur un écran avec `ListenableBuilder` ;
- construire le catalogue, la fiche et la recherche, avec chargement et erreur ;
- produire un build web et le vérifier avec des captures réelles.
</div>

<div class="box clair" markdown="1">
En clair

Un écran Flutter est une fonction du **state** : quand l'état change, `ListenableBuilder` reconstruit la partie abonnée. Le state du catalogue (livres, chargement, erreur, recherche) vit dans `CatalogueEtat`, pas dans le widget. L'écran lit cet état et déclenche des actions ; il ne calcule ni les règles ni les appels HTTP. Cette séparation rend l'écran testable avec une doublure et le domaine testable sans écran.
</div>

<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="840" height="390" viewBox="0 0 840 390" role="img">
<defs>
<marker id="wg-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="wg-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="wg-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="wg-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="wg-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="wg-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="wg-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="wg-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs>
<rect x="0.0" y="0.0" width="840.0" height="390.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/>
<text x="420.0" y="26.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">L'arbre des widgets : une seule application, quatre écrans</text>
<rect x="320.0" y="42.0" width="200.0" height="52.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.8"/>
<text x="420.0" y="64.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#0f3a5f" font-weight="700" text-anchor="middle">MaterialApp</text>
<text x="420.0" y="82.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">thème + onGenerateRoute</text>
<line x1="420.0" y1="95.0" x2="420.0" y2="110.0" stroke="#0f3a5f" stroke-width="1.8" marker-end="url(#wg-a)"/>
<rect x="320.0" y="112.0" width="200.0" height="48.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.8"/>
<text x="420.0" y="133.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#2f7ed8" font-weight="700" text-anchor="middle">Coquille</text>
<text x="420.0" y="150.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">trois onglets, trois routes</text>
<line x1="420.0" y1="160.0" x2="420.0" y2="180.0" stroke="#8a96a3" stroke-width="1.4"/>
<line x1="105.0" y1="180.0" x2="735.0" y2="180.0" stroke="#8a96a3" stroke-width="1.4"/>
<line x1="110.0" y1="180.0" x2="110.0" y2="192.0" stroke="#8a96a3" stroke-width="1.2"/>
<rect x="20.0" y="193.0" width="180.0" height="60.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.6"/>
<text x="110.0" y="216.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#0f3a5f" font-weight="700" text-anchor="middle">NavigationBar</text>
<text x="110.0" y="235.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">3 destinations</text>
<line x1="312.0" y1="180.0" x2="312.0" y2="192.0" stroke="#8a96a3" stroke-width="1.2"/>
<rect x="222.0" y="193.0" width="180.0" height="60.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/>
<text x="312.0" y="216.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#2e9b4f" font-weight="700" text-anchor="middle">CatalogueEcran</text>
<text x="312.0" y="235.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">liste + recherche</text>
<line x1="514.0" y1="180.0" x2="514.0" y2="192.0" stroke="#8a96a3" stroke-width="1.2"/>
<rect x="424.0" y="193.0" width="180.0" height="60.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.6"/>
<text x="514.0" y="216.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#c26a00" font-weight="700" text-anchor="middle">EmpruntsEcran</text>
<text x="514.0" y="235.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">prêts + pénalités</text>
<line x1="716.0" y1="180.0" x2="716.0" y2="192.0" stroke="#8a96a3" stroke-width="1.2"/>
<rect x="626.0" y="193.0" width="180.0" height="60.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.6"/>
<text x="716.0" y="216.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#7b4bb3" font-weight="700" text-anchor="middle">AlertesEcran</text>
<text x="716.0" y="235.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">veille + badge</text>
<line x1="300.0" y1="255.0" x2="360.0" y2="296.0" stroke="#2e9b4f" stroke-width="1.6" marker-end="url(#wg-g)"/>
<text x="320.0" y="278.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.2" fill="#2e9b4f" font-weight="600" text-anchor="end">ouvrir</text>
<rect x="360.0" y="298.0" width="250.0" height="52.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/>
<text x="485.0" y="320.0" font-family="Consolas, 'Courier New', monospace" font-size="9.2" fill="#2e9b4f" font-weight="700" text-anchor="middle">DetailEcran</text>
<text x="485.0" y="338.0" font-family="Consolas, 'Courier New', monospace" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">pushNamed('/livre/isbn')</text>
<text x="420.0" y="372.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#1f2328" font-weight="600" text-anchor="middle">L'état est passé aux écrans ; l'interface ne connaît que le client abstrait.</text>
</svg>
<figcaption>L'arbre réel : une coquille, trois onglets, une fiche atteinte par l'ISBN.</figcaption>
</figure>

## La coquille et les routes

```dart
  bottomNavigationBar: NavigationBar(
    selectedIndex: onglet,
    onDestinationSelected: (index) {
      if (index == onglet) return;
      Navigator.of(context).pushReplacementNamed(_routes[index]);
    },
    destinations: [
      const NavigationDestination(
        icon: Icon(Icons.menu_book_outlined),
        selectedIcon: Icon(Icons.menu_book),
        label: 'Catalogue',
      ),
      const NavigationDestination(
        icon: Icon(Icons.local_library_outlined),
        selectedIcon: Icon(Icons.local_library),
        label: 'Emprunts',
      ),
      NavigationDestination(
        icon: Badge(
          isLabelVisible: alertes.nombre > 0,
          label: Text('${alertes.nombre}'),
          child: const Icon(Icons.notifications_outlined),
        ),
        selectedIcon: Badge(
          isLabelVisible: alertes.nombre > 0,
          label: Text('${alertes.nombre}'),
          child: const Icon(Icons.notifications),
        ),
        label: 'Alertes',
      ),
    ],
  ),
),
```

`Coquille` ne possède pas d'état : elle reçoit les trois états et l'onglet courant. Le `switch` choisit l'écran ; `NavigationBar` remplace la route au lieu d'empiler, ce qui garde une adresse lisible (`/#/emprunts`, `/#/alertes`) et un bouton retour cohérent. Le badge écoute `alertes.nombre` : il se met à jour quand la veille recharge les notifications.

```dart
if (nom.startsWith('/livre/')) {
  final argument = settings.arguments;
  return _page(
    settings,
    DetailEcran(
      isbn: nom.substring('/livre/'.length),
      livreInitial: argument is Livre ? argument : null,
      client: widget.client,
      catalogue: _catalogue,
      emprunts: _emprunts,
      alertes: _alertes,
    ),
  );
}
```

`onGenerateRoute` construit chaque page à la demande. La route `/livre/<isbn>` transmet l'ISBN dans l'URL et, si le catalogue l'a déjà, l'objet `Livre` en argument : la fiche s'affiche immédiatement puis se revalide. Une route inconnue affiche un écran de secours avec un retour au catalogue.

## L'état du catalogue

```dart
import 'package:flutter/foundation.dart';

import '../domaine/livre.dart';
import '../donnees/client_bibliotheque.dart';

/// L'état du catalogue : données, chargement, erreur et recherche courante.
class CatalogueEtat extends ChangeNotifier {
  CatalogueEtat(this._client);

  final ClientBibliotheque _client;

  List<Livre> _livres = const [];
  bool _chargement = false;
  String? _erreur;
  String _recherche = '';
  int _version = 0;

  List<Livre> get livres => _livres;
  bool get chargement => _chargement;
  String? get erreur => _erreur;
  String get recherche => _recherche;

  Future<void> charger({String? recherche}) async {
    final texte = recherche ?? _recherche;
    _recherche = texte;
    final version = ++_version;
    _chargement = true;
    _erreur = null;
    notifyListeners();

    try {
      final livres = await _client.listerLivres(recherche: texte);
      if (version != _version) {
        return; // une réponse plus récente a pris la main
      }
      _livres = livres;
    } on ErreurApi catch (e) {
      if (version != _version) return;
      _erreur = e.message;
    } on DelaiDepasse catch (e) {
      if (version != _version) return;
      _erreur = e.toString();
    } finally {
      if (version == _version) {
        _chargement = false;
        notifyListeners();
      }
    }
  }
}
```

`charger` incrémente `_version` avant chaque requête. À la fin, si une requête plus récente a pris la main, la réponse ancienne est ignorée. Sans ce compteur, une recherche lente pourrait écraser une recherche récente. Le drapeau `chargement` est remis à `false` dans `finally`, et `notifyListeners` prévient l'écran. Les erreurs sont stockées en texte : `ErreurApi` et `DelaiDepasse` ont déjà un message lisible.

## Le catalogue et la recherche

```dart
          Expanded(
            child: vide && etat.chargement
                ? const IndicateurChargement(
                    message: 'Chargement du catalogue…',
                  )
                : vide
                ? MessageVide(
                    icone: Icons.menu_book,
                    titre: etat.recherche.isEmpty
                        ? 'Catalogue vide'
                        : 'Aucun résultat',
                    detail: etat.recherche.isEmpty
                        ? 'Tirez vers le bas pour réessayer.'
                        : 'Aucun livre ne correspond à « ${etat.recherche} ».',
                  )
                : RefreshIndicator(
                    onRefresh: () => etat.charger(),
                    child: ListView.builder(
                      padding: const EdgeInsets.fromLTRB(12, 8, 12, 16),
                      itemCount: etat.livres.length,
                      itemBuilder: (context, index) {
                        final livre = etat.livres[index];
                        return CarteLivre(
                          livre: livre,
                          onTap: () => _ouvrir(livre),
                        );
                      },
                    ),
                  ),
          ),
        ],
      );
    },
  ),
);
```

L'écran enchaîne les cas : barre de progression, bandeau d'erreur avec « Réessayer », chargement initial, message vide, puis liste. `RefreshIndicator` permet de tirer vers le bas pour recharger. Le champ de recherche appelle `charger(recherche: texte)` à la validation : la requête part avec le paramètre `titre`, l'API ignore les accents, et le message vide distingue « catalogue vide » de « aucun résultat ».

## La fiche

La fiche reçoit l'ISBN, éventuellement un livre déjà connu, et les trois états. Elle affiche le titre, l'auteur, l'année, le genre, la disponibilité, les règles de prêt et le bouton d'action. Le bouton est désactivé si le livre est indisponible, si un envoi est en cours ou si l'emprunt vient d'être enregistré. Un `SnackBar` confirme l'opération ; un bandeau affiche l'erreur sinon.

```dart
FilledButton.icon(
  onPressed: livre.disponible && !_emprunte && !_envoi
      ? () => _emprunter(livre)
      : null,
  icon: _envoi
      ? const SizedBox(
          width: 18,
          height: 18,
          child: CircularProgressIndicator(strokeWidth: 2),
        )
      : const Icon(Icons.bookmark_add_outlined),
  label: Text(
    _emprunte
        ? 'Emprunt enregistré'
        : !livre.disponible
        ? 'Indisponible'
        : 'Emprunter',
  ),
),
```

## Construire pour le web

```bash
flutter build web --release \
    --dart-define=API_BASE_URL=http://127.0.0.1:8093 \
    --dart-define=ACTIVER_SEMANTIQUE=true
echo
du -sh build/web
ls -l build/web/main.dart.js | awk '{print "main.dart.js :", $5, "octets"}'
```

<p class="res">Résultat</p>

```text
Compiling lib\main.dart for the Web...                          
Wasm dry run succeeded. Consider building and testing your application with the `--wasm` flag. See docs for more info: https://docs.flutter.dev/platform-integration/web/wasm
Use --no-wasm-dry-run to disable these warnings.
Font asset "MaterialIcons-Regular.otf" was tree-shaken, reducing it from 1645184 to 3452 bytes (99.8% reduction). Tree-shaking can be disabled by providing the --no-tree-shake-icons flag when building your app.
Compiling lib\main.dart for the Web...                             37,4s
√ Built build\web

41M	build/web
main.dart.js : 2682414 octets
```

Le build release compile Dart en JavaScript, réduit les icônes à 3 452 octets et produit `build/web` (41 Mo, dont un `main.dart.js` de 2 683 778 octets). Les deux `--dart-define` figent l'adresse de l'API et l'activation de la sémantique. Le build est un artefact : il ne contient ni code source Dart lisible ni secret.

```bash
demarrer_api
servir_web
python outils/captures.py catalogue sorties/ch06/03-catalogue.png
python outils/captures.py detail sorties/ch06/04-detail.png
python outils/captures.py recherche sorties/ch06/05-recherche.png
arreter_web
arreter_api
```

<p class="res">Résultat</p>

```text
catalogue : Catalogue | L'Étranger Albert Camus · 1942 Emprunté | Germinal Émile Zola · 1885 Disponible | Candide Voltaire · 1759 Disponible | Les Misérables Victor Hugo · 1862 Emprunté | Notre-Dame de Paris Victor Hugo · 1831 Emprunté | Le Petit Prince Antoine de Saint-Exupéry · 1943 Disponible | Vingt mille lieues sous les mers Jules Verne · 1870 Disponible | Les Trois Mousquetaires Alexandre Dumas · 1844 D
capture : sorties\ch06\03-catalogue.png
fiche : Back | Fiche du livre | Les Misérables | Victor Hugo · 1862 | ISBN 9782253096337 | Prêt : 21 jours · 3 emprunts maximum | 0,50 € par jour de retard | Indisponible
capture : sorties\ch06\04-detail.png
recherche : Catalogue | Les Misérables Victor Hugo · 1862 Emprunté
capture : sorties\ch06\05-recherche.png
```

Le script démarre l'API, sert `build/web` sur 8094, puis Playwright remet l'API à zéro et visite trois scénarios. Le texte affiché est lu dans le DOM réel ; la capture suivante montre le catalogue servi.

<figure><img src="code/bibliotheque-flutter/sorties/ch06/03-catalogue.png" alt="Le catalogue servi par le build web : disponibilité réelle et badge de notifications."><figcaption>Le catalogue servi par le build web : disponibilité réelle et badge de notifications.</figcaption></figure>

## Les tests d'interface

Les sept tests du chapitre 2 construisent l'application avec `FauxClient` et avancent l'horloge (`horloge: () => maintenant`). Ils vérifient l'affichage, la recherche, l'erreur puis le nouvel essai, l'ouverture de la fiche, la désactivation, l'emprunt et le conflit. `pumpAndSettle` laisse les animations et les futures se terminer ; `veilleActive: false` évite qu'une minuterie ne fasse échouer le test.

<div class="box piege" markdown="1">
Piège : le `BuildContext` après un `await`

Après `await Navigator.pushNamed(...)`, l'écran peut avoir été détruit. Utiliser `context` sans vérifier `mounted` lève une exception. Le catalogue fait `if (!mounted) return;` avant de recharger. Même règle dans `_emprunter` : le `ScaffoldMessenger` est capturé **avant** l'appel asynchrone, puis `mounted` est vérifié avant `setState`. Autre piège propre au web : le canvas Flutter n'expose pas de boutons HTML ; sans `ACTIVER_SEMANTIQUE`, Playwright ne voit que du vide.
</div>

## TP guidé

1. Lancez l'application en développement sur le web :

```bash
flutter run -d chrome --dart-define=API_BASE_URL=http://127.0.0.1:8093
```

2. Recherchez « mis », ouvrez « Les Misérables », revenez : le catalogue se recharge et la disponibilité reflète l'emprunt.
3. Coupez l'API et appuyez sur « Réessayer » : le bandeau doit rester lisible, sans exception dans la console.

<div class="box test" markdown="1">
Exercices

★ Pourquoi `onGenerateRoute` plutôt qu'une table de routes statique ? Quelle page produit `/livre/9782253096337` ?

★★ Pourquoi le catalogue se recharge-t-il après le retour de la fiche (`await pushNamed` puis `charger`) ?

★★★ Expliquez le compteur `_version` de `CatalogueEtat`. Décrivez le bug qui apparaît si on le supprime et deux recherches sont lancées coup sur coup.
</div>

## Mini-projet

Ajoutez au catalogue un filtre par genre : une rangée de `FilterChip` (roman, conte, aventure) qui appelle `charger(recherche: ...)` ou une nouvelle méthode du client. Gardez l'état du filtre dans `CatalogueEtat` et ajoutez un test de widget.

## À retenir

- L'écran lit un état ; il ne fusionne pas données et affichage.
- `onGenerateRoute` garde des adresses partageables, y compris sur le web.
- `ListenableBuilder` reconstruit seulement la partie abonnée.
- Un compteur de version empêche une vieille réponse d'écraser une récente.
- `mounted` se vérifie après chaque `await` qui touche l'interface.
- Le build web est un artefact statique ; la sémantique sert aux tests.

# Emprunter : un geste, trois états synchronisés {.chap6}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- suivre un clic d'emprunt du bouton jusqu'au serveur et retour ;
- mettre à jour la fiche, le catalogue et le badge sans rechargement manuel ;
- distinguer un succès 201 d'un conflit 409 dans l'interface ;
- prouver le parcours par un test de widget et une capture.
</div>

<div class="box clair" markdown="1">
En clair

Emprunter n'est pas « appeler une API ». C'est un **geste** qui change trois vues : la fiche (le livre devient indisponible), le catalogue (la pastille passe à « Emprunté ») et les notifications (le badge peut changer). Le serveur reste la source de vérité : l'écran met à jour localement pour être réactif, puis recharge les états pour confirmer. Si le serveur refuse, l'écran revient à l'état réel et affiche le message.
</div>

<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="860" height="370" viewBox="0 0 860 370" role="img">
<defs>
<marker id="em-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="em-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="em-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="em-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="em-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="em-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="em-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="em-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs>
<rect x="0.0" y="0.0" width="860.0" height="370.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/>
<text x="430.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Emprunter : le chemin d'un clic</text>
<rect x="20.0" y="50.0" width="190.0" height="70.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.7"/>
<text x="115.0" y="74.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.0" fill="#0f3a5f" font-weight="700" text-anchor="middle">clic « Emprunter »</text>
<text x="115.0" y="94.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="middle">bouton actif</text>
<line x1="213.0" y1="85.0" x2="222.0" y2="85.0" stroke="#0f3a5f" stroke-width="1.6" marker-end="url(#em-a)"/>
<rect x="225.0" y="50.0" width="190.0" height="70.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.7"/>
<text x="320.0" y="74.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.0" fill="#2f7ed8" font-weight="700" text-anchor="middle">DetailEcran</text>
<text x="320.0" y="94.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="middle">_emprunter()</text>
<line x1="418.0" y1="85.0" x2="427.0" y2="85.0" stroke="#0f3a5f" stroke-width="1.6" marker-end="url(#em-a)"/>
<rect x="430.0" y="50.0" width="190.0" height="70.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.7"/>
<text x="525.0" y="74.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.0" fill="#7b4bb3" font-weight="700" text-anchor="middle">EmpruntsEtat</text>
<text x="525.0" y="94.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="middle">emprunter(isbn)</text>
<line x1="623.0" y1="85.0" x2="632.0" y2="85.0" stroke="#0f3a5f" stroke-width="1.6" marker-end="url(#em-a)"/>
<rect x="635.0" y="50.0" width="190.0" height="70.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.7"/>
<text x="730.0" y="74.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.0" fill="#c26a00" font-weight="700" text-anchor="middle">POST /emprunts</text>
<text x="730.0" y="94.0" font-family="Consolas, 'Courier New', monospace" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="middle">{ isbn, idMembre }</text>
<line x1="700.0" y1="122.0" x2="680.0" y2="196.0" stroke="#2e9b4f" stroke-width="1.8" marker-end="url(#em-g)"/>
<line x1="620.0" y1="122.0" x2="410.0" y2="196.0" stroke="#c26a00" stroke-width="1.8" marker-end="url(#em-o)"/>
<rect x="450.0" y="200.0" width="380.0" height="88.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/>
<text x="640.0" y="224.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#2e9b4f" font-weight="700" text-anchor="middle">201 Created</text>
<text x="640.0" y="246.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#1f2328" font-weight="400" text-anchor="middle">SnackBar « Emprunt n°5… » · chip « Déjà emprunté »</text>
<text x="640.0" y="264.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">catalogue et badge rafraîchis en arrière-plan</text>
<rect x="40.0" y="200.0" width="380.0" height="88.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.8"/>
<text x="230.0" y="224.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#c26a00" font-weight="700" text-anchor="middle">409 Conflict</text>
<text x="230.0" y="246.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#1f2328" font-weight="400" text-anchor="middle">SnackBar : « Le Petit Prince » est déjà emprunté</text>
<text x="230.0" y="264.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">bouton réactivé, aucun succès affiché</text>
<text x="430.0" y="316.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#1f2328" font-weight="600" text-anchor="middle">Après chaque await : mounted avant setState, et un seul envoi à la fois.</text>
<text x="430.0" y="338.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.4" fill="#c26a00" font-weight="600" text-anchor="middle">Un 409 n'est pas une panne : c'est le serveur qui applique la règle.</text>
</svg>
<figcaption>Un clic, quatre maillons, deux issues : le succès rafraîchit, le conflit explique.</figcaption>
</figure>

## Le geste dans la fiche

```dart
Future<void> _emprunter(Livre livre) async {
  final messager = ScaffoldMessenger.of(context);
  setState(() => _envoi = true);
  try {
    final emprunt = await widget.emprunts.emprunter(livre.isbn);
    if (!mounted) return;
    setState(() {
      _emprunte = true;
      _livre = livre.avecDisponibilite(false);
    });
    messager.showSnackBar(
      SnackBar(
        content: Text(
          'Emprunt n°${emprunt.id} jusqu\'au '
          '${Dates.court(emprunt.finPrevue)}',
        ),
      ),
    );
    unawaited(widget.catalogue.charger());
    unawaited(widget.alertes.charger(silencieux: true));
  } on ErreurApi catch (e) {
    messager.showSnackBar(SnackBar(content: Text(e.message)));
    unawaited(widget.catalogue.charger());
  } on DelaiDepasse catch (e) {
    messager.showSnackBar(SnackBar(content: Text(e.toString())));
  } finally {
    if (mounted) setState(() => _envoi = false);
  }
}
```

La méthode capture le `ScaffoldMessenger` avant l'attente, désactive le bouton avec `_envoi`, puis appelle `EmpruntsEtat.emprunter`. En cas de succès, elle passe `_emprunte` à vrai et remplace le livre par une copie indisponible : la pastille et le bouton changent sans attendre le rechargement. Elle affiche l'identifiant et l'échéance, puis recharge le catalogue et les alertes en tâche de fond. En cas d'erreur, elle affiche le message et recharge le catalogue.

## L'état et l'API

```dart
Future<Emprunt> emprunter(String isbn) async {
  final emprunt = await _client.emprunter(isbn, idMembre);
  await charger();
  return emprunt;
}
```

`emprunter` appelle le client puis `charger()` : la liste des prêts et les pénalités sont rechargées depuis le serveur. `rendre` suit le même schéma. L'état ne décide pas si l'emprunt est permis : il transmet, et laisse le serveur appliquer les règles (livre disponible, trois prêts maximum).

```bash
demarrer_api
curl -s -X POST http://127.0.0.1:8093/admin/reset -o /dev/null
echo "emprunt du Petit Prince :"
reponse=$(curl -s -X POST -H 'Content-Type: application/json' \
    -d '{"isbn":"9782070612758","idMembre":1}' \
    -w '\nHTTP %{http_code}' http://127.0.0.1:8093/emprunts)
echo "$reponse"
echo
id=$(printf '%s' "$reponse" | head -1 | python -c "import sys,json;print(json.load(sys.stdin)['id'])")
echo
echo "rejeu du même emprunt :"
curl -s -X POST -H 'Content-Type: application/json' \
    -d '{"isbn":"9782070612758","idMembre":1}' \
    -w '\nHTTP %{http_code}\n' http://127.0.0.1:8093/emprunts
echo
echo "retour de l'emprunt $id :"
curl -s -X POST -H 'Content-Type: application/json' -d '{}' \
    -w '\nHTTP %{http_code}\n' "http://127.0.0.1:8093/emprunts/$id/retour"
curl -s -X POST http://127.0.0.1:8093/admin/reset -o /dev/null
```

<p class="res">Résultat</p>

```text
emprunt du Petit Prince :
{"id":5,"isbn":"9782070612758","idMembre":1,"debut":"2026-12-10","finPrevue":"2026-12-31","retour":null,"titre":"Le Petit Prince"}
HTTP 201

rejeu du même emprunt :
{"type":"about:blank","title":"Conflit","status":409,"detail":"« Le Petit Prince » est déjà emprunté"}
HTTP 409

retour de l'emprunt 5 :
{"id":5,"isbn":"9782070612758","idMembre":1,"debut":"2026-12-10","finPrevue":"2026-12-31","retour":"2026-12-10","titre":"Le Petit Prince"}
HTTP 200
```

L'API renvoie 201 avec l'emprunt n°5, échéance au 31 décembre 2026 (21 jours après le 10 décembre). Le rejeu renvoie 409 avec le `detail` attendu. Le retour renvoie 200 et clôt le prêt. Le script remet l'état à zéro à la fin.

## Le test du parcours

```bash
flutter test test/ui --plain-name "emprunte un livre" --reporter json > resultats-tests.json
python outils/resume_tests.py resultats-tests.json --noms
```

<p class="res">Résultat</p>

```text
tests : 1 réussi, 0 échecs, 0 ignorés
durée : 3.4 s
   emprunte un livre et rafraîchit le catalogue
```

Le test ouvre la fiche des Misérables, appuie sur « Emprunter », attend la fin des futures et vérifie trois choses : le bouton affiche « Emprunt enregistré », la pastille affiche « Déjà emprunté », et le `SnackBar` contient « Emprunt n°99 ». Il vérifie aussi que le `FauxClient` a reçu le bon titre. C'est un test de **comportement**, pas d'implémentation : il ne regarde ni l'URL ni le nombre d'appels internes.

## La preuve à l'écran

```bash
demarrer_api
servir_web
python outils/captures.py emprunt sorties/ch07/03-emprunt.png
arreter_web
arreter_api
```

<p class="res">Résultat</p>

```text
après le clic : Back | Fiche du livre | Le Petit Prince | Antoine de Saint-Exupéry · 1943 | ISBN 9782070612758 | Prêt : 21 jours · 3 emprunts maximum | 0,50 € par jour de retard | Emprunt enregistré | Emprunt n°5 jusqu'au 31 déc. 2026
capture : sorties\ch07\03-emprunt.png
```

<figure><img src="code/bibliotheque-flutter/sorties/ch07/03-emprunt.png" alt="Le Petit Prince emprunté : confirmation, échéance au 31 décembre 2026, pastille mise à jour."><figcaption>Le Petit Prince emprunté : confirmation, échéance au 31 décembre 2026, pastille mise à jour.</figcaption></figure>

<div class="box piege" markdown="1">
Piège : le double clic et l'optimisme

Si le bouton reste actif pendant l'envoi, un double clic lance deux requêtes. Le serveur en accepte une et refuse l'autre en 409 : l'utilisateur voit un succès puis une erreur. Le projet désactive le bouton avec `_envoi` **avant** l'appel. Autre piège : ne jamais afficher un succès avant la réponse du serveur. La mise à jour locale est une optimisation d'affichage, pas une décision ; le rechargement qui suit rétablit la vérité.
</div>

## TP guidé

1. Exécutez le test et le scénario complet :

```bash
flutter test test/ui --plain-name "emprunte un livre"
python outils/captures.py emprunt sorties/ch07/03-emprunt.png
```

2. Ouvrez la fiche d'un livre déjà emprunté : le bouton doit être désactivé et afficher « Indisponible ».
3. Provoquez un conflit en empruntant deux fois le même livre depuis l'API pendant que la fiche est ouverte. Vérifiez que l'écran affiche le `detail` et non un code.

<div class="box test" markdown="1">
Exercices

★ Pourquoi désactiver le bouton pendant `_envoi` ? Que se passerait-il sinon côté serveur ?

★★ Que se passe-t-il si le rafraîchissement du catalogue échoue **après** un 201 ? L'emprunt est-il perdu ? Que doit afficher l'écran ?

★★★ Proposez une clé d'idempotence pour éviter les doubles emprunts. Pourquoi le serveur doit-il aussi garantir l'unicité ?
</div>

## Mini-projet

Ajoutez une boîte de dialogue de confirmation avant l'emprunt (« Emprunter Les Misérables jusqu'au … ? »). Le test doit vérifier que l'annulation n'appelle pas le client, et que la confirmation l'appelle une seule fois.

## À retenir

- Un geste met à jour plusieurs états ; le serveur reste la référence.
- Le bouton se désactive avant l'envoi, pas après.
- `mounted` et le `ScaffoldMessenger` capturé évitent les erreurs après `await`.
- Un 409 affiche le `detail` et ne se réessaie pas tout seul.
- Le test de widget vérifie le comportement visible, pas les détails internes.

# Emprunts, notifications et veille {.chap7}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- afficher les prêts, les retards et les pénalités ;
- afficher les notifications par niveau et tenir un badge à jour ;
- implémenter une veille périodique propre, annulée à la destruction ;
- tester le retour d'un livre et le battement de la veille.
</div>

<div class="box clair" markdown="1">
En clair

Un adhérent veut deux choses : savoir ce qu'il doit, et être prévenu avant l'échéance. L'écran **Emprunts** montre les prêts et le montant dû ; l'écran **Notifications** montre les alertes. Sans service de push, l'application interroge l'API toutes les 30 secondes : c'est la **veille**. Le badge du bas reflète le nombre d'alertes, et le retour d'un livre rafraîchit à la fois les prêts et les notifications.
</div>

## Les prêts et les pénalités

```dart
class EmpruntsEtat extends ChangeNotifier {
  EmpruntsEtat(this._client, this.idMembre, {DateTime Function()? horloge})
    : _horloge = horloge ?? DateTime.now;

  final ClientBibliotheque _client;
  final int idMembre;
  final DateTime Function() _horloge;

  List<Emprunt> _emprunts = const [];
  double _penalites = 0;
  bool _chargement = false;
  String? _erreur;

  List<Emprunt> get emprunts => _emprunts;
  double get penalites => _penalites;
  bool get chargement => _chargement;
  String? get erreur => _erreur;

  int joursDeRetard(Emprunt emprunt) => emprunt.joursDeRetard(_horloge());

  List<Emprunt> get enRetard =>
      _emprunts.where((e) => joursDeRetard(e) > 0).toList();
```

`enRetard` filtre les prêts en cours dont le retard est positif, et `joursDeRetard` délègue au domaine.

```dart
Future<void> charger() async {
  _chargement = true;
  _erreur = null;
  notifyListeners();
  try {
    final resultats = await Future.wait([
      _client.empruntsDuMembre(idMembre),
      _client.penalites(idMembre),
    ]);
    _emprunts = resultats[0] as List<Emprunt>;
    _penalites = resultats[1] as double;
  } on ErreurApi catch (e) {
    _erreur = e.message;
  } on DelaiDepasse catch (e) {
    _erreur = e.toString();
  } finally {
    _chargement = false;
    notifyListeners();
  }
}
```

`charger` lance deux requêtes en parallèle avec `Future.wait` : la liste des prêts et le montant des pénalités. `horloge` est injectable : les tests fixent le 10 décembre 2026, la production utilise `DateTime.now`.

L'écran affiche une carte de pénalités, puis une carte par prêt. Une étiquette indique « 9 jours de retard », « En cours » ou « Rendu le … ». Le bouton « Rendre » n'apparaît que pour un prêt en cours. Après le retour, `alertes.charger(silencieux: true)` met le badge à jour sans clignotement.

## Les notifications

```dart
class AlertesEtat extends ChangeNotifier {
  AlertesEtat(this._client, this.idMembre);

  final ClientBibliotheque _client;
  final int idMembre;

  List<Alerte> _alertes = const [];
  bool _chargement = false;
  String? _erreur;
  Timer? _minuterie;
  int _version = 0;

  List<Alerte> get alertes => _alertes;
  bool get chargement => _chargement;
  String? get erreur => _erreur;
  int get nombre => _alertes.length;
  int get retards =>
      _alertes.where((a) => a.niveau == NiveauAlerte.retard).length;
```

`AlertesEtat` expose le nombre d'alertes et le nombre de retards.

```dart
Future<void> charger({bool silencieux = false}) async {
  final version = ++_version;
  if (!silencieux) {
    _chargement = true;
    _erreur = null;
    notifyListeners();
  }
  try {
    final alertes = await _client.alertes(idMembre);
    if (version != _version) return;
    _alertes = alertes;
    _erreur = null;
  } on ErreurApi catch (e) {
    if (version == _version) _erreur = e.message;
  } on DelaiDepasse catch (e) {
    if (version == _version) _erreur = e.toString();
  } finally {
    if (version == _version) {
      _chargement = false;
      notifyListeners();
    }
  }
}

/// Interroge l'API toutes les [periode] : c'est le seul moyen simple de
/// recevoir un rappel sans service de notifications push.
void demarrerVeille({Duration periode = const Duration(seconds: 30)}) {
  _minuterie?.cancel();
  _minuterie = Timer.periodic(periode, (_) => charger(silencieux: true));
}
```

`charger` peut être **silencieux** : dans ce cas, il ne passe pas par l'état « chargement » et ne fait pas clignoter l'écran. La version de requête joue le même rôle que dans le catalogue : une réponse ancienne n'écrase pas une plus récente. `demarrerVeille` annule une minuterie précédente puis installe `Timer.periodic` ; `dispose` l'annule définitivement.

<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="840" height="320" viewBox="0 0 840 320" role="img">
<defs>
<marker id="ve-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ve-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ve-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ve-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ve-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ve-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ve-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="ve-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs>
<rect x="0.0" y="0.0" width="840.0" height="320.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/>
<text x="420.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">La veille : un battement toutes les 30 secondes</text>
<rect x="20.0" y="52.0" width="220.0" height="70.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.7"/>
<text x="130.0" y="76.0" font-family="Consolas, 'Courier New', monospace" font-size="9.4" fill="#7b4bb3" font-weight="700" text-anchor="middle">AlertesEtat</text>
<text x="130.0" y="96.0" font-family="Consolas, 'Courier New', monospace" font-size="8.2" fill="#1f2328" font-weight="400" text-anchor="middle">Timer.periodic(30 s)</text>
<text x="130.0" y="112.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">annulé dans dispose()</text>
<line x1="242.0" y1="87.0" x2="278.0" y2="87.0" stroke="#0f3a5f" stroke-width="1.8" marker-end="url(#ve-a)"/>
<rect x="280.0" y="52.0" width="190.0" height="70.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.7"/>
<text x="375.0" y="76.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#0f3a5f" font-weight="700" text-anchor="middle">charger(silencieux)</text>
<text x="375.0" y="96.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.8" fill="#8a96a3" font-weight="400" text-anchor="middle">pas de spinner</text>
<text x="375.0" y="112.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.2" fill="#8a96a3" font-weight="400" text-anchor="middle">la version la plus récente gagne</text>
<line x1="472.0" y1="87.0" x2="508.0" y2="87.0" stroke="#0f3a5f" stroke-width="1.8" marker-end="url(#ve-a)"/>
<rect x="510.0" y="52.0" width="180.0" height="70.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.7"/>
<text x="600.0" y="76.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#2e9b4f" font-weight="700" text-anchor="middle">GET /notifications</text>
<text x="600.0" y="96.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#1f2328" font-weight="400" text-anchor="middle">?idMembre=1</text>
<text x="600.0" y="112.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">JSON → badge</text>
<line x1="60.0" y1="180.0" x2="800.0" y2="180.0" stroke="#8a96a3" stroke-width="2"/>
<line x1="60.0" y1="173.0" x2="60.0" y2="187.0" stroke="#0f3a5f" stroke-width="2"/>
<text x="60.0" y="205.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.4" fill="#0f3a5f" font-weight="700" text-anchor="middle">0 s</text>
<text x="60.0" y="222.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">chargement initial</text>
<line x1="307.0" y1="173.0" x2="307.0" y2="187.0" stroke="#0f3a5f" stroke-width="2"/>
<text x="307.0" y="205.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.4" fill="#0f3a5f" font-weight="700" text-anchor="middle">30 s</text>
<text x="307.0" y="222.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">premier battement</text>
<line x1="553.0" y1="173.0" x2="553.0" y2="187.0" stroke="#0f3a5f" stroke-width="2"/>
<text x="553.0" y="205.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.4" fill="#0f3a5f" font-weight="700" text-anchor="middle">60 s</text>
<text x="553.0" y="222.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">la liste peut changer</text>
<line x1="800.0" y1="173.0" x2="800.0" y2="187.0" stroke="#0f3a5f" stroke-width="2"/>
<text x="800.0" y="205.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.4" fill="#0f3a5f" font-weight="700" text-anchor="middle">90 s</text>
<text x="800.0" y="222.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.6" fill="#8a96a3" font-weight="400" text-anchor="middle">…</text>
<text x="420.0" y="260.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#c26a00" font-weight="600" text-anchor="middle">Sans service de notifications push, la fraîcheur se paie en requêtes.</text>
<text x="420.0" y="282.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.4" fill="#1f2328" font-weight="400" text-anchor="middle">La veille est silencieuse : l'écran ne clignote pas toutes les 30 secondes.</text>
<text x="420.0" y="304.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">Le test avance l'horloge de 30 s et vérifie que le client a été rappelé.</text>
</svg>
<figcaption>La veille interroge l'API à intervalle fixe ; `dispose()` coupe le battement.</figcaption>
</figure>

L'écran Notifications traduit le niveau en icône et en couleur par un `switch` sur l'enum : triangle rouge pour un retard, horloge pour une échéance proche, information pour le reste. Le sous-titre affiche le libellé et la date courte.

## Les tests et les preuves

```bash
flutter test test/ui/emprunts_alertes_test.dart --reporter json > resultats-tests.json
python outils/resume_tests.py resultats-tests.json --noms
```

<p class="res">Résultat</p>

```text
tests : 4 réussis, 0 échecs, 0 ignorés
durée : 3.6 s
   montre les emprunts, les retards et les pénalités
   rend un livre et met à jour la pénalité
   affiche les notifications et le compteur
   la veille recharge les notifications après trente secondes
```

Les quatre tests couvrent l'affichage des prêts et pénalités, le retour avec mise à jour du montant et du badge, l'affichage des trois notifications, et la veille. Le test de veille active la minuterie, avance l'horloge de 30 secondes avec `tester.pump(Duration(seconds: 30))`, puis vérifie que le client a été rappelé. Il remplace ensuite l'application par un `SizedBox` pour libérer la minuterie.

```bash
flutter test test/ui/emprunts_alertes_test.dart --plain-name "veille" --reporter json > resultats-tests.json
python outils/resume_tests.py resultats-tests.json --noms
```

<p class="res">Résultat</p>

```text
tests : 1 réussi, 0 échecs, 0 ignorés
durée : 2.8 s
   la veille recharge les notifications après trente secondes
```

```bash
demarrer_api
servir_web
python outils/captures.py emprunts sorties/ch08/03-emprunts.png
python outils/captures.py alertes sorties/ch08/04-alertes.png
python outils/captures.py retour sorties/ch08/05-retour.png
arreter_web
arreter_api
```

<p class="res">Résultat</p>

```text
emprunts : Back | Mes emprunts | Pénalités dues : 4,50 € | Rendre | Rendre
capture : sorties\ch08\03-emprunts.png
alertes : Back | Notifications | « Les Misérables » est à rendre avant le 14 déc. Échéance proche · 14 déc. 2026 | « L'Étranger » : 9 jours de retard Retard · 1 déc. 2026 | Awa Koné : 2 emprunts en cours Information · 10 déc. 2026
capture : sorties\ch08\04-alertes.png
après le retour : Back | Mes emprunts | Pénalités dues : 4,50 € | Rendre | Les Misérables Du 23 nov. 2026 au 14 déc. 2026 Rendu le 10 déc. 2026 | « Les Misérables » est rendu
capture : sorties\ch08\05-retour.png
```

La sortie ci-dessus montre les prêts, les pénalités et le retour ; la capture suivante montre les niveaux de notification. Le badge passe de 3 à 2 après le retour des Misérables, car l'alerte d'échéance disparaît.


<figure><img src="code/bibliotheque-flutter/sorties/ch08/04-alertes.png" alt="Les notifications par niveau : retard, échéance proche, information."><figcaption>Les notifications par niveau : retard, échéance proche, information.</figcaption></figure>

<div class="box piege" markdown="1">
Piège : la minuterie qui survit à l'écran

`Timer.periodic` garde une référence à l'objet et continue après la fermeture de l'écran si personne ne l'annule. `dispose` doit appeler `_minuterie?.cancel()` et `super.dispose()`. Un `notifyListeners` après `dispose` lève une exception. Autre piège : une veille toutes les 30 secondes coûte des requêtes et de la batterie ; en production, on préfère un push ou un intervalle adapté à la visibilité de l'application.
</div>

## TP guidé

1. Lancez les tests et les captures du chapitre :

```bash
flutter test test/ui/emprunts_alertes_test.dart
python outils/captures.py emprunts sorties/ch08/03-emprunts.png
```

2. Rendez un livre depuis l'écran Emprunts : le montant doit tomber à 0,00 € et le badge diminuer.
3. Coupez l'API, tirez vers le bas : le bandeau d'erreur doit apparaître sans faire disparaître les prêts déjà affichés.

<div class="box test" markdown="1">
Exercices

★ Pourquoi annuler la minuterie dans `dispose` ? Que se passe-t-il sinon dans un test qui quitte l'écran ?

★★ Le badge affiche 3, mais `retards` vaut 1. Que compte chaque valeur ? Où sont-elles affichées ?

★★★ Comparez la veille toutes les 30 s et un service de push : deux coûts et deux améliorations possibles.
</div>

## Mini-projet

Ajoutez une mention relative à l'échéance (« dans 4 jours », « en retard de 9 jours ») dans la carte d'emprunt, calculée par une fonction du domaine et testée sans widget. Utilisez l'horloge injectée, jamais `DateTime.now` directement.

## À retenir

- Les prêts et pénalités se chargent en parallèle.
- Une veille est un `Timer.periodic` annulé dans `dispose`.
- Un chargement silencieux évite de faire clignoter l'écran.
- Le retour d'un livre rafraîchit prêts, montant et badge.
- Le niveau d'alerte est un enum traduit par un `switch` exhaustif.
- Sans push, la fraîcheur des notifications a un coût réseau.

# Qualité : formatage, tests, couverture {.chap8}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- vérifier le formatage sans réécrire les fichiers ;
- lire un rapport de tests JSON et un rapport de couverture lcov ;
- interpréter 88,6 % de couverture sans en faire un objectif ;
- distinguer ce que chaque mesure prouve et ce qu'elle ignore.
</div>

<div class="box clair" markdown="1">
En clair

Trois mesures différentes répondent à trois questions. Le **formatage** demande : le code est-il écrit selon la convention, sans débat de style ? L'**analyse** demande : le compilateur et les règles voient-ils un problème ? Les **tests** demandent : le comportement observé correspond-il à l'attendu ? La **couverture** demande : quelles lignes ont été exécutées par les tests ? Aucune ne prouve à elle seule que l'application est bonne ; ensemble, elles forment une porte.
</div>

## Formater

```bash
dart format --output=none --set-exit-if-changed lib test tool exemples/dart
```

<p class="res">Résultat</p>

```text
Formatted 36 files (0 changed) in 0.15 seconds.
```

`dart format --output=none --set-exit-if-changed` ne modifie rien : il **vérifie**. Trente-quatre fichiers, zéro changement, code de sortie 0. En intégration continue, la même commande échoue si un fichier n'est pas formaté. Ce n'est pas de la cosmétique : un diff de formatage masque les vrais changements dans une revue.

## Tester

```bash
flutter test --coverage --reporter json > resultats-tests.json
python outils/resume_tests.py resultats-tests.json
```

<p class="res">Résultat</p>

```text
tests : 47 réussis, 0 échecs, 0 ignorés
durée : 19.1 s
```

Quarante-quatre tests, zéro échec, en 8,9 secondes. La répartition ci-dessous explique la pyramide réelle du projet.

| Niveau | Ce qui est testé | Tests |
|---|---|---|
| Domaine | validation, dates, retards, formats | 14 |
| Données | client HTTP, erreurs, délais, JSON | 7 |
| État | chargement, version, retour, veille | 10 |
| Interface | catalogue, fiche, emprunts, notifications | 13 |
| **Total** | | **44** |

Les tests d'interface ne remplacent pas les tests de domaine : ils vérifient des parcours visibles et utilisent une doublure. Les tests de domaine ne remplacent pas les tests d'interface : ils ignorent le rendu et les interactions.

## Couvrir

```bash
python outils/resume_lcov.py coverage/lcov.info
```

<p class="res">Résultat</p>

```text
fichiers mesurés : 20
lignes couvertes : 584/659 (88.6 %)
fichiers les moins couverts :
  lib\config.dart                                0.0 % (0/2)
  lib\donnees\client_bibliotheque.dart          33.3 % (2/6)
  lib\donnees\api_bibliotheque.dart             77.3 % (58/75)
  lib\domaine\emprunt.dart                      83.3 % (15/18)
  lib\ui\alertes_ecran.dart                     84.8 % (28/33)
  lib\ui\emprunts_ecran.dart                    85.5 % (71/83)
```

La couverture compte les **lignes** exécutées, pas les branches ni les assertions. 584 lignes sur 659, soit 88,6 %, dans 20 fichiers. Les fichiers les moins couverts sont instructifs : `config.dart` (0 %) ne contient que des constantes évaluées par le compilateur ; `client_bibliotheque.dart` (33 %) est une interface et deux exceptions dont seuls les constructeurs sont touchés ; `api_bibliotheque.dart` (77,3 %) laisse de côté des branches d'erreur secondaires ; les écrans tournent autour de 85 %, car les états vides et les erreurs réseau ne sont pas tous reproduits.

<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="860" height="360" viewBox="0 0 860 360" role="img">
<defs>
<marker id="qu-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="qu-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="qu-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="qu-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="qu-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="qu-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="qu-m" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c79a12"/></marker>
<marker id="qu-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs>
<rect x="0.0" y="0.0" width="860.0" height="360.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/>
<text x="430.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="14.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">La porte finale : cinq preuves exécutées</text>
<rect x="20.0" y="52.0" width="152.0" height="110.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.7"/>
<text x="96.0" y="76.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.0" fill="#2e9b4f" font-weight="700" text-anchor="middle">Format</text>
<text x="96.0" y="109.0" font-family="Segoe UI, Arial, sans-serif" font-size="15.0" fill="#1f2328" font-weight="700" text-anchor="middle">34</text>
<text x="96.0" y="133.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">fichiers, 0 modifié</text>
<line x1="96.0" y1="165.0" x2="400.0" y2="218.0" stroke="#8a96a3" stroke-width="1.1" stroke-dasharray="3 3" marker-end="url(#qu-y)"/>
<rect x="186.0" y="52.0" width="152.0" height="110.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.7"/>
<text x="262.0" y="76.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.0" fill="#2f7ed8" font-weight="700" text-anchor="middle">Analyze</text>
<text x="262.0" y="109.0" font-family="Segoe UI, Arial, sans-serif" font-size="15.0" fill="#1f2328" font-weight="700" text-anchor="middle">0</text>
<text x="262.0" y="133.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">problème</text>
<line x1="262.0" y1="165.0" x2="400.0" y2="218.0" stroke="#8a96a3" stroke-width="1.1" stroke-dasharray="3 3" marker-end="url(#qu-y)"/>
<rect x="352.0" y="52.0" width="152.0" height="110.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.7"/>
<text x="428.0" y="76.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.0" fill="#7b4bb3" font-weight="700" text-anchor="middle">Tests</text>
<text x="428.0" y="109.0" font-family="Segoe UI, Arial, sans-serif" font-size="15.0" fill="#1f2328" font-weight="700" text-anchor="middle">44</text>
<text x="428.0" y="133.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">0 échec</text>
<line x1="428.0" y1="165.0" x2="400.0" y2="218.0" stroke="#8a96a3" stroke-width="1.1" stroke-dasharray="3 3" marker-end="url(#qu-y)"/>
<rect x="518.0" y="52.0" width="152.0" height="110.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.7"/>
<text x="594.0" y="76.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.0" fill="#c26a00" font-weight="700" text-anchor="middle">Couverture</text>
<text x="594.0" y="109.0" font-family="Segoe UI, Arial, sans-serif" font-size="15.0" fill="#1f2328" font-weight="700" text-anchor="middle">88,5 %</text>
<text x="594.0" y="133.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">552 / 624 lignes</text>
<line x1="594.0" y1="165.0" x2="400.0" y2="218.0" stroke="#8a96a3" stroke-width="1.1" stroke-dasharray="3 3" marker-end="url(#qu-y)"/>
<rect x="684.0" y="52.0" width="152.0" height="110.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.7"/>
<text x="760.0" y="76.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.0" fill="#d9472b" font-weight="700" text-anchor="middle">Build web</text>
<text x="760.0" y="109.0" font-family="Segoe UI, Arial, sans-serif" font-size="15.0" fill="#1f2328" font-weight="700" text-anchor="middle">41 Mo</text>
<text x="760.0" y="133.0" font-family="Segoe UI, Arial, sans-serif" font-size="7.4" fill="#8a96a3" font-weight="400" text-anchor="middle">JS : 2,68 Mo</text>
<line x1="760.0" y1="165.0" x2="400.0" y2="218.0" stroke="#8a96a3" stroke-width="1.1" stroke-dasharray="3 3" marker-end="url(#qu-y)"/>
<rect x="280.0" y="222.0" width="260.0" height="62.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="2.0"/>
<text x="410.0" y="248.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.4" fill="#0f3a5f" font-weight="700" text-anchor="middle">campagne complète</text>
<text x="410.0" y="268.0" font-family="Consolas, 'Courier New', monospace" font-size="8.0" fill="#2e9b4f" font-weight="600" text-anchor="middle">code de sortie 0</text>
<text x="430.0" y="312.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#d9472b" font-weight="600" text-anchor="middle">Un seul échec arrête la campagne : la porte n'est pas décorative.</text>
<text x="430.0" y="334.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.2" fill="#8a96a3" font-weight="400" text-anchor="middle">Les mesures portent sur le code livré, pas sur un exemple isolé.</text>
</svg>
<figcaption>Cinq preuves, un seul verdict : la campagne doit sortir avec le code 0.</figcaption>
</figure>

<div class="box piege" markdown="1">
Piège : la couverture comme objectif

Écrire des tests pour colorier des lignes produit des tests qui n'affirment rien. Une ligne de `get` couverte ne prouve pas que l'écran l'utilise correctement. À l'inverse, une branche non couverte peut être un simple `toString`. La bonne question n'est pas « comment atteindre 100 % ? » mais « quels risques ne sont pas testés ? ». Ici, les risques restants sont surtout les erreurs réseau combinées à la navigation et les comportements spécifiques à Android.
</div>

## TP guidé

1. Exécutez les trois mesures :

```bash
dart format --output=none --set-exit-if-changed lib test tool exemples/dart
flutter test --coverage
python outils/resume_lcov.py coverage/lcov.info
```

2. Ouvrez `coverage/lcov.info`, repérez un fichier à 100 % et un fichier à moins de 80 %. Expliquez la différence par le rôle des fichiers.
3. Ajoutez un test qui vérifie le message vide après une recherche sans résultat. Remesurez la couverture : de combien de lignes progresse-t-elle ?

<div class="box test" markdown="1">
Exercices

★ Que prouve exactement `dart format --set-exit-if-changed` ? Que ne prouve-t-il pas ?

★★ Pourquoi 88,6 % n'est-il pas un objectif de qualité ? Citez deux risques non couverts.

★★★ Quels tests ajouteriez-vous pour `config.dart` et `client_bibliotheque.dart` ? Sont-ils utiles ? Justifiez le coût.
</div>

## Mini-projet

Ajoutez un test de widget pour la recherche sans résultat, puis un test de domaine pour `Dates.euros(0)`. Exécutez la couverture avant et après : notez les lignes gagnées et expliquez pourquoi le nombre de tests augmente plus vite que la couverture.

## À retenir

- Le formatage se vérifie sans modifier les fichiers.
- 47 tests couvrent domaine, données, état et interface.
- La couverture compte des lignes exécutées, pas des comportements prouvés.
- Un fichier à 0 % peut être légitime (constantes, interface).
- La porte combine analyse, tests, couverture et build.
- La question utile est « quel risque reste ? », pas « quel pourcentage ? ».

# Livrer : la porte, le build web, le service {.chap9}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- exécuter la porte finale : analyse, 47 tests, couverture ;
- produire et servir un build web release ;
- vérifier le service par HTTP et par une capture ;
- nommer précisément ce qui est vérifié et ce qui ne l'est pas ;
- nettoyer les artefacts de campagne.
</div>

<div class="box clair" markdown="1">
En clair

Livrer, c'est produire un **artefact** reproductible et prouver qu'il fonctionne dans les conditions annoncées. Ici, l'artefact est `build/web` : des fichiers statiques que n'importe quel serveur HTTP peut servir. La porte finale rejoue toutes les mesures ; le service local vérifie que l'index et le JavaScript répondent ; Playwright vérifie que l'écran s'affiche avec les données de l'API. Le chapitre se termine par la liste honnête des cibles mesurées et non mesurées ; le chapitre 10 en cochera trois de plus.
</div>

## La porte finale

```bash
flutter analyze
flutter test --coverage --reporter json > resultats-tests.json
python outils/resume_tests.py resultats-tests.json
python outils/resume_lcov.py coverage/lcov.info
```

<p class="res">Résultat</p>

```text
Analyzing bibliotheque-flutter...                               
No issues found! (ran in 3.6s)
tests : 47 réussis, 0 échecs, 0 ignorés
durée : 11.3 s
fichiers mesurés : 20
lignes couvertes : 584/659 (88.6 %)
fichiers les moins couverts :
  lib\config.dart                                0.0 % (0/2)
  lib\donnees\client_bibliotheque.dart          33.3 % (2/6)
  lib\donnees\api_bibliotheque.dart             77.3 % (58/75)
  lib\domaine\emprunt.dart                      83.3 % (15/18)
  lib\ui\alertes_ecran.dart                     84.8 % (28/33)
  lib\ui\emprunts_ecran.dart                    85.5 % (71/83)
```

Les cinq preuves sont vertes : analyse sans problème, 47 tests, 584/659 lignes (88,6 %), puis le build du chapitre suivant. En campagne, `executer.py` s'arrête au premier code non nul : la porte n'est pas une liste de suggestions. Le détail des fichiers les moins couverts est celui du chapitre 8 ; il est affiché ici pour que la livraison embarque ses propres chiffres.

## Le build de livraison

```bash
flutter build web --release \
    --dart-define=API_BASE_URL=http://127.0.0.1:8093 \
    --dart-define=ACTIVER_SEMANTIQUE=true
du -sh build/web
ls -l build/web/main.dart.js
```

<p class="res">Résultat</p>

```text
Compiling lib\main.dart for the Web...                          
Wasm dry run succeeded. Consider building and testing your application with the `--wasm` flag. See docs for more info: https://docs.flutter.dev/platform-integration/web/wasm
Use --no-wasm-dry-run to disable these warnings.
Font asset "MaterialIcons-Regular.otf" was tree-shaken, reducing it from 1645184 to 3452 bytes (99.8% reduction). Tree-shaking can be disabled by providing the --no-tree-shake-icons flag when building your app.
Compiling lib\main.dart for the Web...                             92,8s
√ Built build\web
41M	build/web
-rw-r--r-- 1 DELL 197121 2683778 Dec 10 12:35 build/web/main.dart.js
```

Le build release produit 41 Mo de fichiers, dont un `main.dart.js` de 2 683 778 octets. La taille inclut le moteur Flutter web, les polices et les ressources ; elle n'est pas comparable à une application JavaScript minimale. Les icônes Material sont réduites de 99,8 % par tree-shaking. Le build ne dépend ni de Dart ni de Flutter à l'exécution : un simple serveur statique suffit.

## Le service et la vérification

```bash
demarrer_api
servir_web
curl -s -o /dev/null -w 'index : HTTP %{http_code}, %{size_download} octets\n' http://127.0.0.1:8094/
curl -s -o /dev/null -w 'main.dart.js : %{size_download} octets\n' http://127.0.0.1:8094/main.dart.js
curl -s http://127.0.0.1:8093/emprunts/en-retard | python -m json.tool --no-ensure-ascii
python outils/captures.py accueil sorties/ch10/03-accueil.png
arreter_web
arreter_api
```

<p class="res">Résultat</p>

```text
index : HTTP 200, 2169 octets
main.dart.js : 2683778 octets
[
    {
        "id": 1,
        "isbn": "9782070360024",
        "idMembre": 1,
        "debut": "2026-11-10",
        "finPrevue": "2026-12-01",
        "retour": null,
        "titre": "L'Étranger"
    }
]
catalogue : Catalogue | L'Étranger Albert Camus · 1942 Emprunté | Germinal Émile Zola · 1885 Disponible | Candide Voltaire · 1759 Disponible | Les Misérables Victor Hugo · 1862 Emprunté | Notre-Dame de Paris Victor Hugo · 1831 Emprunté | Le Petit Prince Antoine de Saint-Exupéry · 1943 Disponible | Vingt mille lieues sous les mers Jules Verne · 1870 Disponible | Les Trois Mousquetaires Alexandre Dumas · 1844 D
capture : sorties\ch10\03-accueil.png
```

Le serveur répond 200 sur l'index (2 169 octets) et sert le JavaScript complet. La route `/emprunts/en-retard` confirme que l'API de démonstration est vivante et que le retard de L'Étranger est bien calculé. Les captures des chapitres 5 à 7 ont été prises sur ce même service, avec la même API et la même date fixe.

## Ce qui est vérifié, ce qui ne l'est pas

| Élément | Vérifié ? | Preuve ou raison |
|---|---|---|
| Build web release | oui | 41 Mo, `main.dart.js` servi, capture |
| Parcours catalogue, fiche, emprunt, retour | oui | 7 captures Playwright + 47 tests |
| API de démonstration | oui | 12 livres, prêts, pénalités, 201/409 |
| APK Android | oui | APK debug installé, 5 captures natives (chapitre 10) |
| Application Windows | non | Visual Studio absent |
| API Spring réelle et Keycloak | oui | jeton OAuth2, 200/401, données réelles (chapitre 10) |
| Tests sur téléphone physique | non | émulateur uniquement, aucun matériel |

Cette table est le cœur de la promesse : aucune case cochée ne devient une preuve. L'API exécutée ici est autonome ; le chapitre 10 branche la même application sur l'API Spring sécurisée et sur un émulateur Android. Windows demande un poste équipé et reste hors campagne.

<div class="box piege" markdown="1">
Piège : confondre build et source

`build/web` est du JavaScript compilé, pas du code source : il ne doit pas être commité. Le dossier est ignoré par `.gitignore`, comme `.dart_tool/` et `coverage/`. L'adresse de l'API est figée **à la compilation**. En production, ajoutez HTTPS, CORS et un cache adapté aux fichiers hashés.
</div>

## Nettoyage

```bash
arreter_web
arreter_api
rm -f api-demo.log web.log resultats-tests.json
rm -rf coverage
echo "nettoyage terminé : journaux et couverture supprimés ; build/ et .dart_tool/ restent ignorés"
```

<p class="res">Résultat</p>

```text
nettoyage terminé : journaux et couverture supprimés ; build/ et .dart_tool/ restent ignorés
```

Le nettoyage supprime journaux, PID et couverture, mais garde `build/` et `.dart_tool/` (ignorés par Git). Les captures et sorties restent dans `sorties/` : ce sont les preuves.

## TP guidé

1. Rejouez la porte et le service :

```bash
flutter analyze
flutter test --coverage
flutter build web --release --dart-define=API_BASE_URL=http://127.0.0.1:8093
python -m http.server 8094 --directory build/web
```

2. Ouvrez `http://127.0.0.1:8094/#/emprunts` dans Edge : les prêts et le montant doivent être identiques à la capture.
3. Changez la date du serveur de démonstration (`--date 2026-12-20`) et observez l'évolution des retards et des notifications.

<div class="box test" markdown="1">
Exercices

★ Quelles sont les cinq preuves de la porte et leurs commandes ?

★★ Pourquoi l'adresse de l'API est-elle figée à la compilation ? Que faut-il faire pour viser un serveur de recette ?

★★★ Citez deux risques non couverts (Android, hors ligne, TLS/CORS) et comment les tester.
</div>

## Mini-projet

Compressez `build/web`, servez l'archive sur un autre port et vérifiez que l'application fonctionne avec l'API sur 8093. Documentez la commande et les deux variables `--dart-define`.

## À retenir

- La porte rejoue analyse, tests et couverture ; `build/web` reste un artefact.
- L'URL et la sémantique sont figées au build ; service local et Playwright prouvent le web.
- Android, l'API Spring et Keycloak sont mesurés au chapitre 10 ; Windows reste hors campagne.

# Émulateur Android, API Spring et Keycloak {.chap10}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lancer l'API Spring sécurisée du tome 15, Keycloak et Oracle, et vérifier leur santé ;
- échanger un couple d'atelier contre un jeton OAuth2 et comprendre la règle d'émetteur ;
- construire, installer et piloter l'APK debug sur un émulateur connecté ;
- capturer catalogue, fiches, emprunts et notifications avec les données réelles de koffi ;
- distinguer les cibles désormais vérifiées de celles qui restent hors campagne.
</div>

<div class="box clair" markdown="1">
En clair

Jusqu'ici, l'application parlait à l'API de démonstration, sur la même machine, sans identité. Ce chapitre change trois choses à la fois : le **serveur** devient l'API Spring du tome 15, protégée par des JWT ; l'**identité** vient de Keycloak ; la **cible** est un émulateur Android, pas un navigateur. Le code Dart ne change presque pas : un adaptateur d'authentification et des `--dart-define`. C'est le but du chapitre : la même application, trois contrats vérifiés par des preuves.
</div>

## L'établi réel

Le projet `code/bibliotheque-securite` est l'API du tome 10 devenue *resource server* OAuth2 : Spring Security 7 vérifie la signature, la date et l'émetteur de chaque jeton. Trois services tournent : Oracle 21c sur 1523, Keycloak 26.4 sur 8180 et l'API sur 8090. La date métier est fixée à `2026-12-10` pour que retards et pénalités soient reproductibles.

```bash
cd code/bibliotheque-securite
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.arguments=--bibliotheque.aujourdhui=2026-12-10
```

```bash
# L'établi réel : API Spring, Keycloak et Oracle.
curl -sf http://127.0.0.1:8090/actuator/health | python -c '
import json, sys
d = json.load(sys.stdin)
db = d["components"]["db"]["details"]
print("API Spring :", d["status"], "; base :", db["database"])
'
curl -s -o /dev/null -w 'Keycloak : HTTP %{http_code}\n' \
    http://127.0.0.1:8180/realms/bibliotheque
docker ps --filter name=bibliotheque-securite \
    --format 'table {{.Names}}\t{{.Status}}'
```

<p class="res">Résultat</p>

```text
API Spring : UP ; base : Oracle
Keycloak : HTTP 200
NAMES                              STATUS
bibliotheque-securite-keycloak-1   Up 36 minutes (healthy)
bibliotheque-securite-oracle-1     Up 36 minutes (healthy)
```

L'API répond `UP` et sa base est bien Oracle ; Keycloak répond 200 sur le realm `bibliotheque` ; les deux conteneurs sont `healthy`. Ces vérifications ne prouvent pas encore les droits : elles prouvent que l'établi est debout.

## Le jeton, et la règle de l'émetteur

Le client public `bibliotheque-api` accepte le flux « mot de passe » : l'application envoie l'identifiant et le mot de passe d'atelier, reçoit un jeton d'accès de cinq minutes. Ce flux est commode pour un atelier ; en production, on préfère le flux avec redirection et PKCE, qui ne fait jamais transiter le mot de passe par l'application.

L'adaptateur est petit : il met le jeton en cache et le renouvelle trente secondes avant l'expiration.

```dart
import 'dart:convert';

import 'package:http/http.dart' as http;

import 'client_bibliotheque.dart';

/// Échange le couple utilisateur/mot de passe contre un jeton OAuth2 Keycloak.
///
/// Le jeton est gardé en mémoire et renouvelé un peu avant son expiration.
/// En production, on préférerait le flux avec redirection et PKCE ; le flux
/// « mot de passe » suffit à un atelier et reste limité à un client public.
class AuthKeycloak {
  AuthKeycloak({
    required this.base,
    required this.realm,
    required this.clientId,
    required this.utilisateur,
    required this.motDePasse,
    http.Client? client,
    this.marge = const Duration(seconds: 30),
  }) : _http = client ?? http.Client();

  final Uri base;
  final String realm;
  final String clientId;
  final String utilisateur;
  final String motDePasse;
  final Duration marge;
  final http.Client _http;

  String? _jeton;
  DateTime? _expire;

  Future<String> jeton() async {
    final maintenant = DateTime.now();
    if (_jeton != null && _expire != null && maintenant.isBefore(_expire!)) {
      return _jeton!;
    }

    final uri = base.replace(
      path: '/realms/$realm/protocol/openid-connect/token',
    );
    final reponse = await _http.post(
      uri,
      headers: const {'Content-Type': 'application/x-www-form-urlencoded'},
      body: {
        'grant_type': 'password',
        'client_id': clientId,
        'username': utilisateur,
        'password': motDePasse,
        'scope': 'openid',
      },
    );
    final corps = utf8.decode(reponse.bodyBytes);
    final json = corps.isEmpty ? null : jsonDecode(corps);
    if (reponse.statusCode < 200 || reponse.statusCode >= 300) {
      final detail = json is Map && json['error_description'] is String
          ? json['error_description'] as String
          : 'HTTP ${reponse.statusCode}';
      throw ErreurApi(reponse.statusCode, 'Keycloak : $detail');
    }
    if (json is! Map || json['access_token'] is! String) {
      throw const ErreurApi(null, 'Keycloak : jeton absent de la réponse');
    }
    final secondes = json['expires_in'];
    final duree = secondes is num ? secondes.toInt() : 300;
    _jeton = json['access_token'] as String;
    _expire = maintenant.add(Duration(seconds: duree)).subtract(marge);
    return _jeton!;
  }
}
```

Le client HTTP ajoute ce jeton à chaque requête, et seulement s'il existe : en mode démonstration, `Config.authentification` est faux et aucun en-tête n'est ajouté.

```dart
Future<Map<String, String>> _entetes({bool json = false}) async {
  final entetes = <String, String>{};
  if (json) {
    entetes['Content-Type'] = 'application/json; charset=utf-8';
  }
  final valeur = await jeton?.call();
  if (valeur != null) {
    entetes['Authorization'] = 'Bearer $valeur';
  }
  return entetes;
}

Uri _uri(String chemin, [Map<String, String>? requete]) =>
    _base.replace(path: chemin, queryParameters: requete);
```

Dans `main.dart`, l'adaptateur n'est construit que si `KEYCLOAK_URL` est fourni à la compilation ; sa méthode `jeton` est passée au client.

```dart
final auth = Config.authentification
    ? AuthKeycloak(
        base: Uri.parse(Config.keycloakUrl),
        realm: Config.keycloakRealm,
        clientId: Config.keycloakClient,
        utilisateur: Config.keycloakUtilisateur,
        motDePasse: Config.keycloakMotDePasse,
      )
    : null;
```

Les paramètres viennent tous de `--dart-define` : `API_BASE_URL`, `KEYCLOAK_URL`, `KEYCLOAK_REALM`, `KEYCLOAK_CLIENT`, `KEYCLOAK_USER`, `KEYCLOAK_PASSWORD` et `ID_MEMBRE`. Aucun fichier de configuration n'est lu à l'exécution : le binaire sait à qui il parle.

```bash
# Le jeton OAuth2 et l'émetteur : la même adresse des deux côtés.
reponse() {
    curl -sf -X POST "$1/realms/bibliotheque/protocol/openid-connect/token" \
        -H "Content-Type: application/x-www-form-urlencoded" \
        -d "grant_type=password&client_id=bibliotheque-api&username=koffi&password=koffi&scope=openid"
}

jeton() {
    reponse "$1" |
        python -c "import sys, json; print(json.load(sys.stdin)['access_token'])"
}

resume() {
    python -c '
import base64, json, sys
d = json.load(sys.stdin)
p = d["access_token"].split(".")[1]
p += "=" * (-len(p) % 4)
c = json.loads(base64.urlsafe_b64decode(p))
print("jeton :", len(d["access_token"]), "caracteres, expire dans", d["expires_in"], "s")
print("emetteur :", c["iss"])
print("roles :", ", ".join(c.get("realm_access", {}).get("roles", [])))
'
}

echo "Jeton demande par localhost :"
reponse http://localhost:8180 | resume

JETON_LOCAL=$(jeton http://localhost:8180)
JETON_IP=$(jeton http://127.0.0.1:8180)
curl -s -o /dev/null -w 'API, jeton emis par localhost : HTTP %{http_code}\n' \
    http://127.0.0.1:8090/livres -H "Authorization: Bearer $JETON_LOCAL"
curl -s -o /dev/null -w 'API, jeton emis par 127.0.0.1 : HTTP %{http_code}\n' \
    http://127.0.0.1:8090/livres -H "Authorization: Bearer $JETON_IP"
```

<p class="res">Résultat</p>

```text
Jeton demande par localhost :
jeton : 1027 caracteres, expire dans 300 s
emetteur : http://localhost:8180/realms/bibliotheque
roles : ADHERENT
API, jeton emis par localhost : HTTP 200
API, jeton emis par 127.0.0.1 : HTTP 401
```

Le jeton fait 1 027 caractères, il porte le rôle `ADHERENT` et il est signé pour l'émetteur `http://localhost:8180/realms/bibliotheque`. La même API répond 200 avec ce jeton et **401** avec un jeton demandé à `127.0.0.1:8180`. La signature est valable dans les deux cas : c'est la revendication `iss` qui change. Spring compare l'émetteur du jeton à `spring.security.oauth2.resourceserver.jwt.issuer-uri`.

Cette différence n'est pas théorique : le premier build Android visait `127.0.0.1`. Keycloak a émis un jeton pour cet hôte, l'API l'a refusé, et l'écran a affiché le message du serveur.

<figure><img src="code/bibliotheque-flutter/sorties/ch11/05-erreur-401.png" alt="Le premier build Android visait 127.0.0.1 : Keycloak émet un jeton d'un autre émetteur, l'API répond 401 et le bandeau affiche le message."><figcaption>Le premier build Android visait 127.0.0.1 : Keycloak émet un jeton d'un autre émetteur, l'API répond 401 et le bandeau affiche le message.</figcaption></figure>

<div class="box piege" markdown="1">
Piège : l'émetteur fait partie du contrat

Un JWT n'est pas « valide » dans l'absolu : il est valide **pour un serveur**, qui attend un émetteur précis. Deux adresses qui désignent la même machine (`localhost` et `127.0.0.1`) produisent deux émetteurs différents. La correction tient en un `--dart-define` : l'application demande son jeton à l'adresse que l'API déclare vérifier.
</div>

## Les cinq écrans, sur l'émulateur

L'émulateur `demo36` est un appareil Android 16 (API 36) en x86_64, démarré à froid. `adb reverse` relie deux ports de l'appareil à ceux du poste : sans cela, le `127.0.0.1` de l'émulateur désigne l'émulateur lui-même, pas le PC.

```bash
# L'émulateur Android présent, et les deux tunnels adb reverse.
ADB=${ADB:-}
if [ -z "$ADB" ]; then
    if command -v adb >/dev/null 2>&1; then ADB=adb; else ADB=/c/dev/android-sdk/platform-tools/adb; fi
fi
SERIAL=$("$ADB" devices | awk 'NR > 1 && $2 == "device" { print $1; exit }')
[ -n "$SERIAL" ] || { echo "aucun émulateur connecté"; exit 1; }

"$ADB" devices -l
"$ADB" -s "$SERIAL" reverse tcp:8090 tcp:8090
"$ADB" -s "$SERIAL" reverse tcp:8180 tcp:8180
"$ADB" -s "$SERIAL" reverse --list
flutter devices
```

<p class="res">Résultat</p>

```text
List of devices attached
emulator-5554          device product:sdk_gphone64_x86_64 model:sdk_gphone64_x86_64 device:emu64xa transport_id:2

host-17 tcp:8090 tcp:8090
host-17 tcp:8180 tcp:8180

Found 4 connected devices:
  sdk gphone64 x86 64 (mobile) • emulator-5554 • android-x64    • Android 16 (API 36) (emulator)
  Windows (desktop)            • windows       • windows-x64    • Microsoft Windows [version 10.0.26200.9974]
  Chrome (web)                 • chrome        • web-javascript • Google Chrome 158.0.8127.37
  Edge (web)                   • edge          • web-javascript • Microsoft Edge 157.0.4341.60

Run "flutter emulators" to list and start any available device emulators.

If you expected another device to be detected, please run "flutter doctor" to diagnose potential issues. You may also try increasing the time to wait for connected devices with the "--device-timeout" flag. Visit https://flutter.dev/setup/ for troubleshooting tips.
```

`flutter devices` voit quatre cibles : l'émulateur, Windows déclaré, Chrome et Edge. Seul l'émulateur nous intéresse ici. Les deux redirections `tcp:8090` et `tcp:8180` sont la seule plomberie réseau ; elles existent en développement, jamais en production.

## Construire et installer

L'APK debug est construit avec les huit paramètres. Le script du chapitre a d'abord produit le build fautif, installé pour capturer le 401, puis le build corrigé ; l'installation de ce dernier a lieu à l'étape des captures.

```bash
# Le build corrigé : l'application demande son jeton à localhost, l'émetteur attendu.
flutter build apk --debug \
    --dart-define=API_BASE_URL=http://127.0.0.1:8090 \
    --dart-define=KEYCLOAK_URL=http://localhost:8180 \
    --dart-define=KEYCLOAK_REALM=bibliotheque \
    --dart-define=KEYCLOAK_CLIENT=bibliotheque-api \
    --dart-define=KEYCLOAK_USER=koffi \
    --dart-define=KEYCLOAK_PASSWORD=koffi \
    --dart-define=ID_MEMBRE=2
ls -l build/app/outputs/flutter-apk/app-debug.apk
```

<p class="res">Résultat</p>

```text
Running Gradle task 'assembleDebug'...                             19,4s
√ Built build\app\outputs\flutter-apk\app-debug.apk
-rw-r--r-- 1 DELL 197121 183135832 Dec 10 12:34 build/app/outputs/flutter-apk/app-debug.apk
```

Un APK debug embarque toutes les architectures et les symboles de développement : sa taille n'annonce pas celle d'un APK release. Ici, `app-debug.apk` pèse 183 135 832 octets, soit environ 175 Mio. Le paquet s'installe par `adb install -r`, l'activité démarre par `am start`, et l'écran se capture par `adb exec-out screencap`.

## Cinq écrans, cinq preuves

```bash
# Les cinq écrans de l'application native, sur l'émulateur.
ADB=${ADB:-}
if [ -z "$ADB" ]; then
    if command -v adb >/dev/null 2>&1; then ADB=adb; else ADB=/c/dev/android-sdk/platform-tools/adb; fi
fi
SERIAL=$("$ADB" devices | awk 'NR > 1 && $2 == "device" { print $1; exit }')
[ -n "$SERIAL" ] || { echo "aucun émulateur connecté"; exit 1; }
"$ADB" -s "$SERIAL" reverse tcp:8090 tcp:8090
"$ADB" -s "$SERIAL" reverse tcp:8180 tcp:8180

TAILLE=$("$ADB" -s "$SERIAL" shell wm size | sed 's/.*: //')
LARGEUR=${TAILLE%x*}
HAUTEUR=${TAILLE#*x}
X_MILIEU=$((LARGEUR / 2))
X_ALERTES=$((LARGEUR * 83 / 100))
Y_ONGLETS=$((HAUTEUR * 94 / 100))
Y_CANDIDE=$((HAUTEUR * 23 / 100))
Y_GERMINAL=$((HAUTEUR * 29 / 100))

capturer() {
    "$ADB" -s "$SERIAL" exec-out screencap -p > "sorties/ch11/$1"
    echo "capture : sorties/ch11/$1"
}

"$ADB" -s "$SERIAL" install -r build/app/outputs/flutter-apk/app-debug.apk
"$ADB" -s "$SERIAL" shell am force-stop fr.exemple.bibliotheque_flutter
"$ADB" -s "$SERIAL" shell am start -n fr.exemple.bibliotheque_flutter/.MainActivity
sleep 8
capturer 07-catalogue.png

"$ADB" -s "$SERIAL" shell input tap "$X_MILIEU" "$Y_GERMINAL"
sleep 3
capturer 08-fiche-germinal.png

"$ADB" -s "$SERIAL" shell input keyevent 4
sleep 1
"$ADB" -s "$SERIAL" shell input tap "$X_MILIEU" "$Y_CANDIDE"
sleep 3
capturer 09-fiche-candide.png

"$ADB" -s "$SERIAL" shell input keyevent 4
sleep 1
"$ADB" -s "$SERIAL" shell input tap "$X_MILIEU" "$Y_ONGLETS"
sleep 3
capturer 10-emprunts.png

"$ADB" -s "$SERIAL" shell input tap "$X_ALERTES" "$Y_ONGLETS"
sleep 3
capturer 11-alertes.png
```

<p class="res">Résultat</p>

```text
Performing Streamed Install
Success
Starting: Intent { cmp=fr.exemple.bibliotheque_flutter/.MainActivity }
capture : sorties/ch11/07-catalogue.png
capture : sorties/ch11/08-fiche-germinal.png
capture : sorties/ch11/09-fiche-candide.png
capture : sorties/ch11/10-emprunts.png
capture : sorties/ch11/11-alertes.png
```

Le catalogue vient de l'API Spring : cinq livres, et Germinal est marqué **Emprunté** parce que koffi l'a réellement emprunté dans Oracle. La pastille des alertes affiche 2, calculées par le serveur.

<figure><img src="code/bibliotheque-flutter/sorties/ch11/07-catalogue.png" alt="Le catalogue de l'API Spring : cinq livres, Germinal emprunté, pastille de notifications à 2."><figcaption>Le catalogue de l'API Spring : cinq livres, Germinal emprunté, pastille de notifications à 2.</figcaption></figure>

La fiche de Germinal reçoit `disponible: false` et remplace l'action par **Indisponible**. Celle de Candide, disponible, garde le bouton **Emprunter** : le même écran, le même contrat, deux états calculés côté serveur.

<figure><img src="code/bibliotheque-flutter/sorties/ch11/08-fiche-germinal.png" alt="La fiche de Germinal : le serveur signale le prêt en cours, l'action Emprunter est remplacée par Indisponible."><figcaption>La fiche de Germinal : le serveur signale le prêt en cours, l'action Emprunter est remplacée par Indisponible.</figcaption></figure>

<figure><img src="code/bibliotheque-flutter/sorties/ch11/09-fiche-candide.png" alt="Candide, disponible : même écran, même contrat, action Emprunter active."><figcaption>Candide, disponible : même écran, même contrat, action Emprunter active.</figcaption></figure>

L'onglet Emprunts affiche 17 jours de retard, 8,50 € de pénalités et l'action Rendre. Les deux nombres viennent du serveur : date fixe, politique de retard et montant ne sont pas recalculés par l'application.

<figure><img src="code/bibliotheque-flutter/sorties/ch11/10-emprunts.png" alt="Mes emprunts : 17 jours de retard et 8,50 € de pénalités calculés par le serveur, action Rendre."><figcaption>Mes emprunts : 17 jours de retard et 8,50 € de pénalités calculés par le serveur, action Rendre.</figcaption></figure>

Les notifications sont elles aussi calculées : un retard et l'état des prêts de Koffi Yao. L'application ne fait que les afficher et compter les niveaux.

<figure><img src="code/bibliotheque-flutter/sorties/ch11/11-alertes.png" alt="Les notifications calculées : retard de Germinal et état des prêts de Koffi Yao."><figcaption>Les notifications calculées : retard de Germinal et état des prêts de Koffi Yao.</figcaption></figure>

## Les données derrière les écrans

La même requête, résumée par un script, montre ce que le serveur a réellement renvoyé avec le jeton de koffi. Aucun jeton n'est affiché : seule sa longueur l'est.

```bash
# Les données réelles du membre 2 (koffi), lues avec son jeton.
JETON=$(curl -sf -X POST http://localhost:8180/realms/bibliotheque/protocol/openid-connect/token \
    -H "Content-Type: application/x-www-form-urlencoded" \
    -d "grant_type=password&client_id=bibliotheque-api&username=koffi&password=koffi&scope=openid" |
    python -c "import sys, json; print(json.load(sys.stdin)['access_token'])")

echo "Catalogue :"
curl -sf http://127.0.0.1:8090/livres -H "Authorization: Bearer $JETON" | python -c '
import json, sys
livres = json.load(sys.stdin)
print(len(livres), "livres ; indisponibles :",
      ", ".join(l["titre"] for l in livres if not l["disponible"]))
'

echo "Emprunts du membre 2 :"
curl -sf http://127.0.0.1:8090/emprunts/membre/2 -H "Authorization: Bearer $JETON" | python -c '
import json, sys
for e in json.load(sys.stdin):
    print(e["titre"], ":", e["debut"], "->", e["finPrevue"], "; retour", e["retour"] or "aucun")
'

echo "Notifications du membre 2 :"
curl -sf "http://127.0.0.1:8090/notifications?idMembre=2" -H "Authorization: Bearer $JETON" | python -c '
import json, sys
for n in json.load(sys.stdin):
    print(n["niveau"], ":", n["message"], "-", n["date"])
'
```

<p class="res">Résultat</p>

```text
Catalogue :
5 livres ; indisponibles : Germinal
Emprunts du membre 2 :
Germinal : 2026-11-02 -> 2026-11-23 ; retour aucun
Notifications du membre 2 :
retard : « Germinal » : 17 jours de retard - 2026-11-23
info : Koffi Yao : 1 emprunt en cours - 2026-12-10
```

Le catalogue protégé contient cinq livres, pas les douze de l'API de démonstration : les deux jeux de données sont différents. Le prêt de Germinal a commencé le 2 novembre et devait finir le 23 ; au 10 décembre, il est en retard de 17 jours. La pénalité de 8,50 € est donc `17 × 0,50 €`, calculée par le serveur. Les notifications reprennent ces faits, plus une information de bienvenue.

Les droits sont vérifiés côté serveur, pas dans l'application : un adhérent qui demande les emprunts d'un autre reçoit 403 ; le jeton de koffi ne donne accès qu'à `idMembre=2`. Les tests du tome 15 le prouvent, et le contrôle d'appartenance est dans le service.

## La porte côté serveur

Le chapitre ne se contente pas des captures : les tests Maven de l'API sécurisée sont rejoués. Ils incluent les tests de sécurité de l'API et un test Keycloak par Testcontainers.

```bash
# La porte côté serveur : les tests de l'API sécurisée (Maven, Testcontainers).
cd ../bibliotheque-securite
./mvnw test > target/ch11-mvn.log 2>&1
grep -E "^\[INFO\] Tests run:" target/ch11-mvn.log | tail -n 1
grep -E "BUILD (SUCCESS|FAILURE)" target/ch11-mvn.log
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 29, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

La sortie donne le total et le verdict : **29 tests, 0 échec**, dont le test Keycloak par Testcontainers qui échange un vrai mot de passe. Quatre contrôles ont été ajoutés pour ce tome : la disponibilité dans la fiche, les emprunts vus par leur propriétaire, le refus 403 d'un autre membre et les emprunts vides d'awa. Un échec aurait interrompu `executer.py`. Les tests Flutter passent de leur côté : 47 tests, dont trois nouveaux pour le jeton et l'en-tête `Authorization`.

## Ce qui est vérifié maintenant

| Élément | Vérifié ? | Preuve ou raison |
|---|---|---|
| Émulateur Android connecté | oui | `adb devices`, Android 16 (API 36), tunnels actifs |
| APK debug installé et lancé | oui | `adb install -r`, activité démarrée, 5 captures |
| Catalogue et fiches sur l'API réelle | oui | `disponible` calculé, Germinal indisponible, Candide disponible |
| Emprunts, pénalités, notifications | oui | 17 jours, 8,50 €, deux alertes, données de koffi |
| Jeton OAuth2 Keycloak | oui | 1 027 caractères, rôle ADHERENT, émetteur localhost |
| Règle de l'émetteur | oui | 200 pour localhost, 401 pour 127.0.0.1 |
| Tests Flutter | oui | 47 tests, analyse et couverture |
| Tests Spring (Maven) | oui | 29 tests, 0 échec, test Keycloak par Testcontainers |
| Web et Edge | oui | chapitres 5 à 9, 7 captures Playwright |
| Téléphone physique | non | émulateur seulement |
| Windows desktop | non | Visual Studio absent |
| HTTPS, CORS et PKCE en production | non | atelier local, flux mot de passe |

La règle de la série tient : chaque case cochée renvoie à une sortie ou à une capture. Les cases non cochées disent exactement ce qui manque.

## TP guidé

1. Relancez l'API et vérifiez les trois services :

```bash
cd code/bibliotheque-securite
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.arguments=--bibliotheque.aujourdhui=2026-12-10
curl -s http://127.0.0.1:8090/actuator/health
```

2. Demandez un jeton et appelez le catalogue avec et sans lui :

```bash
JETON=$(curl -s -X POST http://localhost:8180/realms/bibliotheque/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password&client_id=bibliotheque-api&username=koffi&password=koffi&scope=openid" |
  python -c "import sys,json;print(json.load(sys.stdin)['access_token'])")
curl -s -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8090/livres
curl -s -o /dev/null -w '%{http_code}\n' http://127.0.0.1:8090/livres -H "Authorization: Bearer $JETON"
```

3. Rejouez le piège de l'émetteur : reconstruisez avec `KEYCLOAK_URL=http://127.0.0.1:8180`, installez, observez le 401, puis revenez à `localhost` et vérifiez le catalogue.

<div class="box test" markdown="1">
Exercices

★ Citez trois preuves de ce chapitre qui ne dépendent pas de l'interface : une commande, une sortie HTTP et un test.

★★ Pourquoi l'API refuse-t-elle un jeton correctement signé ? Où se trouve la valeur attendue, et comment la changer sans recompiler le serveur ?

★★★ Pourquoi le flux « mot de passe » est-il acceptable en atelier et inadapté en production ? Décrivez le flux recommandé et ce qu'il protège.
</div>

## Mini-projet

Branchez l'application sur le compte `awa` (mot de passe `awa`, membre 1) et capturez ses écrans. Vérifiez qu'elle ne voit ni les emprunts ni les pénalités de koffi, puis expliquez où le 403 est décidé. Bonus : remplacez le flux mot de passe par une page de connexion Keycloak ouverte dans un navigateur, sans changer le client HTTP.

## À retenir

- La même application vise l'API de démonstration ou l'API Spring : seuls les `--dart-define` et un adaptateur changent.
- Un JWT est valide pour un émetteur précis ; `localhost` et `127.0.0.1` ne sont pas interchangeables.
- `adb reverse` relie l'émulateur au poste en développement, jamais en production.
- Les captures Android prouvent l'APK, les données et les droits ; elles ne remplacent pas un test.
- Les pénalités et notifications sont calculées par le serveur, pas par l'écran.

# Annexe A — Corrigés des exercices et des mini-projets {.annexe .a}

## Chapitre 0

★ L'adresse par défaut vient de `String.fromEnvironment('API_BASE_URL', defaultValue: 'http://127.0.0.1:8093')`. Sans `--dart-define`, le build vise cette adresse locale ; en production, il faut fournir la bonne valeur au build.

★★ `Config` peut exposer `static const String version = '1.1.0';`. Un test de widget construit `BibliothequeApp`, ouvre une fiche, puis `expect(find.textContaining('1.1.0'), findsOneWidget)` si la fiche affiche la version.

★★★ `main.dart` ne fait que lier le SDK à l'application : initialiser la sémantique et construire `BibliothequeApp`. Avantage : le point d'entrée reste stable, les tests peuvent construire l'application sans passer par `main`. Inconvénient : une configuration mal placée peut devenir invisible ; il faut la documenter.

## Chapitre 1

★ `Future.wait` rend une `List` des résultats dans l'ordre des futures. Les trois délais courent en parallèle : le total est proche du plus long (120 ms), pas de la somme (360 ms).

★★ Avant d'ajouter le traitement de `EnPause`, le `switch` n'est plus exhaustif et la compilation échoue. C'est le comportement voulu : le compilateur oblige à traiter le nouveau cas.

★★★ `Future` produit une valeur unique ; `Stream` produit zéro, une ou plusieurs valeurs dans le temps. Un flux de notifications serait adapté à un serveur push (abonnement, annulation), mais il demande une connexion persistante et une gestion de reconnexion ; la veille par `Timer` est plus simple mais consomme des requêtes.

## Chapitre 2

★ `deprecated_member_use` → importer `material_ui` ; `use_key_in_widget_constructors` → ajouter `{super.key}` ; `unnecessary_this` → supprimer `this.`. Autres réponses acceptées parmi le tableau.

★★ Après un `await`, l'écran peut avoir été retiré de l'arbre ; `context` n'est plus sûr. On capture le navigateur ou le messager avant l'attente, puis on vérifie `if (!mounted) return;` avant d'utiliser `context`.

★★★ Deux bugs : une réponse non 200 laisse l'écran sans message ; un livre déjà emprunté reste cliquable et le serveur renvoie 409 sans que l'écran l'affiche. Tests : simuler une erreur et vérifier le bandeau ; simuler un 409 et vérifier le message.

## Chapitre 3

★ `response.body` décode selon l'en-tête `charset`, parfois absent ou incorrect ; `utf8.decode(bodyBytes)` impose UTF-8 et évite les caractères remplacés.

★★ Dans `Livre.depuisJson`, après la validation de `genre`, ajouter `if (genre != null && genre.length > 40) throw const FormatException('genre trop long');`. Le test vérifie `throwsA(isA<FormatException>())` et éventuellement le message.

★★★ `TypeError` signale une conversion impossible (`"1862" as int`) et provient d'un bug de code ; `FormatException` est levée volontairement pour une donnée invalide. Le client attrape les deux et les traduit en `ErreurApi` avec « fiche illisible ».

## Chapitre 4

★ 2xx → modèle ; 4xx/5xx → `ErreurApi` avec `detail` ; délai → `DelaiDepasse` ; connexion refusée → `ErreurApi` sans statut. L'écran affiche un bandeau ou un `SnackBar`.

★★ `Uri.replace(path:)` encode correctement les segments et les paramètres. Avec une base `http://hote/api`, remplacer le chemin par `/livres` supprime `/api` : il faut alors construire l'URL de base avec le préfixe ou utiliser `resolve`.

★★★ Un 409 est déterministe : réessayer donnera le même résultat tant que l'état ne change pas. L'écran affiche le message, réactive l'action et laisse l'utilisateur revenir au catalogue. Pour une panne réseau, il peut proposer « Réessayer ».

## Chapitre 5

★ `onGenerateRoute` permet de construire une page selon le nom et les arguments, y compris une route inconnue. `/livre/9782253096337` produit `DetailEcran` avec cet ISBN.

★★ Après le retour de la fiche, le livre a pu être emprunté ou rendu : recharger le catalogue remet les pastilles à jour sans rechargement manuel.

★★★ `_version` identifie la requête la plus récente. Sans lui, une recherche lente (« mi ») peut terminer après une recherche récente (« mis ») et écraser la liste avec un résultat obsolète.

## Chapitre 6

★ Pendant `_envoi`, le bouton est désactivé : sans cela, un double clic envoie deux requêtes, dont une sera refusée en 409 après un succès.

★★ L'emprunt est enregistré côté serveur ; seul le rafraîchissement échoue. L'écran doit conserver la confirmation et afficher l'erreur de rafraîchissement sans prétendre que l'emprunt a échoué.

★★★ Une clé d'idempotence (UUID généré par l'écran, envoyé dans l'en-tête ou le corps) permet au serveur de reconnaître un rejeu et de renvoyer le même emprunt. Le serveur doit aussi garantir l'unicité (un prêt en cours par livre) : deux clients différents peuvent sinon emprunter le même livre.

## Chapitre 7

★ Après la fermeture de l'écran, la minuterie continuerait d'appeler l'API et de notifier un objet détruit ; le test échoue ou fuit. `dispose` l'annule.

★★ Le badge compte toutes les alertes (3) ; `retards` compte seulement le niveau `retard` (1). Le badge est dans la barre de navigation ; le détail est dans l'écran Notifications.

★★★ Polling : coût réseau et batterie proportionnels au nombre de clients, latence jusqu'à 30 s. Push : infrastructure serveur, gestion des jetons et des permissions, reconnexion ; mais notifications immédiates et économes.

## Chapitre 8

★ Le formatage prouve que le code respecte la convention et que la vérification échoue en intégration continue sinon. Il ne prouve ni la compilation, ni le comportement.

★★ 88,6 % mesure des lignes exécutées, pas des assertions. Risques non couverts : navigation après erreur réseau, comportement du bouton retour Android, TLS/CORS en production.

★★★ `config.dart` : tester les valeurs par défaut et les `--dart-define` demande un build séparé ; peu utile. `client_bibliotheque.dart` : tester `toString` des exceptions est possible mais faible valeur. Mieux vaut couvrir les branches d'erreur du client HTTP.

## Chapitre 9

★ Formatage, analyse, tests, couverture, build ; commandes : `dart format --set-exit-if-changed`, `flutter analyze`, `flutter test --coverage`, `resume_lcov.py`, `flutter build web`.

★★ L'URL est une constante de compilation, ce qui évite un fichier de configuration à l'exécution et permet d'optimiser le build. Pour la recette, reconstruire avec `--dart-define=API_BASE_URL=https://recette…`.

★★★ Bouton retour Android : test d'intégration sur appareil ou émulateur ; hors ligne : couper le réseau et vérifier l'état d'erreur ; TLS/CORS : test de bout en bout derrière un reverse proxy avec HTTPS et une origine autorisée.

## Chapitre 10

★ Trois preuves sans interface : `adb devices` montre l'émulateur connecté ; `curl` renvoie 200 avec le jeton de localhost et 401 avec celui de 127.0.0.1 ; les tests Maven et Flutter passent.

★★ Spring compare la revendication `iss` du jeton à `spring.security.oauth2.resourceserver.jwt.issuer-uri`, dans `application.properties`. La valeur se change par la variable `BIBLIOTHEQUE_ISSUER` sans recompiler le code, mais il faut alors redémarrer l'API et reconstruire l'application avec la même adresse.

★★★ Le flux mot de passe fait transiter le mot de passe par l'application et ne permet ni SSO ni PKCE. En production : authorization code avec PKCE, redirection vers une page Keycloak, jetons courts et rotation du refresh token, tout en HTTPS.

## Mini-projets

0. `inventaire.sh` : boucle sur `lib/*/`, `find "$d" -name '*.dart' | wc -l`, total avec `wc -l`; `test -d lib || exit 1`.
1. `fiches.dart` : records et fonctions pures ; tests `expect(titresRecents(1900), [...])`.
2. Legacy : extraire un `ClientBibliotheque`, injecter un faux client, tester l'erreur et le 409.
3. `Livre.cote` : normaliser titre/auteur avec une table d'accents, extraire deux/trois lettres, tester genre absent.
4. Route `genre` : filtrer avec `_normaliser`, ajouter la méthode au contrat, au client et un test `MockClient`.
5. Filtre par genre : `FilterChip` dans l'AppBar, état `genre` dans `CatalogueEtat`, test de sélection.
6. Confirmation : `showDialog` avant `emprunter`, test annulation (0 appel) et confirmation (1 appel).
7. Échéance relative : fonction `String echeanceRelative(DateTime fin, DateTime maintenant)`, tests à ±1 jour.
8. Recherche vide : `enterText('zzz')`, `receiveAction(search)`, vérifier « Aucun résultat ».
9. Archive : `tar -czf build-web.tgz -C build web`, servir sur 8095, vérifier index et API.
10. Compte `awa` : reconstruire avec `KEYCLOAK_USER=awa KEYCLOAK_PASSWORD=awa ID_MEMBRE=1`, vérifier le catalogue puis l'absence de prêts et de pénalités de koffi. Le 403 vient de `@PreAuthorize`, dans le contrôleur et le service de l'API, pas de l'écran.

# Annexe B — Aide-mémoire {.annexe .b}

## Commandes

| Besoin | Commande |
|---|---|
| versions | `flutter --version`, `dart --version`, `flutter doctor` |
| dépendances | `flutter pub get` |
| analyse | `flutter analyze` |
| format (vérifier) | `dart format --output=none --set-exit-if-changed lib test tool exemples/dart` |
| tests | `flutter test`, `flutter test --coverage` |
| test ciblé | `flutter test test/ui --plain-name "emprunte un livre"` |
| build web | `flutter build web --release --dart-define=API_BASE_URL=…` |
| servir | `python -m http.server 8094 --directory build/web` |
| API démo | `dart run tool/serveur_demo.dart --port 8093 --date 2026-12-10` |
| jeton Keycloak | `curl -X POST …/realms/bibliotheque/protocol/openid-connect/token -d "grant_type=password&client_id=bibliotheque-api&username=koffi&password=koffi"` |
| APK | `flutter build apk --debug --dart-define=…` |
| appareil | `adb devices -l`, `adb -s emulator-5554 shell wm size` |
| tunnel | `adb -s emulator-5554 reverse tcp:8090 tcp:8090` |
| installer | `adb -s emulator-5554 install -r build/app/outputs/flutter-apk/app-debug.apk` |
| capture native | `adb -s emulator-5554 exec-out screencap -p > capture.png` |
| capture | `python outils/captures.py catalogue sortie.png` |
| campagne | `python executer.py` |

## Ports et adresses

| Service | Adresse |
|---|---|
| API de démonstration | `http://127.0.0.1:8093` |
| build web servi | `http://127.0.0.1:8094` |
| application en développement | `flutter run -d chrome` (port choisi par Flutter) |
| API Spring sécurisée | `http://127.0.0.1:8090` |
| Keycloak | `http://localhost:8180`, realm `bibliotheque` |
| Oracle | `localhost:1523` |
| tunnels émulateur | `adb reverse tcp:8090` et `tcp:8180` |
| remise à zéro | `POST /admin/reset` (204) |

## Syntaxe utile

| Sujet | Forme |
|---|---|
| record | `final (a, b) = (1, 2);` ou `({String titre, int annee})` |
| classe scellée | `sealed class Etat {}` puis `switch (e) { A() => …, B() => … }` |
| null safety | `String? genre; final g = genre ?? 'inconnu';` |
| future | `final x = await futur;` `await Future.wait([a, b]);` |
| flux | `Stream<int> f() async* { yield 1; }` puis `await for (…)` |
| erreur | `try { … } on FormatException catch (e) { … }` |
| widget | `StatelessWidget` / `StatefulWidget` + `build` |
| état | `class E extends ChangeNotifier { void f() { … notifyListeners(); } }` |
| écoute | `ListenableBuilder(listenable: e, builder: (context, _) => …)` |
| navigation | `Navigator.pushNamed(context, '/livre/$isbn', arguments: livre)` |
| après await | `if (!mounted) return;` |

## Vocabulaire

- **Widget** : description immuable d'une partie de l'interface ; l'état vit dans un `State` ou un `ChangeNotifier`.
- **Build** : exécution de `build` pour produire l'arbre courant.
- **Sémantique** : arbre d'accessibilité ; sur le web, il expose les libellés au navigateur et à Playwright.
- **Dart define** : constante fournie à la compilation (`--dart-define`).
- **Doublure** : implémentation de test d'un contrat (`FauxClient`, `MockClient`).
- **Veille** : interrogation périodique de l'API en l'absence de push.
- **lcov** : format de rapport de couverture ligne par ligne.
- **Artefact** : résultat de build destiné au déploiement (`build/web`).
- **JWT** : jeton signé, lisible, dont le serveur vérifie signature, dates et émetteur.
- **Émetteur (`iss`)** : adresse de l'autorité qui a signé le jeton ; elle fait partie du contrat.
- **Resource server** : API qui accepte un jeton d'accès au lieu d'un mot de passe.
- **PKCE** : extension du flux avec redirection, qui empêche l'interception du code.
- **adb reverse** : redirection d'un port de l'appareil vers le poste, en développement.

# Annexe C — Sources et reproductibilité {.annexe .c}

## Le projet

Tout le code est dans `livres/code/bibliotheque-flutter` :

```text
bibliotheque-flutter/
  lib/main.dart              point d'entrée, sémantique optionnelle
  lib/app.dart               MaterialApp, routes, création des états
  lib/config.dart            --dart-define : API, membre, Keycloak, sémantique, délais
  lib/domaine/               Livre, Emprunt, Alerte, Dates
  lib/donnees/               ClientBibliotheque, ApiBibliotheque, AuthKeycloak
  lib/etat/                  CatalogueEtat, EmpruntsEtat, AlertesEtat
  lib/ui/                    coquille, catalogue, fiche, emprunts, alertes
  test/                      aides (FauxClient, données) et 47 tests
  tool/                      serveur_demo.dart, fiche_demo.dart
  exemples/dart/             collections.dart, async.dart
  exemples/avant/            la version legacy mesurée
  chapitres/chNN/*.sh        39 scripts, deux à huit par chapitre
  sorties/chNN/*.txt, *.png  sorties et captures réelles
  outils/                    resumes de tests et lcov, captures Playwright
  outils.sh, executer.py     le banc de campagne
  android/                   la cible Android créée par flutter create
  web/                       la coquille web créée par flutter create
```

## Rejouer la campagne

Depuis `livres/` :

```bash
cd code/bibliotheque-flutter
python executer.py
cd ../..
python sources-flutter/figures.py
python sources-flutter/assemble.py sources-flutter/flutter.src.md flutter.md
python build.py flutter.md Flutter_et_Dart.pdf
```

Prérequis : Flutter 3.50 (Dart 3.14), Python 3.12, Git Bash, Edge et Playwright. Le SDK peut être ajouté au `PATH` par `outils.sh`. Les ports 8093 et 8094 doivent être libres. La campagne des chapitres 0 à 9 lance l'API de démonstration et le serveur web, puis les arrête dans tous les cas.

Le chapitre 10 ajoute ses propres prérequis : Docker Desktop, l'API Spring du tome 15 sur 8090 avec Keycloak sur 8180 et Oracle sur 1523, un émulateur Android connecté, et `adb` dans le `PATH` (ou `ADB=/chemin/adb`). `python executer.py ch11` rejoue ses huit scripts ; ils échouent avec un message clair si un service ou l'appareil manque.

## Versions de la campagne

| Composant | Version |
|---|---|
| Flutter | 3.50.2 stable |
| Dart | 3.14.2 |
| DevTools | 2.61.0 |
| material_ui | 1.13.0 |
| http | 1.2+ |
| flutter_lints | 5.0.0 |
| Android SDK | 36.0.0, émulateur API 36 x86_64 |
| Spring Boot / Security | 4.2.0 / 7 |
| Keycloak | 26.4.0 |
| Oracle | 21c XE (image `gvenzl/oracle-xe:21-slim-faststart`) |
| Edge + Playwright | captures 430 × 932, facteur 2 |
| Émulateur Android | captures 1080 × 2400, densité 420 |
| Python | 3.12 |
| API de démonstration | date fixe 2026-12-10, port 8093 |
| API Spring | date fixe 2026-12-10, port 8090 |

## Provenance des résultats

Toutes les sorties marquées **Résultat** proviennent de `sorties/`, écrites par `executer.py` lors de la campagne du 10 décembre 2026 sur la machine de l'auteur (Windows 11, Git Bash). Les captures web sont produites par `outils/captures.py` sur le build réel, avec l'API de démonstration. Celles du chapitre 10 sont prises par `adb exec-out screencap` sur l'émulateur, avec l'API Spring et Keycloak. Les durées, tailles et numéros de build varient d'une exécution à l'autre ; les versions, compteurs, statuts et verdicts sont reproductibles.

Points corrigés pendant la campagne :

- migration des imports vers `material_ui` après la dépréciation de `flutter/material.dart` ;
- paramètre de constructeur renommé `client` pour ne pas masquer `package:http` ;
- test « Catalogue » trouvé deux fois (barre supérieure et navigation), requête restreinte à l'`AppBar` ;
- pastille restée « Disponible » après un emprunt : mise à jour locale de la fiche ;
- badge resté à 3 après un retour : rafraîchissement des alertes depuis l'écran Emprunts ;
- API de démonstration : journal à 0 octet et courses de réponse, corrigés par un `_json` synchrone ;
- `POST /admin/reset` renvoyait 200, corrigé en 204 ;
- Playwright ne trouvait pas les libellés ARIA : attente sur le texte réel du DOM et activation de la sémantique ;
- résumés de tests au singulier (« 1 réussi ») et noms de tests filtrés par JSON ;
- premier APK Android en 401 : jeton émis par `127.0.0.1` alors que l'API attend `localhost` ; alignement des deux adresses ;
- notification « 1 emprunts en cours » : accord au singulier corrigé avant la capture finale ;
- ajout du champ `disponible` au record de requête : Jackson 3 refuse un booléen primitif absent et renvoie 400 ; le DTO de requête garde cinq champs et un record `LivreReponse` porte la disponibilité.

## Références

Ce tome ne recopie ni texte, ni exemple, ni jeu de données de `Assets/`. L'ouvrage ENI consacré à Flutter et Dart (`Assets/eni flutter application mobile avec dart.pdf`) a servi de référence de plan et de vocabulaire ; les exemples, le code, les données et les chiffres du livre viennent uniquement du projet `bibliotheque-flutter`.

Les autres références sont les documentations officielles, consultées pour les versions et les options :

- Flutter, documentation du framework, de Material 3, de la sémantique et du build web ;
- Dart 3, guide du langage : records, classes scellées, patterns, null safety, asynchronisme ;
- paquet `http`, documentation de `Client`, `MockClient` et des exceptions ;
- Playwright pour Python, documentation de `get_by_role`, `wait_for_selector` et des captures ;
- RFC 6749, The OAuth 2.0 Authorization Framework, et OpenID Connect Core, pour les flux et la revendication `iss` ;
- Spring Security, documentation du *resource server* OAuth2 et du validateur d'émetteur ;
- Android, documentation de `adb reverse`, `adb install` et `screencap` ;
- RFC 9457, Problem Details for HTTP APIs ;
- Material 3, guide des composants et des thèmes.
