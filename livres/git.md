% Git et IntelliJ IDEA
<style>
/* propre au tome Git et IntelliJ : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.6pt; line-height: 1.25; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Git et IntelliJ IDEA<br>les outils du développeur</div>
  <div class="s">Dépôt, commits et historique, branches et conflits,<br>travail à plusieurs, l'IDE IntelliJ IDEA et Git dans l'IDE</div>
  <div class="rule"></div>
  <div class="m">Git 2.47 · IntelliJ IDEA 2025.3 · Windows et Git Bash<br>Tome 0 de la série : à lire avant <em>Core Java</em></div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre ouvre la série : il se lit **avant** *Core Java*. Il présente les deux outils qu'un développeur Java utilise chaque jour, avant même d'écrire sa première classe. **Git** garde l'historique de tout ce que vous écrivez, permet de revenir en arrière et de travailler à plusieurs. **IntelliJ IDEA** est l'atelier où l'on écrit, exécute, débogue et versionne son code. Aucune connaissance préalable n'est nécessaire.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Chaque résultat a été obtenu, pas imaginé

Toutes les commandes Git de ce livre ont été exécutées dans Git Bash, sous Windows 11, avec Git 2.47.1. Chaque bloc **Résultat** est la sortie réelle, copiée par programme. Les commits portent des dates fixes (le 10 décembre 2026), si bien que leurs identifiants, comme `9403feb`, sont ceux que vous lirez dans ce livre ; les vôtres seront différents, puisque vos dates le seront. Le dossier de travail est abrégé en `~`. Pour IntelliJ IDEA, qu'on ne peut pas piloter par des commandes, les raccourcis et les noms d'actions des tableaux ont été **lus dans les fichiers d'IntelliJ IDEA 2025.3.2** par un programme, et non recopiés de mémoire.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Git</p>
<p><span class="n">0</span>L'atelier : installer et configurer Git</p>
<p><span class="n">1</span>Premier dépôt : indexer et valider</p>
<p><span class="n">2</span>Ignorer, annuler, et les fins de ligne</p>
<p><span class="n">3</span>Les branches</p>
<p><span class="n">4</span>Les conflits</p>
<p><span class="n">5</span>Travailler à plusieurs : dépôt distant, push et pull</p>
<p class="tp-part">IntelliJ IDEA</p>
<p><span class="n">6</span>IntelliJ IDEA : ouvrir, écrire, exécuter, déboguer</p>
<p><span class="n">7</span>Git dans IntelliJ IDEA</p>
<p class="tp-part">Synthèse</p>
<p><span class="n">8</span>Projet de synthèse : une fonctionnalité, du début à la fin</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : commandes Git et raccourcis d'IntelliJ</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

Toute la série construit une **bibliothèque** : des livres, des membres, des emprunts. Ici, on en écrit les toutes premières classes, très simples (`Livre`, `Catalogue`, `Emprunt`, `Membre`), pour avoir de quoi versionner : le code lui-même sera expliqué dans *Core Java*. Deux personnes y travaillent : **Awa Koné**, qui crée le dépôt, et **Koffi Yao**, qui la rejoint au chapitre 5.

</section>

# L'atelier : installer et configurer Git {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre à quoi sert un système de gestion de versions ;
- installer Git pour Windows et ouvrir Git Bash ;
- dire à Git qui vous êtes.
</div>

<div class="box clair" markdown="1">
En clair

Sans outil, on garde l'historique d'un projet en copiant des dossiers : `projet-v2`, `projet-v2-final`, `projet-v2-final-vraiment`. **Git** fait la même chose, proprement : à chaque étape, vous enregistrez une **photo** du projet, avec un message qui dit ce qui a changé. Vous pouvez revoir n'importe quelle photo, comparer deux photos, revenir en arrière, et fusionner le travail de plusieurs personnes.
</div>

## Git, GitHub, IntelliJ

| Nom | Ce que c'est |
|---|---|
| **Git** | le programme qui gère l'historique, sur votre machine ; il fonctionne sans Internet |
| **un dépôt** (*repository*) | un dossier de projet suivi par Git, avec son historique (dans le sous-dossier caché `.git`) |
| **GitHub**, GitLab | des sites qui hébergent des dépôts, pour les partager (chapitre 5) |
| **IntelliJ IDEA** | l'environnement de développement (IDE) de ce livre, qui sait aussi piloter Git (chapitres 6 et 7) |

## Installer Git

Sous Windows, installez **Git pour Windows** depuis le site officiel de Git. L'installateur pose de nombreuses questions ; les réponses proposées par défaut conviennent. Il installe aussi **Git Bash**, un terminal qui comprend les commandes Unix (`ls`, `cat`, `mkdir`) : c'est lui qu'on utilise dans tout le livre.

```bash
git --version
```

<p class="res">Résultat</p>

```text
git version 2.47.1.windows.1
```

## Dire qui vous êtes

Chaque photo (chaque **commit**) porte le nom et l'adresse de son auteur. On les règle une fois pour toutes, pour tous ses dépôts (`--global`) :

```bash
git config --global user.name "Awa Koné"
git config --global user.email "awa@exemple.fr"
git config --global init.defaultBranch main
git config --global --list
```

<p class="res">Résultat</p>

```text
user.name=Awa Koné
user.email=awa@exemple.fr
init.defaultbranch=main
```

La troisième ligne nomme `main` la branche principale des nouveaux dépôts (chapitre 3) : c'est le nom courant aujourd'hui, celui que GitHub utilise. `git config --global --list` relit les réglages, rangés dans le fichier `.gitconfig` de votre dossier personnel.

<div class="box piege" markdown="1">
Piège : un nom par machine, pas par dépôt

Avec `--global`, l'identité vaut pour **tous** vos dépôts. Si vous travaillez sur un projet personnel et un projet d'entreprise avec deux adresses différentes, réglez l'adresse du projet d'entreprise **dans ce dépôt**, sans `--global` (c'est ce que fait Koffi au chapitre 5). Sinon, vos commits d'entreprise porteront votre adresse personnelle, pour toujours.
</div>

<div class="box tp" markdown="1">
TP guidé 0 — Préparer le poste

1. Installez Git pour Windows, puis ouvrez **Git Bash** (menu Démarrer).
2. Tapez `git --version`, puis réglez votre nom, votre adresse et la branche `main`, comme ci-dessus.
3. Créez un dossier de travail et placez-vous dedans : `mkdir ~/atelier`, puis `cd ~/atelier`. Tous les exemples partent de là.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre Git et GitHub ?
2. ★ Où sont rangés les réglages faits avec `git config --global` ?
3. ★★ Git pour Windows a déjà réglé un paramètre nommé `core.autocrlf`. Quelle est sa valeur, et dans quel fichier est-il réglé ? (Indice : `git config --show-origin`.)
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — Avant Git

Décrivez comment vous gardiez jusqu'ici les versions successives d'un travail (un mémoire, un rapport, un programme). Citez deux problèmes de cette méthode que Git devrait régler.
</div>

<div class="box retenir" markdown="1">
À retenir

- Git garde l'historique d'un projet sous forme de photos, les **commits** ; GitHub les héberge et les partage.
- Sous Windows : Git pour Windows, et le terminal **Git Bash**.
- `git config --global user.name`, `user.email`, `init.defaultBranch main`, une fois par machine.
</div>

# Premier dépôt : indexer et valider {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- créer un dépôt avec `git init` ;
- comprendre les trois zones : la copie de travail, l'index, l'historique ;
- enregistrer des photos avec `git add` et `git commit` ;
- lire l'historique et les différences.
</div>

<div class="box clair" markdown="1">
En clair

Prendre une photo se fait en deux temps. D'abord on **choisit** ce qui sera sur la photo (`git add`) : c'est l'**index**, ou zone de préparation. Puis on **déclenche** (`git commit`), avec une légende qui explique le changement. Entre deux photos, `git status` dit ce qui a bougé.
</div>

## Créer le dépôt

```bash
mkdir bibliotheque
cd bibliotheque
git init
git status
```

<p class="res">Résultat</p>

```text
Initialized empty Git repository in ~/bibliotheque/.git/
On branch main

No commits yet

nothing to commit (create/copy files and use "git add" to track)
```

`git init` crée le sous-dossier caché `.git` : c'est là que vivra tout l'historique. `git status`, la commande qu'on tape le plus souvent, dit qu'on est sur la branche `main` et qu'il n'y a encore aucun commit.

## Les trois zones

| Zone | Ce qu'elle contient | On y passe avec |
|---|---|---|
| **copie de travail** | les fichiers du dossier, tels que vous les modifiez | votre éditeur |
| **index** (*staging area*) | ce qui ira dans le prochain commit | `git add` |
| **historique** | les commits, dans `.git` | `git commit` |

On écrit deux fichiers : un `README.md` qui présente le projet, et la première classe de la bibliothèque.

```java
package fr.exemple.bibliotheque;

/** Un livre du catalogue. */
public record Livre(String isbn, String titre, String auteur) {
}
```

```bash
git status
```

<p class="res">Résultat</p>

```text
On branch main

No commits yet

Untracked files:
  (use "git add <file>..." to include in what will be committed)
	README.md
	src/

nothing added to commit but untracked files present (use "git add" to track)
```

Les deux sont **non suivis** (*untracked*) : Git les voit, mais ne les surveille pas encore.

## Indexer

```bash
git add .
git status
```

<p class="res">Résultat</p>

```text
warning: in the working copy of 'README.md', LF will be replaced by CRLF the next time Git touches it
warning: in the working copy of 'src/main/java/fr/exemple/bibliotheque/Livre.java', LF will be replaced by CRLF the next time Git touches it
On branch main

No commits yet

Changes to be committed:
  (use "git rm --cached <file>..." to unstage)
	new file:   README.md
	new file:   src/main/java/fr/exemple/bibliotheque/Livre.java
```

`git add .` ajoute à l'index tout ce qui a changé dans le dossier courant (le point). Les fichiers passent dans *Changes to be committed* : ils iront dans le prochain commit. Les avertissements `LF will be replaced by CRLF` concernent les fins de ligne : on les explique au chapitre 2, retenez seulement qu'ils sont sans danger ici.

## Valider

```bash
git commit -m "Premier livre : la classe Livre et le README"
git log
```

<p class="res">Résultat</p>

```text
[main (root-commit) 9403feb] Premier livre : la classe Livre et le README
 2 files changed, 8 insertions(+)
 create mode 100644 README.md
 create mode 100644 src/main/java/fr/exemple/bibliotheque/Livre.java
