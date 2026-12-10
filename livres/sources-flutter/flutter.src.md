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

@@fig chaine|Le trajet réel : le code Dart est compilé, rendu à l'écran, et parle à l'API de démonstration sur le port 8093.@@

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

@@cmd ch01/01-outils@@

Trois lignes comptent. Flutter 3.50.2 et Dart 3.14.2 sont les versions de la campagne ; `flutter doctor` coche le SDK, la chaîne Android et Chrome. Il marque **Visual Studio** absent : c'est nécessaire pour compiler une application Windows de bureau, pas pour le web, Android ni les tests. À ce stade, la cible de preuve est le web ; le SDK Android est déclaré mais aucun émulateur n'est lancé. Le chapitre 10 démarrera l'AVD `demo36` et produira l'APK.

<div class="box piege" markdown="1">
Piège : confondre « installé » et « mesuré »

`flutter doctor` vérifie des chaînes d'outils, pas des applications. Android coché ne signifie pas qu'un APK a été construit ni testé sur un téléphone. Visual Studio manquant ne bloque pas ce livre, mais interdit le build Windows. Chaque affirmation de la série doit nommer la cible réellement exécutée : c'est pourquoi le chapitre 10 installe l'APK et capture l'écran natif.
</div>

## Lire le projet

@@cmd ch01/02-projet@@

`flutter pub get` résout les dépendances et écrit `pubspec.lock` ; les avertissements « newer versions » sont normaux. Les 21 fichiers de `lib/` se lisent par couches : `domaine` ne dépend de rien, `donnees` traduit le JSON, `etat` porte les règles d'écran, `ui` dessine. Cette séparation rend le domaine testable sans widget et l'interface testable avec une doublure de l'API.

@@file yaml pubspec.yaml@@

Le point notable est `material_ui: ^1.13.0`. Depuis Flutter 3.47, `package:flutter/material.dart` est déprécié au profit de `package:material_ui/material_ui.dart` ; le projet importe donc ce paquet partout. L'ancien import fonctionne encore mais produit un avertissement, et le chapitre 2 le mesure sur la version « avant ».

@@file dart lib/config.dart@@

`String.fromEnvironment` et `bool.fromEnvironment` sont évalués à la **compilation**, pas à l'exécution. C'est ce qui permet au même code de viser `127.0.0.1:8093` en atelier et une autre adresse en production, sans fichier de configuration secret. La sémantique est activée seulement pour les captures : le rendu Flutter web est un canvas, et Playwright a besoin de l'arbre d'accessibilité pour voir les libellés.

## La première porte

@@cmd ch01/03-analyse@@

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

@@fig dart3|Quatre outils du langage, utilisés dans tout le projet ; les deux fichiers d'exemple sont exécutés ci-dessous.@@

## Collections et motifs

@@file dart exemples/dart/collections.dart@@

@@cmd ch02/01-collections@@

Le fichier illustre quatre gestes. `for` et `if` dans une liste construisent `modernes` sans boucle impérative. La **collection-map** `{for (...) titre: annee}` indexe les fiches. Le **record** `(titre, annee)` se déstructure en `final (premier, dernier)`. Enfin, `sealed class Etat` ferme la famille `Chargement`, `Pret`, `Erreur` : le `switch` couvre les trois cas et le compilateur refuse un `else` oublié ou un cas manquant. Chaque `print` ci-dessus est une sortie réelle.

## L'asynchronisme

@@file dart exemples/dart/async.dart@@

@@cmd ch02/02-async@@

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

@@frag dart exemples/avant/lib/main.dart|class EcranAvant|  @override\n  Widget build@@

Le fichier tient en 75 lignes et illustre, sans le dire, les pièges d'une application Flutter amateur : aucun test, erreurs silencieuses, `Navigator` après un délai, `print` en production.

## La mesure

@@cmd ch03/01-avant@@

Dix avertissements, et un **code de sortie 1**. Les scripts utilisent `set +e` pour capturer le code sans arrêter la campagne : c'est une mesure, pas un échec du banc.

