% Algorithmes, entretiens et agilité
<style>
/* propre au tome Algorithmes : étiquette « Résultat » et sorties des commandes */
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
  <div class="t">Algorithmes<br>penser, mesurer, expliquer</div>
  <div class="s">Structures, complexité, tris, recherche, arbres, graphes,<br>entretiens techniques, Scrum et Kanban</div>
  <div class="rule"></div>
  <div class="m">Java 17 · Maven · JUnit 5 · sans dépendance externe<br>Un atelier mesuré : les opérations sont comptées, pas devinées</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le dix-neuvième de la série. Il change de forme : il n'y a pas de serveur à démarrer, pas de base à interroger, pas d'interface à cliquer. Le sujet est le raisonnement lui-même — choisir une structure, mesurer le coût d'un algorithme, le défendre devant quelqu'un, puis organiser le travail pour livrer par petits pas. Les exemples restent ceux de la bibliothèque : des livres, des emprunts, des réservations, des dépendances entre modules.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices**, **À retenir**. Le livre se termine par des **entretiens techniques** et une introduction à l'**agilité**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box clair" markdown="1">
Des sorties réelles, mais pas de chronomètre

Toutes les sorties marquées **Résultat** viennent de `code/algorithmes` et ont été produites par `executer.py` sur la machine de l'auteur : compilation, tests JUnit, démonstrations. En revanche, les **exercices d'entretien** et les **exercices d'agilité** sont rédigés, corrigés par raisonnement et **non exécutés** ; le livre le dit chaque fois. Un corrigé d'entretien n'est pas une preuve d'exécution, c'est une explication.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17 et Maven, Git Bash sous Windows, et un terminal. Aucune bibliothèque externe n'est nécessaire : les structures sont écrites à la main pour être lues, et les tests utilisent JUnit 5. Un IDE aide à naviguer, mais tous les résultats du livre se reproduisent en ligne de commande.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Mesurer et structurer</p>
<p><span class="n">0</span>L'atelier : mesurer au lieu de croire</p>
<p><span class="n">1</span>Tableaux et listes : le coût des déplacements</p>
<p><span class="n">2</span>Piles et files : l'ordre qui résout</p>
<p><span class="n">3</span>Récursivité et recherche : diviser pour trouver</p>
<p class="tp-part">Choisir le bon outil</p>
<p><span class="n">4</span>Trier : quatre algorithmes, un contrat</p>
<p><span class="n">5</span>Hachage : le temps constant qui n'en est pas</p>
<p><span class="n">6</span>Arbres et tas : hiérarchies utiles</p>
<p><span class="n">7</span>Graphes : parcourir des dépendances</p>
<p class="tp-part">Raconter et organiser</p>
<p><span class="n">8</span>Entretiens techniques : la méthode et huit exercices</p>
<p><span class="n">9</span>Agilité : découper, estimer, livrer</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des entretiens</p>
<p><span class="n">B</span>Aide-mémoire : complexité, collections, agilité</p>
<p><span class="n">C</span>Sources</p>
</div>

## L'atelier

Le projet `code/algorithmes` est un projet Maven minimal. Il ne sert pas à construire une application : il sert à **exécuter les structures et les algorithmes du livre**, à compter leurs opérations et à vérifier leurs propriétés.

| Dossier | Contenu |
|---|---|
| `pom.xml` | Java 17, JUnit 5, aucun autre cadre |
| `src/main/java/fr/exemple/algorithmes/` | les structures et les algorithmes (`TableauDynamique`, `Tris`, `GrapheListe`…) |
| `src/main/java/.../demo/Demonstrations.java` | les démonstrations, une par sujet |
| `src/test/java/fr/exemple/algorithmes/` | 25 tests JUnit |
| `chapitres/`, `sorties/` | les commandes de chaque chapitre et leurs sorties réelles |
| `executer.py` | rejoue tous les scripts et écrit `sorties/` |

Un script de chapitre se lit comme une commande du livre. Par exemple, la démonstration du tri s'exécute ainsi :

```bash
java -Dfile.encoding=UTF-8 -cp target/classes fr.exemple.algorithmes.demo.Demonstrations tris
```

Les résultats sont reformatés dans le texte par `sources-algorithmes/assemble.py`, qui insère la commande et sa sortie réelle. On ne recopie rien à la main.

</section>

# L'atelier : mesurer au lieu de croire {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer un algorithme d'une structure de données ;
- lire et écrire une complexité asymptotique ;
- compter des opérations plutôt que chronométrer à l'œil ;
- installer et exécuter l'atelier du livre.
</div>

## Pourquoi mesurer

Deux programmes qui répondent à la même question peuvent avoir des coûts très différents. Chercher un livre dans une liste non triée demande de regarder les livres un par un ; chercher dans une liste triée permet d'éliminer la moitié des candidats à chaque essai. Sur mille livres, la différence est déjà visible ; sur un million, elle change la nature du programme.

Un **algorithme** est une suite finie d'opérations qui transforme une entrée en sortie. Une **structure de données** est la manière d'organiser les données pour que ces opérations soient efficaces. Les deux vont ensemble : le meilleur algorithme de recherche ne sert à rien sur une structure qui interdit l'accès direct, et la meilleure structure ne compense pas un algorithme quadratique.

La complexité asymptotique décrit la **croissance** du coût quand la taille de l'entrée augmente. On note O(1), O(log n), O(n), O(n log n), O(n²). Le tableau suivant donne des ordres de grandeur pour un million d'éléments :

| Complexité | 10 éléments | 1 000 éléments | 1 000 000 d'éléments |
|---|---:|---:|---:|
| O(1) | 1 | 1 | 1 |
| O(log n) | 4 | 10 | 20 |
| O(n) | 10 | 1 000 | 1 000 000 |
| O(n log n) | 33 | 10 000 | 20 000 000 |
| O(n²) | 100 | 1 000 000 | 1 000 000 000 000 |

La notation O ignore les constantes et les petits termes. Elle ne dit pas qu'un algorithme O(n) est toujours plus rapide qu'un algorithme O(n²) : pour n = 5, une boucle très bien optimisée peut gagner. Elle dit ce qui se passe **quand n grandit**.

<div class="box piege" markdown="1">
Le chronomètre ment

Un microbenchmark Java naïf mesure surtout le démarrage de la JVM, la compilation à la volée, le ramasse-miettes et le cache du processeur. Le même code peut sembler deux fois plus rapide d'un lancement à l'autre. Pour comparer des algorithmes dans ce livre, on compte des **opérations élémentaires** : comparaisons, affectations, appels récursifs. Ces nombres sont reproductibles, indépendants de la machine, et suffisent à voir la croissance. Pour une vraie mesure de performance, on utilise JMH (voir annexe C), pas `System.nanoTime()` autour d'une boucle.
</div>

## Compter les opérations

La classe `Compteur` est volontairement minuscule. Elle additionne trois types d'opérations et ne fait rien d'autre :

```java
public final class Compteur {
    private long comparaisons;
    private long affectations;
    private long appels;

    public void comparer() {
        comparaisons++;
    }

    public void affecter() {
        affectations++;
    }

    public void affecter(long nombre) {
        affectations += nombre;
    }

    public void appeler() {
        appels++;
    }

    public long comparaisons() {
        return comparaisons;
    }

    public long affectations() {
        return affectations;
    }

    public long appels() {
        return appels;
    }
```

Les algorithmes du livre reçoivent un compteur et l'incrémentent au bon endroit. Un tri par insertion compte chaque comparaison entre deux cases et chaque déplacement ; une recherche dichotomique compte chaque comparaison avec le milieu. Le compteur ne mesure pas le temps : il mesure le **travail algorithmique**.

## Installer et vérifier l'atelier

Depuis `livres/code/algorithmes`, on lance les tests. Les 25 tests couvrent les structures, les tris, la recherche, les graphes et la récursivité :

```bash
env -u MSYS_NO_PATHCONV ./mvnw test 2>&1 | grep -E "Tests run:|BUILD (SUCCESS|FAILURE)"
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.059 s -- in fr.exemple.algorithmes.ArbreEtTasTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in fr.exemple.algorithmes.GrapheTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.009 s -- in fr.exemple.algorithmes.ListesTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.008 s -- in fr.exemple.algorithmes.RecursiviteTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.011 s -- in fr.exemple.algorithmes.TableauDynamiqueTest
[INFO] Tests run: 3, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.010 s -- in fr.exemple.algorithmes.TableHachageTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.036 s -- in fr.exemple.algorithmes.TrisEtRechercheTest
[INFO] Tests run: 25, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Le paquet JAR se construit sans démarrer d'application :

```bash
env -u MSYS_NO_PATHCONV ./mvnw -q -DskipTests package
ls -lh target/algorithmes-1.0.jar
```

<p class="res">Résultat</p>

```text
-rw-r--r-- 1 DELL 197121 30K Dec  8 12:22 target/algorithmes-1.0.jar
```

La classe de démonstration affiche les sujets disponibles :

```bash
demo aide
```

<p class="res">Résultat</p>

```text
Démonstrations du tome 19
  tableau    tableau redimensionnable
  liste      liste simplement chaînée
  pile       pile et parenthèses
  file       file circulaire
  hachage    table de hachage et collisions
  arbre      arbre binaire de recherche
  tas        tas binaire minimal
  graphe     BFS, DFS, tri topologique
  tris       insertion, fusion, rapide
  recherche  recherche linéaire et dichotomique
  recursion  factorielle et Fibonacci
