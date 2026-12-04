% UML et modélisation
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">UML et modélisation<br>dessiner avant de coder</div>
  <div class="s">Cas d'utilisation, classes, objets, séquences, états, paquets,<br>principes de conception et modélisation en couleurs</div>
  <div class="rule"></div>
  <div class="m">Java 17 (LTS) · PlantUML · JUnit 5<br>Projet fil rouge : la bibliothèque, suite des livres <em>Core Java</em> et <em>Apprendre Quarkus</em></div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le troisième de la série. Il suppose que vous savez écrire des classes, des interfaces et des records en Java (livre *Core Java*), et il s'appuie sur l'API de la bibliothèque construite dans *Apprendre Quarkus*. Vous y apprendrez à **dessiner** un programme avant, pendant et après l'avoir écrit, avec **UML**, le langage graphique standard des développeurs.

Chaque chapitre suit le même plan que les livres précédents : **Objectifs**, **En clair**, explications et schémas, **Piège**, **Et dans le code ?**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire de la notation en **annexe B**, et les sources en **annexe C**.

<div class="box piege" markdown="1">
Un dessin n'est pas une preuve

Un diagramme peut mentir : rien n'oblige le code à lui ressembler. Dans ce livre, chaque diagramme qui décrit du code a été **confronté au code réel**, et chaque comportement annoncé est vérifié par un test JUnit. Le projet `code/bibliotheque-uml` (Java 17, 25 tests) accompagne le livre.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Pour démarrer</p>
<p><span class="n">0</span>Pourquoi modéliser ? L'atelier PlantUML</p>
<p><span class="n">1</span>Les cas d'utilisation : ce que le système doit faire</p>
<p class="tp-part">La structure</p>
<p><span class="n">2</span>Le diagramme de classes : une classe à la loupe</p>
<p><span class="n">3</span>Le diagramme de classes : les relations</p>
<p class="tp-part">Le comportement</p>
<p><span class="n">4</span>Objets et séquences : le programme en mouvement</p>
<p><span class="n">5</span>Le diagramme d'états : la vie d'un emprunt</p>
<p class="tp-part">La conception</p>
<p><span class="n">6</span>Bien découper : principes SOLID et paquets</p>
<p><span class="n">7</span>La modélisation en couleurs : le modèle de référence</p>
<p><span class="n">8</span>Projet de synthèse : les réservations</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : la notation UML et PlantUML</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

Dans *Apprendre Quarkus*, un livre était un objet unique : si la bibliothèque possédait deux Germinal, il fallait deux fiches. Ce livre corrige cette faiblesse en **modélisant** avant de coder : on distingue le **livre** (la fiche du catalogue) de l'**exemplaire** (l'objet posé sur l'étagère), la **personne** du **membre**, et l'on ajoute les **réservations**.

| Chapitre | Ce que la bibliothèque y gagne |
|---|---|
| 1 | la liste de ce que les utilisateurs veulent faire |
| 2 – 3 | les classes et leurs liens : livre, exemplaire, membre, emprunt |
| 4 – 5 | les scénarios d'emprunt et la vie d'un emprunt |
| 6 | un découpage propre en paquets, vérifié par l'outil `jdeps` |
| 7 | le **modèle de référence** utilisé par les tomes suivants (SQL, JPA) |
| 8 | les réservations, de la demande au code testé |

</section>

# Pourquoi modéliser ? L'atelier PlantUML {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre à quoi sert un diagramme, et quand il ne sert à rien ;
- connaître les trois usages d'UML : croquis, plan, documentation ;
- installer PlantUML et produire son premier diagramme à partir de texte.
</div>

<div class="box clair" markdown="1">
En clair

Avant de construire une maison, l'architecte dessine un plan : c'est beaucoup moins cher d'effacer un mur sur le papier que de le démolir. **UML** (*Unified Modeling Language*) joue ce rôle pour les programmes : un ensemble de dessins normalisés, compris par tous les développeurs, pour réfléchir **avant** d'écrire le code et pour expliquer un code **existant**.
</div>

## Pourquoi dessiner ?

On modélise pour **réfléchir** : un diagramme se dessine en deux minutes, se discute à plusieurs et se jette sans regret. Il fait apparaître très tôt les questions que le code poserait trop tard : « un emprunt porte-t-il sur un livre ou sur un exemplaire ? », « qui a le droit de rendre un livre ? ».

On modélise aussi pour **communiquer** : un nouveau venu comprend la structure d'un projet en regardant un diagramme de classes bien choisi, bien plus vite qu'en lisant cinquante fichiers.

Mais un diagramme a un **coût** : il faut le dessiner, et surtout le tenir à jour. Un diagramme faux est pire qu'aucun diagramme. D'où une règle de bon sens, défendue notamment par Robert C. Martin : **dessinez seulement ce qui vous aide à prendre une décision ou à l'expliquer**, et jetez le reste.

| Usage | À quoi ça sert | Exemple dans ce livre |
|---|---|---|
| **Croquis** | réfléchir, discuter, puis jeter | chapitre 1 et exercices |
| **Plan** | décider de la structure avant de coder | chapitres 7 et 8 |
| **Documentation** | expliquer un code qui existe déjà | chapitres 2, 4 et 6 |

Voici un croquis : quatre classes et leurs liens, sans aucun détail. Il suffit pour poser la question centrale de ce livre : un emprunt pointe-t-il vers un livre, ou vers un exemplaire ?

@@uml croquis|Figure 0.1 — Un croquis : juste assez pour poser une question.@@

## UML en quelques mots

UML définit une quinzaine de types de diagrammes. Un développeur en utilise surtout six, ceux de ce livre :

| Diagramme | Répond à la question | Chapitre |
|---|---|---|
| cas d'utilisation | que doit faire le système, et pour qui ? | 1 |
| classes | quelles classes, avec quels liens ? | 2, 3 |
| objets | à quoi ressemble la mémoire à un instant donné ? | 4 |
| séquence | qui appelle qui, dans quel ordre ? | 4 |
| états | par quels états passe un objet au cours de sa vie ? | 5 |
| paquets | comment le code est-il rangé, et qui dépend de qui ? | 6 |

## PlantUML : des diagrammes écrits en texte

On peut dessiner UML à la main, au tableau ou avec un logiciel de dessin. Ce livre utilise **PlantUML**, qui fabrique le dessin à partir d'un **texte** :

```text
@startuml
!pragma layout smetana
class Livre
class Exemplaire
Livre "1" -- "*" Exemplaire
@enduml
```

Avantages : le texte se range dans Git avec le code, se compare d'une version à l'autre, et se corrige en deux secondes. PlantUML place les boîtes tout seul.

| Outil | Installation |
|---|---|
| VS Code | extension **PlantUML** (identifiant `jebbs.plantuml`) ; aperçu avec `Alt + D` |
| IntelliJ IDEA | extension **PlantUML Integration** |
| en ligne de commande | `java -jar plantuml.jar -tsvg fichier.puml` |

PlantUML a besoin de Java, déjà installé pour les livres précédents. La ligne `!pragma layout smetana` lui demande d'utiliser son moteur de mise en page intégré : sans elle, il réclame un logiciel supplémentaire, Graphviz.

<div class="box piege" markdown="1">
Piège : vouloir tout dessiner

Un diagramme de classes avec les cinquante classes du projet et tous leurs attributs est illisible, et faux dès la semaine suivante. Un bon diagramme montre **un** point de vue (le cœur du domaine, un scénario, une dépendance) et cache le reste.
</div>

<div class="box tp" markdown="1">
TP guidé 0 — Premier diagramme