commit 9403febffdd3362ae1327e46697eb51421fe26c9
Author: Awa Koné <awa@exemple.fr>
Date:   Thu Dec 10 09:07:00 2026 +0100

    Premier livre : la classe Livre et le README
```

Le commit a un **identifiant**, `9403feb…`, calculé à partir de son contenu, de son auteur, de sa date et de son message : deux commits différents n'ont jamais le même. On l'abrège à ses premiers caractères. `git log` affiche l'historique, du plus récent au plus ancien.

<div class="box clair" markdown="1">
Un bon message de commit

Une ligne courte, qui dit **ce que fait** le changement, au présent ou à l'infinitif : « Livre : ajoute la fiche d'affichage », pas « modif » ni « correction ». Dans six mois, c'est la seule chose que vous lirez pour savoir ce que contient ce commit.
</div>

## Modifier, comparer, valider de nouveau

On ajoute une méthode à `Livre` :

```java
package fr.exemple.bibliotheque;

/** Un livre du catalogue. */
public record Livre(String isbn, String titre, String auteur) {

    /** Le titre et l'auteur, pour l'affichage. */
    public String fiche() {
        return titre + " (" + auteur + ")";
    }
}
```

```bash
git status
git diff
```

<p class="res">Résultat</p>

```text
On branch main
Changes not staged for commit:
  (use "git add <file>..." to update what will be committed)
  (use "git restore <file>..." to discard changes in working directory)
	modified:   src/main/java/fr/exemple/bibliotheque/Livre.java

no changes added to commit (use "git add" and/or "git commit -a")
warning: in the working copy of 'src/main/java/fr/exemple/bibliotheque/Livre.java', LF will be replaced by CRLF the next time Git touches it
diff --git a/src/main/java/fr/exemple/bibliotheque/Livre.java b/src/main/java/fr/exemple/bibliotheque/Livre.java
index 9587e93..adc531c 100644
--- a/src/main/java/fr/exemple/bibliotheque/Livre.java
+++ b/src/main/java/fr/exemple/bibliotheque/Livre.java
@@ -2,4 +2,9 @@ package fr.exemple.bibliotheque;
 
 /** Un livre du catalogue. */
 public record Livre(String isbn, String titre, String auteur) {
+
+    /** Le titre et l'auteur, pour l'affichage. */
+    public String fiche() {
+        return titre + " (" + auteur + ")";
+    }
 }
```

Le fichier est **modifié** (*modified*), pas encore indexé. `git diff` montre la différence entre la copie de travail et le dernier commit : les lignes précédées de `+` sont ajoutées, celles précédées de `-` supprimées ; les autres servent de repère.

```bash
git commit -am "Livre : ajoute la fiche d'affichage"
git log --oneline
```

<p class="res">Résultat</p>

```text
warning: in the working copy of 'src/main/java/fr/exemple/bibliotheque/Livre.java', LF will be replaced by CRLF the next time Git touches it
[main 348af64] Livre : ajoute la fiche d'affichage
 1 file changed, 5 insertions(+)
348af64 Livre : ajoute la fiche d'affichage
9403feb Premier livre : la classe Livre et le README
```

`git commit -a` (ici `-am`, avec le message) indexe d'abord **tous les fichiers déjà suivis** qui ont changé, puis valide : un raccourci pour `git add` + `git commit`. Il ne prend pas les fichiers nouveaux. `git log --oneline` affiche une ligne par commit.

<div class="box piege" markdown="1">
Piège : `git add` puis modifier encore

L'index retient le fichier **tel qu'il était au moment du `git add`**. Si vous le modifiez ensuite, puis lancez `git commit` sans refaire `git add`, le commit contient l'ancienne version, et vos dernières modifications restent en attente. Un `git status` avant chaque commit évite la surprise.
</div>

<div class="box tp" markdown="1">
TP guidé 1 — Vos premiers commits

1. Dans `~/atelier`, créez le dépôt `bibliotheque` et les deux fichiers ci-dessus, avec le Bloc-notes ou VS Code.
2. Faites `git status`, `git add .`, `git status`, `git commit -m "…"`, `git log`, en observant chaque fois ce qui change.
3. Ajoutez la méthode `fiche`, regardez `git diff`, puis validez avec `git commit -am`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Dans quel ordre passe un changement par les trois zones ? Avec quelles commandes ?
2. ★ Pourquoi `git commit -a` ne prend-il pas un fichier que vous venez de créer ?
3. ★★ Affichez le détail du dernier commit : son auteur, sa date, son message et les fichiers touchés. (Indice : `git show`.)
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — Un journal de bord

Créez un dépôt `journal` avec un fichier `journal.md`. Pendant une semaine, ajoutez chaque jour une ligne sur ce que vous avez appris, et validez-la avec un message clair. À la fin de la semaine, relisez l'historique avec `git log --oneline`.
</div>

<div class="box retenir" markdown="1">
À retenir

- `git init` crée un dépôt ; `git status` dit où l'on en est, à tout moment.
- Copie de travail → `git add` → index → `git commit -m "…"` → historique.
- `git diff` montre ce qui a changé ; `git log` (`--oneline`) l'historique.
- Un commit a un identifiant unique ; un message clair dit ce qu'il fait.
</div>

# Ignorer, annuler, et les fins de ligne {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- dire à Git quels fichiers ne jamais suivre, avec `.gitignore` ;
- annuler une modification, retirer un fichier de l'index, annuler un commit ;
- comprendre les fins de ligne sous Windows, et les fixer avec `.gitattributes`.
</div>

<div class="box clair" markdown="1">
En clair

Un dépôt ne doit contenir que ce qu'on écrit soi-même : pas les fichiers fabriqués par la compilation, ni les réglages personnels. Et l'on a souvent besoin de revenir en arrière : sur une modification pas encore indexée, sur un fichier indexé par erreur, sur un commit entier. Git a une commande pour chaque cas.
</div>

## Ignorer les fichiers compilés

La compilation (avec Maven, dans *Core Java*) produit un dossier `target/` plein de fichiers `.class`. On ne les versionne pas : ils se refabriquent à partir du code. Le fichier `.gitignore` liste ce que Git doit ignorer :

```bash
cd bibliotheque
git status --short
printf 'target/\n*.class\n' > .gitignore
git status --short
git add .gitignore
git commit -m "Ignore les fichiers compilés"
```

<p class="res">Résultat</p>

```text
?? target/
?? .gitignore
warning: in the working copy of '.gitignore', LF will be replaced by CRLF the next time Git touches it
[main 4292604] Ignore les fichiers compilés
 1 file changed, 2 insertions(+)
 create mode 100644 .gitignore
```

Avant le `.gitignore`, `git status --short` (une ligne par fichier) signale `target/` comme non suivi (`??`). Après, `target/` a disparu : seul le nouveau `.gitignore` apparaît, qu'on valide comme un fichier ordinaire, pour qu'il serve à tous.

## Annuler une modification

Une modification ratée, pas encore indexée, se jette avec `git restore` : le fichier revient à son état du dernier commit.

```bash
git status --short
git restore src/main/java/fr/exemple/bibliotheque/Livre.java
git status --short
```

<p class="res">Résultat</p>

```text
 M src/main/java/fr/exemple/bibliotheque/Livre.java
```

` M` : modifié, pas indexé. Après `git restore`, plus rien ne s'affiche : le fichier est revenu à l'identique. Attention, la modification est **perdue** : Git ne l'avait jamais enregistrée.

## Retirer un fichier de l'index

Un fichier ajouté à l'index par erreur en ressort avec `git restore --staged`, sans être effacé du disque :

```bash
git add NOTES.md
git status --short
git restore --staged NOTES.md
git status --short
```

<p class="res">Résultat</p>

```text
warning: in the working copy of 'NOTES.md', LF will be replaced by CRLF the next time Git touches it
A  NOTES.md
?? NOTES.md
```

`A ` : ajouté à l'index ; après la commande, `??` : de nouveau non suivi, mais toujours présent dans le dossier.

## Annuler un commit

Un commit déjà fait ne s'efface pas : on en fait un **nouveau**, qui défait le premier. C'est `git revert` :

```bash
git commit -qam "Livre : commentaire inutile"
git revert --no-edit HEAD
git log --oneline
```

<p class="res">Résultat</p>

```text
warning: in the working copy of 'src/main/java/fr/exemple/bibliotheque/Livre.java', LF will be replaced by CRLF the next time Git touches it
[main e35e991] Revert "Livre : commentaire inutile"
 Date: Thu Dec 10 09:14:00 2026 +0100
 1 file changed, 1 deletion(-)
e35e991 Revert "Livre : commentaire inutile"
31cdac0 Livre : commentaire inutile
4292604 Ignore les fichiers compilés
348af64 Livre : ajoute la fiche d'affichage
9403feb Premier livre : la classe Livre et le README
```

L'historique garde les deux commits, le raté et son annulation. C'est voulu : rien ne disparaît, et si d'autres personnes avaient déjà récupéré le commit raté, leur historique reste cohérent avec le vôtre (chapitre 5).

## Les fins de ligne

Windows termine chaque ligne d'un fichier texte par deux caractères, notés **CRLF** ; Linux et macOS par un seul, **LF**. Git pour Windows est réglé par défaut pour convertir (`core.autocrlf = true`) : il range les fichiers en LF dans le dépôt, et les écrit en CRLF dans votre copie de travail. C'est le sens des avertissements `LF will be replaced by CRLF` vus depuis le chapitre 1.

Le plus souvent, c'est sans conséquence. Mais certains fichiers **doivent** garder LF, quel que soit le poste : les scripts `.sh` exécutés par Bash, par exemple, qui refusent de démarrer avec CRLF (`$'\r': command not found`). La solution fiable est un fichier **`.gitattributes`**, versionné avec le projet, qui fixe la règle pour tout le monde :

```bash
printf '*.java text eol=lf\n*.md text eol=lf\n*.sh text eol=lf\n*.cmd text eol=crlf\n' > .gitattributes
git add .gitattributes
git commit -m "Fins de ligne : LF dans le dépôt, CRLF pour les scripts Windows"
git ls-files --eol
```

<p class="res">Résultat</p>

```text
warning: in the working copy of '.gitattributes', LF will be replaced by CRLF the next time Git touches it
[main f74d4c4] Fins de ligne : LF dans le dépôt, CRLF pour les scripts Windows
 1 file changed, 4 insertions(+)
 create mode 100644 .gitattributes
