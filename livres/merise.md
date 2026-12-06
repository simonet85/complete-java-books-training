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

```bash
cd outil && ./mvnw -B package | grep -E "Tests run:|BUILD"
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 7, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.351 s -- in fr.exemple.merise.df.DependancesTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.146 s -- in fr.exemple.merise.mld.TraducteurTest
[INFO] Tests run: 13, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Le fichier `outils.sh` définit le raccourci `merise`, qui lance le programme, et `sql`, qui envoie des scripts à Oracle sous l'utilisateur `merise` :

```bash
# Raccourcis des commandes du livre ; executer.py les charge avant chaque script.

# merise COMMANDE FICHIER [ARGUMENT] : l'outil du livre (construit au chapitre 0)
merise() {
    java -jar outil/target/merise-1.0.jar "$@"
}

# sql FICHIER... : exécute des scripts SQL dans Oracle, sous l'utilisateur merise
# (MSYS_NO_PATHCONV : Git Bash ne doit pas transformer « //localhost » en chemin Windows)
sql() {
    cat sql/reglages.sql "$@" | MSYS_NO_PATHCONV=1 docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 \
        biblio-oracle sqlplus -S -L merise/merise@//localhost/XEPDB1
}
```

Sans argument, l'outil rappelle ses commandes :

```bash
merise
```

<p class="res">Résultat</p>

```text
Usage : merise COMMANDE FICHIER [ARGUMENT]

Sur un fichier de dépendances fonctionnelles (.df) :
  fermeture   FICHIER.df "a, b"      les attributs que a et b déterminent
  cles        FICHIER.df             les clés candidates
  couverture  FICHIER.df             la couverture minimale
  forme       FICHIER.df             la forme normale atteinte, et pourquoi
  decomposer  FICHIER.df             une décomposition en 3FN
  eprouver    FICHIER.df DONNEES.csv chaque dépendance face à des données réelles
  graphe      FICHIER.df             le graphe des dépendances (PlantUML)

Sur un modèle conceptuel (.mcd) :
  verifier    FICHIER.mcd            les règles de construction du MCD
  dessin      FICHIER.mcd            le MCD (PlantUML)
  mld         FICHIER.mcd            le modèle logique, et les règles appliquées
  sql         FICHIER.mcd            le modèle physique pour Oracle
```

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

```text
# Dépendances supposées en lisant les fiches d'emprunt : à mettre à l'épreuve des données
num_membre -> nom_membre, telephone
nom_membre -> num_membre        # deux membres ne portent-ils jamais le même nom ?
code_barre -> isbn
isbn -> titre
titre -> isbn                   # deux livres n'ont-ils jamais le même titre ?
code_barre -> num_membre        # un exemplaire n'est-il emprunté que par un seul membre ?
```

Des hypothèses se vérifient. Le fichier `emprunts.csv` contient quelques lignes de vraies fiches. Une seule paire de lignes de même source et de cible différente suffit à réfuter une dépendance :

```bash
merise eprouver modeles/hypotheses.df modeles/emprunts.csv
```

<p class="res">Résultat</p>

```text
6 ligne(s) de données
  tenue   num_membre → nom_membre, telephone
  FAUSSE  nom_membre → num_membre
           lignes 2 et 4 : même nom_membre (Diallo), mais num_membre différent (101 / 103)
  tenue   code_barre → isbn
  tenue   isbn → titre
  FAUSSE  titre → isbn
           lignes 3 et 5 : même titre (Les Misérables), mais isbn différent (9782253096337 / 9782070409228)
  FAUSSE  code_barre → num_membre
           lignes 2 et 6 : même code_barre (EX-0001), mais num_membre différent (101 / 104)
```

Trois hypothèses tombent. Deux membres s'appellent Diallo ; deux éditions des *Misérables* ont deux ISBN ; un exemplaire est emprunté par plusieurs membres, à des dates différentes. Le code qui cherche la paire contraire :

```java
/** Deux lignes de même source et de cible différente, s'il y en a. */
public Optional<String> contreExemple(Dependance d) {
    Map<List<String>, Integer> vues = new HashMap<>();
    for (int i = 0; i < lignes.size(); i++) {
        List<String> source = valeurs(i, d.source().stream().toList());
        List<String> cible = valeurs(i, d.cible().stream().toList());
        Integer j = vues.putIfAbsent(source, i);
        if (j != null && !valeurs(j, d.cible().stream().toList()).equals(cible)) {
            // + 2 : les lignes du fichier se comptent à partir de 1, après la ligne des titres
            return Optional.of("lignes " + (j + 2) + " et " + (i + 2) + " : même "
                    + Dependance.texte(d.source()) + " (" + String.join(", ", source) + "), mais "
                    + Dependance.texte(d.cible()) + " différent (" + String.join(", ", valeurs(j, d.cible().stream().toList()))
                    + " / " + String.join(", ", cible) + ")");
        }
    }
    return Optional.empty();
}
```

<div class="box piege" markdown="1">
Piège : des données qui ne réfutent rien ne prouvent rien

Six lignes qui respectent `isbn → titre` ne prouvent pas que la dépendance est vraie : elles ne l'ont simplement pas encore contredite. Les données servent à **réfuter** ; seule la règle du métier **confirme**. « Un ISBN désigne-t-il toujours un seul titre ? » se demande au bibliothécaire, pas au tableur. Et `code_barre → num_membre` montre qu'une dépendance peut être vraie **à un instant** (un exemplaire n'est chez qu'un seul membre à la fois) et fausse **dans la durée** : la base, elle, garde l'historique.
</div>

## Les dépendances de la fiche

Après ces vérifications, les dépendances retenues :

```text
# Les dépendances de la fiche d'emprunt, après l'épreuve des données
num_membre -> nom_membre, prenom_membre, telephone, date_inscription
code_barre -> isbn, etat
isbn -> titre, annee, num_editeur
num_editeur -> nom_editeur
isbn, code_barre -> etat        # écrite trop large : isbn n'y sert à rien
num_membre, code_barre, date_emprunt -> date_retour
```

La dernière ligne dit qu'un emprunt se repère par le membre, l'exemplaire **et la date** : le même membre peut emprunter deux fois le même exemplaire. Retenez-le : le chapitre 3 y reviendra.

## La fermeture : tout ce qu'un attribut détermine

En suivant les flèches de proche en proche, on obtient tout ce qu'un ensemble d'attributs détermine : sa **fermeture**, notée X⁺. Connaissant le code-barres, je connais l'ISBN, donc le titre, donc l'éditeur :

```bash
merise fermeture modeles/fiche-emprunt.df "code_barre"
merise fermeture modeles/fiche-emprunt.df "num_membre, code_barre"
```

<p class="res">Résultat</p>

```text
{code_barre}+ = {code_barre, isbn, etat, titre, annee, num_editeur, nom_editeur}
il manque 7 attribut(s) sur 14
{num_membre, code_barre}+ = {num_membre, nom_membre, prenom_membre, telephone, date_inscription, code_barre, isbn, etat, titre, annee, num_editeur, nom_editeur}
il manque 2 attribut(s) sur 14
```

Le calcul est une boucle : tant qu'une dépendance a sa source dans l'ensemble et pas sa cible, on ajoute la cible.

```java
/** X+ : tous les attributs que X détermine. */
public Set<String> fermeture(Collection<String> x) {
    return ordonner(fermeture(dependances, x));
}

private static Set<String> fermeture(Collection<Dependance> f, Collection<String> x) {
    Set<String> resultat = new LinkedHashSet<>(x);
    boolean change = true;
    while (change) {
        change = false;
        for (Dependance d : f) {
            if (resultat.containsAll(d.source()) && !resultat.containsAll(d.cible())) {
                resultat.addAll(d.cible());
                change = true;
            }
        }
    }
    return resultat;
}
```

## La clé

Une **clé** est un plus petit ensemble d'attributs dont la fermeture contient tous les attributs. Un attribut qui n'est jamais à droite d'une flèche ne se déduit de rien : il fait partie de toutes les clés.

```bash
merise cles modeles/fiche-emprunt.df
```

<p class="res">Résultat</p>

```text
1 clé(s) candidate(s) pour 14 attributs :
  {num_membre, code_barre, date_emprunt}
```

`num_membre`, `code_barre` et `date_emprunt` ne sont jamais à droite : la clé est faite des trois. La fermeture de `{num_membre, code_barre}` ci-dessus manquait justement de `date_emprunt` et de `date_retour`.

## Le graphe des dépendances

L'outil dessine les dépendances : une flèche par dépendance, et un ovale pour une source composée.

```bash
merise graphe modeles/fiche-emprunt.df > diagrammes/graphe-fiche.puml
```

<figure class="uml"><svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" version="1.1" data-diagram-type="DESCRIPTION" width="599px" viewBox="0 0 599 415" zoomAndPan="magnify" contentStyleType="text/css"><?plantuml 1.2026.10?><defs/><g font-family="sans-serif" lengthAdjust="spacing"><!--entity a0--><g class="entity" data-qualified-name="a0" id="ent0001" data-source-line="14"><rect x="6" y="114" width="87.858" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="16" y="134.318" fill="#000" font-size="11" textLength="67.858" font-family="Arial">num_membre</text></g><!--entity a1--><g class="entity" data-qualified-name="a1" id="ent0002" data-source-line="15"><rect x="195.5" y="12" width="87.858" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="205.5" y="32.318" fill="#000" font-size="11" textLength="67.858" font-family="Arial">nom_membre</text></g><!--entity a2--><g class="entity" data-qualified-name="a2" id="ent0003" data-source-line="16"><rect x="187.5" y="63" width="103.757" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="197.5" y="83.318" fill="#000" font-size="11" textLength="83.757" font-family="Arial">prenom_membre</text></g><!--entity a3--><g class="entity" data-qualified-name="a3" id="ent0004" data-source-line="17"><rect x="205.5" y="114" width="68.324" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="215.5" y="134.318" fill="#000" font-size="11" textLength="48.324" font-family="Arial">telephone</text></g><!--entity a4--><g class="entity" data-qualified-name="a4" id="ent0005" data-source-line="18"><rect x="191" y="165" width="97.048" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="201" y="185.318" fill="#000" font-size="11" textLength="77.048" font-family="Arial">date_inscription</text></g><!--entity a5--><g class="entity" data-qualified-name="a5" id="ent0006" data-source-line="19"><rect x="12" y="304" width="75.65" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="22" y="324.318" fill="#000" font-size="11" textLength="55.65" font-family="Arial">code_barre</text></g><!--entity a6--><g class="entity" data-qualified-name="a6" id="ent0007" data-source-line="20"><rect x="219.5" y="304" width="40.179" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="229.5" y="324.318" fill="#000" font-size="11" textLength="20.179" font-family="Arial">isbn</text></g><!--entity a7--><g class="entity" data-qualified-name="a7" id="ent0008" data-source-line="21"><rect x="220.5" y="355" width="38.348" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="230.5" y="375.318" fill="#000" font-size="11" textLength="18.348" font-family="Arial">etat</text></g><!--entity a8--><g class="entity" data-qualified-name="a8" id="ent0009" data-source-line="22"><rect x="406.5" y="264" width="38.337" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="416.5" y="284.318" fill="#000" font-size="11" textLength="18.337" font-family="Arial">titre</text></g><!--entity a9--><g class="entity" data-qualified-name="a9" id="ent0010" data-source-line="23"><rect x="400" y="315" width="50.588" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="410" y="335.318" fill="#000" font-size="11" textLength="30.588" font-family="Arial">annee</text></g><!--entity a10--><g class="entity" data-qualified-name="a10" id="ent0011" data-source-line="24"><rect x="385" y="366" width="81.15" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="395" y="386.318" fill="#000" font-size="11" textLength="61.15" font-family="Arial">num_editeur</text></g><!--entity a11--><g class="entity" data-qualified-name="a11" id="ent0012" data-source-line="25"><rect x="502" y="366" width="81.15" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="512" y="386.318" fill="#000" font-size="11" textLength="61.15" font-family="Arial">nom_editeur</text></g><!--entity a12--><g class="entity" data-qualified-name="a12" id="ent0013" data-source-line="26"><rect x="6" y="224" width="87.88" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="16" y="244.318" fill="#000" font-size="11" textLength="67.88" font-family="Arial">date_emprunt</text></g><!--entity a13--><g class="entity" data-qualified-name="a13" id="ent0014" data-source-line="27"><rect x="387.5" y="213" width="76.262" height="32.649" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="397.5" y="233.318" fill="#000" font-size="11" textLength="56.262" font-family="Arial">date_retour</text></g><!--entity s0--><g class="entity" data-qualified-name="s0" id="ent0025" data-source-line="38"><ellipse cx="239.604" cy="240.321" rx="109.604" ry="24.321" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="137.798" y="243.145" fill="#000" font-size="11" textLength="203.613" font-family="Arial">num_membre, code_barre, date_emprunt</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0002" id="lnk15" data-link-type="dependency"><polygon points="195.361,32.937,185.823,30.479,190.429,33.763,187.145,38.369,195.361,32.937" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M63.335,113.967 C77.46,96.249 102.26,68.637 130,53.5 C150.023,42.574 169.708,37.235 190.429,33.763" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0003" id="lnk16" data-link-type="dependency"><polygon points="187.475,90.247,177.816,88.322,182.597,91.345,179.573,96.126,187.475,90.247" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M94.244,115.477 C105.796,111.681 118.318,107.761 130,104.5 C148.619,99.303 164.369,95.45 182.597,91.345" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0004" id="lnk17" data-link-type="dependency"><polygon points="205.324,130.5,196.324,126.5,200.324,130.5,196.324,134.5,205.324,130.5" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M94.016,130.5 C127.857,130.5 169.319,130.5 200.324,130.5" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0005" id="lnk18" data-link-type="dependency"><polygon points="190.778,170.839,182.926,164.894,185.91,169.7,181.103,172.683,190.778,170.839" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M94.297,144.813 C105.849,148.464 118.357,152.267 130,155.5 C149.784,160.993 166.918,165.256 185.91,169.7" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0006" data-entity-2="ent0007" id="lnk19" data-link-type="dependency"><polygon points="219.313,320.5,210.313,316.5,214.313,320.5,210.313,324.5,219.313,320.5" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M88.044,320.5 C127.532,320.5 183.521,320.5 214.313,320.5" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0006" data-entity-2="ent0008" id="lnk20" data-link-type="dependency"><polygon points="220.326,367.844,212.323,362.104,215.43,366.831,210.703,369.938,220.326,367.844" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M88.159,333.506 C101.298,337.898 116.232,342.657 130,346.5 C161.465,355.283 193.775,362.352 215.43,366.831" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0007" data-entity-2="ent0009" id="lnk21" data-link-type="dependency"><polygon points="406.234,284.471,396.59,282.474,401.348,285.533,398.289,290.291,406.234,284.471" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M259.843,316.295 C295.551,308.532 366.465,293.116 401.348,285.533" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0007" data-entity-2="ent0010" id="lnk22" data-link-type="dependency"><polygon points="399.903,330.03,391.158,325.5,394.912,329.731,390.681,333.485,399.903,330.03" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M259.843,321.656 C293.521,323.67 357.871,327.517 394.912,329.731" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0007" data-entity-2="ent0011" id="lnk23" data-link-type="dependency"><polygon points="393.534,365.927,387.27,358.326,389.061,363.692,383.695,365.483,393.534,365.927" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M259.666,323.83 C281.624,327.933 318.504,335.71 349,346.5 C364.059,351.828 375.643,356.989 389.061,363.692" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0011" data-entity-2="ent0012" id="lnk24" data-link-type="dependency"><polygon points="501.851,382.5,492.851,378.5,496.851,382.5,492.851,386.5,501.851,382.5" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M466.076,382.5 C477.641,382.5 485.281,382.5 496.851,382.5" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0025" id="lnk26" data-link-type="association"><path d="M64.136,147.042 C78.581,164.2 103.311,190.688 130,206.5 C135.859,209.971 142.11,213.125 148.54,215.982" style="stroke:#1F3A5F;stroke-width:1;stroke-dasharray:7,7;" fill="none"/></g><g class="link" data-entity-1="ent0006" data-entity-2="ent0025" id="lnk27" data-link-type="association"><path d="M88.044,304.695 C114.512,293.402 150.639,277.987 180.858,265.094" style="stroke:#1F3A5F;stroke-width:1;stroke-dasharray:7,7;" fill="none"/></g><g class="link" data-entity-1="ent0013" data-entity-2="ent0025" id="lnk28" data-link-type="association"><path d="M94.016,240.5 C104.936,240.5 117.17,240.5 129.775,240.5" style="stroke:#1F3A5F;stroke-width:1;stroke-dasharray:7,7;" fill="none"/></g><g class="link" data-entity-1="ent0025" data-entity-2="ent0014" id="lnk29" data-link-type="dependency"><polygon points="387.417,231.717,378.194,228.261,382.426,232.015,378.672,236.247,387.417,231.717" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M349.129,234.006 C362.823,233.187 371.018,232.697 382.426,232.015" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><?plantuml-src TP9DReCm48Ntd6AQRjCeGCZFfXAjmhAR7Y2Qm8HO0HkDZQAswjqBmH2JD9QGdkORFvx7VgeOynAXm2zL6z0b6PJewPEG5JAMe8-OgREGEHomqEIGZ0vO5oPHqdnWIH2pmE9__Yc-2NpVWJ6pEh-hGZ4y-qaOHua3cT8cHLuG_7W0RvYUSbQrp6n_SbajKPmHZrr-7PzQKuhwWSjscuH9_D2be8C1eu15VZIGYJQJKDAxPfl8kjoLLEwP9e0QS3w2QWnz5rPCjpnmkQ62ggEIbeKkoz3GJaYTigZQH5tBmcr9LKQxFNBl7RbGwBtTitJBpRsRhhmQ9H6cTrcxTPIIR7rpEnFAXA6QxRdlfZB6_jtPgAoubZQC7znn9gE6xQ67StXvUMq7tAjWK5Uwy33gr79GAm-NdLeFQZEe9dZpMUrx_LjoRdqArq5FuIwxdhT_dyqk8kg57rYbU-_m3m00?></g></svg><figcaption>Le graphe des dépendances de la fiche d'emprunt (dessiné par l'outil)</figcaption></figure>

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

```text
# Premier jet du MCD, dessiné d'après le dictionnaire des données
entite MEMBRE
  *num_membre       NUMBER(6)
  nom               VARCHAR2(40)
  prenom            VARCHAR2(40)
  telephone         VARCHAR2(20) ?
  date_inscription  DATE
