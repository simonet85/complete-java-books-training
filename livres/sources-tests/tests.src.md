% Tests avancés : prouver, mesurer, contractualiser
<style>
/* propre au tome Tests avancés : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.1pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.4pt; line-height: 1.25; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
table { break-inside: avoid; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Tests avancés<br>prouver, mesurer, contractualiser</div>
  <div class="s">JUnit 5, extensions, doubles, propriétés,<br>mutation, architecture et contrats Pact</div>
  <div class="rule"></div>
  <div class="m">Java 17 · Maven · JUnit 5 · jqwik · PIT · ArchUnit · Pact<br>Un service HTTP minuscule, sans cadre applicatif</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le vingtième de la série. Il reprend le cœur Java pur de la bibliothèque — livres, membres, emprunts, pénalités — et y ajoute un petit service HTTP pour parler contrats. Aucun cadre applicatif, aucune base de données : le sujet est le **test**, pas l'infrastructure.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box clair" markdown="1">
Des résultats exécutés, pas des captures d'écran

Toutes les sorties marquées **Résultat** viennent de `code/bibliotheque-tests` et ont été produites par `executer.py` sur la machine de l'auteur. Les tests, les rapports PIT et JaCoCo, les contrats Pact et les échecs volontaires ont réellement été lancés. Une sortie peut dépendre de la machine (version de la JVM, système) ; les dates, les ports et les graines aléatoires ont été fixés pour que la campagne soit reproductible.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17 et Maven, Git Bash sous Windows, Python 3. Le premier lancement télécharge les dépendances Maven (JUnit 5, jqwik, Mockito, ArchUnit, Pact, PIT, JaCoCo, Jackson) ; ensuite tout fonctionne hors ligne. Le service HTTP utilise uniquement le JDK (`com.sun.net.httpserver`) et le client `java.net.http`.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Prouver par l'exemple</p>
<p><span class="n">0</span>La pyramide et le banc d'essai</p>
<p><span class="n">1</span>JUnit 5 : cycle et assertions</p>
<p><span class="n">2</span>JUnit 5 : paramétrer et générer</p>
<p><span class="n">3</span>Extensions et fixtures</p>
<p><span class="n">4</span>Doubles de test</p>
<p class="tp-part">Prouver autrement</p>
<p><span class="n">5</span>Propriétés avec jqwik</p>
<p><span class="n">6</span>Mutation avec PIT</p>
<p><span class="n">7</span>Architecture avec ArchUnit</p>
<p class="tp-part">Prouver le contrat et la chaîne</p>
<p><span class="n">8</span>Contrats avec Pact</p>
<p><span class="n">9</span>Piloter la campagne</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices</p>
<p><span class="n">B</span>Aide-mémoire</p>
<p><span class="n">C</span>Sources</p>
</div>

# La pyramide et le banc d'essai {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer les niveaux de test et ce que chacun prouve ;
- reconnaître un test isolé, un test de propriété, un test d'architecture et un test de contrat ;
- lire un rapport Surefire sans se tromper sur le nombre de tests ;
- installer et exécuter l'atelier du livre.
</div>

## Pourquoi plusieurs sortes de tests

Un test unitaire vérifie une petite unité de code en isolation : une méthode, une classe, un calcul. Il est rapide, précis, et il échoue près de la cause. Un test d'intégration vérifie que plusieurs pièces fonctionnent ensemble : un service et son dépôt, un client et son serveur. Un test de contrat vérifie que deux applications se comprennent sans se connaître. Un test d'architecture vérifie une règle de dépendance entre paquets. Aucun de ces tests ne remplace les autres.

| Niveau | Ce qu'il prouve | Ce qu'il ne prouve pas | Exemple dans ce livre |
|---|---|---|---|
| Unitaire | un calcul, une règle locale | que les pièces s'assemblent | `EmpruntTest` |
| Propriété | une règle pour **tous** les cas d'un domaine | que le code est bien structuré | `CalendrierProprietesTest` |
| Mutation | que les tests détectent des défauts | que le besoin est compris | PIT sur `Calendrier` |
| Architecture | que les dépendances respectent un plan | que le comportement est correct | `ArchitectureTest` |
| Contrat | que client et serveur parlent le même langage | la performance du serveur | Pact sur `/livres/{isbn}` |

La pyramide classique place beaucoup de tests unitaires en bas, moins de tests d'intégration au milieu, et quelques tests de bout en bout en haut. Ce livre ajoute deux dimensions : les **propriétés** remplacent parfois des dizaines d'exemples, et les **contrats** remplacent des tests d'intégration fragiles par un document exécutable.

## Un test est une expérience

Un test suit presque toujours trois temps : préparer un état, exécuter une action, vérifier un résultat. Les tests de ce livre évitent les dépendances au hasard : les dates sont passées en paramètre, les politiques de retard sont injectées, les ports d'écoute sont choisis par le système. Un test doit pouvoir être relancé seul, dans n'importe quel ordre, sans laisser de trace.

Le projet compte **16 classes de production** et **25 fichiers de test**. Ce déséquilibre est normal : les fichiers de test contiennent des classes de démonstration, des extensions et des fournisseurs de contrat, pas seulement des tests.

@@cmd ch00/01-inventaire@@

## Le banc d'essai

Le projet est un module Maven unique. Les dépendances de test sont déclarées dans le `pom.xml` ; les versions sont regroupées pour être lisibles :

@@frag xml pom.xml|<properties>|</properties>@@

Le cœur de la bibliothèque est copié des tomes précédents : `Livre`, `Membre`, `Emprunt`, `Depot`, `ServiceEmprunt`, `Calendrier`, `Validateur`. Deux classes nouvelles servent au chapitre Pact : `ClientBibliotheque` et `ServeurBibliotheque`. Le service HTTP n'utilise aucun cadre : le JDK suffit.

La suite complète se lance en une commande. Le helper `rapport.py` lit les rapports XML de Surefire et résume les résultats :

@@cmd ch00/02-suite@@

Le paquet JAR se construit sans lancer les tests. Le nom et la taille du fichier sont affichés :

@@cmd ch00/03-paquet@@

<div class="box piege" markdown="1">
Une suite verte ne prouve pas que le code est juste

Une suite peut passer parce qu'elle ne vérifie presque rien. Elle peut aussi passer parce que les assertions sont trop faibles, parce qu'un test a été désactivé, ou parce que le code et le test partagent la même erreur. Les chapitres 5 à 8 attaquent précisément ce angle mort : propriétés, mutations, architecture et contrats. Le nombre de tests n'est pas une note de qualité ; c'est seulement le nombre d'expériences lancées.
</div>

<div class="box tp" markdown="1">
TP guidé : rejouer le banc

1. Depuis `livres/code/bibliotheque-tests`, lancez `python executer.py`. La campagne nettoie `target/`, joue les 29 scripts et écrit chaque sortie dans `sorties/`.
2. Ouvrez `sorties/ch00/02-suite.txt` : vous devez y lire `89 tests`, `87 réussis`, `2 ignorés`.
3. Depuis `livres/`, assemblez le texte avec `python sources-tests/assemble.py sources-tests/tests.src.md tests.md`.
4. Comparez un bloc **Résultat** du livre avec le fichier correspondant de `sorties/` : ils doivent être identiques.
</div>

<div class="box exo" markdown="1">
Exercices

★ Pourquoi un test unitaire ne peut-il pas prouver qu'un client et un serveur se comprennent ?

★★ Le projet a 16 classes de production et 89 tests. Expliquez pourquoi ce rapport n'a rien d'anormal.

★★★ Une suite de tests passe, mais un bogue subsiste. Citez trois techniques du livre qui peuvent le révéler, et dites ce que chacune observe.
</div>

<div class="box retenir" markdown="1">
À retenir

- Chaque niveau de test répond à une question différente ; aucun ne remplace les autres.
- Un test prépare, agit, vérifie ; il doit être isolé et reproductible.
- Le nombre de tests ne mesure pas la qualité des assertions.
- Le banc d'essai est un projet Maven unique, sans base ni cadre applicatif.
</div>

# JUnit 5 : cycle et assertions {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre le cycle de vie d'un test et le rôle de `@Nested` ;
- choisir entre `assertEquals`, `assertAll`, `assertThrows` et les assertions de temps ;
- distinguer un échec, une erreur et un test abandonné ;
- lire les messages réels de JUnit au lieu de les imaginer.
</div>

## Le cycle d'un test

JUnit 5 crée une instance de la classe de test pour chaque méthode de test. Les méthodes `@BeforeEach` et `@AfterEach` entourent chaque test ; `@BeforeAll` et `@AfterAll` entourent la classe et doivent être statiques. Les classes imbriquées `@Nested` partagent le cycle de leur classe extérieure et servent à regrouper des cas qui racontent la même histoire.

`EmpruntTest` sépare les invariants du record et le calcul du retard. Les constantes de dates sont fixes : lundi 7 décembre 2026, fin prévue le 28.

@@frag java src/test/java/bibliotheque/domaine/EmpruntTest.java|class Invariants|    @Nested@@

Le groupe du retard vérifie deux moments différents : un emprunt encore en cours se juge à la date du jour, un emprunt rendu fige le retard à la date de retour. Le record ne change pas : `rendu` renvoie une copie, l'original reste en cours.

@@frag java src/test/java/bibliotheque/domaine/EmpruntTest.java|class Retards|EOF@@

@@cmd ch01/01-emprunt@@

<div class="box clair" markdown="1">
Record et immuabilité

`Emprunt` est un record : ses composants sont privés et finaux, et le constructeur compact vérifie les invariants. `rendu(date)` ne modifie pas l'objet : il construit un nouveau record avec une date de retour. C'est ce qui permet au test `rendreNeModifiePasLOriginal` d'être vrai et de rester vrai même si on ajoute plus tard des champs.
</div>

## Assertions : le message compte

Une assertion ne sert pas seulement à échouer : elle doit dire **pourquoi**. `assertAll` exécute toutes les assertions d'un groupe et rassemble les échecs au lieu de s'arrêter au premier. C'est utile pour un objet qui a plusieurs propriétés indépendantes.

La classe de démonstration contient deux échecs volontaires : un groupe `assertAll` avec deux mauvaises valeurs, et un délai de 50 ms pour un travail de 200 ms.

@@frag java src/test/java/bibliotheque/demo/AssertionsDemo.java|class AssertionsDemo|EOF@@

@@cmd ch01/04-echecs-erreur@@

Le premier message dit simplement `execution timed out after 50 ms`. Le second montre les deux erreurs ensemble : le titre attendu et l'année attendue. C'est exactement le comportement recherché : un rapport qui pointe les deux problèmes en une seule exécution.

## Échec, erreur, test abandonné

Un **échec** est une assertion fausse : le code a répondu, mais pas la bonne chose. Une **erreur** est une exception inattendue : le code n'a pas répondu. Un test **abandonné** est une hypothèse non satisfaite (`assumeTrue`) ou un test désactivé (`@Disabled`). Les trois ont des causes différentes et ne se corrigent pas de la même façon.

`ConditionsTest` montre les trois cas : une hypothèse vraie, une hypothèse volontairement fausse qui abandonne le test, et un test désactivé qui ne s'exécute jamais.

@@frag java src/test/java/bibliotheque/demo/ConditionsTest.java|class ConditionsTest|EOF@@

@@cmd ch01/03-conditions@@

<div class="box piege" markdown="1">
`assertTimeoutPreemptively` n'est pas une baguette magique

`assertTimeoutPreemptively` exécute le code dans un autre thread et l'interrompt quand le délai expire. Le test échoue vite, mais le code interrompu peut laisser des ressources dans un état incohérent. Pour du code pur, préférez `assertTimeout`, qui mesure sans interrompre. Et ne fixez pas un délai trop court : un test qui échoue sur une machine chargée n'apprend rien sur le code.
</div>

<div class="box tp" markdown="1">
TP guidé : écrire un test qui parle

1. Ajoutez dans `EmpruntTest` un test qui vérifie qu'un emprunt rendu le jour même n'a aucun retard.
2. Donnez-lui un nom lisible et une assertion avec un message utile.
3. Lancez `mvnq clean test -Dtest=EmpruntTest` puis `python rapport.py` : le nouveau test doit apparaître.
4. Provoquez volontairement une erreur dans l'assertion et vérifiez que le message affiché suffit à comprendre le problème.
</div>

<div class="box exo" markdown="1">
Exercices

★ Quelle est la différence entre un échec et une erreur dans un rapport JUnit ?

★★ Pourquoi `assertAll` est-il préférable à une suite de `assertEquals` quand on vérifie plusieurs champs d'un objet ?

★★★ Un test utilise `assertTimeoutPreemptively(Duration.ofMillis(10), ...)` sur une machine d'intégration continue lente. Expliquez le risque et proposez une correction.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une instance de test par méthode ; `@BeforeEach` prépare, `@AfterEach` nettoie.
- `@Nested` raconte des groupes de cas ; les dates fixes rendent les tests reproductibles.
- `assertAll` rassemble les échecs ; un message d'assertion doit expliquer l'attendu.
- Échec, erreur et abandon sont trois états différents.
</div>

# JUnit 5 : paramétrer et générer {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- remplacer une copie de test par un test paramétré ;
- choisir la source de paramètres adaptée : CSV, méthode, énumération, valeurs nulles ;
- générer des tests dynamiques quand les cas n'existent qu'à l'exécution ;
- lire un rapport où un seul méthode produit vingt-trois tests.
</div>

## Une méthode, plusieurs cas

Un test paramétré est une méthode qui reçoit ses données d'une source. JUnit affiche chaque jeu de paramètres comme un test distinct, avec un nom construit à partir du modèle `name`. C'est la manière la plus simple de couvrir les bords sans recopier la méthode.

`CalendrierParametreTest` couvre le calcul de la date de retour avec cinq lignes CSV, les horaires avec une méthode qui rend un flux d'arguments, et les jours de la semaine avec `@EnumSource`. Le nom du test affiche les valeurs :

@@frag java src/test/java/bibliotheque/outils/CalendrierParametreTest.java|class CalendrierParametreTest|    @EnumSource(value = DayOfWeek.class, mode = EnumSource.Mode.EXCLUDE@@

Les deux `@EnumSource` séparent les jours ouvrés du week-end. Le premier exclut samedi et dimanche ; le second les inclut. Un `@RepeatedTest(3)` vérifie qu'un calcul stable le reste, et un `@TestFactory` construit quatre tests dynamiques à partir d'un flux de cas.

@@frag java src/test/java/bibliotheque/outils/CalendrierParametreTest.java|    @EnumSource(value = DayOfWeek.class, mode = EnumSource.Mode.EXCLUDE|    @TestFactory@@

@@frag java src/test/java/bibliotheque/outils/CalendrierParametreTest.java|    @TestFactory|EOF@@

@@cmd ch02/01-parametres@@

Le rapport compte **23 tests** pour une seule classe. Ce ne sont pas 23 méthodes : ce sont 23 exécutions, chacune avec son nom et son résultat. C'est ce qui rend un test paramétré lisible dans un rapport d'intégration continue.

## Les sources de paramètres

| Source | Annotation | Quand l'utiliser |
|---|---|---|
| Ligne CSV | `@CsvSource` | quelques tuples courts, lisibles dans le code |
| Fichier CSV | `@CsvFileSource` | beaucoup de cas, données séparées |
| Méthode | `@MethodSource` | objets complexes, flux calculé |
| Énumération | `@EnumSource` | toutes les valeurs, ou un sous-ensemble |
| Valeurs simples | `@ValueSource` | chaînes, entiers, doubles |
| Nul et vide | `@NullAndEmptySource` | bords des chaînes |
| Répétition | `@RepeatedTest` | stabilité, concurrence, hasard contrôlé |

`ValidateurParametreTest` combine `@CsvSource`, `@NullAndEmptySource` et `@ValueSource`. Il vérifie que la longueur du titre est bornée à 200 caractères et qu'un titre blanc est toujours refusé, y compris avec une tabulation ou un retour à la ligne.

@@frag java src/test/java/bibliotheque/validation/ValidateurParametreTest.java|class ValidateurParametreTest|EOF@@

@@cmd ch02/03-validateur-parametre@@

## Tests dynamiques

Un test dynamique est créé par du code, à l'exécution. `@TestFactory` rend un `Stream<DynamicTest>` ; chaque élément porte un nom et une action. C'est utile quand la liste des cas vient d'un fichier, d'une base ou d'un calcul, et qu'on ne veut pas écrire une annotation par cas.

Le fragment suivant construit quatre cas de retard à partir d'un record local `Cas`. Le nom du test contient les deux dates ; le rapport montre les quatre exécutions.

@@frag java src/test/java/bibliotheque/outils/CalendrierParametreTest.java|    @TestFactory|EOF@@

@@cmd ch02/02-dynamiques@@

<div class="box piege" markdown="1">
Un test paramétré peut cacher une logique

Si la source de paramètres calcule la valeur attendue avec le même code que la méthode testée, le test ne prouve rien : il compare une fonction à elle-même. Écrivez les valeurs attendues à la main, ou venez d'une source indépendante. De même, un `@CsvSource` de cinquante lignes illisibles vaut parfois moins qu'une méthode de test nommée et un jeu de données séparé.
</div>

<div class="box tp" markdown="1">
TP guidé : ajouter un cas de bord

1. Ajoutez dans `CalendrierParametreTest` un cas CSV où la date de retour tombe un dimanche avant décalage.
2. Vérifiez que le test porte un nom lisible dans `python rapport.py`.
3. Ajoutez un `@ValueSource(ints = {0, -1, -30})` pour vérifier qu'un nombre de jours négatif est refusé ou traité selon la règle que vous choisissez.
4. Rejouez le chapitre avec `python executer.py ch02`.
</div>

<div class="box exo" markdown="1">
Exercices

★ Combien de tests produit `CalendrierParametreTest` ? Détaillez le calcul par source.

★★ Pourquoi le nom `name = "{0} + {1} jours -> {2}"` est-il important dans un rapport de plusieurs centaines de tests ?

★★★ Vous devez tester un fichier de 10 000 lignes de cas. Choisissez entre `@CsvFileSource` et `@TestFactory`, et justifiez selon la mémoire, la lisibilité et le diagnostic.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un test paramétré est une méthode, plusieurs exécutions ; le nom doit identifier le cas.
- La source se choisit selon la forme des données, pas selon la mode.
- `@TestFactory` sert quand les cas n'existent qu'à l'exécution.
- Une valeur attendue calculée par le code testé rend le test circulaire.
</div>

# Extensions et fixtures {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre le modèle d'extension de JUnit 5 ;
- écrire une extension d'observation et une extension qui injecte un jeu de données ;
- choisir entre `@ExtendWith` et `@RegisterExtension` ;
- utiliser `@TempDir` et `@Timeout` sans laisser de trace.
</div>

## Le modèle d'extension

JUnit 5 ne se contente pas d'exécuter des méthodes : il publie des points d'extension. Une classe qui implémente `BeforeTestExecutionCallback`, `AfterTestExecutionCallback` ou `TestWatcher` peut observer le cycle d'un test sans le modifier. C'est ainsi que se branchent les rapports, les transactions, les conteneurs de test ou les jeux de données.

`JournalExtension` note trois moments : avant l'exécution, après l'exécution, et le résultat. Elle n'échoue jamais et ne change pas le test ; elle **observe**. Le journal est écrit sur la sortie standard, que `rapport.py` retrouve dans le XML de Surefire.

@@frag java src/test/java/bibliotheque/extension/JournalExtension.java|public class JournalExtension|EOF@@

`ExtensionTest` enregistre l'extension avec `@RegisterExtension` et déclare `@Timeout(2)` sur un test. Le second test vérifie que le service répond sans attendre.

@@frag java src/test/java/bibliotheque/extension/ExtensionTest.java|class ExtensionTest|EOF@@

@@cmd ch03/01-extension@@

L'ordre des lignes du journal est significatif : `avant`, puis `après`, puis `succès`. Une assertion qui échoue produirait `après` puis `échec` ; une exception avant l'exécution ne produirait pas `avant`.

@@cmd ch03/02-journal@@

## Injecter un jeu de données

Un `ParameterResolver` fournit une valeur à un paramètre de méthode de test. `JeuDeDonneesExtension` construit un `ServiceEmprunt` complet — trois livres, deux membres — et le rend aux tests qui déclarent un paramètre de type `ServiceEmprunt`. Le test ne crée plus ses données : il demande un monde préparé.

@@frag java src/test/java/bibliotheque/extension/JeuDeDonneesExtension.java|public class JeuDeDonneesExtension|EOF@@

<div class="box clair" markdown="1">
`@ExtendWith` ou `@RegisterExtension` ?

`@ExtendWith` déclare une extension dont JUnit crée l'instance : c'est la forme la plus simple, adaptée aux extensions sans état. `@RegisterExtension` donne une instance que le test contrôle : on peut la configurer, la partager entre tests (champ statique) ou l'interroger après coup. Pour une extension qui collecte des informations, `@RegisterExtension` est souvent plus utile.
</div>

## Fixtures : fichiers temporaires

`@TempDir` fournit un dossier unique par test ou par classe. JUnit le crée avant et le supprime après ; le test n'a pas à nettoyer. `FichierTest` écrit un petit catalogue CSV dans ce dossier, puis vérifie qu'un second test reçoit un dossier vide.

@@frag java src/test/java/bibliotheque/extension/FichierTest.java|class FichierTest|EOF@@

@@cmd ch03/03-tempdir@@

<div class="box piege" markdown="1">
Une extension ne doit pas devenir une dépendance cachée

Une extension statique garde son état entre les tests. Si elle accumule des données sans les remettre à zéro, l'ordre d'exécution devient significatif et le test n'est plus isolé. Une extension qui démarre un serveur doit le fermer dans `AfterAll` ou `AfterEach` ; un `@TempDir` mal utilisé (dossier statique partagé) peut faire passer un test qui dépend d'un fichier laissé par un autre. Le nettoyage fait partie du test.
</div>

<div class="box tp" markdown="1">
TP guidé : une extension qui compte

1. Écrivez une extension `CompteurExtension` qui incrémente un compteur dans `beforeTestExecution`.
2. Enregistrez-la avec `@RegisterExtension` dans une classe de deux tests.
3. Ajoutez une assertion dans `afterAll` qui vérifie que le compteur vaut 2.
4. Rejouez `mvnq clean test -Dtest=VotreClasse` et regardez ce que le rapport affiche si l'assertion échoue.
</div>

<div class="box exo" markdown="1">
Exercices

★ Quelle différence entre `@ExtendWith` et `@RegisterExtension` ?

★★ Pourquoi le journal affiche-t-il `après` avant `succès` ? Que se passerait-il si le test levait une exception ?

★★★ Un test écrit dans `@TempDir` un fichier volumineux et échoue avant de le supprimer. Le dossier est-il nettoyé ? Que faut-il vérifier dans la documentation de JUnit ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Une extension observe ou enrichit le cycle sans modifier le test.
- `ParameterResolver` injecte des objets préparés ; le test demande, il ne construit pas.
- `@TempDir` isole les fichiers ; le nettoyage est automatique, pas magique.
- Une extension avec état doit être remise à zéro ou arrêtée explicitement.
</div>

# Doubles de test {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer stub, espion, faux et mock ;
- remplacer une dépendance lente ou imprévisible par un double contrôlé ;
- vérifier un comportement avec Mockito sans tester l'implémentation ;
- reconnaître les tests qui deviennent fragiles à force de mocks.
</div>

## Pourquoi des doubles

Une politique de retard peut appeler un service externe, une horloge ou une base. Un test unitaire ne veut pas dépendre de ces éléments. Un **double** remplace la dépendance par un objet contrôlé. Le mot générique couvre plusieurs rôles :

| Double | Rôle | Exemple dans ce livre |
|---|---|---|
| Stub | rend une réponse fixe | `jours -> 2.0` |
| Espion | enregistre les appels | `PolitiqueEspion` |
| Faux | implémentation simplifiée mais réelle | map tarif par jour |
| Mock | objet dont on vérifie les interactions | `@Mock PolitiqueRetard` |

Un stub ne vérifie rien : il fournit une valeur. Un espion observe : il enregistre les arguments. Un faux calcule : il suit une règle simple. Un mock est un espion piloté par une bibliothèque, avec des vérifications intégrées.

## Stub, espion, faux sans bibliothèque

`PenalitesDoublesTest` montre les trois formes avec une interface fonctionnelle et des classes locales. Le stub est une lambda ; l'espion est une classe qui ajoute chaque jour de retard à une liste ; le faux suit un tarif par jour.

@@frag java src/test/java/bibliotheque/service/PenalitesDoublesTest.java|class PenalitesDoublesTest|EOF@@

@@cmd ch04/01-doubles@@

Le test de l'espion vérifie `List.of(0L, 4L)` : le premier emprunt est rendu à temps, le second a quatre jours de retard. C'est le **comportement** observé, pas l'implémentation interne de `ServiceEmprunt`.

## Mockito : vérifier les interactions

Mockito crée des mocks à partir d'une interface ou d'une classe. `@ExtendWith(MockitoExtension.class)` initialise les champs `@Mock` et injecte le mock dans `@InjectMocks`. `verify` vérifie qu'un appel a eu lieu ; `ArgumentCaptor` relit l'argument ; `times(2)` vérifie le nombre d'appels.

@@frag java src/test/java/bibliotheque/service/ServiceEmpruntMockitoTest.java|class ServiceEmpruntMockitoTest|EOF@@

@@cmd ch04/02-mockito@@

Le premier test ne stub rien : il vérifie que le service appelle la politique avec `4L`. Le second stub la valeur `2.0` et capture l'argument. Le troisième stub `anyLong()` et vérifie deux appels. Ces trois tests répondent à trois questions différentes : **quel argument**, **quel résultat**, **combien de fois**.

<div class="box piege" markdown="1">
Trop de mocks tue le test

Un test qui mocke chaque dépendance et vérifie chaque appel décrit l'implémentation actuelle, pas le besoin. Au moindre refactoring, il casse sans qu'aucun comportement n'ait changé. Préférez un faux ou un vrai objet quand c'est possible ; mockez les dépendances lentes, non déterministes ou externes. Et ne mockez jamais la classe que vous testez.
</div>

<div class="box tp" markdown="1">
TP guidé : un faux qui facture

1. Remplacez le stub de `unStubFixeLaPenalite` par un faux qui facture 0,50 € par jour de retard.
2. Vérifiez que la pénalité pour quatre jours vaut 2,00 €.
3. Ajoutez un espion qui vérifie que le service interroge la politique une seule fois par emprunt en cours.
4. Rejouez le chapitre avec `python executer.py ch04`.
</div>

<div class="box exo" markdown="1">
Exercices

★ Définissez stub, espion, faux et mock en une phrase chacun.

★★ Pourquoi `verify(politique, times(2)).penalite(anyLong())` est-il plus fragile qu'une assertion sur le montant total ?

★★★ Un test mocke `Depot` pour vérifier que `ServiceEmprunt` appelle `sauver`. Un refactoring remplace `Depot` par une liste. Le test casse, le comportement est identique. Comment auriez-vous écrit le test ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Un double remplace une dépendance ; le type de double dépend de la question posée.
- Stub, espion, faux et mock ne s'utilisent pas au hasard.
- Mockito vérifie les interactions, mais un test doit d'abord vérifier un comportement.
- Un mock de trop rend le test couplé à l'implémentation.
</div>

# Propriétés avec jqwik {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- passer d'exemples choisis à la main à une règle pour tous les cas ;
- écrire des générateurs et des contraintes avec jqwik ;
- comprendre le **shrinking** et lire un contre-exemple minimal ;
- fixer une graine pour rendre une campagne reproductible.
</div>

## De l'exemple à la propriété

Un test classique dit : « le 7 décembre 2026, 21 jours après, on rend le 28 décembre ». Une propriété dit : « pour toute date de début et toute durée positive, la date de retour n'est jamais un dimanche ». La première phrase vérifie un point ; la seconde décrit une règle. jqwik génère des centaines de cas, les exécute, et cherche un contre-exemple quand la règle est fausse.

| Approche | Ce qu'on écrit | Ce qu'on obtient |
|---|---|---|
| Exemple | une date, une durée, un résultat | un point vérifié |
| Propriété | une règle et des générateurs | beaucoup de points, un contre-exemple réduit |
| Test paramétré | une liste de cas | les cas choisis, rien de plus |

`CalendrierProprietesTest` contient cinq propriétés : jamais un dimanche, écart de zéro ou un jour, retard jamais négatif, retard nul avant ou à la date, horaire non vide.

@@frag java src/test/java/bibliotheque/outils/CalendrierProprietesTest.java|class CalendrierProprietesTest|EOF@@

@@cmd ch05/01-proprietes-calendrier@@

## Générateurs et contraintes

`@ForAll` déclare un paramètre généré. Les contraintes `@DateRange`, `@IntRange` et `@LongRange` limitent le domaine. Un `@Provide` rend un générateur nommé, réutilisable : `titresValides` produit des chaînes alphabétiques de 1 à 200 caractères ; `blancs` produit les chaînes vides ou blanches.

`ValidateurProprietesTest` vérifie trois propriétés : un titre alphabétique court est accepté, un titre trop long est toujours refusé, un titre blanc est toujours refusé.

@@frag java src/test/java/bibliotheque/validation/ValidateurProprietesTest.java|class ValidateurProprietesTest|EOF@@

@@cmd ch05/02-proprietes-validation@@

Les propriétés de service vont plus loin : elles créent un service complet et vérifient des invariants métier. Un livre rendu est toujours disponible ; la limite de trois emprunts est respectée ; les pénalités ne sont jamais négatives.

@@frag java src/test/java/bibliotheque/service/ServiceProprietesTest.java|class ServiceProprietesTest|EOF@@

@@cmd ch05/03-proprietes-service@@

## Shrinking et contre-exemple

Quand une propriété échoue, jqwik ne se contente pas du premier cas trouvé : il **réduit** le contre-exemple pour le rendre lisible. La propriété suivante est volontairement fausse : elle affirme que la date de retour ne bouge jamais, alors que le calendrier décale un dimanche au lundi.

@@frag java src/test/java/bibliotheque/demo/ProprieteFausse.java|class ProprieteFausse|EOF@@

La graine est fixée par `@Property(seed = "20260101")` pour que la campagne du livre produise toujours le même contre-exemple. Sans graine fixe, jqwik en choisit une nouvelle à chaque exécution : le test échoue toujours, mais le cas minimal peut changer.

@@cmd ch05/04-contre-exemple-erreur@@

Le contre-exemple dit : début `2026-01-01`, 3 jours. La date attendue est `2026-01-04`, la date réelle `2026-01-05` : le 4 janvier 2026 est un dimanche, donc la bibliothèque rend le lundi. La propriété était fausse, et le message le prouve en une ligne.

<div class="box piege" markdown="1">
Une propriété peut être vide de sens

`assertTrue(true)` est une propriété vraie pour tous les cas et ne prouve rien. Une propriété qui ne s'exécute jamais, parce qu'une hypothèse filtre tout, ne prouve rien non plus. Vérifiez le nombre de cas générés et le domaine des générateurs. Une graine fixe rend la campagne reproductible, elle ne rend pas la propriété vraie.
</div>

<div class="box clair" markdown="1">
Où est la base de jqwik ?

jqwik enregistre les échecs dans une base pour les rejouer en premier. Le projet la place dans `target/jqwik-database` avec `jqwik.database = target/jqwik-database` dans `src/test/resources/junit-platform.properties`. Ainsi, `mvnw clean` efface aussi l'historique et une campagne repart d'un état propre.
</div>

<div class="box tp" markdown="1">
TP guidé : une propriété de plus

1. Ajoutez une propriété qui vérifie que `Calendrier.horaires` ne renvoie jamais `null`.
2. Ajoutez une contrainte `@IntRange(min = 201, max = 500)` sur une propriété de validation et vérifiez qu'elle échoue toujours.
3. Provoquez volontairement une propriété fausse et observez le contre-exemple réduit.
4. Rejouez le chapitre avec `python executer.py ch05`.
</div>

<div class="box exo" markdown="1">
Exercices

★ Quelle différence entre un test paramétré et une propriété ?

★★ Expliquez le shrinking avec l'exemple `début=2026-01-01, jours=3`.

★★★ Une propriété de service échoue seulement quand deux dates générées sont égales. Comment exprimer cette hypothèse sans vider le test de son sens ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Une propriété décrit une règle pour tout un domaine ; jqwik génère les cas.
- Les contraintes et les générateurs nommés rendent le domaine lisible.
- Le shrinking réduit un contre-exemple à une forme minimale.
- Une graine fixe rend la campagne reproductible ; elle ne prouve rien à elle seule.
</div>

# Mutation avec PIT {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer la couverture de code de la capacité à détecter un défaut ;
- lire un rapport PIT : mutations générées, tuées, survivantes, non couvertes ;
- comparer une suite faible et une suite complète sur la même classe ;
- interpréter la couverture JaCoCo sans la confondre avec un score de qualité.
</div>

## Couvrir n'est pas tuer

La couverture mesure les lignes exécutées par les tests. Elle ne dit pas si un test **vérifie** le résultat. Une ligne peut être exécutée sans qu'aucune assertion ne regarde sa valeur. PIT prend le problème par l'autre bout : il modifie le bytecode — remplacer un `+` par un `-`, une comparaison par son inverse, une valeur de retour par zéro — puis relance les tests. Si la suite échoue, la mutation est **tuée** : les tests ont détecté le défaut. Si elle passe, la mutation **survit** : les tests n'ont rien vu.

| Terme | Sens |
|---|---|
| Mutation | une modification artificielle du bytecode |
| Mutant tué | un test a échoué à cause de la mutation |
| Mutant survivant | les tests passent malgré la mutation |
| Non couvert | aucun test n'exécute la ligne mutée |
| Score de mutation | tués / total des mutations |
| Force des tests | tués / (tués + survivants), hors mutations non couvertes |

`Calendrier` est une petite classe, mais elle contient trois règles : le décalage du dimanche, le retard positif, et les horaires. La suite faible ne teste que deux cas normaux ; la suite complète couvre aussi le dimanche et les horaires.

@@frag java src/test/java/bibliotheque/outils/CalendrierFaible.java|class CalendrierFaible|EOF@@

@@frag java src/test/java/bibliotheque/outils/CalendrierTest.java|class CalendrierTest|EOF@@

## La suite faible

PIT cible la classe `Calendrier` et n'exécute que `CalendrierFaible`. Le helper `resume_pit.py` lit `target/pit-reports/mutations.xml`.

@@cmd ch06/01-pit-faible@@

Quatre mutations sont générées. Trois sont tuées : les tests vérifient la date de retour normale et le retard positif. Une mutation n'est pas couverte : remplacer le retour de `horaires` par une chaîne vide. Aucun test faible n'appelle `horaires`, donc PIT ne peut pas la tuer. Le score de mutation est de 75 %, mais la force des tests est de 100 % : parmi les mutations **couvertes**, toutes sont tuées. C'est une nuance importante : la force ne compte pas les lignes que la suite ignore.

## La suite complète

La même classe, la même commande, mais `CalendrierTest` comme suite de tests :

@@cmd ch06/02-pit-complet@@

Les quatre mutations sont tuées. La différence ne vient pas du nombre de tests en soi : elle vient de la **couverture des règles**. La suite complète appelle `horaires`, vérifie le dimanche, et tue la mutation qui transforme le retour en chaîne vide.

## Couverture JaCoCo

JaCoCo mesure les lignes et les branches exécutées. Le profil `jacoco` attache l'agent à Surefire, puis `jacoco:report` écrit un CSV dans `target/site/jacoco`. `resume_jacoco.py` lit ce fichier.

@@cmd ch06/03-jacoco-faible@@

@@cmd ch06/04-jacoco-complet@@

La suite faible couvre 3 lignes sur 7 et 1 branche sur 5. La suite complète couvre 7 lignes sur 7 et 5 branches sur 5. PIT affichait 3/8 puis 7/8 : les compteurs ne sont pas identiques, car PIT instrumente des blocs et ne compte que la classe mutée. Les deux outils racontent la même histoire : la suite faible laisse une règle entière dans l'ombre.

<div class="box clair" markdown="1">
Pourquoi PIT et JaCoCo ne donnent pas le même pourcentage

JaCoCo compte les lignes source et les branches du bytecode ; PIT compte les lignes couvertes par ses propres sondes, pour les classes qu'il mute. Un `switch` expression, une lambda ou une classe synthétique peuvent être découpés différemment. Ne comparez pas deux pourcentages d'outils différents comme s'ils mesuraient la même chose : comparez **une même suite** avant et après, avec le même outil.
</div>

<div class="box piege" markdown="1">
100 % de mutation est un idéal, pas une obligation

Certains mutants sont **équivalents** : la modification ne change pas le comportement observable, aucun test ne peut les tuer. D'autres mutations portent sur du code défensif impossible à atteindre. Courir après 100 % peut conduire à écrire des tests artificiels. Le bon usage de PIT est de trouver les **survivants intéressants** : une règle métier que personne ne vérifie. Et PIT coûte du temps : lancez-le sur les classes sensibles, pas sur tout le projet à chaque commit.
</div>

<div class="box tp" markdown="1">
TP guidé : tuer un survivant

1. Ajoutez à `CalendrierFaible` un test qui vérifie `horaires(SATURDAY)`.
2. Relancez `python executer.py ch06` et comparez `01-pit-faible.txt` avec la version du livre.
3. Le mutant non couvert doit devenir tué ; le score doit monter.
4. Ajoutez ensuite un test qui vérifie le décalage du dimanche et observez le nombre de mutations restantes.
</div>

<div class="box exo" markdown="1">
Exercices

★ Quelle différence entre couverture de lignes et score de mutation ?

★★ Pourquoi la force des tests de la suite faible vaut-elle 100 % alors que le score de mutation vaut 75 % ?

★★★ Un mutant survit sur une ligne qui vérifie `jours >= 0`. Proposez deux explications possibles et le test qui permettrait de trancher.
</div>

<div class="box retenir" markdown="1">
À retenir

- La couverture dit ce qui est exécuté ; la mutation dit ce qui est vérifié.
- Un mutant non couvert révèle une règle que la suite ignore.
- La force des tests exclut les mutants non couverts ; le score ne les exclut pas.
- PIT et JaCoCo ne comptent pas de la même façon : comparez à outil constant.
</div>

# Architecture avec ArchUnit {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- transformer un plan d'architecture en règles exécutables ;
- vérifier les dépendances entre paquets, couches et adaptateurs ;
- lire une violation ArchUnit et localiser la classe fautive ;
- éviter les règles trop larges qui bloquent un refactoring légitime.
</div>

## L'architecture comme test

Une architecture se perd par petites touches : une classe du domaine importe un cadre de persistance, un service appelle directement Jackson, un paquet en importe un autre dans les deux sens. ArchUnit lit le bytecode compilé et vérifie des règles de dépendance. Une règle qui échoue est un test qui échoue : elle s'exécute à chaque `mvn test`, pas dans une revue annuelle.

Le plan de la bibliothèque est simple :

| Paquet | Rôle | Dépendances autorisées |
|---|---|---|
| `domaine` | livres, membres, emprunts | Java, validation, outils |
| `depot` | stockage en mémoire | Java, domaine |
| `outils` | calendrier | Java seulement |
| `validation` | annotations et validateur | Java, validation |
| `service` | règles métier | domaine, depot, outils, validation |
| `contrat` | client et serveur HTTP | Java, JDK HTTP, Jackson |

`ArchitectureTest` traduit ce plan en neuf règles. Les règles `classes()` vérifient ce que les classes **peuvent** importer ; les règles `noClasses()` vérifient ce qu'elles **ne doivent pas** importer.

@@frag java src/test/java/bibliotheque/architecture/ArchitectureTest.java|@AnalyzeClasses(packages = "bibliotheque"|EOF@@

@@cmd ch07/01-archunit@@

Neuf règles, neuf tests. La dernière, `pasDeCycleEntrePaquets`, utilise `SlicesRuleDefinition` : elle découpe les paquets de premier niveau et vérifie qu'aucun cycle n'existe entre eux. Un cycle signifie qu'on ne peut plus comprendre ni remplacer un paquet sans l'autre.

## Une violation réelle

Une règle fausse produit une violation réelle. `ArchitectureDemo` interdit à `..outils..` de dépendre de `java.time`. Or `Calendrier` utilise `LocalDate`, `DayOfWeek` et `ChronoUnit`. La règle est volontairement trop stricte : elle montre à quoi ressemble un échec.

@@frag java src/test/java/bibliotheque/demo/ArchitectureDemo.java|@AnalyzeClasses(packages = "bibliotheque"|EOF@@

@@cmd ch07/02-violation-erreur@@

ArchUnit annonce **16 violations**, puis liste les méthodes et champs responsables avec le fichier et la ligne. La première violation pointe `Calendrier.java:15` et l'appel `getDayOfWeek()`. Les suivantes concernent les paramètres, les types de retour et les initialisations statiques du `switch`. Le message est long, mais il est précis : on sait quoi corriger.

<div class="box piege" markdown="1">
Une règle d'architecture n'est pas une opinion

Une règle trop large interdit un usage légitime ; une règle trop étroite ne détecte rien. `lesOutilsSontAutonomes` autorise `java..` et interdit le reste : c'est volontaire, car les outils n'ont pas besoin du domaine. En revanche, une règle qui interdit `java.time` dans les outils est absurde pour un calendrier. Écrivez les règles à partir du **plan**, pas à partir d'une intuition. Et vérifiez qu'une règle échoue vraiment quand on viole le plan : une règle qui passe toujours ne protège rien.
</div>

<div class="box tp" markdown="1">
TP guidé : une règle pour les exceptions

1. Ajoutez une règle qui interdit aux classes de `..domaine..` de dépendre de `..service..`.
2. Vérifiez qu'elle passe sur le code actuel.
3. Créez temporairement un import interdit dans `Livre` et vérifiez que la règle échoue.
4. Retirez l'import, relancez, et comparez le message avec celui de `ArchitectureDemo`.
</div>

<div class="box exo" markdown="1">
Exercices

★ Pourquoi ArchUnit lit-il le bytecode plutôt que le texte des fichiers `.java` ?

★★ Un cycle entre `service` et `contrat` est détecté. Décrivez deux façons de le casser.

★★★ La règle `jacksonNeFuitPasHorsDuContrat` passe. Un développeur ajoute `ObjectMapper` dans `service` et le test échoue. Expliquez pourquoi c'est une bonne nouvelle, et comment corriger sans affaiblir la règle.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une règle d'architecture est un test exécutable sur le bytecode.
- Le plan se traduit en dépendances autorisées, paquet par paquet.
- Une violation indique la classe, la méthode et la ligne.
- Une règle doit être assez précise pour échouer sur une vraie violation, assez large pour permettre un refactoring légitime.
</div>

# Contrats avec Pact {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre un contrat piloté par le consommateur ;
- écrire un test consommateur qui produit un contrat JSON ;
- vérifier un fournisseur réel contre ce contrat ;
- lire un échec de contrat et distinguer consommateur, fournisseur et état.
</div>

## Deux applications, un contrat

Un test d'intégration classique démarre le client et le serveur ensemble. Un contrat renverse la démarche : le consommateur décrit ce qu'il attend, le fournisseur vérifie qu'il sait le produire. Le contrat est un fichier JSON, versionné, que les deux camps peuvent lire. Pact est l'outil qui organise cette conversation.

| Rôle | Qui | Ce qu'il fait |
|---|---|---|
| Consommateur | `ClientBibliotheque` | décrit les requêtes et les réponses attendues |
| Fournisseur | `ServeurBibliotheque` | vérifie qu'il répond conformément au contrat |
| État | `@State` | prépare le monde avant une interaction |
| Broker | serveur central | stocke et distribue les contrats (non utilisé ici) |

Le service HTTP est minuscule : `GET /livres/{isbn}` rend un livre en JSON ou un 404. Le client normalise l'URL, encode l'ISBN, et rend un `Optional<LivreVu>`.

@@frag java src/main/java/bibliotheque/contrat/ClientBibliotheque.java|public class ClientBibliotheque|EOF@@

Le serveur utilise `HttpServer` du JDK. Le catalogue standard contient Germinal, Candide et Nana ; Nana est indisponible. Le port `0` demande au système un port libre, ce qui évite les collisions.

@@frag java src/main/java/bibliotheque/contrat/ServeurBibliotheque.java|public static Map<String, LivreVu> catalogueStandard|    public void demarrer@@

## Le consommateur décrit le contrat

`ClientBibliothequePact` utilise l'extension `PactConsumerTestExt`. La méthode annotée `@Pact` construit deux interactions : une demande du livre 111 qui doit rendre 200 avec le corps complet, et une demande du livre 999 qui doit rendre 404. Le test appelle le client contre un serveur simulé par Pact.

@@frag java src/test/java/bibliotheque/contrat/ClientBibliothequePact.java|@ExtendWith(PactConsumerTestExt.class)|    @Test@@

@@frag java src/test/java/bibliotheque/contrat/ClientBibliothequePact.java|    @Test|EOF@@

@@cmd ch08/01-consommateur@@

Le test consommateur écrit `target/pacts/bibliotheque-client-bibliotheque-api.json`, puis la campagne le copie dans `pacts/`. Le helper `resume_pact.py` résume les interactions sans ouvrir le JSON à la main.

Le contrat publié contient les deux interactions, leurs états et la version de spécification. En voici le début :

@@frag json pacts/bibliotheque-client-bibliotheque-api.json|"interactions"|        "headers"@@

## Le fournisseur vérifie le contrat

`ServeurBibliothequePact` démarre le vrai serveur sur un port libre, puis laisse Pact vérifier chaque interaction. Les méthodes `@State` préparent le monde : ici, le catalogue standard contient déjà Germinal et ne contient pas 999, donc les états sont des no-op explicites.

@@frag java src/test/java/bibliotheque/contrat/ServeurBibliothequePact.java|class ServeurBibliothequePact|EOF@@

@@cmd ch08/02-fournisseur@@

Le rapport affiche deux tests, un par interaction, et le journal indique le port libre. Le fournisseur réel répond correctement aux deux requêtes.

## Un fournisseur incomplet

`ServeurIncompletPact` est un fournisseur volontairement fautif : il omet le champ `auteur` dans la réponse 200. La vérification du contrat doit échouer.

@@cmd ch08/03-fournisseur-incomplet-erreur@@

Pact dit précisément : `body: $ Actual map is missing the following keys: auteur`, puis affiche le corps attendu. La première interaction échoue, la seconde (404) passe : le contrat ne vérifie que ce qu'il décrit. C'est exactement le comportement attendu d'un contrat : il ne prouve pas que le serveur est complet, il prouve qu'il respecte **les interactions décrites**.

<div class="box clair" markdown="1">
Pourquoi un fichier et pas un broker ?

Un broker Pact stocke les contrats, gère les versions et déclenche les vérifications. Pour un livre d'initiation, un dossier `pacts/` versionné suffit : le consommateur écrit le contrat, la campagne le copie, le fournisseur le lit avec `@PactFolder`. La chaîne reste visible et reproductible. En équipe, le broker apporte la traçabilité et l'ordre des versions ; il ne change pas la nature du contrat.
</div>

<div class="box piege" markdown="1">
Un contrat n'est pas un test d'intégration complet

Le test consommateur utilise un serveur simulé : il prouve que le client envoie la bonne requête et lit la bonne réponse, pas que le vrai serveur fonctionne. Le test fournisseur prouve que le serveur respecte le contrat, pas que le client l'utilise correctement. Les deux sont nécessaires. Un contrat qui décrit un champ que personne n'utilise est du bruit ; un contrat qui omet un champ utilisé par le client laisse passer une régression.
</div>

<div class="box tp" markdown="1">
TP guidé : un troisième interaction

1. Ajoutez au consommateur une interaction pour le livre 222 (Candide, disponible).
2. Régénérez le contrat et vérifiez que `resume_pact.py` affiche trois interactions.
3. Le fournisseur doit passer sans modification.
4. Ajoutez un champ `genre` au contrat et vérifiez que le fournisseur échoue : c'est une évolution de contrat non implémentée.
</div>

<div class="box exo" markdown="1">
Exercices

★ Quelle différence entre le test consommateur et le test fournisseur ?

★★ À quoi sert une méthode `@State` ? Que se passerait-il si le catalogue ne contenait pas Germinal ?

★★★ Le contrat contient `Content-Type: application/json; charset=utf-8`. Le serveur renvoie `application/json` sans charset. Le test fournisseur échoue-t-il ? Pourquoi ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Un contrat piloté par le consommateur décrit les attentes, pas l'implémentation.
- Le consommateur produit le contrat ; le fournisseur le vérifie.
- Les états préparent le monde avant chaque interaction.
- Un contrat complète les tests unitaires, il ne les remplace pas.
</div>

# Piloter la campagne {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- organiser les commandes du livre en scripts reproductibles ;
- capturer les sorties réelles, y compris les échecs volontaires ;
- assembler le texte et construire le PDF ;
- reconnaître les sources de non-déterminisme et les neutraliser.
</div>

## Un script par expérience

La campagne range les commandes dans `chapitres/chNN/NN-nom.sh`. Chaque script écrit sa sortie dans `sorties/chNN/NN-nom.txt`. Un script dont le nom finit par `-erreur` a le droit d'échouer : il montre une démonstration ou une violation. Les autres doivent réussir, sinon `executer.py` s'arrête et affiche la fin de la sortie.

`executer.py` source `outils.sh` avant chaque script. Ce fichier fixe `NO_COLOR` et `PYTHONUTF8`, et définit `mvnq`, un wrapper Maven silencieux.

@@frag bash outils.sh|export NO_COLOR|EOF@@

Le lanceur nettoie le bruit ANSI, normalise les fins de ligne et enregistre la sortie :

@@frag python executer.py|def lancer|return r.returncode, sortie.strip@@

La boucle parcourt les chapitres dans l'ordre, crée le dossier de sortie et s'arrête sur une erreur inattendue :

@@frag python executer.py|for dossier in sorted|EOF@@

## La campagne complète

Le dernier chapitre compte les scripts et rejoue la suite complète. C'est le contrôle final : si un test échoue, la campagne ne peut pas être publiée.

@@cmd ch09/01-campagne@@

La campagne compte 29 scripts et la suite finale affiche 89 tests, 87 réussis, 2 ignorés. Les deux ignorés sont volontaires : une hypothèse fausse et un test `@Disabled` dans `ConditionsTest`.

## Assembler le texte

Le texte source contient des marqueurs ; `assemble.py` les remplace par le code et les sorties. Aucun résultat n'est recopié à la main.

Les marqueurs reconnus, en début de ligne (`EOF` remplace `FIN` pour aller au bout du fichier) :

- `@@cmd chNN/nom@@` — les commandes du script, puis leur sortie réelle ;
- `@@sh chNN/nom@@` — les commandes seules ;
- `@@out chNN/nom@@` — la sortie seule ;
- `@@file LANG chemin@@` — un fichier entier du projet ;
- `@@frag LANG chemin|DEBUT|FIN@@` — un fragment entre `DEBUT` et `FIN`.

Depuis `livres/`, la chaîne complète est :

```bash
python sources-tests/assemble.py sources-tests/tests.src.md tests.md
python build.py tests.md Tests_avances.pdf
```

`build.py` convertit le Markdown en HTML avec les extensions `fenced_code`, `tables`, `codehilite` et `attr_list`, puis demande à Edge d'imprimer le HTML en PDF. Le CSS commun et le style propre au tome sont dans l'en-tête du fichier source.

<div class="box piege" markdown="1">
Ce qui rend une sortie non reproductible

Un port choisi au hasard, une date du jour, un identifiant généré, une graine aléatoire, un chemin absolu ou des codes ANSI peuvent changer d'une exécution à l'autre. Ici, les ports d'écoute sont demandés au système (`0`), les dates sont fixes, la graine jqwik est fixée, les chemins sont relatifs et les scripts suppriment les codes ANSI. Les échecs volontaires redirigent la sortie Maven vers `/dev/null` : le livre ne montre que le rapport lisible, pas le bruit de la console.
</div>

<div class="box tp" markdown="1">
TP guidé : ajouter une expérience

1. Créez `chapitres/ch09/02-verification.sh` qui lance `mvnq clean test -Dtest=EmpruntTest` puis `python rapport.py`.
2. Lancez `python executer.py ch09` : le script doit produire `sorties/ch09/02-verification.txt`.
3. Ajoutez le bloc de commande correspondant dans ce chapitre, puis reassemblez.
4. Vérifiez que le PDF contient la sortie et que le nombre de scripts affiché par `01-campagne` a changé.
</div>

<div class="box exo" markdown="1">
Exercices

★ Pourquoi un script `-erreur` est-il autorisé à échouer alors que les autres ne le sont pas ?

★★ Pourquoi les scripts d'échec volontaire redirigent-ils la sortie Maven vers `/dev/null` ?

★★★ Citez quatre sources de non-déterminisme dans une campagne de tests et la parade utilisée dans ce livre.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un script par expérience, une sortie par script, aucune recopie manuelle.
- `-erreur` documente un échec attendu ; une erreur inattendue arrête la campagne.
- L'assemblage remplace les marqueurs par le code et les sorties réelles.
- La reproductibilité se construit : ports libres, dates fixes, graines fixées, ANSI supprimés.
</div>

# Annexe A — Corrigés des exercices

## Chapitre 0

★ Un test unitaire isole une unité et ne connaît ni le client ni le serveur ; il ne peut donc pas prouver que les deux se comprennent. Cette preuve demande un test de contrat ou un test d'intégration qui fait dialoguer les deux.

★★ 89 tests pour 16 classes est normal : les tests paramétrés produisent plusieurs exécutions, les propriétés génèrent des cas, et les classes de démonstration comptent aussi. Le nombre de tests mesure des exécutions, pas des méthodes.

★★★ 1) PIT : il mute le code et vérifie que les tests échouent. 2) jqwik : il cherche un contre-exemple sur tout un domaine. 3) Pact : il vérifie que le client et le serveur respectent le même contrat. Chacun observe une dimension que la suite d'exemples ne voit pas.

## Chapitre 1

★ Un échec est une assertion fausse ; une erreur est une exception inattendue. Le premier dit « résultat incorrect », le second « le code n'a pas terminé ».

★★ `assertAll` exécute toutes les assertions et rassemble les échecs ; une suite de `assertEquals` s'arrête au premier. Pour un objet à plusieurs champs, on voit tous les problèmes en une fois.

★★★ Sur une machine lente, 10 ms peut expirer alors que le code est correct : le test devient instable. `assertTimeoutPreemptively` interrompt en plus le thread et peut laisser des ressources incohérentes. Utilisez `assertTimeout` avec une marge réaliste, ou testez le comportement sans dépendre du temps.

## Chapitre 2

★ 5 CSV + 4 `@MethodSource` + 5 jours ouvrés + 2 jours de week-end + 3 répétitions + 4 tests dynamiques = 23.

★★ Le nom identifie le cas dans un rapport de plusieurs centaines de lignes. Sans nom, on voit `[1]`, `[2]`, sans savoir quelle date ou quel jour a échoué.

★★★ `@CsvFileSource` garde les données hors du code et convient à un fichier stable ; `@TestFactory` permet de charger et filtrer à l'exécution, mais met les cas en mémoire et rend le diagnostic dépendant du code de génération. Pour 10 000 lignes, préférez un fichier CSV et un nom lisible, ou un `@TestFactory` qui streame par lots.

## Chapitre 3

★ `@ExtendWith` déclare une classe d'extension dont JUnit crée l'instance ; `@RegisterExtension` enregistre une instance contrôlée par le test, éventuellement statique et configurable.

★★ Le cycle appelle `beforeTestExecution`, puis la méthode, puis `afterTestExecution`, puis le watcher. En cas d'exception, `afterTestExecution` s'exécute puis `testFailed` ; `succès` n'est pas appelé.

★★★ `@TempDir` est nettoyé par JUnit après le test ou la classe, même en cas d'échec, selon la portée du champ. Il faut vérifier la portée (méthode ou classe) et ne pas supposer que le dossier survit après la classe.

## Chapitre 4

★ Stub : réponse fixe. Espion : enregistre les appels. Faux : implémentation simplifiée qui calcule. Mock : double piloté par une bibliothèque, avec vérification des interactions.

★★ Vérifier deux appels décrit l'implémentation actuelle ; une assertion sur le montant total décrit le résultat attendu. Un refactoring qui calcule autrement mais juste casserait la première forme.

★★★ Le test vérifiait un détail d'implémentation (`sauver`) au lieu du comportement (le livre est retrouvé, l'emprunt existe). Il fallait interroger le service ou le dépôt après l'action, pas vérifier l'appel interne.

## Chapitre 5

★ Un test paramétré exécute une liste de cas choisis ; une propriété décrit une règle et laisse l'outil générer les cas, puis réduit un contre-exemple.

★★ jqwik essaie des dates et des durées, trouve un cas qui échoue, puis réduit les valeurs jusqu'au plus petit exemple : début 1er janvier 2026 et 3 jours, qui donne un dimanche. Le message final est plus court et plus lisible que le cas initial.

★★★ Utilisez une hypothèse `assumeTrue(!date1.equals(date2))` pour exclure les cas non pertinents, mais vérifiez que le nombre de cas générés reste élevé. Sinon, la propriété devient vide et ne prouve plus rien.

## Chapitre 6

★ La couverture compte les lignes exécutées ; le score de mutation compte les défauts artificiels détectés. Une ligne peut être couverte sans être vérifiée.

★★ La force exclut les mutations non couvertes : parmi les 3 mutations couvertes, toutes sont tuées, d'où 100 %. Le score inclut la mutation non couverte, d'où 75 %.

★★★ Soit la condition est toujours vraie dans les tests (le mutant est équivalent), soit aucun test ne passe par une valeur négative. Un test avec `jours = -1` tranche : si le mutant survit encore, la condition est probablement équivalente ou le test ne l'atteint pas.

## Chapitre 7

★ ArchUnit lit le bytecode pour voir les dépendances réelles, y compris celles introduites par les génériques, les lambdas et les classes synthétiques, pas seulement les imports écrits dans le source.

★★ 1) Déplacer la classe qui crée le cycle dans un paquet neutre. 2) Inverser la dépendance avec une interface dans le paquet bas, implémentée par le paquet haut. 3) Fusionner les deux paquets s'ils forment en réalité une seule responsabilité.

★★★ C'est une bonne nouvelle : la règle empêche Jackson de fuir hors de l'adaptateur HTTP. Il faut déplacer la sérialisation dans `contrat` ou passer par un type du domaine, sans élargir la règle.

## Chapitre 8

★ Le consommateur vérifie que le client envoie et lit correctement ; le fournisseur vérifie que le serveur respecte le contrat. Le premier utilise un serveur simulé, le second le vrai serveur.

★★ `@State` prépare le monde avant une interaction. Si Germinal manquait, le fournisseur renverrait 404 et la vérification de l'interaction 200 échouerait.

★★★ Pact compare les en-têtes déclarés. Si le contrat exige `charset=utf-8` et que le serveur renvoie seulement `application/json`, la vérification échoue ou signale une différence selon la strictness configurée. Il faut aligner le serveur sur le contrat, ou corriger le contrat si l'exigence est trop stricte.

## Chapitre 9

★ Un échec attendu fait partie de la démonstration : il montre un message réel. Une erreur inattendue signifie que la campagne ne reproduit plus le livre ; elle doit arrêter la publication.

★★ La sortie Maven contient des piles d'exception, des chemins absolus et parfois des caractères mal encodés par la console Windows. Le rapport de `rapport.py` est stable, lisible et en UTF-8.

★★★ Ports (choisir `0`), dates (constantes fixes), graines (seed jqwik), ANSI (expression régulière), chemins (relatifs), ordre (scripts triés), base jqwik (`target/`). La campagne neutralise chacun de ces facteurs.

# Annexe B — Aide-mémoire

## JUnit 5

| Élément | Rôle |
|---|---|
| `@Test` | une méthode de test |
| `@BeforeEach` / `@AfterEach` | avant / après chaque test |
| `@BeforeAll` / `@AfterAll` | avant / après la classe (statique) |
| `@Nested` | groupe de tests imbriqué |
| `@DisplayName` | nom lisible |
| `@Disabled` | test ignoré |
| `assumeTrue` | abandon si l'hypothèse est fausse |
| `assertEquals`, `assertTrue`, `assertThrows` | assertions de base |
| `assertAll` | rassemble plusieurs assertions |
| `assertTimeout` / `assertTimeoutPreemptively` | délai sans / avec interruption |
| `@ParameterizedTest` | test paramétré |
| `@CsvSource`, `@MethodSource`, `@EnumSource` | sources de paramètres |
| `@RepeatedTest` | répétition |
| `@TestFactory` | tests dynamiques |
| `@ExtendWith`, `@RegisterExtension` | extensions |
| `@TempDir` | dossier temporaire |
| `@Timeout` | délai maximal |

## Mockito

| Élément | Rôle |
|---|---|
| `@Mock` | crée un mock |
| `@InjectMocks` | injecte les mocks dans la classe testée |
| `when(...).thenReturn(...)` | stub |
| `verify(mock).methode(...)` | vérifie un appel |
| `verify(mock, times(n))` | vérifie le nombre d'appels |
| `ArgumentCaptor` | relit un argument |
| `MockitoExtension` | initialise les annotations |

## jqwik

| Élément | Rôle |
|---|---|
| `@Property` | une propriété |
| `@ForAll` | paramètre généré |
| `@Provide` | générateur nommé |
| `@DateRange`, `@IntRange`, `@LongRange` | contraintes |
| `seed = "..."` | graine fixe |
| `Arbitraries.strings()` | générateur de chaînes |

## PIT et JaCoCo

| Commande | Effet |
|---|---|
| `pitest:mutationCoverage` | lance PIT |
| `-DtargetClasses=...` | classes mutées |
| `-DtargetTests=...` | tests utilisés |
| `target/pit-reports/mutations.xml` | rapport PIT |
| `-Pjacoco` | active l'agent JaCoCo |
| `jacoco:report` | écrit `target/site/jacoco` |
| `jacoco.csv` | couverture par classe |

## ArchUnit et Pact

| Élément | Rôle |
|---|---|
| `@AnalyzeClasses` | paquets analysés |
| `@ArchTest` | règle exécutée |
| `classes()` / `noClasses()` | règles de dépendance |
| `SlicesRuleDefinition` | cycles entre paquets |
| `@Pact` | décrit une interaction |
| `@PactTestFor` | test consommateur |
| `@Provider` | nom du fournisseur |
| `@State` | prépare un état |
| `@PactFolder` | lit les contrats d'un dossier |

## Maven et campagne

| Commande | Effet |
|---|---|
| `mvnq clean test` | suite complète |
| `mvnq clean test -Dtest=Classe` | une classe |
| `mvnq clean test -Dtest=Classe#methode` | une méthode |
| `mvnq -DskipTests package` | paquet sans tests |
| `python executer.py` | campagne complète |
| `python rapport.py` | résumé Surefire |
| `python resume_pit.py` | résumé PIT |
| `python resume_jacoco.py` | résumé JaCoCo |
| `python resume_pact.py` | résumé Pact |

# Annexe C — Sources

Ce tome a été écrit à partir du code exécuté de `livres/code/bibliotheque-tests` et des références suivantes. Les ouvrages de `Assets/` ont servi de plan et de vocabulaire ; aucun texte, exemple ni jeu de données n'en a été recopié.

- *The Java Workshop* (David Cuartielles, Andreas Göransson et al.) — bases Java, idioms et exercices, pour le vocabulaire du cœur de la bibliothèque.
- *UML for Java Programmers* (Robert C. Martin) — dépendances entre paquets et vocabulaire des couches, pour le chapitre ArchUnit.
- *JUnit in Action* (Cătălin Tudose) — plan général des tests avancés, cité dans la feuille de route de la série ; les exemples du livre sont propres à ce projet.
- JUnit 5 User Guide — cycle, assertions, tests paramétrés, extensions.
- jqwik User Guide — propriétés, générateurs, contraintes, shrinking, graines.
- PIT Mutation Testing — mutateurs, rapports XML, force des tests.
- JaCoCo — agent, rapports CSV et compteurs de lignes et de branches.
- ArchUnit User Guide — règles de dépendance, slices et cycles.
- Pact JVM — contrats pilotés par le consommateur, vérification fournisseur, états.
- Documentation Maven — cycle de vie, profils, Surefire, packaging.

Les versions exactes sont celles du `pom.xml` : JUnit 5.14.5, jqwik 1.10.2, Mockito 5.25.0, ArchUnit 1.5.1, Pact 4.7.7, PIT 1.30.2, JaCoCo 0.8.16, Jackson 2.19.4, Java 17.

Les résultats imprimés viennent de `sorties/` ; les commandes sont dans `chapitres/` ; le texte est assemblé par `sources-tests/assemble.py`. Pour rejouer :

```bash
cd livres/code/bibliotheque-tests
python executer.py
cd ../..
python sources-tests/assemble.py sources-tests/tests.src.md tests.md
python build.py tests.md Tests_avances.pdf
```