@@cmd ch03/02-tests-avant@@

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

@@frag dart lib/main.dart|SemanticsHandle? _semantique|EOF@@

Le bouton et la fiche appliquent les règles de façon visible : un livre indisponible désactive l'action, un double envoi est empêché, une erreur du serveur devient un message lisible. Le résultat de la porte est net :

@@cmd ch03/03-propre@@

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

@@file dart tool/fiche_demo.dart@@

@@cmd ch04/01-json@@

Le même programme, lancé avec `--invalide`, montre le refus :

@@cmd ch04/02-erreurs@@

@@frag dart lib/domaine/livre.dart|class Livre|factory Livre.depuisJson@@

@@frag dart lib/domaine/livre.dart|factory Livre.depuisJson|Livre avecDisponibilite@@

`Livre.depuisJson` vérifie d'abord les types (`is! String`, `is! int`), puis les règles (treize chiffres, titre non vide, année positive). Elle lève `FormatException` avec un message court. `disponible` a une valeur par défaut : le champ peut manquer sans rendre la fiche inutilisable. `avecDisponibilite` produit une copie, ce qui évite de muter un objet partagé. `==` et `hashCode` comparent les valeurs : deux fiches identiques sont égales, ce qui simplifie les tests.

@@fig modele|Le domaine convertit le JSON à la frontière, puis reste typé ; `Dates` centralise le formatage français.@@

## Dates et prêts

@@frag dart lib/domaine/dates.dart|static DateTime jour|static String euros@@

`Dates.jour` supprime l'heure pour que la différence en jours ne dépende pas de l'heure d'exécution. `joursEntre` compte des jours calendaires, pas des millisecondes. `court` produit « 10 déc. 2026 » et `euros` produit « 4,50 € » : le formatage est une règle du domaine, pas une décoration d'écran.

@@frag dart lib/domaine/emprunt.dart|bool get enCours|factory Emprunt.depuisJson@@

Un emprunt rendu n'est jamais en retard, même si sa date d'échéance est passée. Un emprunt en cours compte les jours entre l'échéance et aujourd'hui, sans valeur négative. Les dates arrivent en ISO 8601 (`2026-12-01`) et `DateTime.parse` les lit directement.

@@frag dart lib/domaine/alerte.dart|/// Gravité|class Alerte@@

Le niveau d'alerte est un `enum` enrichi : `depuis` traduit la chaîne de l'API, `libelle` fournit le texte français. Le `switch` est exhaustif : ajouter un niveau sans mettre à jour `libelle` ne compile pas. C'est exactement l'usage de `sealed`/`switch` du chapitre 1, ici sur un `enum`.

## Les tests du domaine

@@cmd ch04/03-tests@@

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

@@cmd ch05/01-api@@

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

@@frag dart lib/donnees/client_bibliotheque.dart|abstract interface class|/// Une réponse d'erreur@@

Sept méthodes, deux exceptions. `ErreurApi` porte un statut **nullable** : `null` signifie que la requête n'a pas abouti (réseau, réponse illisible). `DelaiDepasse` porte le délai pour que le message soit explicite. L'interface ne connaît que ces types ; elle n'a jamais à interpréter un code HTTP ni un texte de socket.

## Le client HTTP

@@frag dart lib/donnees/api_bibliotheque.dart|class ApiBibliotheque|dynamic _lire@@

Le constructeur accepte un `http.Client` : en production, il en crée un ; en test, on injecte `MockClient`. Le paramètre s'appelle `client` et non `http`, pour ne pas masquer le préfixe de bibliothèque. `_uri` remplace le chemin et les paramètres sur l'URL de base, ce qui évite les concaténations fragiles. `_obtenir` et `_envoyer` appliquent le même délai et traduisent les deux familles d'échec réseau.

@@frag dart lib/donnees/api_bibliotheque.dart|dynamic _lire|List<T> _liste@@