i/lf    w/lf    attr/                 	.gitattributes
i/lf    w/lf    attr/                 	.gitignore
i/lf    w/lf    attr/text eol=lf      	README.md
i/lf    w/crlf  attr/text eol=lf      	src/main/java/fr/exemple/bibliotheque/Livre.java
```

`git ls-files --eol` montre, pour chaque fichier, la fin de ligne dans l'index (`i/`), dans la copie de travail (`w/`) et la règle qui s'applique (`attr/`). Regardez `Livre.java` : la règle dit `eol=lf`, mais la copie de travail est encore en CRLF. Une règle de `.gitattributes` ne s'applique qu'aux fichiers que Git **réécrit** ensuite.

<div class="box piege" markdown="1">
Piège : la règle n'agit pas sur les fichiers déjà là

C'est arrivé en écrivant cette série : après l'ajout d'un `.gitattributes` au dépôt des livres, 79 fichiers de la copie de travail étaient encore en CRLF, et les scripts du tome *Docker et Kubernetes* ne s'exécutaient plus. Pour appliquer la règle aux fichiers existants, il faut les faire réécrire par Git : validez d'abord votre travail, puis supprimez les fichiers concernés et restaurez-les (`git restore .`). Pour corriger l'index lui-même, il existe `git add --renormalize .`.
</div>

<div class="box tp" markdown="1">
TP guidé 2 — Ignorer et annuler

1. Créez `target/classes/Livre.class` (un fichier quelconque), regardez `git status`, puis ajoutez le `.gitignore`.
2. Abîmez `Livre.java`, constatez-le avec `git diff`, puis annulez avec `git restore`.
3. Faites un commit inutile, puis annulez-le avec `git revert --no-edit HEAD`.
4. Ajoutez le `.gitattributes`, et lisez `git ls-files --eol`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle commande pour : (a) jeter une modification non indexée ; (b) sortir un fichier de l'index ; (c) annuler un commit déjà fait ?
2. ★ Pourquoi ne versionne-t-on pas le dossier `target/` ?
3. ★★ Qui a écrit chaque ligne de `Livre.java`, et dans quel commit ? (Indice : `git blame`.)
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — Le bon `.gitignore`

Un projet Java ouvert dans IntelliJ IDEA contient : `src/`, `pom.xml`, `target/`, `.idea/`, des fichiers `*.iml`, un `README.md`, et un fichier `.env` qui contient un mot de passe. Écrivez le `.gitignore`, et justifiez chaque ligne.
</div>

<div class="box retenir" markdown="1">
À retenir

- `.gitignore` : ce que Git ne suit jamais (fichiers compilés, réglages personnels, secrets).
- `git restore fichier` jette une modification ; `git restore --staged fichier` sort de l'index ; `git revert` annule un commit par un nouveau commit.
- CRLF (Windows) et LF (Linux) : `.gitattributes` fixe la règle pour tous ; elle s'applique aux fichiers que Git réécrit.
</div>

# Les branches {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- créer une branche et passer de l'une à l'autre ;
- fusionner une branche : fusion rapide, puis commit de fusion ;
- lire un historique en graphe ;
- supprimer les branches terminées.
</div>

<div class="box clair" markdown="1">
En clair

Une **branche** est une ligne de travail parallèle. On en crée une pour chaque nouveauté : on y fait ses commits tranquillement, sans déranger la branche principale, `main`, qui reste toujours en état de marche. Quand la nouveauté est prête, on **fusionne** la branche dans `main`. Techniquement, une branche n'est qu'une étiquette posée sur un commit, qui avance à chaque nouveau commit.
</div>

## Créer une branche

```bash
git switch -c catalogue
git add .
git commit -m "Catalogue : ajoute et liste les livres"
git log --oneline --all --graph
```

<p class="res">Résultat</p>

```text
Switched to a new branch 'catalogue'
warning: in the working copy of '.gitattributes', LF will be replaced by CRLF the next time Git touches it
warning: in the working copy of 'src/main/java/fr/exemple/bibliotheque/Livre.java', CRLF will be replaced by LF the next time Git touches it
[catalogue 7cde8b9] Catalogue : ajoute et liste les livres
 1 file changed, 18 insertions(+)
 create mode 100644 src/main/java/fr/exemple/bibliotheque/Catalogue.java
* 7cde8b9 Catalogue : ajoute et liste les livres
* f74d4c4 Fins de ligne : LF dans le dépôt, CRLF pour les scripts Windows
* e35e991 Revert "Livre : commentaire inutile"
* 31cdac0 Livre : commentaire inutile
* 4292604 Ignore les fichiers compilés
* 348af64 Livre : ajoute la fiche d'affichage
* 9403feb Premier livre : la classe Livre et le README
```

`git switch -c catalogue` crée la branche `catalogue` et s'y place (`-c` pour *create*). Le commit du catalogue est fait sur cette branche. Le graphe (`--graph --all`) n'a encore qu'une ligne : `catalogue` est simplement en avance d'un commit sur `main`.

```bash
git switch main
ls src/main/java/fr/exemple/bibliotheque
```

<p class="res">Résultat</p>

```text
Switched to branch 'main'
Livre.java
```

De retour sur `main`, `Catalogue.java` a **disparu du dossier** : `git switch` remet les fichiers dans l'état de la branche choisie. Il n'est pas perdu, il est dans la branche `catalogue`.

## La fusion rapide

```bash
git merge catalogue
ls src/main/java/fr/exemple/bibliotheque
```

<p class="res">Résultat</p>

```text
Updating f74d4c4..7cde8b9
Fast-forward
 src/main/java/fr/exemple/bibliotheque/Catalogue.java | 18 ++++++++++++++++++
 1 file changed, 18 insertions(+)
 create mode 100644 src/main/java/fr/exemple/bibliotheque/Catalogue.java
Catalogue.java
Livre.java
```

`main` n'avait pas bougé depuis la création de la branche : Git n'a qu'à avancer l'étiquette `main` jusqu'au commit du catalogue. C'est une **fusion rapide** (*fast-forward*) : aucun nouveau commit n'est créé.

## Deux histoires qui divergent

Plus souvent, `main` a avancé entre-temps. On commence les emprunts sur une branche, puis on revient compléter le `README` sur `main` :

```bash
git switch -c emprunts
git add .
git commit -m "Emprunt : un livre prêté à un membre"
git switch main
printf '\nClasses : Livre, Catalogue, Emprunt.\n' >> README.md
git commit -am "README : liste des classes"
git log --oneline --all --graph
```

<p class="res">Résultat</p>

```text
Switched to a new branch 'emprunts'
[emprunts 7e1e40b] Emprunt : un livre prêté à un membre
 1 file changed, 7 insertions(+)
 create mode 100644 src/main/java/fr/exemple/bibliotheque/Emprunt.java
Switched to branch 'main'
[main fe0b28c] README : liste des classes
 1 file changed, 2 insertions(+)
* 7e1e40b Emprunt : un livre prêté à un membre
| * fe0b28c README : liste des classes
|/  
* 7cde8b9 Catalogue : ajoute et liste les livres
* f74d4c4 Fins de ligne : LF dans le dépôt, CRLF pour les scripts Windows
* e35e991 Revert "Livre : commentaire inutile"
* 31cdac0 Livre : commentaire inutile
* 4292604 Ignore les fichiers compilés
* 348af64 Livre : ajoute la fiche d'affichage
* 9403feb Premier livre : la classe Livre et le README
```

Le graphe se lit de bas en haut. Après `Catalogue`, deux lignes partent : celle de `main` (le README) et celle de `emprunts`. Aucune étiquette ne peut avancer pour rejoindre l'autre.

```bash
git merge --no-edit emprunts
git log --oneline --graph -6
```

<p class="res">Résultat</p>

```text
Merge made by the 'ort' strategy.
 src/main/java/fr/exemple/bibliotheque/Emprunt.java | 7 +++++++
 1 file changed, 7 insertions(+)
 create mode 100644 src/main/java/fr/exemple/bibliotheque/Emprunt.java
*   15538f0 Merge branch 'emprunts'
|\  
| * 7e1e40b Emprunt : un livre prêté à un membre
* | fe0b28c README : liste des classes
|/  
* 7cde8b9 Catalogue : ajoute et liste les livres
* f74d4c4 Fins de ligne : LF dans le dépôt, CRLF pour les scripts Windows
* e35e991 Revert "Livre : commentaire inutile"
```

Git crée un **commit de fusion**, `15538f0`, qui a **deux parents** : c'est le point où les deux lignes se rejoignent dans le graphe. Il contient le travail des deux branches. La stratégie `ort` est l'algorithme de fusion par défaut de Git.

## Nettoyer

```bash
git branch -d catalogue emprunts
git branch
```

<p class="res">Résultat</p>

```text
Deleted branch catalogue (was 7cde8b9).
Deleted branch emprunts (was 7e1e40b).
* main
```

Une branche fusionnée ne sert plus : `git branch -d` la supprime. Ses commits restent dans l'historique de `main`, seule l'étiquette disparaît. `git branch` liste les branches ; l'étoile marque la branche courante.

<div class="box piege" markdown="1">
Piège : changer de branche avec des modifications en cours

Si vous avez des modifications non validées, `git switch` les emporte vers la nouvelle branche, ou refuse de changer si elles entrent en collision avec les fichiers de l'autre branche. Validez (ou mettez de côté avec `git stash`) avant de changer de branche.
</div>

<div class="box tp" markdown="1">
TP guidé 3 — Branches et fusions

1. Créez la branche `catalogue`, ajoutez `Catalogue.java`, validez, revenez sur `main` et regardez le dossier.
2. Fusionnez `catalogue` : notez le mot `Fast-forward`.
3. Reproduisez les deux histoires qui divergent, fusionnez, et lisez le graphe avec `git log --oneline --graph --all`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre une fusion rapide et un commit de fusion ? Quand Git fait-il l'une ou l'autre ?
2. ★★ Que deviennent les commits d'une branche supprimée avec `git branch -d` après sa fusion ?
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★ — Trois nouveautés en parallèle

Créez trois branches à partir de `main` (`isbn`, `auteur`, `annee`), chacune avec un commit qui touche un fichier **différent**. Fusionnez-les une à une dans `main`, puis dessinez à la main le graphe attendu avant de le comparer à `git log --oneline --graph`.
</div>

<div class="box retenir" markdown="1">
À retenir

- `git switch -c nom` crée une branche et s'y place ; `git switch nom` change de branche.
- `git merge nom` fusionne dans la branche courante : rapide si possible, sinon un commit de fusion à deux parents.
- `git log --oneline --graph --all` dessine l'historique.
- `git branch -d` supprime une branche fusionnée.
</div>

# Les conflits {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre quand une fusion produit un conflit ;
- lire les marqueurs de conflit ;
- résoudre, puis terminer la fusion.
</div>

<div class="box clair" markdown="1">
En clair

Git fusionne seul tant que les deux branches ont modifié des endroits **différents**. Si elles ont modifié **la même ligne** de deux façons, Git ne choisit pas à votre place : il s'arrête, marque les deux versions dans le fichier et vous laisse décider. Un conflit n'est pas une erreur, c'est une question.
</div>

## Deux changements sur la même ligne

Sur une branche, on met le titre en majuscules dans `fiche()` ; sur `main`, on change la présentation de cette même ligne :

```bash
git switch -c fiche-majuscules
git commit -am "Fiche : titre en majuscules"
git switch main
git commit -am "Fiche : « titre, de auteur »"
```

<p class="res">Résultat</p>

```text
Switched to a new branch 'fiche-majuscules'
[fiche-majuscules 9b01bf5] Fiche : titre en majuscules
 1 file changed, 1 insertion(+), 1 deletion(-)
