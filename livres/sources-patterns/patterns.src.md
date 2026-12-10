% Design Patterns en Java
<style>
p.res { break-before: avoid; break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.file .hl { break-inside: auto; page-break-inside: auto; }
.hl pre { font-size: 8.1pt; line-height: 1.28; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.3pt; line-height: 1.23; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
figure.schema { margin: 2mm 0 4mm; }
figure.schema svg { max-height: 150mm; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projet</div>
  <div class="t">Design Patterns<br>en Java</div>
  <div class="s">Dix patrons pour un vrai besoin :<br>de la règle qui change à l'action que l'on annule</div>
  <div class="rule"></div>
  <div class="m">Java 17 · Maven 3.9 · JUnit 5.11 · JaCoCo 0.8<br>Projet fil rouge : la bibliothèque, refactorisée sous tests</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce tome est le trente-deuxième de la série. Les tomes précédents ont construit la bibliothèque, l'ont testée, déployée, sécurisée, observée et mise en application. Le code est resté volontairement direct : un service, des collections, quelques règles. Ce tome ne rajoute pas une technologie. Il apprend à **nommer et déplacer les responsabilités** quand le code commence à résister.

Les **design patterns** ne sont pas des recettes à coller. Ce sont des solutions nommées à des problèmes récurrents, dans un contexte précis, avec des conséquences. Le fil rouge reste la bibliothèque : catégories d'adhérents, emprunts, retards, notifications, annulations. Chaque patron est introduit par un besoin réel, d'abord dans une version « avant » trop rigide, puis dans une version « propre » couverte par des tests. Aucun chapitre ne présente un catalogue théorique de vingt-trois figures.

Le projet est un programme Java 17 autonome : Maven, JUnit 5 et JaCoCo. Pas de serveur, pas de base de données, pas de conteneur. Cette sobriété est voulue : les frontières entre objets se voient mieux quand aucun cadre ne les masque.

<div class="box piege" markdown="1">
Des sorties réelles, pas des sorties idéales

Toutes les commandes du livre ont été exécutées sur l'atelier, et chaque bloc **Résultat** est leur sortie réelle : **58 tests** passent, la couverture atteint **87,7 %** des lignes (485/553), les dix démonstrations produisent les mêmes identifiants `E-1`, `E-2` parce que la campagne repart d'un compteur remis à zéro. Les durées Maven varient et ne sont pas reproduites.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Maven 3.9 et Git Bash pour les scripts. Python 3 sert à assembler le livre et à calculer la couverture, pas à exécuter le projet. Une connexion Internet est nécessaire au premier lancement, pour télécharger les dépendances Maven.
</div>

@@fig carte-patterns|Dix patrons, quatre gestes. Le besoin vient d'abord ; le nom du patron sert à parler, pas à impressionner.@@

## Sommaire

<div class="toc">
<p class="tp-part">Voir le problème</p>
<p><span class="n">1</span>Un service qui sait tout</p>
<p class="tp-part">Décider et construire</p>
<p><span class="n">2</span>Stratégie : les règles de prêt</p>
<p><span class="n">3</span>Builder : construire sans se tromper</p>
<p><span class="n">4</span>Fabrique : choisir le bon message</p>
<p class="tp-part">Relier et habiller</p>
<p><span class="n">5</span>Adaptateur : brancher l'ancien catalogue</p>
<p><span class="n">6</span>Décorateur : ajouter sans empiler les classes</p>
<p class="tp-part">Faire collaborer</p>
<p><span class="n">7</span>Observateur : réagir sans se connaître</p>
<p><span class="n">8</span>Commande : exécuter et défaire</p>
<p><span class="n">9</span>État : les transitions d'un emprunt</p>
<p class="tp-part">Assembler</p>
<p><span class="n">10</span>Chaîne et façade : refuser puis assembler</p>
<p><span class="n">A</span>Corrigés des exercices</p>
<p><span class="n">B</span>Aide-mémoire : patrons, paquets, commandes</p>
<p><span class="n">C</span>Sources et provenance</p>
</div>

## Le projet fil rouge

Le projet est dans `code/bibliotheque-patterns`. Il compte **58 fichiers Java de production** et **12 classes de test** pour **58 tests**. Le paquet `avant` est conservé : il montre le point de départ et sert de repère, pas de modèle.

| Paquet | Contenu |
|---|---|
| `domaine` | `Livre`, `Membre`, `Emprunt`, `Emprunts`, les trois états et le contexte |
| `pret` | l'interface `ReglePret`, trois stratégies et la fabrique `ReglesPret` |
| `creation` | `EmpruntBuilder`, les notifications et leurs créateurs |
| `adaptateur` | `SourceLivres`, le catalogue mémoire et l'adaptateur de l'ancien service |
| `notification` | le canal, la console, la mémoire et les deux décorateurs |
| `evenements` | événements scellés, bus, journal, notificateur et `ServiceEmprunts` |
| `commandes` | `Commande`, deux commandes concrètes et `JournalCommandes` |
| `validation` | les maillons de la chaîne et `ChaineEmprunt` |
| `facade` | `BibliothequeFacade`, le point d'entrée qui assemble le tout |
| `Demo` | onze démonstrations exécutables, hors couverture |

</section>

# Un service qui sait tout {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Lire un service procédural et nommer ses points de rupture.
- Distinguer un patron d'une abstraction gratuite.
- Comprendre la démarche « avant / propre » du reste du livre.
- Exécuter l'atelier et voir les 58 tests de départ.
</div>

## Le besoin

La bibliothèque prête des livres à trois catégories d'adhérents. Un adulte garde un livre 21 jours, un étudiant 30 jours, un senior 45 jours. La pénalité par jour est respectivement de 0,15 €, 0,10 € et 0,05 €. Un adulte peut avoir trois emprunts en cours, un étudiant cinq, un senior quatre. Quand un livre est rendu en retard, la bibliothèque envoie un message.

Le service `GestionAvant` fait tout cela. Il stocke les livres, les membres et les emprunts dans des `Map`, puis prend ses décisions dans de grandes méthodes. Le scénario nominal fonctionne : on emprunte, on rend, la pénalité est calculée. C'est justement ce qui rend le problème intéressant. Un code qui ne marche pas se corrige vite ; un code qui marche mais qu'on n'ose plus toucher coûte plus cher.

@@frag java avant/GestionAvant.java|long actifs = emprunts|return emprunt.id;@@

La même catégorie est interrogée une seconde fois au moment du retour, pour trouver le tarif :

@@frag java avant/GestionAvant.java|if (date.isAfter(emprunt.echeance))|emprunt.penalite = tarif * jours;@@

## Ce que le service montre

@@cmd ch01/02-avant@@

Le résultat est correct pour ce scénario. Les défauts sont ailleurs, dans ce que le code rend difficile :

- **Trois décisions, deux switches.** Ajouter une catégorie « enseignant » demanderait de modifier deux switches, le maximum, la durée et le tarif. Le compilateur ne signale aucun oubli : le `default` lève seulement à l'exécution.
- **La notification est imprimée.** Le service dépend de `System.out`. Pour tester le message, il faut capturer la console ; pour changer de canal, il faut modifier le métier.
- **L'état est une chaîne.** `"EN_COURS"`, `"RENDU"`, `"RENDU_EN_RETARD"` sont des conventions. Rien n'empêche d'appeler `rendre` deux fois ou de fabriquer un état inconnu.
- **Aucune annulation.** Une action est une suite d'instructions ; on ne peut pas l'empiler, la rejouer ou la défaire.
- **La pénalité est un `double`.** Le calcul monétaire flotte ; l'arrondi n'est pas décidé.
- **Une méthode fait trop de choses.** Vérifier, décider, créer, stocker et notifier dans le même bloc rend chaque test plus large que nécessaire.

@@cmd ch01/03-symptomes@@

## Patron ou sur-ingénierie ?

Un patron n'est pas une obligation de créer une interface. C'est une réponse nommée à un problème qui se répète. Trois questions évitent le catalogue :

1. **Le problème est-il nommé ?** « Les règles de prêt varient selon la catégorie » est un problème. « Il faudrait peut-être une interface » n'en est pas un.
2. **La variation est-elle réelle ?** Une seule implémentation, un seul cas d'usage : une classe suffit. Deux ou trois variantes qui changent ensemble justifient une frontière.
3. **Le coût est-il payé par un besoin ?** Un patron ajoute des fichiers et des indirections. Il doit rendre un changement plus sûr, un test plus petit ou une dépendance plus faible.

La règle de trois est un bon garde-fou : on factorise à la troisième répétition, pas à la première intuition. Dans ce tome, chaque patron apparaît après avoir montré le coût de son absence.

<div class="box clair" markdown="1">
Le vocabulaire minimal

Un **contexte** est l'objet qui utilise une abstraction. Une **stratégie** est une famille d'algorithmes interchangeables. Un **produit** est l'objet créé. Un **client** est le code qui assemble. Un **invocateur** déclenche une commande. Ces mots reviendront ; ils servent à discuter, pas à décorer.
</div>

## L'atelier

@@cmd ch01/01-compilation@@

@@cmd ch01/04-tests@@

<div class="box tp" markdown="1">
TP guidé — prendre la mesure

Depuis `code/bibliotheque-patterns`, lancez `./mvnw -q exec:java -Dexec.args="aide"`, puis `... -Dexec.args="avant"`. Modifiez la date de retour de `Donnees.RETOUR_EN_RETARD` au 24 novembre et relancez : la pénalité doit passer de 0,60 € à 0,15 €. Remettez la date initiale. Lancez `python executer.py ch01` et vérifiez que `sorties/ch01` contient les quatre sorties.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Listez les endroits où la catégorie `ADULTE` est mentionnée dans `GestionAvant`.
2. ★★ Ajoutez une catégorie `ENSEIGNANT` au service d'avant, sans changer le reste. Combien de `switch` avez-vous touchés ?
3. ★★★ Écrivez un test qui prouve qu'un second `rendre` sur le même emprunt est accepté par la version d'avant. Expliquez pourquoi c'est un défaut.
</div>

<div class="box projet" markdown="1">
Mini-projet

Sans refactoriser, écrivez dans un fichier `notes.md` les trois décisions qui, selon vous, changeront le plus souvent. Le reste du livre les traitera une par une. Gardez ce fichier : à la fin, comparez.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un code qui marche peut être difficile à changer : c'est le vrai point de départ.
- Un patron se justifie par un besoin nommé, pas par le désir d'utiliser un patron.
- La duplication des décisions, la notification couplée et l'état en chaîne sont trois symptômes distincts.
- Le projet garde la version `avant` : elle sert de témoin, pas de référence.
</div>

# Stratégie : les règles de prêt {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Remplacer un `switch` métier par une famille de stratégies.
- Faire porter chaque règle par une classe testable.
- Choisir l'implémentation à un seul endroit.
- Reconnaître les cas où une stratégie est inutile.
</div>

## Le besoin

La durée, la pénalité et le maximum d'emprunts dépendent de la catégorie. Ces trois valeurs changent ensemble : elles forment une **politique de prêt**. Le service d'avant les recalcule dans deux switches. Si la direction ajoute une catégorie ou modifie le tarif senior, il faut retrouver chaque endroit.

La stratégie consiste à extraire cette politique derrière une interface, puis à fournir une classe par catégorie. Le contexte ne connaît plus que le contrat ; il ne sait pas si l'adhérent est adulte, étudiant ou senior.

## Le contrat

@@file java pret/ReglePret.java@@

Chaque méthode répond à une question du métier. L'interface ne contient ni `switch`, ni catégorie, ni code de service. Elle pourrait être implémentée par une règle venue d'un fichier de configuration sans changer le contexte.

Une implémentation est volontairement simple :

@@file java pret/RegleAdulte.java@@

Les deux autres suivent le même modèle. La classe `ReglesPret` centralise le choix :

@@file java pret/ReglesPret.java@@

@@fig strategie|Le contexte dépend de l'interface ; la fabrique est le seul endroit qui connaît les trois classes concrètes.@@

## Le résultat

@@cmd ch02/01-strategie@@

Les trois catégories produisent trois jeux de valeurs. Le code appelant n'a plus besoin de connaître les nombres : il demande une politique et l'applique. Le test ciblé vérifie les trois dimensions séparément.

@@cmd ch02/02-tests@@

## Ce que la stratégie change

- **Une seule raison de changer par classe.** Le tarif senior change dans `RegleSenior`, pas dans un service de 152 lignes.
- **Les tests deviennent des tests de règle.** On vérifie 21/30/45 jours, 0,15/0,10/0,05 € et 3/5/4 emprunts sans monter un catalogue.
- **Le choix est explicite.** `ReglesPret.pour(membre)` est le seul point qui traduit une catégorie en classe. Ajouter une catégorie, c'est ajouter une classe et une entrée dans la `EnumMap`.
- **Le contexte reste stable.** `EmpruntBuilder` reçoit un `ReglePret` et ne contient aucun `switch`.

La stratégie ne supprime pas tout choix : elle déplace le `switch` dans une fabrique, à un endroit unique et testable. C'est déjà une grande différence avec deux switches dispersés.

<div class="box piege" markdown="1">
Pièges

- **Une stratégie qui ne varie pas.** Si toutes les méthodes retournent les mêmes constantes, une classe de configuration suffit.
- **Un contexte qui inspecte la classe concrète.** `if (regle instanceof RegleSenior)` annule le bénéfice de l'interface.
- **Confondre stratégie et état.** La stratégie est choisie de l'extérieur et reste stable pendant l'opération ; l'état change de l'intérieur, au fil des événements.
- **Multiplier les interfaces pour un seul appel.** Une stratégie se justifie quand plusieurs algorithmes sont réellement interchangeables.
</div>

<div class="box tp" markdown="1">
TP guidé — une catégorie de plus

Ajoutez `ENSEIGNANT` à l'énumération, une classe `RegleEnseignant` (35 jours, 0,08 €/jour, 6 emprunts), une entrée dans `ReglesPret`, puis un test dans `ReglesPretTest`. Lancez `./mvnw test -Dtest=ReglesPretTest`. Vérifiez que ni `EmpruntBuilder` ni `Emprunt` n'ont changé.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Écrivez un test qui vérifie qu'un senior peut garder un livre 45 jours.
2. ★★ Refusez une catégorie nulle dans `ReglesPret.pour` avec un message explicite, puis testez-le.
3. ★★★ Ajoutez une règle « étudiant boursier » qui réutilise la durée de l'étudiant mais double le maximum. Faut-il une nouvelle classe ou une composition ? Justifiez.
</div>

<div class="box projet" markdown="1">
Mini-projet

Extrayez les trois nombres dans une énumération `PolitiqueAdherent` et faites implémenter `ReglePret` par cette énumération. Comparez le nombre de fichiers et la lisibilité avec la version à trois classes. Gardez la version qui rend le prochain changement le plus sûr.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une stratégie est une famille d'algorithmes derrière un contrat stable.
- La fabrique de stratégies est le seul endroit qui connaît les implémentations.
- Le contexte ne doit jamais inspecter la classe concrète.
- Stratégie : le client choisit ; État : l'objet change d'état tout seul.
</div>

# Builder : construire sans se tromper {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Reconnaître un constructeur à rallonge et ses arguments interchangeables.
- Construire un objet par étapes nommées.
- Refuser un objet incomplet au dernier moment.
- Distinguer un builder d'un simple setters multiples.
</div>

## Le besoin

Un emprunt a un identifiant, un livre, un membre, une date de début, une date de retour prévue et une règle. Certains champs sont obligatoires, d'autres ont une valeur par défaut. Un constructeur à six arguments rend l'appel fragile :

```java
new Emprunt("E-1", germinal, alice, date, date.plusDays(21), regle);
```

Rien n'empêche d'inverser deux dates ou de passer `null`. Le builder remplace cette liste par des étapes nommées : `pour`, `le`, `duree`, `identifiant`, puis `construire`. Les options absentes prennent leur valeur par défaut ; les règles sont vérifiées une seule fois, au moment où l'objet devient utilisable.

## Le builder

@@file java creation/EmpruntBuilder.java@@

Le builder est **fluide** : chaque étape retourne `this`. Il est aussi **court** : il ne duplique pas les règles de l'emprunt, il les déclenche. `construire()` vérifie le membre, applique la durée de la stratégie si aucune durée n'est fournie, puis confie la validation finale au constructeur d'`Emprunt`.

@@fig builder|Les étapes obligatoires viennent d'abord ; les options ont une valeur par défaut ; la validation est concentrée à la fin.@@

## Le résultat

@@cmd ch03/01-builder@@

L'identifiant par défaut est `E-1` parce que le compteur est remis à zéro au début de chaque démonstration. Le builder accepte un identifiant explicite pour les scénarios de test ou d'import. Une durée nulle est refusée avant de créer l'objet.

@@cmd ch03/02-tests@@

## Ce que le builder change

- **Les arguments ont un nom.** `duree(7)` ne peut pas être confondu avec `identifiant("E-PROMO")`.
- **Les options sont explicites.** Une durée absente signifie « applique la règle », pas « zéro ».
- **La validation est unique.** Le builder ne crée pas d'objet à moitié valide ; il échoue avant.
- **Le constructeur reste simple.** `Emprunt` n'a pas besoin de connaître les valeurs par défaut du métier.

<div class="box piege" markdown="1">
Pièges

- **Réutiliser un builder.** Un builder est un objet de construction à usage unique. Le réutiliser après `construire()` peut produire des objets qui partagent un état inattendu.
- **Cacher des effets de bord.** `construire()` ne doit pas enregistrer l'emprunt dans un dépôt : il construit, un service enregistre.
- **Builder pour un objet à deux champs.** Un constructeur classique est plus clair ; le builder se justifie par le nombre d'options ou les contraintes.
- **Setters publics à la place du builder.** Les setters laissent l'objet incomplet et modifiable ; le builder garde l'objet final stable.
</div>

<div class="box tp" markdown="1">
TP guidé — une option de plus

Ajoutez une méthode `prolonger(int jours)` au builder qui décale la date de retour prévue. Écrivez deux tests : un pour le décalage normal, un pour une prolongation négative refusée. Vérifiez que `EmpruntBuilderTest` passe.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Construisez un emprunt de 14 jours avec l'identifiant `E-14` et vérifiez l'échéance.
2. ★★ Refusez une date nulle dans `le(date)` avec un message précis.
3. ★★★ Proposez un builder pour `Livre` (ISBN, titre, auteur, genre optionnel). Le builder est-il justifié ? Comparez avec le record actuel.
</div>

<div class="box projet" markdown="1">
Mini-projet

Écrivez un petit `GenerateurEmprunts` qui lit des lignes `isbn;idMembre;date;duree` et utilise le builder. Une ligne invalide doit être signalée avec son numéro, sans arrêter les autres. Le générateur ne doit pas connaître les règles de prêt : il les laisse au builder.
</div>

<div class="box retenir" markdown="1">
À retenir

- Le builder nomme les arguments et rend les options explicites.
- La validation finale est le seul point de création d'un objet valide.
- Un builder ne remplace pas un dépôt : il construit, il n'enregistre pas.
- Le builder se justifie par la complexité de construction, pas par la mode.
</div>

# Fabrique : choisir le bon message {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Séparer le choix d'une classe de sa construction.
- Utiliser une méthode fabrique et un registre.
- Ajouter un type de notification sans toucher au service.
- Éviter les factories qui ne font que déplacer un `switch`.
</div>

## Le besoin

La bibliothèque envoie trois messages : une confirmation d'emprunt, un rappel de retard et un reçu de retour. Le message dépend de l'emprunt et de la date. Si le service construit lui-même les textes, il connaît les formats, les pluriels et les règles d'arrondi. Chaque nouveau message ajoute un `if` dans le service.

La fabrique déplace la création dans des **créateurs**. Le service demande une notification d'un type donné ; il ne sait pas quelle classe sera instanciée.

## Le créateur

@@file java creation/CreateurNotification.java@@

La méthode `produire` est `final` : elle fixe le contrôle commun (arguments non nuls, résultat non nul). La méthode `creer` est la **méthode fabrique**, redéfinie par chaque créateur.

@@file java creation/CreateurRappel.java@@

Le registre associe un type à un créateur :

@@file java creation/FabriqueNotifications.java@@

@@fig fabrique|La fabrique ne construit pas les messages elle-même : elle choisit un créateur, qui choisit une classe concrète.@@

## Le résultat

@@cmd ch04/01-fabrique@@

Le message de rappel utilise la date passée en paramètre, jamais `LocalDate.now()`. C'est une décision de conception : une notification doit être reproductible en test. Le message de retour n'affiche la pénalité que si elle est positive.

@@cmd ch04/02-tests@@

## Ce que la fabrique change

- **Le service ne connaît plus les classes concrètes.** Il manipule `Notification`, pas `ConfirmationEmprunt`.
- **Le contrôle commun est centralisé.** `produire` vérifie les arguments et le résultat ; les créateurs ne dupliquent pas ces contrôles.
- **Le registre rend l'ajout visible.** Un nouveau type apparaît dans l'énumération et dans la `EnumMap`.
- **Les tests ciblent un créateur.** On peut tester le rappel sans passer par le service ni par le canal d'envoi.

<div class="box piege" markdown="1">
Pièges

- **Une fabrique qui ne produit qu'une classe.** Si le type ne change jamais, un constructeur suffit.
- **Des produits sans contrat commun.** Si les notifications n'ont ni `sujet` ni `message`, le client doit revenir aux `instanceof`.
- **Une fabrique qui fait le métier.** Elle choisit et construit ; elle n'envoie pas, ne calcule pas la pénalité et ne stocke rien.
- **Confondre fabrique et Abstract Factory.** Ici, une seule famille de produits (les notifications) ; l'Abstract Factory serait prématurée.
</div>

<div class="box tp" markdown="1">
TP guidé — un message de bienvenue

Ajoutez `TypeNotification.BIENVENUE`, une classe `Bienvenue` qui prend un `Membre`, et un créateur adapté. Le problème : `FabriqueNotifications.creer` reçoit un `Emprunt`. Faut-il changer la signature, créer une seconde fabrique ou passer un contexte plus large ? Choisissez la solution la plus petite et testez-la.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez que le message de confirmation contient le titre et la date de retour prévue.
2. ★★ Rendez le registre extensible par une méthode `enregistrer(TypeNotification, CreateurNotification)` et testez un type personnalisé.
3. ★★★ Comparez une fabrique statique, un `switch` dans une méthode et le registre actuel. Donnez un avantage et un coût de chaque solution.
</div>

<div class="box projet" markdown="1">
Mini-projet

Ajoutez un type `RELANCE` pour un emprunt très en retard, avec un texte différent. Le créateur ne doit pas connaître le canal. Écrivez un test qui vérifie le texte et un autre qui vérifie qu'un type inconnu échoue proprement.
</div>

<div class="box retenir" markdown="1">
À retenir

- La méthode fabrique choisit la classe concrète ; le client choisit le type.
- Un registre remplace une chaîne de `if` par une table unique.
- Une notification doit recevoir ses dates, pas les lire de l'horloge globale.
- Une fabrique ne fait ni métier ni envoi.
</div>

# Adaptateur : brancher l'ancien catalogue {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Faire collaborer deux interfaces incompatibles sans modifier l'ancien code.
- Traduire les types, les erreurs et les formats.
- Garder l'interface du nouveau code stable.
- Reconnaître une abstraction qui fuit.
</div>

## Le besoin

La bibliothèque possède un ancien service de catalogue. Il stocke des lignes `isbn|titre|auteur`, renvoie des tableaux de chaînes et lève `CatalogueLegacyException` quand un ISBN est absent. Le nouveau code attend une interface propre : `Optional<Livre>` et une liste de livres. Réécrire l'ancien service serait risqué ; le modifier pour qu'il dépende du nouveau modèle serait pire.

L'adaptateur se place entre les deux. Il implémente l'interface attendue et traduit les appels vers l'ancien service. Le nouveau code ne voit ni les lignes ni l'exception propriétaire.

## L'interface attendue

@@file java adaptateur/SourceLivres.java@@

L'adaptateur est une classe ordinaire qui **possède** l'ancien service :

@@file java adaptateur/AdaptateurCatalogueLegacy.java@@

L'ancien service reste inchangé :

@@frag java adaptateur/ServiceCatalogueLegacy.java|public String chercher|EOF@@

@@fig adaptateur|L'adaptateur traduit l'interface attendue vers l'ancien service ; aucune des deux parties ne connaît l'autre.@@

## Le résultat

@@cmd ch05/01-adaptateur@@

Deux livres sur trois lignes sont lisibles : la ligne corrompue est ignorée, les autres restent disponibles. L'absence d'un ISBN devient `Optional.empty()` ; l'exception propriétaire ne traverse plus la frontière. C'est le rôle de l'adaptateur : **traduire**, pas masquer un problème de données.

@@cmd ch05/02-tests@@

## Ce que l'adaptateur change

- **Le nouveau code dépend d'une interface stable.** `ServiceEmprunts` ne connaît que `SourceLivres`.
- **L'ancien service reste intact.** On peut le remplacer ou le supprimer plus tard sans toucher au domaine.
- **Les erreurs sont traduites.** Une exception propriétaire devient une absence, une ligne corrompue est ignorée.
- **Le format est confiné.** La connaissance du séparateur `|` ne sort pas de l'adaptateur.

<div class="box piege" markdown="1">
Pièges

- **Laisser fuir le type ancien.** Si `SourceLivres` retourne `String[]`, ce n'est plus une adaptation.
- **Attraper toutes les exceptions.** `catch (Exception e)` masquerait une panne de connexion ou un bug. Ici, seule l'absence est traduite.
- **Adapter sans tester les données sales.** Une ligne corrompue, un ISBN vide ou un doublon doivent avoir un comportement décidé.
- **Modifier l'ancien service pour l'adapter.** Si on possède le service, on peut le changer ; sinon, l'adaptateur est la bonne frontière.
</div>

<div class="box tp" markdown="1">
TP guidé — un champ de plus

L'ancien service ajoute une quatrième colonne `année`. Modifiez l'adaptateur pour la lire et ignorez les lignes qui n'ont pas quatre champs. Mettez à jour les tests et vérifiez que `Livre` accepte l'année sans casser les appels existants.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez que `parIsbn` retourne un `Optional` vide pour un ISBN inconnu.
2. ★★ Ajoutez un test où deux lignes ont le même ISBN ; décidez laquelle gagne et documentez le choix.
3. ★★★ Écrivez un adaptateur inverse qui expose l'ancien service sous forme de `SourceLivres` en mémoire, sans passer par des chaînes. Quels types faut-il traduire ?
</div>

<div class="box projet" markdown="1">
Mini-projet

Branchez `AdaptateurCatalogueLegacy` dans `ServiceEmprunts` à la place de `CatalogueEnMemoire`. Créez un test de bout en bout qui emprunte un livre venu de l'ancien catalogue. L'adaptateur doit rester le seul endroit qui connaît le format legacy.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un adaptateur traduit une interface en une autre, sans modifier les deux côtés.
- Il traduit aussi les erreurs et les formats, pas seulement les méthodes.
- L'interface attendue ne doit pas laisser fuir les types de l'ancien monde.
- Adapter est une frontière ; un `catch` trop large n'est pas une traduction.
</div>

# Décorateur : ajouter sans empiler les classes {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Ajouter des responsabilités à un objet sans créer une sous-classe par combinaison.
- Composer des décorateurs dans un ordre choisi.
- Distinguer décorateur, proxy et composite.
- Tester la composition sans dépendre de la console.
</div>

## Le besoin

La bibliothèque doit envoyer des notifications. Aujourd'hui, elle écrit sur la console. Demain, elle voudra horodater le sujet, conserver une trace d'audit, puis envoyer par un autre canal. Créer une sous-classe par combinaison donnerait `ConsoleHorodatee`, `ConsoleAuditee`, `ConsoleHorodateeAuditee`, etc. Chaque nouveau besoin multiplie les classes.

Le décorateur enveloppe un objet qui implémente la même interface. Il ajoute un comportement, puis délègue au suivant. La composition remplace l'héritage.

## Le contrat et les décorateurs

@@file java notification/Notificateur.java@@

@@file java notification/NotificateurHorodate.java@@

@@file java notification/NotificateurAudit.java@@

Le canal de base et le canal mémoire sont deux implémentations concrètes :

@@frag java notification/NotificateurMemoire.java|public final class|EOF@@

@@fig decorateur|Chaque décorateur implémente le même contrat et possède un suivant. La composition se lit de l'extérieur vers l'intérieur.@@

## Le résultat

@@cmd ch06/01-decorateur@@

L'audit voit le sujet **avant** l'horodatage, car il est à l'extérieur de la pile. Le message reçu par la mémoire contient la date, car l'horodatage est à l'intérieur. Changer l'ordre change le résultat : c'est une décision de conception, pas un détail.

@@cmd ch06/02-tests@@

## Ce que le décorateur change

- **Les responsabilités sont petites.** Date, audit et envoi sont trois classes indépendantes.
- **Les combinaisons sont gratuites.** On empile les décorateurs nécessaires, dans l'ordre voulu.
- **Les tests sont locaux.** Un `NotificateurMemoire` remplace la console ; on vérifie le message sans capturer `System.out`.
- **Le client garde le même type.** `Notificateur` reste l'interface manipulée.

<div class="box piege" markdown="1">
Pièges

- **L'ordre invisible.** `audit(horodate(console))` et `horodate(audit(console))` ne produisent pas la même trace. Documentez l'ordre ou composez dans une méthode dédiée.
- **Un décorateur avec état partagé.** Un audit qui accumule doit être créé par envoi ou protégé si plusieurs threads l'utilisent.
- **Trop de décorateurs.** Si la pile devient illisible, une classe de composition nommée ou un `NotificateurMultiple` sera plus clair.
- **Confondre avec le proxy.** Un proxy contrôle l'accès (cache, droits, paresse) ; un décorateur ajoute un comportement. Les deux enveloppent, mais l'intention diffère.
</div>

<div class="box tp" markdown="1">
TP guidé — un canal mémoire

Le `NotificateurMemoire` existe déjà. Écrivez un `NotificateurMultiple` qui possède une liste de canaux et envoie à tous. Est-ce un décorateur, un composite ou une façade ? Justifiez, puis testez l'envoi à deux canaux.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez que l'horodatage ne modifie pas le message, seulement le sujet.
2. ★★ Ajoutez un décorateur `NotificateurPrefixe(String)` et testez deux ordres de composition.
3. ★★★ Écrivez un décorateur qui compte les envois et un test qui prouve qu'il voit passer chaque message, même si le canal de base lève une exception.
</div>

<div class="box projet" markdown="1">
Mini-projet

Construisez une chaîne `audit(horodate(multiple(memoire, console)))`. Écrivez un test qui vérifie le journal d'audit et les deux canaux. Faites en sorte qu'une panne d'un canal n'empêche pas l'autre de recevoir le message ; décidez si cette tolérance appartient au composite ou au décorateur.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un décorateur implémente le contrat et possède un autre objet du même contrat.
- La composition remplace la multiplication des sous-classes.
- L'ordre de la pile fait partie du comportement.
- Décorateur ajoute ; proxy contrôle ; composite regroupe.
</div>

# Observateur : réagir sans se connaître {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Publier un événement après une opération métier.
- Abonner plusieurs réactions sans modifier le service.
- Séparer le journal technique de la notification.
- Reconnaître les limites d'un bus synchrone.
</div>

## Le besoin

Après un emprunt, la bibliothèque doit journaliser l'ouverture et envoyer une confirmation. Après un retour, elle doit journaliser et envoyer un reçu. Après un retard, elle doit journaliser et envoyer un rappel. Si `ServiceEmprunts` appelle directement chaque réaction, il dépend de la console, des textes et de l'audit. Chaque nouveau besoin modifie le service.

L'observateur inverse la dépendance : le service publie un événement ; des abonnés réagissent. Le service ne connaît que l'interface `EcouteurEmprunt`.

## Les événements et le bus

@@file java evenements/EvenementEmprunt.java@@

Les trois événements sont des records : `EmpruntOuvert`, `LivreRendu` et `RetardConstate`. Le bus garde une liste d'écouteurs et publie une copie de cette liste :

@@file java evenements/BusEmprunts.java@@

Le service publie **après** l'écriture :

@@frag java evenements/ServiceEmprunts.java|public Emprunt emprunter|public Emprunt rendre(@@

@@frag java evenements/ServiceEmprunts.java|public Emprunt rendre|public List<Emprunt> constaterRetards(@@

Les deux méthodes publient **après** l'écriture : un abonné qui lit le dépôt voit l'emprunt déjà enregistré ou déjà rendu. La distribution reste synchrone, dans l'ordre des abonnements.

@@fig observateur|Le service publie ; le bus distribue ; les abonnés décident. Le service ne connaît aucun abonné concret.@@

## Les abonnés

`JournalEvenements` ne fait qu'écrire une ligne par événement. `NotificateurEvenements` traduit l'événement en notification avec la fabrique du chapitre 4, puis appelle le canal du chapitre 6. Les deux sont indépendants : on peut retirer l'un sans toucher l'autre.

@@cmd ch07/01-observateur@@

@@cmd ch07/02-tests@@

## Ce que l'observateur change

- **Le service ne dépend plus des réactions.** Il publie un fait, pas une liste d'effets.
- **Les abonnés sont testables isolément.** On peut brancher un journal seul, un notificateur seul ou les deux.
- **L'ajout est local.** Un nouvel abonné s'inscrit au bus ; `ServiceEmprunts` ne change pas.
- **Les événements sont des types.** `EmpruntOuvert`, `LivreRendu` et `RetardConstate` portent les données utiles, pas une chaîne libre.

<div class="box piege" markdown="1">
Pièges

- **Un bus synchrone dans une transaction.** Ici, tout est en mémoire et l'ordre est simple. En base, un abonné qui échoue peut annuler l'écriture ou laisser un événement fantôme. La publication transactionnelle se traite avec un `outbox` ou après commit.
- **Un abonné qui lève.** La version actuelle propage l'exception et empêche les abonnés suivants de recevoir l'événement. Décidez : tolérance avec journal d'erreurs, ou échec global.
- **Une fuite de mémoire.** `BusEmprunts` ne propose pas `desabonner`. Pour un composant de longue vie, il faut retirer les écouteurs.
- **Un événement fourre-tout.** Un `Evenement` avec un `type` en chaîne ramène le `switch` qu'on voulait éviter ; préférez des types scellés.
</div>

<div class="box tp" markdown="1">
TP guidé — un troisième abonné

Ajoutez un `CompteurEvenements` qui compte les ouvertures, les retards et les retours. Abonnez-le au bus dans `Demo.observateur` et affichez les trois compteurs. Le service doit rester inchangé.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez qu'un retour sans retard publie un `LivreRendu` avec une pénalité nulle.
2. ★★ Ajoutez `desabonner(EcouteurEmprunt)` et testez qu'un écouteur retiré ne reçoit plus rien.
3. ★★★ Faites en sorte qu'une exception d'un abonné n'empêche pas les autres de recevoir l'événement, tout en conservant une trace de l'échec. Où placez-vous cette politique ?
</div>

<div class="box projet" markdown="1">
Mini-projet

Branchez trois abonnés : journal, notification et statistiques. Écrivez un test de bout en bout qui vérifie l'ordre des publications et le contenu de chaque abonné. Expliquez pourquoi le service ne doit pas connaître l'ordre des abonnés.
</div>

<div class="box retenir" markdown="1">
À retenir

- L'observateur transforme un appel direct en publication d'événement.
- Le sujet ne connaît que l'interface des écouteurs.
- Les événements typés remplacent les chaînes et les `switch`.
- Un bus synchrone a des conséquences transactionnelles qu'il faut nommer.
</div>

# Commande : exécuter et défaire {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Transformer une action en objet.
- Empiler, exécuter et annuler des commandes.
- Capturer l'état nécessaire à l'annulation.
- Distinguer commande, stratégie et événement.
</div>

## Le besoin

La bibliothèque veut pouvoir annuler la dernière opération : un retour saisi par erreur, un emprunt créé deux fois. Avec des méthodes directes, il faut mémoriser à la main ce qu'il faut défaire. La commande encapsule l'action et son inverse dans un objet. Un invocateur garde une pile et appelle `executer()` ou `annuler()`.

## Le contrat

@@file java commandes/Commande.java@@

`CommandeEmprunter` retient l'identifiant créé et le retire à l'annulation :

@@frag java commandes/CommandeEmprunter.java|public void executer|@Override\npublic void annuler(@@

`CommandeRendre` est plus subtile : elle capture une **photographie** de l'emprunt avant le retour, puis la restaure.

@@file java commandes/CommandeRendre.java@@

`JournalCommandes` est l'invocateur :

@@file java commandes/JournalCommandes.java@@

@@fig commande|Le client choisit une commande ; l'invocateur l'exécute et l'empile ; la commande sait comment se défaire.@@

## Le résultat

@@cmd ch08/01-commande@@

Le retour ferme l'emprunt et calcule 0,60 € de pénalité. L'annulation restaure l'état `EN_COURS`, efface la date de retour effective et remet la pénalité à zéro. Germinal redevient emprunté. L'annulation suivante retire l'emprunt de Candide.

@@cmd ch08/02-tests@@

## Ce que la commande change

- **L'action est un objet.** On peut la stocker, la compter, la sérialiser ou l'exécuter plus tard.
- **L'inverse est explicite.** Chaque commande sait ce qu'elle doit restaurer ; l'invocateur ne connaît pas les détails.
- **L'historique est une structure.** Une pile suffit pour un annuler simple ; une file donnerait un rejeu.
- **Le client ne dépend pas du service.** Il compose une commande avec ses paramètres.

<div class="box piege" markdown="1">
Pièges

- **Une annulation incomplète.** Si la commande oublie la date de retour, la pénalité ou l'état, l'objet restauré ment. La photographie doit couvrir tout ce que l'action a modifié.
- **Des effets externes irréversibles.** Un e-mail envoyé ne s'annule pas. La commande doit soit ne pas envoyer avant validation, soit compenser explicitement.
- **Une commande qui fait le métier.** Elle orchestre un service ; elle ne recalcule pas les règles de prêt.
- **Confondre commande et stratégie.** Une stratégie choisit un algorithme ; une commande représente une action et son inverse.
</div>

<div class="box tp" markdown="1">
TP guidé — annuler deux fois

Ajoutez une méthode `annulerTout()` à `JournalCommandes` qui dépile jusqu'à la première commande non annulable. Testez avec deux emprunts puis deux annulations. Vérifiez que le dépôt est vide et que l'historique est à zéro.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez qu'une commande non exécutée ne peut pas être annulée.
2. ★★ Ajoutez une commande `ProlongerEmprunt` avec annulation. Quelle photographie faut-il capturer ?
3. ★★★ Proposez une commande composite qui exécute plusieurs commandes et les annule en ordre inverse. Quels cas d'échec partiel devez-vous gérer ?
</div>

<div class="box projet" markdown="1">
Mini-projet

Écrivez un `RejoueurCommandes` qui garde les commandes exécutées et les rejoue sur un dépôt vide. Les identifiants seront différents : décidez si la commande doit porter un identifiant logique ou si le rejeu doit les réattribuer.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une commande encapsule une action et son inverse.
- L'invocateur empile et délègue ; il ne connaît pas le métier.
- L'annulation doit restaurer tout ce que l'action a modifié.
- Commande représente une action ; stratégie choisit un algorithme.
</div>

# État : les transitions d'un emprunt {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Remplacer un état en chaîne par des objets d'état.
- Faire porter les transitions et les règles par l'état courant.
- Refuser les transitions impossibles.
- Calculer une pénalité au bon moment.
</div>

## Le besoin

Dans la version d'avant, l'état est une chaîne : `EN_COURS`, `RENDU`, `RENDU_EN_RETARD`. Les transitions sont écrites dans le service. Rien n'empêche un second retour, et le calcul de pénalité est séparé de la transition qui le rend nécessaire.

Le patron État donne à chaque état une classe qui implémente le même contrat. Le contexte `Emprunt` délègue `constater` et `rendre` à son état courant. Chaque état décide de la suite.

## Le contrat et les états

@@file java domaine/EtatEmprunt.java@@

@@file java domaine/EtatEnRetard.java@@

Le contexte ne contient ni `switch` ni chaîne :

@@frag java domaine/Emprunt.java|public void constater|public Instantane instantane(@@

La photographie `Instantane` capture l'état, la date de retour effective et la pénalité : c'est elle que la commande du chapitre 8 restaure. L'état, lui, ne stocke pas les dates ; il les reçoit et les enregistre dans le contexte.

@@fig etat|Le contexte délègue ; chaque état décide de la transition. Un retour tardif passe par EN_RETARD, qui calcule la pénalité.@@

## Le résultat

@@cmd ch09/01-etat@@

Le 20 novembre, l'emprunt est encore en cours. Le 27, il est en retard de quatre jours. Le retour calcule 0,60 € et passe à `RENDU`. Un second retour est refusé par l'état `Rendu`, sans que le contexte ait besoin d'un `if`.

@@cmd ch09/02-tests@@

## Ce que l'état change

- **Les transitions sont localisées.** `EnCours` et `EnRetard` décident eux-mêmes de la suite.
- **Les états impossibles sont refusés.** `Rendu.rendre` lève une exception explicite.
- **La pénalité est calculée au retour.** Elle dépend de la règle et du nombre de jours, au moment où l'information est complète.
- **Le contexte reste petit.** `Emprunt` ne connaît que le contrat `EtatEmprunt`.

<div class="box piege" markdown="1">
Pièges

- **Un état qui ne fait que retourner un nom.** Si les méthodes sont vides, ce n'est pas un patron État, c'est une énumération déguisée.
- **Une explosion d'états.** Trois états suffisent ici. Si chaque combinaison de options devient un état, il faut peut-être des données plutôt que des classes.
- **Oublier la persistance.** Un état objet doit pouvoir être reconstruit depuis la base ; prévoyez un code stable ou un mapping.
- **Confondre avec la stratégie.** Le client ne choisit pas `EnRetard` : c'est la date qui fait transitionner l'objet.
</div>

<div class="box tp" markdown="1">
TP guidé — un état « perdu »

Ajoutez un état `PERDU` accessible depuis `EN_RETARD` par une méthode `declarerPerdu(date)`. Le retour d'un livre perdu ne doit pas calculer une simple pénalité. Décidez qui paie le remplacement et testez les transitions autorisées.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez qu'un retour avant échéance ne produit aucune pénalité.
2. ★★ Testez qu'un retour direct, sans `constater`, sur une date tardive calcule quand même la pénalité.
3. ★★★ Ajoutez un état `RESERVE` avant `EN_COURS`. Quelles méthodes doivent changer ? Le builder doit-il créer un emprunt réservé ?
</div>

<div class="box projet" markdown="1">
Mini-projet

Persistez les emprunts dans un fichier CSV avec un code d'état (`EN_COURS`, `EN_RETARD`, `RENDU`). Rechargez-les et vérifiez qu'un retour tardif recalcule la même pénalité. L'état doit rester un objet du domaine, pas une chaîne lue partout.
</div>

<div class="box retenir" markdown="1">
À retenir

- Chaque état porte les transitions autorisées.
- Le contexte délègue au lieu de tester une chaîne.
- Une transition impossible doit échouer explicitement.
- L'état change de l'intérieur ; la stratégie est choisie de l'extérieur.
</div>

# Chaîne et façade : refuser puis assembler {.chap}

<div class="box objectifs" markdown="1">
Objectifs

- Enchaîner des validations indépendantes.
- Refuser une demande avant toute écriture.
- Offrir un point d'entrée unique avec la façade.
- Assembler les patrons sans exposer leurs détails.
</div>

## Le besoin

Avant d'emprunter, il faut vérifier trois choses : le membre est actif, le livre n'est pas déjà emprunté, la limite d'emprunts n'est pas atteinte. Si la façade écrit d'abord et valide ensuite, un refus laisse une trace. La chaîne de responsabilité place chaque contrôle dans un maillon ; le premier qui refuse arrête la chaîne.

La façade, elle, assemble catalogue, validation, commande, service et événements derrière deux méthodes : `emprunter` et `rendre`. L'appelant ne voit ni la chaîne, ni le journal, ni le bus.

## La chaîne

@@file java validation/Validateur.java@@

@@file java validation/ChaineEmprunt.java@@

Chaque maillon ne connaît que sa règle :

@@frag java validation/ValidateurLimite.java|public final class ValidateurLimite|EOF@@

@@fig assemblage|La façade valide, exécute une commande, écrit et publie. Chaque patron reste responsable de son rôle.@@

## Le résultat

@@cmd ch10/01-chaine@@

Bilal passe. Diane est refusée sur son statut. Germinal est refusé parce qu'il est déjà emprunté. La quatrième demande d'Alice est refusée par la limite. L'ordre des maillons est visible dans les messages.

@@cmd ch10/02-tests-chaine@@

## La façade

@@file java facade/BibliothequeFacade.java@@

La façade valide avec l'état courant du dépôt, exécute une commande et renvoie l'emprunt. Elle ne duplique ni les règles de prêt, ni le calcul de pénalité, ni l'envoi des messages.

@@cmd ch10/03-facade@@

@@cmd ch10/04-tests-facade@@

<div class="box clair" markdown="1">
Un défaut assumé

Après `annulerDerniere`, l'emprunt est bien restauré, mais les événements déjà publiés ne sont pas retirés. Le journal affiche encore le retour et le message envoyé reste dans la boîte. Dans un vrai système, l'annulation d'un effet externe demande une compensation (message d'excuse, écriture d'audit) ou une publication après commit. Ce tome montre la mécanique ; il ne prétend pas que l'annulation distribue un « anti-événement ».
</div>

## Bilan de l'atelier

@@cmd ch10/05-verifier@@

Le projet compte **58 tests**, **12 classes de test**, **25 scripts** et **58 fichiers Java de production**. La couverture est de **87,7 %** des lignes (485/553), le `Demo` étant exclu car c'est un point d'entrée CLI, pas du métier. Les dix patrons sont présents dans le code, chacun avec un test ciblé et une sortie réelle.

| Patron | Problème traité | Classe pivot | Test principal |
|---|---|---|---|
| Stratégie | règles de prêt variables | `ReglePret` | `ReglesPretTest` |
| Builder | construction à options | `EmpruntBuilder` | `EmpruntBuilderTest` |
| Fabrique | choix du message | `FabriqueNotifications` | `FabriqueNotificationsTest` |
| Adaptateur | ancien catalogue | `AdaptateurCatalogueLegacy` | `AdaptateurCatalogueTest` |
| Décorateur | date et audit | `NotificateurHorodate` | `NotificateurTest` |
| Observateur | réactions multiples | `BusEmprunts` | `ServiceEmpruntsTest` |
| Commande | annulation | `JournalCommandes` | `CommandeTest` |
| État | transitions d'emprunt | `EtatEmprunt` | `EmpruntEtatTest` |
| Chaîne | validations ordonnées | `Validateur` | `ChaineValidationTest` |
| Façade | point d'entrée | `BibliothequeFacade` | `BibliothequeFacadeTest` |

<div class="box piege" markdown="1">
Pièges de l'assemblage

- **La façade qui devient un dieu.** Si elle finit par contenir les règles, les requêtes et le rendu, ce n'est plus une façade. Elle doit orchestrer, pas absorber.
- **Une chaîne dont l'ordre est caché.** L'ordre des maillons est une décision métier ; documentez-le et testez les messages.
- **Une validation dans l'interface.** La chaîne protège le service ; elle ne remplace pas les invariants du domaine.
- **Un événement publié trop tôt.** Publier avant la validation laisse des traces fausses. Publier dans la transaction pose d'autres questions.
</div>

<div class="box tp" markdown="1">
TP guidé — une règle de plus

Ajoutez un maillon `ValidateurPenalite` qui refuse un membre dont la pénalité cumulée dépasse 10 €. Placez-le après la limite, testez un refus et vérifiez que la façade n'écrit rien.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Vérifiez que la façade refuse un membre inactif avant de créer une commande.
2. ★★ Ajoutez une méthode `disponibles()` à la façade et testez-la après un emprunt puis un retour.
3. ★★★ Proposez une version de la chaîne configurable par une liste de validateurs, au lieu d'un assemblage codé. Quels avantages et quels risques pour l'ordre ?
</div>

<div class="box projet" markdown="1">
Mini-projet

Ajoutez une réservation : un membre réserve un livre déjà emprunté, et la notification part quand le livre revient. Quels patrons réutilisez-vous ? Où placez-vous la nouvelle règle dans la chaîne ? Écrivez les tests avant le code.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une chaîne de responsabilité ordonne des validations indépendantes.
- La façade offre un point d'entrée simple sur un assemblage complexe.
- Valider avant d'écrire évite les traces fausses.
- Un patron ne remplace pas la persistance, la transaction ou la concurrence.
</div>

# Annexe A — Corrigés des exercices {.annexe.a}

Les corrigés donnent la direction, pas le code complet. Les tests du projet restent la référence exécutable.

## Chapitre 1

1. `grep -n "ADULTE" GestionAvant.java` : le cas apparaît dans le switch de durée et dans le switch de tarif.
2. Il faut modifier deux switches et ajouter des constantes : le nombre de points de rupture est le vrai coût.
3. Un second `rendre` ne vérifie que `etat.equals("RENDU")` ; `RENDU_EN_RETARD` n'est pas protégé. Le test doit constater qu'un retour tardif peut être rejoué.

## Chapitre 2

1. `ReglesPret.pour(Donnees.chloe()).dureeJours(...)` vaut 45.
2. `Objects.requireNonNull(categorie, "catégorie")` avant la recherche, puis un test `assertThrows`.
3. Une nouvelle classe `RegleEtudiantBoursier` qui délègue à `RegleEtudiant` pour la durée et le tarif, et double le maximum, évite de copier les trois valeurs.

## Chapitre 3

1. `EmpruntBuilder.pour(...).le(EMPRUNT).duree(14).identifiant("E-14").construire()`.
2. `Objects.requireNonNull(date, "date")` dans `le`.
3. Un builder pour `Livre` n'est pas justifié : trois champs obligatoires, un optionnel, et le record valide déjà. Le builder ajouterait du bruit.

## Chapitre 4

1. `notification.message().contains("Germinal")` et `contains("2026-11-23")`.
2. Ajouter une méthode `enregistrer` qui fait `createurs.put(type, createur)`, puis un test avec un créateur qui retourne une notification constante.
3. La fabrique statique est simple mais fermée ; le `switch` est lisible mais centralise les modifications ; le registre est ouvert mais doit être initialisé correctement.

## Chapitre 5

1. `adapte.parIsbn("0000000000000").isEmpty()`.
2. La première ligne gagne si `chercher` prend la première correspondance ; documentez et testez.
3. Un adaptateur inverse devrait exposer `SourceLivres` et appeler l'ancien service ; le format legacy resterait confiné.

## Chapitre 6

1. Comparer le message du `NotificateurMemoire` avant et après `Horodate` : seul le sujet change.
2. `NotificateurPrefixe` ajoute un préfixe au message ; deux compositions produisent deux ordres de préfixe.
3. Un décorateur compteur doit entourer l'appel dans un `try/finally` pour compter même si le canal échoue, ou décider que l'échec empêche le comptage.

## Chapitre 7

1. `LivreRendu.penalite()` vaut zéro si le retour est à temps.
2. `desabonner` retire l'écouteur de la liste ; un test vérifie que son compteur ne bouge plus.
3. Une politique `PublicationTolerante` entoure chaque appel d'un `try/catch`, journalise l'erreur et continue. Elle appartient au bus ou à un décorateur de bus.

## Chapitre 8

1. `annuler()` vérifie `executee` et lève `IllegalStateException`.
2. `ProlongerEmprunt` capture la date de retour prévue avant de la modifier.
3. Une commande composite exécute les enfants dans l'ordre et, en cas d'échec, annule ceux déjà exécutés en ordre inverse.

## Chapitre 9

1. `EtatEnCours.rendre` enregistre le retour et retourne `Rendu` sans pénalité.
2. `EtatEnCours.rendre` délègue à `EtatEnRetard` si la date dépasse l'échéance.
3. `RESERVE` doit gérer `confirmer`, et non `emprunter` ; le builder standard ne doit pas créer un emprunt réservé sans décision explicite.

## Chapitre 10

1. La façade appelle la chaîne avant `journal.executer`.
2. `disponibles()` filtre `catalogue.tous()` avec `depot.actifs()`.
3. Une liste de validateurs rend l'ordre explicite dans la configuration, mais permet des ordres incohérents ; il faut tester l'ordre ou le figer dans une fabrique.

# Annexe B — Aide-mémoire {.annexe.b}

## Les dix patrons du tome

| Patron | Question | Réponse | Risque |
|---|---|---|---|
| Strategy | quelle règle appliquer ? | une classe par règle, choisie par une fabrique | interfaces inutiles |
| Builder | comment construire ? | étapes nommées + validation finale | builder réutilisé |
| Factory Method | quelle classe créer ? | créateur + méthode fabrique | déplacer un `switch` |
| Adapter | comment brancher l'ancien ? | une classe qui traduit | abstraction qui fuit |
| Decorator | comment ajouter ? | envelopper le même contrat | ordre invisible |
| Observer | qui réagit ? | bus + écouteurs | événement dans la transaction |
| Command | comment annuler ? | action objet + photographie | inverse incomplet |
| State | que faire ensuite ? | chaque état décide | explosion d'états |
| Chain | qui refuse ? | maillons ordonnés | ordre implicite |
| Facade | par où entrer ? | un point d'entrée | façade dieu |

## Les autres patrons GoF

Les 23 patrons du livre de référence ne se valent pas tous pour ce fil rouge. `Singleton` est souvent remplacé par l'injection ; `Abstract Factory` devient utile quand plusieurs familles de produits doivent rester cohérentes ; `Composite` apparaîtrait pour des groupes de notifications ; `Proxy` pour un cache ou un contrôle d'accès ; `Template Method` pour une procédure dont seules quelques étapes varient ; `Visitor` pour un traitement sur une hiérarchie stable. Ce tome en couvre dix parce que ce sont ceux que le besoin a réellement convoqués.

## Arborescence

```text
code/bibliotheque-patterns/
  pom.xml
  executer.py
  outils.sh
  chapitres/ch01..ch10/
  sorties/ch01..ch10/
  src/main/java/fr/exemple/bibliotheque/patterns/
    avant/ domaine/ pret/ creation/ adaptateur/
    notification/ evenements/ commandes/ validation/ facade/
    Demo.java Donnees.java
  src/test/java/fr/exemple/bibliotheque/patterns/
```

## Commandes

| But | Commande |
|---|---|
| compiler | `./mvnw -q -DskipTests compile` |
| tester | `./mvnw test` |
| une classe de test | `./mvnw test -Dtest=CommandeTest` |
| une démonstration | `./mvnw -q exec:java -Dexec.args="facade"` |
| couverture + seuil | `./mvnw verify` |
| campagne complète | `python executer.py` |
| un chapitre | `python executer.py ch10` |

# Annexe C — Sources et provenance {.annexe.c}

## Provenance

Le code, les textes, les figures et les sorties ont été produits pour cette série. Aucun extrait de code, aucun exemple et aucun jeu de données n'a été copié depuis les ouvrages de référence. *Java Design Patterns: A Tour of 23 Gang of Four Design Patterns in Java* de Vaskaran Sarcar (Apress) a servi de repère de vocabulaire et de plan ; les scénarios, les noms, les classes et les tests sont propres au fil rouge de la bibliothèque. *Design Patterns: Elements of Reusable Object-Oriented Software* de Gamma, Helm, Johnson et Vlissides reste la référence historique pour les intentions et les conséquences.

## Versions mesurées

| Outil | Version |
|---|---|
| Java | 17.0.12 (Oracle) |
| Maven | 3.9.16 |
| JUnit Jupiter | 5.11.4 |
| JaCoCo | 0.8.12 |
| exec-maven-plugin | 3.5.0 |
| Python | 3.12.10 |
| Git Bash | environnement Windows de l'atelier |

## Mesures

- 58 tests, 0 échec, 0 erreur, 0 test ignoré.
- 485/553 lignes couvertes, soit 87,7 % ; 89/136 branches, soit 65,4 %.
- 58 fichiers Java de production, 12 classes de test, 25 scripts.
- 61 classes compilées, dont les classes internes des records et des expressions.
- Le `Demo` est exclu du calcul : c'est un point d'entrée de démonstration, pas une règle métier.

## Corrections et leçons

- **Ne pas imprimer un objet d'état.** `Emprunt.resume()` affichait d'abord `EtatEnCours@...` parce qu'il concaténait le champ `etat` au lieu d'appeler `etat.nom()`. La sortie a révélé le défaut ; le test ne le voyait pas.
- **Injecter la date.** `RappelRetard` utilisait `LocalDate.now()`, ce qui rendait le message non reproductible. La date est devenue un paramètre explicite.
- **Séparer la requête de la réponse.** Le builder et l'état ont montré qu'un objet de construction ne doit pas devenir un objet de transport. La façade renvoie des `Emprunt`, pas des vues HTTP.
- **Exclure le CLI de la couverture.** Le `Demo` exécute les scénarios mais ne porte pas de règle ; le compter ferait baisser la mesure sans améliorer le métier.
- **Un événement n'est pas une transaction.** L'annulation d'un retour restaure l'objet, pas les messages déjà envoyés. Cette limite est assumée et documentée dans le chapitre 10.

## Pour aller plus loin

Relisez le chapitre 1 après le chapitre 10 : les trois décisions notées dans `notes.md` doivent maintenant avoir un nom, une classe et un test. Le prochain tome de la série peut reprendre ce projet pour ajouter la persistance, les transactions ou une API HTTP ; les patrons choisis ici resteront les points d'articulation.