```

<div class="box tp" markdown="1">
TP guidé : la campagne complète

1. Depuis `livres/code/algorithmes`, lancez `python executer.py`. Le script nettoie `target/`, exécute les scripts des chapitres et écrit chaque sortie dans `sorties/`.
2. Vérifiez que `sorties/ch00/01-tests.txt` contient bien `Tests run: 25` et `BUILD SUCCESS`.
3. Depuis `livres/`, assemblez le texte avec `python sources-algorithmes/assemble.py sources-algorithmes/algorithmes.src.md algorithmes.md`.
4. Ouvrez `algorithmes.md` : chaque bloc **Résultat** doit correspondre à un fichier de `sorties/`.
</div>

<div class="box exo" markdown="1">
Exercices

★ Classez ces opérations par complexité : accéder à `tab[500]`, chercher dans une liste non triée, chercher dans une liste triée, trier par insertion, trier par fusion.

★★ Pour un tri par insertion sur un tableau déjà trié, combien de comparaisons fait-on ? Et sur un tableau trié à l'envers ? Justifiez.

★★★ Un tableau dynamique double de capacité quand il est plein. Montrez que n ajouts coûtent O(n) au total, donc O(1) amorti par ajout.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un algorithme se juge par sa croissance, pas par un chronomètre isolé.
- O(1) < O(log n) < O(n) < O(n log n) < O(n²) : la hiérarchie compte plus que les constantes quand n grandit.
- Compter les opérations rend les comparaisons reproductibles.
- L'atelier est un projet Maven minimal : tests, démonstrations, sorties réelles.
</div>

# Tableaux et listes : le coût des déplacements {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre pourquoi l'accès par indice d'un tableau est constant ;
- écrire un tableau redimensionnable et analyser son coût amorti ;
- comparer tableau et liste chaînée sur les opérations réelles ;
- choisir une structure sans céder au réflexe « liste chaînée = insertion rapide ».
</div>

## Le tableau : des cases contiguës

Un tableau Java occupe un bloc contigu de mémoire. Si la première case commence à l'adresse A et que chaque case fait 4 octets, la case d'indice i commence à A + 4i. L'accès `tab[i]` ne parcourt rien : il calcule une adresse. C'est pourquoi l'accès par indice est O(1), et pourquoi le processeur aime les tableaux : les cases voisines arrivent ensemble dans le cache.

Le prix de cette contiguïté est le déplacement. Insérer au milieu oblige à décaler toutes les cases suivantes ; supprimer aussi. Sur un tableau de n cases, ces opérations sont O(n). Un tableau de taille fixe ne peut pas grandir ; il faut en allouer un plus grand et recopier.

## Un tableau qui grandit

`TableauDynamique` ajoute une couche simple au tableau : une taille logique, une capacité physique, et un doublement quand la place manque.

```java
public void ajouter(T valeur) {
    if (taille == cases.length) {
        agrandir();
    }
    cases[taille++] = valeur;
}
```

La suppression décale les éléments vers la gauche, puis efface la dernière case pour ne pas retenir inutilement une référence :

```java
public T supprimer(int indice) {
    verifier(indice);
    T ancienne = (T) cases[indice];
    System.arraycopy(cases, indice + 1, cases, indice, taille - indice - 1);
    cases[--taille] = null;
    return ancienne;
}
```

La démonstration montre la croissance et les déplacements :

```bash
demo tableau
```

<p class="res">Résultat</p>

```text
capacité initiale : 8
après 5 ajouts   : [romans, essais, poésie, jeunesse, bd]  taille=5 capacité=8
après 10 ajouts  : taille=10 capacité=16
obtenir(2)       : poésie
après modifier(0): [romans policiers, essais, poésie, jeunesse, bd, rayon 6, rayon 7, rayon 8, rayon 9, rayon 10]
supprimer(1)     : essais
contient(poésie) : true
contient(essais) : false
état final       : [romans policiers, poésie, jeunesse, bd, rayon 6, rayon 7, rayon 8, rayon 9, rayon 10]  taille=9
```

Cinq ajouts tiennent dans la capacité initiale de huit. Les cinq suivants provoquent un doublement à seize. Après une suppression, la taille logique passe à neuf mais la capacité reste seize : le tableau ne rétrécit pas, car réduire à chaque suppression ferait osciller les allocations.

<div class="box clair" markdown="1">
Le coût amorti du doublement

Ajouter n éléments à un tableau qui double coûte n affectations pour les éléments, plus les recopies lors des agrandissements : 1 + 2 + 4 + … + n/2, soit moins de 2n. Le coût total est O(n), donc O(1) **amorti** par ajout. « Amorti » ne veut pas dire « à chaque fois » : l'ajout qui déclenche le doublement est bien O(n), mais ces pics sont assez rares pour que la moyenne reste constante.
</div>

## La liste chaînée : des maillons reliés

Une liste simplement chaînée ne stocke pas les éléments côte à côte. Chaque maillon contient une valeur et une référence vers le suivant. Insérer en tête consiste à créer un maillon qui pointe vers l'ancienne tête : O(1), sans déplacer les autres éléments.

```java
public void ajouterEnTete(T valeur) {
    tete = new Maillon<>(valeur, tete);
    if (queue == null) {
        queue = tete;
    }
    taille++;
}

public void ajouterEnQueue(T valeur) {
    Maillon<T> maillon = new Maillon<>(valeur, null);
    if (tete == null) {
        tete = maillon;
    } else {
        queue.suivant = maillon;
    }
    queue = maillon;
    taille++;
}
```

En revanche, atteindre le milieu exige de suivre les maillons depuis la tête : O(n). La démonstration le montre sans prétendre chronométrer :

```bash
demo liste
```

<p class="res">Résultat</p>

```text
liste            : [Notre-Dame de Paris, Les Misérables, Germinal, Voyage au bout de la nuit]  taille=4
obtenir(2)       : Germinal
contient(Germinal): true
supprimerEnTete  : Notre-Dame de Paris
liste            : [Les Misérables, Germinal, Voyage au bout de la nuit]  taille=3
accès au milieu  : parcours depuis la tête, pas d'indice direct
```

## Tableau ou liste ?

| Opération | Tableau dynamique | Liste simplement chaînée |
|---|---|---|
| Accéder à l'indice i | O(1) | O(n) |
| Insérer en tête | O(n) | O(1) |
| Insérer en queue | O(1) amorti | O(1) avec une queue |
| Supprimer en tête | O(n) | O(1) |
| Parcourir | O(n), très bon cache | O(n), cache moins favorable |
| Mémoire | cases contiguës + marge | une référence par maillon |

Le tableau gagne presque toujours quand on lit beaucoup et qu'on ajoute à la fin. La liste gagne quand on insère ou supprime surtout en tête, ou quand on ne connaît pas la taille à l'avance et qu'on veut éviter les recopies. `ArrayList` de Java est un tableau dynamique ; `LinkedList` est une liste doublement chaînée. Les deux implémentent `List`, mais leurs coûts réels diffèrent.

<div class="box piege" markdown="1">
« Liste chaînée » ne veut pas dire « rapide »

Une liste chaînée a mauvaise localité mémoire : chaque maillon peut être ailleurs, et le processeur perd du temps à suivre les références. Sur un parcours complet, un `ArrayList` est souvent plus rapide qu'une `LinkedList`, malgré l'égalité asymptotique O(n). De plus, `LinkedList.get(i)` est O(n) : une boucle `for (int i… ) liste.get(i)` transforme un parcours en O(n²). Pour parcourir, utilisez un itérateur ou un `for` sur les éléments.
</div>

<div class="box tp" markdown="1">
TP guidé : mesurer les déplacements

1. Modifiez la démonstration pour ajouter 1 000 puis 10 000 éléments et affichez la capacité finale.
2. Ajoutez un compteur de recopies dans `agrandir` et dans `supprimer`. Vérifiez que le nombre de recopies lors des ajouts est inférieur à 2n.
3. Comparez `new ArrayList<>()` et `new LinkedList<>()` sur 100 000 ajouts en tête, avec un `System.nanoTime()` **pour observer**, puis expliquez pourquoi ce chronomètre ne suffit pas à conclure.
</div>

<div class="box exo" markdown="1">
Exercices

★ Pourquoi `tableau.obtenir(500)` est-il O(1) alors que `liste.obtenir(500)` est O(n) ?

★★ Une entreprise insère 90 % de ses éléments en tête et lit rarement par indice. Quelle structure privilégier ? Que change le fait de lire souvent le dernier élément ?

★★★ On veut supprimer un élément d'un tableau dynamique sans décaler les suivants. Décrivez une stratégie (marque, trou, ou structure différente) et son coût.
</div>

<div class="box retenir" markdown="1">
À retenir

- Tableau : accès O(1), insertion/suppression au milieu O(n), croissance amortie O(1).
- Liste chaînée : insertion en tête O(1), accès par indice O(n), mauvais cache.
- Le doublement rend les ajouts amortis constants, pas instantanés.
- Choisir une structure selon le mélange d'opérations, pas selon un slogan.
</div>

# Piles et files : l'ordre qui résout {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer LIFO et FIFO ;
- implémenter une pile et une file sur tableau ;
- reconnaître les problèmes qui se résolvent par une pile ou une file ;
- éviter les pièges de la file sur `ArrayList`.
</div>

## La pile : dernier arrivé, premier reparti

Une pile (LIFO, last in first out) ajoute et retire toujours au même endroit : le sommet. Empiler et dépiler sont O(1). C'est la structure de l'historique d'un navigateur, de l'annulation d'une action, de l'évaluation d'expressions et de l'appel de fonctions.

```java
public void empiler(T valeur) {
    if (taille == cases.length) {
        Object[] plusGrand = new Object[cases.length * 2];
        System.arraycopy(cases, 0, plusGrand, 0, taille);
        cases = plusGrand;
    }
    cases[taille++] = valeur;
}

@SuppressWarnings("unchecked")
public T depiler() {
    if (estVide()) {
        throw new IllegalStateException("pile vide");
    }
    T valeur = (T) cases[--taille];
    cases[taille] = null;
    return valeur;
}