entite LIVRE
  *isbn             VARCHAR2(13)
  titre             VARCHAR2(80)
  annee             NUMBER(4)
entite EXEMPLAIRE
  *code_barre       VARCHAR2(10)
  etat              VARCHAR2(10)
entite AUTEUR
  *num_auteur       NUMBER(6)
  nom               VARCHAR2(40)
  prenom            VARCHAR2(40) ?
entite EDITEUR
  *num_editeur      NUMBER(4)
  nom               VARCHAR2(40)
association CORRESPONDRE
  - EXEMPLAIRE 1,1
  - LIVRE      1,n
association ECRIRE
  - LIVRE  1,n
  - AUTEUR 1,n
association PUBLIER
  - LIVRE   1,1
  - EDITEUR 0,n
association EMPRUNTER
  - MEMBRE     0,n
  - EXEMPLAIRE 0,n
  date_emprunt      DATE
  date_retour       DATE ?
```

`*` marque l'identifiant, `?` une propriété facultative, et chaque patte d'association commence par `-`. On le vérifie :

```bash
merise verifier modeles/premier-jet.mcd
```

<p class="res">Résultat</p>

```text
5 entité(s), 4 association(s) : 3 problème(s)
  - la propriété nom apparaît dans MEMBRE et dans AUTEUR : une propriété n'appartient qu'à un seul objet (renommez-la)
  - la propriété prenom apparaît dans MEMBRE et dans AUTEUR : une propriété n'appartient qu'à un seul objet (renommez-la)
  - la propriété nom apparaît dans MEMBRE et dans EDITEUR : une propriété n'appartient qu'à un seul objet (renommez-la)
```

<div class="box piege" markdown="1">
Piège : les homonymes reviennent par la fenêtre

Le dictionnaire avait écarté le « nom » sans précision ; il revient au moment de dessiner, parce qu'on pense « une entité, son nom ». Merise impose qu'une propriété n'appartienne qu'à **un seul** objet du MCD. Ce n'est pas du zèle : au chapitre 4, chaque propriété deviendra une colonne, et une requête qui joint membres et auteurs aurait deux colonnes `nom` qu'il faudrait distinguer à chaque fois.
</div>

L'outil vérifie les règles de construction : un identifiant par entité, une propriété dans un seul objet, des cardinalités permises, au moins deux pattes par association, et quelques règles de forme que le chapitre 3 présente. Une fois les homonymes renommés, la version 1 :

```text
# MCD de la bibliothèque, version 1 : les homonymes du premier jet sont renommés
entite MEMBRE
  *num_membre       NUMBER(6)
  nom_membre        VARCHAR2(40)
  prenom_membre     VARCHAR2(40)
  telephone         VARCHAR2(20) ?
  date_inscription  DATE
entite LIVRE
  *isbn             VARCHAR2(13)
  titre             VARCHAR2(80)
  annee             NUMBER(4)
entite EXEMPLAIRE
  *code_barre       VARCHAR2(10)
  etat              VARCHAR2(10)
entite AUTEUR
  *num_auteur       NUMBER(6)
  nom_auteur        VARCHAR2(40)
  prenom_auteur     VARCHAR2(40) ?
entite EDITEUR
  *num_editeur      NUMBER(4)
  nom_editeur       VARCHAR2(40)
association CORRESPONDRE
  - EXEMPLAIRE 1,1
  - LIVRE      1,n
association ECRIRE
  - LIVRE  1,n
  - AUTEUR 1,n
association PUBLIER
  - LIVRE   1,1
  - EDITEUR 0,n
association EMPRUNTER
  - MEMBRE     0,n
  - EXEMPLAIRE 0,n
  date_emprunt      DATE
  date_retour       DATE ?
```

```bash
merise verifier modeles/bibliotheque-v1.mcd
merise dessin modeles/bibliotheque-v1.mcd > diagrammes/mcd-v1.puml
```

<p class="res">Résultat</p>

```text
5 entité(s), 4 association(s) : aucun problème
```

<figure class="uml"><svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" version="1.1" data-diagram-type="DESCRIPTION" width="300px" viewBox="0 0 300 495" zoomAndPan="magnify" contentStyleType="text/css"><?plantuml 1.2026.10?><defs/><g font-family="sans-serif" lengthAdjust="spacing"><!--entity MEMBRE--><g class="entity" data-qualified-name="MEMBRE" id="ent0001" data-source-line="14"><rect x="6" y="12" width="103.757" height="103.894" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="16" y="32.318" fill="#000" font-size="11" textLength="48.888" font-weight="700" font-family="Arial">MEMBRE</text><line x1="7" y1="34.649" x2="108.757" y2="34.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="16" y="48.967" fill="#000" font-size="11" textLength="67.858" text-decoration="underline" font-family="Arial">num_membre</text><text x="16" y="61.616" fill="#000" font-size="11" textLength="67.858" font-family="Arial">nom_membre</text><text x="16" y="74.265" fill="#000" font-size="11" textLength="83.757" font-family="Arial">prenom_membre</text><text x="16" y="86.914" fill="#000" font-size="11" textLength="48.324" font-family="Arial">telephone</text><text x="16" y="99.563" fill="#000" font-size="11" textLength="77.048" font-family="Arial">date_inscription</text></g><!--entity LIVRE--><g class="entity" data-qualified-name="LIVRE" id="ent0002" data-source-line="15"><rect x="32" y="218.5" width="52.393" height="78.596" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="42" y="238.818" fill="#000" font-size="11" textLength="32.393" font-weight="700" font-family="Arial">LIVRE</text><line x1="33" y1="241.149" x2="83.393" y2="241.149" style="stroke:#1F3A5F;stroke-width:1;"/><text x="42" y="255.467" fill="#000" font-size="11" textLength="20.179" text-decoration="underline" font-family="Arial">isbn</text><text x="42" y="268.116" fill="#000" font-size="11" textLength="18.337" font-family="Arial">titre</text><text x="42" y="280.765" fill="#000" font-size="11" textLength="30.588" font-family="Arial">annee</text></g><!--entity EXEMPLAIRE--><g class="entity" data-qualified-name="EXEMPLAIRE" id="ent0003" data-source-line="16"><rect x="12" y="134" width="91.511" height="65.947" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="22" y="154.318" fill="#000" font-size="11" textLength="71.511" font-weight="700" font-family="Arial">EXEMPLAIRE</text><line x1="13" y1="156.649" x2="102.511" y2="156.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="22" y="170.967" fill="#000" font-size="11" textLength="55.65" text-decoration="underline" font-family="Arial">code_barre</text><text x="22" y="183.616" fill="#000" font-size="11" textLength="18.348" font-family="Arial">etat</text></g><!--entity AUTEUR--><g class="entity" data-qualified-name="AUTEUR" id="ent0004" data-source-line="17"><rect x="10.5" y="315.5" width="94.604" height="78.596" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="20.5" y="335.818" fill="#000" font-size="11" textLength="45.832" font-weight="700" font-family="Arial">AUTEUR</text><line x1="11.5" y1="338.149" x2="104.104" y2="338.149" style="stroke:#1F3A5F;stroke-width:1;"/><text x="20.5" y="352.467" fill="#000" font-size="11" textLength="58.706" text-decoration="underline" font-family="Arial">num_auteur</text><text x="20.5" y="365.116" fill="#000" font-size="11" textLength="58.706" font-family="Arial">nom_auteur</text><text x="20.5" y="377.765" fill="#000" font-size="11" textLength="74.604" font-family="Arial">prenom_auteur</text></g><!--entity EDITEUR--><g class="entity" data-qualified-name="EDITEUR" id="ent0005" data-source-line="18"><rect x="17.5" y="413" width="81.15" height="65.947" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="27.5" y="433.318" fill="#000" font-size="11" textLength="48.281" font-weight="700" font-family="Arial">EDITEUR</text><line x1="18.5" y1="435.649" x2="97.65" y2="435.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="27.5" y="449.967" fill="#000" font-size="11" textLength="61.15" text-decoration="underline" font-family="Arial">num_editeur</text><text x="27.5" y="462.616" fill="#000" font-size="11" textLength="61.15" font-family="Arial">nom_editeur</text></g><!--entity CORRESPONDRE--><g class="entity" data-qualified-name="CORRESPONDRE" id="ent0006" data-source-line="19"><ellipse cx="224.699" cy="219.84" rx="59.699" ry="14.34" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="177.637" y="222.664" fill="#000" font-size="11" textLength="94.123" font-weight="700" font-family="Arial">CORRESPONDRE</text></g><!--entity ECRIRE--><g class="entity" data-qualified-name="ECRIRE" id="ent0007" data-source-line="20"><ellipse cx="224.388" cy="269.944" rx="32.388" ry="11.944" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="203.608" y="272.769" fill="#000" font-size="11" textLength="41.562" font-weight="700" font-family="Arial">ECRIRE</text></g><!--entity PUBLIER--><g class="entity" data-qualified-name="PUBLIER" id="ent0008" data-source-line="21"><ellipse cx="224.64" cy="378.944" rx="37.14" ry="11.944" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="200.499" y="381.769" fill="#000" font-size="11" textLength="48.281" font-weight="700" font-family="Arial">PUBLIER</text></g><!--entity EMPRUNTER--><g class="entity" data-qualified-name="EMPRUNTER" id="ent0009" data-source-line="22"><ellipse cx="224.402" cy="92.081" rx="52.402" ry="35.581" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="189.568" y="78.127" fill="#000" font-size="11" textLength="69.668" font-weight="700" font-family="Arial">EMPRUNTER</text><line x1="175.875" y1="80.458" x2="272.93" y2="80.458" style="stroke:#1F3A5F;stroke-width:1;"/><text x="190.462" y="94.776" fill="#000" font-size="11" textLength="67.88" font-family="Arial">date_emprunt</text><text x="196.271" y="107.425" fill="#000" font-size="11" textLength="56.262" font-family="Arial">date_retour</text></g><g class="link" data-entity-1="ent0003" data-entity-2="ent0006" id="lnk10" data-link-type="association"><path d="M104.386,181.623 C127.4,189.038 155.269,198.017 178.262,205.425" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="130" y="186.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,1</text></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0006" id="lnk11" data-link-type="association"><path d="M84.343,252.146 C105.702,247.212 137.104,239.958 164.675,233.589" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="130" y="233.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,n</text></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0007" id="lnk12" data-link-type="association"><path d="M84.343,259.849 C113.272,261.959 160.626,265.413 191.93,267.697" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="130" y="259.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,n</text></g><g class="link" data-entity-1="ent0004" data-entity-2="ent0007" id="lnk13" data-link-type="association"><path d="M105.802,355.388 C119.595,354.017 134.366,351.015 147,345 C177.228,330.609 202.768,299.377 215.269,282.101" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="130" y="341.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,n</text></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0008" id="lnk14" data-link-type="association"><path d="M84.343,276.641 C118.41,301.699 178.024,345.549 206.894,366.785" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="130" y="307.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,1</text></g><g class="link" data-entity-1="ent0005" data-entity-2="ent0008" id="lnk15" data-link-type="association"><path d="M98.821,429.781 C128.107,417.853 167.277,401.899 193.841,391.08" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="130" y="406.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0009" id="lnk16" data-link-type="association"><path d="M110.147,72.706 C129.765,76.045 152.151,79.855 171.818,83.203" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="130" y="73.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><g class="link" data-entity-1="ent0003" data-entity-2="ent0009" id="lnk17" data-link-type="association"><path d="M104.386,146.307 C125.308,136.769 150.242,125.4 171.878,115.536" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="130" y="124.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><?plantuml-src TPB1RgCm48RlF8KtlMxKeggNLHI9f4P2IjA8DbKFaQ819iGgsCZOgjhLllk23GH8uXFZV-QRVyRyAYIaEP0CleLMfCnH0GUd_6Iy00avAK-GY2_6KtA4hCIUak0HTAPymTK6SYIUP91Trr_P3nBNxOcUbE9hAJ8XoPthFtfFVa-K65SkqWp9NuUG1SIVgHIQ9qs-Rqwj29cW75B-zJYwn1ZA6nHA_KVVkqd9yAY84aIozAH8mcfFJ73dx6qoY-Phkbw4T7OVpVTyMfqzd-avr_aXnpoIEBlNbS156-zv8R4VAiomE0bUVIQWyC1u6KjMr9qc14fY-QEcg-3zeYSh8swxAQPgCd2EQ1WcVOIW7tIzNNd11ISM2HuYaAttwdTGXdAk6A6ytHlTXLTM05gXbkSLsBXRWGqDsoB65f-36s1Cs93SN5YVjinftxv6BL_2aBvkNpRFTbwJsBySPDDb6FJoR3Z8sEuMgu26NKeJ3odhRRZRlD710EQDCI-avgg992hHMczBdFEooNGwS4h-a8dxsvquvbMlgxodMlVTlTtq5Q4hQ6Rf-ZJx74aFTOtzEGsiTTvfmmakzFy0?></g></svg><figcaption>Le MCD de la bibliothèque, version 1 (dessiné par l'outil à partir du fichier)</figcaption></figure>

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

```text
# L'autre solution : une entité JOUR, et une association ternaire
entite MEMBRE
  *num_membre       NUMBER(6)
entite EXEMPLAIRE
  *code_barre       VARCHAR2(10)
entite JOUR
  *date_emprunt     DATE