1. Installez l'extension PlantUML dans votre IDE.
2. Créez un fichier `croquis.puml` contenant le texte ci-dessus, puis ouvrez l'aperçu.
3. Ajoutez les classes `Membre` et `Emprunt`, et les lignes `Emprunt "*" -- "1" Exemplaire` et `Emprunt "*" -- "1" Membre` : vous obtenez la figure 0.1.
4. Exportez le diagramme en SVG ou en PNG (clic droit dans l'aperçu, ou `-tsvg` en ligne de commande).
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pour chacune de ces situations, dites s'il s'agit d'un croquis, d'un plan ou d'une documentation : (a) expliquer le projet à un stagiaire ; (b) discuter au tableau de deux façons de gérer les retards ; (c) se mettre d'accord avant de coder un nouveau module.
2. ★ Citez deux raisons de préférer un diagramme écrit en texte (PlantUML) à un dessin fait avec un logiciel de dessin.
3. ★★ Donnez un exemple de diagramme qui ne vaut pas la peine d'être dessiné.
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — Le croquis de votre quartier

Choisissez un lieu que vous connaissez (une boulangerie, une pharmacie, une salle de sport) et faites en PlantUML le croquis de ses quatre ou cinq notions principales et de leurs liens, sans aucun attribut. Montrez-le à quelqu'un : la question qu'il vous pose en premier est probablement la plus importante.
</div>

<div class="box retenir" markdown="1">
À retenir

- On modélise pour **réfléchir** et pour **communiquer** ; un diagramme a un coût d'entretien.
- Trois usages : croquis (jetable), plan (avant le code), documentation (après le code).
- Six diagrammes suffisent au quotidien : cas d'utilisation, classes, objets, séquence, états, paquets.
- PlantUML fabrique les diagrammes à partir de texte, rangé avec le code.
</div>

# Les cas d'utilisation : ce que le système doit faire {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- identifier les **acteurs** et ce qu'ils attendent du système ;
- écrire un cas d'utilisation sous forme de scénario ;
- dessiner un diagramme de cas d'utilisation, avec `include` et `extend`.
</div>

<div class="box clair" markdown="1">
En clair

Avant de parler de classes, il faut savoir **ce que les utilisateurs veulent faire**. Un **cas d'utilisation** raconte, du point de vue de l'utilisateur, une chose qu'il fait avec le système pour obtenir un résultat : « emprunter un livre », « rendre un livre ». Ce n'est pas un dessin technique : un bibliothécaire doit pouvoir le lire et le corriger.
</div>

## Acteurs et cas

Un **acteur** est un rôle joué par quelqu'un (ou quelque chose) d'extérieur au système : le membre, le bibliothécaire, et parfois un autre logiciel. Une même personne peut jouer plusieurs acteurs : un bibliothécaire qui emprunte un livre joue alors le rôle de membre.

## Écrire le cas d'abord

L'essentiel d'un cas d'utilisation est son **texte**. Voici celui de l'emprunt, écrit simplement :

<div class="box clair" markdown="1">
Cas d'utilisation : Emprunter un livre

**Acteur** : le membre. **Objectif** : repartir avec un exemplaire du livre choisi.

**Scénario principal**

1. Le système identifie le membre grâce à sa carte ; le membre indique le livre qu'il souhaite.
2. Le système vérifie que le membre a moins de 3 emprunts en cours.
3. Le système choisit un exemplaire disponible du livre.
4. Le système enregistre l'emprunt, pour 21 jours, et affiche la date de retour.

**Variantes**

- 2a. Le membre a déjà 3 emprunts en cours : le système refuse et l'indique.
- 3a. Aucun exemplaire n'est disponible : le système refuse et propose une réservation (chapitre 8).
</div>

Les **variantes** sont souvent plus précieuses que le scénario principal : c'est là que se cachent les règles métier, et donc les tests à écrire.

## Le diagramme

Le diagramme de cas d'utilisation donne la **vue d'ensemble** : les acteurs (bonshommes), les cas (ovales), et la frontière du système (le rectangle).

@@uml cas|Figure 1.1 — Les cas d'utilisation de la bibliothèque.@@

Deux relations entre cas évitent de répéter du texte :

| Relation | Sens | Exemple |
|---|---|---|
| `<<include>>` | le cas A contient **toujours** le cas B | emprunter et prolonger commencent toujours par identifier le membre |
| `<<extend>>` | le cas B s'ajoute **parfois** au cas A, sous condition | « prévenir le membre » s'ajoute à « rendre un livre » si quelqu'un l'a réservé (chapitre 8) |

En PlantUML :

```text
@startuml
!pragma layout smetana
left to right direction
actor Membre
rectangle "Bibliothèque" {
  usecase "Emprunter un livre" as Emprunter
  usecase "Identifier le membre" as Identifier
}
Membre --> Emprunter
Emprunter ..> Identifier : <<include>>
@enduml
```

<div class="box piege" markdown="1">
Piège : découper en écrans ou en fonctions

« Cliquer sur le bouton Valider » ou « appeler la base de données » ne sont pas des cas d'utilisation : ils ne donnent aucun résultat utile à l'acteur. Un bon cas a un **nom verbal** et un **résultat** que l'acteur peut constater : « Emprunter un livre », « Prolonger un emprunt ».
</div>

<div class="box clair" markdown="1">
Et dans le code ?

Chaque cas d'utilisation devient souvent une méthode de service (`ServiceEmprunt.emprunter`), et chaque variante un test : le scénario 2a ci-dessus correspond exactement au test `limiteDeTroisEmprunts` du projet, et la variante 3a au test `aucunExemplaireDisponible`.
</div>

<div class="box tp" markdown="1">
TP guidé 1 — Les cas de la bibliothèque

1. Listez les acteurs de la bibliothèque, puis, pour chacun, trois choses qu'il veut faire.
2. Écrivez le texte du cas « Emprunter un livre » ci-dessus dans un fichier, et ajoutez une variante : « 1a. La carte du membre est inconnue ».
3. Dessinez la figure 1.1 en PlantUML.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Écrivez le texte du cas « Rendre un livre », avec au moins une variante.
2. ★★ Ajoutez au diagramme le cas « Réserver un livre », qui inclut la recherche d'un livre.
3. ★★ « Calculer la pénalité » est-il un bon cas d'utilisation ? Pourquoi ?
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — Prolonger un emprunt

Écrivez le cas complet « Prolonger un emprunt » : acteur, objectif, scénario principal et au moins trois variantes (que se passe-t-il si l'emprunt est déjà en retard ? s'il a déjà été rendu ?). Comparez vos variantes avec les règles du chapitre 5.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un acteur est un **rôle** extérieur au système ; un cas d'utilisation est un objectif de l'acteur.
- Le **texte** (scénario et variantes) compte plus que le dessin ; les variantes donnent les tests.
- `<<include>>` : toujours ; `<<extend>>` : parfois, sous condition.
</div>

# Le diagramme de classes : une classe à la loupe {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire et dessiner une classe : nom, attributs, opérations, visibilité ;
- représenter interfaces, classes abstraites, membres statiques, héritage et réalisation ;
- dessiner le diagramme d'un code existant, celui du livre *Apprendre Quarkus*.
</div>

<div class="box clair" markdown="1">
En clair

Le diagramme de classes est la **radiographie** d'un programme : il montre ses classes et ce qu'elles contiennent, sans le détail des instructions. C'est de loin le diagramme UML le plus utilisé, et celui qui se traduit le plus directement en Java.
</div>

## Une classe en trois cases

Une classe se dessine en trois compartiments : le **nom**, les **attributs** (les champs), les **opérations** (les méthodes et constructeurs).

@@uml anatomie|Figure 2.1 — Une classe à la loupe : la classe Emprunt du projet.@@

| Symbole | Visibilité | En Java |
|---|---|---|
| `+` | publique | `public` |
| `-` | privée | `private` |
| `#` | protégée | `protected` |
| `~` | package | aucun mot-clé |

Un attribut s'écrit `nom : Type`, une opération `nom(paramètre : Type) : TypeDeRetour`. Une **multiplicité** entre crochets précise combien de valeurs sont permises : `retour : LocalDate [0..1]` dit que le retour peut être absent (`null` en Java). Un membre **statique** est souligné ; une classe ou une opération **abstraite** est en italique.

On n'est jamais obligé de tout montrer : on peut cacher les attributs, ne garder que les opérations publiques, ou même ne dessiner que le nom.

## Interfaces, héritage et réalisation

| Relation | Dessin | En Java |
|---|---|---|
| héritage (généralisation) | flèche pleine, triangle vide | `extends` |
| réalisation | flèche **pointillée**, triangle vide | `implements` |

Voici le cœur du projet Quarkus, dessiné à partir du code réel (`persist()` et `listAll()` sont déclarées dans `PanacheEntityBase`, dont hérite `PanacheEntity`) :

@@uml classes-quarkus|Figure 2.2 — Le projet Quarkus : Livre hérite de PanacheEntity, PolitiqueStandard réalise PolitiqueRetard.@@

En PlantUML :

```text
@startuml
!pragma layout smetana
abstract class PanacheEntity
class Livre <<entity>> {
  + isbn : String
  + {static} parIsbn(isbn : String) : Optional<Livre>
}
interface PolitiqueRetard {
  + penalite(joursDeRetard : long) : double
}
PanacheEntity <|-- Livre
PolitiqueRetard <|.. PolitiqueStandard
@enduml
```

Le mot entre chevrons, `<<entity>>`, est un **stéréotype** : une étiquette libre qui précise la nature d'une classe. On en reverra au chapitre 7.

<div class="box piege" markdown="1">
Piège : recopier tous les accesseurs

Dessiner `getTitre()`, `setTitre()`… pour chaque attribut alourdit le diagramme sans rien apprendre au lecteur. Montrez les attributs **ou** les accesseurs, et gardez les opérations qui portent du métier : `rendre`, `etat`, `prolonger`.
</div>

<div class="box clair" markdown="1">
Et dans le code ?

La classe de la figure 2.1 correspond ligne pour ligne au fichier `Emprunt.java` du projet : trois champs privés `debut`, `finPrevue`, `retour`, un constructeur public et des méthodes publiques. Un diagramme de classes se **vérifie** : ouvrez le fichier et comparez.
</div>

<div class="box tp" markdown="1">
TP guidé 2 — Radiographier le projet Quarkus

1. Ouvrez `ServiceEmprunt.java` dans le projet `bibliotheque-quarkus` du livre précédent.
2. Dessinez la classe : constantes statiques soulignées (`{static}` en PlantUML), méthodes publiques avec `+`, méthode privée `aujourdhui()` avec `-`.
3. Ajoutez l'interface `PolitiqueRetard` et sa réalisation `PolitiqueStandard`.
4. Comparez avec la figure 2.2.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Dessinez la classe `Membre` du projet de ce livre (fichier `membres/Membre.java`), avec ses attributs, son constructeur et ses accesseurs.
2. ★ Quelle est la visibilité UML du constructeur d'`Exemplaire` ? Pourquoi ce choix ?
3. ★★ Écrivez en Java (sans les corps de méthodes) la classe correspondant à ce texte PlantUML :

    ```text
    class Exemplaire {
      - codeBarre : String
      + codeBarre() : String
      + livre() : Livre
    }
    ```
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — La ressource des livres

Dessinez `LivreResource` et `LivreDto` du projet Quarkus : les méthodes REST de la ressource, le record avec ses composants, et la dépendance de la ressource vers le record. Choisissez ce que vous montrez : le but est qu'un collègue comprenne l'API sans ouvrir le code.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une classe : nom, attributs `nom : Type`, opérations `nom(params) : Type`.
- Visibilités : `+` public, `-` privé, `#` protégé, `~` package ; statique souligné, abstrait en italique.
- Héritage : trait plein + triangle ; réalisation d'interface : pointillé + triangle.
- On ne montre que ce qui aide ; un diagramme de documentation se vérifie contre le code.
</div>

# Le diagramme de classes : les relations {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- dessiner associations, multiplicités et navigabilité ;
- distinguer association, agrégation, composition et dépendance ;
- traduire chaque relation en Java, et le vérifier par un test.
</div>

<div class="box clair" markdown="1">
En clair

Les classes seules ne disent pas grand-chose : c'est leurs **liens** qui racontent le métier. « Un emprunt concerne **un** exemplaire, un membre peut avoir **plusieurs** emprunts, un exemplaire **appartient** à son livre. » Le diagramme de classes dit tout cela avec des traits, des flèches et des nombres.
</div>

## Les cinq relations

@@uml relations|Figure 3.1 — Les relations entre classes, du plus faible (dépendance) au plus fort (composition).@@

| Relation | Signification | En Java |
|---|---|---|
| **dépendance** `..>` | A **utilise** B le temps d'un appel | B en paramètre ou en variable locale |
| **association** `-->` | A **connaît** B durablement | un champ de type B dans A |
| **agrégation** `o--` | A **regroupe** des B, qui vivent sans lui | un champ `List<B>` ; les B existent ailleurs |
| **composition** `*--` | A **possède** ses B : ils naissent et meurent avec lui | A crée les B ; personne d'autre ne le peut |
| **réalisation** <code>..&#124;&gt;</code> | A **tient la promesse** de l'interface B | `implements` |

Les **multiplicités**, écrites aux extrémités, disent combien d'objets sont liés : `1` (exactement un), `0..1` (zéro ou un), `*` ou `0..*` (autant qu'on veut), `1..*` (au moins un). La **navigabilité** (la pointe de flèche) dit qui connaît qui : `Emprunt --> Membre` signifie qu'un emprunt connaît son membre, mais que le membre ne connaît pas ses emprunts.

