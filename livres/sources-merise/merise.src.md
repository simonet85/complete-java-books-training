% Merise
<style>
/* propre au tome Merise : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.4pt; line-height: 1.25; }
/* le code très long se coupe au lieu d'élargir la page, ce qui réduirait tout le livre */
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
figure.uml { break-inside: avoid; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Merise<br>concevoir la base de la bibliothèque</div>
  <div class="s">Dictionnaire des données, dépendances fonctionnelles, MCD, MLD,<br>normalisation, modèle physique Oracle, traitements (MCT, MOT)</div>
  <div class="rule"></div>
  <div class="m">Merise · Oracle 21c XE · Java 17 · PlantUML<br>Projet fil rouge : la base de la bibliothèque, de la fiche papier aux tables</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le treizième de la série. Le tome *SQL et Oracle* vous a appris à **interroger** une base ; celui-ci apprend à la **concevoir**, avec **Merise**, la méthode de conception française née à la fin des années 1970 et toujours enseignée. On part des documents de la bibliothèque (une fiche d'emprunt), on en tire les données et leurs dépendances, on dessine un modèle conceptuel, on le traduit en tables, on vérifie qu'il est bien normalisé, et on le crée dans Oracle. Puis on décrit les **traitements** : ce qui se passe quand un membre emprunte ou rend un livre.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Un modèle se vérifie, comme du code

Un schéma Merise reste sur le papier, et le papier ne se trompe jamais tout seul. Ce livre s'appuie donc sur un petit outil écrit en Java 17 pour lui, `merise`, qui **calcule** ce que la méthode demande : clés, formes normales, règles de passage au modèle logique, script SQL. Chaque résultat imprimé est la sortie réelle de l'outil ou d'Oracle 21c XE, obtenue dans Git Bash sous Windows 11. Les règles que l'outil applique sont celles du livre : vous pouvez lire son code (13 tests JUnit) pour les comprendre, et vérifier vos réponses avec lui.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Git Bash, Docker Desktop, et le conteneur Oracle `biblio-oracle` créé au tome *SQL et Oracle* (`docker start biblio-oracle` le relance). Le livre y crée un utilisateur à lui, `merise`, sans toucher à celui du tome 4.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Les données</p>
<p><span class="n">0</span>L'atelier : Merise, ses niveaux, et l'outil du livre</p>
<p><span class="n">1</span>Le dictionnaire des données et les dépendances fonctionnelles</p>
<p><span class="n">2</span>Le MCD : entités, associations, cardinalités</p>
<p><span class="n">3</span>Lire et corriger un MCD : les cas particuliers</p>
<p><span class="n">4</span>Du MCD au MLD : les règles de passage</p>
<p><span class="n">5</span>La normalisation</p>
<p><span class="n">6</span>Le modèle physique sur Oracle</p>
<p class="tp-part">Les traitements, et la synthèse</p>
<p><span class="n">7</span>Les traitements : flux, MCT, MOT</p>
<p><span class="n">8</span>Projet de synthèse : réservations et pénalités</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : Merise</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

On conçoit la base de la bibliothèque comme si elle n'existait pas encore. Le code est dans `code/bibliotheque-merise` :

| Dossier | Contenu |
|---|---|
| `outil/` | l'outil `merise` (Java 17, Maven) : dépendances, formes normales, MCD, MLD, SQL, dessins |
| `modeles/` | les modèles du livre : `*.df` (dépendances), `*.mcd` (modèles conceptuels), `emprunts.csv` |
| `sql/` | les scripts SQL : données, compléments du modèle physique, procédures ; `schema*.sql` sont produits par l'outil |
| `diagrammes/` | les dessins (PlantUML) : produits par l'outil, ou dessinés à la main pour les traitements |
| `chapitres/`, `sorties/` | les commandes de chaque chapitre, et leurs résultats |

</section>

# L'atelier : Merise, ses niveaux, et l'outil du livre {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- savoir à quoi sert une méthode de conception ;
- connaître les trois niveaux de Merise, et la séparation des données et des traitements ;
- construire et lancer l'outil du livre.
</div>

<div class="box clair" markdown="1">
En clair

Avant de créer des tables, il faut savoir **quelles** tables créer. Une base mal conçue se paie longtemps : données en double, contradictions, requêtes compliquées. Merise donne une démarche : comprendre d'abord **ce que** l'on gère, puis **comment** on l'organise, enfin **avec quoi** on le réalise.
</div>

## Pourquoi une méthode

Une bibliothèque tient ses emprunts dans un tableur, une ligne par emprunt : le nom du membre, son téléphone, le titre, la date. Tout va bien, jusqu'au jour où Awa Diallo change de numéro de téléphone : il faut le corriger sur chacune de ses lignes, et on en oublie une. Le tableur contient alors deux numéros pour la même personne, et personne ne sait lequel est le bon. Le problème ne vient pas du tableur : il vient de la **conception**. Le téléphone d'un membre n'a rien à faire sur la ligne d'un emprunt. Merise apprend à voir cela avant d'écrire la première table.

## Trois niveaux, deux côtés

Merise sépare les **données** (ce que l'on mémorise) et les **traitements** (ce que l'on fait), et les décrit à trois niveaux, du plus stable au plus technique :

| Niveau | La question | Données | Traitements |
|---|---|---|---|
| **conceptuel** | quoi ? | MCD : modèle conceptuel des données | MCT : modèle conceptuel des traitements |
| **organisationnel / logique** | qui, où, quand ? sous quelle forme ? | MLD : modèle logique des données (des tables) | MOT : modèle organisationnel des traitements |
| **physique** | avec quels outils ? | MPD : modèle physique (le SQL d'Oracle) | les programmes |

Le niveau conceptuel change rarement : une bibliothèque prête des livres à des membres depuis toujours. Le niveau physique change souvent : Oracle aujourd'hui, autre chose demain. En séparant les niveaux, on ne refait que ce qui a changé.

Côté données, le chemin de ce livre est le suivant :

1. lire les documents et dresser le **dictionnaire des données** (chapitre 1) ;
2. trouver les **dépendances fonctionnelles** entre ces données (chapitre 1) ;
3. dessiner le **MCD** : entités, associations, cardinalités (chapitres 2 et 3) ;
4. le traduire en **MLD**, par des règles (chapitre 4) ;
5. vérifier la **normalisation** (chapitre 5) ;
6. écrire le **MPD** pour Oracle et le tester (chapitre 6).

Le chapitre 7 décrit les traitements ; le chapitre 8 refait tout le chemin pour une nouvelle demande.

## L'outil du livre

L'outil `merise` est un programme Java 17 sans bibliothèque, construit avec Maven. Ses tests vérifient les règles du livre sur de petits exemples :

@@cmd ch00/01-construire@@

Le fichier `outils.sh` définit le raccourci `merise`, qui lance le programme, et `sql`, qui envoie des scripts à Oracle sous l'utilisateur `merise` :

@@file bash outils.sh@@

Sans argument, l'outil rappelle ses commandes :

@@cmd ch00/02-aide@@

<div class="box piege" markdown="1">
Piège : croire que l'outil conçoit à votre place

L'outil calcule à partir de ce que vous lui donnez : des dépendances, un MCD. Si vous oubliez une donnée ou écrivez une dépendance fausse, il en tire, très proprement, des conclusions fausses. La conception reste un travail de compréhension du métier, avec les gens qui le pratiquent : l'outil vérifie votre raisonnement, il ne le remplace pas.
</div>

<div class="box tp" markdown="1">
TP guidé 0 — Préparer l'atelier

1. Relancez Oracle : `docker start biblio-oracle`.
2. Dans `code/bibliotheque-merise`, lancez `bash remise-a-zero.sh` : il crée l'utilisateur `merise`.
3. Construisez l'outil (`cd outil && ./mvnw package`), puis lancez `source outils.sh` et `merise`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Citez les trois niveaux de Merise et le modèle de données de chacun.
2. ★ Pourquoi le niveau conceptuel change-t-il moins souvent que le niveau physique ?
3. ★★ Dans l'exemple du téléphone, quelle donnée est mal placée, et où devrait-elle être ?
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — Les documents de la bibliothèque

Listez les documents papier ou écrans qu'utilise une bibliothèque : carte de membre, fiche d'emprunt, lettre de relance, bon de commande... Pour chacun, notez les informations qu'il contient. C'est la matière première du chapitre 1.
</div>

<div class="box retenir" markdown="1">
À retenir

- Merise sépare **données** et **traitements**, à trois niveaux : conceptuel, organisationnel ou logique, physique.
- MCD → MLD → MPD pour les données ; MCT → MOT pour les traitements.
- Une mauvaise conception se paie en données contradictoires ; elle se voit avant la première table.
</div>

# Le dictionnaire des données et les dépendances fonctionnelles {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- dresser le dictionnaire des données à partir d'un document ;
- reconnaître homonymes, synonymes et données calculées ;
- écrire des dépendances fonctionnelles, et les mettre à l'épreuve de données réelles ;
- calculer une fermeture et une clé.
</div>

<div class="box clair" markdown="1">
En clair

Une **dépendance fonctionnelle** se lit « connaissant A, je connais B » : connaissant le numéro d'un membre, je connais son nom. On l'écrit `num_membre → nom_membre`. Ces petites phrases portent toute la structure de la future base : ce qui dépend de quoi dit ce qui doit aller ensemble.
</div>

## Le dictionnaire des données

On part d'un document réel : la **fiche d'emprunt** que remplit l'accueil, une ligne par livre emprunté. On relève chaque information, on lui donne un nom court et unique, un type, et on note sa nature :

| Nom | Signification | Type | Remarque |
|---|---|---|---|
| `num_membre` | numéro de la carte de membre | numérique, 6 | |
| `nom_membre`, `prenom_membre` | nom et prénom du membre | texte, 40 | « nom » seul serait un **homonyme** : l'auteur et l'éditeur ont aussi un nom |
| `telephone` | téléphone du membre | texte, 20 | facultatif |
| `date_inscription` | date d'inscription | date | |
| `code_barre` | étiquette collée sur l'exemplaire | texte, 10 | « numéro d'exemplaire » sur l'ancienne fiche : un **synonyme**, on n'en garde qu'un |
| `etat` | état de l'exemplaire | texte, 10 | neuf, bon, abîmé, perdu |
| `isbn`, `titre`, `annee` | le livre | texte 13, texte 80, numérique 4 | |
| `num_editeur`, `nom_editeur` | l'éditeur | numérique 4, texte 40 | |
| `date_emprunt`, `date_retour` | dates de l'emprunt | date | `date_retour` est vide tant que le livre n'est pas rendu |
| ~~`date_retour_prevue`~~ | date limite de retour | date | **calculée** : `date_emprunt` + 21 jours ; on ne la mémorise pas |

Trois pièges classiques sont dans ce tableau. Un **homonyme** : un même mot pour deux informations (le nom du membre, le nom de l'auteur). Un **synonyme** : deux mots pour la même information (code-barres, numéro d'exemplaire). Une **donnée calculée** : elle se déduit des autres, la mémoriser c'est risquer qu'elle les contredise.

## Écrire les dépendances, puis les éprouver

On écrit les dépendances que l'on croit vraies, en se posant chaque fois la question : « connaissant ceci, ai-je **une seule** valeur de cela ? ». Quelques hypothèses :

@@file text modeles/hypotheses.df@@

Des hypothèses se vérifient. Le fichier `emprunts.csv` contient quelques lignes de vraies fiches. Une seule paire de lignes de même source et de cible différente suffit à réfuter une dépendance :

@@cmd ch01/01-eprouver@@

Trois hypothèses tombent. Deux membres s'appellent Diallo ; deux éditions des *Misérables* ont deux ISBN ; un exemplaire est emprunté par plusieurs membres, à des dates différentes. Le code qui cherche la paire contraire :

@@frag java outil/src/main/java/fr/exemple/merise/df/Echantillon.java|    /** Deux lignes de même source|    private List<String> valeurs@@

<div class="box piege" markdown="1">
Piège : des données qui ne réfutent rien ne prouvent rien

Six lignes qui respectent `isbn → titre` ne prouvent pas que la dépendance est vraie : elles ne l'ont simplement pas encore contredite. Les données servent à **réfuter** ; seule la règle du métier **confirme**. « Un ISBN désigne-t-il toujours un seul titre ? » se demande au bibliothécaire, pas au tableur. Et `code_barre → num_membre` montre qu'une dépendance peut être vraie **à un instant** (un exemplaire n'est chez qu'un seul membre à la fois) et fausse **dans la durée** : la base, elle, garde l'historique.
</div>

## Les dépendances de la fiche

Après ces vérifications, les dépendances retenues :

@@file text modeles/fiche-emprunt.df@@

La dernière ligne dit qu'un emprunt se repère par le membre, l'exemplaire **et la date** : le même membre peut emprunter deux fois le même exemplaire. Retenez-le : le chapitre 3 y reviendra.

## La fermeture : tout ce qu'un attribut détermine

En suivant les flèches de proche en proche, on obtient tout ce qu'un ensemble d'attributs détermine : sa **fermeture**, notée X⁺. Connaissant le code-barres, je connais l'ISBN, donc le titre, donc l'éditeur :

@@cmd ch01/02-fermeture@@

Le calcul est une boucle : tant qu'une dépendance a sa source dans l'ensemble et pas sa cible, on ajoute la cible.

@@frag java outil/src/main/java/fr/exemple/merise/df/Dependances.java|    /** X+ : tous les attributs|    public boolean implique@@

## La clé

Une **clé** est un plus petit ensemble d'attributs dont la fermeture contient tous les attributs. Un attribut qui n'est jamais à droite d'une flèche ne se déduit de rien : il fait partie de toutes les clés.

@@cmd ch01/03-cles@@

`num_membre`, `code_barre` et `date_emprunt` ne sont jamais à droite : la clé est faite des trois. La fermeture de `{num_membre, code_barre}` ci-dessus manquait justement de `date_emprunt` et de `date_retour`.

## Le graphe des dépendances

L'outil dessine les dépendances : une flèche par dépendance, et un ovale pour une source composée.

@@sh ch01/04-graphe@@

@@uml graphe-fiche|Le graphe des dépendances de la fiche d'emprunt (dessiné par l'outil)@@

Le graphe montre déjà les futures tables : le groupe autour de `num_membre` (le membre), celui de `code_barre` (l'exemplaire), celui de `isbn` (le livre), celui de `num_editeur` (l'éditeur), et l'ovale (l'emprunt).

<div class="box tp" markdown="1">
TP guidé 1 — Une hypothèse de plus

1. Ajoutez à `hypotheses.df` la ligne `telephone -> num_membre` (un téléphone n'appartient-il qu'à un membre ?).
2. Relancez `merise eprouver` : la dépendance tient-elle sur ces données ?
3. Ajoutez une ligne à `emprunts.csv` qui la réfute (un enfant qui donne le téléphone de sa mère, par exemple).
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Donnez un homonyme, un synonyme et une donnée calculée de la bibliothèque, autres que ceux du tableau.
2. ★ Pourquoi `nom_membre → num_membre` est-elle fausse ?
3. ★★ Calculez à la main {isbn}⁺ avec les dépendances de la fiche, puis vérifiez avec l'outil.
4. ★★ Pourquoi `date_emprunt` fait-elle partie de la clé ?
5. ★★★ Une fiche porte aussi le « nombre d'emprunts en cours du membre ». Est-ce une donnée du dictionnaire ? Justifiez.
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — La carte de membre

Dressez le dictionnaire des données de la carte de membre (numéro, nom, prénom, adresse, date de naissance, catégorie adulte ou enfant, tarif de la catégorie...). Écrivez ses dépendances dans un fichier `carte.df` et demandez à l'outil la clé et la fermeture de `num_membre`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Le **dictionnaire** donne à chaque donnée un nom unique, un type, une signification ; il chasse homonymes, synonymes et données calculées.
- `A → B` : connaissant A, on connaît une seule valeur de B.
- Les données **réfutent** une dépendance ; seule la règle du métier la confirme.
- La **fermeture** X⁺ suit les flèches ; une **clé** est un plus petit ensemble dont la fermeture contient tout.
</div>

# Le MCD : entités, associations, cardinalités {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- reconnaître les entités, leurs propriétés et leur identifiant ;
- relier les entités par des associations ;
- lire et écrire des cardinalités ;
- vérifier les règles de construction d'un MCD.
</div>

<div class="box clair" markdown="1">
En clair

Le **MCD** est un dessin : des rectangles pour les **entités** (les « choses » que l'on gère : membre, livre), des ovales pour les **associations** (les liens entre elles : un membre emprunte un exemplaire), et sur chaque trait deux nombres, les **cardinalités**, qui disent combien de fois une chose peut participer au lien.
</div>

## Entités et identifiants

Une **entité** regroupe des propriétés qui dépendent toutes d'une même propriété, son **identifiant**. Les groupes du graphe du chapitre 1 deviennent des entités : MEMBRE (identifiant `num_membre`), EXEMPLAIRE (`code_barre`), LIVRE (`isbn`), EDITEUR (`num_editeur`). On y ajoute AUTEUR, qui n'était pas sur la fiche d'emprunt mais sur la fiche du catalogue. Une **occurrence** est un exemple concret : Awa Diallo est une occurrence de MEMBRE.

## Associations et cardinalités

Une **association** relie des entités. On la nomme par un verbe : un exemplaire CORRESPOND à un livre, un éditeur PUBLIE un livre. Sur chaque patte, deux cardinalités, **minimum,maximum**, répondent à la question « pour **une** occurrence de cette entité, combien de fois participe-t-elle à l'association ? » :

| Cardinalités | Se lit, pour une occurrence de l'entité |
|---|---|
| `0,1` | au plus une fois |
| `1,1` | exactement une fois |
| `0,n` | autant de fois qu'on veut, éventuellement jamais |
| `1,n` | au moins une fois |

Ainsi, entre EXEMPLAIRE et CORRESPONDRE, `1,1` : un exemplaire correspond à exactement un livre. Entre LIVRE et CORRESPONDRE, `1,n` : un livre a au moins un exemplaire. Une association peut porter des **propriétés** qui ne dépendent d'aucune entité seule : la date d'un emprunt dépend du membre **et** de l'exemplaire.

## Le MCD dans un fichier

L'outil lit un MCD écrit en texte. Un premier jet, d'après le dictionnaire :

@@file text modeles/premier-jet.mcd@@

`*` marque l'identifiant, `?` une propriété facultative, et chaque patte d'association commence par `-`. On le vérifie :

@@cmd ch02/01-premier-jet-erreur@@

<div class="box piege" markdown="1">
Piège : les homonymes reviennent par la fenêtre

Le dictionnaire avait écarté le « nom » sans précision ; il revient au moment de dessiner, parce qu'on pense « une entité, son nom ». Merise impose qu'une propriété n'appartienne qu'à **un seul** objet du MCD. Ce n'est pas du zèle : au chapitre 4, chaque propriété deviendra une colonne, et une requête qui joint membres et auteurs aurait deux colonnes `nom` qu'il faudrait distinguer à chaque fois.
</div>

L'outil vérifie les règles de construction : un identifiant par entité, une propriété dans un seul objet, des cardinalités permises, au moins deux pattes par association, et quelques règles de forme que le chapitre 3 présente. Une fois les homonymes renommés, la version 1 :

@@file text modeles/bibliotheque-v1.mcd@@

@@cmd ch02/02-verifier@@

@@uml mcd-v1|Le MCD de la bibliothèque, version 1 (dessiné par l'outil à partir du fichier)@@

On lit le MCD association par association, dans les deux sens. ECRIRE : un livre est écrit par au moins un auteur (`1,n`), un auteur a écrit au moins un livre (`1,n` : on ne garde que les auteurs du fonds). PUBLIER : un livre a exactement un éditeur (`1,1`), un éditeur peut n'avoir aucun livre chez nous (`0,n`). EMPRUNTER : un membre peut n'avoir jamais emprunté (`0,n`), un exemplaire aussi.

<div class="box tp" markdown="1">
TP guidé 2 — Le genre

1. Ajoutez une entité GENRE (`*code_genre`, `libelle`) et une association CLASSER entre LIVRE et GENRE.
2. Choisissez les cardinalités : un livre a-t-il un seul genre ? un genre peut-il être vide ?
3. Vérifiez avec `merise verifier`, puis dessinez avec `merise dessin` et ouvrez le fichier `.puml` dans IntelliJ (extension PlantUML).
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Lisez à voix haute les cardinalités de PUBLIER dans les deux sens.
2. ★ Pourquoi `date_emprunt` est-elle une propriété de l'association EMPRUNTER et non du MEMBRE ?
3. ★★ La bibliothèque veut garder les auteurs dont elle n'a aucun livre (pour des suggestions d'achat). Que changez-vous ?
4. ★★ Que signifierait `0,1` entre EXEMPLAIRE et CORRESPONDRE ? Est-ce raisonnable ?
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — Les fournisseurs

La bibliothèque achète ses livres chez des fournisseurs ; chaque commande porte une date et concerne plusieurs livres, en une certaine quantité. Ajoutez au MCD les entités et associations nécessaires, vérifiez-les avec l'outil et dessinez-les.
</div>

<div class="box retenir" markdown="1">
À retenir

- **Entité** : un objet géré, avec un **identifiant** ; **association** : un lien, nommé par un verbe.
- Cardinalités `min,max` : pour **une** occurrence de l'entité, combien de participations.
- Une propriété appartient à un seul objet ; une propriété qui dépend de plusieurs entités va dans leur association.
</div>

# Lire et corriger un MCD : les cas particuliers {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce qu'une association permet et interdit ;
- choisir entre une entité et une association ternaire ;
- modéliser une association réflexive ;
- connaître les contraintes et la spécialisation de Merise 2.
</div>

<div class="box clair" markdown="1">
En clair

Un MCD peut être bien construit et pourtant faux : il respecte les règles de dessin, mais interdit ce que la bibliothèque fait tous les jours. On le relit donc avec des exemples concrets, comme on relit un programme avec des cas de test.
</div>

## Une association n'existe qu'une fois par couple

Une occurrence d'association est repérée par les occurrences qu'elle relie. Dans la version 1, une occurrence d'EMPRUNTER est repérée par **un membre et un exemplaire** : le couple (Awa, EX-0001) ne peut exister qu'une fois. Si Awa emprunte *Le Petit Prince* en septembre puis le relit en décembre, le second emprunt n'a pas de place. Le chapitre 1 l'avait pourtant dit : la clé d'un emprunt contient la date. Le chapitre 6 le montrera dans Oracle.

Deux corrections sont possibles.

**Une entité JOUR**, et une association ternaire : l'occurrence est alors repérée par le membre, l'exemplaire **et** la date.

@@file text modeles/emprunter-jour.mcd@@

@@cmd ch03/01-jour@@

@@uml mcd-jour|Première solution : une association ternaire avec une entité JOUR@@

Cette solution est fidèle au chapitre 1, mais l'entité JOUR est artificielle (un calendrier qu'on ne gère pas vraiment), et deux emprunts du même exemplaire par le même membre le même jour restent impossibles.

**Une entité EMPRUNT**, avec son propre identifiant, reliée au membre et à l'exemplaire par deux associations `1,1` : chaque emprunt est un objet, numéroté. C'est la solution retenue pour la version 2.

<div class="box piege" markdown="1">
Piège : une ternaire avec une patte « 1 »

Si l'une des pattes d'une association ternaire a une cardinalité maximale de 1, cette entité est reliée à **une seule** occurrence de l'association : les deux autres entités se déduisent d'elle. L'association cache alors deux associations binaires, et Merise demande de la décomposer. L'outil le refuse :

@@file text modeles/ternaire-faux.mcd@@

@@out ch03/02-ternaire-erreur@@
</div>

## Une association réflexive

Un enfant inscrit a un membre adulte **responsable**. L'association relie MEMBRE à lui-même : c'est une association **réflexive**. Pour savoir qui est qui, chaque patte reçoit un **rôle** : un enfant a au plus un responsable (`0,1`, rôle `enfant`), un responsable peut répondre de plusieurs enfants (`0,n`, rôle `responsable`).

## La version 2

@@file text modeles/bibliotheque.mcd@@

@@cmd ch03/03-version2@@

@@uml mcd-bibliotheque|Le MCD de la bibliothèque, version 2 : l'emprunt est une entité ; un enfant a un responsable@@

## Ce que le dessin ne dit pas (Merise 2)

La version suivante de la méthode, dite **Merise 2**, ajoute des notations que l'outil ne gère pas ; on les écrit sur le schéma et on les traduit à la main.

- **Contraintes entre associations**. *Exclusion* : un exemplaire ne peut pas être à la fois emprunté et en réparation. *Inclusion* : on ne peut réserver qu'un livre qui a au moins un exemplaire. *Totalité*, *partition* : chaque membre est soit adulte, soit enfant.
- **Spécialisation** (héritage) : ENFANT et ADULTE sont des sortes de MEMBRE ; ENFANT a un niveau scolaire, ADULTE une profession. Au niveau logique, trois traductions : une seule table MEMBRE avec toutes les colonnes et une colonne `categorie` ; une table par sorte, sans table MEMBRE ; ou une table MEMBRE et une table par sorte, reliées par la même clé. JPA propose les mêmes trois choix, avec l'annotation `@Inheritance`.
- **Agrégation** : une association peut être reliée à une autre entité, comme si elle était elle-même une entité.

<div class="box tp" markdown="1">
TP guidé 3 — Relire avec des exemples

1. Prenez la version 2 et racontez trois histoires : Awa emprunte deux fois le même livre ; Moussa, dix ans, s'inscrit ; un exemplaire est perdu.
2. Pour chacune, vérifiez que le MCD permet ce qui doit l'être et interdit ce qui doit l'être.
3. Notez ce que le MCD ne peut pas dire (par exemple : « au plus 3 emprunts en cours ») : ces règles iront dans les traitements (chapitre 7).
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi la version 1 interdit-elle à Awa de relire *Le Petit Prince* ?
2. ★ Dans l'association réflexive, pourquoi faut-il des rôles ?
3. ★★ Proposez une autre réflexive pour la bibliothèque : un livre est la suite d'un autre livre. Écrivez-la dans le format de l'outil et vérifiez-la.
4. ★★★ Comparez les deux corrections d'EMPRUNTER (JOUR ou EMPRUNT) selon trois critères : fidélité aux dépendances, simplicité, possibilité de deux emprunts le même jour.
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★ — Membres adultes et enfants

Modélisez la spécialisation de MEMBRE en ADULTE et ENFANT, puis écrivez les trois traductions possibles en tables (sur papier). Laquelle choisissez-vous pour la bibliothèque, et pourquoi ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Une occurrence d'association est repérée par les occurrences qu'elle relie : **une seule** par combinaison.
- Pour garder un historique, l'association devient souvent une **entité** (EMPRUNT).
- Une ternaire n'a pas de patte de maximum 1 ; une réflexive a des **rôles**.
- Merise 2 : contraintes entre associations, spécialisation, agrégation, traduites à la main.
</div>

# Du MCD au MLD : les règles de passage {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- traduire un MCD en tables par quatre règles ;
- lire la notation textuelle du MLD ;
- savoir ce que la traduction perd.
</div>

<div class="box clair" markdown="1">
En clair

Le **MLD** décrit des tables : leurs colonnes, leur **clé primaire**, leurs **clés étrangères**. On l'obtient du MCD sans réfléchir, par des règles. C'est ce qui fait l'intérêt de Merise : la réflexion est dans le MCD, la traduction est mécanique.
</div>

## Les quatre règles

1. Chaque **entité** devient une table ; son identifiant devient la clé primaire.
2. Une association **binaire** avec une patte de cardinalité maximale **1** disparaît : la table de cette entité reçoit, en **clé étrangère**, la clé de l'autre entité, et les propriétés de l'association. La clé étrangère est obligatoire si la patte est `1,1`, facultative si elle est `0,1`.
3. Si les **deux** pattes ont un maximum de 1 (`0,1`–`1,1`), la clé étrangère va du côté `1,1`, et elle est de plus **unique**.
4. Toute **autre** association (`n`–`n`, ou plus de deux pattes) devient une table, dont la clé primaire réunit les clés des entités reliées ; ses propriétés deviennent des colonnes.

Dans l'outil, les règles 2 à 4 tiennent en une boucle :

@@frag java outil/src/main/java/fr/exemple/merise/mld/Traducteur.java|        for (Association a : mcd.associations()) {|        return new Mld(ordonner@@

## Le MLD de la bibliothèque

@@cmd ch04/01-mld@@

La notation : la clé primaire entre crochets, `#` devant une clé étrangère. L'association réflexive a donné une clé étrangère `num_membre_responsable` dans la table MEMBRE elle-même : le rôle de la patte complète le nom de la colonne. Les règles sur les associations de la version 1 et de la solution JOUR confirment le chapitre 3 :

@@cmd ch04/02-mld-jour@@

Avec JOUR, la date fait partie de la clé de la table EMPRUNTER ; dans la version 1, elle n'est qu'une colonne ordinaire, et la clé (membre, exemplaire) interdit le second emprunt.

<div class="box piege" markdown="1">
Piège : le « 1 » de « 1,n » se perd

Le MCD dit qu'un livre a **au moins un** exemplaire (`1,n`), et qu'un livre a au moins un auteur. Le MLD ne le dit plus : une clé étrangère va de l'exemplaire vers le livre, et rien n'oblige un livre à être désigné. Seuls les minimums du côté `1,1` survivent (en `NOT NULL`). Les autres deviennent des règles à faire respecter par les traitements ; le chapitre 6 montre une base qui accepte un livre sans exemplaire.
</div>

<div class="box tp" markdown="1">
TP guidé 4 — Traduire à la main, puis comparer

1. Traduisez à la main le MCD du TP 2 (avec GENRE et CLASSER).
2. Comparez avec `merise mld`.
3. Changez la patte de LIVRE en `0,n` puis en `1,n` : le MLD change-t-il ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle règle a produit la table ECRIRE ? Et la colonne `num_editeur` de LIVRE ?
2. ★ Pourquoi la clé étrangère `num_membre_responsable` est-elle facultative ?
3. ★★ Traduisez la solution JOUR. Faut-il vraiment créer une table JOUR dans Oracle ?
4. ★★★ Une association `0,1`–`0,1` : un membre a au plus un casier, un casier a au plus un membre. Où placer la clé étrangère ? L'outil applique la règle 3 en choisissant la première patte ; justifiez un autre choix.
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Les ateliers du samedi

La bibliothèque organise des ateliers : chaque atelier a un thème et une date, se tient dans une salle, est animé par un ou plusieurs animateurs ; les membres s'y inscrivent. Écrivez le MCD dans le format de l'outil, vérifiez-le, puis traduisez-le en MLD à la main avant de le comparer à `merise mld`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Entité → table ; association à patte `x,1` → clé étrangère ; association `n`–`n` ou ternaire → table.
- MLD : clé primaire entre crochets, `#` devant une clé étrangère.
- Les minimums `1` côté `n` ne passent pas dans les tables : ils deviennent des règles de traitement.
</div>

# La normalisation {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- reconnaître les anomalies d'une table mal conçue ;
- connaître les formes normales 1FN, 2FN, 3FN et FNBC ;
- décomposer une table en 3FN ;
- relier la normalisation au MCD.
</div>

<div class="box clair" markdown="1">
En clair

Une table est **normalisée** quand chaque information n'y est écrite qu'une fois. Les formes normales sont des paliers : chacune interdit une sorte de répétition. On les vérifie avec les dépendances fonctionnelles du chapitre 1.
</div>

## Les anomalies d'une table à plat

On recopie la fiche d'emprunt telle quelle dans une seule table Oracle :

@@file sql sql/fiche-a-plat.sql@@

Puis on la fait vivre :

@@file sql sql/anomalies.sql@@

@@cmd ch05/05-anomalies@@

Deux anomalies, réelles : Awa a maintenant deux téléphones (**anomalie de modification**), et Fatou a disparu de la bibliothèque avec son seul emprunt (**anomalie de suppression**). La troisième : un livre qui n'a jamais été emprunté ne peut pas entrer dans la table (**anomalie d'insertion**) :

@@file sql sql/insertion.sql@@

@@out ch05/06-insertion-erreur@@

## Les formes normales

| Forme | Exige | La fiche à plat |
|---|---|---|
| **1FN** | des valeurs atomiques (pas de liste dans une colonne), et une clé | oui |
| **2FN** | 1FN, et aucun attribut non clé ne dépend d'une **partie** de la clé | non : `nom_membre` dépend de `num_membre` seul |
| **3FN** | 2FN, et aucun attribut non clé ne dépend d'un autre attribut non clé (pas de dépendance **transitive**) | non : `titre` dépend de `isbn` |
| **FNBC** (Boyce-Codd) | toute source d'une dépendance est une clé | non |

L'outil fait le diagnostic :

@@cmd ch05/01-forme@@

## La couverture minimale

Avant de découper, on simplifie les dépendances : un seul attribut à droite, aucun attribut inutile à gauche (dépendances **élémentaires**), aucune dépendance qui se déduit des autres (dépendances **directes**). C'est la **couverture minimale** :

@@cmd ch05/02-couverture@@

`isbn, code_barre → etat` était écrite trop large : `code_barre` seul suffit, et `code_barre → etat` est déjà là.

## Décomposer en 3FN

L'algorithme de **synthèse** fait une relation par source de la couverture minimale, et ajoute une relation pour la clé si aucune ne la contient. La décomposition obtenue est sans perte : la jointure des relations redonne exactement la table de départ, et chaque dépendance est gardée dans une relation.

@@cmd ch05/03-decomposer@@

Comparez avec le MLD du chapitre 4 : R1 est MEMBRE, R2 EXEMPLAIRE, R3 LIVRE, R4 EDITEUR. R5 est l'emprunt, avec la date dans la clé : la solution JOUR du chapitre 3. Un MCD bien construit donne directement des tables en 3FN ; la normalisation sert à **vérifier** le MCD, ou à corriger une base qui n'a pas été conçue.

## Plus haut que la 3FN : Boyce-Codd

Les ateliers du samedi : une salle, à un créneau, accueille un animateur ; chaque animateur travaille toujours dans la même salle.

@@file text modeles/ateliers.df@@

@@cmd ch05/04-ateliers@@

La table est en 3FN, car `salle` fait partie d'une clé, mais pas en FNBC : `animateur → salle` a une source qui n'est pas une clé, et la salle d'un animateur est répétée à chacun de ses créneaux. La synthèse garde une seule relation : la découper en (animateur, salle) et (animateur, créneau) perdrait la dépendance `salle, creneau → animateur`, que plus aucune table ne pourrait vérifier. C'est le cas, rare, où il faut choisir entre FNBC et conservation des dépendances ; on reste en 3FN.

## La première forme normale, en pratique

Une colonne qui contient une liste viole la 1FN. Oracle l'accepte, mais chaque question devient une recherche de texte :

@@file sql sql/premiere-forme.sql@@

@@out ch05/07-premiere-forme@@

La recherche d'Alexandre Dumas trouve aussi son fils ; le nombre d'auteurs se calcule en comptant des virgules. Avec une table ECRIRE (une ligne par livre et par auteur), ces questions deviennent de simples jointures.

<div class="box piege" markdown="1">
Piège : normaliser pour normaliser

On dénormalise parfois volontairement : une table de statistiques recopiée chaque nuit, un historique qui fige le titre d'un livre au jour de l'emprunt. C'est un choix du **modèle physique**, fait en connaissance de cause et documenté ; ce n'est jamais un oubli du modèle conceptuel.
</div>

<div class="box tp" markdown="1">
TP guidé 5 — Normaliser une table d'auteurs

1. Écrivez dans `livre-auteur.df` les dépendances d'une table `(isbn, titre, num_auteur, nom_auteur, rang_auteur)`.
2. Demandez `merise forme`, puis `merise decomposer`.
3. Retrouvez dans le résultat les tables LIVRE, AUTEUR et ECRIRE du chapitre 4.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Donnez un exemple de chacune des trois anomalies, pour une table de votre choix.
2. ★ Pourquoi la fiche à plat n'est-elle pas en 2FN ?
3. ★★ Une table `EXEMPLAIRE(code_barre, isbn, titre)` est-elle en 3FN ? Corrigez-la.
4. ★★★ Montrez par un exemple de données que la table des ateliers, en 3FN, répète une information.
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★★ — Le tableur des achats

Le service des achats tient un tableur : `num_commande, date_commande, num_fournisseur, nom_fournisseur, isbn, titre, quantite, prix_unitaire`. Écrivez ses dépendances, demandez sa forme normale et sa décomposition, puis créez les tables obtenues dans Oracle.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une table mal conçue a trois anomalies : modification, suppression, insertion.
- 1FN : valeurs atomiques ; 2FN : rien ne dépend d'une partie de la clé ; 3FN : pas de dépendance transitive ; FNBC : toute source est une clé.
- Couverture minimale, puis synthèse : une décomposition en 3FN sans perte.
- Un bon MCD donne des tables en 3FN ; la normalisation le vérifie.
</div>

# Le modèle physique sur Oracle {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- générer le script SQL du modèle et le créer dans Oracle ;
- voir les contraintes du modèle refuser des données fausses ;
- ajouter ce que le MCD ne dit pas : valeurs permises, séquences, index ;
- vérifier que le modèle répond aux questions de la bibliothèque.
</div>

<div class="box clair" markdown="1">
En clair

Le **MPD** est le MLD écrit pour un SGBD précis : des `CREATE TABLE` avec des types Oracle et des contraintes. Les contraintes (clé primaire, clé étrangère, `NOT NULL`) sont le MCD qui se défend tout seul : Oracle refuse ce que le modèle interdit.
</div>

## Le piège de la version 1, dans Oracle

On crée d'abord les tables de la version 1, pour voir le chapitre 3 se réaliser :

@@cmd ch06/01-schema-v1@@

@@file sql sql/piege-v1.sql@@

@@out ch06/02-deux-emprunts-erreur@@

`ORA-00001` : la clé primaire (membre, exemplaire) refuse le second emprunt. Le défaut du MCD est devenu une erreur à l'exécution, des mois après la conception : c'est pour cela qu'on relit un MCD avec des exemples.

## La version 2

`effacer.sql` supprime les tables, séquences et procédures ; puis l'outil écrit le script de la version 2, et Oracle l'exécute :

@@sh ch06/03-schema@@

Sept tables sont créées. L'outil les range dans l'ordre où Oracle peut les créer (une table après celles qu'elle désigne) et nomme les contraintes : `pk_` pour une clé primaire, `fk_` pour une clé étrangère. La table EMPRUNT :

@@frag sql sql/schema.sql|CREATE TABLE emprunt|CREATE TABLE ecrire@@

Les données de ce livre (inventées) :

@@frag sql sql/donnees.sql|-- Moussa (103)|COMMIT@@

@@out ch06/04-donnees@@

## Les contraintes au travail

@@file sql sql/contraintes.sql@@

@@out ch06/05-contraintes-erreur@@

Chaque refus vient du modèle : une clé étrangère (un exemplaire désigne un livre qui existe), un `NOT NULL` (une propriété obligatoire), une clé primaire (un identifiant est unique).

## Ce que le MCD ne dit pas

Le MCD ne connaît ni les valeurs permises, ni l'ordre des dates, ni la façon de numéroter les emprunts. On les ajoute au modèle physique, à la main :

@@file sql sql/complements.sql@@

@@sh ch06/06-complements@@

@@file sql sql/etat.sql@@

@@out ch06/07-etat-erreur@@

## Le modèle répond-il aux questions ?

Un modèle se valide par les questions qu'on lui pose :

@@file sql sql/requetes.sql@@

@@out ch06/08-requetes@@

Les deux premières questions se posent simplement : le modèle les permet. La troisième montre le piège du chapitre 4 : l'édition Folio des *Misérables* n'a aucun exemplaire, alors que le MCD dit `1,n`. Oracle l'a acceptée, car aucune contrainte simple ne l'en empêche.

<div class="box piege" markdown="1">
Piège : régénérer le schéma d'une base en service

`effacer.sql` puis `schema.sql` : parfait pendant la conception, catastrophique en production, où il effacerait les données. Une base en service évolue par des scripts de migration (`ALTER TABLE ... ADD`, copie des données, puis suppression de l'ancienne colonne), versionnés avec le code. Des outils comme Flyway ou Liquibase les jouent automatiquement au démarrage de l'application.
</div>

<div class="box tp" markdown="1">
TP guidé 6 — Une contrainte de plus

1. Ajoutez une contrainte qui interdit une année de publication postérieure à 2100.
2. Essayez d'insérer un livre de l'an 3000 : quelle erreur ?
3. Ajoutez un index sur `livre(titre)` et expliquez quelle requête il accélère.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle contrainte a produit chacune des erreurs `ORA-02291`, `ORA-01400`, `ORA-00001` ?
2. ★ Pourquoi `ck_emprunt_dates` accepte-t-elle une `date_retour` vide ?
3. ★★ Écrivez la requête « les membres qui ont au moins un emprunt en cours depuis plus de 21 jours au 5 décembre 2026 ».
4. ★★★ Comment faire respecter « un livre a au moins un exemplaire » dans Oracle ? Discutez d'un déclencheur, d'une vue des livres empruntables, ou d'un traitement.
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★ — Les ateliers dans Oracle

Générez le script SQL du MCD des ateliers (mini-projet 4) avec `merise sql`, créez les tables, ajoutez une contrainte sur le nombre de places, insérez trois ateliers, et écrivez la requête « nombre d'inscrits par atelier ».
</div>

<div class="box retenir" markdown="1">
À retenir

- Le MPD est le MLD en SQL : clés primaires, clés étrangères, `NOT NULL` défendent le modèle.
- Le MCD ne dit pas tout : valeurs permises, ordre des dates, numérotation, index s'ajoutent au MPD.
- On valide un modèle par ses questions, et une base en service évolue par migrations.
</div>

# Les traitements : flux, MCT, MOT {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- dessiner les flux entre la bibliothèque et son environnement ;
- décrire un traitement par un MCT : événements, synchronisation, opération, règles d'émission ;
- l'organiser dans un MOT : qui, où, quand, comment ;
- programmer l'opération dans Oracle et la tester.
</div>

<div class="box clair" markdown="1">
En clair

Les données disent **ce que l'on retient** ; les traitements disent **ce que l'on fait** quand quelque chose arrive. Un membre se présente avec un livre : c'est un **événement**. La bibliothèque vérifie et enregistre : c'est une **opération**. Elle prête ou refuse : ce sont les **résultats**, choisis par des **règles d'émission**.
</div>

## Le diagramme des flux

On commence par situer la bibliothèque parmi les **acteurs** qui échangent avec elle. Le cadre pointillé délimite le domaine étudié ; le membre et le fournisseur sont des acteurs externes.

@@uml flux|Le diagramme des flux de la bibliothèque (dessiné à la main)@@

Le **modèle de contexte** est la même figure, avec la bibliothèque réduite à un seul ovale : il ne montre que les échanges avec l'extérieur.

## Le MCT de l'emprunt

Le **MCT** ne dit ni qui, ni où, ni quand : seulement ce qui doit se passer.

@@uml mct-emprunt|Le MCT de l'emprunt (dessiné à la main)@@

- Deux **événements** déclenchent l'opération : la demande (a) et l'exemplaire présenté (b).
- La **synchronisation** dit quand l'opération démarre : `a ET b`. Elle peut aussi s'écrire avec `OU`, ou avec une condition.
- L'**opération** est une suite d'actions qui ne s'interrompt pas.
- Les **règles d'émission** choisissent les résultats : `accepté` ou `refusé`.

## Le MOT : qui, où, quand

Le **MOT** répartit les opérations entre les postes de travail, et dit pour chacune si elle est manuelle, conversationnelle (une personne devant un écran) ou automatique (sans personne) :

| Opération | Poste | Nature | Période |
|---|---|---|---|
| accueillir le membre, scanner la carte et l'exemplaire | accueil | manuelle | aux heures d'ouverture |
| contrôler les règles, créer l'emprunt | accueil, logiciel de prêt | conversationnelle | aux heures d'ouverture |
| imprimer le ticket de retour | accueil | automatique | à chaque emprunt |
| envoyer les relances de retard | serveur | automatique | chaque lundi à 7 h |

Le même MCT peut donner plusieurs MOT : une borne en libre-service remplacerait l'accueil par le membre lui-même, sans changer une ligne du MCT.

## L'opération, dans Oracle

Les règles d'émission deviennent des tests ; chaque résultat, un message. La procédure `emprunter` contrôle, dans l'ordre : le membre existe, l'exemplaire existe, le membre a moins de 3 emprunts en cours, l'exemplaire est en rayon.

@@frag sql sql/procedures.sql|CREATE OR REPLACE PROCEDURE emprunter|CREATE OR REPLACE PROCEDURE rendre@@

@@sh ch07/01-procedures@@

`rendre` termine l'emprunt en cours de l'exemplaire et compte les jours de retard. Une matinée au comptoir :

@@file sql sql/scenario.sql@@

@@out ch07/02-scenario@@

Toutes les règles d'émission se sont produites. Le dernier emprunt montre aussi la version 2 au travail : Fatou emprunte de nouveau EX-0001, qu'elle avait déjà emprunté le 20 septembre. Avec la version 1, ce second emprunt aurait été refusé.

<div class="box piege" markdown="1">
Piège : vérifier puis écrire, à deux

`emprunter` compte les emprunts en cours, **puis** insère. Si deux postes d'accueil prêtent le même exemplaire à la même seconde, les deux comptages peuvent voir « en rayon » et les deux insertions réussir. Les contrôles d'un traitement ne remplacent pas les contraintes de la base ; pour cette règle, il faudrait verrouiller l'exemplaire (`SELECT ... FOR UPDATE`) ou un index unique sur les emprunts en cours. Le tome *JPA* traite ces accès concurrents (verrouillage).
</div>

<div class="box tp" markdown="1">
TP guidé 7 — Une règle d'émission de plus

1. Ajoutez au MCT la règle « un exemplaire abîmé ne sort pas ».
2. Ajoutez le test à `emprunter` (dans `procedures.sql`), recréez la procédure.
3. Essayez d'emprunter EX-0003 (abîmé) une fois rendu.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quels sont les événements, l'opération et les résultats de l'emprunt ?
2. ★ Quelle différence entre le MCT et le MOT ?
3. ★★ Dessinez (sur papier) le MCT de l'inscription d'un enfant, qui demande la présence d'un responsable.
4. ★★★ Dans quel ordre faut-il tester les règles d'émission ? Que verrait Fatou si le test « exemplaire en rayon » passait avant « 3 emprunts en cours » ?
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★★ — La relance du lundi

Décrivez le MCT de la relance des retards (événement temporel : chaque lundi), son MOT, et écrivez la procédure `relancer(p_date)` qui affiche, pour chaque emprunt en retard, le membre, le titre et le nombre de jours de retard.
</div>

<div class="box retenir" markdown="1">
À retenir

- Diagramme des flux : les acteurs et leurs échanges ; modèle de contexte : le domaine vu de l'extérieur.
- MCT : événements → synchronisation → opération → règles d'émission → résultats ; sans qui, ni où, ni quand.
- MOT : postes, nature (manuelle, conversationnelle, automatique), période.
- Les contrôles d'un traitement complètent les contraintes de la base, ils ne les remplacent pas.
</div>

# Projet de synthèse : réservations et pénalités {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- refaire tout le chemin pour une nouvelle demande : MCD, MLD, MPD, MCT ;
- faire vivre la base complète dans une journée d'accueil ;
- situer Merise par rapport à UML.
</div>

<div class="box clair" markdown="1">
En clair

La bibliothèque demande deux choses : les membres veulent **réserver** un livre déjà emprunté, et la direction veut appliquer le règlement : **0,50 € par jour de retard**, et plus d'emprunt tant que la pénalité n'est pas payée.
</div>

## Les données

Une réservation relie un membre et un **livre** (pas un exemplaire : on attend le premier exemplaire rendu), à une date. Une pénalité est un objet, avec un numéro, un montant et une date de paiement ; elle sanctionne un emprunt. Le MCD complet ajoute :

@@frag text modeles/bibliotheque-complete.mcd|association RESERVER|EOF@@

@@cmd ch08/01-verifier@@

@@uml mcd-complet|Le MCD complet de la bibliothèque (dessiné par l'outil)@@

RESERVER a la clé (membre, livre) : un membre ne réserve qu'une fois le même livre. Ici, c'est la règle voulue, à condition que la réservation soit **effacée** quand elle est satisfaite (une réservation est un état, pas un historique). SANCTIONNER est `1,1`–`0,1` : la règle 3 donne une clé étrangère unique, un emprunt a au plus une pénalité.

## Les traitements

@@uml mct-retour|Le MCT du retour et du paiement (dessiné à la main)@@

Les procédures du chapitre 7 reçoivent les nouvelles règles :

@@frag sql sql/procedures-completes.sql|    -- nouvelle règle : pas d'emprunt|    SELECT COUNT(*) INTO v_nombre FROM emprunt WHERE num_membre@@

@@frag sql sql/procedures-completes.sql|    -- nouvelle règle : un livre réservé|    INSERT INTO emprunt@@

## La base complète

On recrée la base : le schéma produit par l'outil, les données, les compléments et les procédures.

@@sh ch08/02-schema@@

## Une journée à l'accueil

@@file sql sql/journee.sql@@

@@out ch08/03-journee@@

Toutes les règles nouvelles ont joué : la pénalité de 2,00 € (4 jours après le 1er décembre), le refus tant qu'elle n'était pas payée, la réservation de Koffi qui lui garde *Le Petit Prince*, puis levée quand il l'emprunte.

## Merise et UML

Le tome *UML et modélisation* décrit le même monde avec d'autres dessins :

| Merise | UML | Remarque |
|---|---|---|
| MCD | diagramme de classes | entité ≈ classe sans méthodes ; association ≈ association |
| cardinalités `0,n` sur la patte de l'entité | multiplicités `0..*` à l'autre bout | même idée, placées du côté opposé |
| association porteuse de propriétés | classe-association | |
| spécialisation (Merise 2) | héritage | |
| MCT | diagramme d'activité, de séquence | les événements et règles d'émission n'ont pas d'équivalent direct |
| MLD, MPD | — | UML ne décrit pas les tables ; le tome *JPA* fait le lien par le mapping |

Merise reste plus précis pour concevoir une base relationnelle (dépendances, normalisation, règles de passage) ; UML pour concevoir des programmes objet. Beaucoup d'équipes utilisent les deux : un MCD pour la base, des classes pour le code.

<div class="box piege" markdown="1">
Piège : oublier la documentation

Le dictionnaire, les dépendances, le MCD et les MCT ne servent pas qu'une fois. Six mois plus tard, quelqu'un se demandera pourquoi la date n'est pas dans la clé d'EMPRUNT, ou pourquoi un livre sans exemplaire existe. Les modèles du livre sont des fichiers texte versionnés avec le code : on les tient à jour à chaque changement, comme le code.
</div>

<div class="box tp" markdown="1">
TP guidé 8 — L'historique des réservations

1. La direction veut maintenant **garder** les réservations satisfaites, pour des statistiques. Que devient RESERVER ?
2. Modifiez le MCD (une entité RESERVATION, reliée à MEMBRE et à LIVRE), vérifiez-le, regardez le MLD.
3. Adaptez `emprunter` : au lieu d'effacer la réservation, il la marque satisfaite.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi réserve-t-on un livre et non un exemplaire ?
2. ★ Quelle règle de passage a placé `num_emprunt` dans PENALITE, et pourquoi est-elle unique ?
3. ★★ Fatou rend un livre 30 jours après la date prévue : quel montant ? Écrivez la requête qui donne le total des pénalités impayées par membre.
4. ★★★ Comparez le MCD complet à un diagramme de classes UML de la bibliothèque : qu'est-ce qui change dans la façon de noter les cardinalités ?
</div>

<div class="box projet" markdown="1">
Mini-projet 8 ★★★ — Les suggestions d'achat

Les membres peuvent suggérer l'achat d'un livre absent du catalogue ; la direction accepte ou refuse chaque suggestion, avec un motif. Faites tout le chemin : dictionnaire, dépendances, MCD vérifié, MLD, script SQL, MCT de la décision, procédure `decider`, et une journée de test.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une nouvelle demande refait tout le chemin : dictionnaire, MCD, MLD, MPD, MCT, MOT.
- Une association n'est un bon choix que si sa clé exprime la règle voulue ; un historique demande une entité.
- Merise pour la base, UML pour le code ; les deux décrivent le même métier.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés marqués « (exécuté) » ont été vérifiés avec l'outil ou Oracle (scripts `chapitres/chNN/x*.sh`, sorties dans `sorties/`). Ceux marqués « (non exécuté) » sont des réponses rédigées, dont le code n'a pas tourné pour ce livre.

## Chapitre 0

**Exercice 1** — Conceptuel (MCD), organisationnel ou logique (MLD), physique (MPD).

**Exercice 2** — Il décrit le métier, qui change peu ; le physique dépend des outils, qui changent souvent.

**Exercice 3** — Le téléphone : il dépend du membre, pas de l'emprunt. Il va dans la table des membres, une seule fois par membre.

**Mini-projet 0** — Réponse libre ; on y trouve au moins la carte de membre (numéro, nom, prénom, téléphone), la fiche d'emprunt, la lettre de relance (membre, livres en retard, dates).

## Chapitre 1

**Exercice 1** — Par exemple : homonyme « date » (d'emprunt, d'inscription, de publication) ; synonyme « cote » et « code-barres » si les deux désignent l'étiquette ; donnée calculée « nombre de jours de retard ».

**Exercice 2** — Deux membres peuvent porter le même nom : les lignes 2 et 4 du fichier `emprunts.csv` le montrent (Diallo, numéros 101 et 103).

**Exercice 3** (exécuté) — isbn → titre, annee, num_editeur, puis num_editeur → nom_editeur :

@@cmd ch01/x01-fermeture-isbn@@

**Exercice 4** — Un membre peut emprunter plusieurs fois le même exemplaire ; sans la date, deux emprunts du même membre et du même exemplaire ne se distingueraient pas, et `date_retour` n'aurait pas une seule valeur.

**Exercice 5** — Non : c'est une donnée **calculée** (on compte les emprunts sans date de retour). La mémoriser obligerait à la tenir à jour à chaque emprunt et retour.

**Mini-projet 1** (non exécuté) — `num_membre -> nom_membre, prenom_membre, adresse, date_naissance, code_categorie` et `code_categorie -> libelle_categorie, tarif` ; la clé est `{num_membre}` ; la fermeture de `num_membre` contient tous les attributs, y compris le tarif, par transitivité.

## Chapitre 2

**Exercice 1** — Un livre est publié par exactement un éditeur ; un éditeur publie de zéro à plusieurs livres de notre fonds.

**Exercice 2** — Elle dépend du membre **et** de l'exemplaire : connaissant le membre seul, on ne connaît pas une seule date d'emprunt.

**Exercice 3** — La patte d'AUTEUR sur ECRIRE passe de `1,n` à `0,n`.

**Exercice 4** — Un exemplaire pourrait n'être rattaché à aucun livre : un objet sans titre, sans auteur. Ce n'est pas raisonnable ; `1,1` est juste.

**Mini-projet 2** (non exécuté) — Entités FOURNISSEUR (`*num_fournisseur`, `nom_fournisseur`) et COMMANDE (`*num_commande`, `date_commande`) ; PASSER (COMMANDE `1,1` – FOURNISSEUR `0,n`) ; CONTENIR (COMMANDE `1,n` – LIVRE `0,n`) avec la propriété `quantite`.

## Chapitre 3

**Exercice 1** — Une occurrence d'EMPRUNTER est repérée par le couple (membre, exemplaire) : le couple (Awa, EX-0001) ne peut exister qu'une fois. Le chapitre 6 le montre (`ORA-00001`).

**Exercice 2** — Les deux pattes relient MEMBRE : sans rôle, on ne saurait pas lequel est l'enfant et lequel le responsable, et les deux clés étrangères auraient le même nom.

**Exercice 3** (non exécuté) — `association SUIVRE`, pattes `- LIVRE 0,1 suite` et `- LIVRE 0,1 precedent` (un livre a au plus une suite et au plus un précédent) ; la règle 3 placera dans LIVRE une clé étrangère unique `isbn_precedent`.

**Exercice 4** — JOUR est fidèle aux dépendances (la date est dans la clé) mais crée une entité artificielle et interdit deux emprunts le même jour ; EMPRUNT est plus simple à programmer, numérote chaque emprunt et permet tout, mais la règle « pas deux emprunts en cours du même exemplaire » doit alors être vérifiée par un traitement.

**Mini-projet 3** — Une table MEMBRE avec `categorie`, `niveau_scolaire` et `profession` facultatifs (simple, mais des colonnes vides) ; ou ADULTE et ENFANT seules (mais les emprunts doivent alors désigner l'une ou l'autre) ; ou MEMBRE plus ADULTE et ENFANT de même clé (propre, une jointure de plus). Pour la bibliothèque, la première suffit : les sortes diffèrent de peu de propriétés.

## Chapitre 4

**Exercice 1** — ECRIRE : règle 4 (association `1,n`–`1,n`). `num_editeur` dans LIVRE : règle 2 (PUBLIER, patte LIVRE `1,1`).

**Exercice 2** — La patte `enfant` est `0,1` : un membre peut n'avoir aucun responsable (un adulte).

**Exercice 3** — Le chapitre 4 montre le résultat : `EMPRUNTER ([#num_membre, #code_barre, #date_emprunt], date_retour)` et une table `JOUR ([date_emprunt])`. Cette dernière ne contiendrait que des dates : on ne la crée pas, et la clé étrangère vers elle disparaît. C'est un choix du modèle physique.

**Exercice 4** — Plaçons la clé étrangère du côté qui sera le plus souvent lu, ou du côté où elle sera le plus souvent remplie : `num_casier` dans MEMBRE si peu de membres ont un casier donne beaucoup de valeurs vides ; `num_membre` dans CASIER, si les casiers sont presque tous attribués, est plus dense.

**Mini-projet 4** (exécuté) — Le MCD est dans `modeles/exercices/ateliers.mcd` :

@@cmd ch04/x01-ateliers@@

## Chapitre 5

**Exercice 1** — Modification : changer le titre d'un livre sur toutes ses lignes ; suppression : effacer le dernier emprunt d'un livre efface le livre ; insertion : impossible d'ajouter un membre sans emprunt.

**Exercice 2** — `nom_membre` dépend de `num_membre`, une partie seulement de la clé (chapitre 5, commande `forme`).

**Exercice 3** — Non : `titre` dépend de `isbn`, qui n'est pas une clé. On la découpe en `EXEMPLAIRE(code_barre, isbn)` et `LIVRE(isbn, titre)`.

**Exercice 4** — L'animateur 7 anime en salle B le matin et l'après-midi : deux lignes disent que 7 travaille en salle B.

**TP guidé 5** (exécuté) — Le fichier est dans `modeles/exercices/livre-auteur.df` :

@@cmd ch05/x01-livre-auteur@@

**Mini-projet 5** (non exécuté) — `num_commande -> date_commande, num_fournisseur` ; `num_fournisseur -> nom_fournisseur` ; `isbn -> titre` ; `num_commande, isbn -> quantite, prix_unitaire`. Clé : `{num_commande, isbn}` ; forme : 1FN ; décomposition : COMMANDE, FOURNISSEUR, LIVRE, LIGNE_COMMANDE.

## Chapitre 6

**Exercice 1** — `ORA-02291` : `fk_exemplaire_isbn` ; `ORA-01400` : le `NOT NULL` de `livre.titre` ; `ORA-00001` : `pk_membre`.

**Exercice 2** — `date_retour IS NULL OR ...` : un emprunt en cours n'a pas encore de date de retour ; sans ce `OR`, la comparaison avec une valeur vide n'est pas vraie, mais une contrainte `CHECK` n'échoue que si la condition est **fausse** : la règle serait respectée de toute façon. Le `OR` rend l'intention explicite.

**Exercice 3** (non exécuté) — `SELECT DISTINCT m.num_membre, m.nom_membre FROM membre m JOIN emprunt e ON e.num_membre = m.num_membre WHERE e.date_retour IS NULL AND e.date_emprunt + 21 < DATE '2026-12-05';`

**Exercice 4** — Un déclencheur ne peut pas vérifier facilement « au moins un » (l'exemplaire est créé après le livre) ; on peut créer le livre et son premier exemplaire dans une même procédure, et interdire la suppression du dernier exemplaire ; une vue `livre_empruntable` ne montre que les livres qui ont un exemplaire. La règle reste un traitement.

**Mini-projet 6** (non exécuté) — `merise sql modeles/exercices/ateliers.mcd > sql/ateliers.sql`, puis `ALTER TABLE salle ADD CONSTRAINT ck_salle_places CHECK (places BETWEEN 1 AND 200);` et `SELECT a.theme, COUNT(i.num_membre) FROM atelier a LEFT JOIN inscrire i ON i.num_atelier = a.num_atelier GROUP BY a.theme;`

## Chapitre 7

**Exercice 1** — Événements : la demande d'emprunt et l'exemplaire présenté ; opération : enregistrer l'emprunt ; résultats : emprunt enregistré ou refus motivé.

**Exercice 2** — Le MCT dit **quoi** ; le MOT dit **qui, où, quand et comment** (postes, nature, période).

**Exercice 3** — Événements : demande d'inscription (a), responsable présent (b) ; synchronisation `a ET b` ; opération : vérifier le responsable (membre adulte inscrit), créer le membre ; règles : `inscrit` / `refusé (pas de responsable valable)`.

**Exercice 4** — Du plus général au plus précis : le membre, l'exemplaire, les droits du membre, la disponibilité. Dans le scénario, Fatou demande EX-0005, déjà emprunté par Koffi : avec l'autre ordre, elle lirait « déjà emprunté » et reviendrait plus tard, alors que la vraie raison (3 emprunts en cours) l'empêcherait encore.

**Mini-projet 7** (non exécuté) — Une boucle `FOR r IN (SELECT ... FROM emprunt e JOIN membre m ... JOIN exemplaire x ... JOIN livre l ... WHERE e.date_retour IS NULL AND e.date_emprunt + 21 < p_date) LOOP DBMS_OUTPUT.PUT_LINE(...)` ; dans le MOT, l'opération est automatique, sur le serveur, chaque lundi à 7 h.

## Chapitre 8

**Exercice 1** — Le membre attend le premier exemplaire rendu, quel qu'il soit ; réserver un exemplaire précis le ferait attendre inutilement.

**Exercice 2** — La règle 3 : SANCTIONNER est `1,1`–`0,1`, la clé étrangère va du côté `1,1` (PENALITE) et elle est unique, car un emprunt a au plus une pénalité.

**Exercice 3** (non exécuté) — 30 × 0,50 = 15,00 €. `SELECT e.num_membre, SUM(p.montant) FROM penalite p JOIN emprunt e ON e.num_emprunt = p.num_emprunt WHERE p.date_paiement IS NULL GROUP BY e.num_membre;`

**Exercice 4** — En UML, la multiplicité se lit à l'autre bout de l'association : « un livre a 1..* exemplaires » s'écrit `1..*` près d'EXEMPLAIRE, alors que Merise écrit `1,n` près de LIVRE.

**Mini-projet 8** (non exécuté) — Entité SUGGESTION (`*num_suggestion`, `titre_suggere`, `date_suggestion`, `decision ?`, `motif ?`), SUGGERER (SUGGESTION `1,1` – MEMBRE `0,n`) ; MCT : événement « suggestion reçue », opération « décider », règles `acceptée` / `refusée` ; procédure `decider(p_num, p_decision, p_motif)`.

# Aide-mémoire : Merise {.annexe .b}

## La démarche

| Étape | Produit | Outil du livre |
|---|---|---|
| lire les documents | dictionnaire des données | — |
| trouver les dépendances | fichier `.df`, graphe | `eprouver`, `fermeture`, `cles`, `graphe` |
| dessiner le MCD | fichier `.mcd`, dessin | `verifier`, `dessin` |
| traduire | MLD | `mld` |
| vérifier | formes normales | `forme`, `couverture`, `decomposer` |
| réaliser | MPD (SQL Oracle) | `sql`, puis compléments à la main |
| décrire les traitements | flux, MCT, MOT | dessins à la main |

## Cardinalités et règles de passage

| Association | Règle | Résultat |
|---|---|---|
| `x,1` – `x,n` | 2 | clé étrangère dans la table du côté `x,1` (`NOT NULL` si `1,1`) |
| `0,1` – `1,1` | 3 | clé étrangère du côté `1,1`, unique |
| `x,n` – `x,n` | 4 | une table ; clé = clés des entités |
| ternaire et plus | 4 | une table ; clé = clés des entités ; aucune patte de maximum 1 |

## Formes normales

| Forme | Interdit |
|---|---|
| 1FN | une liste dans une colonne |
| 2FN | un attribut non clé qui dépend d'une partie de la clé |
| 3FN | un attribut non clé qui dépend d'un attribut non clé |
| FNBC | une dépendance dont la source n'est pas une clé |

## Format des fichiers de l'outil

```text
# fichier .df : une dépendance par ligne
a, b -> c, d

# fichier .mcd
entite NOM
  *identifiant  TYPE
  propriete     TYPE ?        # ? : facultative
association VERBE
  - ENTITE  min,max [rôle]
  propriete     TYPE
```

## Traitements

| Notion | Définition |
|---|---|
| événement | ce qui déclenche (externe, interne, temporel) |
| synchronisation | condition de démarrage (`a ET b`, `a OU b`) |
| opération | actions qui s'enchaînent sans interruption |
| règle d'émission | condition qui choisit un résultat |
| MOT | poste, nature (manuelle, conversationnelle, automatique), période |

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages et documents suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni jeu de données n'en est repris. Les documents, données, modèles et l'outil `merise` ont été écrits pour ce livre.

| Chapitres | Ouvrage |
|---|---|
| 0 à 8 | Jean-Luc Baptiste, *Merise. Guide pratique* — la démarche, des données aux dépendances fonctionnelles, MCD, MLD, MPD, formes normales, diagramme des flux, MCT, MOT, extensions Merise 2, comparaison avec UML. |
| 5 | La normalisation (couverture minimale, synthèse en 3FN, forme de Boyce-Codd) suit la présentation classique des cours de bases de données. |
| 6 | Documentation d'Oracle Database 21c (SQL Language Reference : `CREATE TABLE`, contraintes, séquences) ; le tome *SQL et Oracle* de la série. |
| 8 | Le tome *UML et modélisation* de la série, pour la comparaison avec UML. |
| 0, 1, 2 | PlantUML (plantuml.com), qui dessine les modèles produits par l'outil. |