`_lire` décode toujours `bodyBytes` en UTF-8, même si le serveur annonce un autre jeu de caractères. Si le corps n'est pas du JSON, l'erreur devient « réponse illisible du serveur ». Si le statut n'est pas 2xx, le `detail` du ProblemDetail (RFC 9457) est préféré au code nu. `_liste` vérifie que la réponse est bien une liste et transforme chaque élément, en traduisant `FormatException` et `TypeError` en `ErreurApi` : aucune exception de bas niveau ne remonte à l'écran.

@@fig http|Quatre issues, deux exceptions : le reste de l'application n'a pas à connaître HTTP.@@

## Les tests du client

@@cmd ch05/02-client@@

`MockClient` remplace le transport : la requête ne sort pas de la machine. Le premier test vérifie l'URL et le paramètre `titre`. Le test 404 vérifie le statut et le message du `detail`. Le test 409 vérifie aussi le corps **envoyé** (`isbn`, `idMembre`). Les tests suivants couvrent une réponse non JSON, un délai de 30 ms face à une réponse de 200 ms, les pénalités et notifications, et une `ClientException`. Sept tests, aucun serveur.

<div class="box piege" markdown="1">
Piège : un 409 n'est pas une panne

Quand le serveur répond 409 « déjà emprunté », le réseau fonctionne, l'API fonctionne, la règle métier s'applique. L'interface doit afficher le message et laisser l'utilisateur revenir au catalogue ; elle ne doit ni réessayer automatiquement, ni proposer « Réessayer » comme pour une panne. Le code distingue les deux par le statut : `409` pour un conflit métier, `null` pour une requête qui n'a pas abouti. Cette distinction vient d'être testée.
</div>

## Le conflit, de bout en bout

@@cmd ch05/03-conflit@@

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

@@fig widgets|L'arbre réel : une coquille, trois onglets, une fiche atteinte par l'ISBN.@@

## La coquille et les routes

@@frag dart lib/ui/coquille.dart|bottomNavigationBar: NavigationBar|    );@@

`Coquille` ne possède pas d'état : elle reçoit les trois états et l'onglet courant. Le `switch` choisit l'écran ; `NavigationBar` remplace la route au lieu d'empiler, ce qui garde une adresse lisible (`/#/emprunts`, `/#/alertes`) et un bouton retour cohérent. Le badge écoute `alertes.nombre` : il se met à jour quand la veille recharge les notifications.

@@frag dart lib/app.dart|if (nom.startsWith('/livre/'))|return _page(settings, const _EcranInconnu());@@

`onGenerateRoute` construit chaque page à la demande. La route `/livre/<isbn>` transmet l'ISBN dans l'URL et, si le catalogue l'a déjà, l'objet `Livre` en argument : la fiche s'affiche immédiatement puis se revalide. Une route inconnue affiche un écran de secours avec un retour au catalogue.

## L'état du catalogue

@@file dart lib/etat/catalogue_etat.dart@@

`charger` incrémente `_version` avant chaque requête. À la fin, si une requête plus récente a pris la main, la réponse ancienne est ignorée. Sans ce compteur, une recherche lente pourrait écraser une recherche récente. Le drapeau `chargement` est remis à `false` dans `finally`, et `notifyListeners` prévient l'écran. Les erreurs sont stockées en texte : `ErreurApi` et `DelaiDepasse` ont déjà un message lisible.

## Le catalogue et la recherche

@@frag dart lib/ui/catalogue_ecran.dart|Expanded(|  }\n}@@

L'écran enchaîne les cas : barre de progression, bandeau d'erreur avec « Réessayer », chargement initial, message vide, puis liste. `RefreshIndicator` permet de tirer vers le bas pour recharger. Le champ de recherche appelle `charger(recherche: texte)` à la validation : la requête part avec le paramètre `titre`, l'API ignore les accents, et le message vide distingue « catalogue vide » de « aucun résultat ».

## La fiche