## Le modèle de la bibliothèque

@@uml modele|Figure 3.2 — Le modèle du projet : un emprunt porte sur un exemplaire, pas sur un livre.@@

Ce diagramme répond à la question du chapitre 0 : un emprunt porte sur un **exemplaire**. La bibliothèque peut posséder trois Germinal et en prêter deux en même temps. La composition entre `Livre` et `Exemplaire` est un **choix** de modélisation : dans notre modèle, un exemplaire n'existe que rattaché à son livre, et ne change jamais de livre.

## Du diagramme au code

Chaque relation a une traduction précise, que le projet applique et que ses tests vérifient :

@@frag java UML:JAVA/catalogue/Livre.java|public class Livre|    public String isbn()@@

@@frag java UML:JAVA/catalogue/Exemplaire.java|public class Exemplaire|    public String codeBarre()@@

| Dans le diagramme | Dans le code | Vérifié par |
|---|---|---|
| `Livre "1" *-- "0..*" Exemplaire` (composition) | seul `Livre.ajouterExemplaire` crée un exemplaire : constructeur `Exemplaire` en visibilité package | compilation : un autre paquet ne peut pas faire `new Exemplaire` |
| navigable dans les deux sens | `Livre.exemplaires()` et `Exemplaire.livre()` | `LivreTest.unExemplaireConnaitSonLivre` |
| `0..*` côté exemplaires | une `List<Exemplaire>`, non modifiable de l'extérieur | `LivreTest.laListeDesExemplairesNeSeModifiePasDeLExterieur` |
| `Emprunt "*" --> "1" Membre` | un champ `membre`, obligatoire, sans retour de `Membre` vers ses emprunts | lecture du code |
| `retour : LocalDate [0..1]` | un champ qui peut valoir `null` | `EmpruntTest` |

@@frag java UML:TEST/catalogue/LivreTest.java|    @Test|    @Test\n    void laListe@@

<div class="box piege" markdown="1">
Piège : les associations dans les deux sens « au cas où »

Rendre chaque association navigable dans les deux sens oblige à garder les deux côtés cohérents (si un emprunt connaît son membre et que le membre garde la liste de ses emprunts, il faut mettre à jour les deux à chaque emprunt). Ne rendez une association bidirectionnelle que si le code a **vraiment** besoin d'aller dans les deux sens. Dans le projet, `Membre` ne connaît pas ses emprunts : c'est le service qui les retrouve.
</div>

<div class="box clair" markdown="1">
Et dans le code ?

Les relations entre **entités** deviendront dans le tome JPA des annotations : une association « plusieurs vers un » devient `@ManyToOne`, une composition se traduit par `cascade` et `orphanRemoval`. Vous avez déjà vu `@ManyToOne` dans *Apprendre Quarkus* : c'était la flèche `Emprunt --> Livre`.
</div>

<div class="box tp" markdown="1">
TP guidé 3 — Du diagramme au code

1. Dessinez la figure 3.2 en PlantUML (relations : `*--`, `-->`, `..>`).
2. Ouvrez le projet `bibliotheque-uml`, et retrouvez dans le code chaque relation du diagramme.
3. Essayez d'écrire `new Exemplaire("X", livre)` dans une classe du paquet `emprunts` : le compilateur refuse. La composition est garantie par le compilateur, pas seulement dessinée.
4. Lancez `mvn test` : les tests `LivreTest` vérifient la navigation dans les deux sens.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Lisez à voix haute les multiplicités de la figure 3.2 : « un emprunt concerne … exemplaire ; un exemplaire … ».
2. ★★ `ServiceEmprunt` utilise un `Clock`. Est-ce une association ou une dépendance ? Et `PolitiqueRetard` ? Justifiez à partir du code.
3. ★★ Pourquoi avoir choisi une composition entre `Livre` et `Exemplaire`, et une simple association entre `Emprunt` et `Exemplaire` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★★ — Plusieurs auteurs