association EMPRUNTER
  - MEMBRE     0,n
  - EXEMPLAIRE 0,n
  - JOUR       0,n
  date_retour       DATE ?
```

```bash
merise verifier modeles/emprunter-jour.mcd
merise dessin modeles/emprunter-jour.mcd > diagrammes/mcd-jour.puml
```

<p class="res">Résultat</p>

```text
3 entité(s), 1 association(s) : aucun problème
```

<figure class="uml"><svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" version="1.1" data-diagram-type="DESCRIPTION" width="271px" viewBox="0 0 271 223" zoomAndPan="magnify" contentStyleType="text/css"><?plantuml 1.2026.10?><defs/><g font-family="sans-serif" lengthAdjust="spacing"><!--entity MEMBRE--><g class="entity" data-qualified-name="MEMBRE" id="ent0001" data-source-line="14"><rect x="8" y="12" width="87.858" height="53.298" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="18" y="32.318" fill="#000" font-size="11" textLength="48.888" font-weight="700" font-family="Arial">MEMBRE</text><line x1="9" y1="34.649" x2="94.858" y2="34.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="18" y="48.967" fill="#000" font-size="11" textLength="67.858" text-decoration="underline" font-family="Arial">num_membre</text></g><!--entity EXEMPLAIRE--><g class="entity" data-qualified-name="EXEMPLAIRE" id="ent0002" data-source-line="15"><rect x="6" y="83" width="91.511" height="53.298" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="16" y="103.318" fill="#000" font-size="11" textLength="71.511" font-weight="700" font-family="Arial">EXEMPLAIRE</text><line x1="7" y1="105.649" x2="96.511" y2="105.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="16" y="119.967" fill="#000" font-size="11" textLength="55.65" text-decoration="underline" font-family="Arial">code_barre</text></g><!--entity JOUR--><g class="entity" data-qualified-name="JOUR" id="ent0003" data-source-line="16"><rect x="8" y="154" width="87.88" height="53.298" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="18" y="174.318" fill="#000" font-size="11" textLength="30.562" font-weight="700" font-family="Arial">JOUR</text><line x1="9" y1="176.649" x2="94.88" y2="176.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="18" y="190.967" fill="#000" font-size="11" textLength="67.88" text-decoration="underline" font-family="Arial">date_emprunt</text></g><!--entity EMPRUNTER--><g class="entity" data-qualified-name="EMPRUNTER" id="ent0004" data-source-line="17"><ellipse cx="203.811" cy="109.351" rx="50.811" ry="25.851" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="168.977" y="102.848" fill="#000" font-size="11" textLength="69.668" font-weight="700" font-family="Arial">EMPRUNTER</text><line x1="154.666" y1="105.179" x2="252.956" y2="105.179" style="stroke:#1F3A5F;stroke-width:1;"/><text x="175.68" y="119.497" fill="#000" font-size="11" textLength="56.262" font-family="Arial">date_retour</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0004" id="lnk5" data-link-type="association"><path d="M96.386,59.036 C114.037,67.391 134.548,77.099 152.837,85.756" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="118" y="66.818" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0004" id="lnk6" data-link-type="association"><path d="M98.005,109.5 C115.264,109.5 135.061,109.5 152.778,109.5" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="118" y="105.818" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><g class="link" data-entity-1="ent0003" data-entity-2="ent0004" id="lnk7" data-link-type="association"><path d="M96.386,159.964 C114.037,151.609 134.548,141.901 152.837,133.244" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="118" y="139.818" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><?plantuml-src TP11Jy9048Nl_HLZlKgG42-cQL9CcsWi4fJ40mcPTeUoeRjBfhiXQlplKX1RiCnnttlVlDch3MEX44hyCCv2fSYYHgzQIxr1HWNL2eNPIbt04ikAMegW9RhI9aRRCIg2Y2MMtVgh_2GO35fYn6os3wOq3DU3P1ZT9IsHAT-rA4g2BmzWXFcwOEEq-FKd-waLmuBubFBTuhYASgmkKE8u6IRHHKf9ImlM0CjYPK78kfCqsckw-K4Mfd4wciP1FmldkhURkGvSg9rQA58PKz1teGzOmS5t5exVutJo73t-0-H6q293RW4QxndawMKsFOiBjBGWjM6dxH-Wzdd73zblJoVJsVWjFadleqpME3wiFPgymmNGwpLlS0_-xOtslQPSjrxlxbH-0000?></g></svg><figcaption>Première solution : une association ternaire avec une entité JOUR</figcaption></figure>

Cette solution est fidèle au chapitre 1, mais l'entité JOUR est artificielle (un calendrier qu'on ne gère pas vraiment), et deux emprunts du même exemplaire par le même membre le même jour restent impossibles.

**Une entité EMPRUNT**, avec son propre identifiant, reliée au membre et à l'exemplaire par deux associations `1,1` : chaque emprunt est un objet, numéroté. C'est la solution retenue pour la version 2.

<div class="box piege" markdown="1">
Piège : une ternaire avec une patte « 1 »

Si l'une des pattes d'une association ternaire a une cardinalité maximale de 1, cette entité est reliée à **une seule** occurrence de l'association : les deux autres entités se déduisent d'elle. L'association cache alors deux associations binaires, et Merise demande de la décomposer. L'outil le refuse :

```text
# Une ternaire mal construite : un exemplaire n'est emprunté qu'une fois dans toute sa vie ?
entite MEMBRE
  *num_membre       NUMBER(6)
entite EXEMPLAIRE
  *code_barre       VARCHAR2(10)
entite JOUR
  *date_emprunt     DATE
association EMPRUNTER
  - MEMBRE     0,n
  - EXEMPLAIRE 0,1
  - JOUR       0,n
```

<p class="res">Résultat</p>

```text
3 entité(s), 1 association(s) : 1 problème(s)
  - l'association EMPRUNTER a 3 pattes dont une de cardinalité maximale 1 : décomposez-la en associations binaires
```
</div>

## Une association réflexive

Un enfant inscrit a un membre adulte **responsable**. L'association relie MEMBRE à lui-même : c'est une association **réflexive**. Pour savoir qui est qui, chaque patte reçoit un **rôle** : un enfant a au plus un responsable (`0,1`, rôle `enfant`), un responsable peut répondre de plusieurs enfants (`0,n`, rôle `responsable`).

## La version 2

```text
# MCD de la bibliothèque, version 2 : l'emprunt devient une entité ; un enfant a un membre responsable
entite MEMBRE
  *num_membre       NUMBER(6)
  nom_membre        VARCHAR2(40)
  prenom_membre     VARCHAR2(40)
  telephone         VARCHAR2(20) ?
  date_inscription  DATE
entite LIVRE
  *isbn             VARCHAR2(13)
  titre             VARCHAR2(80)
  annee             NUMBER(4)
entite EXEMPLAIRE
  *code_barre       VARCHAR2(10)
  etat              VARCHAR2(10)
entite AUTEUR
  *num_auteur       NUMBER(6)
  nom_auteur        VARCHAR2(40)
  prenom_auteur     VARCHAR2(40) ?
entite EDITEUR
  *num_editeur      NUMBER(4)
  nom_editeur       VARCHAR2(40)
entite EMPRUNT
  *num_emprunt      NUMBER(8)
  date_emprunt      DATE
  date_retour       DATE ?
association CORRESPONDRE
  - EXEMPLAIRE 1,1
  - LIVRE      1,n
association ECRIRE
  - LIVRE  1,n
  - AUTEUR 1,n
association PUBLIER
  - LIVRE   1,1
  - EDITEUR 0,n
association FAIRE
  - EMPRUNT    1,1
  - MEMBRE     0,n
association CONCERNER
  - EMPRUNT    1,1
  - EXEMPLAIRE 0,n
association REPONDRE_DE
  - MEMBRE 0,1 enfant
  - MEMBRE 0,n responsable
```

```bash
merise verifier modeles/bibliotheque.mcd
merise dessin modeles/bibliotheque.mcd > diagrammes/mcd-bibliotheque.puml
```

<p class="res">Résultat</p>

```text
6 entité(s), 6 association(s) : aucun problème
```

<figure class="uml"><svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" version="1.1" data-diagram-type="DESCRIPTION" width="352px" viewBox="0 0 352 593" zoomAndPan="magnify" contentStyleType="text/css"><?plantuml 1.2026.10?><defs/><g font-family="sans-serif" lengthAdjust="spacing"><!--entity MEMBRE--><g class="entity" data-qualified-name="MEMBRE" id="ent0001" data-source-line="14"><rect x="6" y="12" width="103.757" height="103.894" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="16" y="32.318" fill="#000" font-size="11" textLength="48.888" font-weight="700" font-family="Arial">MEMBRE</text><line x1="7" y1="34.649" x2="108.757" y2="34.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="16" y="48.967" fill="#000" font-size="11" textLength="67.858" text-decoration="underline" font-family="Arial">num_membre</text><text x="16" y="61.616" fill="#000" font-size="11" textLength="67.858" font-family="Arial">nom_membre</text><text x="16" y="74.265" fill="#000" font-size="11" textLength="83.757" font-family="Arial">prenom_membre</text><text x="16" y="86.914" fill="#000" font-size="11" textLength="48.324" font-family="Arial">telephone</text><text x="16" y="99.563" fill="#000" font-size="11" textLength="77.048" font-family="Arial">date_inscription</text></g><!--entity LIVRE--><g class="entity" data-qualified-name="LIVRE" id="ent0002" data-source-line="15"><rect x="32" y="316.5" width="52.393" height="78.596" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="42" y="336.818" fill="#000" font-size="11" textLength="32.393" font-weight="700" font-family="Arial">LIVRE</text><line x1="33" y1="339.149" x2="83.393" y2="339.149" style="stroke:#1F3A5F;stroke-width:1;"/><text x="42" y="353.467" fill="#000" font-size="11" textLength="20.179" text-decoration="underline" font-family="Arial">isbn</text><text x="42" y="366.116" fill="#000" font-size="11" textLength="18.337" font-family="Arial">titre</text><text x="42" y="378.765" fill="#000" font-size="11" textLength="30.588" font-family="Arial">annee</text></g><!--entity EXEMPLAIRE--><g class="entity" data-qualified-name="EXEMPLAIRE" id="ent0003" data-source-line="16"><rect x="12" y="232" width="91.511" height="65.947" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="22" y="252.318" fill="#000" font-size="11" textLength="71.511" font-weight="700" font-family="Arial">EXEMPLAIRE</text><line x1="13" y1="254.649" x2="102.511" y2="254.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="22" y="268.967" fill="#000" font-size="11" textLength="55.65" text-decoration="underline" font-family="Arial">code_barre</text><text x="22" y="281.616" fill="#000" font-size="11" textLength="18.348" font-family="Arial">etat</text></g><!--entity AUTEUR--><g class="entity" data-qualified-name="AUTEUR" id="ent0004" data-source-line="17"><rect x="10.5" y="413.5" width="94.604" height="78.596" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="20.5" y="433.818" fill="#000" font-size="11" textLength="45.832" font-weight="700" font-family="Arial">AUTEUR</text><line x1="11.5" y1="436.149" x2="104.104" y2="436.149" style="stroke:#1F3A5F;stroke-width:1;"/><text x="20.5" y="450.467" fill="#000" font-size="11" textLength="58.706" text-decoration="underline" font-family="Arial">num_auteur</text><text x="20.5" y="463.116" fill="#000" font-size="11" textLength="58.706" font-family="Arial">nom_auteur</text><text x="20.5" y="475.765" fill="#000" font-size="11" textLength="74.604" font-family="Arial">prenom_auteur</text></g><!--entity EDITEUR--><g class="entity" data-qualified-name="EDITEUR" id="ent0005" data-source-line="18"><rect x="17.5" y="511" width="81.15" height="65.947" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="27.5" y="531.318" fill="#000" font-size="11" textLength="48.281" font-weight="700" font-family="Arial">EDITEUR</text><line x1="18.5" y1="533.649" x2="97.65" y2="533.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="27.5" y="547.967" fill="#000" font-size="11" textLength="61.15" text-decoration="underline" font-family="Arial">num_editeur</text><text x="27.5" y="560.616" fill="#000" font-size="11" textLength="61.15" font-family="Arial">nom_editeur</text></g><!--entity EMPRUNT--><g class="entity" data-qualified-name="EMPRUNT" id="ent0006" data-source-line="19"><rect x="14" y="134.5" width="87.88" height="78.596" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="24" y="154.818" fill="#000" font-size="11" textLength="54.388" font-weight="700" font-family="Arial">EMPRUNT</text><line x1="15" y1="157.149" x2="100.88" y2="157.149" style="stroke:#1F3A5F;stroke-width:1;"/><text x="24" y="171.467" fill="#000" font-size="11" textLength="67.869" text-decoration="underline" font-family="Arial">num_emprunt</text><text x="24" y="184.116" fill="#000" font-size="11" textLength="67.88" font-family="Arial">date_emprunt</text><text x="24" y="196.765" fill="#000" font-size="11" textLength="56.262" font-family="Arial">date_retour</text></g><!--entity CORRESPONDRE--><g class="entity" data-qualified-name="CORRESPONDRE" id="ent0007" data-source-line="20"><ellipse cx="276.699" cy="309.84" rx="59.699" ry="14.34" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="229.637" y="312.664" fill="#000" font-size="11" textLength="94.123" font-weight="700" font-family="Arial">CORRESPONDRE</text></g><!--entity ECRIRE--><g class="entity" data-qualified-name="ECRIRE" id="ent0008" data-source-line="21"><ellipse cx="276.388" cy="413.944" rx="32.388" ry="11.944" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="255.608" y="416.769" fill="#000" font-size="11" textLength="41.562" font-weight="700" font-family="Arial">ECRIRE</text></g><!--entity PUBLIER--><g class="entity" data-qualified-name="PUBLIER" id="ent0009" data-source-line="22"><ellipse cx="276.64" cy="519.944" rx="37.14" ry="11.944" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="252.499" y="522.769" fill="#000" font-size="11" textLength="48.281" font-weight="700" font-family="Arial">PUBLIER</text></g><!--entity FAIRE--><g class="entity" data-qualified-name="FAIRE" id="ent0010" data-source-line="23"><ellipse cx="276.335" cy="142.944" rx="26.335" ry="11.944" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="259.835" y="145.769" fill="#000" font-size="11" textLength="33" font-weight="700" font-family="Arial">FAIRE</text></g><!--entity CONCERNER--><g class="entity" data-qualified-name="CONCERNER" id="ent0011" data-source-line="24"><ellipse cx="276.502" cy="231" rx="50.502" ry="12.5" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="241.055" y="233.825" fill="#000" font-size="11" textLength="70.893" font-weight="700" font-family="Arial">CONCERNER</text></g><!--entity REPONDRE_DE--><g class="entity" data-qualified-name="REPONDRE_DE" id="ent0012" data-source-line="25"><ellipse cx="276.47" cy="41.994" rx="55.47" ry="13.494" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="234.6" y="44.818" fill="#000" font-size="11" textLength="83.741" font-weight="700" font-family="Arial">REPONDRE_DE</text></g><g class="link" data-entity-1="ent0003" data-entity-2="ent0007" id="lnk13" data-link-type="association"><path d="M104.122,274.379 C136.838,281.179 181.38,290.437 216.854,297.81" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="275.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,1</text></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0007" id="lnk14" data-link-type="association"><path d="M84.259,350.633 C116.495,343.784 173.27,331.721 216.612,322.512" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="323.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,n</text></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0008" id="lnk15" data-link-type="association"><path d="M84.2,361.269 C112.355,367.311 159.21,377.83 199,389 C213.798,393.154 230.003,398.354 243.674,402.934" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="367.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,n</text></g><g class="link" data-entity-1="ent0004" data-entity-2="ent0008" id="lnk16" data-link-type="association"><path d="M105.593,455.206 C133.098,455.472 168.408,454.003 199,447 C218.175,442.61 238.567,433.571 253.471,426.062" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="443.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,n</text></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0009" id="lnk17" data-link-type="association"><path d="M84.056,378.721 C96.544,389.106 112.306,400.874 128,409 C157.337,424.189 171.378,412.878 199,431 C230.346,451.565 256.152,488.545 268.189,507.72" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="405.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,1</text></g><g class="link" data-entity-1="ent0005" data-entity-2="ent0009" id="lnk18" data-link-type="association"><path d="M98.709,539.598 C138.872,535.146 200.417,528.323 239.282,524.015" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="525.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><g class="link" data-entity-1="ent0006" data-entity-2="ent0010" id="lnk19" data-link-type="association"><path d="M102.032,167.838 C146.18,161.517 213.399,151.892 249.842,146.674" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="150.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,1</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0010" id="lnk20" data-link-type="association"><path d="M110.212,83.397 C116.204,85.637 122.233,87.878 128,90 C170.645,105.695 220.421,123.467 249.876,133.928" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="86.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><g class="link" data-entity-1="ent0006" data-entity-2="ent0011" id="lnk21" data-link-type="association"><path d="M102.032,185.33 C138.287,194.875 190.103,208.517 227.654,218.403" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="188.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,1</text></g><g class="link" data-entity-1="ent0003" data-entity-2="ent0011" id="lnk22" data-link-type="association"><path d="M104.213,260.097 C131.701,256.89 167.465,252.317 199,247 C207.697,245.534 216.909,243.781 225.815,241.981" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="243.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0012" id="lnk23" data-link-type="association"><path d="M110.171,69.461 C136.813,71.206 169.83,71.646 199,67 C213.351,64.715 228.667,60.16 241.796,55.557" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156.309" y="50.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,1</text><text x="145" y="62.967" fill="#000" font-size="11" textLength="37.909" font-family="Arial">(enfant)</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0012" id="lnk24" data-link-type="association"><path d="M110.041,42.463 C116.009,40.637 122.081,39.078 128,38 C158.369,32.468 192.829,33.03 220.799,35.175" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="155.983" y="16.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text><text x="130" y="28.967" fill="#000" font-size="11" textLength="67.257" font-family="Arial">(responsable)</text></g><?plantuml-src VPDHRzem4CVVyocyx6MLXjgesik4a08u4X9Gb9Pg3qZ88GTOJSwHxQZQfdtt9NP8d1IQ9-x-__lT-Mo-59ATSaOozbkKcgWSD4FcgJUE1PCi9-hCKl7EyKIEB5FWA2aSMPdfIA1Uinn8A3dBhklF_0-G8734K4hnFXEPaEHh43s6Fo97b72efZXbGFvwX4pPuUqaHObfuu_CLoj2fY3xb7yEfrHmOEe6XTBeCGflKZ8uQg85aVnqrYJbzKnSeDVDve-JoOgkfZ4TtoUJ7OwgRuVZSe9bliyXJoICxyjAG769TrX8S4CD6HHdWTNFb6dOSrG7oOkwaq-O8fO_QBfSl7xeoLM2jflckYOpH033CFO1WlwYgyqoN7pW74GA-uJ9o-pLSz26qbKCKE7sXMxZAojWfOPITYkmSRi26ngsHGn7d2zkW27bVNAJi7FQiY5ijOctwvThiBoG9MeBCtVGP9f8WXONj8LubsTLWsTFSKoVDq_hkLsbCRh9dflEueNZis7FiTbEbmiQjvOcxdcYq8MOQ33JUaRZjKDfCprVJEs8-tb7St9UT-LaDEeTYlmaVl0zy3tpjgwhwAZse6tUtlSLeIreZjtsQMvr83tKDSsjr99PHLjZ_pkz_B2WtKlNQ71cHpV57TJPb5M37Nu3F3BKTv_wiF99K8L0nP8Cxlp_?></g></svg><figcaption>Le MCD de la bibliothèque, version 2 : l'emprunt est une entité ; un enfant a un responsable</figcaption></figure>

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

```java
for (Association a : mcd.associations()) {
    List<Patte> pattes = a.pattes();
    boolean binaire = pattes.size() == 2;
    if (binaire && pattes.stream().anyMatch(Patte::maxUn)) {
        boolean deuxUn = pattes.get(0).maxUn() && pattes.get(1).maxUn();
        Patte porteur = pattes.stream().filter(Patte::maxUn)
                .filter(p -> !deuxUn || p.minUn()).findFirst().orElse(pattes.get(0));
        Patte autre = pattes.get(0) == porteur ? pattes.get(1) : pattes.get(0);
        Brouillon t = tables.get(porteur.entite());
        List<String> fk = migrer(tables.get(autre.entite()), autre.role(), t, porteur.minUn());
        if (deuxUn) {
            t.uniques.add(fk);
        }
        for (Propriete p : a.proprietes()) {
            t.ajouter(new Colonne(p.nom(), p.type(), p.obligatoire() && porteur.minUn()));
        }
        journal.add("règle " + (deuxUn ? 3 : 2) + " : " + a.nom() + " (" + porteur.entite() + " "
                + porteur.cardinalites() + ") disparaît ; la table " + t.nom + " reçoit la clé étrangère "
                + String.join(", ", fk) + (porteur.minUn() ? ", obligatoire" : ", facultative")
                + (deuxUn ? " et unique" : "")
                + (a.proprietes().isEmpty() ? "" : ", et les propriétés de l'association"));
    } else {
        Brouillon t = new Brouillon(a.nom());
        for (Patte p : pattes) {
            t.cle.addAll(migrer(tables.get(p.entite()), p.role(), t, true));
        }
        for (Propriete p : a.proprietes()) {
            t.ajouter(new Colonne(p.nom(), p.type(), p.obligatoire()));
        }
        tables.put(a.nom(), t);
        journal.add("règle 4 : l'association " + a.nom() + " ("
                + String.join(" – ", pattes.stream().map(Patte::cardinalites).toList())
                + ") devient la table " + a.nom() + ", de clé primaire " + String.join(", ", t.cle));
    }
}
```

## Le MLD de la bibliothèque

```bash
merise mld modeles/bibliotheque.mcd
```

<p class="res">Résultat</p>

```text
règle 1 : l'entité MEMBRE devient la table MEMBRE, de clé primaire num_membre
règle 1 : l'entité LIVRE devient la table LIVRE, de clé primaire isbn
règle 1 : l'entité EXEMPLAIRE devient la table EXEMPLAIRE, de clé primaire code_barre
règle 1 : l'entité AUTEUR devient la table AUTEUR, de clé primaire num_auteur
règle 1 : l'entité EDITEUR devient la table EDITEUR, de clé primaire num_editeur
règle 1 : l'entité EMPRUNT devient la table EMPRUNT, de clé primaire num_emprunt
règle 2 : CORRESPONDRE (EXEMPLAIRE 1,1) disparaît ; la table EXEMPLAIRE reçoit la clé étrangère isbn, obligatoire
règle 4 : l'association ECRIRE (1,n – 1,n) devient la table ECRIRE, de clé primaire isbn, num_auteur
règle 2 : PUBLIER (LIVRE 1,1) disparaît ; la table LIVRE reçoit la clé étrangère num_editeur, obligatoire
règle 2 : FAIRE (EMPRUNT 1,1) disparaît ; la table EMPRUNT reçoit la clé étrangère num_membre, obligatoire
règle 2 : CONCERNER (EMPRUNT 1,1) disparaît ; la table EMPRUNT reçoit la clé étrangère code_barre, obligatoire
règle 2 : REPONDRE_DE (MEMBRE 0,1) disparaît ; la table MEMBRE reçoit la clé étrangère num_membre_responsable, facultative