La fiche reçoit l'ISBN, éventuellement un livre déjà connu, et les trois états. Elle affiche le titre, l'auteur, l'année, le genre, la disponibilité, les règles de prêt et le bouton d'action. Le bouton est désactivé si le livre est indisponible, si un envoi est en cours ou si l'emprunt vient d'être enregistré. Un `SnackBar` confirme l'opération ; un bandeau affiche l'erreur sinon.

@@frag dart lib/ui/detail_ecran.dart|FilledButton.icon|if (_erreur != null)@@

## Construire pour le web

@@cmd ch06/02-build@@

Le build release compile Dart en JavaScript, réduit les icônes à 3 452 octets et produit `build/web` (41 Mo, dont un `main.dart.js` de 2 683 778 octets). Les deux `--dart-define` figent l'adresse de l'API et l'activation de la sémantique. Le build est un artefact : il ne contient ni code source Dart lisible ni secret.

@@cmd ch06/03-captures@@

Le script démarre l'API, sert `build/web` sur 8094, puis Playwright remet l'API à zéro et visite trois scénarios. Le texte affiché est lu dans le DOM réel ; la capture suivante montre le catalogue servi.

@@img code/bibliotheque-flutter/sorties/ch06/03-catalogue.png|Le catalogue servi par le build web : disponibilité réelle et badge de notifications.@@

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

@@fig emprunt|Un clic, quatre maillons, deux issues : le succès rafraîchit, le conflit explique.@@

## Le geste dans la fiche

@@frag dart lib/ui/detail_ecran.dart|Future<void> _emprunter|@override@@

La méthode capture le `ScaffoldMessenger` avant l'attente, désactive le bouton avec `_envoi`, puis appelle `EmpruntsEtat.emprunter`. En cas de succès, elle passe `_emprunte` à vrai et remplace le livre par une copie indisponible : la pastille et le bouton changent sans attendre le rechargement. Elle affiche l'identifiant et l'échéance, puis recharge le catalogue et les alertes en tâche de fond. En cas d'erreur, elle affiche le message et recharge le catalogue.

## L'état et l'API

@@frag dart lib/etat/emprunts_etat.dart|Future<Emprunt> emprunter|Future<void> rendre@@

`emprunter` appelle le client puis `charger()` : la liste des prêts et les pénalités sont rechargées depuis le serveur. `rendre` suit le même schéma. L'état ne décide pas si l'emprunt est permis : il transmet, et laisse le serveur appliquer les règles (livre disponible, trois prêts maximum).

@@cmd ch07/02-api@@

L'API renvoie 201 avec l'emprunt n°5, échéance au 31 décembre 2026 (21 jours après le 10 décembre). Le rejeu renvoie 409 avec le `detail` attendu. Le retour renvoie 200 et clôt le prêt. Le script remet l'état à zéro à la fin.

## Le test du parcours

@@cmd ch07/01-tests@@

Le test ouvre la fiche des Misérables, appuie sur « Emprunter », attend la fin des futures et vérifie trois choses : le bouton affiche « Emprunt enregistré », la pastille affiche « Déjà emprunté », et le `SnackBar` contient « Emprunt n°99 ». Il vérifie aussi que le `FauxClient` a reçu le bon titre. C'est un test de **comportement**, pas d'implémentation : il ne regarde ni l'URL ni le nombre d'appels internes.

## La preuve à l'écran

@@cmd ch07/03-capture@@

@@img code/bibliotheque-flutter/sorties/ch07/03-emprunt.png|Le Petit Prince emprunté : confirmation, échéance au 31 décembre 2026, pastille mise à jour.@@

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

@@frag dart lib/etat/emprunts_etat.dart|class EmpruntsEtat|Future<void> charger@@

`enRetard` filtre les prêts en cours dont le retard est positif, et `joursDeRetard` délègue au domaine.

@@frag dart lib/etat/emprunts_etat.dart|Future<void> charger|Future<Emprunt> emprunter@@

`charger` lance deux requêtes en parallèle avec `Future.wait` : la liste des prêts et le montant des pénalités. `horloge` est injectable : les tests fixent le 10 décembre 2026, la production utilise `DateTime.now`.