Aujourd'hui, `auteur` est un simple texte. Remodélisez : une classe `Auteur` (nom, année de naissance facultative), un livre ayant **au moins un** auteur, un auteur pouvant avoir écrit plusieurs livres. Dessinez le diagramme, avec multiplicités et navigabilité, puis indiquez les champs Java correspondants.
</div>

<div class="box retenir" markdown="1">
À retenir

- Du plus faible au plus fort : dépendance, association, agrégation, composition.
- Multiplicités : `1`, `0..1`, `*`, `1..*` ; la pointe de flèche dit qui connaît qui.
- Association → un champ ; `*` → une collection ; composition → le tout crée ses parties ; réalisation → `implements`.
- N'ajoutez la navigation dans les deux sens que si le code en a besoin.
</div>

# Objets et séquences : le programme en mouvement {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- dessiner un diagramme d'objets : une photo de la mémoire ;
- lire et dessiner un diagramme de séquence : lignes de vie, messages, retours ;
- utiliser les cadres `alt`, `opt` et `loop` ;
- dessiner la séquence d'un code existant.
</div>

<div class="box clair" markdown="1">
En clair

Le diagramme de classes montre les **plans** ; le diagramme d'objets montre une **photo** des objets réels à un instant donné ; le diagramme de séquence montre un **film** : qui appelle qui, et dans quel ordre, pendant un scénario.
</div>

## Le diagramme d'objets

Un objet se dessine comme une classe, avec un nom **souligné** de la forme `nom : Classe`, et les **valeurs** de ses attributs. Voici la mémoire juste après qu'Awa a emprunté le premier exemplaire de Germinal :

@@uml objets|Figure 4.1 — Une photo de la mémoire : le second exemplaire est disponible.@@

Ce diagramme est souvent le meilleur moyen de **vérifier** un diagramme de classes : si l'on n'arrive pas à dessiner une situation réelle avec les classes prévues, c'est que le modèle a un trou.

## Le diagramme de séquence

Chaque participant a une **ligne de vie** verticale ; le temps s'écoule vers le bas. Une flèche pleine est un **appel** ; une flèche pointillée, un **retour**. Le rectangle étroit posé sur une ligne de vie (l'**activation**) montre quand l'objet est en train de travailler.

Voici l'emprunt dans le projet Quarkus, dessiné à partir du code de `ServiceEmprunt.emprunter`. Pour rester lisible, il omet deux cas d'erreur (livre ou membre introuvable, réponse 404) et la vérification de la limite de 3 emprunts :

@@uml sequence-quarkus|Figure 4.2 — L'emprunt dans l'API Quarkus : de la requête HTTP à la base.@@

Les **cadres** (*fragments*) décrivent les choix et les répétitions :

| Cadre | Signification | En Java |
|---|---|---|
| `alt` | plusieurs branches, une seule s'exécute | `if … else` |
| `opt` | une branche facultative | `if` sans `else` |
| `loop` | une répétition | `for`, `while`, un stream |

Dans le projet de ce livre, l'emprunt choisit un **exemplaire** libre : une boucle apparaît.

@@uml sequence-exemplaire|Figure 4.3 — L'emprunt d'un exemplaire, tel que le teste ServiceEmpruntTest.@@

@@frag java UML:JAVA/emprunts/ServiceEmprunt.java|    public Emprunt emprunter|    public boolean estDisponible@@

<div class="box piege" markdown="1">
Piège : une séquence qui recopie le code ligne à ligne

Un diagramme de séquence qui montre chaque `if` et chaque variable devient plus long que le code, et inutile. Montrez les **échanges entre objets** qui comptent pour le scénario, et résumez le reste en une phrase.
</div>

<div class="box clair" markdown="1">
Et dans le code ?

Chaque branche d'un cadre `alt` mérite son test. La figure 4.3 en a deux, et `ServiceEmpruntTest` les couvre : `deuxExemplairesPourDeuxMembres` (un exemplaire libre) et `aucunExemplaireDisponible` (aucun).
</div>

<div class="box tp" markdown="1">
TP guidé 4 — Dessiner une séquence réelle

1. Ouvrez `ServiceEmprunt.emprunter` dans le projet de ce livre et repérez les objets qui échangent des messages.
2. Dessinez la figure 4.3 en PlantUML : `participant`, `->` pour un appel, `-->` pour un retour, `loop … end`, `alt … else … end`, `create` pour un objet créé pendant la séquence.
3. Lancez `ServiceEmpruntTest` et associez chaque test à une branche du diagramme.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Koffi emprunte le second exemplaire de Germinal le 3 décembre. Dessinez le diagramme d'objets qui suit la figure 4.1.
2. ★★ Dessinez la séquence du retour d'un livre dans l'API Quarkus (`POST /emprunts/{id}/retour` → `ServiceEmprunt.rendre`), avec les trois issues : emprunt introuvable, déjà rendu, rendu avec succès.
3. ★★ Dans la figure 4.2, pourquoi l'appel `evenements.fire(...)` est-il une flèche de `ServiceEmprunt` vers lui-même ?
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Les pénalités

Dessinez la séquence de `ServiceEmprunt.penalites(membre)` dans le projet de ce livre : filtrage des emprunts du membre, puis pour chacun calcul des jours de retard et appel à la politique de retard. Utilisez un cadre `loop`. Vérifiez votre dessin contre le code.
</div>

<div class="box retenir" markdown="1">
À retenir

- Diagramme d'objets : `nom : Classe` souligné, avec des valeurs ; idéal pour tester un modèle sur un exemple.
- Diagramme de séquence : lignes de vie, appels pleins, retours pointillés, activations.
- Cadres : `alt` (si/sinon), `opt` (si), `loop` (boucle) ; chaque branche mérite un test.
</div>

# Le diagramme d'états : la vie d'un emprunt {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- décrire les états d'un objet et les transitions entre eux ;
- utiliser événements, gardes et actions ;
- distinguer un état **enregistré** d'un état **calculé** ;
- traduire un diagramme d'états en Java 17 et tester chaque transition.
</div>

<div class="box clair" markdown="1">
En clair

Certains objets ont une **vie** : un emprunt commence, peut passer en retard, se termine par un retour. Le diagramme d'états dessine cette vie : les **états** possibles (boîtes arrondies), et les **transitions** (flèches) qui font passer de l'un à l'autre, avec ce qui les déclenche.
</div>

## États, transitions, gardes

Une transition s'écrit `événement [garde] / action` :

- l'**événement** déclenche la transition (`rendre`) ;
- la **garde**, entre crochets, est une condition qui doit être vraie (`[aujourd'hui > limiteRetrait]`) ;
- l'**action**, après la barre oblique, est ce qui se passe au passage (`/ pénalité calculée`).

Le disque noir est l'état initial ; le disque cerclé, l'état final. Un **événement temporel** s'écrit `when(condition)` : la transition a lieu quand la condition devient vraie, sans que personne n'appelle de méthode.

@@uml etats-emprunt|Figure 5.1 — La vie d'un emprunt.@@

## Enregistré ou calculé ?

Regardez bien le code : l'emprunt ne stocke **aucun** champ « état ». Il enregistre seulement la date de retour. L'état se **calcule** :

@@frag java UML:JAVA/emprunts/Emprunt.java|    public EtatEmprunt etat|    public long joursDeRetard@@

C'est un choix important. « En retard » dépend de la date du jour : si on l'enregistrait, il faudrait un programme qui passe chaque nuit mettre à jour les emprunts, avec le risque d'oublier. En le calculant, l'état est toujours juste. Le diagramme le dit honnêtement : la transition vers `EnRetard` est un événement temporel, et une note précise que rien n'est enregistré.

À l'inverse, la réservation du chapitre 8 **enregistre** son état, car ses transitions sont des décisions (annuler, honorer) et pas seulement l'effet du temps.

| | État calculé (emprunt) | État enregistré (réservation) |
|---|---|---|
| En Java | une méthode `etat(aujourdhui)` | un champ `etat` de type `enum` |
| Avantage | toujours cohérent avec les dates | l'historique des décisions est conservé |
| Quand le choisir | l'état découle des données | l'état résulte d'actions des utilisateurs |

## Tester chaque transition

Une bonne habitude : **un test par transition** du diagramme, plus un test pour chaque transition **interdite**.

@@frag java UML:TEST/emprunts/EmpruntTest.java|    @Test|EOF@@

<div class="box piege" markdown="1">
Piège : dessiner un état que le code n'a pas