Switched to branch 'main'
[main 6eb4b1d] Fiche : « titre, de auteur »
 1 file changed, 1 insertion(+), 1 deletion(-)
```

```bash
git merge fiche-majuscules
```

<p class="res">Résultat</p>

```text
Auto-merging src/main/java/fr/exemple/bibliotheque/Livre.java
CONFLICT (content): Merge conflict in src/main/java/fr/exemple/bibliotheque/Livre.java
Automatic merge failed; fix conflicts and then commit the result.
```

`CONFLICT (content)` : la fusion s'arrête, à moitié faite.

## Lire le conflit

```bash
git status
sed -n '6,13p' src/main/java/fr/exemple/bibliotheque/Livre.java
```

<p class="res">Résultat</p>

```text
On branch main
You have unmerged paths.
  (fix conflicts and run "git commit")
  (use "git merge --abort" to abort the merge)

Unmerged paths:
  (use "git add <file>..." to mark resolution)
	both modified:   src/main/java/fr/exemple/bibliotheque/Livre.java

no changes added to commit (use "git add" and/or "git commit -a")
    /** Le titre et l'auteur, pour l'affichage. */
    public String fiche() {
<<<<<<< HEAD
        return titre + ", de " + auteur;
=======
        return titre.toUpperCase() + " (" + auteur + ")";
>>>>>>> fiche-majuscules
    }
```

`git status` dit qu'on est au milieu d'une fusion, et que `Livre.java` est modifié des deux côtés (*both modified*). Dans le fichier, Git a mis les deux versions de la ligne, entre trois marqueurs :

| Marqueur | Sens |
|---|---|
| `<<<<<<< HEAD` | début de **votre** version (la branche courante, `main`) |
| `=======` | séparation |
| `>>>>>>> fiche-majuscules` | fin de la version de **l'autre** branche |

## Résoudre

Résoudre, c'est **écrire la bonne version** à la place des marqueurs : l'une, l'autre, ou un mélange des deux. Ici, on garde les deux idées, le titre en majuscules et la présentation « titre, de auteur ». On enlève les marqueurs, on indexe le fichier pour dire « résolu », et l'on termine la fusion :

```bash
sed -n '6,9p' src/main/java/fr/exemple/bibliotheque/Livre.java
git add src/main/java/fr/exemple/bibliotheque/Livre.java
git commit --no-edit
git log --oneline --graph -4
```

<p class="res">Résultat</p>

```text
    /** Le titre et l'auteur, pour l'affichage. */
    public String fiche() {
        return titre.toUpperCase() + ", de " + auteur;
    }
[main fe26db0] Merge branch 'fiche-majuscules'
*   fe26db0 Merge branch 'fiche-majuscules'
|\  
| * 9b01bf5 Fiche : titre en majuscules
* | 6eb4b1d Fiche : « titre, de auteur »
|/  
*   15538f0 Merge branch 'emprunts'
|\
```

`git commit --no-edit` crée le commit de fusion avec le message proposé par Git. Le graphe montre les deux lignes réunies.

```bash
git branch -d fiche-majuscules
```

<p class="res">Résultat</p>

```text
Deleted branch fiche-majuscules (was 9b01bf5).
```

<div class="box piege" markdown="1">
Piège : valider des marqueurs de conflit

Si vous lancez `git add` sans avoir retiré **tous** les marqueurs, Git vous croit sur parole : les lignes `<<<<<<<` partent dans le commit, et le programme ne compile plus. Cherchez `<<<<<<<` dans le fichier avant le `git add`. Et si la fusion vous dépasse, `git merge --abort` remet tout comme avant la fusion.
</div>

<div class="box tp" markdown="1">
TP guidé 4 — Provoquer et résoudre un conflit

1. Reproduisez les deux changements sur la même ligne, puis lancez la fusion.
2. Ouvrez `Livre.java` dans votre éditeur, repérez les trois marqueurs, et écrivez la version mélangée.
3. `git add`, `git commit --no-edit`, puis lisez le graphe.
4. Recommencez avec deux nouvelles branches, mais terminez cette fois par `git merge --abort`. Que montre `git status` ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Deux branches modifient deux méthodes différentes du même fichier. Y a-t-il un conflit ?
2. ★★ Pendant un conflit, que signifient `HEAD` et le nom de branche après `>>>>>>>` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Trois façons de résoudre

Reprenez le conflit de ce chapitre, trois fois : gardez d'abord votre version, puis celle de l'autre branche, puis un mélange. Pour chaque cas, écrivez le résultat de `fiche()` pour le livre *Germinal* d'*Émile Zola*.
</div>

<div class="box retenir" markdown="1">
À retenir

- Conflit = la même ligne modifiée différemment des deux côtés ; Git s'arrête et demande.
- Marqueurs : `<<<<<<< HEAD` (votre version), `=======`, `>>>>>>> branche` (l'autre).
- Résoudre : écrire la bonne version, retirer les marqueurs, `git add`, `git commit`.
- `git merge --abort` pour tout annuler.
</div>

# Travailler à plusieurs : dépôt distant, push et pull {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- relier un dépôt à un **dépôt distant**, et y pousser son travail ;
- cloner un dépôt existant ;
- récupérer le travail des autres ;
- comprendre un `push` refusé, et le régler avec `pull --rebase` ;
- marquer une version avec une étiquette.
</div>

<div class="box clair" markdown="1">
En clair

Chacun a son propre dépôt complet, sur sa machine. Pour travailler ensemble, on passe par un **dépôt distant** commun, en général sur GitHub ou GitLab : on y **pousse** (*push*) ses commits, et l'on y **tire** (*pull*) ceux des autres. Pour que ce livre reste exécutable sans compte ni Internet, le dépôt distant est ici un simple dossier, `depot-central.git` ; avec GitHub, seule l'adresse change.
</div>

## Le dépôt central

```bash
git init --bare depot-central.git
cd bibliotheque
git remote add origin ../depot-central.git
git push -u origin main
git remote -v
```

<p class="res">Résultat</p>

```text
Initialized empty Git repository in ~/depot-central.git/
branch 'main' set up to track 'origin/main'.
To ../depot-central.git
 * [new branch]      main -> main
origin	../depot-central.git (fetch)
origin	../depot-central.git (push)
```

`git init --bare` crée un dépôt **sans copie de travail** : juste l'historique, comme sur un serveur. `git remote add origin …` donne à Awa un raccourci, `origin`, vers ce dépôt (c'est le nom habituel du dépôt distant principal). `git push -u origin main` y envoie la branche `main`, et `-u` mémorise le lien : désormais, `git push` et `git pull` sans arguments sauront où aller.

<div class="box clair" markdown="1">
Avec GitHub

On crée le dépôt vide sur le site, qui donne son adresse, par exemple `https://github.com/awa/bibliotheque.git`. La commande devient `git remote add origin https://github.com/awa/bibliotheque.git`, puis `git push -u origin main` ; Git demande alors de s'identifier (sous Windows, une fenêtre de connexion à GitHub s'ouvre). Tout le reste du chapitre est identique (non exécuté pour ce livre).
</div>

## Koffi rejoint le projet

Koffi récupère tout le projet, historique compris, avec `git clone`. Il règle son identité **dans ce dépôt seulement** (sans `--global`) :

```bash
git clone depot-central.git koffi
cd koffi
git config user.name "Koffi Yao"
git config user.email "koffi@exemple.fr"
git log --oneline -3
```

<p class="res">Résultat</p>

```text
Cloning into 'koffi'...
done.
fe26db0 Merge branch 'fiche-majuscules'
6eb4b1d Fiche : « titre, de auteur »
9b01bf5 Fiche : titre en majuscules
```

Il ajoute la classe `Membre`, valide et pousse :

```bash
cd koffi
git add .
git commit -m "Membre : une personne inscrite"
git push
```

<p class="res">Résultat</p>

```text
[main 0b89e20] Membre : une personne inscrite
 1 file changed, 5 insertions(+)
 create mode 100644 src/main/java/fr/exemple/bibliotheque/Membre.java
To ~/depot-central.git
   fe26db0..0b89e20  main -> main
```

`fe26db0..0b89e20 main -> main` : la branche `main` du dépôt central est passée du commit `fe26db0` au commit `0b89e20` de Koffi.

## Awa récupère le travail de Koffi

```bash
cd bibliotheque
git pull
git log --oneline -3
```

<p class="res">Résultat</p>