L'écran affiche une carte de pénalités, puis une carte par prêt. Une étiquette indique « 9 jours de retard », « En cours » ou « Rendu le … ». Le bouton « Rendre » n'apparaît que pour un prêt en cours. Après le retour, `alertes.charger(silencieux: true)` met le badge à jour sans clignotement.

## Les notifications

@@frag dart lib/etat/alertes_etat.dart|class AlertesEtat|Future<void> charger@@

`AlertesEtat` expose le nombre d'alertes et le nombre de retards.

@@frag dart lib/etat/alertes_etat.dart|Future<void> charger|  @override@@

`charger` peut être **silencieux** : dans ce cas, il ne passe pas par l'état « chargement » et ne fait pas clignoter l'écran. La version de requête joue le même rôle que dans le catalogue : une réponse ancienne n'écrase pas une plus récente. `demarrerVeille` annule une minuterie précédente puis installe `Timer.periodic` ; `dispose` l'annule définitivement.

@@fig veille|La veille interroge l'API à intervalle fixe ; `dispose()` coupe le battement.@@

L'écran Notifications traduit le niveau en icône et en couleur par un `switch` sur l'enum : triangle rouge pour un retard, horloge pour une échéance proche, information pour le reste. Le sous-titre affiche le libellé et la date courte.

## Les tests et les preuves

@@cmd ch08/01-tests@@

Les quatre tests couvrent l'affichage des prêts et pénalités, le retour avec mise à jour du montant et du badge, l'affichage des trois notifications, et la veille. Le test de veille active la minuterie, avance l'horloge de 30 secondes avec `tester.pump(Duration(seconds: 30))`, puis vérifie que le client a été rappelé. Il remplace ensuite l'application par un `SizedBox` pour libérer la minuterie.

@@cmd ch08/02-veille@@

@@cmd ch08/03-captures@@

La sortie ci-dessus montre les prêts, les pénalités et le retour ; la capture suivante montre les niveaux de notification. Le badge passe de 3 à 2 après le retour des Misérables, car l'alerte d'échéance disparaît.


@@img code/bibliotheque-flutter/sorties/ch08/04-alertes.png|Les notifications par niveau : retard, échéance proche, information.@@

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

@@cmd ch09/01-format@@

`dart format --output=none --set-exit-if-changed` ne modifie rien : il **vérifie**. Trente-quatre fichiers, zéro changement, code de sortie 0. En intégration continue, la même commande échoue si un fichier n'est pas formaté. Ce n'est pas de la cosmétique : un diff de formatage masque les vrais changements dans une revue.

## Tester

@@cmd ch09/02-tests@@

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

@@cmd ch09/03-couverture@@

La couverture compte les **lignes** exécutées, pas les branches ni les assertions. 584 lignes sur 659, soit 88,6 %, dans 20 fichiers. Les fichiers les moins couverts sont instructifs : `config.dart` (0 %) ne contient que des constantes évaluées par le compilateur ; `client_bibliotheque.dart` (33 %) est une interface et deux exceptions dont seuls les constructeurs sont touchés ; `api_bibliotheque.dart` (77,3 %) laisse de côté des branches d'erreur secondaires ; les écrans tournent autour de 85 %, car les états vides et les erreurs réseau ne sont pas tous reproduits.

@@fig qualite|Cinq preuves, un seul verdict : la campagne doit sortir avec le code 0.@@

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

@@cmd ch10/01-porte@@

Les cinq preuves sont vertes : analyse sans problème, 47 tests, 584/659 lignes (88,6 %), puis le build du chapitre suivant. En campagne, `executer.py` s'arrête au premier code non nul : la porte n'est pas une liste de suggestions. Le détail des fichiers les moins couverts est celui du chapitre 8 ; il est affiché ici pour que la livraison embarque ses propres chiffres.

## Le build de livraison

@@cmd ch10/02-livraison@@