MEMBRE ([num_membre], nom_membre, prenom_membre, telephone, date_inscription, #num_membre_responsable)
AUTEUR ([num_auteur], nom_auteur, prenom_auteur)
EDITEUR ([num_editeur], nom_editeur)
LIVRE ([isbn], titre, annee, #num_editeur)
EXEMPLAIRE ([code_barre], etat, #isbn)
EMPRUNT ([num_emprunt], date_emprunt, date_retour, #num_membre, #code_barre)
ECRIRE ([#isbn, #num_auteur])
```

La notation : la clé primaire entre crochets, `#` devant une clé étrangère. L'association réflexive a donné une clé étrangère `num_membre_responsable` dans la table MEMBRE elle-même : le rôle de la patte complète le nom de la colonne. Les règles sur les associations de la version 1 et de la solution JOUR confirment le chapitre 3 :

```bash
merise mld modeles/emprunter-jour.mcd | tail -1
merise mld modeles/bibliotheque-v1.mcd | tail -1
```

<p class="res">Résultat</p>

```text
EMPRUNTER ([#num_membre, #code_barre, #date_emprunt], date_retour)
EMPRUNTER ([#num_membre, #code_barre], date_emprunt, date_retour)
```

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

```sql
-- La fiche d'emprunt recopiée telle quelle dans une seule table : une ligne par emprunt.
CREATE TABLE fiche_emprunt (
    num_membre    NUMBER(6)     NOT NULL,
    nom_membre    VARCHAR2(40)  NOT NULL,
    telephone     VARCHAR2(20),
    code_barre    VARCHAR2(10)  NOT NULL,
    isbn          VARCHAR2(13)  NOT NULL,
    titre         VARCHAR2(80)  NOT NULL,
    date_emprunt  DATE          NOT NULL,
    date_retour   DATE,
    CONSTRAINT pk_fiche_emprunt PRIMARY KEY (num_membre, code_barre, date_emprunt)
);
SET FEEDBACK OFF
INSERT INTO fiche_emprunt VALUES (101, 'Diallo',  '0701020304', 'EX-0001', '9782070612758', 'Le Petit Prince',                  DATE '2026-09-02', DATE '2026-09-18');
INSERT INTO fiche_emprunt VALUES (102, 'Kouassi', '0505060708', 'EX-0002', '9782253096337', 'Les Misérables',                   DATE '2026-09-02', DATE '2026-09-25');
INSERT INTO fiche_emprunt VALUES (103, 'Diallo',  '0102030405', 'EX-0003', '9782253010692', 'Vingt mille lieues sous les mers', DATE '2026-09-05', NULL);
INSERT INTO fiche_emprunt VALUES (101, 'Diallo',  '0701020304', 'EX-0004', '9782070409228', 'Les Misérables',                   DATE '2026-09-10', DATE '2026-09-30');
INSERT INTO fiche_emprunt VALUES (104, 'Traoré',  '0708091011', 'EX-0001', '9782070612758', 'Le Petit Prince',                  DATE '2026-09-20', NULL);
INSERT INTO fiche_emprunt VALUES (102, 'Kouassi', '0505060708', 'EX-0005', '9782253009689', 'Notre-Dame de Paris',              DATE '2026-09-21', NULL);
COMMIT;
SET FEEDBACK ON
```

Puis on la fait vivre :

```sql
-- 1. Modification : Awa Diallo (101) change de numéro ; on ne corrige qu'une de ses lignes.
UPDATE fiche_emprunt SET telephone = '0799999999'
 WHERE num_membre = 101 AND code_barre = 'EX-0001';
SELECT DISTINCT num_membre, telephone FROM fiche_emprunt WHERE num_membre = 101;

-- 2. Suppression : on efface le seul emprunt de Fatou Traoré (104)...
DELETE FROM fiche_emprunt WHERE num_membre = 104;
-- ... et la bibliothèque ne sait plus qu'elle a une membre de ce numéro.
SELECT COUNT(*) AS lignes_du_membre_104 FROM fiche_emprunt WHERE num_membre = 104;
```

```bash
sql sql/fiche-a-plat.sql sql/anomalies.sql
```

<p class="res">Résultat</p>

```text
Table created.

1 row updated.

NUM_MEMBRE TELEPHONE
---------- --------------
       101 0799999999
       101 0701020304

2 rows selected.

1 row deleted.

LIGNES_DU_MEMBRE_104
--------------------
                   0

1 row selected.
```

Deux anomalies, réelles : Awa a maintenant deux téléphones (**anomalie de modification**), et Fatou a disparu de la bibliothèque avec son seul emprunt (**anomalie de suppression**). La troisième : un livre qui n'a jamais été emprunté ne peut pas entrer dans la table (**anomalie d'insertion**) :

```sql
-- 3. Insertion : un nouveau livre, pas encore emprunté, ne peut pas entrer dans la table
-- (num_membre et date_emprunt font partie de la clé : ils ne peuvent pas être vides).
INSERT INTO fiche_emprunt (num_membre, nom_membre, code_barre, isbn, titre, date_emprunt)
VALUES (NULL, NULL, 'EX-0006', '9782253004226', 'Le Comte de Monte-Cristo', NULL);
```

<p class="res">Résultat</p>

```text
VALUES (NULL, NULL, 'EX-0006', '9782253004226', 'Le Comte de Monte-Cristo', NULL)
        *
ERROR at line 2:
ORA-01400: cannot insert NULL into ("MERISE"."FICHE_EMPRUNT"."NUM_MEMBRE")
```

## Les formes normales

| Forme | Exige | La fiche à plat |
|---|---|---|
| **1FN** | des valeurs atomiques (pas de liste dans une colonne), et une clé | oui |
| **2FN** | 1FN, et aucun attribut non clé ne dépend d'une **partie** de la clé | non : `nom_membre` dépend de `num_membre` seul |
| **3FN** | 2FN, et aucun attribut non clé ne dépend d'un autre attribut non clé (pas de dépendance **transitive**) | non : `titre` dépend de `isbn` |
| **FNBC** (Boyce-Codd) | toute source d'une dépendance est une clé | non |

L'outil fait le diagnostic :

```bash
merise forme modeles/fiche-emprunt.df
```

<p class="res">Résultat</p>

```text
clé(s) : {num_membre, code_barre, date_emprunt}
forme normale : 1FN
  - nom_membre, prenom_membre, telephone, date_inscription dépendent de num_membre, une partie seulement de la clé (num_membre, code_barre, date_emprunt)
  - isbn, etat, titre, annee, num_editeur, nom_editeur dépendent de code_barre, une partie seulement de la clé (num_membre, code_barre, date_emprunt)
  - titre, annee, num_editeur dépendent de isbn, qui n'est pas une clé (dépendance transitive)
  - nom_editeur dépend de num_editeur, qui n'est pas une clé (dépendance transitive)
```

## La couverture minimale

Avant de découper, on simplifie les dépendances : un seul attribut à droite, aucun attribut inutile à gauche (dépendances **élémentaires**), aucune dépendance qui se déduit des autres (dépendances **directes**). C'est la **couverture minimale** :

```bash
merise couverture modeles/fiche-emprunt.df
```

<p class="res">Résultat</p>

```text
couverture minimale (11 dépendances élémentaires, regroupées par source) :
  num_membre → nom_membre, prenom_membre, telephone, date_inscription
  code_barre → isbn, etat
  isbn → titre, annee, num_editeur
  num_editeur → nom_editeur
  num_membre, code_barre, date_emprunt → date_retour
écartée : isbn, code_barre → etat (se déduit des autres)
```

`isbn, code_barre → etat` était écrite trop large : `code_barre` seul suffit, et `code_barre → etat` est déjà là.

## Décomposer en 3FN

L'algorithme de **synthèse** fait une relation par source de la couverture minimale, et ajoute une relation pour la clé si aucune ne la contient. La décomposition obtenue est sans perte : la jointure des relations redonne exactement la table de départ, et chaque dépendance est gardée dans une relation.

```bash
merise decomposer modeles/fiche-emprunt.df
```

<p class="res">Résultat</p>

```text
5 relation(s) en 3FN :
  R1 ([num_membre], nom_membre, prenom_membre, telephone, date_inscription)
  R2 ([code_barre], isbn, etat)
  R3 ([isbn], titre, annee, num_editeur)
  R4 ([num_editeur], nom_editeur)
  R5 ([num_membre, code_barre, date_emprunt], date_retour)
```

Comparez avec le MLD du chapitre 4 : R1 est MEMBRE, R2 EXEMPLAIRE, R3 LIVRE, R4 EDITEUR. R5 est l'emprunt, avec la date dans la clé : la solution JOUR du chapitre 3. Un MCD bien construit donne directement des tables en 3FN ; la normalisation sert à **vérifier** le MCD, ou à corriger une base qui n'a pas été conçue.

## Plus haut que la 3FN : Boyce-Codd

Les ateliers du samedi : une salle, à un créneau, accueille un animateur ; chaque animateur travaille toujours dans la même salle.

```text
# Les ateliers du samedi : une salle, à un créneau, accueille un atelier, animé par un animateur.
# Chaque animateur travaille toujours dans la même salle.
salle, creneau -> animateur
animateur -> salle
```

```bash
merise forme modeles/ateliers.df
merise decomposer modeles/ateliers.df
```

<p class="res">Résultat</p>

```text
clé(s) : {salle, creneau}  {creneau, animateur}
forme normale : 3FN
  - animateur → salle : animateur n'est pas une clé
1 relation(s) en 3FN :
  R1 ([salle, creneau], animateur)
```

La table est en 3FN, car `salle` fait partie d'une clé, mais pas en FNBC : `animateur → salle` a une source qui n'est pas une clé, et la salle d'un animateur est répétée à chacun de ses créneaux. La synthèse garde une seule relation : la découper en (animateur, salle) et (animateur, créneau) perdrait la dépendance `salle, creneau → animateur`, que plus aucune table ne pourrait vérifier. C'est le cas, rare, où il faut choisir entre FNBC et conservation des dépendances ; on reste en 3FN.

## La première forme normale, en pratique

Une colonne qui contient une liste viole la 1FN. Oracle l'accepte, mais chaque question devient une recherche de texte :

```sql
-- Une colonne qui contient une liste : la table n'est pas en première forme normale.
CREATE TABLE livre_a_plat (
    isbn     VARCHAR2(13) CONSTRAINT pk_livre_a_plat PRIMARY KEY,
    titre    VARCHAR2(80) NOT NULL,
    auteurs  VARCHAR2(200)
);
SET FEEDBACK OFF
INSERT INTO livre_a_plat VALUES ('9782253008095', 'Les Trois Mousquetaires', 'Alexandre Dumas');
INSERT INTO livre_a_plat VALUES ('9782253012078', 'La Dame aux camélias',    'Alexandre Dumas fils');
INSERT INTO livre_a_plat VALUES ('9791090000017', 'Guide du lecteur',        'Awa Diallo, Koffi Kouassi');
COMMIT;
SET FEEDBACK ON
-- Les livres d'Alexandre Dumas (le père) ?
SELECT titre, auteurs FROM livre_a_plat WHERE auteurs LIKE '%Alexandre Dumas%';
-- Combien d'auteurs pour chaque livre ? Il faudrait compter les virgules...
SELECT titre, REGEXP_COUNT(auteurs, ',') + 1 AS nb_auteurs FROM livre_a_plat;
```

<p class="res">Résultat</p>

```text
Table created.

TITRE                            AUTEURS
-------------------------------- ------------------------------
Les Trois Mousquetaires          Alexandre Dumas
La Dame aux camélias             Alexandre Dumas fils

2 rows selected.

TITRE                            NB_AUTEURS
-------------------------------- ----------
Les Trois Mousquetaires                   1
La Dame aux camélias                      1
Guide du lecteur                          2

3 rows selected.
```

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

```bash
merise sql modeles/bibliotheque-v1.mcd > sql/schema-v1.sql
sql sql/effacer.sql sql/schema-v1.sql
```

<p class="res">Résultat</p>

```text
Table created.

Table created.

Table created.

Table created.

Table created.

Table created.

Table created.
```

```sql
-- Version 1 du MCD : EMPRUNTER est une association (0,n – 0,n), sa clé est (num_membre, code_barre).
SET FEEDBACK OFF
INSERT INTO editeur VALUES (1, 'Gallimard');
INSERT INTO livre VALUES ('9782070612758', 'Le Petit Prince', 1943, 1);
INSERT INTO exemplaire VALUES ('EX-0001', 'bon', '9782070612758');
INSERT INTO membre VALUES (101, 'Diallo', 'Awa', NULL, DATE '2025-01-15');
SET FEEDBACK ON
-- Awa emprunte Le Petit Prince en septembre...
INSERT INTO emprunter VALUES (101, 'EX-0001', DATE '2026-09-02', DATE '2026-09-18');
-- ... et veut le relire en décembre.
INSERT INTO emprunter VALUES (101, 'EX-0001', DATE '2026-12-01', NULL);
```

<p class="res">Résultat</p>

```text
1 row created.

INSERT INTO emprunter VALUES (101, 'EX-0001', DATE '2026-12-01', NULL)
*
ERROR at line 1:
ORA-00001: unique constraint (MERISE.PK_EMPRUNTER) violated
```

`ORA-00001` : la clé primaire (membre, exemplaire) refuse le second emprunt. Le défaut du MCD est devenu une erreur à l'exécution, des mois après la conception : c'est pour cela qu'on relit un MCD avec des exemples.

## La version 2

`effacer.sql` supprime les tables, séquences et procédures ; puis l'outil écrit le script de la version 2, et Oracle l'exécute :

```bash
merise sql modeles/bibliotheque.mcd > sql/schema.sql
sql sql/effacer.sql sql/schema.sql
```

Sept tables sont créées. L'outil les range dans l'ordre où Oracle peut les créer (une table après celles qu'elle désigne) et nomme les contraintes : `pk_` pour une clé primaire, `fk_` pour une clé étrangère. La table EMPRUNT :

```sql
CREATE TABLE emprunt (
    num_emprunt   NUMBER(8) NOT NULL,
    date_emprunt  DATE NOT NULL,
    date_retour   DATE,
    num_membre    NUMBER(6) NOT NULL,
    code_barre    VARCHAR2(10) NOT NULL,
    CONSTRAINT pk_emprunt PRIMARY KEY (num_emprunt),
    CONSTRAINT fk_emprunt_num_membre FOREIGN KEY (num_membre) REFERENCES membre (num_membre),
    CONSTRAINT fk_emprunt_code_barre FOREIGN KEY (code_barre) REFERENCES exemplaire (code_barre)
);
```

Les données de ce livre (inventées) :

```sql
-- Moussa (103), un enfant, a pour responsable Awa (101)
INSERT INTO membre VALUES (101, 'Diallo',  'Awa',    '0701020304', DATE '2025-01-15', NULL);
INSERT INTO membre VALUES (102, 'Kouassi', 'Koffi',  '0505060708', DATE '2025-03-02', NULL);
INSERT INTO membre VALUES (103, 'Diallo',  'Moussa', NULL,         DATE '2025-09-10', 101);
INSERT INTO membre VALUES (104, 'Traoré',  'Fatou',  '0708091011', DATE '2026-02-20', NULL);

INSERT INTO emprunt VALUES (1, DATE '2026-09-02', DATE '2026-09-18', 101, 'EX-0001');
INSERT INTO emprunt VALUES (2, DATE '2026-09-02', DATE '2026-09-25', 102, 'EX-0002');
INSERT INTO emprunt VALUES (3, DATE '2026-09-05', NULL,              103, 'EX-0003');
INSERT INTO emprunt VALUES (4, DATE '2026-09-20', NULL,              104, 'EX-0001');
INSERT INTO emprunt VALUES (5, DATE '2026-09-21', NULL,              102, 'EX-0005');
INSERT INTO emprunt VALUES (6, DATE '2026-12-01', NULL,              101, 'EX-0002');
```

<p class="res">Résultat</p>

```text
    LIVRES EXEMPLAIRES    MEMBRES   EMPRUNTS
---------- ----------- ---------- ----------
         5           6          4          6

1 row selected.
```

## Les contraintes au travail

```sql
-- Trois lignes qui contredisent le modèle : la base les refuse.
-- Un exemplaire d'un livre qui n'existe pas
INSERT INTO exemplaire VALUES ('EX-0099', 'bon', '9780000000000');
-- Un livre sans titre
INSERT INTO livre (isbn, annee, num_editeur) VALUES ('9782253004226', 1844, 2);
-- Un second membre numéro 101
INSERT INTO membre VALUES (101, 'Koné', 'Ali', NULL, DATE '2026-11-01', NULL);
```

<p class="res">Résultat</p>

```text
INSERT INTO exemplaire VALUES ('EX-0099', 'bon', '9780000000000')
*
ERROR at line 1:
ORA-02291: integrity constraint (MERISE.FK_EXEMPLAIRE_ISBN) violated - parent key not found

INSERT INTO livre (isbn, annee, num_editeur) VALUES ('9782253004226', 1844, 2)
*
ERROR at line 1:
ORA-01400: cannot insert NULL into ("MERISE"."LIVRE"."TITRE")

INSERT INTO membre VALUES (101, 'Koné', 'Ali', NULL, DATE '2026-11-01', NULL)
*
ERROR at line 1:
ORA-00001: unique constraint (MERISE.PK_MEMBRE) violated
```

Chaque refus vient du modèle : une clé étrangère (un exemplaire désigne un livre qui existe), un `NOT NULL` (une propriété obligatoire), une clé primaire (un identifiant est unique).

## Ce que le MCD ne dit pas

Le MCD ne connaît ni les valeurs permises, ni l'ordre des dates, ni la façon de numéroter les emprunts. On les ajoute au modèle physique, à la main :

```sql
-- Ce que le MCD ne dit pas : ajouté à la main au modèle physique.
-- 1. Les valeurs permises
ALTER TABLE exemplaire ADD CONSTRAINT ck_exemplaire_etat
    CHECK (etat IN ('neuf', 'bon', 'abîmé', 'perdu'));
ALTER TABLE emprunt ADD CONSTRAINT ck_emprunt_dates
    CHECK (date_retour IS NULL OR date_retour >= date_emprunt);
-- 2. Les numéros d'emprunt, attribués par la base
CREATE SEQUENCE seq_emprunt START WITH 1000;
-- 3. Des index sur les clés étrangères les plus consultées
CREATE INDEX ix_emprunt_membre ON emprunt (num_membre);
CREATE INDEX ix_emprunt_exemplaire ON emprunt (code_barre);
```

```bash
sql sql/complements.sql
```

```sql
-- Un état qui n'est pas dans la liste, puis un retour avant l'emprunt
INSERT INTO exemplaire VALUES ('EX-0008', 'cassé', '9782070612758');
UPDATE emprunt SET date_retour = DATE '2026-08-01' WHERE num_emprunt = 3;
```

<p class="res">Résultat</p>

```text
INSERT INTO exemplaire VALUES ('EX-0008', 'cassé', '9782070612758')
*
ERROR at line 1:
ORA-02290: check constraint (MERISE.CK_EXEMPLAIRE_ETAT) violated

UPDATE emprunt SET date_retour = DATE '2026-08-01' WHERE num_emprunt = 3
*
ERROR at line 1:
ORA-02290: check constraint (MERISE.CK_EMPRUNT_DATES) violated
```

## Le modèle répond-il aux questions ?

Un modèle se valide par les questions qu'on lui pose :

```sql
-- Le modèle répond-il aux questions de la bibliothèque ?
-- 1. Les emprunts en cours : qui, quel livre, depuis quand
SELECT m.prenom_membre || ' ' || m.nom_membre AS membre, l.titre, e.date_emprunt
  FROM emprunt e
  JOIN membre m     ON m.num_membre = e.num_membre
  JOIN exemplaire x ON x.code_barre = e.code_barre
  JOIN livre l      ON l.isbn = x.isbn
 WHERE e.date_retour IS NULL
 ORDER BY e.date_emprunt;

-- 2. Les enfants et leur responsable (l'association réflexive)
SELECT e.prenom_membre AS enfant, r.prenom_membre || ' ' || r.nom_membre AS responsable
  FROM membre e JOIN membre r ON r.num_membre = e.num_membre_responsable;

-- 3. Les livres sans aucun exemplaire : le MCD dit « 1,n », la base l'a pourtant accepté
SELECT l.isbn, l.titre FROM livre l
 WHERE NOT EXISTS (SELECT 1 FROM exemplaire x WHERE x.isbn = l.isbn);
```

<p class="res">Résultat</p>

```text
MEMBRE           TITRE                            DATE_EMPRU
---------------- -------------------------------- ----------
Moussa Diallo    Vingt mille lieues sous les mers 2026-09-05
Fatou Traoré     Le Petit Prince                  2026-09-20
Koffi Kouassi    Notre-Dame de Paris              2026-09-21
Awa Diallo       Les Misérables                   2026-12-01

4 rows selected.

ENFANT   RESPONSABLE
-------- ------------
Moussa   Awa Diallo

1 row selected.

ISBN          TITRE
------------- --------------------------------
9782070409228 Les Misérables

1 row selected.
```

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

<figure class="uml"><svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" version="1.1" data-diagram-type="DESCRIPTION" width="827px" viewBox="0 0 827 214" zoomAndPan="magnify" contentStyleType="text/css"><?plantuml 1.2026.10?><defs/><g font-family="sans-serif" lengthAdjust="spacing"><!--cluster Bibliothèque (le domaine étudié)--><g class="cluster" data-qualified-name="Biblioth.que .le domaine .tudi.." id="ent0002" data-source-line="17"><rect x="250.5" y="35" width="332.5" height="128" fill="#FFF" style="stroke:#1F3A5F;stroke-width:1;stroke-dasharray:7,7;" rx="2.5" ry="2.5"/><text x="331.801" y="47.318" fill="#000" font-size="11" textLength="169.898" font-weight="700" font-family="Arial">Bibliothèque (le domaine étudié)</text></g><!--entity M--><g class="entity" data-qualified-name="M" id="ent0001" data-source-line="16"><ellipse cx="37.526" cy="89.944" rx="31.526" ry="11.944" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="17.355" y="92.769" fill="#000" font-size="11" textLength="40.342" font-family="Arial">Membre</text></g><!--entity F--><g class="entity" data-qualified-name="F" id="ent0005" data-source-line="21"><ellipse cx="767.067" cy="126.944" rx="44.067" ry="11.944" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="738.028" y="129.769" fill="#000" font-size="11" textLength="58.078" font-family="Arial">Fournisseur</text></g><!--entity A--><g class="entity" data-qualified-name="Biblioth.que .le domaine .tudi...A" id="ent0003" data-source-line="18"><ellipse cx="294.574" cy="89.944" rx="28.074" ry="11.944" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="276.844" y="92.769" fill="#000" font-size="11" textLength="35.46" font-family="Arial">Accueil</text></g><!--entity G--><g class="entity" data-qualified-name="Biblioth.que .le domaine .tudi...G" id="ent0004" data-source-line="19"><ellipse cx="532.825" cy="127.235" rx="33.825" ry="20.235" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="513.87" y="122.792" fill="#000" font-size="11" textLength="37.909" font-family="Arial">Gestion</text><text x="510.202" y="135.441" fill="#000" font-size="11" textLength="45.246" font-family="Arial">des prêts</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0003" id="lnk6" data-link-type="dependency"><polygon points="284.148,77.788,281.489,68.305,280.96,73.937,275.328,73.407,284.148,77.788" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M44.786,77.881 C52.601,64.29 67.346,42.978 87,34 C144.405,7.776 169.879,11.916 229,34 C252.339,42.718 269.634,60.26 280.96,73.937" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="103.5" y="12.318" fill="#000" font-size="11" textLength="109.726" font-family="Arial">1. demande d'emprunt</text></g><g class="link" data-entity-1="ent0003" data-entity-2="ent0004" id="lnk7" data-link-type="dependency"><polygon points="498.987,132.37,489.549,129.553,494.028,133.009,490.572,137.487,498.987,132.37" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M310.597,102.067 C323.036,111.19 341.568,122.974 360,128 C406.96,140.805 458.891,137.537 494.028,133.009" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="362" y="124.318" fill="#000" font-size="11" textLength="117.391" font-family="Arial">2. emprunt à enregistrer</text></g><g class="link" data-entity-1="ent0004" data-entity-2="ent0003" id="lnk8" data-link-type="dependency"><polygon points="322.762,91.793,331.439,96.453,327.748,92.166,332.036,88.475,322.762,91.793" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M498.734,116.344 C492.867,114.716 486.787,113.185 481,112 C425.401,100.611 364.118,94.885 327.748,92.166" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="376.5" y="92.318" fill="#000" font-size="11" textLength="88.048" font-family="Arial">3. accord ou refus</text></g><g class="link" data-entity-1="ent0003" data-entity-2="ent0001" id="lnk9" data-link-type="dependency"><polygon points="49.491,102.197,53.017,111.393,53.023,105.736,58.68,105.742,49.491,102.197" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M278.403,102.067 C265.964,111.19 247.432,122.974 229,128 C168.112,144.603 146.659,148.588 87,128 C72.237,122.905 62.07,114.801 53.023,105.736" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="89" y="124.318" fill="#000" font-size="11" textLength="138.784" font-family="Arial">4. livre prêté ou refus motivé</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0003" id="lnk10" data-link-type="dependency"><polygon points="266.189,81.135,258.636,74.815,261.382,79.76,256.436,82.506,266.189,81.135" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M67.834,77.948 C74.06,75.894 80.667,74.078 87,73 C149.217,62.412 166.412,64.89 229,73 C241.403,74.607 250.013,76.509 261.382,79.76" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="126.5" y="62.318" fill="#000" font-size="11" textLength="63.588" font-family="Arial">5. livre rendu</text></g><g class="link" data-entity-1="ent0004" data-entity-2="ent0001" id="lnk11" data-link-type="dependency"><polygon points="45.127,102.389,46.281,112.17,47.679,106.689,53.16,108.087,45.127,102.389" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M498.82,137.99 C422.194,161.381 228.648,208.947 87,145 C67.739,136.304 55.616,120.059 47.679,106.689" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="249" y="167.318" fill="#000" font-size="11" textLength="91.11" font-family="Arial">6. lettre de relance</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0003" id="lnk12" data-link-type="dependency"><polygon points="266.206,91.551,257.015,88.009,261.212,91.803,257.419,95.999,266.206,91.551" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M69.016,92.176 C74.977,92.519 81.182,92.82 87,93 C150.081,94.949 165.906,94.467 229,93 C241.216,92.716 249.728,92.382 261.212,91.803" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="95.5" y="89.318" fill="#000" font-size="11" textLength="125.979" font-family="Arial">7. paiement de la pénalité</text></g><g class="link" data-entity-1="ent0004" data-entity-2="ent0005" id="lnk13" data-link-type="dependency"><polygon points="731.545,139.034,721.789,137.686,726.741,140.42,724.006,145.372,731.545,139.034" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M567.049,139.309 C574.799,141.669 583.103,143.783 591,145 C641.075,152.719 654.854,152.244 705,145 C713.743,143.737 718.174,142.891 726.741,140.42" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="593" y="141.318" fill="#000" font-size="11" textLength="110.661" font-family="Arial">8. commande de livres</text></g><g class="link" data-entity-1="ent0005" data-entity-2="ent0004" id="lnk14" data-link-type="dependency"><polygon points="567.24,127,576.24,131,572.24,127,576.24,123,567.24,127" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M722.951,127 C677.922,127 613.211,127 572.24,127" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="622" y="123.318" fill="#000" font-size="11" textLength="52.578" font-family="Arial">9. livraison</text></g><?plantuml-src TPBBSjD044Nt-eh6B48MKPKnuRMWIe78AxF9barxfYrtPHxAF1m2nR-mnFo6VYmjMJPA5T5ESxlFlTFJBzg0ZKKm-E1pWcWfeSFY3BumDW6j9T0KOMFoT_W8TvcXswijkeRanpFWZfGqmvhNXdtQTd_kCi4hwOdikZrqltlL8hlp8jwoQr6W4BUe_Jsx1ZPe8aqKJHlC9jNUfQyevbLWDF_NR_W7mNm-4QiG_FrdRto0b_DwKLtM4p57KXW9VXO0LwXkc-2pqsFrzNMzgAjUyK5JUChuDQ44KZAWnZp3gOVl6Sxnz2OzIB_6k2KjS4ER1Cb3u6QRG7DlmTuLny2p5Tbre1bWX5NnBy3iwkdCUwRl9qtoHYbhxlRdio7cYLGfbOdDWAgcmf9Yx_dDzO_TXkvlYaFHKlATYcgVW-COAOT1h8iLN5nyWaesOrxAqrYKVj1dPDkGNIggGLwA_Bg4yR3V27A16eufK2YM9yIY15HA9WG-ovmtEOw0bOXlIZ2y2tG89ujrh07h4--w_IJBvR4saDDvTEWXRqMW9BQILKI3Jj6axrq9BJ9PafHI87lRTdk7XiLlfDHIzhu4vUruLpfOnQ8-tVN3mHuvUlS8?></g></svg><figcaption>Le diagramme des flux de la bibliothèque (dessiné à la main)</figcaption></figure>

Le **modèle de contexte** est la même figure, avec la bibliothèque réduite à un seul ovale : il ne montre que les échanges avec l'extérieur.

## Le MCT de l'emprunt

Le **MCT** ne dit ni qui, ni où, ni quand : seulement ce qui doit se passer.

<figure class="uml"><svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" version="1.1" data-diagram-type="DESCRIPTION" width="318px" viewBox="0 0 318 336" zoomAndPan="magnify" contentStyleType="text/css"><?plantuml 1.2026.10?><defs/><g font-family="sans-serif" lengthAdjust="spacing"><!--entity A--><g class="entity" data-qualified-name="A" id="ent0001" data-source-line="14"><ellipse cx="82.265" cy="38.726" rx="70.265" ry="26.726" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="79.207" y="24.173" fill="#000" font-size="11" font-weight="700" font-family="Arial">a</text><text x="32.604" y="36.822" fill="#000" font-size="11" textLength="99.322" font-family="Arial">Demande d'emprunt</text><text x="28.474" y="49.471" fill="#000" font-size="11" textLength="107.583" font-family="Arial">(membre, exemplaire)</text></g><!--entity B--><g class="entity" data-qualified-name="B" id="ent0002" data-source-line="15"><ellipse cx="228.583" cy="38.531" rx="57.583" ry="23.531" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="225.223" y="27.188" fill="#000" font-size="11" font-weight="700" font-family="Arial">b</text><text x="178.14" y="39.837" fill="#000" font-size="11" textLength="100.885" font-family="Arial">Exemplaire présenté</text><text x="199.847" y="52.486" fill="#000" font-size="11" textLength="57.471" font-family="Arial">au comptoir</text></g><!--entity O--><g class="entity" data-qualified-name="O" id="ent0003" data-source-line="16"><rect x="8.5" y="102" width="293.92" height="124.542" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="18.5" y="122.318" fill="#000" font-size="11" textLength="84.38" font-family="Arial">Synchronisation :</text><text x="105.936" y="122.318" fill="#000" font-size="11" textLength="33.005" font-weight="700" font-family="Arial">a ET b</text><line x1="9.5" y1="124.649" x2="301.42" y2="124.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="18.5" y="138.967" fill="#000" font-size="11" textLength="146.233" font-weight="700" font-family="Arial">ENREGISTRER L'EMPRUNT</text><text x="18.5" y="151.616" fill="#000" font-size="11" textLength="168.373" font-family="Arial">- vérifier le membre et l'exemplaire</text><text x="18.5" y="164.265" fill="#000" font-size="11" textLength="209.688" font-family="Arial">- vérifier les emprunts en cours du membre</text><text x="18.5" y="176.914" fill="#000" font-size="11" textLength="186.13" font-family="Arial">- vérifier que l'exemplaire est en rayon</text><text x="18.5" y="189.563" fill="#000" font-size="11" textLength="190.711" font-family="Arial">- créer l'emprunt ; retour prévu à J + 21</text><line x1="9.5" y1="195.894" x2="301.42" y2="195.894" style="stroke:#1F3A5F;stroke-width:1;"/><text x="18.5" y="210.211" fill="#000" font-size="11" textLength="40.971" font-weight="700" font-family="Arial">accepté</text><text x="62.527" y="210.211" fill="#000" font-size="11" textLength="143.075" font-family="Arial">: toutes les règles respectées</text><text x="223.939" y="210.211" fill="#000" font-size="11" textLength="33.016" font-weight="700" font-family="Arial">refusé</text><text x="260.011" y="210.211" fill="#000" font-size="11" textLength="32.409" font-family="Arial">: sinon</text></g><!--entity R1--><g class="entity" data-qualified-name="R1" id="ent0004" data-source-line="17"><ellipse cx="83.623" cy="299.439" rx="77.623" ry="20.439" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="35.324" y="295.294" fill="#000" font-size="11" textLength="96.599" font-family="Arial">Emprunt enregistré,</text><text x="29.496" y="307.943" fill="#000" font-size="11" textLength="108.254" font-family="Arial">date de retour donnée</text></g><!--entity R2--><g class="entity" data-qualified-name="R2" id="ent0005" data-source-line="18"><ellipse cx="227.556" cy="299.511" rx="48.056" ry="12.011" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="195.461" y="302.336" fill="#000" font-size="11" textLength="64.19" font-family="Arial">Refus motivé</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0003" id="lnk6" data-link-type="dependency"><polygon points="119.163,101.777,118.044,91.992,116.626,97.468,111.15,96.05,119.163,101.777" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M97.626,65.193 C103.932,75.905 109.015,84.54 116.626,97.468" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0003" id="lnk7" data-link-type="dependency"><polygon points="191.791,101.855,199.804,96.128,194.328,97.546,192.91,92.07,191.791,101.855" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M215.111,62.244 C208.484,73.5 202.667,83.381 194.328,97.546" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0003" data-entity-2="ent0004" id="lnk8" data-link-type="dependency"><polygon points="94.214,278.71,102.016,272.699,96.594,274.313,94.981,268.891,94.214,278.71" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M122.029,227.328 C111.967,245.915 104.021,260.594 96.594,274.313" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="113.5" y="257.318" fill="#000" font-size="11" textLength="38.527" font-family="Arial">accepté</text></g><g class="link" data-entity-1="ent0003" data-entity-2="ent0005" id="lnk9" data-link-type="dependency"><polygon points="221.346,287.132,220.579,277.313,218.965,282.735,213.544,281.121,221.346,287.132" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M188.971,227.328 C201.31,250.121 211.667,269.252 218.965,282.735" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="208.5" y="257.318" fill="#000" font-size="11" textLength="30.572" font-family="Arial">refusé</text></g><?plantuml-src TLDDRzD04BtdLmpXa5OaGcx51Qf8Jh4HYAR82RTS9lR4NTMUDRlhbeBuBnpnx_0VOzPnlX3TorepRvxVl9bzKHdCIuG2dtJjm9Raa74mWflh9MG4nOZAojJiu2mZQnMt3RI_1GubAZw7jz0s3st3L18xEmRxnEcTqQmiEgLv3Bfg6zD_cxQnTU7GsO6zLroXmHBi7MRwKN4E6omi7MKosg30OyrkZYL1Q1GM_yylr0-283XAXiRensjTQ0ClW_WoV1CV9MjBALg2dmE06QRtkT4rPpqwYkBBEFGPRJ8ofno_ZbWCfM9MNZp34tVdMPwTXk7LUefNhzVJ5R-d4bbCptQch_Yif79jQ0pqNM85AaFdGq0BuGd1UaiGxK5GURDb9cspOgmXrMNbj39TxMnma3vSd4vC9ke5GRI4ddGYPyKIZEP9zE7ZOfb42NmUHJTVag_pPOy1MGAZDeeC2EbMD93p-xFNz2_CGj-cVB0eh8s5hEwBJy7VQZgX0hBE5nbPM_RGLDhrfFjrVIVZSKBP6V5G-wNz1A_W8ZXg2DEKAd78zo1z2zo9A2_Cj7_oxYPRYLN2RQ4xKcLeKzjzaJm9pPshjuU9HBq8OaEviauaZ5USeIF_fdfXcMPvJTJL9i6XEF7yK6gdfFzjzc8GmcGobL_C-lkskvD05EowsCKk9DPh_0i0?></g></svg><figcaption>Le MCT de l'emprunt (dessiné à la main)</figcaption></figure>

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

```sql
CREATE OR REPLACE PROCEDURE emprunter(p_membre IN NUMBER, p_exemplaire IN VARCHAR2, p_date IN DATE) AS
    v_nombre  NUMBER;
    v_numero  NUMBER;
BEGIN
    SELECT COUNT(*) INTO v_nombre FROM membre WHERE num_membre = p_membre;
    IF v_nombre = 0 THEN
        DBMS_OUTPUT.PUT_LINE('refusé : le membre ' || p_membre || ' n''existe pas');
        RETURN;
    END IF;
    SELECT COUNT(*) INTO v_nombre FROM exemplaire WHERE code_barre = p_exemplaire;
    IF v_nombre = 0 THEN
        DBMS_OUTPUT.PUT_LINE('refusé : l''exemplaire ' || p_exemplaire || ' n''existe pas');
        RETURN;
    END IF;
    SELECT COUNT(*) INTO v_nombre FROM emprunt WHERE num_membre = p_membre AND date_retour IS NULL;
    IF v_nombre >= 3 THEN
        DBMS_OUTPUT.PUT_LINE('refusé : le membre ' || p_membre || ' a déjà 3 emprunts en cours');
        RETURN;
    END IF;
    SELECT COUNT(*) INTO v_nombre FROM emprunt WHERE code_barre = p_exemplaire AND date_retour IS NULL;
    IF v_nombre > 0 THEN
        DBMS_OUTPUT.PUT_LINE('refusé : l''exemplaire ' || p_exemplaire || ' est déjà emprunté');
        RETURN;
    END IF;
    INSERT INTO emprunt (num_emprunt, date_emprunt, date_retour, num_membre, code_barre)
    VALUES (seq_emprunt.NEXTVAL, p_date, NULL, p_membre, p_exemplaire)
    RETURNING num_emprunt INTO v_numero;
    COMMIT;
    DBMS_OUTPUT.PUT_LINE('accepté : emprunt ' || v_numero || ', retour prévu le '
                         || TO_CHAR(p_date + 21, 'YYYY-MM-DD'));
END;
/
```

```bash
sql sql/procedures.sql
```

`rendre` termine l'emprunt en cours de l'exemplaire et compte les jours de retard. Une matinée au comptoir :

```sql
-- Une matinée au comptoir, le 5 décembre 2026
SET FEEDBACK OFF
EXEC emprunter(104, 'EX-0006', DATE '2026-12-05')
EXEC emprunter(101, 'EX-0006', DATE '2026-12-05')
EXEC emprunter(104, 'EX-0007', DATE '2026-12-05')
EXEC emprunter(104, 'EX-0099', DATE '2026-12-05')
EXEC emprunter(104, 'EX-0005', DATE '2026-12-05')
EXEC rendre('EX-0001', DATE '2026-12-05')
EXEC rendre('EX-0001', DATE '2026-12-05')
EXEC emprunter(104, 'EX-0001', DATE '2026-12-05')
```

<p class="res">Résultat</p>

```text
accepté : emprunt 1000, retour prévu le 2026-12-26
refusé : l'exemplaire EX-0006 est déjà emprunté
accepté : emprunt 1001, retour prévu le 2026-12-26
refusé : l'exemplaire EX-0099 n'existe pas
refusé : le membre 104 a déjà 3 emprunts en cours
rendu : emprunt 4, avec 55 jours de retard
refusé : l'exemplaire EX-0001 n'est pas emprunté
accepté : emprunt 1002, retour prévu le 2026-12-26
```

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

```text
association RESERVER
  - MEMBRE 0,n
  - LIVRE  0,n
  date_reservation  DATE
association SANCTIONNER
  - PENALITE 1,1
  - EMPRUNT  0,1
```

```bash
merise verifier modeles/bibliotheque-complete.mcd
merise mld modeles/bibliotheque-complete.mcd | grep -E "RESERVER|SANCTIONNER"
merise dessin modeles/bibliotheque-complete.mcd > diagrammes/mcd-complet.puml
```

<p class="res">Résultat</p>

```text
7 entité(s), 8 association(s) : aucun problème
règle 4 : l'association RESERVER (0,n – 0,n) devient la table RESERVER, de clé primaire num_membre, isbn
règle 3 : SANCTIONNER (PENALITE 1,1) disparaît ; la table PENALITE reçoit la clé étrangère num_emprunt, obligatoire et unique
RESERVER ([#num_membre, #isbn], date_reservation)
```

<figure class="uml"><svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" version="1.1" data-diagram-type="DESCRIPTION" width="352px" viewBox="0 0 352 703" zoomAndPan="magnify" contentStyleType="text/css"><?plantuml 1.2026.10?><defs/><g font-family="sans-serif" lengthAdjust="spacing"><!--entity MEMBRE--><g class="entity" data-qualified-name="MEMBRE" id="ent0001" data-source-line="14"><rect x="6" y="13" width="103.757" height="103.894" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="16" y="33.318" fill="#000" font-size="11" textLength="48.888" font-weight="700" font-family="Arial">MEMBRE</text><line x1="7" y1="35.649" x2="108.757" y2="35.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="16" y="49.967" fill="#000" font-size="11" textLength="67.858" text-decoration="underline" font-family="Arial">num_membre</text><text x="16" y="62.616" fill="#000" font-size="11" textLength="67.858" font-family="Arial">nom_membre</text><text x="16" y="75.265" fill="#000" font-size="11" textLength="83.757" font-family="Arial">prenom_membre</text><text x="16" y="87.914" fill="#000" font-size="11" textLength="48.324" font-family="Arial">telephone</text><text x="16" y="100.563" fill="#000" font-size="11" textLength="77.048" font-family="Arial">date_inscription</text></g><!--entity LIVRE--><g class="entity" data-qualified-name="LIVRE" id="ent0002" data-source-line="15"><rect x="32" y="426.5" width="52.393" height="78.596" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="42" y="446.818" fill="#000" font-size="11" textLength="32.393" font-weight="700" font-family="Arial">LIVRE</text><line x1="33" y1="449.149" x2="83.393" y2="449.149" style="stroke:#1F3A5F;stroke-width:1;"/><text x="42" y="463.467" fill="#000" font-size="11" textLength="20.179" text-decoration="underline" font-family="Arial">isbn</text><text x="42" y="476.116" fill="#000" font-size="11" textLength="18.337" font-family="Arial">titre</text><text x="42" y="488.765" fill="#000" font-size="11" textLength="30.588" font-family="Arial">annee</text></g><!--entity EXEMPLAIRE--><g class="entity" data-qualified-name="EXEMPLAIRE" id="ent0003" data-source-line="16"><rect x="12" y="342" width="91.511" height="65.947" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="22" y="362.318" fill="#000" font-size="11" textLength="71.511" font-weight="700" font-family="Arial">EXEMPLAIRE</text><line x1="13" y1="364.649" x2="102.511" y2="364.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="22" y="378.967" fill="#000" font-size="11" textLength="55.65" text-decoration="underline" font-family="Arial">code_barre</text><text x="22" y="391.616" fill="#000" font-size="11" textLength="18.348" font-family="Arial">etat</text></g><!--entity AUTEUR--><g class="entity" data-qualified-name="AUTEUR" id="ent0004" data-source-line="17"><rect x="10.5" y="608.5" width="94.604" height="78.596" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="20.5" y="628.818" fill="#000" font-size="11" textLength="45.832" font-weight="700" font-family="Arial">AUTEUR</text><line x1="11.5" y1="631.149" x2="104.104" y2="631.149" style="stroke:#1F3A5F;stroke-width:1;"/><text x="20.5" y="645.467" fill="#000" font-size="11" textLength="58.706" text-decoration="underline" font-family="Arial">num_auteur</text><text x="20.5" y="658.116" fill="#000" font-size="11" textLength="58.706" font-family="Arial">nom_auteur</text><text x="20.5" y="670.765" fill="#000" font-size="11" textLength="74.604" font-family="Arial">prenom_auteur</text></g><!--entity EDITEUR--><g class="entity" data-qualified-name="EDITEUR" id="ent0005" data-source-line="18"><rect x="17.5" y="524" width="81.15" height="65.947" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="27.5" y="544.318" fill="#000" font-size="11" textLength="48.281" font-weight="700" font-family="Arial">EDITEUR</text><line x1="18.5" y1="546.649" x2="97.65" y2="546.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="27.5" y="560.967" fill="#000" font-size="11" textLength="61.15" text-decoration="underline" font-family="Arial">num_editeur</text><text x="27.5" y="573.616" fill="#000" font-size="11" textLength="61.15" font-family="Arial">nom_editeur</text></g><!--entity EMPRUNT--><g class="entity" data-qualified-name="EMPRUNT" id="ent0006" data-source-line="19"><rect x="14" y="135.5" width="87.88" height="78.596" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="24" y="155.818" fill="#000" font-size="11" textLength="54.388" font-weight="700" font-family="Arial">EMPRUNT</text><line x1="15" y1="158.149" x2="100.88" y2="158.149" style="stroke:#1F3A5F;stroke-width:1;"/><text x="24" y="172.467" fill="#000" font-size="11" textLength="67.869" text-decoration="underline" font-family="Arial">num_emprunt</text><text x="24" y="185.116" fill="#000" font-size="11" textLength="67.88" font-family="Arial">date_emprunt</text><text x="24" y="197.765" fill="#000" font-size="11" textLength="56.262" font-family="Arial">date_retour</text></g><!--entity PENALITE--><g class="entity" data-qualified-name="PENALITE" id="ent0007" data-source-line="20"><rect x="11.5" y="232.5" width="92.778" height="78.596" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="21.5" y="252.818" fill="#000" font-size="11" textLength="54.393" font-weight="700" font-family="Arial">PENALITE</text><line x1="12.5" y1="255.149" x2="103.278" y2="255.149" style="stroke:#1F3A5F;stroke-width:1;"/><text x="21.5" y="269.467" fill="#000" font-size="11" textLength="66.048" text-decoration="underline" font-family="Arial">num_penalite</text><text x="21.5" y="282.116" fill="#000" font-size="11" textLength="39.746" font-family="Arial">montant</text><text x="21.5" y="294.765" fill="#000" font-size="11" textLength="72.778" font-family="Arial">date_paiement</text></g><!--entity CORRESPONDRE--><g class="entity" data-qualified-name="CORRESPONDRE" id="ent0008" data-source-line="21"><ellipse cx="276.699" cy="442.84" rx="59.699" ry="14.34" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="229.637" y="445.664" fill="#000" font-size="11" textLength="94.123" font-weight="700" font-family="Arial">CORRESPONDRE</text></g><!--entity ECRIRE--><g class="entity" data-qualified-name="ECRIRE" id="ent0009" data-source-line="22"><ellipse cx="276.388" cy="623.944" rx="32.388" ry="11.944" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="255.608" y="626.769" fill="#000" font-size="11" textLength="41.562" font-weight="700" font-family="Arial">ECRIRE</text></g><!--entity PUBLIER--><g class="entity" data-qualified-name="PUBLIER" id="ent0010" data-source-line="23"><ellipse cx="276.64" cy="532.944" rx="37.14" ry="11.944" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="252.499" y="535.769" fill="#000" font-size="11" textLength="48.281" font-weight="700" font-family="Arial">PUBLIER</text></g><!--entity FAIRE--><g class="entity" data-qualified-name="FAIRE" id="ent0011" data-source-line="24"><ellipse cx="276.335" cy="123.944" rx="26.335" ry="11.944" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="259.835" y="126.769" fill="#000" font-size="11" textLength="33" font-weight="700" font-family="Arial">FAIRE</text></g><!--entity CONCERNER--><g class="entity" data-qualified-name="CONCERNER" id="ent0012" data-source-line="25"><ellipse cx="276.502" cy="366" rx="50.502" ry="12.5" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="241.055" y="368.825" fill="#000" font-size="11" textLength="70.893" font-weight="700" font-family="Arial">CONCERNER</text></g><!--entity REPONDRE_DE--><g class="entity" data-qualified-name="REPONDRE_DE" id="ent0013" data-source-line="26"><ellipse cx="276.47" cy="38.994" rx="55.47" ry="13.494" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="234.6" y="41.818" fill="#000" font-size="11" textLength="83.741" font-weight="700" font-family="Arial">REPONDRE_DE</text></g><!--entity RESERVER--><g class="entity" data-qualified-name="RESERVER" id="ent0014" data-source-line="27"><ellipse cx="276.562" cy="288.875" rx="58.062" ry="25.375" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="241.092" y="280.91" fill="#000" font-size="11" textLength="60.516" font-weight="700" font-family="Arial">RESERVER</text><line x1="220.949" y1="283.241" x2="332.175" y2="283.241" style="stroke:#1F3A5F;stroke-width:1;"/><text x="230.379" y="297.559" fill="#000" font-size="11" textLength="81.941" font-family="Arial">date_reservation</text></g><!--entity SANCTIONNER--><g class="entity" data-qualified-name="SANCTIONNER" id="ent0015" data-source-line="28"><ellipse cx="276.253" cy="203.751" rx="54.253" ry="13.251" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="235.918" y="206.575" fill="#000" font-size="11" textLength="80.668" font-weight="700" font-family="Arial">SANCTIONNER</text></g><g class="link" data-entity-1="ent0003" data-entity-2="ent0008" id="lnk16" data-link-type="association"><path d="M104.122,389.172 C140.804,400.694 192.352,416.884 229.317,428.494" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="392.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,1</text></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0008" id="lnk17" data-link-type="association"><path d="M84.119,465.269 C112.203,464.247 158.994,461.929 199,457 C204.762,456.29 210.747,455.424 216.717,454.473" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="453.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,n</text></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0009" id="lnk18" data-link-type="association"><path d="M84.229,485.583 C93.43,493.816 103.227,504.03 110,515 C124.18,537.966 109.222,553.612 128,573 C158.82,604.822 210.438,616.799 243.716,621.3" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="569.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,n</text></g><g class="link" data-entity-1="ent0004" data-entity-2="ent0009" id="lnk19" data-link-type="association"><path d="M105.511,647.079 C132.834,646.106 167.987,644.106 199,640 C213.796,638.041 230.001,634.811 243.673,631.765" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="636.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,n</text></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0010" id="lnk20" data-link-type="association"><path d="M84.259,473.817 C122.518,485.657 195.344,508.194 239.252,521.782" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="483.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,1</text></g><g class="link" data-entity-1="ent0005" data-entity-2="ent0010" id="lnk21" data-link-type="association"><path d="M98.64,555.329 C126.736,553.862 165.278,551.277 199,547 C212.261,545.318 226.706,542.843 239.436,540.441" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="543.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><g class="link" data-entity-1="ent0006" data-entity-2="ent0011" id="lnk22" data-link-type="association"><path d="M102.032,164.863 C146.18,154.463 213.399,138.629 249.842,130.044" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="139.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,1</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0011" id="lnk23" data-link-type="association"><path d="M110.304,86.109 C116.224,88.236 122.212,90.252 128,92 C170.016,104.69 220.196,114.473 249.869,119.721" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="88.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><g class="link" data-entity-1="ent0006" data-entity-2="ent0012" id="lnk24" data-link-type="association"><path d="M102.052,211.774 C105.075,215.658 107.793,219.75 110,224 C134.249,270.69 91.083,303.515 128,341 C134.926,348.032 185.626,355.527 225.678,360.456" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="337.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,1</text></g><g class="link" data-entity-1="ent0003" data-entity-2="ent0012" id="lnk25" data-link-type="association"><path d="M104.28,375.75 C112.187,375.854 120.333,375.944 128,376 C159.555,376.229 167.511,378.049 199,376 C207.688,375.435 216.896,374.512 225.8,373.449" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="372.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0013" id="lnk26" data-link-type="association"><path d="M110.241,40.028 C116.121,37.976 122.117,36.224 128,35 C158.222,28.714 192.673,29.232 220.676,31.541" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156.309" y="12.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,1</text><text x="145" y="24.967" fill="#000" font-size="11" textLength="37.909" font-family="Arial">(enfant)</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0013" id="lnk27" data-link-type="association"><path d="M110.267,71.022 C136.934,72.917 169.945,73.322 199,68 C215.486,64.98 233.027,58.583 247.148,52.563" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="155.983" y="51.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text><text x="130" y="63.967" fill="#000" font-size="11" textLength="67.257" font-family="Arial">(responsable)</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0014" id="lnk28" data-link-type="association"><path d="M105.031,117.163 C106.879,120.389 108.556,123.677 110,127 C122.151,154.959 106.911,240.986 128,263 C134.431,269.713 179.701,277.039 218.413,282.198" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="259.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0014" id="lnk29" data-link-type="association"><path d="M84.107,447.503 C93.634,439.211 103.696,428.667 110,417 C130.635,378.808 97.742,352.127 128,321 C134.53,314.283 179.788,305.085 218.471,298.274" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="298.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,n</text></g><g class="link" data-entity-1="ent0007" data-entity-2="ent0015" id="lnk30" data-link-type="association"><path d="M104.68,251.753 C112.394,248.637 120.374,245.597 128,243 C158.59,232.584 193.523,223.239 221.712,216.309" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="218.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">1,1</text></g><g class="link" data-entity-1="ent0006" data-entity-2="ent0015" id="lnk31" data-link-type="association"><path d="M102.032,180.764 C136.438,185.373 184.856,191.858 221.799,196.807" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="156" y="180.318" fill="#000" font-size="11" textLength="15.292" font-family="Arial">0,1</text></g><?plantuml-src VPHHZvf04CVV-HHR-z8cDLTowKjZJ52NX4GvWthfWubPPDJDmIvPbbxQfj-zmCAoh5YUdFdF_6QO6VoG2tBD24h9BrvAL6GW2IDEyKPPJWJ9K74Z2N-dx8ek92t0K1Aua3ALFcSo91aWJr2IZkix-XkGwngY9mH_N_AK2_JHzP-zRxuX2ZXNNLnJG7ySX1Ra_7OLl6H96-ytJwrmaO0OKluQdBA0CoaUK33sdttl8IM5YqII8q6lDuaIMlT4ENFwtYQpUBx1cqM4Pq_n_CYcrNDaitBEokoKGHOBc3sLbS1uPnzPBi0q9QIGtpYhVYP4mecouYneNbUQ858WnRUAheFNkvgqY9cg9gcioOGnW8RHX5i8_0DljcilkEESUGAdc8Ykz-eSP4FfCooKTzZZGpGo0b9AA4K_0cNh4IYpOIk4tU8gU026X0x9hKFrgT9is6OR7SBz62pBHScaWZKxQ3sj9K3o3gqW5dgBGszTrHnXvy18MhMcu5dr8H3DpGc539WQRiTmkekjmSkNACAxxKkuKbjg8atd81eley28K-OWOdjOh0CSwP3M7iJudWbfBAkdS8cZqA1epo0kmgh5qwgd6JuhTeUZLppOT3lw0iHFeZ-6Bd2GlVF2vJvu2SsU39_JtosQJWVZGz_HnFtYJfpc0nbNcQ6gaMg_EjeHGIUq0zPrsjEqfAzrJdjQjTGCNUUeFu21tqxG6-WBMUziw4ro3pLsebJto3u1krHt-lc_SQoAg_QJSrQGE0KhMEr9rzCJkLEwmwz5Oslzc_IlQSbLgvD_?></g></svg><figcaption>Le MCD complet de la bibliothèque (dessiné par l'outil)</figcaption></figure>

RESERVER a la clé (membre, livre) : un membre ne réserve qu'une fois le même livre. Ici, c'est la règle voulue, à condition que la réservation soit **effacée** quand elle est satisfaite (une réservation est un état, pas un historique). SANCTIONNER est `1,1`–`0,1` : la règle 3 donne une clé étrangère unique, un emprunt a au plus une pénalité.

## Les traitements

<figure class="uml"><svg xmlns="http://www.w3.org/2000/svg" xmlns:xlink="http://www.w3.org/1999/xlink" version="1.1" data-diagram-type="DESCRIPTION" width="388px" viewBox="0 0 388 525" zoomAndPan="magnify" contentStyleType="text/css"><?plantuml 1.2026.10?><defs/><g font-family="sans-serif" lengthAdjust="spacing"><!--entity C--><g class="entity" data-qualified-name="C" id="ent0001" data-source-line="14"><ellipse cx="137.946" cy="30.835" rx="37.446" ry="18.835" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="134.887" y="24.211" fill="#000" font-size="11" font-weight="700" font-family="Arial">c</text><text x="110.43" y="36.86" fill="#000" font-size="11" textLength="55.032" font-family="Arial">Livre rendu</text></g><!--entity O1--><g class="entity" data-qualified-name="O1" id="ent0002" data-source-line="15"><rect x="6" y="87" width="263.966" height="99.245" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="16" y="107.318" fill="#000" font-size="11" textLength="84.38" font-family="Arial">Synchronisation :</text><text x="103.436" y="107.318" fill="#000" font-size="11" font-weight="700" font-family="Arial">c</text><line x1="7" y1="109.649" x2="268.966" y2="109.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="16" y="123.967" fill="#000" font-size="11" textLength="146.067" font-weight="700" font-family="Arial">ENREGISTRER LE RETOUR</text><text x="16" y="136.616" fill="#000" font-size="11" textLength="114.958" font-family="Arial">- noter la date de retour</text><text x="16" y="149.265" fill="#000" font-size="11" textLength="178.841" font-family="Arial">- compter les jours au-delà de J + 21</text><line x1="7" y1="155.596" x2="268.966" y2="155.596" style="stroke:#1F3A5F;stroke-width:1;"/><text x="16" y="169.914" fill="#000" font-size="11" textLength="41.572" font-weight="700" font-family="Arial">à temps</text><text x="57.572" y="169.914" fill="#000" font-size="11" textLength="18.337" font-family="Arial">      </text><text x="75.909" y="169.914" fill="#000" font-size="11" textLength="47.072" font-weight="700" font-family="Arial">en retard</text><text x="126.038" y="169.914" fill="#000" font-size="11" textLength="133.928" font-family="Arial">: pénalité de 0,50 € par jour</text></g><!--entity R1--><g class="entity" data-qualified-name="R1" id="ent0003" data-source-line="16"><ellipse cx="92.036" cy="271.029" rx="40.036" ry="20.029" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="64.526" y="268.777" fill="#000" font-size="11" textLength="55.021" font-family="Arial">Exemplaire</text><text x="70.633" y="281.426" fill="#000" font-size="11" textLength="42.808" font-family="Arial">en rayon</text></g><!--entity D--><g class="entity" data-qualified-name="D" id="ent0004" data-source-line="17"><ellipse cx="191.781" cy="270.834" rx="41.281" ry="18.834" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="188.421" y="264.21" fill="#000" font-size="11" font-weight="700" font-family="Arial">d</text><text x="161.201" y="276.859" fill="#000" font-size="11" textLength="61.161" font-family="Arial">Pénalité due</text></g><!--entity E--><g class="entity" data-qualified-name="E" id="ent0005" data-source-line="18"><ellipse cx="312.239" cy="270.819" rx="60.739" ry="18.819" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="309.181" y="264.171" fill="#000" font-size="11" font-weight="700" font-family="Arial">e</text><text x="266.072" y="276.82" fill="#000" font-size="11" textLength="92.334" font-family="Arial">Paiement présenté</text></g><!--entity O2--><g class="entity" data-qualified-name="O2" id="ent0006" data-source-line="19"><rect x="195.5" y="328" width="159.348" height="86.596" fill="#FFF" style="stroke:#1F3A5F;stroke-width:0.5;" rx="2.5" ry="2.5"/><text x="205.5" y="348.318" fill="#000" font-size="11" textLength="84.38" font-family="Arial">Synchronisation :</text><text x="292.936" y="348.318" fill="#000" font-size="11" textLength="33.005" font-weight="700" font-family="Arial">d ET e</text><line x1="196.5" y1="350.649" x2="353.848" y2="350.649" style="stroke:#1F3A5F;stroke-width:1;"/><text x="205.5" y="364.967" fill="#000" font-size="11" textLength="139.348" font-weight="700" font-family="Arial">ENCAISSER LA PÉNALITÉ</text><text x="205.5" y="377.616" fill="#000" font-size="11" textLength="131.474" font-family="Arial">- noter la date de paiement</text><line x1="196.5" y1="383.947" x2="353.848" y2="383.947" style="stroke:#1F3A5F;stroke-width:1;"/><text x="205.5" y="398.265" fill="#000" font-size="11" textLength="43.995" font-weight="700" font-family="Arial">toujours</text></g><!--entity R2--><g class="entity" data-qualified-name="R2" id="ent0007" data-source-line="20"><ellipse cx="275.164" cy="487.862" rx="74.664" ry="20.862" fill="#EEF3FA" style="stroke:#1F3A5F;stroke-width:0.5;"/><text x="224.716" y="484.325" fill="#000" font-size="11" textLength="100.896" font-family="Arial">Membre de nouveau</text><text x="224.415" y="496.973" fill="#000" font-size="11" textLength="101.498" font-family="Arial">autorisé à emprunter</text></g><g class="link" data-entity-1="ent0001" data-entity-2="ent0002" id="lnk8" data-link-type="dependency"><polygon points="138,86.998,142,77.998,138,81.998,134,77.998,138,86.998" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M138,50.028 C138,60.338 138,68.809 138,81.998" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0003" id="lnk9" data-link-type="dependency"><polygon points="92.324,250.787,96.792,242.01,92.587,245.794,88.803,241.589,92.324,250.787" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M107.302,186.236 C104.49,192.072 101.965,198.067 100,204 C94.955,219.23 93.293,232.386 92.587,245.794" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="112.095" y="216.318" fill="#000" font-size="11" textLength="39.128" font-family="Arial">à temps</text><text x="102" y="228.967" fill="#000" font-size="11" textLength="59.318" font-family="Arial">ou en retard</text></g><g class="link" data-entity-1="ent0002" data-entity-2="ent0004" id="lnk10" data-link-type="dependency"><polygon points="184.588,251.813,184.896,241.969,182.701,247.183,177.487,244.988,184.588,251.813" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M157.801,186.086 C167.132,208.982 175.814,230.284 182.701,247.183" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="179" y="222.818" fill="#000" font-size="11" textLength="44.027" font-family="Arial">en retard</text></g><g class="link" data-entity-1="ent0004" data-entity-2="ent0006" id="lnk11" data-link-type="dependency"><polygon points="238.848,327.596,236.107,318.137,235.626,323.773,229.99,323.292,238.848,327.596" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M207.223,290.066 C216.115,300.619 224.52,310.592 235.626,323.773" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0005" data-entity-2="ent0006" id="lnk12" data-link-type="dependency"><polygon points="291.116,327.596,298.025,320.578,292.874,322.916,290.536,317.765,291.116,327.596" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M305.214,290.066 C301.25,300.619 297.825,309.735 292.874,322.916" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/></g><g class="link" data-entity-1="ent0006" data-entity-2="ent0007" id="lnk13" data-link-type="dependency"><polygon points="275,466.764,279,457.764,275,461.764,271,457.764,275,466.764" fill="#1F3A5F" style="stroke:#1F3A5F;stroke-width:1;stroke-linejoin:miter;stroke-miterlimit:10;"/><path d="M275,415.136 C275,432.811 275,447.479 275,461.764" style="stroke:#1F3A5F;stroke-width:1;" fill="none"/><text x="277" y="445.318" fill="#000" font-size="11" textLength="39.134" font-family="Arial">toujours</text></g><?plantuml-src XPFFRjD04CRlVeeX703HY3fL9LHLbKnYew0qgPnmosNYdIPBxLrh_xGKn8LRtu9h9Dx2RyAJi5x7n154x6btvjjlTd-p-wnKk2uGSdoKre0koA30u0LS3nV0B2WoqYeWKozAv5IGCF0oss39ZI9uUmACjEQYsaBrmzb0WLoy2lGT5oKgB41laCa7BjPmYxccJeRHBThS95AOAHO4aUAO_pi_vry8mh2JZ9II3qEPImNFm-GiEaywIQifGqtmDG1uXzdTMaahs4uTnybP4jKPgHYfGuzl7HT5cOEnpe_u97uSzMdFqBjSNMMNRrPNIp7XzmwP8i5i3r33CDYNwCqVHRPHKd2DXai15x3Vs7TZATmwdgRn-_5yaSOfJ698uyNiOxhJW926LDq2XeOSlLtpwbGcYz8dISCd5zE0jiyeTorpkW_m6WPXfumB6ofANJk37ov8eZP4nNpq0ifgAp3dndNUUPoUd9_2h-y_tIDHleI_uIpSSuW_EyiSkQAbgBtSYnDUb8O7i5XpdvkElIKl71teQATh7sMfggrsashhnV5_uJA85q1_4Hv6u_cyvXl1JVKqZIRZHVLqb77x9peM3hfdNEzfA0ps1x-cOgNyJY7jFQ5T2hH6AgwR7-GOAIjSaGRD81X2ltzLWvo5VfQ6xlHjWvRE1FuqffMCd68V73K6Wo1k9xD1upHmklQmlm40?></g></svg><figcaption>Le MCT du retour et du paiement (dessiné à la main)</figcaption></figure>

Les procédures du chapitre 7 reçoivent les nouvelles règles :

```sql
-- nouvelle règle : pas d'emprunt tant qu'une pénalité n'est pas payée
SELECT NVL(SUM(p.montant), 0) INTO v_montant
  FROM penalite p JOIN emprunt e ON e.num_emprunt = p.num_emprunt
 WHERE e.num_membre = p_membre AND p.date_paiement IS NULL;
IF v_montant > 0 THEN
    DBMS_OUTPUT.PUT_LINE('refusé : pénalité impayée de ' || TO_CHAR(v_montant, 'FM990D00') || ' €');
    RETURN;
END IF;
```

```sql
-- nouvelle règle : un livre réservé par un autre membre lui est gardé
SELECT COUNT(*) INTO v_nombre FROM reserver WHERE isbn = v_isbn AND num_membre <> p_membre;
IF v_nombre > 0 THEN
    DBMS_OUTPUT.PUT_LINE('refusé : ce livre est réservé par un autre membre');
    RETURN;
END IF;
DELETE FROM reserver WHERE isbn = v_isbn AND num_membre = p_membre;
IF SQL%ROWCOUNT > 0 THEN
    DBMS_OUTPUT.PUT_LINE('réservation levée');
END IF;
```

## La base complète

On recrée la base : le schéma produit par l'outil, les données, les compléments et les procédures.

```bash
merise sql modeles/bibliotheque-complete.mcd > sql/schema-complet.sql
sql sql/effacer.sql sql/schema-complet.sql sql/donnees.sql sql/complements.sql sql/procedures-completes.sql
```

## Une journée à l'accueil

```sql
-- Le 10 novembre, Fatou (104) emprunte EX-0006 (Le Petit Prince)
SET FEEDBACK OFF
EXEC emprunter(104, 'EX-0006', DATE '2026-11-10')
-- Le 1er décembre, Koffi (102) réserve Le Petit Prince
INSERT INTO reserver VALUES (102, '9782070612758', DATE '2026-12-01');
-- Le 5 décembre, Fatou rend son livre, puis veut en emprunter un autre
EXEC rendre('EX-0006', DATE '2026-12-05')
EXEC emprunter(104, 'EX-0007', DATE '2026-12-05')
EXEC payer(1, DATE '2026-12-05')
EXEC emprunter(104, 'EX-0007', DATE '2026-12-05')
-- Le Petit Prince est de nouveau en rayon : Fatou le voudrait, Koffi l'avait réservé
EXEC emprunter(104, 'EX-0006', DATE '2026-12-05')
EXEC emprunter(102, 'EX-0006', DATE '2026-12-05')
SET FEEDBACK ON
SELECT * FROM penalite;
```

<p class="res">Résultat</p>

```text
accepté : emprunt 1000, retour prévu le 2026-12-01
rendu : emprunt 1000, 4 jours de retard, pénalité de 2,00 €
refusé : pénalité impayée de 2,00 €
payée : pénalité 1
accepté : emprunt 1001, retour prévu le 2026-12-26
refusé : ce livre est réservé par un autre membre
réservation levée
accepté : emprunt 1002, retour prévu le 2026-12-26

NUM_PENALITE MONTANT DATE_PAIEM NUM_EMPRUNT
------------ ------- ---------- -----------
           1    2,00 2026-12-05        1000

1 row selected.
```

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

```bash
merise fermeture modeles/fiche-emprunt.df "isbn"
```

<p class="res">Résultat</p>

```text
{isbn}+ = {isbn, titre, annee, num_editeur, nom_editeur}
il manque 9 attribut(s) sur 14
```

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

```bash
merise mld modeles/exercices/ateliers.mcd
```

<p class="res">Résultat</p>

```text
règle 1 : l'entité MEMBRE devient la table MEMBRE, de clé primaire num_membre
règle 1 : l'entité SALLE devient la table SALLE, de clé primaire num_salle
règle 1 : l'entité ATELIER devient la table ATELIER, de clé primaire num_atelier
règle 1 : l'entité ANIMATEUR devient la table ANIMATEUR, de clé primaire num_animateur
règle 2 : SE_TENIR (ATELIER 1,1) disparaît ; la table ATELIER reçoit la clé étrangère num_salle, obligatoire
règle 4 : l'association ANIMER (1,n – 0,n) devient la table ANIMER, de clé primaire num_atelier, num_animateur
règle 4 : l'association INSCRIRE (0,n – 0,n) devient la table INSCRIRE, de clé primaire num_membre, num_atelier

MEMBRE ([num_membre], nom_membre)
SALLE ([num_salle], nom_salle, places)
ATELIER ([num_atelier], theme, date_atelier, #num_salle)
ANIMATEUR ([num_animateur], nom_animateur)
ANIMER ([#num_atelier, #num_animateur])
INSCRIRE ([#num_membre, #num_atelier], date_inscription_atelier)
```

## Chapitre 5

**Exercice 1** — Modification : changer le titre d'un livre sur toutes ses lignes ; suppression : effacer le dernier emprunt d'un livre efface le livre ; insertion : impossible d'ajouter un membre sans emprunt.

**Exercice 2** — `nom_membre` dépend de `num_membre`, une partie seulement de la clé (chapitre 5, commande `forme`).

**Exercice 3** — Non : `titre` dépend de `isbn`, qui n'est pas une clé. On la découpe en `EXEMPLAIRE(code_barre, isbn)` et `LIVRE(isbn, titre)`.

**Exercice 4** — L'animateur 7 anime en salle B le matin et l'après-midi : deux lignes disent que 7 travaille en salle B.

**TP guidé 5** (exécuté) — Le fichier est dans `modeles/exercices/livre-auteur.df` :

```bash
merise forme modeles/exercices/livre-auteur.df
merise decomposer modeles/exercices/livre-auteur.df
```

<p class="res">Résultat</p>

```text
clé(s) : {isbn, num_auteur}
forme normale : 1FN
  - titre dépend de isbn, une partie seulement de la clé (isbn, num_auteur)
  - nom_auteur dépend de num_auteur, une partie seulement de la clé (isbn, num_auteur)
3 relation(s) en 3FN :
  R1 ([isbn], titre)
  R2 ([num_auteur], nom_auteur)
  R3 ([isbn, num_auteur], rang_auteur)
```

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