```text
From ../depot-central
   fe26db0..0b89e20  main       -> origin/main
Updating fe26db0..0b89e20
Fast-forward
 src/main/java/fr/exemple/bibliotheque/Membre.java | 5 +++++
 1 file changed, 5 insertions(+)
 create mode 100644 src/main/java/fr/exemple/bibliotheque/Membre.java
0b89e20 Membre : une personne inscrite
fe26db0 Merge branch 'fiche-majuscules'
6eb4b1d Fiche : « titre, de auteur »
```

`git pull` fait deux choses : il **télécharge** les nouveaux commits (`From ../depot-central`), puis les **fusionne** dans la branche courante ; ici, une fusion rapide. Le commit de Koffi est maintenant dans l'historique d'Awa.

## Le push refusé

Les deux travaillent en même temps. Koffi complète le `README` et pousse ; Awa, de son côté, ajoute une recherche au catalogue et valide, sans avoir récupéré le commit de Koffi :

```bash
cd koffi
printf 'Contributeurs : Awa Koné, Koffi Yao.\n' >> README.md
git commit -qam "README : contributeurs"
git push -q
git log --oneline -1
cd ../bibliotheque
git commit -qam "Catalogue : recherche par auteur"
git log --oneline -1
```

<p class="res">Résultat</p>

```text
6dd5f21 README : contributeurs
ca6cc6f Catalogue : recherche par auteur
```

```bash
git push
```

<p class="res">Résultat</p>

```text
To ../depot-central.git
 ! [rejected]        main -> main (fetch first)
error: failed to push some refs to '../depot-central.git'
hint: Updates were rejected because the remote contains work that you do not
hint: have locally. This is usually caused by another repository pushing to
hint: the same ref. If you want to integrate the remote changes, use
hint: 'git pull' before pushing again.
hint: See the 'Note about fast-forwards' in 'git push --help' for details.
```

Le push d'Awa est **refusé** (*rejected*) : le dépôt central contient un commit qu'elle n'a pas (celui de Koffi). Si Git acceptait, le commit de Koffi serait écrasé. Le message le dit : il faut d'abord intégrer le travail distant.

## `pull --rebase`

On pourrait faire un `git pull` ordinaire, qui créerait un commit de fusion. Pour un historique plus lisible, on préfère souvent **rejouer** son commit par-dessus celui de Koffi : c'est `git pull --rebase`.

```bash
git pull --rebase
git push
git log --oneline --graph -4
```

<p class="res">Résultat</p>

```text
From ../depot-central
   0b89e20..6dd5f21  main       -> origin/main
Successfully rebased and updated refs/heads/main.
To ../depot-central.git
   6dd5f21..6cebcf1  main -> main
* 6cebcf1 Catalogue : recherche par auteur
* 6dd5f21 README : contributeurs
* 0b89e20 Membre : une personne inscrite
*   fe26db0 Merge branch 'fiche-majuscules'
|\
```

L'historique est une ligne droite : le commit d'Awa vient **après** celui de Koffi. Remarquez son identifiant : il était `ca6cc6f`, il est devenu `6cebcf1`. Rejouer un commit en crée un **nouveau** (son parent a changé, donc son identifiant aussi). Le push passe ensuite sans problème.

<div class="box piege" markdown="1">
Piège : ne pas réécrire un historique déjà partagé

Rebaser ses **propres** commits pas encore poussés est sans danger. Rebaser des commits que d'autres ont déjà récupérés, puis forcer le push (`git push --force`), remplace leur historique par un autre : leurs prochains `pull` tournent au casse-tête, et du travail peut se perdre. Règle simple : on ne force jamais un push sur une branche partagée comme `main`.
</div>

## Marquer une version

Une **étiquette** (*tag*) donne un nom fixe à un commit, typiquement une version livrée :

```bash
git tag -a v1.0 -m "Première version de la bibliothèque"
git push origin v1.0
git tag
```

<p class="res">Résultat</p>

```text
To ../depot-central.git
 * [new tag]         v1.0 -> v1.0
v1.0
```

`git tag -a` crée une étiquette annotée (avec un message et un auteur). Les étiquettes ne partent pas avec un simple `git push` : on les pousse nommément.

<div class="box tp" markdown="1">
TP guidé 5 — À deux sur une machine

1. Créez `depot-central.git`, reliez-y votre dépôt et poussez `main`.
2. Clonez-le dans un dossier `koffi`, réglez une autre identité **sans** `--global`, faites un commit et poussez.
3. Revenez dans votre dépôt, faites un commit, essayez de pousser : lisez le refus. Réglez-le avec `git pull --rebase`, puis poussez.
4. Si vous avez un compte GitHub, refaites l'étape 1 avec un vrai dépôt GitHub.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre `git clone` et `git pull` ?
2. ★ Pourquoi le push d'Awa a-t-il été refusé ? Qu'aurait-il fallu faire avant ?
3. ★★ Combien de commits chaque personne a-t-elle faits dans le dépôt ? (Indice : `git shortlog`.)
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★★ — Un conflit à distance