Le build release produit 41 Mo de fichiers, dont un `main.dart.js` de 2 683 778 octets. La taille inclut le moteur Flutter web, les polices et les ressources ; elle n'est pas comparable à une application JavaScript minimale. Les icônes Material sont réduites de 99,8 % par tree-shaking. Le build ne dépend ni de Dart ni de Flutter à l'exécution : un simple serveur statique suffit.

## Le service et la vérification

@@cmd ch10/03-service@@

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

@@cmd ch10/04-nettoyage@@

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

@@cmd ch11/01-services@@

L'API répond `UP` et sa base est bien Oracle ; Keycloak répond 200 sur le realm `bibliotheque` ; les deux conteneurs sont `healthy`. Ces vérifications ne prouvent pas encore les droits : elles prouvent que l'établi est debout.

## Le jeton, et la règle de l'émetteur

Le client public `bibliotheque-api` accepte le flux « mot de passe » : l'application envoie l'identifiant et le mot de passe d'atelier, reçoit un jeton d'accès de cinq minutes. Ce flux est commode pour un atelier ; en production, on préfère le flux avec redirection et PKCE, qui ne fait jamais transiter le mot de passe par l'application.

L'adaptateur est petit : il met le jeton en cache et le renouvelle trente secondes avant l'expiration.

@@file dart lib/donnees/auth_keycloak.dart@@

Le client HTTP ajoute ce jeton à chaque requête, et seulement s'il existe : en mode démonstration, `Config.authentification` est faux et aucun en-tête n'est ajouté.

@@frag dart lib/donnees/api_bibliotheque.dart|Future<Map<String, String>> _entetes|Future<dynamic> _obtenir@@

Dans `main.dart`, l'adaptateur n'est construit que si `KEYCLOAK_URL` est fourni à la compilation ; sa méthode `jeton` est passée au client.