Si le diagramme montre un état `Prolongé` alors que le code ne le connaît pas, le lecteur cherchera en vain le champ correspondant. Dans notre modèle, prolonger est une transition de `EnCours` vers lui-même, qui repousse la date de fin : c'est ainsi que la figure 5.1 la dessine.
</div>

<div class="box clair" markdown="1">
Et dans le code ?

L'`enum EtatEmprunt` liste exactement les états du diagramme : `EN_COURS`, `EN_RETARD`, `RENDU`. Chaque méthode qui change l'objet (`rendre`, `prolonger`) vérifie d'abord l'état et lève `IllegalStateException` si la transition n'existe pas.
</div>

<div class="box tp" markdown="1">
TP guidé 5 — La vie d'un emprunt

1. Dessinez la figure 5.1 en PlantUML : `[*] --> EnCours : emprunter`, `EnCours --> EnRetard : when(...)`, etc.
2. Ouvrez `Emprunt.java` et associez chaque flèche du diagramme à une ligne de code.
3. Lancez `EmpruntTest` : quatre tests, qui couvrent le passage du temps, le retour, le double retour interdit et la prolongation.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Le 22 décembre, un emprunt commencé le 1er décembre pour 21 jours est-il en retard ? Et le 23 ? Vérifiez avec le test `enCoursPuisEnRetardAvecLeTemps`.
2. ★★ Ajoutez au diagramme un état `Perdu` : un emprunt en retard peut être déclaré perdu, ce qui facture le remplacement du livre.
3. ★★ L'état `Perdu` doit-il être calculé ou enregistré ? Justifiez.
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★★ — Une seule prolongation

La règle change : un emprunt ne peut être prolongé **qu'une fois**. Modifiez le diagramme d'états (faut-il un nouvel état ? une garde ?), puis le code d'`Emprunt` et ses tests. *Indice :* un emprunt prolongé a une fin prévue postérieure à `debut + 21 jours`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Transition : `événement [garde] / action` ; `when(...)` pour un événement temporel.
- Un état peut être **calculé** (depuis les données) ou **enregistré** (un champ `enum`) ; le diagramme doit dire lequel.
- Un test par transition, et un par transition interdite (`IllegalStateException`).
</div>

# Bien découper : principes SOLID et paquets {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- connaître les cinq principes **SOLID** et les reconnaître sur un diagramme ;
- ajouter un comportement sans modifier le code existant ;
- dessiner un diagramme de paquets et vérifier les dépendances réelles avec `jdeps`.
</div>

<div class="box clair" markdown="1">
En clair

Un programme bien découpé ressemble à une cuisine bien rangée : chaque ustensile a une place, et l'on peut changer de casserole sans démonter le four. Les principes **SOLID**, popularisés par Robert C. Martin, sont cinq règles simples pour ranger les classes ; le diagramme de paquets vérifie le rangement à plus grande échelle.
</div>

## Les cinq principes

| Lettre | Principe | En une phrase | Dans la bibliothèque |
|---|---|---|---|
| **S** | responsabilité unique | une classe n'a qu'une raison de changer | `Emprunt` gère les dates ; `PolitiqueRetard` gère l'argent |
| **O** | ouvert / fermé | on ajoute un comportement sans modifier le code existant | une nouvelle politique de retard = une nouvelle classe |
| **L** | substitution de Liskov | toute implémentation respecte le contrat de son interface | toutes les politiques passent les mêmes tests de contrat |
| **I** | ségrégation des interfaces | plusieurs petites interfaces plutôt qu'une grosse | `PolitiqueRetard` n'a qu'une méthode |
| **D** | inversion des dépendances | le code métier dépend d'abstractions, pas de détails | `ServiceEmprunt` reçoit une `PolitiqueRetard` et un `Clock` |

## Ouvert / fermé, en dessin

@@uml ocp|Figure 6.1 — Une nouvelle politique s'ajoute sans toucher au service.@@

Le service ne connaît que l'interface. Ajouter une politique étudiante, c'est écrire **une classe de plus** : ni `ServiceEmprunt`, ni `PolitiqueStandard` ne changent.

## Liskov : le contrat, testé une fois pour toutes

Une interface est un **contrat**. Celui de `PolitiqueRetard` est écrit dans son commentaire : pas de pénalité sans retard, jamais de pénalité négative ni décroissante. Une implémentation qui renverrait une pénalité négative compilerait, mais casserait le service : elle violerait le principe de Liskov.

On écrit le contrat **une seule fois**, dans une classe de test abstraite, et chaque implémentation en hérite :

@@frag java UML:TEST/emprunts/ContratPolitiqueRetard.java|abstract class|EOF@@

@@frag java UML:TEST/emprunts/PolitiquesTest.java|class PolitiquesTest|EOF@@

## Le diagramme de paquets

À plus grande échelle, on range les classes dans des **paquets** (les `package` Java), et l'on dessine les dépendances entre paquets : `A ..> B` signifie qu'une classe de A utilise une classe de B.

@@uml paquets|Figure 6.2 — Les paquets du projet : les dépendances descendent, sans cycle.@@

La règle d'or (principe des **dépendances acycliques**) : **pas de cycle** entre paquets. Si `catalogue` dépendait de `emprunts` et `emprunts` de `catalogue`, on ne pourrait plus comprendre, tester ni livrer l'un sans l'autre.

## Vérifier avec jdeps

Un diagramme de paquets dessiné à la main peut être faux. Le JDK contient un outil, **`jdeps`**, qui lit les classes compilées et affiche les dépendances **réelles** :

```bash
mvn compile
jdeps -verbose:package -e "fr\.exemple.*" target/classes
```

