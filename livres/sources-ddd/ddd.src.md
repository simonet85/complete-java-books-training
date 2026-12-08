% DDD et architecture hexagonale
<style>
/* propre au tome DDD : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.1pt; line-height: 1.28; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.3pt; line-height: 1.23; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
td:first-child code { white-space: nowrap; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">DDD et architecture<br>hexagonale</div>
  <div class="s">Value objects, agrégats, événements de domaine,<br>ports et adaptateurs, H2, HTTP, ArchUnit</div>
  <div class="rule"></div>
  <div class="m">Java 17 · Maven · H2 2.3 · Jackson 2.19 · ArchUnit 1.5<br>Projet fil rouge : la bibliothèque, refactorisée sans réécrire le métier</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le vingt-deuxième de la série. Les tomes précédents ont construit la bibliothèque, l'ont testée, déployée, sécurisée et observée. Le cœur du code est resté volontairement simple : un service, des collections, quelques règles. Ce tome-ci change de regard. Il ne rajoute pas une fonctionnalité ; il **déplace les responsabilités**. Les règles de prêt quittent le service pour habiter des objets qui les protègent. La base de données, le serveur HTTP et la ligne de commande deviennent des détails remplaçables autour d'un domaine qui ne les connaît pas.

C'est le programme du **Domain-Driven Design** (DDD) tactique et de l'**architecture hexagonale** : parler le langage du métier, délimiter des agrégats, publier des événements, puis relier ce cœur à l'extérieur par des **ports** et des **adaptateurs**. Le fil rouge reste la bibliothèque : livres, adhérents, emprunts, pénalités. Le code est un projet Java 17 autonome, sans Spring : Maven, H2, Jackson, `com.sun.net.httpserver` et ArchUnit. Cette sobriété est volontaire : les frontières se voient mieux quand aucun cadre ne les masque.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Des sorties réelles, pas des sorties idéales

Toutes les commandes du livre ont été exécutées sur l'atelier, et chaque bloc **Résultat** est leur sortie réelle : 34 tests passent, les scénarios mémoire et JDBC produisent les mêmes décisions, le serveur HTTP répond en JSON. Les identifiants `E-1`, `E-2` sont stables parce que la campagne repart d'une base vide et d'une horloge fixe. En revanche, les durées affichées par Maven varient ; elles ne sont pas reproduites ici.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Git Bash et Python 3 pour les scripts de campagne. Aucun serveur externe : H2 vit dans le processus, en mémoire pour les démonstrations et dans un fichier pour les essais libres. Une connexion Internet est nécessaire au premier lancement, pour télécharger les dépendances Maven.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Le domaine au centre</p>
<p><span class="n">1</span>L'atelier : du modèle anémique au modèle riche</p>
<p><span class="n">2</span>Langage ubiquitaire et value objects</p>
<p><span class="n">3</span>Entités, agrégats et invariants</p>
<p><span class="n">4</span>Services de domaine et événements</p>
<p class="tp-part">Relier le domaine au monde</p>
<p><span class="n">5</span>Cas d'usage et ports</p>
<p><span class="n">6</span>Adaptateurs secondaires : mémoire, JDBC, transactions</p>
<p><span class="n">7</span>Adaptateurs primaires : CLI et HTTP</p>
<p class="tp-part">Vérifier et refactoriser</p>
<p><span class="n">8</span>L'architecture par les tests</p>
<p><span class="n">9</span>Refactoriser pas à pas</p>
<p><span class="n">10</span>Campagne complète et bilan</p>
<p><span class="n">A</span>Corrigés des exercices</p>
<p><span class="n">B</span>Aide-mémoire : vocabulaire, ports, commandes</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

Le projet est dans `code/bibliotheque-ddd`. Il tient en 53 fichiers Java de production et 8 de test :

| Paquet | Contenu |
|---|---|
| `domaine` | value objects, agrégats `Livre`, `Adherent`, `Emprunt`, services `PolitiquePret` et `AttributionExemplaire`, événements |
| `application` | ports d'entrée (cas d'usage), ports de sortie (dépôts, horloge, bus, transaction), services applicatifs, vues |
| `adaptateurs` | trois sous-paquets : `memoire` (dépôts, horloge, bus), `jdbc` (schéma H2, SQL, transaction), `http` (serveur JSON) |
| `configuration` | `Assemblage` (composition root) et `Bibliotheque` (façade de ports) |
| `avant` | le service anémique du tome 20, conservé pour comparer |
| `Demo` | point d'entrée CLI, à la racine du paquet, hors des adaptateurs |

Trois commandes suffisent pour explorer : `./mvnw test` pour les 34 tests, `./mvnw -q exec:java -Dexec.args="aide"` pour la liste des démonstrations, et `python executer.py` pour rejouer toute la campagne et réécrire `sorties/`.

@@fig hexagone|Le domaine ne dépend de rien ; l'application orchestre ; les adaptateurs traduisent. La configuration assemble le tout et reste le seul endroit qui connaît les trois mondes.@@

</section>

# L'atelier : du modèle anémique au modèle riche {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- reconnaître les symptômes d'un **modèle anémique** et le coût qu'ils cachent ;
- distinguer les trois idées du DDD tactique : langage, agrégats, frontières ;
- situer le domaine, l'application et les adaptateurs dans l'hexagone ;
- compiler l'atelier et lire le premier bilan des tests.
</div>

<div class="box clair" markdown="1">
En clair

Un **modèle anémique** est un modèle où les classes ne portent que des données : des champs, des accesseurs, pas de règles. Toute la logique vit ailleurs, dans un service qui connaît les stockages, les dates, les quotas et les tarifs. Tant que l'application est petite, cela fonctionne. Dès qu'une deuxième entrée arrive — une API, un import, un test — les règles se dupliquent ou divergent. Le compilateur ne peut pas vous aider : un `Emprunt` sans règle accepte n'importe quelle date, et seul le service « sait » qu'il ne faut pas.
</div>

## Ce que l'atelier contient

@@cmd ch01/01-compilation@@

Les 53 fichiers de production couvrent le domaine, l'application, les adaptateurs, la configuration, la démonstration et le paquet `avant` conservé pour comparer. Aucune classe de domaine n'importe `java.sql`, `com.sun.net.httpserver` ou `com.fasterxml.jackson`. C'est la promesse que les chapitres suivants vont tenir et que le chapitre 8 vérifiera automatiquement.

@@cmd ch01/02-tests@@

Huit classes de test, 34 tests, zéro échec. Les tests se lisent comme des phrases : `unExemplaireUniqueNePretDeuxFois`, `lesDonneesSurviventAUneReouverture`, `leDomaineIgnoreLaTechnique`. Ce vocabulaire n'est pas décoratif : il fixe le comportement attendu avant de parler d'architecture.

## Les symptômes du modèle d'avant

Le paquet `avant` conserve le service du tome 20. Il n'est plus utilisé par l'application, seulement par la comparaison du chapitre 9. Regardons-le franchement.

@@cmd ch01/03-symptomes@@

Trois symptômes apparaissent. D'abord, les **règles sont des constantes globales** (`DUREE`, `MAX`) : impossible de donner un quota différent à un étudiant sans modifier le service. Ensuite, les **erreurs sont génériques** (`IllegalArgumentException`, `IllegalStateException`) : l'appelant ne peut pas distinguer un livre inconnu d'un quota atteint autrement qu'en lisant le message. Enfin, le service **connaît ses stockages** : les `Map` sont des champs privés, et remplacer la mémoire par une base demanderait de réécrire la classe.

Le modèle anémique n'est pas une faute morale. C'est un état transitoire normal. Le problème commence quand on veut faire évoluer les règles : chaque nouvelle contrainte doit être ajoutée au même endroit, et rien ne garantit qu'un autre chemin d'écriture la respecte.

## Trois idées, pas une couche de plus

Le DDD tactique tient ici en trois idées.

1. **Un langage ubiquitaire.** Le code parle comme le métier : `Isbn`, `AdherentId`, `Periode`, `Emprunt`, `Formule`. Un `String` qui contient un ISBN n'est pas un ISBN ; un `long` qui contient un numéro d'emprunt n'est pas un `EmpruntId`. Les types portent les contraintes.
2. **Des agrégats petits et cohérents.** Un agrégat est une frontière de cohérence : on le charge, on le modifie, on le sauvegarde entier. `Livre`, `Adherent` et `Emprunt` sont trois agrégats séparés ; `Emprunt` référence les deux autres par identité, pas par objet.
3. **Des frontières explicites.** Le domaine ne connaît ni HTTP ni SQL. L'application orchestre les cas d'usage et déclare ce dont elle a besoin sous forme de ports. Les adaptateurs traduisent entre le monde extérieur et ces ports.

L'architecture hexagonale est la conséquence de la troisième idée : si le domaine ne dépend de rien, alors les dépendances pointent vers lui. Le schéma du mode d'emploi le résume : à gauche les adaptateurs primaires (HTTP, CLI) qui **appellent** l'application ; à droite les adaptateurs secondaires (mémoire, JDBC) que l'application **appelle** ; au centre le domaine, qui ne sait rien des uns ni des autres. La configuration, elle, est le seul endroit autorisé à connaître tout le monde : c'est le **composition root**.

<div class="box piege" markdown="1">
DDD n'est pas « ajouter des dossiers »

Renommer `service` en `domaine` et déplacer des classes ne produit pas un modèle riche. Le critère est plus dur : peut-on construire un objet invalide ? Si `new Emprunt(...)` accepte une date de retour antérieure au début, le modèle est encore anémique, même dans un joli paquet. Un value object se vérifie par ses invariants, pas par son nom.
</div>

## Où lire quoi

Le parcours d'un emprunt traverse quatre zones. L'adaptateur HTTP reçoit un JSON et appelle le port `EmprunterLivre`. Le service `ServiceEmprunts` ouvre une unité de travail, charge le livre et l'adhérent par leurs dépôts, vérifie les règles avec `PolitiquePret` et `AttributionExemplaire`, puis demande à `Emprunt.ouvrir` de créer l'agrégat. Les dépôts enregistrent, la transaction valide, le bus publie les événements. Un refus lève `RegleMetierException` : la transaction est annulée et aucun événement n'est publié.

Cette carte suffit pour commencer. Chaque chapitre isole une pièce, la fait parler, puis la remet dans l'ensemble. Le chapitre 10 rejoue le parcours complet et vérifie les compteurs.

## Exercices

**★** Ouvrir `avant/ServiceAnemique.java` et lister trois règles qui devraient appartenir à un objet plutôt qu'au service.

**★★** Expliquer pourquoi `emprunter(String isbn, long idMembre, LocalDate date)` ne peut pas distinguer « livre inconnu » de « quota atteint » sans lire le message de l'exception.

**★★★** Proposer un quatrième symptôme du modèle anémique, observable dans un vrai projet, et expliquer comment un test le révélerait.

## Mini-projet

Ajouter à `Demo` une commande `avant` qui exécute le scénario du service anémique sur les mêmes données, puis comparer à la sortie de `memoire`. Le but n'est pas de réécrire le service : c'est d'observer, côte à côte, les décisions identiques et les informations perdues (code d'erreur, événements, quota par formule).

## À retenir

- Le modèle anémique met les règles hors des objets ; le modèle riche les met dedans.
- Trois idées : langage ubiquitaire, agrégats, frontières.
- Le domaine ne dépend d'aucune technique ; les adaptateurs dépendent de lui.
- 53 fichiers Java de production, 34 tests, une campagne reproductible.

# Langage ubiquitaire et value objects {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- transformer une chaîne en **value object** qui garantit sa validité ;
- comprendre l'égalité structurelle d'un `record` et son intérêt métier ;
- normaliser une saisie sans perdre l'information d'origine ;
- vérifier les value objects par des tests courts.
</div>

<div class="box clair" markdown="1">
En clair

Un **value object** est une valeur qui n'a pas d'identité propre : deux ISBN égaux sont le même ISBN, quel que soit l'objet qui les contient. Il est immuable, se compare par sa valeur et refuse de se construire invalide. En Java, un `record` fournit gratuitement l'immutabilité de surface, l'égalité et `toString` ; le constructeur compact ajoute les invariants. C'est le meilleur point de départ pour les petits types du domaine.
</div>

## Un ISBN n'est pas une chaîne

L'ISBN arrive avec des tirets, des espaces, parfois en minuscules. Le domaine veut une forme canonique : dix chiffres (ou treize), un `X` final possible pour l'ISBN-10. Le value object fait la normalisation **une fois**, à la construction.

@@frag java domaine/livre/Isbn.java|public record Isbn(String valeur)|public static Isbn de@@

Le constructeur compact s'exécute avant l'affectation des composants : il peut remplacer `valeur` par sa forme normalisée. Si la forme ne correspond pas, `RegleMetierException` porte un code stable (`ISBN_INVALIDE`) et un message lisible. L'appelant n'a pas à deviner : il peut réagir au code.

@@cmd ch02/01-isbn@@

La saisie `2-1234-5678-9` devient `2123456789` : dix chiffres, longueur 10. La saisie `123` est refusée avec le code `ISBN_INVALIDE`. Noter la différence avec un simple `String` : ici, **il est impossible d'obtenir un `Isbn` invalide**. Toute la suite du code peut supposer la forme canonique, sans revérifier.

## Les autres valeurs du domaine

Quatre types suivent le même principe.

| Type | Invariant | Conséquence |
|---|---|---|
| `AdherentId` | `[A-Z]-\d{3}`, normalisé en majuscules | `a-001` devient `A-001` |
| `EmpruntId` | entier strictement positif, affiché `E-<n>` | l'identifiant est comparable et trié |
| `Periode` | deux dates, fin ≥ début ; dimanche décalé au lundi | aucune période absurde |
| `Formule` | `STANDARD` ou `ETUDIANT`, quotas associés | le quota vient de la formule, pas d'une constante |

`Periode.de(debut, jours)` mérite un commentaire : si la date calculée tombe un dimanche, elle est décalée au lundi. Cette règle métier est invisible dans un service anémique qui ferait `date.plusDays(21)` directement. Ici, elle est nommée, testée et réutilisée.

<div class="box piege" markdown="1">
Value object ne veut pas dire petit objet

Un value object peut contenir plusieurs champs, comme `Periode`. Ce qui compte est l'**absence d'identité** et l'**immuabilité**. À l'inverse, une entité comme `Livre` a une identité (`Isbn`) et un cycle de vie : elle n'est pas un value object, même si elle est petite. Ne confondez pas la taille avec la nature.
</div>

## Les tests des valeurs

@@cmd ch02/02-tests-isbn@@

Quatre tests suffisent : normalisation, validité, refus, égalité. Ils sont rapides parce qu'ils ne touchent ni base ni serveur. C'est un effet direct du déplacement des règles : ce qui est dans le constructeur se teste sans infrastructure.

## Exercices

**★** Écrire un test qui vérifie que `new AdherentId(" a-001 ")` vaut `AdherentId.de("A-001")`.

**★★** Ajouter une validation de la clé de contrôle de l'ISBN-10 (somme pondérée modulo 11). Où placer le calcul : dans le constructeur ou dans une méthode statique `estValide` ? Justifier.

**★★★** Le genre d'un livre est aujourd'hui une `String`. Proposer un value object `Genre` (liste fermée ou normalisation), puis discuter le compromis avec un catalogue ouvert.

## Mini-projet

Créer `Cote` (indice de classement d'une bibliothèque, par exemple `R-ECO-004`) avec normalisation, validation et `Comparable`. L'utiliser dans `Livre` à la place d'un champ libre, et vérifier que le catalogue JDBC sérialise et relit la valeur sans perte.

## À retenir

- Un value object est immuable, sans identité, et refuse l'invalidité.
- Un `record` + constructeur compact couvre la majorité des cas.
- Normaliser à la construction évite de répéter les vérifications partout.
- Les tests de valeurs ne demandent aucune infrastructure.

# Entités, agrégats et invariants {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer une **entité** d'un value object ;
- définir la frontière d'un **agrégat** et la raison de sa petitesse ;
- protéger les transitions avec des fabriques et des méthodes métier ;
- lire un scénario de domaine sans base de données.
</div>

<div class="box clair" markdown="1">
En clair

Une **entité** a une identité qui traverse le temps : un emprunt `E-1` reste le même emprunt quand sa date de retour change. Un **agrégat** est un groupe d'objets qui doivent rester cohérents ensemble ; sa **racine** est le seul point d'entrée. La règle d'or : une transaction modifie un seul agrégat. `Emprunt` est un bon agrégat parce qu'il tient seul ses invariants : pas de double retour, date de retour valide, numéro d'exemplaire positif.
</div>

## Une entité qui protège ses transitions

@@frag java domaine/emprunt/Emprunt.java|public Emprunt rendre|public long joursDeRetard@@

Le constructeur est privé. On ne crée pas un `Emprunt` « à moitié » : on l'**ouvre** (`ouvrir`) ou on le **reconstitue** depuis la base (`reconstituer`). La différence est essentielle : `ouvrir` produit un événement `EmpruntOuvert`, `reconstituer` n'en produit aucun, car relire une ligne n'est pas un fait métier nouveau. De même, `rendre` renvoie une **nouvelle** instance : l'ancienne reste intacte, ce qui rend l'état précédent facile à comparer dans un test.

Les invariants visibles : numéro d'exemplaire ≥ 1, pas de double retour, date de retour non antérieure au début. Le retard est calculé dans l'agrégat (`ChronoUnit.DAYS`), pas dans le service. Le service ne fait que décider **quand** rendre ; l'agrégat décide **comment** le retard se calcule.

## La carte des agrégats

@@fig agregats|Trois racines séparées. Emprunt ne contient ni Livre ni Adherent : il garde leurs identifiants. Les services de domaine calculent ce qui dépend de plusieurs valeurs sans appartenir à une seule entité.@@

Cette petitesse a un prix et un bénéfice. Le prix : pour afficher un emprunt avec le titre du livre, il faut deux lectures. Le bénéfice : deux emprunts de livres différents ne se bloquent pas mutuellement, et la transaction reste courte. Un agrégat géant `Bibliotheque` qui contiendrait tous les livres et tous les adhérents serait un point de contention unique, impossible à charger partiellement.

## Le scénario de domaine, sans base

@@cmd ch03/01-domaine@@

Ce scénario ne touche ni H2 ni HTTP. Il construit un ISBN, une période de 21 jours, ouvre un emprunt, le rend avec un jour de retard, puis calcule les pénalités standard et étudiante. La sortie montre les événements produits par l'agrégat, pas par le service. C'est le signe que le comportement a bien migré dans le domaine.

@@cmd ch03/02-tests-agregats@@

Les tests d'agrégats vérifient les refus : email invalide, identifiant mal formé, période incohérente, double retour. Ils n'ont besoin d'aucun adaptateur. C'est le cœur de la pyramide des tests du tome 20, appliqué au domaine.

<div class="box piege" markdown="1">
Référencer par objet, ou par identité ?

Il est tentant de donner à `Emprunt` un champ `Livre livre`. Cela crée un graphe d'objets lourd à charger et brouille la frontière : modifier le livre depuis l'emprunt deviendrait possible. La règle de l'atelier est simple : **un agrégat référence les autres par identité**. Le service assemble les vues quand l'affichage a besoin des deux.
</div>

## Exercices

**★** Ajouter un invariant « un emprunt rendu ne peut pas être rendu une seconde fois » est déjà présent. Écrire le test qui le prouve et vérifier le code d'erreur.

**★★** Le numéro d'exemplaire est passé à `Emprunt.ouvrir`. Qui doit le calculer : le service, le livre ou l'emprunt ? Argumenter avec la notion de frontière d'agrégat.

**★★★** Proposer un agrégat `Reservation` qui référence un livre et un adhérent, avec une date d'expiration. Quels invariants tient-il seul ? Quelles règles exigent un service de domaine ?

## Mini-projet

Étendre `Adherent` avec une méthode `changerFormule(Formule)` qui refuse une formule nulle et renvoie une nouvelle instance. Ajouter le test, puis exposer l'opération dans `ServiceAdherents` sans casser l'inscription existante.

## À retenir

- Une entité a une identité ; un value object a une valeur.
- Un agrégat est une frontière de cohérence, pas un dessin de base de données.
- Fabrique `ouvrir`, méthode `rendre`, reconstruction `reconstituer` : trois intentions distinctes.
- Une transaction modifie un seul agrégat.

# Services de domaine et événements {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- repérer une règle qui ne peut pas vivre dans une seule entité ;
- écrire un **service de domaine** sans état et sans dépendance technique ;
- produire des **événements de domaine** depuis l'agrégat ;
- comprendre pourquoi les événements sont publiés après le commit.
</div>

<div class="box clair" markdown="1">
En clair

Un **service de domaine** porte une règle qui concerne plusieurs objets et ne possède pas d'état. `PolitiquePret` calcule une période, un quota et une pénalité à partir d'une formule ; `AttributionExemplaire` choisit le premier numéro libre parmi les exemplaires d'un livre. Ces règles ne sont ni dans `Emprunt` (qui ne connaît pas la formule) ni dans `Adherent` (qui ne connaît pas les emprunts en cours). Un **événement de domaine** est un fait passé, nommé au participe : `EmpruntOuvert`, `EmpruntRendu`. Il est produit par l'agrégat, puis publié par l'application.
</div>

## Deux services, aucune infrastructure

@@frag java domaine/service/PolitiquePret.java|public final class PolitiquePret|EOF@@

La classe n'a aucun champ. Elle pourrait être statique, mais une instance permet de l'injecter et de la remplacer dans un test sans variable globale. Les constantes sont nommées : `DUREE_JOURS`, `PENALITE_STANDARD`, `PENALITE_ETUDIANT`, `PLAFOND_ETUDIANT`. La règle « l'étudiant paie 0,20 € par jour, plafonné à 5 € » est lisible en une méthode, testable seule.

`AttributionExemplaire` suit le même modèle : on lui donne un livre et l'ensemble des numéros déjà pris, elle renvoie le premier libre ou lève `AUCUN_EXEMPLAIRE`. Le service applicatif ne connaît ni la boucle ni la règle de choix ; il appelle le domaine.

## Des événements qui racontent le métier

@@file java domaine/emprunt/EmpruntRendu.java@@

L'événement est un `record` immuable. Il implémente `EvenementDomaine` (`type`, `date`, `resume`) au travers de `EvenementEmprunt`. `resume()` produit la phrase lisible par le bus console ; `type()` donne le nom stable utilisé par les compteurs et les futurs consommateurs. Noter que l'événement contient `joursRetard`, calculé par l'agrégat : le consommateur n'a pas à refaire le calcul ni à relire la base.

`Emprunt.ouvrir` ajoute `EmpruntOuvert` à sa liste interne ; `Emprunt.rendre` renvoie une copie avec `EmpruntRendu`. La liste est exposée en lecture seule (`List.copyOf`). L'agrégat garde la trace de ce qui vient de se passer, sans savoir qui l'écoutera.

## Le scénario complet en mémoire

@@cmd ch04/01-memoire@@

La sortie raconte une histoire complète : Alice emprunte trois livres, le quatrième est refusé pour quota, Bob ne peut pas prendre l'exemplaire unique, Alice rend un livre avec un jour de retard, Bob emprunte à son tour, et le catalogue montre les disponibilités. Les lignes `ÉVÉNEMENT` viennent du `BusEvenementsConsole` ; leur ordre prouve que les événements sont publiés **après** l'enregistrement, dans l'ordre des cas d'usage.

Deux détails méritent l'attention. D'abord, les pénalités d'Alice valent 1,50 € : l'emprunt rendu compte un jour de retard (0,50 €) et les deux emprunts encore en cours, également échus au 29, comptent aussi (2 × 0,50 €). Ensuite, le refus `QUOTA_ATTEINT` n'émet aucun événement : un fait refusé n'est pas un fait accompli.

@@cmd ch04/02-tests-service@@

Les six tests du service vérifient les décisions et les effets de bord : un événement à l'ouverture, aucun événement après un refus, le quota standard, le retour tardif, l'adhérent inconnu, la disponibilité du catalogue.

<div class="box piege" markdown="1">
Publier avant le commit

Si le bus publie l'événement avant la validation de la transaction, un échec ultérieur laisse un événement orphelin : le monde extérieur croit qu'un emprunt existe alors que la base l'a annulé. Le code de `ServiceEmprunts` publie **après** `uniteDeTravail.executer(...)`. Cette garantie reste locale : un crash entre le commit et la publication perd l'événement. Le tome 21 corrige cela avec l'outbox transactionnelle ; ce tome-ci s'arrête à la frontière et le signale.
</div>

## Exercices

**★** Écrire un test de `PolitiquePret` qui vérifie le plafond étudiant à 40 jours de retard.

**★★** Ajouter un événement `AdherentDesactive`. Qui doit le produire : `Adherent.desactiver` ou le service ? Où le publier ?

**★★★** Le bus console imprime les événements dans l'ordre. Proposer un test qui vérifie l'ordre `EmpruntOuvert` puis `EmpruntRendu` sans dépendre de l'affichage.

## Mini-projet

Créer `AttributionExemplaireTest` avec deux cas : premier numéro libre quand l'exemplaire 1 est pris, et refus quand tous les numéros sont occupés. Ajouter au service une vérification que le numéro attribué n'est jamais réutilisé.

## À retenir

- Un service de domaine est sans état et sans infrastructure.
- Un événement de domaine est un fait passé, immuable, produit par l'agrégat.
- Les événements se publient après le commit, jamais avant.
- Un refus ne produit pas d'événement.

# Cas d'usage et ports {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- définir un **cas d'usage** comme une intention métier, pas comme une route HTTP ;
- séparer les ports d'entrée des ports de sortie ;
- écrire un service applicatif qui orchestre sans contenir de règle métier ;
- comprendre le rôle du **composition root**.
</div>

<div class="box clair" markdown="1">
En clair

Un **cas d'usage** répond à une intention : « inscrire un adhérent », « emprunter un livre », « rendre un livre », « consulter les emprunts ». Il ne parle ni de `POST`, ni de `200`, ni de table SQL. Dans l'hexagone, chaque cas d'usage est un **port d'entrée** : une interface que les adaptateurs primaires appellent. Ce dont le cas d'usage a besoin — dépôts, horloge, bus, transaction — est un **port de sortie** : une interface que les adaptateurs secondaires implémentent. Le service applicatif dépend des deux, mais seulement de leurs interfaces.
</div>

## Les ports, vus de l'application

@@file java application/port/entree/EmprunterLivre.java@@

Un port d'entrée contient une **commande** (les données de l'intention) et une méthode `executer`. La commande utilise les value objects du domaine : impossible d'appeler `EmprunterLivre` avec un ISBN non validé. Le résultat est une **vue** (`EmpruntVue`), pas l'agrégat : l'extérieur ne doit pas pouvoir modifier l'état interne.

@@file java application/port/sortie/DepotLivres.java@@

Les ports de sortie sont volontairement étroits. `parIsbnVerrouille` existe pour la concurrence : l'adaptateur JDBC y répond par un `SELECT ... FOR UPDATE`, l'adaptateur mémoire par une simple lecture. L'application ne sait pas comment le verrou est obtenu ; elle sait seulement qu'elle peut demander une lecture exclusive.

## L'orchestration

@@frag java application/service/ServiceEmprunts.java|public EmpruntVue executer(EmprunterLivre.Commande commande)|public EmpruntVue executer(RendreLivre.Commande commande)@@

La méthode tient en une vingtaine de lignes. Elle ouvre une unité de travail, charge le livre verrouillé et l'adhérent, vérifie l'activité, la disponibilité et le quota, demande au domaine d'attribuer un exemplaire et d'ouvrir l'emprunt, enregistre, puis renvoie la vue et les événements. Le `Resultat` interne transporte les deux ; la publication a lieu **après** la transaction. Aucune règle de prêt n'est écrite ici : les seuils viennent de `PolitiquePret`, le choix du numéro de `AttributionExemplaire`, la période de `Periode`.

@@fig parcours|Les huit étapes d'un emprunt réussi. Un refus à l'étape 5 annule la transaction : les étapes 7 et 8 n'ont pas lieu, et le client reçoit un code métier.@@

## La composition

@@cmd ch05/01-ports@@

Trois ports d'entrée, sept ports de sortie. Ce déséquilibre est normal : l'extérieur demande peu de choses, l'application a besoin de beaucoup de détails pour travailler. Chaque port de sortie a au moins deux implémentations (mémoire et JDBC), sauf le bus, qui a aussi une version console pour les démonstrations.

@@cmd ch05/02-composition@@

`Bibliotheque` expose uniquement des ports et quelques lectures utiles à la démonstration (`livres()`, `horloge()`, `connexion()`). Aucun adaptateur concret n'apparaît dans sa signature. `Assemblage` est le seul endroit qui instancie les classes techniques ; c'est là que l'on choisit mémoire ou JDBC, horloge fixe ou réglable, bus console ou silencieux.

<div class="box piege" markdown="1">
Un cas d'usage n'est pas un contrôleur

Mettre la validation du JSON, le statut HTTP et l'appel au dépôt dans la même classe est pratique à court terme, mais rend le cas d'usage intestable sans serveur et impossible à réutiliser depuis la CLI. La frontière est simple : l'adaptateur traduit le protocole ; le cas d'usage décide ; le domaine applique les règles. Si une méthode de service mentionne `HttpExchange` ou `ResultSet`, la frontière est franchie.
</div>

## Les tests de l'application

@@cmd ch05/03-tests@@

La suite complète passe en une quinzaine de secondes. Les tests applicatifs utilisent les adaptateurs mémoire et une horloge réglable : aucun serveur, aucune base. Les tests JDBC et HTTP sont séparés, ce qui permet de savoir immédiatement quelle frontière a cassé.

## Exercices

**★** Ajouter un port d'entrée `DesactiverAdherent` avec sa commande et sa vue, puis l'implémenter dans `ServiceAdherents`.

**★★** Le port `DepotEmprunts` expose `actifsPour(Isbn)` et `actifsPour(AdherentId)`. Expliquer pourquoi ce sont deux méthodes plutôt qu'une méthode `pour(Objet)`.

**★★★** Concevoir un port de sortie `Notifications` et un adaptateur console. Où publier la notification : dans le domaine, dans le service applicatif ou dans un abonné au bus ? Discuter.

## Mini-projet

Écrire un test d'architecture « l'application ne dépend pas des adaptateurs » avant d'ajouter un adaptateur de notification. Vérifier que le test échoue si le service importe directement la classe console, puis corriger.

## À retenir

- Un cas d'usage est une intention métier, pas une route.
- Les ports d'entrée reçoivent des commandes, les ports de sortie exposent des besoins.
- Le service applicatif orchestre ; les règles restent dans le domaine.
- Le composition root est le seul endroit qui connaît les implémentations.

# Adaptateurs secondaires : mémoire, JDBC, transactions {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- implémenter les mêmes ports avec deux supports différents ;
- comparer les décisions de la mémoire et de H2 sur un scénario identique ;
- comprendre le rôle de l'**unité de travail** et du verrou `FOR UPDATE` ;
- vérifier la persistance par un redémarrage.
</div>

<div class="box clair" markdown="1">
En clair

Un **adaptateur secondaire** est une implémentation technique d'un port de sortie. L'adaptateur mémoire stocke dans des `LinkedHashMap` et sert aux démonstrations et aux tests rapides. L'adaptateur JDBC traduit les agrégats en lignes H2 et les lignes en agrégats. Les deux doivent produire les **mêmes décisions** sur le même scénario ; seule la durabilité change. L'**unité de travail** délimite la transaction : elle commence avant les lectures, valide après les écritures, annule sur exception métier.
</div>

## Le même scénario, deux supports

@@cmd ch06/01-jdbc@@

Cette sortie est identique, décision pour décision, à celle du chapitre 4 : mêmes quotas, même refus, mêmes événements, mêmes pénalités. Les identifiants `E-1` à `E-4` sont fournis par une séquence H2 qui repart de 1 à chaque campagne. C'est la preuve que le domaine ne dépend pas du support : seule l'implémentation des ports a changé.

@@cmd ch06/02-etat@@

L'état des tables montre la traduction : `livre.exemplaires` conserve le nombre d'exemplaires, `adherent.formule` conserve la formule en majuscules, `emprunt` porte les dates et le `retour` nul tant que l'emprunt est en cours. Le numéro d'exemplaire est une colonne, pas une référence à une table `exemplaire` : l'agrégat `Livre` ne modélise pas chaque exemplaire séparément, seulement leur nombre.

## Transaction et verrou

@@frag java adaptateurs/jdbc/UniteDeTravailJdbc.java|public final class UniteDeTravailJdbc|EOF@@

L'unité de travail sauvegarde l'état d'auto-commit, le désactive, exécute le travail, valide, puis restaure l'état. Toute `RuntimeException` provoque un `rollback`. Comme `RegleMetierException` est une `RuntimeException`, un refus métier annule bien les écritures déjà faites dans la même unité.

@@cmd ch06/04-transaction@@

Le verrou pessimiste est demandé sur la ligne du livre. Deux emprunts concurrents du même ISBN se sérialisent : le second attend le commit du premier, puis relit la disponibilité à jour. Le verrou est volontairement posé sur `livre`, pas sur `emprunt` : la ressource disputée est l'exemplaire, et la ligne du livre est le point de rendez-vous naturel.

@@cmd ch06/03-tests-jdbc@@

Quatre tests couvrent la séquence d'identifiants, la séparation actifs/historique, le rollback sur erreur métier et la survie des données à une réouverture. Le dernier ouvre une base fichier, ferme la bibliothèque, en rouvre une seconde et vérifie que l'emprunt est toujours en cours.

<div class="box piege" markdown="1">
Le verrou ne remplace pas la règle

`FOR UPDATE` empêche deux transactions de lire la même ligne en même temps ; il ne dit pas si un emprunt est autorisé. La règle reste dans le service et le domaine. Si vous déplacez la vérification de disponibilité dans le SQL (`WHERE exemplaires > (SELECT ...)`), vous dupliquez la règle et vous la rendez invisible aux tests unitaires. Le verrou protège la lecture ; le domaine décide.
</div>

## Exercices

**★** Lancer `jdbc` deux fois de suite sans `remise-a-zero.sh`. Que deviennent les identifiants ? Expliquer pourquoi la démonstration supprime la base avant de commencer.

**★★** Ajouter un index sur `emprunt(adherent_id, retour)` et vérifier son utilité avec `EXPLAIN`. Le schéma actuel a déjà un index sur `(isbn, retour)` : pourquoi ?

**★★★** Implémenter un adaptateur secondaire `DepotLivresJson` qui écrit un fichier JSON. Quels tests de `DepotJdbcTest` peuvent être réutilisés tels quels ?

## Mini-projet

Écrire un test qui démarre deux threads, tente d'emprunter le même ISBN avec deux adhérents, et vérifie qu'un seul emprunt est créé. Le test doit utiliser une base H2 en mémoire et le verrou réel, pas l'adaptateur mémoire.

## À retenir

- Deux adaptateurs, un seul contrat : les décisions doivent être identiques.
- L'unité de travail délimite la transaction et annule sur exception métier.
- `SELECT ... FOR UPDATE` sérialise l'accès à la ressource disputée.
- La persistance se vérifie par une réouverture, pas par une capture d'écran.

# Adaptateurs primaires : CLI et HTTP {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- exposer les mêmes cas d'usage en ligne de commande et en HTTP ;
- traduire les erreurs métier en statuts sans fuiter la technique dans le domaine ;
- vérifier le serveur par de vraies requêtes `curl` ;
- garder l'adaptateur mince : aucune règle métier.
</div>

<div class="box clair" markdown="1">
En clair

Un **adaptateur primaire** traduit un protocole extérieur en appel de cas d'usage. La ligne de commande lit des arguments et imprime du texte ; le serveur HTTP lit du JSON et écrit du JSON. Tous deux appellent les mêmes ports : `inscrire`, `emprunter`, `rendre`, `consulter`. Si le comportement diffère entre les deux, c'est un bug d'adaptateur, pas une variante métier.
</div>

## La ligne de commande

@@cmd ch07/01-cli@@

Chaque commande est un scénario réel, pas une maquette. `Demo` vit à la racine du paquet, hors des adaptateurs : c'est le **composition root** de la ligne de commande. Il connaît `Assemblage`, mais les adaptateurs eux-mêmes ne le connaissent pas. Le chapitre 8 explique pourquoi ce détail a son importance pour la règle de dépendance.

## Le serveur HTTP

@@cmd ch07/02-http@@

Le catalogue est trié par ISBN, les dates sont au format ISO, les identifiants sont des chaînes (`A-001`, `E-1`) et les refus portent un code stable. Le second emprunt renvoie `409` avec `INDISPONIBLE` : le statut est choisi par l'adaptateur à partir du code métier, pas par le domaine.

La branche `POST /emprunts` tient en quatre lignes : lire le JSON, appeler le port, sérialiser la réponse.

@@frag java adaptateurs/http/ServeurHttpBibliotheque.java|EmpruntJson corps = lire(echange, EmpruntJson.class)|envoyer(echange, 201, EmpruntReponse.de(vue))@@

Le routage est une suite de conditions lisibles. Chaque branche traduit le corps JSON, appelle un port, sérialise une réponse. Aucune règle de quota, de date ou de disponibilité n'apparaît ici. Les records de réponse (`AdherentReponse`, `EmpruntReponse`, `Disponibilite`, `Erreur`, `Penalites`) évitent de sérialiser directement les value objects en `{"valeur": ...}` : l'adaptateur choisit la forme du contrat public.

<div class="box piege" markdown="1">
Le statut HTTP n'est pas une règle métier

`INDISPONIBLE` pourrait renvoyer `400`, `409` ou `422` selon votre contrat d'API. C'est une décision de **protocole**, révisable sans toucher au domaine. En revanche, la distinction entre « livre introuvable » (`404`) et « quota atteint » (`409`) doit rester stable : les clients s'y fient. Le mapping est centralisé dans `statut(String)`, ce qui rend la convention visible et testable.
</div>

## Les tests de l'adaptateur

@@cmd ch07/03-tests-http@@

Quatre tests démarrent un serveur éphémère et vérifient statuts et corps avec `HttpClient` : chemin nominal, conflit, retour tardif, route inconnue. Le serveur est fermé après chaque test.

## Exercices

**★** Ajouter `GET /adherents/{id}` qui renvoie l'adhérent. Quel port étendre ?

**★★** Le serveur répond `500` sur une exception inattendue. Proposer un test qui provoque cette branche sans exposer de détail interne dans la réponse.

**★★★** Comparer les sorties de `memoire` et de `http` pour le même scénario. Quelles informations sont présentes dans l'une et absentes de l'autre ? Est-ce un problème de domaine ou de contrat ?

## Mini-projet

Ajouter une commande CLI `http-check` : démarrer le serveur sur un port libre, envoyer trois requêtes avec `HttpClient`, vérifier les statuts, arrêter. Ce test de fumée s'exécute sans `curl`.

## À retenir

- Les adaptateurs primaires traduisent un protocole ; ils ne décident pas.
- CLI et HTTP appellent les mêmes ports, avec les mêmes commandes.
- Les codes métier deviennent des statuts HTTP dans l'adaptateur.
- Un port éphémère rend les tests HTTP parallélisables.

# L'architecture par les tests {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- exprimer la règle de dépendance comme un **test automatique** ;
- écrire des règles ArchUnit lisibles et ciblées ;
- détecter un cycle de paquets avant qu'il ne devienne une dette ;
- comprendre pourquoi le composition root vit hors des adaptateurs.
</div>

<div class="box clair" markdown="1">
En clair

Une architecture qui n'est pas vérifiée se dégrade : un import `java.sql` dans le domaine, un `new DepotJdbc` dans un service, et la frontière disparaît sans que personne ne le remarque. **ArchUnit** analyse les dépendances compilées et fait échouer la suite de tests si une règle est violée. Ce n'est pas de la documentation : c'est un garde-fou exécuté à chaque build.
</div>

## Quatre règles

@@file java src/test/java/fr/exemple/bibliotheque/ArchitectureTest.java@@

Les quatre règles se lisent presque comme des phrases. Le domaine n'importe ni l'application, ni les adaptateurs, ni la configuration. L'application n'importe ni les adaptateurs, ni la configuration. Les adaptateurs n'importent pas la configuration. Enfin, les paquets de premier niveau ne forment pas de cycle.

@@cmd ch08/01-archunit@@

@@cmd ch08/02-regles@@

La quatrième règle mérite une explication. `slices().matching("fr.exemple.bibliotheque.(*)..")` découpe le code par paquet de premier niveau (`domaine`, `application`, `adaptateurs`, `configuration`, `avant`) et vérifie qu'aucun cycle n'existe entre ces tranches. Un cycle signifie qu'on ne peut plus comprendre ni remplacer une partie sans l'autre.

@@fig dependances|Les dépendances descendent vers le domaine. La configuration est la seule à connaître les trois couches ; elle est appelée par le point d'entrée, pas par les adaptateurs.@@

<div class="box piege" markdown="1">
Le test qui a changé le code

Dans un premier jet, `Demo` vivait dans `adaptateurs.cli`. Il dépendait de `configuration`, qui dépend elle-même des adaptateurs mémoire et JDBC : un cycle `adaptateurs → configuration → adaptateurs`. La règle de cycles a échoué. La correction n'a pas été d'exclure le paquet de la règle, mais de **déplacer `Demo` à la racine** : un composition root n'est pas un adaptateur. C'est exactement le comportement attendu d'un test d'architecture : il révèle une erreur de conception, pas seulement une erreur de style.
</div>

## Ce que le test ne prouve pas

ArchUnit lit les **imports** et les appels compilés. Il ne prouve pas que le serveur HTTP n'appelle pas la base en cachette par réflexion, ni que les transactions sont correctes, ni que le domaine est bien modélisé. Il garantit une chose précise : les dépendances autorisées sont les seules présentes. C'est déjà beaucoup, car c'est la propriété la plus facile à perdre sans s'en apercevoir.

## Exercices

**★** Ajouter une règle « les vues de l'application ne dépendent pas des adaptateurs ». Vérifier qu'elle passe.

**★★** Écrire une règle qui interdit `java.sql` dans `domaine` et `application`. La règle actuelle l'implique-t-elle déjà ? Pourquoi est-il utile de l'écrire quand même ?

**★★★** Proposer une règle qui vérifie que chaque port de sortie a au moins deux implémentations. Est-ce exprimable directement avec ArchUnit ? Sinon, comment le tester autrement ?

## Mini-projet

Créer un paquet `fr.exemple.bibliotheque.export` qui dépend de `application.port.entree` uniquement, et ajouter une règle ArchUnit qui interdit à ce paquet de dépendre du domaine autrement que par les commandes et les vues. Itérer jusqu'à ce que la règle et le code soient d'accord.

## À retenir

- Une frontière non testée finit par être franchie.
- ArchUnit transforme la règle de dépendance en test de build.
- Un cycle de paquets est un symptôme de conception, pas un détail.
- Le composition root vit à la racine, pas dans un adaptateur.

# Refactoriser pas à pas {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- découper un refactor en étapes qui gardent les tests verts ;
- comparer le service anémique et le modèle riche sur des mesures simples ;
- déplacer une règle sans changer son comportement ;
- éviter le « big bang » et les réécritures parallèles.
</div>

<div class="box clair" markdown="1">
En clair

Refactoriser n'est pas réécrire. On part d'un code qui marche, on déplace une responsabilité à la fois, et on vérifie après chaque déplacement que le comportement est inchangé. Le service anémique du tome 20 sert de point de départ ; le modèle riche de ce tome sert d'arrivée. Entre les deux, sept étapes, chacune accompagnée de tests.
</div>

## Le point de départ

@@cmd ch09/01-avant@@

Le service tient en 76 lignes, les trois porteurs de données en 27. Les règles sont visibles dans les `if`, les constantes sont globales, les erreurs sont génériques. Ce code n'est pas mauvais : il est **condensé**. Tout ce qui pourrait varier (formule, durée, tarif) est au même endroit, et rien ne sépare ce qui décide de ce qui stocke.

## Les sept étapes

1. **Extraire les valeurs.** Créer `Isbn`, `AdherentId`, `EmpruntId`, `Periode`, `Formule`. Les constructeurs valident. Les tests de valeurs arrivent en même temps.
2. **Extraire les agrégats.** Créer `Livre`, `Adherent`, `Emprunt` avec constructeur privé, fabriques et méthodes métier. Déplacer les invariants des `if` du service vers les constructeurs et les transitions.
3. **Extraire les services de domaine.** Sortir la durée, le quota, la pénalité et le choix d'exemplaire dans `PolitiquePret` et `AttributionExemplaire`.
4. **Définir les ports.** Écrire les interfaces d'entrée et de sortie, les commandes et les vues. Le service applicatif devient un orchestrateur.
5. **Écrire les adaptateurs mémoire.** Ils permettent de faire passer les tests applicatifs avant de toucher à la base.
6. **Écrire les adaptateurs JDBC.** Reproduire les mêmes décisions, ajouter la transaction et le verrou.
7. **Ajouter les tests d'architecture et la campagne.** Vérifier les frontières, rejouer les scénarios, comparer les sorties.

À chaque étape, la suite complète doit rester verte. Si un test échoue, c'est le déplacement qui est en cause, pas le comportement : on corrige le déplacement.

## Ce que le refactor a produit

@@cmd ch09/02-apres@@

Le domaine et l'application totalisent 30 fichiers et 876 lignes ; les adaptateurs 16 fichiers et 853 lignes ; la configuration 2 fichiers et 184 lignes. Ces nombres ne mesurent pas la qualité, mais ils montrent la répartition : la technique (adaptateurs + configuration) pèse autant que le métier (domaine + application). C'est sain : le métier est petit et stable, la technique est variée et remplaçable.

La comparaison avec l'avant est plus parlante en termes de **responsabilités** qu'en lignes. Avant : un service connaît les stockages, les règles, les erreurs et les dates. Après : le domaine connaît les règles et les invariants ; l'application connaît l'orchestration ; les adaptateurs connaissent les protocoles ; la configuration connaît tout le monde. Chaque classe a une raison de changer, et une seule.

## La suite complète

@@cmd ch09/03-tests@@

34 tests, zéro échec. Les tests ont été écrits pendant le refactor, pas après : ils ont servi de filet. Les tests de valeur et d'agrégat sont apparus avec les classes ; les tests applicatifs avec les ports ; les tests JDBC avec les adaptateurs ; les tests HTTP avec le serveur ; les tests d'architecture à la fin, pour verrouiller l'ensemble.

<div class="box piege" markdown="1">
Réécrire en parallèle

La tentation est de créer `nouveau/` à côté de l'ancien, de tout réécrire, puis de basculer. En pratique, les deux versions divergent, les correctifs sont appliqués à une seule, et la bascule n'arrive jamais. Le refactor incrémental a un coût : il faut accepter des états intermédiaires imparfaits, avec des adaptateurs incomplets. En échange, chaque étape est vérifiable et réversible.
</div>

## Exercices

**★** Rejouer les sept étapes sur un petit service de votre choix et noter, à chaque étape, le test qui prouve que le comportement est inchangé.

**★★** Le service anémique utilise `MAX = 3` pour tous les adhérents. Montrer, par un test, que le modèle riche donne 5 emprunts à un étudiant et 3 à un standard.

**★★★** Proposer une huitième étape : extraire les notifications dans un port de sortie et un adaptateur console, sans modifier les règles de prêt. Quels tests doivent rester verts ?

## Mini-projet

Prendre le paquet `avant`, écrire un test de caractérisation qui capture ses décisions actuelles (quota, refus, pénalité), puis refactoriser une seule règle — la pénalité étudiante — vers un value object `Tarif`. Vérifier que le test de caractérisation passe avant et après.

## À retenir

- Refactoriser, c'est déplacer une responsabilité à la fois, tests verts.
- Les value objects d'abord, les agrégats ensuite, les ports après.
- La technique peut peser autant que le métier : c'est normal.
- Un refactor sans tests de caractérisation est une réécriture déguisée.

# Campagne complète et bilan {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- rejouer la campagne de bout en bout et lire le bilan par classe de test ;
- distinguer ce qui est vérifié de ce qui reste une hypothèse ;
- identifier les limites du modèle et les prolongements naturels ;
- clore le tome avec une liste de décisions concrètes.
</div>

<div class="box clair" markdown="1">
En clair

Une **campagne** est une suite de commandes reproductibles qui produit des sorties réelles. Elle ne prouve pas que le logiciel est bon ; elle prouve qu'il se comporte comme décrit, sur un jeu de données fixe, avec une horloge fixe. C'est la différence entre « ça marche chez moi » et « voici ce qui a été exécuté, et voici le résultat ».
</div>

## La campagne

@@cmd ch10/01-campagne@@

La campagne locale vérifie six choses en quelques secondes : une inscription, un emprunt, un refus pour exemplaire indisponible, un retour, deux événements publiés, zéro pénalité. Elle échoue si un compteur diverge. C'est un test de fumée, pas une preuve de correction : les 34 tests unitaires et d'intégration font le reste.

## Le bilan par classe

@@cmd ch10/02-bilan@@

Le total est de 34 tests. Les tests de valeur (Isbn, Periode) et d'agrégat (Emprunt, Adherent) sont les plus nombreux ; les tests applicatifs (ServiceEmprunts), de persistance (DepotJdbc), d'adaptateur (ServeurHttp) et d'architecture complètent la pyramide. Aucun test ne dépend d'un service externe, ce qui rend la campagne exécutable hors ligne après le premier téléchargement des dépendances.

## Ce qui est vérifié

| Affirmation | Preuve |
|---|---|
| un ISBN invalide est refusé | `IsbnTest`, sortie `ch02` |
| un exemplaire unique ne prête pas deux fois | `ServiceEmpruntsTest`, sortie `ch04` |
| un retour tardif produit une pénalité | `ServiceEmpruntsTest`, `ServeurHttpTest` |
| les données survivent à une réouverture | `DepotJdbcTest` |
| le domaine n'importe pas la technique | `ArchitectureTest` |
| les paquets ne forment pas de cycle | `ArchitectureTest` |
| le serveur renvoie les bons statuts | `ServeurHttpTest`, sortie `ch07` |

## Ce qui n'est pas vérifié

Le modèle n'a pas été éprouvé sous **charge concurrente réelle**. Le verrou `FOR UPDATE` est correct sur le papier et testé indirectement, mais aucun test de charge à plusieurs threads n'est fourni. L'adaptateur mémoire n'est pas thread-safe : il est réservé aux démonstrations et aux tests mono-thread.

La **publication des événements** n'est pas transactionnelle. Un crash entre le commit et `bus.publier` perd l'événement. Le tome 21 (Résilience) apporte l'outbox transactionnelle ; l'intégrer ici serait la suite logique.

L'**authentification** et l'**autorisation** sont absentes du serveur HTTP. Ce n'est pas un oubli de conception : c'est le périmètre d'un autre tome (Sécurité). L'adaptateur est mince, donc l'ajout d'un filtre ne devrait pas toucher au domaine.

Enfin, le **modèle du livre** ne suit pas les exemplaires individuellement. `Livre` porte un nombre d'exemplaires, et `Emprunt` un numéro. Si le métier exige un état par exemplaire (neuf, abîmé, réservé), il faudra un agrégat `Exemplaire` et revoir l'attribution. C'est un changement de modèle, pas un détail d'implémentation.

## Et après ?

Trois prolongements naturels. D'abord, **l'outbox** : stocker l'événement dans la même transaction que l'emprunt, puis le publier par un éditeur séparé. Ensuite, **l'observabilité** : compter les refus par code, mesurer la durée des cas d'usage, tracer les publications. Enfin, **les tests de contrat** : le serveur HTTP expose un contrat JSON que les clients peuvent vérifier avec Pact, comme au tome 20.

Le DDD n'est pas une destination. C'est une discipline de frontières : à chaque nouvelle fonctionnalité, se demander où vit la règle, quel agrégat la protège, quel port l'expose et quel test la vérifie. Tant que ces quatre questions ont une réponse claire, le modèle reste vivant.

## Exercices

**★** Lancer `python executer.py` puis `git status`. Quels fichiers ont changé ? Pourquoi les sorties sont-elles versionnées ?

**★★** Ajouter un test de charge léger : 20 threads, 10 emprunts simultanés du même ISBN, vérifier qu'un seul réussit. Que faut-il changer dans l'adaptateur mémoire pour que le test ait un sens ?

**★★★** Concevoir l'outbox pour ce projet : table, transaction, éditeur, reprise. Quels tests écrire avant le code ?

## Mini-projet

Brancher un compteur `Metriques` (port de sortie) qui compte les emprunts, les retours et les refus par code. L'implémenter en mémoire, l'exposer dans `campagne`, et ajouter un test qui vérifie les compteurs après le scénario complet.

## À retenir

- Une campagne reproductible transforme une démonstration en preuve.
- 34 tests couvrent la mécanique, pas la charge ni la sécurité.
- Les limites doivent être écrites : elles guident le tome suivant.
- Quatre questions pour chaque fonctionnalité : règle, agrégat, port, test.

# Annexe A — Corrigés des exercices {.annexe .a}

**Chapitre 1.** ★ Par exemple : le quota par formule, le calcul du retard, le choix du premier exemplaire libre. ★★ Le service lève des exceptions génériques ; seul le message distingue les cas, et un appelant ne doit pas analyser un texte. Un code stable (`LIVRE_INTROUVABLE`, `INDISPONIBLE`, `QUOTA_ATTEINT`) rend la décision programmable. ★★★ Par exemple la duplication des règles entre deux points d'entrée : un test qui emprunte par HTTP puis par la CLI et compare les décisions révèle la divergence.

**Chapitre 2.** ★ `assertEquals(AdherentId.de("A-001"), new AdherentId(" a-001 "))` : l'égalité de `record` compare la valeur normalisée. ★★ Le calcul de la clé de contrôle appartient au constructeur si l'invariant est « tout ISBN est valide » ; une méthode statique `estValide` sert si l'on veut accepter des ISBN historiques invalides en lecture. L'atelier choisit le constructeur strict. ★★★ Un `Genre` en liste fermée protège contre les fautes de frappe mais bloque les nouveaux genres ; un `Genre` normalisé (trim, minuscules) reste ouvert. Le compromis dépend de qui crée les genres.

**Chapitre 3.** ★ Le test appelle `rendre` deux fois et attend `RegleMetierException` avec le code `DEJA_RENDU`. ★★ Le numéro dépend de l'état des emprunts du livre, pas de l'emprunt seul : il est calculé par le service à partir de `AttributionExemplaire` et des emprunts actifs, puis passé à la fabrique. L'emprunt vérifie seulement qu'il est positif. ★★★ `Reservation` tient seul la date d'expiration et l'unicité par adhérent ; le service vérifie la disponibilité et le quota, qui dépendent d'autres agrégats.

**Chapitre 4.** ★ `new PolitiquePret().penalite(Formule.ETUDIANT, 40)` vaut 5,00 € (plafond). ★★ `Adherent.desactiver` produit l'événement (fait métier) ; le service applicatif le publie après enregistrement, comme pour les emprunts. ★★★ Faire publier le bus dans une liste, puis vérifier les types dans l'ordre, sans passer par la console.

**Chapitre 5.** ★ Le port contient `record Commande(AdherentId id)` et `Vue executer(Commande)` ; `ServiceAdherents` l'implémente et `Bibliotheque` l'expose. ★★ Deux méthodes nomment deux intentions et deux index ; une méthode générique forcerait un `instanceof` et perdrait le type. ★★★ La notification est un effet métier : elle s'abonne au bus ou est appelée par le service après commit. La placer dans le domaine introduirait une dépendance technique.

**Chapitre 6.** ★ Sans remise à zéro, la base conserve les livres et les emprunts ; la séquence continue (`E-5`, ...) et l'inscription échoue sur un adhérent déjà présent. La démonstration supprime la base pour être reproductible. ★★ L'index `(isbn, retour)` accélère la recherche des emprunts actifs d'un livre ; un index `(adherent_id, retour)` accélère celle des emprunts actifs d'un adhérent. ★★★ Les tests de séquence et de séparation actifs/historique se réutilisent ; le test de réouverture dépend du support et doit être adapté.

**Chapitre 7.** ★ Ajouter `ConsulterEmprunts.adherent(AdherentId)` et une route `GET`. ★★ Provoquer une exception non métier (par exemple un corps JSON mal formé qui déclenche une erreur inattendue) et vérifier `500` avec `ERREUR_INTERNE`. ★★★ HTTP expose des codes et des champs JSON ; la CLI imprime du texte. Les informations métier sont les mêmes ; seules la forme et la verbosité changent. Ce n'est pas un problème de domaine.

**Chapitre 8.** ★ La règle s'écrit `noClasses().that().resideInAPackage("..application.resultat..").should().dependOnClassesThat().resideInAPackage("..adaptateurs..")`. ★★ La règle actuelle l'implique, mais une règle explicite documente l'intention et protège contre un futur changement des paquets. ★★★ ArchUnit ne compte pas les implémentations ; un test applicatif qui instancie chaque port avec deux adaptateurs prouve l'existence des deux implémentations.

**Chapitre 9.** ★ À chaque étape, le test de caractérisation du service anémique reste vert ; les nouveaux tests couvrent les classes extraites. ★★ `ServiceEmpruntsTest` avec `Formule.ETUDIANT` montre 5 emprunts possibles ; le standard échoue au quatrième. ★★★ Les tests de `ServiceEmprunts` et de `PolitiquePret` restent verts ; un nouveau test vérifie que la notification part après le commit.

**Chapitre 10.** ★ `executer.py` réécrit `sorties/` ; les fichiers changent si le code change. Les versionner permet de comparer les campagnes et de prouver les sorties du livre. ★★ L'adaptateur mémoire doit être synchronisé (verrou ou collections concurrentes) et le test doit partager la même instance de dépôt. ★★★ Table `outbox(id, evenement, publie, cree_le)`, insertion dans la même transaction, éditeur qui marque après publication, reprise des lignes non publiées ; tests de perte, de doublon et de reprise.

# Annexe B — Aide-mémoire {.annexe .b}

## Vocabulaire DDD

| Terme | Définition d'atelier | Exemple |
|---|---|---|
| Value object | valeur immuable, sans identité, toujours valide | `Isbn`, `AdherentId`, `Periode` |
| Entité | objet avec identité et cycle de vie | `Livre`, `Adherent`, `Emprunt` |
| Agrégat | frontière de cohérence, une racine | `Emprunt` |
| Service de domaine | règle sans état, sans infrastructure | `PolitiquePret` |
| Événement de domaine | fait passé, immuable | `EmpruntOuvert`, `EmpruntRendu` |
| Port | interface d'entrée ou de sortie | `EmprunterLivre`, `DepotLivres` |
| Adaptateur | implémentation technique d'un port | `DepotLivresJdbc`, `ServeurHttpBibliotheque` |
| Composition root | seul endroit qui connaît les implémentations | `Assemblage`, `Demo` |

## La règle de dépendance

```
adaptateurs primaires ──▶ application ──▶ domaine
adaptateurs secondaires ◀── application ──▶ domaine
configuration ──▶ tout le monde (sauf retour)
```

En pratique : `domaine` n'importe que `domaine` et `java.*` ; `application` importe `domaine` et `application` ; `adaptateurs` importent `application` et `domaine` ; seule `configuration` importe les adaptateurs.

## Les ports de l'atelier

| Port | Sens | Méthodes principales |
|---|---|---|
| `InscrireAdherent` | entrée | `executer(Commande)` |
| `EmprunterLivre` | entrée | `executer(Commande)` |
| `RendreLivre` | entrée | `executer(Commande)` |
| `ConsulterEmprunts` | entrée | `enCours`, `historique`, `penalites`, `disponibles`, `catalogue` |
| `DepotLivres` | sortie | `enregistrer`, `parIsbn`, `parIsbnVerrouille`, `tous` |
| `DepotAdherents` | sortie | `enregistrer`, `parId` |
| `DepotEmprunts` | sortie | `enregistrer`, `parId`, `actifsPour`, `historiquePour`, `compterActifs` |
| `GenerateurId` | sortie | `prochainEmprunt` |
| `Horloge` | sortie | `aujourdhui` |
| `BusEvenements` | sortie | `publier` |
| `UniteDeTravail` | sortie | `executer(Supplier)` |

## Commandes utiles

```bash
./mvnw test                                   # les 34 tests
./mvnw -q exec:java -Dexec.args="aide"        # les démonstrations
./mvnw -q exec:java -Dexec.args="memoire"     # scénario en mémoire
./mvnw -q exec:java -Dexec.args="jdbc"        # scénario H2
./mvnw -q exec:java -Dexec.args="http 8096"   # serveur JSON
python executer.py                            # la campagne complète
```

## Codes métier et statuts HTTP

| Code | Statut | Sens |
|---|---|---|
| `LIVRE_INTROUVABLE`, `ADHERENT_INTROUVABLE`, `EMPRUNT_INTROUVABLE` | 404 | ressource absente |
| `INDISPONIBLE`, `QUOTA_ATTEINT`, `DEJA_RENDU`, `ADHERENT_INACTIF` | 409 | conflit d'état |
| `ISBN_INVALIDE`, `EMAIL_INVALIDE`, `PERIODE_INVALIDE` | 400 | saisie invalide |
| `ERREUR_INTERNE` | 500 | défaut inattendu |

# Annexe C — Sources {.annexe .c}

- Eric Evans, *Domain-Driven Design: Tackling Complexity in the Heart of Software*, Addison-Wesley — langage ubiquitaire, agrégats, contexte borné.
- Vaughn Vernon, *Implementing Domain-Driven Design*, Addison-Wesley — agrégats petits, références par identité, événements de domaine.
- Alistair Cockburn, « Hexagonal Architecture » — ports et adaptateurs, indépendance du domaine.
- Martin Fowler, articles « Value Object », « Aggregate » et « Domain Event » — vocabulaire et nuances.
- ArchUnit, documentation : <https://www.archunit.org/> — règles de dépendance, slices, cycles.
- H2 Database, documentation : <https://h2database.com/html/main.html> — transactions, `MERGE`, verrous.
- Jackson, documentation : <https://github.com/FasterXML/jackson-databind> — records, dates ISO, sérialisation.
- JUnit 5, documentation : <https://junit.org/junit5/> — tests, assertions, `@TempDir`.
- *Java Modeling in Color with UML* (Peter Coad, Eric Lefebvre, Jeff De Luca), ouvrage présent dans `Assets/` — a servi de repère général pour séparer les archétypes (chose, rôle, description, moment) ; aucun texte, diagramme ni jeu de données n'en a été recopié.
- *UML for Java Programmers* (Robert C. Martin), ouvrage présent dans `Assets/` — a servi de repère pour le vocabulaire des relations et des responsabilités ; aucun contenu n'en a été recopié.

Les extraits de code de ce tome sont originaux et appartiennent à la série. Les scénarios, les ISBN et les adhérents sont fictifs. Les livres de `Assets/` ont servi de plan et de référence ; ils ne sont pas cités comme source de code.