@@frag dart lib/main.dart|final auth = Config.authentification|runApp(@@

Les paramètres viennent tous de `--dart-define` : `API_BASE_URL`, `KEYCLOAK_URL`, `KEYCLOAK_REALM`, `KEYCLOAK_CLIENT`, `KEYCLOAK_USER`, `KEYCLOAK_PASSWORD` et `ID_MEMBRE`. Aucun fichier de configuration n'est lu à l'exécution : le binaire sait à qui il parle.

@@cmd ch11/02-jeton@@

Le jeton fait 1 027 caractères, il porte le rôle `ADHERENT` et il est signé pour l'émetteur `http://localhost:8180/realms/bibliotheque`. La même API répond 200 avec ce jeton et **401** avec un jeton demandé à `127.0.0.1:8180`. La signature est valable dans les deux cas : c'est la revendication `iss` qui change. Spring compare l'émetteur du jeton à `spring.security.oauth2.resourceserver.jwt.issuer-uri`.

Cette différence n'est pas théorique : le premier build Android visait `127.0.0.1`. Keycloak a émis un jeton pour cet hôte, l'API l'a refusé, et l'écran a affiché le message du serveur.

@@img code/bibliotheque-flutter/sorties/ch11/05-erreur-401.png|Le premier build Android visait 127.0.0.1 : Keycloak émet un jeton d'un autre émetteur, l'API répond 401 et le bandeau affiche le message.@@

<div class="box piege" markdown="1">
Piège : l'émetteur fait partie du contrat

Un JWT n'est pas « valide » dans l'absolu : il est valide **pour un serveur**, qui attend un émetteur précis. Deux adresses qui désignent la même machine (`localhost` et `127.0.0.1`) produisent deux émetteurs différents. La correction tient en un `--dart-define` : l'application demande son jeton à l'adresse que l'API déclare vérifier.
</div>

## Les cinq écrans, sur l'émulateur

L'émulateur `demo36` est un appareil Android 16 (API 36) en x86_64, démarré à froid. `adb reverse` relie deux ports de l'appareil à ceux du poste : sans cela, le `127.0.0.1` de l'émulateur désigne l'émulateur lui-même, pas le PC.

@@cmd ch11/04-emulateur@@

`flutter devices` voit quatre cibles : l'émulateur, Windows déclaré, Chrome et Edge. Seul l'émulateur nous intéresse ici. Les deux redirections `tcp:8090` et `tcp:8180` sont la seule plomberie réseau ; elles existent en développement, jamais en production.

## Construire et installer

L'APK debug est construit avec les huit paramètres. Le script du chapitre a d'abord produit le build fautif, installé pour capturer le 401, puis le build corrigé ; l'installation de ce dernier a lieu à l'étape des captures.

@@cmd ch11/06-build@@

Un APK debug embarque toutes les architectures et les symboles de développement : sa taille n'annonce pas celle d'un APK release. Ici, `app-debug.apk` pèse 183 135 832 octets, soit environ 175 Mio. Le paquet s'installe par `adb install -r`, l'activité démarre par `am start`, et l'écran se capture par `adb exec-out screencap`.

## Cinq écrans, cinq preuves

@@cmd ch11/07-captures@@

Le catalogue vient de l'API Spring : cinq livres, et Germinal est marqué **Emprunté** parce que koffi l'a réellement emprunté dans Oracle. La pastille des alertes affiche 2, calculées par le serveur.

@@img code/bibliotheque-flutter/sorties/ch11/07-catalogue.png|Le catalogue de l'API Spring : cinq livres, Germinal emprunté, pastille de notifications à 2.@@

La fiche de Germinal reçoit `disponible: false` et remplace l'action par **Indisponible**. Celle de Candide, disponible, garde le bouton **Emprunter** : le même écran, le même contrat, deux états calculés côté serveur.

@@img code/bibliotheque-flutter/sorties/ch11/08-fiche-germinal.png|La fiche de Germinal : le serveur signale le prêt en cours, l'action Emprunter est remplacée par Indisponible.@@

@@img code/bibliotheque-flutter/sorties/ch11/09-fiche-candide.png|Candide, disponible : même écran, même contrat, action Emprunter active.@@

L'onglet Emprunts affiche 17 jours de retard, 8,50 € de pénalités et l'action Rendre. Les deux nombres viennent du serveur : date fixe, politique de retard et montant ne sont pas recalculés par l'application.

@@img code/bibliotheque-flutter/sorties/ch11/10-emprunts.png|Mes emprunts : 17 jours de retard et 8,50 € de pénalités calculés par le serveur, action Rendre.@@

Les notifications sont elles aussi calculées : un retard et l'état des prêts de Koffi Yao. L'application ne fait que les afficher et compter les niveaux.

@@img code/bibliotheque-flutter/sorties/ch11/11-alertes.png|Les notifications calculées : retard de Germinal et état des prêts de Koffi Yao.@@

## Les données derrière les écrans

La même requête, résumée par un script, montre ce que le serveur a réellement renvoyé avec le jeton de koffi. Aucun jeton n'est affiché : seule sa longueur l'est.

@@cmd ch11/03-donnees@@

Le catalogue protégé contient cinq livres, pas les douze de l'API de démonstration : les deux jeux de données sont différents. Le prêt de Germinal a commencé le 2 novembre et devait finir le 23 ; au 10 décembre, il est en retard de 17 jours. La pénalité de 8,50 € est donc `17 × 0,50 €`, calculée par le serveur. Les notifications reprennent ces faits, plus une information de bienvenue.

Les droits sont vérifiés côté serveur, pas dans l'application : un adhérent qui demande les emprunts d'un autre reçoit 403 ; le jeton de koffi ne donne accès qu'à `idMembre=2`. Les tests du tome 15 le prouvent, et le contrôle d'appartenance est dans le service.

## La porte côté serveur

Le chapitre ne se contente pas des captures : les tests Maven de l'API sécurisée sont rejoués. Ils incluent les tests de sécurité de l'API et un test Keycloak par Testcontainers.

@@cmd ch11/08-tests@@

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