Reprenez le TP 5, mais faites modifier par Awa et Koffi **la même ligne** du `README`. Que se passe-t-il au `git pull --rebase` ? Résolvez le conflit (le chapitre 4 s'applique), puis terminez le rebasage avec `git rebase --continue`.
</div>

<div class="box retenir" markdown="1">
À retenir

- `git remote add origin adresse`, `git push -u origin main` : publier ; `git clone adresse` : récupérer un projet.
- `git pull` = télécharger + fusionner ; `git pull --rebase` = télécharger + rejouer ses commits par-dessus.
- Un push refusé n'est pas grave : récupérer d'abord, pousser ensuite. Jamais de `--force` sur `main`.
- `git tag -a v1.0 -m "…"`, puis `git push origin v1.0`.
</div>

# IntelliJ IDEA : ouvrir, écrire, exécuter, déboguer {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- installer IntelliJ IDEA et ouvrir un projet Maven ;
- s'orienter dans la fenêtre : projet, éditeur, fenêtres d'outils ;
- écrire plus vite avec la complétion et les corrections ;
- exécuter et déboguer un test ;
- retrouver n'importe quelle action avec un seul raccourci.
</div>

<div class="box clair" markdown="1">
En clair

On peut écrire du Java dans le Bloc-notes et compiler en ligne de commande. Un **IDE** (*environnement de développement intégré*) fait tout cela dans une seule fenêtre, et bien plus : il signale les erreurs pendant la frappe, complète le code, renomme une classe partout à la fois, exécute les tests et arrête le programme où l'on veut pour l'observer. IntelliJ IDEA, de JetBrains, est l'IDE Java le plus utilisé ; son édition gratuite suffit pour toute la série.
</div>

<div class="box piege" markdown="1">
Ce qui a été vérifié dans ce chapitre

IntelliJ IDEA ne se pilote pas en ligne de commande : ce chapitre et le suivant n'ont donc pas de blocs **Résultat**. Les **raccourcis et les noms des actions** des tableaux ont été lus par un programme dans les fichiers d'IntelliJ IDEA 2025.3.2 (`verifier_raccourcis.py`). Les descriptions des fenêtres et des menus, elles, n'ont pas été vérifiées écran par écran : d'une version à l'autre, un menu peut changer de place. D'où la règle d'or de la section suivante.
</div>

## La règle d'or : Find Action

Un seul raccourci à retenir : **`Ctrl + Maj + A`** (*Find Action*). Il ouvre une zone de recherche où l'on tape le **nom** d'une action en anglais (`commit`, `rename`, `reformat`) ; IntelliJ propose l'action et rappelle son raccourci. Si un menu a changé de place, ou si vous avez oublié un raccourci, c'est par là qu'on passe. C'est pourquoi les tableaux de ce livre donnent, pour chaque action, son nom exact dans IntelliJ.

## Installer et ouvrir un projet

Installez IntelliJ IDEA depuis le site de JetBrains (ou par l'application *JetBrains Toolbox*). Au premier lancement, l'écran d'accueil propose **Open** : choisissez le dossier du projet Maven du tome *Core Java*, `livres/code/bibliotheque`, celui qui contient le fichier `pom.xml`. IntelliJ demande si vous faites confiance au projet (*Trust Project*) : oui, c'est le vôtre. Il lit alors `pom.xml`, télécharge les bibliothèques déclarées et indexe le code ; une barre de progression s'affiche en bas de la fenêtre.

Si IntelliJ ne trouve pas de JDK, il le signale par un bandeau dans l'éditeur, qui propose d'en choisir un ou d'en télécharger un : prenez un **JDK 17**, la version de la série.

## La fenêtre

| Zone | Rôle | Raccourci |
|---|---|---|
| fenêtre **Project** (à gauche) | l'arborescence des fichiers | `Alt + 1` |
| l'**éditeur** (au centre) | un onglet par fichier ouvert | — |
| fenêtres d'outils (bords) | Maven, Terminal, Run, Debug, Git… | `Alt + F12` pour le terminal |

Dans *Project*, ouvrez `src/main/java/bibliotheque/service/ServiceEmprunt.java`. Les classes de production sont sous `src/main/java`, les tests sous `src/test/java` : c'est la convention de Maven, qu'IntelliJ reconnaît en colorant ces dossiers différemment.

## Écrire plus vite

Trois raccourcis font l'essentiel du travail :

- **`Ctrl + Espace`** complète : tapez `livre.` et IntelliJ propose les méthodes du livre ;
- **`Alt + Entrée`** propose une correction là où IntelliJ souligne une erreur ou un avertissement : importer une classe, créer une méthode qui manque, ajouter un `throws`… C'est le raccourci le plus utile d'IntelliJ ;
- **`Alt + Inser`** génère du code : constructeur, accesseurs, `equals` et `hashCode`.

Pour naviguer : `Ctrl + N` ouvre une classe par son nom, `Ctrl + B` va à la déclaration de ce qui est sous le curseur, `Alt + F7` trouve toutes ses utilisations. Pour modifier sans casser : `Maj + F6` **renomme** une variable, une méthode ou une classe **partout** dans le projet, et `Ctrl + Alt + M` extrait une méthode du code sélectionné.

## Exécuter et déboguer un test

Ouvrez `src/test/java/bibliotheque/service/ServiceEmpruntTest.java`. Dans la marge, à gauche de la classe et de chaque méthode `@Test`, une **flèche verte** lance le test. Lancez la classe entière : la fenêtre *Run* s'ouvre en bas et affiche les 8 tests de la classe, en vert s'ils passent. (Exécutés avec Maven pour ce livre, les 12 tests du projet passent.)

Pour **déboguer**, on pose un **point d'arrêt** : un clic dans la marge, ou `Ctrl + F8`, sur une ligne de `ServiceEmprunt`, par exemple dans la méthode qui enregistre un emprunt. Lancez ensuite le test en mode débogage (la flèche verte, puis *Debug*). L'exécution s'arrête sur la ligne marquée ; la fenêtre *Debug* montre la valeur de chaque variable. Avancez ligne par ligne avec `F8`, entrez dans une méthode avec `F7`, reprenez l'exécution avec `F9`.

## Les raccourcis du chapitre

*Lu dans IntelliJ IDEA 2025.3.2 (build 253.30387.90), jeu de raccourcis par défaut sous Windows.*

| Action | Nom dans IntelliJ | Raccourci |
|---|---|---|
| chercher une action par son nom | Find Action… | `Ctrl + Maj + A` |
| ouvrir une classe | Go to Class… | `Ctrl + N` |
| ouvrir un fichier | Go to File… | `Ctrl + Maj + N` |
| fichiers récents | Recent Files | `Ctrl + E` |
| fenêtre du projet | — | `Alt + 1` |
| terminal | — | `Alt + F12` |
| réglages | — | `Ctrl + Alt + S` |
| compléter le code | Code Completion › Basic | `Ctrl + Espace` |
| corrections et propositions | Show Context Actions | `Alt + Entrée` |
| générer (constructeur, getters, equals…) | Generate… | `Alt + Inser` |
| remettre en forme | Reformat Code | `Ctrl + Alt + L` |
| commenter / décommenter | Comment with Line Comment | `Ctrl + /` |
| aller à la déclaration | Go to Declaration or Usages | `Ctrl + B` |
| trouver les utilisations | Find Usages | `Alt + F7` |
| renommer partout | Rename… | `Maj + F6` |
| extraire une méthode | Extract Method… | `Ctrl + Alt + M` |
| exécuter | — | `Maj + F10` |
| déboguer | — | `Maj + F9` |
| point d'arrêt | Toggle Line Breakpoint | `Ctrl + F8` |
| pas à pas (ligne suivante) | Step Over | `F8` |
| entrer dans la méthode | Step Into | `F7` |
| reprendre l'exécution | Resume Program | `F9` |

Un tiret : le nom de l'action n'a pas été trouvé dans les fichiers d'IntelliJ ; ces actions se lancent par leur fenêtre ou leur bouton (la flèche verte pour exécuter, l'onglet *Project* pour la fenêtre du projet).

<div class="box tp" markdown="1">
TP guidé 6 — Prise en main

1. Ouvrez le projet du tome 1 dans IntelliJ, attendez la fin de l'indexation, puis lancez tous les tests de `ServiceEmpruntTest`.
2. Dans `ServiceEmprunt`, renommez une variable locale avec `Maj + F6` : toutes ses utilisations changent.
3. Posez un point d'arrêt dans `ServiceEmprunt`, déboguez un test, et lisez les variables. Avancez avec `F8`.
4. Avec `Ctrl + Maj + A`, cherchez « reformat » : quel raccourci IntelliJ affiche-t-il ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quel raccourci retrouve toutes les autres actions ?
2. ★ Quelle différence entre renommer avec `Maj + F6` et avec « Rechercher / remplacer » ?
3. ★★ Pendant un débogage, quelle différence entre `F8` et `F7` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★ — Une journée sans souris

Pendant une séance de travail, n'utilisez la souris que si aucun raccourci du tableau ne convient. À la fin, notez les trois actions pour lesquelles vous avez dû chercher, et retrouvez-les avec `Ctrl + Maj + A`.
</div>

<div class="box retenir" markdown="1">
À retenir

- `Ctrl + Maj + A` (*Find Action*) retrouve n'importe quelle action par son nom.
- Open sur le dossier qui contient `pom.xml` : IntelliJ importe le projet Maven.
- `Ctrl + Espace` compléter, `Alt + Entrée` corriger, `Maj + F6` renommer partout.
- Flèche verte pour exécuter un test ; `Ctrl + F8`, puis `F8`, `F7`, `F9` pour déboguer.
</div>

# Git dans IntelliJ IDEA {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- faire depuis IntelliJ ce que les chapitres 1 à 5 ont fait en ligne de commande ;
- valider, pousser, récupérer, changer de branche ;
- résoudre un conflit avec l'outil de fusion ;
- savoir quoi versionner du dossier `.idea`.
</div>

<div class="box clair" markdown="1">
En clair

IntelliJ ne remplace pas Git : il l'appelle pour vous, avec des fenêtres à la place des commandes. Tout ce que vous avez appris reste vrai, et c'est ce qui permet de comprendre ce que fait chaque bouton. En cas de doute, le terminal intégré (`Alt + F12`) est toujours là.
</div>

## Les actions Git et leurs raccourcis

*Lu dans IntelliJ IDEA 2025.3.2 (build 253.30387.90), jeu de raccourcis par défaut sous Windows.*

| Action | Nom dans IntelliJ | Raccourci |
|---|---|---|
| valider (commit) | Commit… | `Ctrl + K` |
| pousser (push) | Push… | `Ctrl + Maj + K` |
| mettre à jour (pull) | Update Project | `Ctrl + T` |
| branches | Branches… | `` Ctrl + Maj + ` `` |
| fenêtre Commit | — | `Alt + 0` |
| fenêtre Git (historique) | — | `Alt + 9` |
| menu Git rapide | VCS Operations Popup… | `` Alt + ` `` |

## Valider : `Ctrl + K`

La fenêtre **Commit** (`Alt + 0`) liste les fichiers modifiés, comme `git status`. On coche ceux qui iront dans le commit (c'est l'index), on écrit le message, puis on valide. Un double-clic sur un fichier ouvre la **comparaison** avant / après, côte à côte : le `git diff` du chapitre 1, en plus lisible. IntelliJ peut aussi lancer des vérifications avant le commit, comme la remise en forme du code.

## Pousser et mettre à jour : `Ctrl + Maj + K`, `Ctrl + T`

*Push* montre les commits qui vont partir, puis les envoie. *Update Project* récupère le travail des autres : IntelliJ demande s'il doit **fusionner** ou **rebaser** (les deux options du chapitre 5) ; le rebasage donne l'historique en ligne droite.

## Les branches : `` Ctrl + Maj + ` ``

La fenêtre *Branches* liste les branches locales et distantes. On y crée une branche, on en change, on fusionne une branche dans la branche courante : les commandes du chapitre 3. Le nom de la branche courante est aussi affiché dans la barre du haut de la fenêtre, d'où l'on peut ouvrir la même liste.

## L'historique : `Alt + 9`

La fenêtre **Git** affiche le graphe des commits, comme `git log --graph`, avec un filtre par branche, par auteur, par date ou par fichier. Un clic sur un commit montre ses fichiers et leurs différences. Dans l'éditeur, un clic droit dans la marge des numéros de ligne propose d'afficher, pour chaque ligne, son auteur et son commit : c'est le `git blame` du chapitre 2.

## Résoudre un conflit

Quand une fusion ou un rebasage s'arrête sur un conflit, IntelliJ ouvre la liste des fichiers en conflit, avec pour chacun le choix de garder votre version, celle de l'autre branche, ou de **fusionner** à la main. La fusion à la main se fait dans une fenêtre à **trois volets** : votre version à gauche, l'autre à droite, et au centre le résultat, que l'on construit en acceptant les changements de chaque côté, ou en le modifiant directement. À la fin, IntelliJ fait lui-même le `git add` ; il ne reste qu'à valider.

## Le dossier `.idea`

À l'ouverture, IntelliJ crée un dossier `.idea` (et parfois des fichiers `*.iml`) : la configuration du projet dans l'IDE. Une partie est **personnelle** (la disposition des fenêtres, les fichiers ouverts), une partie peut être **partagée** (le style de code, les configurations d'exécution).

<div class="box piege" markdown="1">
Piège : versionner la configuration personnelle

Le fichier `.idea/workspace.xml` change à chaque clic : versionné, il crée des conflits sans intérêt à chaque fusion. Pour débuter, le plus simple est d'ignorer tout le dossier `.idea` et les `*.iml` dans `.gitignore` : un projet Maven se rouvre sans eux, puisque tout est dans `pom.xml`. Les équipes qui partagent des réglages versionnent certains fichiers de `.idea` et ignorent les autres ; la documentation de JetBrains en donne la liste.
</div>

<div class="box tp" markdown="1">
TP guidé 7 — Le chapitre 5, dans IntelliJ

1. Ouvrez votre dépôt `~/atelier/bibliotheque` dans IntelliJ (**Open**, sur le dossier). IntelliJ reconnaît le dépôt Git.
2. Modifiez `Catalogue.java`, ouvrez la comparaison dans la fenêtre *Commit*, puis validez avec `Ctrl + K` et poussez avec `Ctrl + Maj + K`.
3. Dans le dossier `koffi`, faites un commit en ligne de commande et poussez-le. Revenez dans IntelliJ et récupérez-le avec `Ctrl + T`, en choisissant le rebasage.
4. Affichez le graphe avec `Alt + 9`, puis l'auteur de chaque ligne de `Livre.java`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle commande Git correspond à chacune de ces actions : *Commit*, *Push*, *Update Project*, cocher un fichier dans la fenêtre *Commit* ?
2. ★★ Pourquoi ignorer `.idea/workspace.xml` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★ — Un conflit dans l'outil de fusion

Reproduisez le conflit du chapitre 4, mais lancez la fusion depuis IntelliJ (fenêtre *Branches*, fusionner `fiche-majuscules` dans `main`). Résolvez-le dans la fenêtre à trois volets, puis vérifiez en ligne de commande, avec `git log --oneline --graph`, que le résultat est le même qu'au chapitre 4.
</div>

<div class="box retenir" markdown="1">
À retenir

- `Ctrl + K` valider, `Ctrl + Maj + K` pousser, `Ctrl + T` mettre à jour, `` Ctrl + Maj + ` `` branches, `Alt + 9` historique.
- IntelliJ appelle Git : ce que vous savez en ligne de commande explique chaque bouton.
- Conflits : la fenêtre à trois volets, votre version, le résultat, l'autre version.
- `.idea/` et `*.iml` dans `.gitignore`, au moins pour commencer.
</div>

# Projet de synthèse : une fonctionnalité, du début à la fin {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- enchaîner tout le livre dans le déroulé réel d'une équipe ;
- pousser une branche de fonctionnalité ;
- comprendre ce qu'est une *pull request* ;
- fusionner, nettoyer, et livrer une version.
</div>

<div class="box clair" markdown="1">
En clair

Dans une équipe, personne ne valide directement sur `main`. Chaque nouveauté vit sur sa **branche de fonctionnalité** ; on la pousse, on demande une relecture (une *pull request* sur GitHub, une *merge request* sur GitLab) ; une fois acceptée, elle est fusionnée dans `main`, la branche est supprimée, et l'on étiquette la version livrée.
</div>

## 1. Une branche par fonctionnalité

```bash
git switch -c emprunts-du-membre
cat >> src/main/java/fr/exemple/bibliotheque/Emprunt.java <<'FIN'

// À faire : la liste des emprunts d'un membre.
FIN
git commit -qam "Emprunt : note pour la suite"
git push -u origin emprunts-du-membre
```

<p class="res">Résultat</p>

```text
Switched to a new branch 'emprunts-du-membre'
branch 'emprunts-du-membre' set up to track 'origin/emprunts-du-membre'.
To ../depot-central.git
 * [new branch]      emprunts-du-membre -> emprunts-du-membre
```

La branche est poussée dès le premier commit, avec `-u` : elle est sauvegardée sur le dépôt central, et les autres peuvent la voir.

## 2. La relecture

Sur GitHub, après ce push, un bandeau propose **Compare & pull request**. La *pull request* présente les commits de la branche et leurs différences ; les collègues les commentent ligne par ligne, et l'auteur pousse des corrections sur la même branche, qui s'ajoutent à la demande. Quand la relecture est favorable, un bouton fusionne la branche dans `main`. Avec le dépôt central de ce livre, il n'y a pas de site web : on fait la fusion à la main, comme le ferait le bouton (non exécuté sur GitHub pour ce livre).

## 3. Fusionner dans `main`

```bash
git switch main
git pull -q
git merge --no-ff --no-edit emprunts-du-membre
git push
```

<p class="res">Résultat</p>

```text
Your branch is up to date with 'origin/main'.
Switched to branch 'main'
Merge made by the 'ort' strategy.
 src/main/java/fr/exemple/bibliotheque/Emprunt.java | 2 ++
 1 file changed, 2 insertions(+)
To ../depot-central.git
   6cebcf1..4473574  main -> main
```

On récupère d'abord la dernière version de `main` (`git pull`), puis on fusionne avec `--no-ff` : Git crée un commit de fusion même si une fusion rapide était possible. L'historique garde ainsi la trace de la fonctionnalité, comme une parenthèse : c'est aussi ce que fait par défaut le bouton de GitHub.

## 4. Nettoyer

```bash
git branch -d emprunts-du-membre
git push origin --delete emprunts-du-membre
git branch -a
```

<p class="res">Résultat</p>

```text
Deleted branch emprunts-du-membre (was 05e7ad2).
To ../depot-central.git
 - [deleted]         emprunts-du-membre
* main
  remotes/origin/main
```

La branche est supprimée localement (`git branch -d`) **et** sur le dépôt central (`git push origin --delete`). `git branch -a` liste aussi les branches distantes connues : il ne reste que `main`.

## 5. Livrer

```bash
git tag -a v1.1 -m "Recherche par auteur et emprunts"
git push origin v1.1
git log --oneline --graph --decorate -8
```

<p class="res">Résultat</p>

```text
To ../depot-central.git
 * [new tag]         v1.1 -> v1.1
*   4473574 (HEAD -> main, tag: v1.1, origin/main) Merge branch 'emprunts-du-membre'
|\  
| * 05e7ad2 Emprunt : note pour la suite
|/  
* 6cebcf1 (tag: v1.0) Catalogue : recherche par auteur
* 6dd5f21 README : contributeurs
* 0b89e20 Membre : une personne inscrite
*   fe26db0 Merge branch 'fiche-majuscules'
|\  
| * 9b01bf5 Fiche : titre en majuscules
* | 6eb4b1d Fiche : « titre, de auteur »
|/
```

Le graphe final raconte tout le livre : les fusions des chapitres 3 et 4, le travail de Koffi et d'Awa du chapitre 5, la version `v1.0`, et la fonctionnalité qui forme une parenthèse avant `v1.1`. `--decorate` affiche les étiquettes et les branches : `HEAD -> main` (où vous êtes), `origin/main` (où en est le dépôt central), les deux versions.

<div class="box piege" markdown="1">
Piège : une branche qui vit trop longtemps

Plus une branche reste longtemps à l'écart de `main`, plus elle s'en éloigne, et plus la fusion finale produit de conflits. Gardez des branches **courtes** (quelques jours), et récupérez régulièrement `main` dans votre branche si elle doit durer.
</div>

<div class="box tp" markdown="1">
TP guidé 8 — Le cycle complet

1. Créez une branche de fonctionnalité, faites deux commits, poussez-la.
2. Si vous avez un compte GitHub, ouvrez une *pull request* et fusionnez-la avec le bouton ; sinon, fusionnez avec `--no-ff` comme ci-dessus.
3. Supprimez la branche, ici et sur le dépôt distant, puis étiquetez la version et poussez l'étiquette.
4. Refaites le cycle entièrement dans IntelliJ, avec les raccourcis du chapitre 7.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi ne pas valider directement sur `main` dans une équipe ?
2. ★★ Quelle différence, dans le graphe, entre `git merge` et `git merge --no-ff` quand une fusion rapide est possible ?
</div>

<div class="box projet" markdown="1">
Mini-projet 8 ★★★ — Votre premier projet sur GitHub

Créez un compte GitHub, un dépôt `bibliotheque`, et publiez-y votre dépôt d'atelier avec ses étiquettes. Rédigez un `README.md` qui explique le projet. Puis lisez le livre suivant, *Core Java*, en versionnant votre code au fil des chapitres : un commit par exercice réussi.
</div>

<div class="box retenir" markdown="1">
À retenir

- Branche de fonctionnalité → push → relecture (*pull request*) → fusion `--no-ff` → suppression de la branche → étiquette.
- `git push -u origin branche` pour publier une branche, `git push origin --delete branche` pour la supprimer.
- `git log --oneline --graph --decorate` : l'historique, ses branches et ses versions.
- Branches courtes, `main` toujours en état de marche.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés marqués d'une commande ont été exécutés comme le reste du livre, et le résultat est la sortie réelle. Les autres sont des réponses rédigées ; celles marquées « non exécuté » décrivent un comportement qui n'a pas été vérifié pour ce livre.

## Chapitre 0

**Exercice 1** — Git est le programme qui gère l'historique, sur votre machine, sans Internet. GitHub est un site qui héberge des dépôts Git pour les partager et collaborer ; on peut utiliser Git sans GitHub, pas l'inverse.

**Exercice 2** — Dans le fichier `.gitconfig` de votre dossier personnel (`C:\Users\<vous>\.gitconfig` sous Windows).

**Exercice 3** — `true`, réglé par Git pour Windows dans son fichier de configuration **système** :

```bash
git config --show-origin core.autocrlf
```

<p class="res">Résultat</p>

```text
file:C:/Program Files/Git/etc/gitconfig	true
```

**Mini-projet 0** — Réponse personnelle. Deux problèmes que Git règle : on ne sait plus quelle copie est la bonne, ni ce qui a changé entre deux copies (Git garde chaque version avec un message, et `git diff` montre les changements) ; et l'on ne peut pas fusionner proprement le travail de deux personnes sur le même fichier (Git fusionne, et signale les conflits).

## Chapitre 1

**Exercice 1** — Copie de travail (vous modifiez) → `git add` → index → `git commit` → historique.

**Exercice 2** — `-a` n'indexe que les fichiers **déjà suivis** ; un fichier nouveau doit d'abord être ajouté avec `git add`.

**Exercice 3**

```bash
git show --stat HEAD
```

<p class="res">Résultat</p>

```text
commit 348af64bd52f70750558c0d26b1b3ad9684d57bc
Author: Awa Koné <awa@exemple.fr>
Date:   Thu Dec 10 09:09:00 2026 +0100

    Livre : ajoute la fiche d'affichage

 src/main/java/fr/exemple/bibliotheque/Livre.java | 5 +++++
 1 file changed, 5 insertions(+)
```

**Mini-projet 1** — Un commit par jour, par exemple `git commit -am "Jour 3 : les branches"` ; `git log --oneline` affiche alors une ligne par jour, la plus récente en haut (non exécuté).

## Chapitre 2

**Exercice 1** — (a) `git restore fichier` ; (b) `git restore --staged fichier` ; (c) `git revert identifiant`.

**Exercice 2** — `target/` se refabrique entièrement à partir du code : le versionner alourdirait le dépôt et créerait des conflits à chaque compilation.

**Exercice 3** — Chaque ligne, avec son commit, son auteur et sa date. Le `^` devant `9403feb` signale le tout premier commit :

```bash
git blame src/main/java/fr/exemple/bibliotheque/Livre.java
```

<p class="res">Résultat</p>

```text
^9403feb (Awa Koné 2026-12-10 09:07:00 +0100  1) package fr.exemple.bibliotheque;
^9403feb (Awa Koné 2026-12-10 09:07:00 +0100  2) 
^9403feb (Awa Koné 2026-12-10 09:07:00 +0100  3) /** Un livre du catalogue. */
^9403feb (Awa Koné 2026-12-10 09:07:00 +0100  4) public record Livre(String isbn, String titre, String auteur) {
348af64b (Awa Koné 2026-12-10 09:09:00 +0100  5) 
348af64b (Awa Koné 2026-12-10 09:09:00 +0100  6)     /** Le titre et l'auteur, pour l'affichage. */
348af64b (Awa Koné 2026-12-10 09:09:00 +0100  7)     public String fiche() {
348af64b (Awa Koné 2026-12-10 09:09:00 +0100  8)         return titre + " (" + auteur + ")";
348af64b (Awa Koné 2026-12-10 09:09:00 +0100  9)     }
^9403feb (Awa Koné 2026-12-10 09:07:00 +0100 10) }
```

**Mini-projet 2**

```text
# fichiers compilés : refabriqués par Maven
target/
# configuration d'IntelliJ : personnelle (chapitre 7)
.idea/
*.iml
# secrets : jamais dans Git
.env
```

`src/`, `pom.xml` et `README.md`, écrits à la main, sont versionnés. Un secret déjà validé reste dans l'historique même après suppression du fichier : il faut alors changer le mot de passe.

## Chapitre 3

**Exercice 1** — Fusion rapide : la branche courante n'a pas bougé depuis la création de l'autre, Git avance simplement l'étiquette, sans nouveau commit. Commit de fusion : les deux branches ont avancé, Git crée un commit à deux parents qui réunit les deux histoires.

**Exercice 2** — Ils restent dans l'historique de `main`, puisqu'ils y ont été fusionnés ; seule l'étiquette de la branche disparaît. C'est pourquoi `git branch -d` refuse de supprimer une branche **non** fusionnée (il faut alors `-D`, et ses commits deviennent inaccessibles).

**Mini-projet 3** — La première fusion est rapide ; les deux suivantes créent chacune un commit de fusion, puisque `main` a avancé entre-temps. Le graphe montre trois commits de fonctionnalité, dont deux rattachés à `main` par des commits de fusion (non exécuté).

## Chapitre 4

**Exercice 1** — En général non : Git fusionne seul des modifications qui touchent des lignes différentes et éloignées. Un conflit n'apparaît que si les modifications portent sur les mêmes lignes, ou sur des lignes voisines.

**Exercice 2** — `HEAD` désigne la branche courante (celle dans laquelle on fusionne, ici `main`) ; le nom après `>>>>>>>` est la branche que l'on fusionne.

**Mini-projet 4** — Votre version (`main`) : `Germinal, de Émile Zola`. L'autre branche : `GERMINAL (Émile Zola)`. Le mélange du chapitre : `GERMINAL, de Émile Zola` (non exécuté).

## Chapitre 5

**Exercice 1** — `git clone` crée une copie complète d'un dépôt distant, une seule fois, au début. `git pull` récupère ensuite les nouveaux commits dans un dépôt déjà cloné.

**Exercice 2** — Le dépôt central contenait le commit de Koffi, absent du dépôt d'Awa ; accepter son push l'aurait effacé. Il aurait fallu faire `git pull` (ou `git pull --rebase`) avant de pousser.

**Exercice 3**

```bash
git shortlog -sn HEAD
```

<p class="res">Résultat</p>

```text
    14	Awa Koné
     2	Koffi Yao
```

**Mini-projet 5** — `git pull --rebase` s'arrête sur le conflit, au milieu du rebasage. On résout le fichier comme au chapitre 4, on l'indexe avec `git add`, puis `git rebase --continue` termine (sans `git commit`). `git rebase --abort` revient à l'état d'avant (non exécuté).

## Chapitre 6

**Exercice 1** — `Ctrl + Maj + A` (*Find Action*).

**Exercice 2** — `Maj + F6` comprend le code : il renomme **ce symbole-là** et ses utilisations, sans toucher un autre symbole du même nom ni le mot dans un commentaire sans rapport. « Rechercher / remplacer » remplace un texte partout où il apparaît, y compris là où il ne fallait pas.

**Exercice 3** — `F8` (*Step Over*) exécute la ligne courante, appels de méthode compris, et s'arrête à la ligne suivante. `F7` (*Step Into*) entre dans la méthode appelée sur la ligne courante.

**Mini-projet 6** — Réponse personnelle.

## Chapitre 7

**Exercice 1** — *Commit* : `git commit` ; *Push* : `git push` ; *Update Project* : `git pull` (avec fusion ou rebasage) ; cocher un fichier : `git add`.

**Exercice 2** — Il contient l'état personnel de l'IDE (fenêtres, fichiers ouverts) et change à chaque clic : versionné, il produirait des conflits à chaque fusion, sans rien apporter aux autres.

**Mini-projet 7** — Même graphe qu'au chapitre 4 : un commit de fusion à deux parents, avec la ligne résolue. IntelliJ a appelé `git merge`, puis `git add` et `git commit` (non exécuté).

## Chapitre 8

**Exercice 1** — `main` doit rester en état de marche et ne recevoir que du travail relu. Une branche par fonctionnalité isole le travail en cours, permet la relecture et se jette facilement si l'idée est abandonnée.

**Exercice 2** — Avec `git merge`, l'étiquette `main` avance simplement : les commits de la branche se retrouvent en ligne dans `main`, sans trace de la branche. Avec `--no-ff`, un commit de fusion est créé : la branche apparaît comme une parenthèse dans le graphe, comme au chapitre 8.

**Mini-projet 8** — Réponse personnelle : `git remote add origin https://github.com/<vous>/bibliotheque.git`, `git push -u origin main`, puis `git push origin --tags` pour les étiquettes (non exécuté).

# Aide-mémoire : commandes Git et raccourcis d'IntelliJ {.annexe .b}

## Configurer et créer

| Commande | Effet |
|---|---|
| `git config --global user.name "…"`, `user.email "…"` | votre identité |
| `git config --global init.defaultBranch main` | nom de la branche principale |
| `git init`, `git clone adresse` | créer un dépôt, en copier un |

## Le quotidien

| Commande | Effet |
|---|---|
| `git status` (`--short`) | où en est-on ? |
| `git add fichier`, `git add .` | indexer |
| `git commit -m "…"`, `git commit -am "…"` | valider (`-a` : fichiers suivis modifiés) |
| `git diff` | différences pas encore indexées |
| `git log --oneline --graph --all --decorate` | historique |
| `git show identifiant` | détail d'un commit |

## Annuler

| Commande | Effet |
|---|---|
| `git restore fichier` | jeter une modification non indexée |
| `git restore --staged fichier` | sortir un fichier de l'index |
| `git revert identifiant` | annuler un commit par un nouveau commit |
| `git merge --abort`, `git rebase --abort` | abandonner une fusion, un rebasage |

## Branches

| Commande | Effet |
|---|---|
| `git switch -c nom`, `git switch nom` | créer et aller sur une branche, changer de branche |
| `git merge nom` (`--no-ff`) | fusionner dans la branche courante |
| `git branch`, `git branch -a`, `git branch -d nom` | lister, lister aussi les distantes, supprimer |

## Dépôts distants

| Commande | Effet |
|---|---|
| `git remote add origin adresse`, `git remote -v` | déclarer, lister les dépôts distants |
| `git push -u origin branche`, `git push` | publier |
| `git pull`, `git pull --rebase` | récupérer (et fusionner / rejouer) |
| `git push origin --delete branche` | supprimer une branche distante |
| `git tag -a v1.0 -m "…"`, `git push origin v1.0` | étiqueter une version |

## Fichiers spéciaux

| Fichier | Rôle |
|---|---|
| `.gitignore` | ce que Git ne suit pas |
| `.gitattributes` | règles par fichier, dont les fins de ligne (`eol=lf`) |

## Raccourcis d'IntelliJ IDEA

*Lu dans IntelliJ IDEA 2025.3.2 (build 253.30387.90), jeu de raccourcis par défaut sous Windows.*

| Action | Nom dans IntelliJ | Raccourci |
|---|---|---|
| chercher une action par son nom | Find Action… | `Ctrl + Maj + A` |
| ouvrir une classe | Go to Class… | `Ctrl + N` |
| ouvrir un fichier | Go to File… | `Ctrl + Maj + N` |
| fichiers récents | Recent Files | `Ctrl + E` |
| fenêtre du projet | — | `Alt + 1` |
| terminal | — | `Alt + F12` |
| réglages | — | `Ctrl + Alt + S` |
| compléter le code | Code Completion › Basic | `Ctrl + Espace` |
| corrections et propositions | Show Context Actions | `Alt + Entrée` |
| générer (constructeur, getters, equals…) | Generate… | `Alt + Inser` |
| remettre en forme | Reformat Code | `Ctrl + Alt + L` |
| commenter / décommenter | Comment with Line Comment | `Ctrl + /` |
| aller à la déclaration | Go to Declaration or Usages | `Ctrl + B` |
| trouver les utilisations | Find Usages | `Alt + F7` |
| renommer partout | Rename… | `Maj + F6` |
| extraire une méthode | Extract Method… | `Ctrl + Alt + M` |
| exécuter | — | `Maj + F10` |
| déboguer | — | `Maj + F9` |
| point d'arrêt | Toggle Line Breakpoint | `Ctrl + F8` |
| pas à pas (ligne suivante) | Step Over | `F8` |
| entrer dans la méthode | Step Into | `F7` |
| reprendre l'exécution | Resume Program | `F9` |
| valider (commit) | Commit… | `Ctrl + K` |
| pousser (push) | Push… | `Ctrl + Maj + K` |
| mettre à jour (pull) | Update Project | `Ctrl + T` |
| branches | Branches… | `` Ctrl + Maj + ` `` |
| fenêtre Commit | — | `Alt + 0` |
| fenêtre Git (historique) | — | `Alt + 9` |
| menu Git rapide | VCS Operations Popup… | `` Alt + ` `` |

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages et documents suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni jeu de données n'en est repris, et toutes les commandes ont été écrites et exécutées pour ce livre.

| Chapitres | Ouvrage |
|---|---|
| 0 à 5 | Anna Skoulikari, *Learning Git: A Hands-On and Visual Guide to the Basics of Git*, O'Reilly — progression du cours : dépôt, index et commits, branches, fusions, dépôts distants. |
| 2 à 8 | Aske Olsson, Rasmus Voss, *Git Version Control Cookbook*, Packt Publishing — recettes pour l'historique, les fusions, le rebasage, les étiquettes et le travail en équipe. |
| 6, 7 | Duane K. Fields, Stephen Saunders et al., *IntelliJ IDEA in Action*, Manning — organisation de l'IDE, navigation, refactorisation et débogage (édition ancienne : ce livre suit IntelliJ IDEA 2025.3). |
| 6, 7 | *Learn IntelliJ IDEA* (collection *Quick & Easy Learning*, ouvrage collectif) — prise en main de l'IDE. |
| 0 à 8 | Documentation de Git — https://git-scm.com/docs |
| 6, 7 | Documentation d'IntelliJ IDEA — https://www.jetbrains.com/help/idea/ ; raccourcis et noms d'actions lus dans les fichiers d'IntelliJ IDEA 2025.3.2. |