Extrait de la sortie obtenue sur le projet de ce livre (la dernière colonne, le nom de l'archive, est omise) :

```text
fr.exemple.bibliotheque.emprunts      -> fr.exemple.bibliotheque.catalogue
fr.exemple.bibliotheque.emprunts      -> fr.exemple.bibliotheque.membres
fr.exemple.bibliotheque.reservations  -> fr.exemple.bibliotheque.catalogue
fr.exemple.bibliotheque.reservations  -> fr.exemple.bibliotheque.membres
```

C'est exactement la figure 6.2. Le filtre `-e "fr\.exemple.*"` ne garde que nos propres paquets.

<div class="box piege" markdown="1">
Piège : le petit raccourci qui crée un cycle

Ajouter à `Exemplaire` une méthode `estDisponible(ServiceEmprunt service)` semble pratique. Mais `catalogue` dépend alors de `emprunts`, qui dépend déjà de `catalogue` : un cycle est né. `jdeps` le montre aussitôt, avec deux lignes en sens inverse entre les deux paquets. C'est pourquoi, dans le projet, la disponibilité est une question posée au **service**, pas à l'exemplaire.
</div>

<div class="box clair" markdown="1">
Et dans le code ?

Vous avez déjà appliqué l'inversion des dépendances dans *Apprendre Quarkus* sans le savoir : `ServiceEmprunt` y recevait une `PolitiqueRetard` et un `Clock` par son constructeur, et c'est ce qui permettait de les remplacer dans les tests par une horloge de test.
</div>

<div class="box tp" markdown="1">
TP guidé 6 — Ouvert, fermé, vérifié

1. Écrivez `PolitiqueEtudiant` : 0,20 € par jour, plafonnée à 5 €. Ne modifiez aucune autre classe.
2. Ajoutez une classe `@Nested` dans `PolitiquesTest` qui hérite de `ContratPolitiqueRetard` : votre politique passe-t-elle le contrat ?
3. Lancez `mvn compile`, puis la commande `jdeps` ci-dessus. Comparez la sortie avec la figure 6.2.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Une politique « 1 € par jour, mais remboursée si le retard dépasse 30 jours » respecte-t-elle le contrat ? Quel test échouerait ?
2. ★★ Introduisez volontairement le cycle du piège ci-dessus (méthode `estDisponible` dans `Exemplaire`), recompilez, et relevez la sortie de `jdeps`. Puis retirez-le.
3. ★★ Quelle lettre de SOLID est en jeu quand `ServiceEmprunt` reçoit un `Clock` au lieu d'appeler `LocalDate.now()` ? Qu'est-ce que cela rend possible ?
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★ — Les paquets du projet Quarkus

Compilez le projet `bibliotheque-quarkus` du livre précédent (`./mvnw compile`), lancez `jdeps` sur ses classes, et dessinez son diagramme de paquets. Y a-t-il un cycle ? Quel paquet est le plus « bas » (celui dont tous les autres dépendent) ?
</div>

<div class="box retenir" markdown="1">
À retenir

- **S** une raison de changer ; **O** ajouter sans modifier ; **L** respecter le contrat ; **I** petites interfaces ; **D** dépendre d'abstractions.
- Un contrat d'interface se teste une fois, dans une classe de test abstraite héritée par chaque implémentation.
- Pas de cycle entre paquets ; `jdeps -verbose:package` montre les dépendances réelles.
</div>

# La modélisation en couleurs : le modèle de référence {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- reconnaître les quatre **archétypes** de Peter Coad : moment-intervalle, rôle, partie/lieu/chose, description ;
- colorier un modèle pour le rendre lisible d'un coup d'œil ;
- construire le **modèle de référence** de la bibliothèque, utilisé dans les tomes suivants.
</div>

<div class="box clair" markdown="1">
En clair

Dans un modèle de gestion, presque toutes les classes appartiennent à l'une de quatre familles. Peter Coad, Eric Lefebvre et Jeff De Luca ont proposé de donner une **couleur** à chacune, comme on range des fiches dans des chemises de couleur. Un modèle colorié se lit en quelques secondes : on repère tout de suite les événements (en rose), qui sont le cœur de l'activité.
</div>

## Les quatre archétypes

| Archétype | Couleur | Question | Dans la bibliothèque |
|---|---|---|---|
| **moment-intervalle** | rose | quel **événement**, à quelle date ou sur quelle durée, faut-il retenir ? | `Emprunt`, `Reservation` |
| **rôle** | jaune | **comment** quelqu'un ou quelque chose participe-t-il ? | `Membre`, `Bibliothecaire` |
| **partie, lieu ou chose** | vert | **qui** ou **quoi**, indépendamment de ses rôles ? | `Personne`, `Exemplaire` |
| **description** | bleu | quelle **fiche de catalogue** s'applique à beaucoup de choses semblables ? | `Livre` |

Le **moment-intervalle** est le plus important : c'est l'activité que l'entreprise doit suivre, souvent pour des raisons légales ou financières (un emprunt, une vente, une inscription). Le **rôle** sépare la personne du « chapeau » qu'elle porte : Awa est une `Personne` ; elle peut être `Membre` et, si elle travaille à la bibliothèque, `Bibliothecaire`. La **description** regroupe ce qui est commun à beaucoup de choses semblables : le titre et l'auteur de Germinal valent pour tous ses exemplaires.

Ces quatre archétypes s'enchaînent le plus souvent de la même façon, ce que les auteurs appellent le **composant neutre** (indépendant du domaine) :

@@uml archetypes|Figure 7.1 — Le composant neutre : une chose, décrite par une description, joue un rôle dans un moment-intervalle.@@

## Le modèle colorié de la bibliothèque

Appliquons ce schéma à la bibliothèque (figure 7.2). Le modèle obtenu répond à trois questions que le livre *Apprendre Quarkus* avait laissées de côté :

- **un livre, plusieurs exemplaires** : le livre (bleu) décrit, l'exemplaire (vert) se prête ;
- **une personne, plusieurs rôles** : un bibliothécaire peut aussi emprunter, sans créer deux personnes ;
- **deux événements** : un emprunt porte sur un **exemplaire** (celui qu'on a dans les mains), une réservation sur un **livre** (n'importe quel exemplaire fera l'affaire).

En PlantUML, la couleur et le stéréotype s'ajoutent après le nom : `class Emprunt <<moment-interval>> #FFD1DC`.

@@uml couleurs|Figure 7.2 — Le modèle de référence de la bibliothèque, en couleurs.@@

Notre modèle prend deux raccourcis volontaires par rapport à la figure 7.1 : l'emprunt pointe directement vers l'exemplaire, et la réservation vers le livre, sans rôle intermédiaire (« exemplaire prêté », « livre réservé »). Ces rôles n'auraient ici aucun attribut ni comportement propre : les ajouter compliquerait le modèle pour rien.

<div class="box piege" markdown="1">
Piège : colorier selon l'importance

La couleur ne dit pas si une classe est importante : elle dit à **quelle famille** elle appartient. Pour choisir, posez les questions du tableau dans l'ordre : est-ce un événement daté ? un rôle ? une chose ? une fiche de catalogue ?
</div>

<div class="box clair" markdown="1">
Et dans le code ?

Le projet de ce livre suit exactement la figure 7.2 : paquet `catalogue` (`Livre`, `Exemplaire`), paquet `membres` (`Personne`, `Membre`, `Bibliothecaire`), paquets `emprunts` et `reservations` (les deux moments-intervalles). Le test `RolesTest` vérifie qu'une même personne peut jouer deux rôles.
</div>

<div class="box retenir" markdown="1">
Le modèle de référence de la série

La figure 7.2 est le **modèle de référence** des tomes suivants. Le tome *SQL et Oracle* en fera des tables (`livre`, `exemplaire`, `personne`, `membre`, `bibliothecaire`, `emprunt`, `reservation`) avec leurs clés étrangères, et le tome *JPA* des entités. Le **genre** du livre, présent dans *Apprendre Quarkus*, est laissé de côté ici pour alléger les diagrammes ; le tome SQL le réintroduit. Gardez cette page sous la main.
</div>

<div class="box tp" markdown="1">
TP guidé 7 — Colorier le modèle

1. Reprenez la figure 3.2 et attribuez un archétype à chaque classe, en posant les questions du tableau.
2. Ajoutez `Bibliothecaire` (un rôle) et `Reservation` (un moment-intervalle), puis coloriez avec les stéréotypes et couleurs PlantUML.
3. Comparez avec la figure 7.2.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Donnez l'archétype de chacune de ces notions : une amende, un rayon de la bibliothèque, un auteur, un fournisseur de livres, une commande de livres.
2. ★★ Écrivez en Java 17 le rôle `Bibliothecaire` (un matricule, une personne), et un test qui montre qu'une même personne peut être membre et bibliothécaire.
3. ★★ Pourquoi une réservation pointe-t-elle vers un `Livre` et un emprunt vers un `Exemplaire` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★★ — Les adhésions

La bibliothèque fait payer une adhésion annuelle, selon plusieurs formules (étudiant, adulte, famille), chacune avec une durée et un tarif. Modélisez-la en couleurs : quel est le moment-intervalle ? la description ? Reliez votre modèle à `Personne` et `Membre`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Rose = moment-intervalle (événement daté) ; jaune = rôle ; vert = partie, lieu ou chose ; bleu = description.
- Une chose, décrite par une description, joue un rôle dans un moment-intervalle.
- Le modèle colorié de la bibliothèque (figure 7.2) sert de référence aux tomes suivants.
</div>

# Projet de synthèse : les réservations {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- suivre une fonctionnalité de bout en bout : besoin, modèle, comportement, code, tests ;
- utiliser chaque diagramme du livre au bon moment ;
- livrer un code Java 17 dont chaque comportement dessiné est testé.
</div>

<div class="box clair" markdown="1">
En clair

Quand tous les exemplaires d'un livre sont prêtés, le membre peut le **réserver**. Dès qu'un exemplaire revient, le premier membre en attente est prévenu, et il a 7 jours pour venir le chercher. Nous allons modéliser cette fonctionnalité étape par étape, comme dans un vrai projet, puis la coder.
</div>

## Étape 1 — Le besoin

@@uml cas-reservation|Figure 8.1 — Les cas d'utilisation des réservations.@@

« Prévenir le membre » **étend** « Rendre un livre » : il ne se produit que si quelqu'un a réservé ce livre.

## Étape 2 — Le modèle

La réservation est un **moment-intervalle** (rose) : elle a une date, une durée de validité, et l'on veut en garder la trace. Elle relie un **rôle** (le membre) à une **description** (le livre) : on ne réserve pas un exemplaire précis. Elle figure déjà dans le modèle de référence (figure 7.2).

## Étape 3 — La vie d'une réservation

@@uml etats-reservation|Figure 8.2 — La vie d'une réservation : un état enregistré, modifié par des décisions.@@

Cette fois, l'état est **enregistré** : annuler ou honorer sont des décisions, et l'on veut savoir après coup qu'une réservation a été annulée plutôt qu'expirée. Chaque transition devient une méthode. Toute transition absente du diagramme lève une exception, de même que le retrait trop tardif : il fait expirer la réservation **et** refuse de l'honorer, comme l'indique l'action `/ refus` de la figure :

@@frag java UML:JAVA/reservations/Reservation.java|    /** Un exemplaire|    private void exiger@@

## Étape 4 — Le scénario

Quand un livre est rendu, le bibliothécaire enregistre le retour, puis le service des réservations prévient la première personne en attente :

@@uml sequence-reservation|Figure 8.3 — Un exemplaire revient : la première réservation en attente devient disponible.@@

@@frag java UML:JAVA/reservations/ServiceReservation.java|public class ServiceReservation|EOF@@

## Étape 5 — Les tests

Un test par chemin du diagramme d'états, et les scénarios de la séquence :

@@frag java UML:TEST/reservations/ReservationTest.java|    @Test\n    void cheminNormal|    @Test\n    void annuler@@

@@frag java UML:TEST/reservations/ServiceReservationTest.java|    @Test\n    void premierArrive|    @Test\n    void personneNAttend@@

`mvn test` exécute les 25 tests du projet. *Sortie attendue,* après le détail par classe de test : `Tests run: 25, Failures: 0, Errors: 0, Skipped: 0`, puis `BUILD SUCCESS`.

## Étape 6 — Vérifier le découpage

Le nouveau paquet `reservations` dépend de `catalogue` et de `membres`, et de rien d'autre : `jdeps` le confirme (figure 6.2). Aucun cycle n'a été introduit.

<div class="box tp" markdown="1">
TP guidé 8 — Les réservations, du dessin au code

1. Dessinez les figures 8.1 et 8.2 **avant** d'ouvrir le code.
2. Écrivez l'`enum EtatReservation` à partir des états du diagramme, puis la classe `Reservation` : une méthode par transition, `IllegalStateException` pour les autres.
3. Écrivez `ReservationTest` : un test par chemin du diagramme, un test des transitions interdites.
4. Écrivez `ServiceReservation` et son test de file d'attente (premier arrivé, premier servi).
5. Lancez `mvn test` puis `jdeps` : 25 tests verts, aucun cycle.
</div>

<div class="box exo" markdown="1">
Défis

1. ★★ **Réservation réservée.** Un membre ne doit pas pouvoir emprunter le dernier exemplaire disponible d'un livre si un autre membre l'a réservé et a été prévenu. Où placer cette règle ? Dessinez la séquence modifiée de l'emprunt.
2. ★★ **Expiration automatique.** Aujourd'hui, une réservation ne passe à `Expiree` que si le membre vient trop tard. Proposez un moyen de faire expirer les réservations oubliées, puis de prévenir le membre suivant.
3. ★★★ **Historique.** Ajoutez à `ServiceReservation` une méthode qui renvoie toutes les réservations d'un membre, avec leur état. Écrivez le test.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une fonctionnalité se modélise dans l'ordre : cas d'utilisation, modèle de classes, états, séquences, puis code.
- Chaque diagramme produit des tests : variantes des cas, transitions des états, branches des séquences.
- `jdeps` vérifie que le découpage dessiné est respecté.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés en Java ont été compilés et testés (Java 17, JUnit 5). Les diagrammes ont été rendus par PlantUML, ce qui vérifie leur syntaxe, mais un diagramme de conception n'a pas de « bonne réponse » unique : comparez votre raisonnement plutôt que votre dessin.

## Chapitre 0

**Exercice 1** — (a) documentation ; (b) croquis ; (c) plan.

**Exercice 2** — Par exemple : le texte se range dans Git avec le code et l'on voit ce qui a changé d'une version à l'autre ; on le corrige en quelques secondes sans redessiner ; l'outil place les boîtes tout seul.

**Exercice 3** — Par exemple, un diagramme de classes de tous les DTO d'une API, avec leurs accesseurs : il n'apprend rien que le code ne dise déjà, et sera faux à la prochaine modification.

## Chapitre 1

**Exercice 1** — *Rendre un livre.* Acteur : le bibliothécaire. Objectif : enregistrer le retour d'un exemplaire. Scénario : (1) le bibliothécaire scanne l'exemplaire ; (2) le système retrouve l'emprunt en cours ; (3) il enregistre la date de retour ; (4) il affiche l'éventuelle pénalité. Variantes : 2a. aucun emprunt en cours pour cet exemplaire : le système le signale ; 4a. quelqu'un a réservé ce livre : le système prévient le membre (chapitre 8).

**Exercice 2**

@@uml corr-cas|Corrigé 1.2 — Réserver inclut la recherche du livre, emprunter l'identification du membre.@@

**Exercice 3** — Non : calculer une pénalité ne donne pas, à lui seul, un résultat attendu par un acteur. C'est une étape d'autres cas (« Rendre un livre », « Vérifier ses pénalités »), ou une règle métier, qui deviendra une méthode.

**Mini-projet 1** — *Prolonger un emprunt.* Acteur : le membre. Objectif : garder le livre plus longtemps. Scénario : (1) le membre désigne l'emprunt ; (2) le système vérifie qu'il est en cours et sans retard ; (3) il repousse la date de fin de 7 jours et l'affiche. Variantes : 2a. l'emprunt est déjà rendu : refus ; 2b. l'emprunt est en retard : refus, le membre doit d'abord rendre le livre ; 2c. le livre est réservé par un autre membre : refus (règle à décider avec la bibliothèque). Les variantes 2a et 2b correspondent aux gardes du diagramme d'états (figure 5.1).

## Chapitre 2

**Exercice 1**

@@uml corr-membre|Corrigé 2.1 — La classe Membre.@@

**Exercice 2** — `~` (package) : seul le paquet `catalogue`, donc `Livre.ajouterExemplaire`, peut créer un exemplaire. C'est la traduction de la composition (chapitre 3).

**Exercice 3**

```java
public class Exemplaire {
    private String codeBarre;
    public String codeBarre() { ... }
    public Livre livre() { ... }
}
```

**Mini-projet 2** — Réponse libre. Un bon diagramme montre les cinq méthodes REST de `LivreResource` avec leur adresse en note (`GET /livres`, `POST /livres`…), le record `LivreDto` et ses composants, et une dépendance `LivreResource ..> LivreDto`.

## Chapitre 3

**Exercice 1** — Un emprunt concerne exactement un exemplaire ; un exemplaire peut faire l'objet de plusieurs emprunts (au fil du temps) ; un emprunt concerne exactement un membre ; un livre a de zéro à plusieurs exemplaires ; un exemplaire appartient à exactement un livre.

**Exercice 2** — `Clock` et `PolitiqueRetard` sont tous deux des **champs** de `ServiceEmprunt`, gardés pendant toute sa vie : ce sont des associations. Une dépendance serait un objet reçu seulement en paramètre d'une méthode, comme `Membre` dans `emprunter(Membre, Livre)`.

**Exercice 3** — Un exemplaire n'a pas de sens sans son livre et ne change jamais de livre : composition. Un emprunt, lui, ne possède pas l'exemplaire : l'exemplaire existe avant lui et lui survit, et sera emprunté par d'autres.

**Mini-projet 3**

@@uml corr-auteur|Corrigé 3.3 — Un livre a au moins un auteur.@@

En Java : un champ `List<Auteur> auteurs` dans `Livre`, jamais vide (vérifié dans le constructeur) ; `Auteur` ne connaît pas ses livres, sauf besoin réel.

## Chapitre 4

**Exercice 1**

@@uml corr-objets|Corrigé 4.1 — Deux emprunts, deux exemplaires, deux membres.@@

**Exercice 2** — D'après `ServiceEmprunt.rendre` du projet Quarkus :

@@uml corr-sequence-rendre|Corrigé 4.2 — Le retour d'un livre dans l'API Quarkus.@@

**Exercice 3** — Le service publie lui-même l'événement (`evenements` est un champ `Event<EmpruntEffectue>` qu'il possède) ; on dessine donc un message de l'objet vers lui-même. Les observateurs (`JournalEmprunts`) pourraient être ajoutés comme une ligne de vie supplémentaire.

**Mini-projet 4** — Réponse libre : une ligne de vie `:ServiceEmprunt`, un cadre `loop` « pour chaque emprunt du membre » contenant `e.joursDeRetard(aujourd'hui)` puis `politique.penalite(jours)`, et le retour de la somme.

## Chapitre 5

**Exercice 1** — Le 22 décembre, la fin prévue est atteinte mais pas dépassée : l'emprunt est encore en cours. Le 23, il est en retard d'un jour. C'est ce que vérifie `enCoursPuisEnRetardAvecLeTemps` (`J0.plusDays(21)` en cours, `J0.plusDays(22)` en retard).

**Exercice 2**

@@uml corr-etats-perdu|Corrigé 5.2 — Un emprunt en retard peut être déclaré perdu.@@

**Exercice 3** — Enregistré : déclarer un livre perdu est une **décision** (du membre ou du bibliothécaire), pas une simple conséquence des dates. Il faut un champ, par exemple une date de déclaration de perte.

**Mini-projet 5** — Pas de nouvel état : une **garde** sur la transition `prolonger` : `prolonger [pas encore prolongé]`. En Java, `prolonger` vérifie `finPrevue.equals(debut.plusDays(21))` (ou un booléen `prolonge`) avant de repousser la date, et le test ajoute un cas « deuxième prolongation refusée ». (Ce corrigé n'est pas intégré au projet, qui garde la règle du chapitre.)

## Chapitre 6

**Exercice 1** — Non : passé 30 jours, la pénalité retomberait à 0, donc **décroîtrait**. Le test `jamaisNegativeNiDecroissante` échouerait.

**Exercice 2** — `jdeps` affiche alors deux lignes en sens inverse, signe d'un cycle (sortie relevée sur une copie du projet) :

```text
fr.exemple.bibliotheque.catalogue  -> fr.exemple.bibliotheque.emprunts
fr.exemple.bibliotheque.emprunts   -> fr.exemple.bibliotheque.catalogue
```

**Exercice 3** — **D**, l'inversion des dépendances : le service dépend d'une abstraction du temps. Cela permet aux tests de lui donner une horloge réglable (`HorlogeReglable`) et de faire passer 25 jours en une ligne.

**TP 6, politique étudiante**

@@frag java UML:JAVA/emprunts/PolitiqueEtudiant.java|public class|EOF@@

**Mini-projet 6** — Sortie de `jdeps` sur le projet Quarkus :

```text
fr.exemple.bibliotheque.emprunt  -> fr.exemple.bibliotheque.commun
fr.exemple.bibliotheque.emprunt  -> fr.exemple.bibliotheque.livre
fr.exemple.bibliotheque.emprunt  -> fr.exemple.bibliotheque.membre
fr.exemple.bibliotheque.livre    -> fr.exemple.bibliotheque.commun
fr.exemple.bibliotheque.membre   -> fr.exemple.bibliotheque.commun
```

@@uml corr-paquets-quarkus|Corrigé 6 — Pas de cycle ; commun est le paquet le plus bas.@@

## Chapitre 7

**Exercice 1** — Une amende : moment-intervalle (rose) ; un rayon : lieu (vert) ; un auteur : partie (vert), qui joue le rôle d'auteur d'un livre si l'on veut être précis ; un fournisseur : rôle (jaune) joué par une organisation (vert) ; une commande : moment-intervalle (rose).

**Exercice 2**

@@file java UML:JAVA/membres/Bibliothecaire.java@@

@@frag java UML:TEST/membres/RolesTest.java|    @Test|EOF@@

**Exercice 3** — À l'emprunt, on repart avec un exemplaire précis, celui qu'on a dans les mains. À la réservation, n'importe quel exemplaire fera l'affaire : on réserve la description (le livre), et l'exemplaire n'est choisi qu'au moment où il revient.

**Mini-projet 7**

@@uml corr-adhesion|Corrigé 7 — L'adhésion est le moment-intervalle, la formule la description.@@

## Chapitre 8

**Défi 1** — La règle appartient à `ServiceEmprunt.emprunter` : avant de choisir un exemplaire libre, il demande au service des réservations si une réservation `DISPONIBLE` attend ce livre pour un **autre** membre. Dans la séquence, un appel `reservations.reservePourUnAutre(livre, membre)` s'ajoute avant la boucle, avec un cadre `alt` qui refuse l'emprunt. Attention au sens des dépendances : `emprunts` dépendrait alors de `reservations`, ce qui reste sans cycle tant que `reservations` ne dépend pas de `emprunts`.

**Défi 2** — Une méthode `expirer(aujourdhui)` qui passe en `EXPIREE` toutes les réservations `DISPONIBLE` dont la limite est dépassée, appelée chaque jour (une tâche planifiée, par exemple `@Scheduled` dans Quarkus) ; pour chaque réservation expirée, on appelle `exemplaireRendu(livre, aujourdhui)` pour prévenir le membre suivant. Dans le diagramme d'états, la transition `Disponible --> Expiree` devient un événement temporel `when(aujourd'hui > limiteRetrait)`.

**Défi 3** — Réponse libre (non intégrée au projet) : `reservations.stream().filter(r -> r.membre() == membre).toList()`, et un test qui crée deux réservations pour deux membres différents.

# Aide-mémoire : la notation UML et PlantUML {.annexe .b}

## Classes

| UML | PlantUML | Java |
|---|---|---|
| classe | `class Livre` | `class Livre` |
| classe abstraite (italique) | `abstract class Document` | `abstract class` |
| interface | `interface PolitiqueRetard` | `interface` |
| énumération | `enum EtatEmprunt { EN_COURS }` | `enum` |
| attribut | `- titre : String` | `private String titre;` |
| opération | `+ rendre(date : LocalDate)` | `public void rendre(LocalDate date)` |
| statique (souligné) | `{static}` | `static` |
| stéréotype | `class Emprunt <<moment-interval>>` | — (ou une annotation) |
| couleur | `class Emprunt #FFD1DC` | — |

## Relations

| Relation | PlantUML | Java |
|---|---|---|
| héritage | <code>Document &lt;&#124;-- Livre</code> | `extends` |
| réalisation | <code>PolitiqueRetard &lt;&#124;.. PolitiqueStandard</code> | `implements` |
| association navigable | `Emprunt --> Membre` | un champ |
| association avec multiplicités | `Emprunt "*" --> "1" Membre` | un champ obligatoire |
| agrégation | `Rayon o-- Livre` | une collection d'objets qui vivent ailleurs |
| composition | `Livre *-- Exemplaire` | le tout crée et possède ses parties |
| dépendance | `ServiceEmprunt ..> Membre` | paramètre ou variable locale |

## Autres diagrammes

| Diagramme | PlantUML essentiel |
|---|---|
| cas d'utilisation | `actor Membre`, `usecase "Emprunter" as E`, `Membre --> E`, `A ..> B : <<include>>` |
| objets | `object "awa : Membre" as a { nom = "Awa" }`, `a --> e` |
| séquence | `participant S`, `A -> B : appel()`, `B --> A : retour`, `alt … else … end`, `opt`, `loop`, `create` |
| états | `[*] --> EnCours : emprunter`, `A --> B : evt [garde] / action`, `B --> [*]` |
| paquets | `package catalogue`, `emprunts ..> catalogue` |

## Les couleurs de Coad

| Archétype | Couleur | Code PlantUML utilisé dans ce livre |
|---|---|---|
| moment-intervalle | rose | `#FFD1DC` |
| rôle | jaune | `#FFF4B3` |
| partie, lieu, chose | vert | `#CDEFC5` |
| description | bleu | `#CCE3FF` |

## Commandes

| Commande | Effet |
|---|---|
| `java -jar plantuml.jar -tsvg fichier.puml` | produire un SVG (`-tpng` pour une image PNG) |
| `!pragma layout smetana` (dans le fichier) | mise en page sans Graphviz |
| `mvn test` | lancer les tests du projet |
| `jdeps -verbose:package -e "fr\.exemple.*" target/classes` | dépendances réelles entre paquets |

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni diagramme n'en est repris, et tout le code a été écrit et testé pour ce livre.

| Chapitres | Ouvrage |
|---|---|
| 0 à 6 | Robert C. Martin, *UML for Java Programmers*, Prentice Hall, 2003 — usages de la modélisation, diagrammes de classes, d'objets, de séquence, d'états, cas d'utilisation, paquets, principes de conception (SOLID, dépendances acycliques). |
| 7 et 8 | Peter Coad, Eric Lefebvre, Jeff De Luca, *Java Modeling in Color with UML: Enterprise Components and Process*, Prentice Hall, 1999 — les quatre archétypes, leurs couleurs et le composant neutre. |
| 0 et annexe B | Documentation de PlantUML — https://plantuml.com/ |
| 6 | Documentation de `jdeps` (JDK 17) — https://docs.oracle.com/en/java/javase/17/docs/specs/man/jdeps.html |