@SuppressWarnings("unchecked")
public T sommet() {
    if (estVide()) {
        throw new IllegalStateException("pile vide");
    }
    return (T) cases[taille - 1];
}
```

La vérification de parenthèses est l'exemple canonique : on empile chaque ouvrante, on dépile à chaque fermante, et on vérifie que la pile est vide à la fin.

```bash
demo pile
```

<p class="res">Résultat</p>

```text
sommet           : formulaire d'emprunt
dépiler          : formulaire d'emprunt
sommet           : fiche du livre
taille           : 2
((a+b)*c) -> équilibré
)(a -> déséquilibré
[a+(b)] -> équilibré
((a) -> déséquilibré
```

La dernière ligne `((a) -> déséquilibré` montre le cas où une ouvrante reste sans fermante : la pile n'est pas vide à la fin. Le cas `)(a` montre l'inverse : on rencontre une fermante alors que la pile est vide.

<div class="box clair" markdown="1">
La pile d'appels

Chaque appel de méthode empile un cadre (paramètres, variables locales, adresse de retour). Une récursion trop profonde remplit cette pile et provoque `StackOverflowError`. Ce n'est pas une boucle infinie : c'est une structure LIFO qui a atteint sa limite. Les algorithmes récursifs du chapitre 3 et le DFS du chapitre 7 sont concernés.
</div>

## La file : premier arrivé, premier servi

Une file (FIFO, first in first out) ajoute à l'arrière et retire à l'avant. C'est la structure d'une file d'attente, d'un tampon de messages, d'un ordonnanceur de tâches et du parcours en largeur d'un graphe.

Une implémentation naïve sur tableau décale tous les éléments à chaque retrait, ce qui coûte O(n). La file **circulaire** évite ce décalage : l'indice de début avance, et les nouveaux éléments réutilisent les cases libérées au début du tableau.

```java
public void enfiler(T valeur) {
    if (taille == cases.length) {
        agrandir();
    }
    cases[(debut + taille) % cases.length] = valeur;
    taille++;
}

private void agrandir() {
    Object[] plusGrand = new Object[cases.length * 2];
    for (int i = 0; i < taille; i++) {
        plusGrand[i] = cases[(debut + i) % cases.length];
    }
    cases = plusGrand;
    debut = 0;
}

@SuppressWarnings("unchecked")
```

La démonstration enfile quatre personnes, en sert deux, puis en ajoute deux autres : les nouvelles valeurs réutilisent les cases libérées.

```bash
demo file
```

<p class="res">Résultat</p>

```text
capacité initiale : 4
tête              : Nadia
défiler           : Nadia
défiler           : Ibrahim
tête              : Léa
taille            : 4 capacité=4
ordre de service  : Léa Marc Sofia Paul
```

La capacité reste quatre : après deux retraits, deux places sont libres, et les deux ajouts les occupent. C'est tout l'intérêt du circulaire : aucune recopie tant que la file n'est pas pleine.

<div class="box piege" markdown="1">
La file qui se décale

`new ArrayList<>()` puis `remove(0)` à chaque retrait donne une file correcte mais O(n) par retrait : les éléments restants sont tous décalés. Pour une file, utilisez `ArrayDeque` ou une file circulaire. De même, ne confondez pas `Deque` (double extrémité) avec une pile : `push`/`pop` d'un côté, `addLast`/`removeFirst` de l'autre.
</div>

<div class="box tp" markdown="1">
TP guidé : deux ordres, deux usages

1. Écrivez une méthode qui vérifie l'équilibre des trois types de parenthèses et testez-la sur `{[()]}` et `{[(])}`.
2. Simulez une file d'impression : trois documents, un retrait, un ajout, puis affichez l'ordre de sortie.
3. Remplacez la file circulaire par une `ArrayList` avec `remove(0)` et expliquez, en nombre de déplacements, ce que vous avez perdu.
</div>

<div class="box exo" markdown="1">
Exercices

★ Pourquoi une pile est-elle adaptée à l'annulation d'une action ? Que faut-il stocker pour annuler puis rétablir ?

★★ Une file circulaire de capacité 4 contient `[a, b, c, d]`, début sur `a`. On retire deux éléments, on ajoute `e` et `f`. Donnez le contenu et les indices de début et de fin.

★★★ Décrivez avec une pile et une file un algorithme qui vérifie si un mot est un palindrome, puis donnez sa complexité.
</div>

<div class="box retenir" markdown="1">
À retenir

- Pile = LIFO, file = FIFO ; les deux ont des opérations en O(1).
- La file circulaire évite le décalage de `remove(0)`.
- La pile d'appels explique les récursions profondes.
- Ces structures sont les briques de la recherche de parenthèses, de l'ordonnancement et des parcours de graphes.
</div>

# Récursivité et recherche : diviser pour trouver {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire une récursion avec un cas de base et un cas récursif ;
- reconnaître un arbre d'appels exponentiel et le corriger par mémoïsation ;
- comprendre la recherche dichotomique et ses conditions ;
- analyser le coût en temps et en espace.
</div>

## Une fonction qui s'appelle elle-même

Une récursion a deux parties : un **cas de base** qui arrête les appels, et un **cas récursif** qui réduit le problème. Pour la factorielle, le cas de base est `n <= 1`, et le cas récursif multiplie `n` par la factorielle de `n - 1`.

```java
public static long factorielle(int n) {
    if (n < 0) {
        throw new IllegalArgumentException("n positif attendu");
    }
    return n <= 1 ? 1 : n * factorielle(n - 1);
}
```

Chaque appel empile un cadre. La profondeur est n, donc l'espace utilisé est O(n), même si le calcul lui-même est O(n). Une version itérative utiliserait O(1) d'espace supplémentaire.

## Fibonacci : le piège de l'arbre d'appels

La définition naïve de Fibonacci est récursive : `fib(n) = fib(n-1) + fib(n-2)`. Mais chaque appel en duplique un autre. `fib(25)` appelle `fib(24)` et `fib(23)` ; `fib(24)` rappelle `fib(23)`, etc. Le nombre d'appels explose exponentiellement.

```bash
demo recursion
```

<p class="res">Résultat</p>

```text
factorielle(10)          : 3628800
Fibonacci(25) naïf       : 75025 appels=242785
Fibonacci(25) mémoïsé    : 75025 appels=49
puissance(2, 30)         : 1073741824
```

Le résultat est le même, mais le coût ne l'est pas : `242 785` appels pour la version naïve contre `49` pour la version mémoïsée. La mémoïsation stocke chaque résultat dans un tableau et le réutilise ; chaque `fib(i)` n'est calculé qu'une fois, ce qui donne O(n) en temps et O(n) en espace. Une version itérative à deux variables ferait O(n) en temps et O(1) en espace.

<div class="box piege" markdown="1">
Récursif ne veut pas dire élégant

Une récursion sans cas de base, ou dont le cas récursif ne réduit pas le problème, ne termine jamais (ou remplit la pile). Une récursion qui recalcule les mêmes sous-problèmes est exponentielle alors qu'un tableau de résultats la rend linéaire. Avant d'écrire une récursion, demandez-vous : quel est le cas de base ? Le problème diminue-t-il vraiment ? Les sous-problèmes se répètent-ils ?
</div>

## Recherche dichotomique

Dans un tableau **trié**, on compare la cible au milieu. Si elle est plus petite, on cherche à gauche ; si elle est plus grande, à droite. Chaque comparaison élimine la moitié des candidats, donc le nombre de comparaisons est O(log n).

```java
package fr.exemple.algorithmes;

/** Recherche linéaire et recherche dichotomique, toutes deux comptées. */
public final class Recherche {
    private Recherche() {
    }

    public static int lineaire(int[] valeurs, int cible, Compteur compteur) {
        for (int i = 0; i < valeurs.length; i++) {
            compteur.comparer();
            if (valeurs[i] == cible) {
                return i;
            }
        }
        return -1;
    }

    public static int binaire(int[] valeursTriees, int cible, Compteur compteur) {
        int debut = 0;
        int fin = valeursTriees.length - 1;
        while (debut <= fin) {
            int milieu = debut + (fin - debut) / 2;
            compteur.comparer();
            if (valeursTriees[milieu] == cible) {
                return milieu;
            }
            if (valeursTriees[milieu] < cible) {
                debut = milieu + 1;
            } else {
                fin = milieu - 1;
            }
        }
        return -1;
    }
}
```

La démonstration cherche la dernière valeur d'un tableau d'un million d'éléments :

```bash
demo recherche
```

<p class="res">Résultat</p>

```text
recherche de 999999 dans 1000000 valeurs
linéaire   : indice=999999 comparaisons=1000000
dichotomie : indice=999999 comparaisons=20
valeur absente : indice=-1 comparaisons=20
```

Un million de comparaisons pour la recherche linéaire, vingt pour la dichotomie. La valeur absente coûte aussi vingt comparaisons : la dichotomie sait conclure sans parcourir le tableau.

<div class="box clair" markdown="1">
Trois conditions

La dichotomie exige un tableau **trié**, un accès par indice en O(1), et une relation d'ordre totale. Sur une liste chaînée, l'accès au milieu est O(n), ce qui annule le gain. Sur des données qui changent souvent, maintenir le tri peut coûter plus cher que la recherche elle-même.
</div>

<div class="box piege" markdown="1">
Le milieu qui déborde

`(debut + fin) / 2` peut dépasser la capacité d'un `int` si les indices sont proches de `Integer.MAX_VALUE`. L'écriture sûre est `debut + (fin - debut) / 2`. Vérifiez aussi la condition d'arrêt : `debut <= fin` et non `debut < fin`, sinon la dernière case n'est jamais testée. Pour les doublons, décidez si vous voulez la première ou la dernière occurrence : une dichotomie classique en trouve une, pas forcément la bonne.
</div>

<div class="box tp" markdown="1">
TP guidé : mesurer la division

1. Ajoutez une recherche dichotomique récursive et comparez son nombre d'appels à la version itérative.
2. Modifiez la démonstration pour chercher la valeur `0`, la valeur du milieu et une valeur absente. Relevez les comparaisons.
3. Écrivez une dichotomie qui renvoie la **première** occurrence d'une valeur présente plusieurs fois, puis testez-la sur `[1, 2, 2, 2, 3]`.
</div>

<div class="box exo" markdown="1">
Exercices

★ Quel est le cas de base de la factorielle ? Que se passe-t-il si on l'oublie ?

★★ Dessinez l'arbre d'appels de `fib(5)` dans la version naïve. Combien de fois `fib(2)` est-il appelé ?

★★★ Écrivez une recherche dichotomique qui renvoie l'indice d'insertion d'une valeur absente (la position où elle devrait aller pour garder le tableau trié).
</div>

<div class="box retenir" markdown="1">
À retenir

- Toute récursion a un cas de base et un cas qui réduit le problème.
- La mémoïsation transforme un arbre d'appels exponentiel en calcul linéaire.
- La dichotomie est O(log n) sur un tableau trié à accès direct.
- Le milieu se calcule sans débordement et la condition d'arrêt s'écrit avec soin.
</div>

# Trier : quatre algorithmes, un contrat {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- énoncer le contrat d'un tri (ordre, permutation, stabilité) ;
- comparer insertion, sélection, fusion et tri rapide ;
- lire un tableau de comparaisons et en tirer la croissance ;
- utiliser les tris de la bibliothèque Java sans piéger leur contrat.
</div>

## Le contrat avant le code

Trier ne signifie pas seulement « obtenir un tableau trié ». Un tri doit rendre une **permutation** de l'entrée : aucune valeur perdue, aucune valeur inventée. Il peut être **stable** (les éléments égaux gardent leur ordre relatif), **en place** (sans tableau auxiliaire proportionnel à n) ou non. Ces propriétés comptent autant que la complexité : un tri stable conserve l'ordre des emprunts de même date, un tri en place économise la mémoire.

En Java, `Arrays.sort(int[])` utilise un tri rapide à double pivot, non stable ; `List.sort` et `Arrays.sort(Object[])` utilisent TimSort, stable et O(n log n) dans le pire cas. Le choix dépend du type et du besoin.

## Insertion : le tri des petites mains

Le tri par insertion prend chaque élément et l'insère à sa place dans la partie déjà triée. Sur un tableau presque trié, il fait très peu de comparaisons ; sur un tableau à l'envers, il décale tout.

```java
public static void insertion(int[] valeurs, Compteur compteur) {
    for (int i = 1; i < valeurs.length; i++) {
        int courante = valeurs[i];
        compteur.affecter();
        int j = i - 1;
        while (j >= 0) {
            compteur.comparer();
            if (valeurs[j] <= courante) {
                break;
            }
            valeurs[j + 1] = valeurs[j];
            compteur.affecter();
            j--;
        }
        valeurs[j + 1] = courante;
        compteur.affecter();
    }
}
```

## Sélection : le minimum à sa place

Le tri par sélection cherche le minimum de la partie non triée et l'échange avec la première case. Il fait toujours environ n²/2 comparaisons, quel que soit l'ordre initial, mais il effectue peu d'échanges : utile quand écrire est beaucoup plus coûteux que lire.

```java
public static void selection(int[] valeurs, Compteur compteur) {
    for (int i = 0; i < valeurs.length - 1; i++) {
        int plusPetit = i;
        for (int j = i + 1; j < valeurs.length; j++) {
            compteur.comparer();
            if (valeurs[j] < valeurs[plusPetit]) {
                plusPetit = j;
            }
        }
        if (plusPetit != i) {
            int temporaire = valeurs[i];
            valeurs[i] = valeurs[plusPetit];
            valeurs[plusPetit] = temporaire;
            compteur.affecter(3);
        }
    }
}
```

## Fusion : diviser, trier, fusionner

Le tri fusion coupe le tableau en deux, trie chaque moitié, puis fusionne les deux moitiés triées. La fusion de deux tableaux triés est linéaire ; la division est logarithmique, d'où O(n log n). Il est stable mais demande O(n) d'espace auxiliaire.

```java
public static void fusion(int[] valeurs, Compteur compteur) {
    fusion(valeurs, 0, valeurs.length - 1, compteur);
}

private static void fusion(int[] valeurs, int debut, int fin, Compteur compteur) {
    if (debut >= fin) {
        return;
    }
    int milieu = (debut + fin) / 2;
    fusion(valeurs, debut, milieu, compteur);
    fusion(valeurs, milieu + 1, fin, compteur);
    fusionner(valeurs, debut, milieu, fin, compteur);
}

private static void fusionner(int[] valeurs, int debut, int milieu, int fin, Compteur compteur) {
    int[] gauche = new int[milieu - debut + 1];
    int[] droite = new int[fin - milieu];
    for (int i = 0; i < gauche.length; i++) {
        gauche[i] = valeurs[debut + i];
        compteur.affecter();
    }
    for (int i = 0; i < droite.length; i++) {
        droite[i] = valeurs[milieu + 1 + i];
        compteur.affecter();
    }
    int i = 0;
    int j = 0;
    int k = debut;
    while (i < gauche.length && j < droite.length) {
        compteur.comparer();
        if (gauche[i] <= droite[j]) {
            valeurs[k++] = gauche[i++];
        } else {
            valeurs[k++] = droite[j++];
        }
        compteur.affecter();
    }
    while (i < gauche.length) {
        valeurs[k++] = gauche[i++];
        compteur.affecter();
    }
    while (j < droite.length) {
        valeurs[k++] = droite[j++];
        compteur.affecter();
    }
}
```

## Rapide : le pivot qui partage

Le tri rapide choisit un pivot, place les petites valeurs à gauche et les grandes à droite, puis trie les deux côtés. En moyenne O(n log n), mais le choix du dernier élément comme pivot le met dans son pire cas O(n²) sur un tableau déjà trié.

```java
public static void rapide(int[] valeurs, Compteur compteur) {
    rapide(valeurs, 0, valeurs.length - 1, compteur);
}

private static void rapide(int[] valeurs, int debut, int fin, Compteur compteur) {
    if (debut >= fin) {
        return;
    }
    int pivot = partitionner(valeurs, debut, fin, compteur);
    rapide(valeurs, debut, pivot - 1, compteur);
    rapide(valeurs, pivot + 1, fin, compteur);
}

private static int partitionner(int[] valeurs, int debut, int fin, Compteur compteur) {
    int pivot = valeurs[fin];
    compteur.affecter();
    int i = debut - 1;
    for (int j = debut; j < fin; j++) {
        compteur.comparer();
        if (valeurs[j] <= pivot) {
            i++;
            int temporaire = valeurs[i];
            valeurs[i] = valeurs[j];
            valeurs[j] = temporaire;
            compteur.affecter(3);
        }
    }
    i++;
    int temporaire = valeurs[i];
    valeurs[i] = valeurs[fin];
    valeurs[fin] = temporaire;
    compteur.affecter(3);
    return i;
}
```

<div class="box clair" markdown="1">
Choisir un bon pivot

Un pivot aléatoire, ou la médiane de trois valeurs (première, milieu, dernière), rend le pire cas très improbable. Les bibliothèques Java vont plus loin : double pivot, seuils pour passer à l'insertion sur les petits tableaux, et protections contre les entrées adverses. Le tri rapide du livre est volontairement simple pour montrer le mécanisme.
</div>

## Les mesures

La démonstration trie des tableaux aléatoires de taille 1 000, 2 000 et 4 000, puis un tableau déjà trié de taille 2 000. Elle compte les comparaisons, pas les millisecondes :

```bash
demo tris
```

<p class="res">Résultat</p>

```text
comparaisons sur des tableaux aléatoires (graine 42)
    n | insertion | sélection |    fusion |   rapide
 1000 |    253081 |    499500 |      8682 |    10860
 2000 |    996913 |   1999000 |     19377 |    23514
 4000 |   3971946 |   7998000 |     42754 |    52341
tableau déjà trié, n=2000
insertion=1999 sélection=1999000 fusion=11088 rapide=1999000
le tri rapide choisit le dernier élément comme pivot : un tableau trié le met dans son pire cas
```

Quand n double, insertion et sélection quadruplent presque leurs comparaisons : ce sont des tris quadratiques. Fusion et rapide augmentent un peu plus que du double : ce sont des tris en n log n. Sur le tableau déjà trié, l'insertion est imbattable (une comparaison par élément), la sélection ne profite de rien, la fusion reste régulière, et le rapide s'effondre à deux millions de comparaisons : son pire cas.

<div class="box piege" markdown="1">
Le comparateur incohérent

Un `Comparator` doit être cohérent : si `a < b` et `b < c`, alors `a < c` ; `compare(a, b) == -compare(b, a)` ; et `compare(a, a) == 0`. Un comparateur qui soustrait deux entiers (`(a, b) -> a - b`) déborde sur des valeurs négatives et viole le contrat. Utilisez `Integer.compare(a, b)` ou `Comparator.comparing`. Un comparateur incohérent peut faire boucler ou échouer le tri, sans message clair.
</div>

<div class="box tp" markdown="1">
TP guidé : le contrat en pratique

1. Ajoutez un tri par insertion sur une liste de `Livre` triée par titre, puis par année ; vérifiez la stabilité en conservant l'ordre des titres égaux.
2. Remplacez le pivot du tri rapide par la médiane de trois et comparez les comparaisons sur le tableau trié.
3. Triez un tableau de 100 000 entiers avec `Arrays.sort` et avec votre tri fusion ; comparez les temps avec prudence, puis expliquez l'écart par les constantes et l'implémentation.
</div>

<div class="box exo" markdown="1">
Exercices

★ Pourquoi un tri doit-il rendre une permutation de l'entrée ? Donnez un exemple de tri qui perd des doublons.

★★ Un tableau est presque trié, sauf dix éléments déplacés. Quel tri choisir ? Justifiez par le nombre de comparaisons.

★★★ Le tri fusion est stable. Modifiez la fusion pour qu'elle ne le soit plus, puis trouvez un exemple de deux éléments égaux dont l'ordre change.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un tri doit trier, permuter, et si besoin être stable ou en place.
- Insertion : excellent sur presque trié, O(n²) au pire.
- Sélection : toujours O(n²), mais peu d'écritures.
- Fusion : O(n log n) garanti, stable, O(n) d'espace.
- Rapide : O(n log n) en moyenne, O(n²) au pire ; le pivot décide.
</div>

# Hachage : le temps constant qui n'en est pas {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- expliquer le rôle d'une fonction de hachage et d'un seau ;
- distinguer le cas moyen du pire cas ;
- respecter le contrat `equals`/`hashCode` ;
- lire un taux de charge et comprendre le redimensionnement.
</div>

## De la clé au seau

Une table de hachage transforme une clé en un indice de tableau. La fonction de hachage calcule un nombre, puis un modulo le ramène dans les bornes du tableau. Ranger `L-42` dans le seau 10 évite de parcourir les cent autres clés : on va directement au bon endroit.

Deux clés différentes peuvent tomber dans le même seau : c'est une **collision**. Le chaînage séparé stocke alors une petite liste dans chaque seau. Chercher une clé, c'est calculer son indice puis parcourir la chaîne de ce seau.

```java
public void put(K cle, V valeur) {
    int indice = indice(cle);
    int traverses = 0;
    for (Entree<K, V> entree = seaux[indice]; entree != null; entree = entree.suivant) {
        if (Objects.equals(entree.cle, cle)) {
            entree.valeur = valeur;
            return;
        }
        traverses++;
    }
    seaux[indice] = new Entree<>(cle, valeur, seaux[indice]);
    taille++;
    collisions += traverses;
    int longueur = 0;
    for (Entree<K, V> entree = seaux[indice]; entree != null; entree = entree.suivant) {
        longueur++;
    }
    plusLongueChaine = Math.max(plusLongueChaine, longueur);
}
```

Le `put` parcourt la chaîne pour remplacer une clé existante, sinon insère en tête. Le nombre de maillons traversés lors des insertions est compté comme collisions. La table du livre ne se redimensionne pas : elle veut rendre les collisions visibles.

## Mesurer les collisions

```bash
demo hachage
```

<p class="res">Résultat</p>

```text
100 clés, 16 seaux : taille=100 collisions=306 plus longue chaîne=10
L-42 -> 42
L-100 -> null
genres : roman=3 essai=2 poésie=1 bd=1
```

Cent clés dans seize seaux : la chaîne la plus longue contient dix éléments, et l'insertion a traversé 306 maillons au total. Une recherche réussie parcourt en moyenne une chaîne de longueur proche du **taux de charge** α = n / m = 100 / 16 = 6,25. Ce n'est pas O(1) au sens « une opération » : c'est O(1 + α) en moyenne. Pour retrouver un temps constant, il faut redimensionner quand α dépasse un seuil, typiquement 0,75.

Le dernier bloc compte les genres : `roman` apparaît trois fois, `essai` deux fois, `poésie` et `bd` une fois. La table de hachage est aussi un compteur : `put(genre, compte + 1)` remplace la valeur associée à la clé.

<div class="box clair" markdown="1">
Le contrat `equals` et `hashCode`

Deux objets égaux selon `equals` doivent avoir le même `hashCode`. Si vous redéfinissez l'un sans l'autre, une clé peut être stockée dans un seau et cherchée dans un autre : `get` renvoie `null` alors que la clé est présente. Un `hashCode` constant est correct mais catastrophique : toutes les clés tombent dans le même seau et la table devient une liste. Enfin, une clé modifiée après insertion change de seau : utilisez des clés immuables (`String`, `Integer`, `record` sans champ mutable).
</div>

<div class="box piege" markdown="1">
Le pire cas n'est pas théorique

Avec une fonction de hachage adversaire ou un `hashCode` constant, toutes les opérations deviennent O(n). Les bibliothèques modernes limitent ce risque (arbres dans les seaux, hachage aléatoire), mais votre propre table doit au minimum redimensionner et vérifier le contrat. Ne stockez pas des clés mutables dans une `HashMap`.
</div>

<div class="box tp" markdown="1">
TP guidé : rendre les collisions visibles

1. Modifiez la table pour redimensionner quand le taux de charge dépasse 0,75 ; réinitialisez les compteurs et comparez les collisions avec la table fixe.
2. Créez une classe `Livre` avec `equals` sur l'ISBN mais un `hashCode` constant, puis cherchez un livre : expliquez le résultat.
3. Comptez les occurrences des mots d'un titre avec une `HashMap<String, Integer>` et affichez les trois plus fréquents.
</div>

<div class="box exo" markdown="1">
Exercices

★ Pourquoi une table de 16 seaux avec 100 clés n'est-elle pas en O(1) strict ?

★★ Une classe redéfinit `equals` mais pas `hashCode`. Décrivez un scénario où `get` échoue.

★★★ Proposez une stratégie de redimensionnement (quand, comment, coût amorti) et expliquez pourquoi elle ne casse pas les recherches en cours.
</div>

<div class="box retenir" markdown="1">
À retenir

- Hachage : indice calculé, seau, chaîne en cas de collision.
- Coût moyen O(1 + α), pire cas O(n).
- Redimensionner quand α dépasse 0,75 garde les chaînes courtes.
- `equals` et `hashCode` vont ensemble ; les clés doivent être immuables.
</div>

# Arbres et tas : hiérarchies utiles {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- maintenir la propriété d'un arbre binaire de recherche ;
- relier la hauteur d'un arbre à son coût de recherche ;
- comprendre la représentation d'un tas dans un tableau ;
- choisir entre `TreeMap`, `PriorityQueue` et une structure maison.
</div>

## L'arbre binaire de recherche

Un arbre binaire de recherche (BST) range les petites valeurs à gauche et les grandes à droite. Pour chercher, on descend : à chaque nœud, une comparaison élimine un sous-arbre entier. Le coût est proportionnel à la **hauteur** de l'arbre, pas à son nombre de nœuds.

```java
public void inserer(T valeur) {
    if (racine == null) {
        racine = new Noeud<>(valeur);
        taille = 1;
        return;
    }
    Noeud<T> courant = racine;
    while (true) {
        int comparaison = valeur.compareTo(courant.valeur);
        if (comparaison == 0) {
            return;
        }
        if (comparaison < 0) {
            if (courant.gauche == null) {
                courant.gauche = new Noeud<>(valeur);
                taille++;
                return;
            }
            courant = courant.gauche;
        } else {
            if (courant.droit == null) {
                courant.droit = new Noeud<>(valeur);
                taille++;
                return;
            }
            courant = courant.droit;
        }
    }
}
```

Le parcours infixe (gauche, racine, droite) rend les valeurs dans l'ordre croissant. C'est la signature d'un BST correct.

```bash
demo arbre
```

<p class="res">Résultat</p>

```text
parcours infixe   : [1, 3, 4, 6, 7, 8, 10, 13, 14]
hauteur           : 4 (taille=9)
contient(6)       : true
contient(9)       : false
1000 valeurs triées : hauteur=1000
1000 valeurs mélangées : hauteur=27
```

Neuf valeurs donnent une hauteur de quatre. Mais mille valeurs insérées **dans l'ordre** donnent une hauteur de mille : chaque nouvelle valeur est plus grande que toutes les précédentes et descend à droite. L'arbre est une liste déguisée, et la recherche redevient O(n). Les mêmes mille valeurs mélangées donnent une hauteur de 27, proche de l'optimum logarithmique.

<div class="box clair" markdown="1">
Arbre équilibré

Un arbre est équilibré quand sa hauteur reste en O(log n). Les arbres rouge-noir et AVL réorganisent les nœuds après insertion pour garantir cette borne. `TreeMap` et `TreeSet` de Java sont des arbres rouge-noir : `get`, `put` et `containsKey` sont O(log n) dans le pire cas, et l'itération est triée. Un BST maison non équilibré n'offre pas cette garantie.
</div>

## Le tas : le minimum en tête

Un tas binaire minimal est un arbre presque complet : chaque nœud est plus petit que ses enfants, donc la racine est le minimum. Il se stocke dans un tableau sans références : pour l'indice i, les enfants sont en `2i + 1` et `2i + 2`, le parent en `(i - 1) / 2`.

```java
public void ajouter(int valeur) {
    if (taille == valeurs.length) {
        int[] plusGrand = new int[valeurs.length * 2];
        System.arraycopy(valeurs, 0, plusGrand, 0, taille);
        valeurs = plusGrand;
    }
    valeurs[taille] = valeur;
    remonter(taille++);
}
```

Après l'ajout, on **remonte** la nouvelle valeur tant qu'elle est plus petite que son parent. Après l'extraction du minimum, on place la dernière valeur à la racine et on la **descend** tant qu'un enfant est plus petit. Les deux opérations coûtent O(log n) ; lire le minimum coûte O(1).

```java
private void remonter(int indice) {
    while (indice > 0) {
        int parent = (indice - 1) / 2;
        if (valeurs[parent] <= valeurs[indice]) {
            return;
        }
        echanger(parent, indice);
        indice = parent;
    }
}
```

```bash
demo tas
```

<p class="res">Résultat</p>

```text
ajouter(7) -> sommet=7
ajouter(3) -> sommet=3
ajouter(9) -> sommet=3
ajouter(1) -> sommet=1
ajouter(5) -> sommet=1
ajouter(2) -> sommet=1
extractions       : 1 2 3 5 7 9
```

Le sommet reste le minimum après chaque ajout ; les extractions rendent les valeurs dans l'ordre croissant. Un tas n'est pas trié pour autant : seul le sommet est garanti.

<div class="box piege" markdown="1">
Un `PriorityQueue` n'est pas trié

L'itération sur une `PriorityQueue` Java ne rend pas les éléments dans l'ordre ; seul `peek` et `poll` respectent la priorité. Pour un tri complet, extrayez tous les éléments (`while (!file.isEmpty()) poll()`) ou utilisez un tri. De même, un `Comparator` incohérent casse la propriété du tas sans erreur immédiate.
</div>

<div class="box tp" markdown="1">
TP guidé : hauteur et priorité

1. Insérez les valeurs de 1 à 1 000 dans un BST dans l'ordre, puis dans un ordre mélangé ; comparez les hauteurs et le nombre de comparaisons d'une recherche.
2. Utilisez `TreeMap` pour les mêmes 1 000 valeurs et vérifiez que l'itération est triée.
3. Avec `PriorityQueue`, gardez les trois plus petits éléments d'un flux de 100 nombres sans tout trier.
</div>

<div class="box exo" markdown="1">
Exercices

★ Pourquoi la recherche dans un BST dépend-elle de la hauteur et non du nombre de nœuds ?

★★ Un BST contient 1 000 valeurs insérées dans l'ordre. Combien de comparaisons pour chercher la plus grande ? Comment éviter cette dégénérescence ?

★★★ Un tas de taille n permet d'extraire le minimum en O(log n). Décrivez un algorithme de tri par tas et sa complexité totale.
</div>

<div class="box retenir" markdown="1">
À retenir

- BST : ordre à gauche/à droite, parcours infixe trié, coût O(hauteur).
- Un arbre non équilibré peut devenir une liste ; `TreeMap` garantit O(log n).
- Tas : minimum en racine, ajout/extraction O(log n), lecture O(1).
- `PriorityQueue` ne s'itère pas dans l'ordre.
</div>

# Graphes : parcourir des dépendances {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- représenter un graphe par listes d'adjacence ;
- choisir BFS ou DFS selon la question ;
- produire un ordre topologique et détecter un cycle ;
- relier graphes, dépendances de modules et planification agile.
</div>

## Sommets et arcs

Un graphe est un ensemble de sommets reliés par des arcs. Une bibliothèque a ses propres dépendances : le catalogue précède les livres, les livres et les membres précèdent les emprunts, les emprunts précèdent les retards et les amendes. Un arc `A -> B` signifie « A doit être traité avant B » ou « B dépend de A ».

Les **listes d'adjacence** stockent pour chaque sommet la liste de ses voisins. Elles coûtent O(V + E) en mémoire, contre O(V²) pour une matrice, et conviennent aux graphes creux — le cas habituel des dépendances.

```java
Map<String, Set<String>> adjacence = new TreeMap<>();
adjacence.computeIfAbsent("catalogue", s -> new TreeSet<>()).add("livres");
```

Le `TreeMap` et le `TreeSet` rendent l'ordre des voisins déterministe : deux exécutions du livre donnent les mêmes parcours. Un `HashMap`/`HashSet` serait correct, mais l'ordre d'affichage varierait.

## BFS : explorer par niveaux

Le parcours en largeur (BFS) part d'un sommet, visite tous ses voisins, puis les voisins des voisins. Il utilise une **file**. Sur un graphe non pondéré, BFS trouve le plus court chemin en nombre d'arcs.

```java
public List<String> bfs(String depart) {
    verifier(depart);
    List<String> ordre = new ArrayList<>();
    Set<String> vus = new TreeSet<>();
    Deque<String> file = new ArrayDeque<>();
    file.add(depart);
    vus.add(depart);
    while (!file.isEmpty()) {
        String courant = file.remove();
        ordre.add(courant);
        for (String voisin : adjacence.get(courant)) {
            if (vus.add(voisin)) {
                file.add(voisin);
            }
        }
    }
    return ordre;
}
```

## DFS : descendre au plus profond

Le parcours en profondeur (DFS) suit un chemin jusqu'au bout avant de revenir. Il utilise une **pile** (ou la récursion). Il sert à détecter des cycles, à trier topologiquement et à explorer des composantes connexes.

Le DFS itératif du livre empile les voisins en ordre inverse pour les visiter dans l'ordre alphabétique. C'est un détail d'implémentation : un DFS récursif naturel donnerait un autre ordre.

## Tri topologique et cycle

Un ordre topologique range les sommets d'un graphe orienté acyclique (DAG) de telle sorte que chaque arc aille d'un sommet vers un sommet situé plus loin. L'algorithme de Kahn retire à répétition un sommet sans prédécesseur. S'il reste des sommets à la fin, c'est qu'un cycle les retient.

```java
public Optional<List<String>> ordreTopologique() {
    Map<String, Integer> degres = new TreeMap<>();
    for (String sommet : adjacence.keySet()) {
        degres.put(sommet, 0);
    }
    for (Set<String> voisins : adjacence.values()) {
        for (String voisin : voisins) {
            degres.merge(voisin, 1, Integer::sum);
        }
    }
    PriorityQueue<String> prets = new PriorityQueue<>();
    degres.forEach((sommet, degre) -> {
        if (degre == 0) {
            prets.add(sommet);
        }
    });
    List<String> ordre = new ArrayList<>();
    while (!prets.isEmpty()) {
        String courant = prets.remove();
        ordre.add(courant);
        for (String voisin : adjacence.get(courant)) {
            int reste = degres.merge(voisin, -1, Integer::sum);
            if (reste == 0) {
                prets.add(voisin);
            }
        }
    }
    return ordre.size() == adjacence.size() ? Optional.of(ordre) : Optional.empty();
}
```

La démonstration utilise le graphe des modules de la bibliothèque :

```bash
demo graphe
```

<p class="res">Résultat</p>

```text
sommets=6 arcs=7
BFS depuis catalogue : [catalogue, livres, membres, emprunts, amendes, retards]
DFS depuis catalogue : [catalogue, livres, emprunts, amendes, retards, membres]
ordre topologique    : [catalogue, livres, membres, emprunts, retards, amendes]
après amendes -> livres : cycle détecté, aucun ordre
```

BFS et DFS ne donnent pas le même ordre : BFS explore les deux voisins du catalogue avant de descendre, DFS suit `livres` jusqu'aux amendes avant de revenir à `membres`. L'ordre topologique, lui, respecte toutes les dépendances. Après l'ajout de l'arc `amendes -> livres`, un cycle apparaît et l'ordre devient impossible.

<div class="box piege" markdown="1">
Le sommet marqué trop tard

En BFS, marquez un sommet comme visité **quand vous l'enfilez**, pas quand vous le défilez. Sinon, deux voisins peuvent l'enfiler avant qu'il ne soit traité, et il apparaîtra deux fois. En DFS récursif, une pile trop profonde sur un graphe de plusieurs milliers de sommets peut provoquer `StackOverflowError` : la version itérative évite ce risque.
</div>

<div class="box tp" markdown="1">
TP guidé : le plan de lecture

1. Construisez un graphe de chapitres : `algorithmes -> structures`, `structures -> tris`, `tris -> recherche`, etc. Affichez un ordre topologique.
2. Ajoutez un arc qui crée un cycle et vérifiez que l'ordre devient vide.
3. Comparez BFS et DFS sur le même graphe et expliquez pourquoi ils ne répondent pas à la même question.
</div>

<div class="box exo" markdown="1">
Exercices

★ Pourquoi les listes d'adjacence sont-elles préférées à une matrice pour un graphe de dépendances ?

★★ BFS trouve le plus court chemin en nombre d'arcs. Que faut-il changer pour tenir compte de poids (durées, coûts) ?

★★★ Un graphe contient un cycle. Décrivez comment DFS le détecte avec trois couleurs (blanc, gris, noir).
</div>

<div class="box retenir" markdown="1">
À retenir

- Graphe = sommets + arcs ; listes d'adjacence en O(V + E).
- BFS utilise une file et explore par niveaux ; DFS utilise une pile et descend.
- Le tri topologique n'existe que sur un DAG ; un cycle le rend impossible.
- Marquer les sommets au bon moment évite les doublons et les boucles.
</div>

# Entretiens techniques : la méthode et huit exercices {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- structurer une réponse d'entretien avant d'écrire du code ;
- reconnaître les motifs classiques (deux pointeurs, fenêtre, pile, tas, parcours) ;
- analyser le coût et les cas limites à voix haute ;
- s'entraîner sur huit exercices corrigés par raisonnement.
</div>

## Ce que l'on évalue

Un entretien technique ne mesure pas seulement si le code compile. On observe la capacité à clarifier un énoncé, à proposer une première solution, à en estimer le coût, à la corriger, puis à la tester. Une solution parfaite mais muette passe pour fragile ; une solution simple, expliquée et testée inspire confiance.

La méthode tient en six temps :

1. **Clarifier** : taille des entrées, doublons, valeurs négatives, ordre, mémoire disponible.
2. **Exemplifier** : un petit cas nominal et un cas limite.
3. **Brute force** : proposer la solution évidente et sa complexité.
4. **Améliorer** : identifier le goulot (recherche répétée, tri, parcours) et choisir une structure.
5. **Coder** : noms clairs, invariants commentés seulement si nécessaires, pas de micro-optimisation prématurée.
6. **Tester** : cas vide, un élément, doublons, absence de solution.

| Motif | Structure ou technique | Exemples |
|---|---|---|
| Chercher une complémentarité | table de hachage | deux sommes, doublons |
| Respecter un ordre imbriqué | pile | parenthèses, expressions |
| Parcourir dans l'ordre | file | BFS, plus court chemin non pondéré |
| Explorer jusqu'au bout | pile, récursion | DFS, cycles |
| Garder les k meilleurs | tas | k plus fréquents, k plus proches |
| Réduire l'espace de recherche | dichotomie | version défectueuse, insertion |
| Ordonner des dépendances | tri topologique | plan de cours, build |

<div class="box clair" markdown="1">
Ces exercices sont rédigés, pas exécutés

Les huit énoncés ci-dessous et leurs corrigés de l'annexe A sont des **exercices d'entretien** : ils se travaillent sur papier ou dans un éditeur, mais ils ne font pas partie de la campagne `executer.py` et le livre n'en imprime aucune sortie. Les solutions sont du code de démonstration, pas des résultats de tests. Cette distinction est volontaire : un entretien se juge sur le raisonnement et la communication, pas sur la possibilité de lancer un `main`.
</div>

## Exercice 1 — Deux nombres pour une somme

On donne un tableau d'entiers `valeurs` et un entier `cible`. Rendez les indices de deux valeurs dont la somme vaut `cible`, ou `null` s'il n'existe pas de paire.

Exemple : `valeurs = [2, 7, 11, 15]`, `cible = 9` → `[0, 1]`.

La solution naïve teste toutes les paires en O(n²). En parcourant une fois, on peut demander : « ai-je déjà vu `cible - valeurs[i]` ? » Une table de hachage répond en O(1) moyen. Complexité attendue : O(n) en temps, O(n) en espace. Cas limites : doublons, même indice utilisé deux fois, aucune solution.

## Exercice 2 — Parenthèses valides

Une chaîne ne contient que `(`, `)`, `[`, `]`, `{`, `}`. Dites si elle est correctement parenthésée : chaque fermante correspond à la dernière ouvrante non fermée.

Exemple : `"{[()]}"` → vrai ; `"{[(])}"` → faux.

Une pile est la structure naturelle : on empile les ouvrantes, on dépile et compare à chaque fermante. Complexité O(n) en temps, O(n) en espace. Cas limites : chaîne vide, fermante seule, ouvrante non fermée.

## Exercice 3 — Inverser une liste chaînée

Étant donné la tête d'une liste simplement chaînée, rendez la tête de la liste inversée.

Exemple : `1 -> 2 -> 3` → `3 -> 2 -> 1`.

La solution itérative garde trois références : `precedent`, `courant`, `suivant`. À chaque étape, on retourne le pointeur du courant, puis on avance. Complexité O(n) en temps, O(1) en espace. La version récursive est élégante mais consomme O(n) de pile.

## Exercice 4 — Fusionner deux tableaux triés

On donne deux tableaux d'entiers triés. Rendez un tableau trié contenant tous leurs éléments.

Exemple : `[1, 4, 7]` et `[2, 3, 9]` → `[1, 2, 3, 4, 7, 9]`.

Deux pointeurs suffisent : on compare les têtes, on copie la plus petite, on avance. Complexité O(n + m) en temps, O(n + m) en espace pour le résultat. Cas limites : un tableau vide, doublons, tailles très différentes.

## Exercice 5 — Première mauvaise version

Les versions `1..n` d'un logiciel sont bonnes jusqu'à un point, puis toutes mauvaises. Une fonction `estMauvaise(version)` répond en O(1) et reste vraie après la première mauvaise. Trouvez la première mauvaise version.

Exemple : bonnes `1..4`, mauvaises `5..n` → 5.

La propriété est **monotone** : la dichotomie s'applique. On maintient `debut` et `fin` et on teste le milieu. Complexité O(log n) en temps, O(1) en espace. Cas limites : la première version est mauvaise, aucune ne l'est (selon le contrat).

## Exercice 6 — Les k éléments les plus fréquents

On donne un tableau d'entiers et un entier k. Rendez les k valeurs les plus fréquentes, dans un ordre quelconque.

Exemple : `[1, 1, 1, 2, 2, 3]`, `k = 2` → `[1, 2]`.

Deux étapes : compter les occurrences avec une table de hachage (O(n)), puis garder les k plus grands avec un **tas minimal** de taille k. Chaque insertion coûte O(log k), donc O(n log k) au total. Une alternative consiste à trier les fréquences en O(n log n), ou à utiliser des seaux de fréquence en O(n).

## Exercice 7 — Nombre d'îles

Une grille contient des `1` (terre) et des `0` (eau). Une île est un groupe de `1` reliés horizontalement ou verticalement. Comptez les îles.

Exemple : deux groupes séparés → 2.

Parcourez la grille. À chaque `1` non visité, incrémentez le compteur et lancez un DFS/BFS qui marque toute l'île. Chaque case est visitée un nombre constant de fois : O(lignes × colonnes) en temps, O(lignes × colonnes) en espace au pire pour la pile ou la file. Cas limites : grille vide, une seule case, île qui touche les bords.

## Exercice 8 — Plan de cours

On donne `n` cours et des prérequis `[a, b]` signifiant « b doit être suivi avant a ». Dites s'il existe un ordre valide et, si oui, rendez-en un.

Exemple : `n = 2`, prérequis `[[1, 0]]` → `[0, 1]`.

C'est un tri topologique. On calcule les degrés entrants, on met les cours sans prérequis dans une file, puis on retire les arcs. Si le nombre de cours traités est inférieur à n, un cycle existe. Complexité O(n + e) en temps et en espace. Cas limites : aucun prérequis, cycle, plusieurs ordres possibles.

<div class="box piege" markdown="1">
Le code avant la réflexion

Commencer à taper sans clarifier est le piège le plus courant. Demandez la taille des entrées : une solution O(n²) peut suffire pour n = 100 et échouer pour n = 10⁶. Demandez si les données sont triées, si les doublons comptent, si la mémoire est limitée. Un entretien se gagne autant par les questions que par la syntaxe.
</div>

<div class="box exo" markdown="1">
Exercices

★ Reprenez l'exercice 1 et écrivez les tests que vous feriez passer avant de coder.

★★ Pour l'exercice 6, comparez O(n log k) et O(n log n). Dans quels cas le tas change-t-il vraiment quelque chose ?

★★★ Pour l'exercice 8, expliquez pourquoi un ordre topologique peut ne pas être unique et comment obtenir l'ordre lexicographique.
</div>

<div class="box retenir" markdown="1">
À retenir

- Clarifier, exemplifier, proposer, améliorer, coder, tester.
- Le motif précède la structure : complémentarité, ordre, dépendance.
- Annoncer la complexité et les cas limites fait partie de la réponse.
- Les exercices de ce chapitre sont raisonnés, pas exécutés par l'atelier.
</div>

# Agilité : découper, estimer, livrer {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer Scrum et Kanban sans les opposer ;
- écrire une user story vérifiable ;
- estimer en points relatifs et éviter les fausses précisions ;
- choisir des indicateurs qui aident à décider.
</div>

## Pourquoi l'agilité

Un besoin change pendant qu'on le construit. Une spécification figée de six mois produit souvent une solution juste pour un problème qui n'existe plus. Les méthodes agiles répondent par des cycles courts, des livraisons fréquentes et des boucles de retour : on apprend en livrant, pas seulement en planifiant.

Agile n'est pas une absence de plan. C'est un plan **révisable** : un cap (le produit), des priorités (le backlog), et des engagements courts (le sprint) que l'équipe peut tenir et ajuster.

## Scrum en une page

| Élément | Rôle |
|---|---|
| Product Owner | porte la valeur, ordonne le backlog, clarifie les besoins |
| Scrum Master | facilite le cadre, lève les obstacles, protège l'équipe |
| Developers | conçoivent, construisent, testent et livrent l'incrément |
| Sprint | cycle court (souvent deux semaines) avec un objectif |
| Sprint Planning | choisit ce qui entre dans le sprint et comment le faire |
| Daily | synchronise, révèle les obstacles, pas un rapport au chef |
| Sprint Review | montre l'incrément aux parties prenantes et recueille du retour |
| Rétrospective | améliore la façon de travailler |
| Product Backlog | tout ce qui pourrait être fait, ordonné par valeur |
| Sprint Backlog | ce que l'équipe s'engage à faire pendant le sprint |
| Incrément | produit utilisable, conforme à la Definition of Done |

La **Definition of Done** est décisive : sans elle, « terminé » veut dire « le code compile » pour certains et « testé, documenté, déployable » pour d'autres. Une bonne DoD est vérifiable : tests automatisés verts, revue faite, documentation mise à jour, pas de défaut bloquant.

## Kanban : visualiser le flux

Kanban part du travail existant et l'améliore par petites touches. On visualise les étapes, on limite le travail en cours (WIP), on rend les règles explicites, et on mesure le flux.

| Colonne | WIP | Règle de passage |
|---|---:|---|
| À faire | — | priorisée par le Product Owner |
| En cours | 3 | un développeur ne prend pas une nouvelle carte si la colonne est pleine |
| En revue | 2 | revue demandée, tests verts |
| Terminé | — | Definition of Done respectée |

La limite de WIP n'est pas une bureaucratie : elle révèle les goulets. Si la revue est pleine, inutile de démarrer une nouvelle carte ; il faut aider à vider la revue. Le débit (throughput) et le temps de traversée (cycle time) disent la vérité mieux qu'un tableau de tâches à 100 % occupées.

<div class="box clair" markdown="1">
Little et les files d'attente

La loi de Little relie le nombre moyen d'éléments dans un système (L), leur arrivée moyenne (λ) et leur temps moyen de séjour (W) : L = λ × W. Si l'équipe termine 10 cartes par semaine et qu'il y a 20 cartes en cours, le temps moyen de traversée est de 2 semaines. Pour réduire W, on réduit L (le WIP) ou on augmente λ (le débit), pas en demandant à tout le monde d'aller plus vite.
</div>

## Écrire une user story

Une user story décrit un besoin du point de vue de l'utilisateur, pas une solution technique :

> En tant que bibliothécaire, je veux voir les emprunts en retard afin de relancer les membres concernés.

Les critères d'acceptation rendent la story vérifiable :

```gherkin
Étant donné un emprunt dont la date de retour est dépassée
Quand le bibliothécaire ouvre le tableau de bord
Alors l'emprunt apparaît dans la liste des retards
Et le nombre de jours de retard est affiché
```

**INVEST** résume les qualités d'une bonne story : Independent, Negotiable, Valuable, Estimable, Small, Testable. Une story trop grosse se découpe par parcours utilisateur, par règle métier ou par variante de données. « Gérer les emprunts » n'est pas une story ; « voir les retards », « relancer un membre », « prolonger un emprunt » en sont.

## Estimer sans mentir

L'estimation agile est **relative** : on compare une story à une story de référence, en points. Le planning poker fait converger l'équipe ; les écarts révèlent des incompréhensions, pas des mauvaises volontés. Les points ne sont pas des heures et ne se convertissent pas d'une équipe à l'autre.

| Points | Signification indicative |
|---:|---|
| 1 | petite modification connue, un fichier, un test |
| 2 | petite fonctionnalité, quelques cas |
| 3 | fonctionnalité moyenne, intégration légère |
| 5 | plusieurs composants, incertitude réelle |
| 8 | trop gros : à découper avant d'estimer |
| 13+ | épique ou spike, pas une story de sprint |

La **vélocité** (points terminés par sprint) sert à prévoir le prochain sprint, pas à juger les personnes. Une story qui dépasse 8 points cache souvent plusieurs stories. Un **spike** est une expérience limitée dans le temps pour réduire une incertitude technique ; il produit une réponse, pas un morceau de produit.

## Mesurer ce qui aide

| Indicateur | Question à laquelle il répond | Piège |
|---|---|---|
| Burndown | reste-t-il assez de temps dans le sprint ? | une courbe plate cache un travail non découpé |
| Burnup | la portée augmente-t-elle ? | comparer sans regarder le périmètre |
| Cumulative flow | où s'accumule le travail ? | colonnes trop larges, WIP non limité |
| Cycle time | combien de temps une carte met-elle à traverser ? | moyenne seule, sans percentiles |
| Throughput | combien de cartes terminées par période ? | compter des cartes non finies |
| Défauts échappés | quelle qualité perçoit l'utilisateur ? | ne compter que les tests internes |

<div class="box piege" markdown="1">
La vélocité comme objectif

Si la direction fixe « 40 points par sprint », l'équipe gonflera les estimations ou diluera la Definition of Done. La vélocité est un **résultat observé**, pas une cible. De même, un tableau Kanban sans limite de WIP n'est qu'un mur de post-it : il montre le travail, mais ne révèle pas les goulets et laisse chacun empiler des tâches.
</div>

<div class="box tp" markdown="1">
TP guidé : le prochain incrément

1. Écrivez trois stories pour la bibliothèque : voir les retards, relancer un membre, prolonger un emprunt. Ajoutez deux critères d'acceptation par story.
2. Découpez « prolonger un emprunt » en deux stories plus petites, chacune estimable en 5 points ou moins.
3. Dessinez un tableau Kanban avec des limites de WIP et simulez dix cartes : notez où elles s'accumulent.
4. Estimez les trois stories au planning poker avec un camarade ; discutez l'écart le plus fort.
</div>

<div class="box exo" markdown="1">
Exercices

★ Transformez « améliorer la bibliothèque » en une user story avec critères d'acceptation.

★★ Une story estimée 13 points contient trois règles métier indépendantes. Proposez un découpage et justifiez les estimations.

★★★ Une équipe a une vélocité de 30 points et 20 cartes en cours ; elle termine 10 cartes par semaine. Appliquez la loi de Little et proposez deux actions pour réduire le temps de traversée.
</div>

<div class="box retenir" markdown="1">
À retenir

- Agilité = cycles courts, retour réel, plan révisable.
- Scrum organise des rôles, des événements et des artefacts ; Kanban améliore le flux.
- Une story se vérifie par des critères d'acceptation et se découpe jusqu'à être estimable.
- Estimer en points relatifs ; ne pas transformer la vélocité en quota.
- Limiter le WIP révèle les goulets et réduit le temps de traversée.
</div>

# Corrigés des exercices et des entretiens {.annexe .a}

<div class="box clair" markdown="1">
Comment lire ces corrigés

Les réponses des chapitres sont des raisonnements. Les solutions d'entretien sont du code de démonstration, **non exécuté** par l'atelier : elles n'ont pas de sortie imprimée et ne prétendent pas remplacer une suite de tests. Le but est de montrer le raisonnement, la structure et l'analyse de coût.
</div>

## Chapitre 0

**★** `tab[500]` : O(1) ; recherche dans une liste non triée : O(n) ; dans une liste triée : O(log n) ; tri par insertion : O(n²) ; tri fusion : O(n log n).

**★★** Tableau déjà trié : une comparaison par élément, soit n - 1. Tableau à l'envers : chaque élément parcourt toute la partie triée, soit 1 + 2 + … + (n - 1) = n(n - 1)/2 comparaisons.

**★★★** Les recopies lors des doublements valent 1 + 2 + 4 + … + n/2 < n. Les n ajouts coûtent donc moins de 2n affectations, soit O(n) au total et O(1) amorti par ajout. Le pic de recopie existe, mais il est rare.

## Chapitre 1

**★** Un tableau calcule l'adresse de la case : `base + i × taille`. Une liste doit suivre i maillons depuis la tête.

**★★** Une liste chaînée pour les insertions en tête. Si on lit souvent le dernier élément, on garde une référence de queue (`LinkedList` le fait) ; sinon, un tableau dynamique redevient préférable pour les lectures.

**★★★** On peut marquer les cases supprimées (tombeau) et les réutiliser : suppression O(1), mais recherche et parcours doivent ignorer les tombeaux, et la mémoire se fragmente. Un compactage périodique rétablit la contiguïté en O(n).

## Chapitre 2

**★** Une pile restitue les actions dans l'ordre inverse. Pour annuler puis rétablir, on stocke l'action et son inverse (par exemple « ajouter le livre X » et « retirer le livre X »), dans deux piles : annulation et rétablissement.

**★★** Après deux retraits, le début est sur `c` (indice 2) et les cases 0 et 1 sont libres. `e` va en 0, `f` en 1 ; la file contient `[c, d, e, f]`, début 2, fin 2 (pleine).

**★★★** Empiler les caractères dans une pile et les enfiler dans une file, puis comparer les sorties : O(n) en temps et O(n) en espace. Une version à deux pointeurs fait O(n) en temps et O(1) en espace.

## Chapitre 3

**★** Le cas de base est `n <= 1`. Sans lui, l'appel `factorielle(n - 1)` continue indéfiniment jusqu'au débordement de pile.

**★★** Dans `fib(5)` naïf, `fib(2)` est appelé trois fois : une fois par le `fib(4)` de droite, et deux fois par les deux `fib(3)`.

**★★★**

```java
static int indiceInsertion(int[] t, int valeur) {
    int debut = 0, fin = t.length;
    while (debut < fin) {
        int milieu = debut + (fin - debut) / 2;
        if (t[milieu] < valeur) debut = milieu + 1; else fin = milieu;
    }
    return debut;
}
```

## Chapitre 4

**★** Un tri doit conserver toutes les valeurs : une permutation. Une implémentation qui range les éléments dans un `Set` perd les doublons.

**★★** Le tri par insertion : sur un tableau presque trié, chaque élément se déplace de quelques cases seulement, donc le coût est proche de O(n) ; le tri rapide ou la fusion feraient plus de travail inutile.

**★★★** Remplacer `gauche[i] <= droite[j]` par `gauche[i] < droite[j]` fait prendre la droite en cas d'égalité. Avec `gauche = [a1, a2]` et `droite = [a1']`, les deux `a1` peuvent changer d'ordre relatif : la stabilité est perdue.

## Chapitre 5

**★** α = 100/16 = 6,25 : les chaînes sont longues, et une recherche parcourt en moyenne plusieurs maillons. Le coût est O(1 + α), pas une constante indépendante de n.

**★★** `equals` dit que deux clés sont égales, mais `hashCode` les envoie dans deux seaux différents. `put` range la clé dans le seau A ; `get` calcule le seau B et ne la trouve pas.

**★★★** On redimensionne quand α dépasse 0,75 : allouer 2m seaux, réinsérer les n entrées (O(n)), puis échanger la référence. Le coût est amorti O(1) par insertion ; une recherche en cours doit utiliser l'ancienne table jusqu'à la fin de l'opération.

## Chapitre 6

**★** La recherche descend d'un niveau par comparaison ; le nombre de comparaisons est la profondeur du nœud, bornée par la hauteur. Un arbre de n nœuds peut avoir une hauteur n.

**★★** Chercher 1 000 dans l'arbre 1..1000 suit la chaîne droite : 1 000 comparaisons. Il faut équilibrer (arbre rouge-noir, AVL), insérer dans un ordre aléatoire, ou utiliser `TreeMap`.

**★★★** Construire un tas max en O(n), puis échanger la racine avec la dernière case, réduire la taille et descendre : n extractions en O(n log n). Le tri est en place, O(1) d'espace auxiliaire.

## Chapitre 7

**★** Un graphe de dépendances est creux : chaque module dépend de quelques autres. Les listes coûtent O(V + E), la matrice O(V²) et gaspille la mémoire.

**★★** Il faut un algorithme de plus court chemin pondéré : Dijkstra si les poids sont positifs, Bellman-Ford s'il y a des poids négatifs (sans cycle négatif accessible).

**★★★** Blanc : non découvert ; gris : en cours d'exploration (sur la pile DFS) ; noir : terminé. Un arc vers un sommet gris ferme un cycle.

## Chapitre 8 — solutions d'entretien

**1. Deux sommes**

```java
static int[] deuxSommes(int[] valeurs, int cible) {
    Map<Integer, Integer> vus = new HashMap<>();
    for (int i = 0; i < valeurs.length; i++) {
        int complement = cible - valeurs[i];
        if (vus.containsKey(complement)) return new int[]{vus.get(complement), i};
        vus.put(valeurs[i], i);
    }
    return null;
}
```

O(n) en temps, O(n) en espace. On teste le complément avant d'insérer pour ne pas utiliser deux fois le même indice.

**2. Parenthèses**

```java
static boolean valides(String texte) {
    Deque<Character> pile = new ArrayDeque<>();
    for (char c : texte.toCharArray()) {
        switch (c) {
            case '(', '[', '{' -> pile.push(c);
            case ')' -> { if (pile.isEmpty() || pile.pop() != '(') return false; }
            case ']' -> { if (pile.isEmpty() || pile.pop() != '[') return false; }
            case '}' -> { if (pile.isEmpty() || pile.pop() != '{') return false; }
            default -> { }
        }
    }
    return pile.isEmpty();
}
```

O(n) en temps, O(n) en espace.

**3. Inverser une liste**

```java
static Noeud inverser(Noeud tete) {
    Noeud precedent = null;
    Noeud courant = tete;
    while (courant != null) {
        Noeud suivant = courant.suivant;
        courant.suivant = precedent;
        precedent = courant;
        courant = suivant;
    }
    return precedent;
}
```

O(n) en temps, O(1) en espace.

**4. Fusion de deux tableaux triés**

```java
static int[] fusionner(int[] a, int[] b) {
    int[] resultat = new int[a.length + b.length];
    int i = 0, j = 0, k = 0;
    while (i < a.length && j < b.length) {
        resultat[k++] = a[i] <= b[j] ? a[i++] : b[j++];
    }
    while (i < a.length) resultat[k++] = a[i++];
    while (j < b.length) resultat[k++] = b[j++];
    return resultat;
}
```

O(n + m) en temps et en espace pour le résultat.

**5. Première mauvaise version**

```java
static int premiereMauvaise(int n, IntPredicate estMauvaise) {
    int debut = 1, fin = n;
    while (debut < fin) {
        int milieu = debut + (fin - debut) / 2;
        if (estMauvaise.test(milieu)) fin = milieu; else debut = milieu + 1;
    }
    return estMauvaise.test(debut) ? debut : -1;
}
```

O(log n) en temps, O(1) en espace. Le `-1` couvre le cas où aucune version n'est mauvaise.

**6. k plus fréquents**

```java
static List<Integer> plusFrequents(int[] valeurs, int k) {
    Map<Integer, Integer> comptes = new HashMap<>();
    for (int v : valeurs) comptes.merge(v, 1, Integer::sum);
    PriorityQueue<Map.Entry<Integer, Integer>> tas =
        new PriorityQueue<>(Comparator.comparingInt(Map.Entry::getValue));
    for (Map.Entry<Integer, Integer> e : comptes.entrySet()) {
        tas.add(e);
        if (tas.size() > k) tas.poll();
    }
    List<Integer> resultat = new ArrayList<>();
    while (!tas.isEmpty()) resultat.add(tas.poll().getKey());
    return resultat;
}
```

O(n log k) en temps, O(n) pour les comptes et O(k) pour le tas.

**7. Nombre d'îles**

```java
static int iles(char[][] grille) {
    int total = 0;
    for (int i = 0; i < grille.length; i++) {
        for (int j = 0; j < grille[0].length; j++) {
            if (grille[i][j] == '1') {
                total++;
                marquer(grille, i, j);
            }
        }
    }
    return total;
}

static void marquer(char[][] g, int i, int j) {
    if (i < 0 || j < 0 || i >= g.length || j >= g[0].length || g[i][j] != '1') return;
    g[i][j] = '0';
    marquer(g, i + 1, j);
    marquer(g, i - 1, j);
    marquer(g, i, j + 1);
    marquer(g, i, j - 1);
}
```

O(lignes × colonnes) en temps ; la pile de récursion peut atteindre la taille de l'île.

**8. Plan de cours**

```java
static int[] ordre(int n, int[][] prerequis) {
    List<List<Integer>> suivants = new ArrayList<>();
    int[] degres = new int[n];
    for (int i = 0; i < n; i++) suivants.add(new ArrayList<>());
    for (int[] p : prerequis) {
        suivants.get(p[1]).add(p[0]);
        degres[p[0]]++;
    }
    Deque<Integer> file = new ArrayDeque<>();
    for (int i = 0; i < n; i++) if (degres[i] == 0) file.add(i);
    int[] ordre = new int[n];
    int k = 0;
    while (!file.isEmpty()) {
        int cours = file.remove();
        ordre[k++] = cours;
        for (int suivant : suivants.get(cours)) {
            if (--degres[suivant] == 0) file.add(suivant);
        }
    }
    return k == n ? ordre : null;
}
```

O(n + e) en temps et en espace. `null` signale un cycle. Pour l'ordre lexicographique, remplacer `ArrayDeque` par une `PriorityQueue`.

## Chapitre 9

**★** « En tant que bibliothécaire, je veux voir la liste des emprunts en retard afin de relancer les membres. » Critères : la liste affiche le titre, le membre et les jours de retard ; un emprunt rendu disparaît ; la liste se met à jour au chargement.

**★★** Trois stories : « calculer les retards », « afficher la liste », « envoyer une relance ». Chacune a un parcours et des critères observables ; elles peuvent être estimées séparément (3, 2, 3 par exemple).

**★★★** L = 20 cartes, λ = 10 cartes/semaine, donc W = L/λ = 2 semaines. Deux actions : réduire le WIP (limiter les cartes en cours et finir avant de commencer) et augmenter le débit en supprimant un goulet (revue, attente de réponse, environnement instable).

# Aide-mémoire : complexité, collections, agilité {.annexe .b}

## Complexité des opérations

| Structure | Accès | Recherche | Insertion | Suppression |
|---|---|---|---|---|
| Tableau | O(1) | O(n) | O(n) | O(n) |
| `ArrayList` | O(1) | O(n) | O(1) amorti en fin | O(n) |
| `LinkedList` | O(n) | O(n) | O(1) en tête | O(1) en tête |
| `HashMap` | — | O(1) moyen | O(1) moyen | O(1) moyen |
| `TreeMap` | — | O(log n) | O(log n) | O(log n) |
| `PriorityQueue` | O(1) pour le sommet | O(n) | O(log n) | O(log n) pour le sommet |
| Tas binaire | O(1) sommet | O(n) | O(log n) | O(log n) sommet |
| BST équilibré | — | O(log n) | O(log n) | O(log n) |

## Complexités à reconnaître

| Forme | Complexité | Exemple |
|---|---|---|
| Accès direct, calcul | O(1) | `tab[i]`, `HashMap.get` |
| Division par deux | O(log n) | dichotomie, arbre équilibré |
| Un parcours | O(n) | recherche linéaire, BFS/DFS |
| Diviser puis fusionner | O(n log n) | tri fusion, tri rapide moyen |
| Deux boucles imbriquées | O(n²) | insertion, sélection, paires |
| Toutes les parties | O(2ⁿ) | Fibonacci naïf, sous-ensembles |

## Formules utiles

- 1 + 2 + … + n = n(n + 1)/2.
- 1 + 2 + 4 + … + 2ᵏ = 2ᵏ⁺¹ - 1.
- log₂(1 000) ≈ 10 ; log₂(1 000 000) ≈ 20.
- Loi de Little : L = λ × W.
- Taux de charge d'une table : α = n / m.
- Vélocité : points terminés par sprint, observés sur plusieurs sprints.

## Vocabulaire agile

| Terme | Définition courte |
|---|---|
| Backlog | liste ordonnée de ce qui pourrait être fait |
| Sprint | cycle court avec un objectif et un incrément |
| DoD | définition vérifiable de « terminé » |
| User story | besoin du point de vue utilisateur, avec critères |
| Story point | unité relative d'effort, propre à l'équipe |
| Spike | expérience limitée pour réduire une incertitude |
| WIP | travail en cours, à limiter |
| Cycle time | temps entre le début et la fin d'une carte |
| Throughput | nombre d'éléments terminés par période |
| Rétrospective | boucle d'amélioration de l'équipe |

# Sources {.annexe .c}

Ce tome n'a pas d'ouvrage de référence unique dans `Assets/` : il s'appuie sur la documentation officielle de Java et sur des références classiques d'algorithmique et d'agilité. Aucun texte, exemple ni jeu de données n'a été recopié.

- **OpenJDK 17 — API Java** : documentation de `java.util` (Collections, `ArrayList`, `LinkedList`, `HashMap`, `TreeMap`, `PriorityQueue`, `ArrayDeque`), `java.util.Arrays` et `java.util.Comparator`. Les complexités et les contrats cités viennent de cette documentation.
- **JUnit 5 — User Guide** : annotations, assertions et exécution des tests de l'atelier.
- **Thomas H. Cormen, Charles E. Leiserson, Ronald L. Rivest, Clifford Stein**, *Introduction to Algorithms*, 4ᵉ édition, MIT Press, 2022 : référence pour les structures, les tris et les graphes.
- **Robert Sedgewick, Kevin Wayne**, *Algorithms*, 4ᵉ édition, Addison-Wesley, 2011 : référence pour les parcours, les arbres et l'analyse empirique.
- **Ken Schwaber, Jeff Sutherland**, *The Scrum Guide*, 2020 : rôles, événements, artefacts et engagements de Scrum.
- **David J. Anderson**, *Kanban: Successful Evolutionary Change for Your Technology Business*, Blue Hole Press, 2010 : visualisation, WIP et flux.
- **Kent Beck et al.**, *Manifesto for Agile Software Development*, 2001 : valeurs et principes.
- **OpenJDK JMH** : outil de microbenchmark utilisé comme référence pour mesurer la performance sans les pièges de `System.nanoTime()`.

Les tomes de la série utilisés : *Core Java* (collections et récursivité), *SQL et Oracle* (index et plans, pour l'analogie avec les structures), *JPA approfondi* (entités et identifiants), *Spring Boot* (tests et API).


