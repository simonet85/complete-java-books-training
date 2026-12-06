% Linux
<style>
/* propre au tome Linux : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.4pt; line-height: 1.25; }
/* le code très long se coupe au lieu d'élargir la page, ce qui réduirait tout le livre */
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Linux<br>la ligne de commande du développeur Java</div>
  <div class="s">Fichiers, texte, droits, paquets, processus, services systemd,<br>réseau et SSH, scripts bash, déploiement d'une application Java</div>
  <div class="rule"></div>
  <div class="m">Debian 12 · bash · systemd · OpenSSH · OpenJDK 17 · Docker Desktop<br>Projet fil rouge : installer, surveiller et déployer le catalogue de la bibliothèque</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le quatorzième de la série. Les applications des tomes précédents tournent presque toutes, en production, sur **Linux** : dans un conteneur (tome *Docker et Kubernetes*), sur un serveur préparé par Ansible (tome *Terraform et Ansible*), derrière un pipeline (tome *Intégration et livraison continues*). Ce tome apprend à s'y sentir chez soi : se déplacer, lire et chercher, gérer les droits, installer Java, lancer et arrêter un programme, en faire un service, se connecter à distance, écrire des scripts, et déployer une application Java proprement.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Deux vraies machines Linux, sur votre poste

On ne peut pas apprendre Linux en regardant des captures. Le livre démarre donc, avec Docker Desktop, deux machines Debian 12 complètes : `serveur`, démarrée par **systemd** comme un vrai serveur, et `poste`, d'où l'on se connecte en SSH. Toutes les commandes du livre y ont été exécutées, et chaque bloc **Résultat** est leur sortie réelle. Les dates, numéros de processus et charges de la machine seront différents chez vous.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Docker Desktop, Git Bash et Java 17 sous Windows (pour construire la petite application du livre), et une connexion Internet (le chapitre 4 installe Java avec `apt`). Avoir lu le tome *Docker et Kubernetes* aide, sans être nécessaire.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Se servir de Linux</p>
<p><span class="n">0</span>L'atelier : Linux, la distribution, le shell</p>
<p><span class="n">1</span>Fichiers et répertoires</p>
<p><span class="n">2</span>Lire, chercher, enchaîner : le texte</p>
<p><span class="n">3</span>Utilisateurs, groupes et droits</p>
<p><span class="n">4</span>Les paquets : installer Java</p>
<p class="tp-part">Faire tourner une application</p>
<p><span class="n">5</span>Processus et signaux</p>
<p><span class="n">6</span>Les services avec systemd</p>
<p><span class="n">7</span>Le réseau et SSH</p>
<p><span class="n">8</span>Les scripts bash et les tâches planifiées</p>
<p><span class="n">9</span>Projet de synthèse : déployer le catalogue</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : les commandes</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

Le **catalogue** de la bibliothèque est une petite application Java 17, sans bibliothèque : un serveur web qui sert la liste des livres. On va l'installer, la lancer, la surveiller, en faire un service, puis la déployer à distance. Le code est dans `code/bibliotheque-linux` :

| Dossier | Contenu |
|---|---|
| `serveur/Dockerfile` | l'image des deux machines Debian 12 |
| `catalogue/` | l'application (`Catalogue.java`) et `construire.sh`, qui en fait un JAR |
| `donnees/` | `livres.csv` et `acces.log`, le journal d'accès de l'ancien site, pour s'exercer |
| `scripts/` | les scripts bash du chapitre 8 |
| `deploiement/` | les fichiers du déploiement du chapitre 9 |
| `chapitres/`, `sorties/` | les commandes de chaque chapitre, et leurs résultats |

</section>

# L'atelier : Linux, la distribution, le shell {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- savoir ce que sont le noyau, une distribution et le shell ;
- démarrer les deux machines de l'atelier ;
- taper ses premières commandes.
</div>

<div class="box clair" markdown="1">
En clair

**Linux** est, au sens strict, un **noyau** : le programme qui gère le processeur, la mémoire, les disques et le réseau. Une **distribution** (Debian, Ubuntu, Red Hat...) y ajoute des milliers de programmes et un outil pour les installer. On lui parle par le **shell**, ici `bash` : un programme qui lit une commande, l'exécute, et affiche le résultat.
</div>

## Linux partout

Les serveurs web, les conteneurs Docker, les machines des services de cloud, la plupart des pipelines d'intégration continue : tout cela tourne sous Linux, sans écran ni souris. Le développeur Java y retrouve ses programmes, et doit savoir les y installer, les y lancer et comprendre pourquoi ils s'y arrêtent.

Le livre utilise **Debian 12**, distribution stable, gratuite, et base d'Ubuntu ; ce que vous y apprenez vaut presque mot pour mot pour Ubuntu, et pour l'essentiel pour toutes les autres.

## Les deux machines

L'image des machines :

@@file docker serveur/Dockerfile@@

On la construit, puis on démarre deux machines reliées par un réseau privé :

@@cmd ch00/01-image@@

@@cmd ch00/02-machines@@

`--privileged` et le volume `/sys/fs/cgroup` permettent à **systemd** de démarrer dans le conteneur, comme sur un vrai serveur ; on ne le fait que pour cet atelier. `outils.sh` règle `MSYS_NO_PATHCONV=1` : sans cela, Git Bash transforme `/sys/fs/cgroup` en chemin Windows.

On construit l'application avec le JDK de Windows, et on copie dans le serveur l'application et les fichiers de l'atelier :

@@file bash catalogue/construire.sh@@

@@cmd ch00/03-copier@@

<div class="box piege" markdown="1">
Piège : `javac` sous Windows et les accents

La première version de `construire.sh` appelait `javac` sans `-encoding UTF-8`. Sous Windows, `javac` lit alors le source en Windows-1252 : le catalogue affichait « dÃ©marrÃ© » au lieu de « démarré ». Le tome *Spring AI* avait rencontré le même piège avec un fichier lu par Java. Écrivez toujours l'encodage : `javac -encoding UTF-8`, `<project.build.sourceEncoding>` dans Maven.
</div>

## Les premières commandes

Pour entrer dans le serveur : `docker exec -it -u awa -w /home/awa serveur bash`. L'invite `awa@serveur:~$` dit qui vous êtes, sur quelle machine, et dans quel dossier (`~` : votre dossier personnel). Les commandes de ce livre s'y tapent, sauf indication contraire en commentaire.

@@cmd ch00/04-premiers-pas@@

`whoami` : qui suis-je ; `hostname` : le nom de la machine ; `uname -sr` : le noyau (celui de WSL 2 : un conteneur partage le noyau de la machine qui l'héberge) ; `/etc/os-release` : la distribution ; `$SHELL` : le shell. Une commande a la forme `nom options arguments` ; `commande --help` en résume l'usage, et `man commande` donne le manuel complet sur une installation ordinaire.

<div class="box tp" markdown="1">
TP guidé 0 — Entrer dans le serveur

1. Lancez `chapitres/ch00/*.sh` (ou `python executer.py ch00`), puis entrez dans le serveur avec `docker exec -it -u awa -w /home/awa serveur bash`.
2. Tapez `ls`, `date`, `cal` puis `exit`.
3. Essayez la touche Tab après `hostn` : le shell complète la commande. Flèche du haut : la commande précédente.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre le noyau Linux et la distribution Debian ?
2. ★ Que dit l'invite `awa@serveur:~$` ?
3. ★★ Pourquoi `uname -sr` parle-t-il de WSL 2 alors que la machine est une Debian ?
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — La carte d'identité du serveur

Trouvez, avec les commandes de ce chapitre et `--help`, le nom de la machine, la distribution et sa version, le noyau, le nombre de processeurs (`nproc`) et la date. Rangez le tout dans une seule ligne avec `echo`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Linux est un noyau ; Debian, une distribution ; bash, le shell.
- Une commande : `nom options arguments` ; `--help` et `man` pour l'aide.
- L'atelier : deux machines Debian 12 dans Docker, `serveur` (avec systemd) et `poste`.
</div>

# Fichiers et répertoires {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- se repérer dans l'arborescence ;
- utiliser chemins absolus et relatifs ;
- créer, copier, déplacer et supprimer ;
- éviter les pièges des espaces et des jokers.
</div>

<div class="box clair" markdown="1">
En clair

Sous Linux, il n'y a pas de `C:` : tout part d'une seule racine, `/`. Les disques, les clés USB, et même les processus apparaissent quelque part sous cette racine. Un **chemin** désigne un fichier : depuis la racine (`/home/awa/livres.csv`, chemin **absolu**) ou depuis le dossier courant (`livres.csv`, chemin **relatif**).
</div>

## Où suis-je, qu'y a-t-il ?

@@cmd ch01/01-ou-suis-je@@

`pwd` donne le dossier courant ; `ls` le contenu ; `ls -l` le détail : type et droits (chapitre 3), propriétaire, groupe, taille, date, nom. Un `d` en tête signale un dossier.

## L'arborescence

@@cmd ch01/02-arborescence@@

| Dossier | Contenu |
|---|---|
| `/etc` | la configuration du système et des services |
| `/home` | les dossiers personnels des utilisateurs |
| `/opt` | les logiciels ajoutés à la main (le catalogue, au chapitre 9) |
| `/tmp` | les fichiers temporaires, effacés au redémarrage |
| `/var` | ce qui varie : journaux (`/var/log`), données, sauvegardes |
| `/usr` | les programmes et bibliothèques installés |
| `/proc`, `/sys` | des fichiers virtuels qui décrivent les processus et le noyau |

## Se déplacer

@@cmd ch01/03-chemins@@

`cd` change de dossier ; `..` est le dossier parent, `.` le dossier courant, `~` votre dossier personnel. `cd scripts` est relatif : il part du dossier courant.

## Créer, copier, déplacer

@@cmd ch01/04-creer@@

`mkdir -p` crée un dossier et ses parents ; `touch` un fichier vide ; `cp source destination` copie ; `mv` déplace ou renomme ; `find atelier` liste tout ce que contient un dossier.

`rm` supprime un fichier, `rmdir` un dossier **vide** :

@@cmd ch01/05-supprimer-erreur@@

<div class="box piege" markdown="1">
Piège : pas de corbeille

`rm` supprime pour de bon : il n'y a pas de corbeille. `rm -r dossier` supprime un dossier et tout son contenu, sans confirmation ; `rm -rf` y ajoute « sans jamais se plaindre ». Avant un `rm -r`, faites un `ls` avec le même argument, et ne tapez jamais `rm -rf` avec une variable que vous n'avez pas vérifiée (chapitre 8).
</div>

## Les espaces et les jokers

Le shell découpe une commande aux espaces :

@@cmd ch01/06-espaces-erreur@@

`rm` a reçu trois noms, `liste`, `des` et `achats.txt`, dont aucun n'existe. Des guillemets font un seul argument :

@@cmd ch01/07-guillemets@@

Les **jokers** désignent plusieurs fichiers : `*` remplace n'importe quelle suite de caractères, `?` un seul caractère. C'est le shell qui les remplace par les noms trouvés, avant de lancer la commande :

@@cmd ch01/08-jokers@@

<div class="box tp" markdown="1">
TP guidé 1 — Ranger l'atelier

1. Créez `~/atelier/archives/2026` en une commande.
2. Copiez-y `acces.log`, puis renommez la copie `acces-decembre.log`.
3. Affichez tout le contenu de `~/atelier` avec `find`, puis supprimez `archives` et son contenu en une commande.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Donnez le chemin absolu de `livres.csv` dans le dossier d'awa. Quel chemin relatif depuis `/home` ?
2. ★ Pourquoi `rmdir atelier` a-t-il échoué ?
3. ★★ Que fait `cp *.csv sauvegarde/` si le dossier `sauvegarde` n'existe pas ?
4. ★★ Comment supprimer un fichier nommé `-f` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — L'arborescence d'un projet

Créez, en ligne de commande seulement, l'arborescence d'un projet Maven (`src/main/java/fr/exemple`, `src/test/java/fr/exemple`, `src/main/resources`), avec un fichier vide `pom.xml`, puis affichez-la avec `find`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une seule racine `/` ; `/etc` la configuration, `/home` les utilisateurs, `/var` ce qui varie.
- `pwd`, `ls -l`, `cd`, `mkdir -p`, `touch`, `cp`, `mv`, `rm`, `rmdir`, `find`.
- Pas de corbeille ; des guillemets autour des noms avec espaces ; les jokers sont remplacés par le shell.
</div>

# Lire, chercher, enchaîner : le texte {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire un fichier, son début, sa fin ;
- chercher avec `grep` et `find` ;
- enchaîner des commandes avec le tube `|` ;
- rediriger les sorties vers des fichiers.
</div>

<div class="box clair" markdown="1">
En clair

Sous Linux, presque tout est texte : la configuration, les journaux, les sorties des programmes. Chaque commande fait une petite chose ; on les **enchaîne** avec le tube `|`, qui donne la sortie de l'une à l'entrée de la suivante. Une ligne de commandes enchaînées remplace souvent un petit programme.
</div>

## Lire

`acces.log` est le journal d'accès de l'ancien site de la bibliothèque : date, heure, adresse du visiteur, requête, statut, durée.

@@cmd ch02/01-lire@@

`head` montre le début, `tail` la fin, `wc -l` compte les lignes. Pour un long fichier, `less fichier` permet de défiler (espace, `/mot` pour chercher, `q` pour quitter). `tail -f fichier` suit un journal qui grandit : indispensable pour regarder un serveur travailler.

## Chercher dans un fichier

@@cmd ch02/02-grep@@

`grep motif` garde les lignes qui contiennent le motif ; `-c` les compte, `-i` ignore la casse, `-v` garde celles qui ne le contiennent **pas**.

## Le tube

Les trois livres les plus consultés :

@@cmd ch02/03-tubes@@

Lisez de gauche à droite : `grep -o` extrait les chemins `/livres/` suivis de 13 chiffres ; `sort` les trie, pour que les identiques se suivent ; `uniq -c` les compte ; `sort -rn` trie par nombre décroissant ; `head -3` garde les trois premiers. Le nombre de requêtes par heure :

@@cmd ch02/04-heures@@

`cut -d" " -f2` garde le 2e champ (séparé par des espaces) : l'heure ; `cut -c1-2` ses deux premiers caractères. Sur le fichier des livres, séparé par des points-virgules, les titres et auteurs triés par auteur :

@@cmd ch02/05-colonnes@@

## Rediriger

| Écriture | Effet |
|---|---|
| `commande > fichier` | la sortie va dans le fichier (remplacé) |
| `commande >> fichier` | la sortie est ajoutée à la fin du fichier |
| `commande 2> fichier` | les **messages d'erreur** vont dans le fichier |
| `commande 2> /dev/null` | les messages d'erreur sont jetés |
| `commande < fichier` | le fichier devient l'entrée de la commande |

@@cmd ch02/06-redirections@@

Un programme a deux sorties : la sortie standard (les résultats) et la sortie d'erreur (les messages). `>` ne redirige que la première : c'est pour cela qu'un message d'erreur reste à l'écran quand on redirige un résultat.

## Chercher des fichiers

@@cmd ch02/07-find@@

`find point_de_départ critères` parcourt les dossiers : `-name` (avec jokers, entre guillemets pour que le shell ne les remplace pas), `-type f` (fichiers), `-size +2k` (plus de 2 Ko), `-newer` (modifié après un autre fichier). `2>/dev/null` cache les dossiers qu'on n'a pas le droit de lire.

<div class="box piege" markdown="1">
Piège : `>` sur le fichier qu'on lit

`sort livres.csv > livres.csv` vide le fichier : le shell ouvre (et vide) `livres.csv` pour la sortie **avant** de lancer `sort`, qui lit alors un fichier vide. On écrit dans un autre fichier, puis on le renomme : `sort livres.csv > tri.csv && mv tri.csv livres.csv`.
</div>

<div class="box tp" markdown="1">
TP guidé 2 — Les visiteurs

1. Comptez les requêtes de chaque adresse IP (4e champ) et triez-les.
2. Trouvez les requêtes de plus de 80 ms (indice : `grep -E " (8|9)[0-9]ms"`).
3. Rangez les lignes en erreur (404 et 500) dans `erreurs.log`, en un seul `grep -E`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Combien de lignes contiennent `/sante` ? Écrivez la commande.
2. ★ Quelle différence entre `>` et `>>` ?
3. ★★ Pourquoi faut-il `sort` avant `uniq -c` ?
4. ★★★ Affichez le livre (titre) le plus consulté, en combinant `acces.log` et `livres.csv` (indice : `grep` avec l'ISBN trouvé).
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — Le rapport du matin

Écrivez une suite de commandes qui produit `rapport.txt` : le nombre total de requêtes, le nombre d'erreurs 404 et 500, les trois livres les plus consultés et l'heure la plus chargée, chaque résultat précédé d'un titre (`echo`).
</div>

<div class="box retenir" markdown="1">
À retenir

- `cat`, `less`, `head`, `tail -f`, `wc -l` pour lire ; `grep` pour chercher dans un fichier, `find` pour chercher des fichiers.
- `|` enchaîne ; `sort | uniq -c | sort -rn` compte et classe.
- `>`, `>>`, `2>`, `2>/dev/null`, `<` redirigent ; deux sorties : résultats et erreurs.
</div>

# Utilisateurs, groupes et droits {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire les droits d'un fichier ;
- utiliser `sudo` pour agir en administrateur ;
- créer des utilisateurs et des groupes ;
- donner des droits avec `chmod` et `chown`.
</div>

<div class="box clair" markdown="1">
En clair

Chaque fichier appartient à un **utilisateur** et à un **groupe**. Trois sortes de personnes ont des droits sur lui : son propriétaire, les membres de son groupe, et les autres. Trois droits : **lire** (`r`), **écrire** (`w`), **exécuter** (`x`). L'administrateur, `root`, a tous les droits.
</div>

## Qui suis-je, à qui est-ce ?

@@cmd ch03/01-qui@@

`id` donne votre numéro d'utilisateur (`uid`), votre groupe principal et vos groupes. `/etc/passwd` liste les comptes : nom, numéro, groupe, dossier personnel, shell. Dans `-rw-r----- 1 root shadow ... /etc/shadow`, on lit :

| `-` | `rw-` | `r--` | `---` | `root` | `shadow` |
|---|---|---|---|---|---|
| type (fichier) | propriétaire : lire, écrire | groupe : lire | autres : rien | propriétaire | groupe |

`/etc/shadow` contient les mots de passe chiffrés : awa ne peut pas le lire.

@@cmd ch03/02-shadow-erreur@@

## sudo

`sudo commande` exécute une commande en tant que `root`, si vous en avez le droit (fichier `/etc/sudoers`) :

@@cmd ch03/03-sudo@@

Sur un vrai serveur, `sudo` demande **votre** mot de passe ; dans l'atelier, awa n'en a pas, et la règle `NOPASSWD` du Dockerfile l'en dispense. Toutes les actions faites par `sudo` sont journalisées.

## Utilisateurs et groupes

Koffi rejoint l'équipe ; awa et lui forment le groupe `bibliothecaires` :

@@cmd ch03/04-utilisateurs@@

`usermod --append --groups` ajoute un groupe sans retirer les autres : sans `--append`, l'utilisateur perdrait tous ses autres groupes secondaires.

## Un dossier partagé

@@cmd ch03/05-partage@@

`chown awa:bibliothecaires` change propriétaire et groupe. `chmod` change les droits, en octal : chaque chiffre additionne `r` = 4, `w` = 2, `x` = 1, pour le propriétaire, le groupe, les autres. `770` : tout pour le propriétaire et le groupe, rien pour les autres ; le `2` devant (bit **setgid**, le `s` de `rws`) fait que les fichiers créés dans le dossier appartiennent au groupe `bibliothecaires`, et non au groupe de leur créateur. `640` sur la liste : awa lit et écrit, le groupe lit. Koffi, du groupe, peut la lire ; un autre utilisateur, non :

@@cmd ch03/06-autre-erreur@@

## Les droits par défaut, et l'exécution

@@cmd ch03/07-umask@@

Le **umask** retire des droits à la création : `022` retire l'écriture au groupe et aux autres, d'où `644` pour un fichier et `755` pour un dossier.

Un script ne s'exécute que s'il a le droit `x` :

@@cmd ch03/08-executer-erreur@@

@@cmd ch03/09-chmod@@

`chmod u+x` : ajoute (`+`) l'exécution (`x`) au propriétaire (`u` ; `g` groupe, `o` autres, `a` tous).

<div class="box piege" markdown="1">
Piège : `chmod 777` et les fichiers venus de Windows

Face à un « Permission denied », la tentation est `chmod 777` : tout le monde peut tout faire. Le problème disparaît, la sécurité aussi : n'importe quel programme piraté sur la machine peut alors modifier le fichier. On donne le droit nécessaire, à la personne qui en a besoin. Remarquez aussi, au chapitre 1, que les fichiers copiés depuis Windows étaient tous `rwxr-xr-x` : Windows ne connaît pas ces droits, et la copie les invente. Après une copie depuis Windows, remettez des droits raisonnables (`chmod 644 *.csv`).
</div>

<div class="box tp" markdown="1">
TP guidé 3 — Un dossier pour Koffi seul

1. Créez `/srv/koffi`, propriété de koffi, accessible à lui seul (`700`).
2. Vérifiez qu'awa ne peut pas y lister les fichiers, mais que `sudo ls` le peut.
3. Qu'en concluez-vous sur le pouvoir de `root` ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que signifie `-rw-r-----` ? Quel nombre octal ?
2. ★ Écrivez en octal : propriétaire tout, groupe lire et exécuter, autres rien.
3. ★★ Pourquoi `/tmp` a-t-il les droits `drwxrwxrwt` ? Que fait le `t` ?
4. ★★★ Un fichier a les droits `---r--r--` et appartient à awa. Awa peut-elle le lire ? Peut-elle quand même le rendre lisible ?
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★ — Les stagiaires

Créez un groupe `stagiaires` et deux utilisateurs. Ils doivent pouvoir lire `/srv/partage/achats.txt` sans pouvoir le modifier, et déposer des fichiers dans `/srv/depot` sans pouvoir effacer ceux des autres (indice : le bit `t`).
</div>

<div class="box retenir" markdown="1">
À retenir

- Propriétaire, groupe, autres ; `r` = 4, `w` = 2, `x` = 1 ; `chmod 640`, `chmod u+x`.
- `chown utilisateur:groupe`, `useradd`, `groupadd`, `usermod --append --groups`.
- `sudo` agit en `root`, et se journalise ; jamais `chmod 777`.
</div>

# Les paquets : installer Java {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce qu'est un paquet et un dépôt ;
- chercher, installer et inspecter un paquet avec `apt` et `dpkg` ;
- installer Java 17 sur le serveur.
</div>

<div class="box clair" markdown="1">
En clair

On n'installe pas un logiciel Linux en téléchargeant un installeur sur un site : on demande au **gestionnaire de paquets** de la distribution. Debian tient des **dépôts** de dizaines de milliers de paquets, vérifiés et signés ; `apt` les télécharge, installe aussi leurs dépendances, et les met à jour.
</div>

## Pas de Java

@@cmd ch04/01-sans-java-erreur@@

Le code de retour `127` signifie « commande introuvable » : le shell a cherché `java` dans les dossiers de la variable `PATH` (chapitre 5), sans le trouver.

## Chercher, puis installer

`apt-get update` télécharge la liste à jour des paquets des dépôts (rien n'est installé) :

@@cmd ch04/02-update@@

@@cmd ch04/03-chercher@@

Debian 12 propose OpenJDK 17 : `jre` pour exécuter seulement, `jdk` pour aussi compiler ; `headless` : sans interface graphique, ce qu'il faut sur un serveur. `apt-cache policy` donne la version qui serait installée.

@@cmd ch04/04-installer@@

25 paquets ont été installés : Java et ses dépendances. `/usr/bin/java` est un lien vers le vrai programme, dans `/usr/lib/jvm` : Debian peut ainsi installer plusieurs Java et choisir lequel `java` désigne (`update-alternatives`).

## Ce qui est installé

@@cmd ch04/05-dpkg@@

`dpkg` est l'outil de bas niveau, sur lequel `apt` s'appuie : `dpkg -l` (paquets installés, `ii` = installé), `dpkg -L paquet` (ses fichiers : 268 sous `/usr/lib/jvm`), `dpkg -S fichier` (à quel paquet appartient un fichier).

| Commande | Rôle |
|---|---|
| `sudo apt update` | rafraîchir la liste des paquets |
| `sudo apt upgrade` | mettre à jour tous les paquets installés |
| `apt search mot`, `apt show paquet` | chercher, décrire |
| `sudo apt install paquet` | installer |
| `sudo apt remove paquet` | désinstaller (`purge` : aussi la configuration) |

`apt` est la commande pour un humain ; `apt-get` et `apt-cache`, ses équivalents stables pour les scripts (le livre les utilise donc).

<div class="box piege" markdown="1">
Piège : `curl ... | sudo bash`

Certains sites proposent d'installer leur logiciel par `curl https://exemple/installer.sh | sudo bash` : un script téléchargé, exécuté en `root`, sans relecture. Préférez le paquet de la distribution ou un dépôt officiel de l'éditeur, qui sont signés et se mettent à jour avec le reste ; sinon, téléchargez le script, lisez-le, puis lancez-le.
</div>

<div class="box tp" markdown="1">
TP guidé 4 — Un outil de plus

1. Cherchez le paquet qui fournit la commande `tree`.
2. Installez-le, et affichez l'arborescence de `~/atelier`.
3. Trouvez avec `dpkg -L` où est rangé le programme `tree`, puis désinstallez le paquet.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que fait `apt-get update` ? Installe-t-il quelque chose ?
2. ★ Quelle différence entre `openjdk-17-jre-headless` et `openjdk-17-jdk` ?
3. ★★ À quel paquet appartient `/usr/bin/ssh` ? Écrivez la commande.
4. ★★★ Pourquoi un serveur de production doit-il recevoir les mises à jour de sécurité, et pourquoi pas forcément les nouvelles versions majeures ?
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Maven sur le serveur

Installez Maven (`maven`) sur le serveur, vérifiez sa version et celle de Java qu'il utilise (`mvn -version`). Combien de paquets ont été ajoutés ? Pourquoi n'installe-t-on en général **pas** Maven sur un serveur de production ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Dépôts → paquets signés ; `apt` installe aussi les dépendances.
- `apt update`, `apt install`, `apt upgrade`, `apt remove` ; `dpkg -l`, `-L`, `-S`.
- Code `127` : commande introuvable dans le `PATH`.
- Sur un serveur, `openjdk-17-jre-headless` suffit pour lancer une application.
</div>

# Processus et signaux {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lancer un programme en arrière-plan ;
- observer les processus avec `ps`, `pgrep` et `/proc` ;
- arrêter un programme par un signal, proprement ou non ;
- comprendre codes de retour et variables d'environnement.
</div>

<div class="box clair" markdown="1">
En clair

Un **processus** est un programme en train de tourner, avec un numéro (le **PID**), un propriétaire et un parent. On lui parle par des **signaux** : `TERM` lui demande de s'arrêter (il peut faire le ménage avant), `KILL` l'arrête net (il ne peut rien faire).
</div>

## Lancer en arrière-plan

@@cmd ch05/01-lancer@@

`CATALOGUE_DONNEES=livres.csv` passe une variable d'environnement au seul programme lancé ; `nohup` le protège de la fermeture du terminal ; `> catalogue.log 2>&1` envoie ses deux sorties dans un fichier ; `&` le lance en **arrière-plan** : le shell rend la main tout de suite. Le catalogue lit sa configuration ainsi :

@@frag java catalogue/src/Catalogue.java|        int port = Integer|        String version = version()@@

## Observer

@@cmd ch05/02-ps@@

`pgrep -a java` trouve les processus par leur nom. `ps -o` choisit les colonnes : `PPID` est le parent (1 : systemd a adopté le programme quand le shell qui l'avait lancé s'est terminé), `RSS` la mémoire réelle en Ko, `ELAPSED` le temps écoulé. `ps -ef` liste tout : le processus 1 est `systemd` (`/sbin/init`).

Le noyau décrit chaque processus dans `/proc/PID` :

@@cmd ch05/03-proc@@

L'environnement du processus, son état, sa mémoire, ses 21 fils d'exécution (*threads*, ceux de la JVM), son dossier courant : tout se lit comme des fichiers. `top` (ou `htop`, à installer) affiche les processus en continu, triés par consommation.

## Arrêter : TERM et KILL

`kill PID` envoie le signal `TERM` (numéro 15). Le catalogue a prévu ce cas :

@@frag java catalogue/src/Catalogue.java|        // Exécuté quand on demande l'arrêt|        serveur.start();@@

@@cmd ch05/04-term@@

La JVM a exécuté le *shutdown hook* : « arrêt propre demandé ». Avec `kill -9` (signal `KILL`), le noyau arrête le processus sans le prévenir :

@@cmd ch05/05-kill9@@

Pas de message d'arrêt : le programme n'a rien pu faire. Le shell signale « Killed ».

<div class="box piege" markdown="1">
Piège : `kill -9` d'abord

`kill -9` « marche toujours », d'où l'habitude de commencer par lui. Mais un programme tué ainsi ne ferme pas ses fichiers ni ses connexions, n'achève pas ses transactions, ne vide pas ses tampons : un fichier à moitié écrit, une base qui attend une validation. On envoie d'abord `TERM`, on attend quelques secondes, et `KILL` seulement si le programme ne répond plus. C'est exactement ce que fait systemd (chapitre 6).
</div>

## Ressources de la machine

@@cmd ch05/06-ressources@@

`uptime` : depuis quand la machine tourne, et la **charge** (le nombre moyen de processus qui veulent le processeur, sur 1, 5 et 15 minutes) ; `free -m` : la mémoire en Mo ; `df -h /` : la place sur le disque ; `nproc` : le nombre de processeurs. La charge élevée vient ici de la machine Windows qui héberge Docker, très occupée au moment de l'exécution.

## Codes de retour et environnement

Chaque commande se termine par un **code de retour** : `0` pour un succès, autre chose pour un échec. `$?` donne celui de la dernière commande ; `&&` enchaîne si la précédente a réussi, `||` si elle a échoué :

@@cmd ch05/07-codes-retour@@

Les **variables d'environnement** sont transmises par un processus à ceux qu'il lance. `PATH` dit où chercher les commandes ; `export` rend une variable visible des programmes lancés ensuite :

@@cmd ch05/08-environnement@@

Le catalogue a lu `CATALOGUE_PORT=9090` et répondu sur ce port.

<div class="box tp" markdown="1">
TP guidé 5 — Ctrl+C, Ctrl+Z

1. Dans le serveur, lancez `java -jar catalogue-1.0.jar` au premier plan, puis tapez Ctrl+C : quel message ?
2. Relancez-le, tapez Ctrl+Z (suspendu), puis `bg` (il repart en arrière-plan) et `jobs`.
3. Ramenez-le avec `fg` et arrêtez-le. Quel signal envoie Ctrl+C ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre `kill PID` et `kill -9 PID` ?
2. ★ Que vaut `$?` après une commande réussie ?
3. ★★ Pourquoi le parent du catalogue est-il le processus 1 ?
4. ★★★ Le catalogue s'arrête avec le code 143 après un `TERM`. D'où vient ce nombre ?
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★ — Le gardien

Écrivez une ligne de commande qui relance le catalogue s'il ne tourne plus (`pgrep -f catalogue-1.0.jar || ...`). Tuez-le avec `kill -9`, lancez votre ligne, vérifiez. Pourquoi est-ce une mauvaise façon de garder un service en vie ? (Le chapitre 6 donne la bonne.)
</div>

<div class="box retenir" markdown="1">
À retenir

- `&`, `nohup`, `> fichier 2>&1` : lancer en arrière-plan, sorties dans un fichier.
- `ps`, `pgrep`, `top`, `/proc/PID` pour observer ; `kill` (TERM) puis, en dernier recours, `kill -9`.
- Code de retour `0` = succès ; `&&`, `||`, `$?` ; `export` pour l'environnement.
</div>

# Les services avec systemd {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- décrire le catalogue dans une unité systemd ;
- le démarrer, l'arrêter, le lancer au démarrage de la machine ;
- lire son journal avec `journalctl` ;
- le laisser relancer par systemd en cas de panne.
</div>

<div class="box clair" markdown="1">
En clair

Un serveur ne doit pas dépendre d'un terminal ouvert. **systemd**, le processus 1, démarre les **services** au démarrage, les surveille, les relance s'ils tombent, et garde leurs messages dans un **journal**. On lui décrit un service dans un petit fichier texte, une **unité**.
</div>

## Une unité pour le catalogue

@@cmd ch06/01-unite@@

`[Unit]` décrit le service et ce qu'il attend (`After=network.target`) ; `[Service]` dit comment le lancer : sous quel utilisateur, dans quel dossier, avec quel environnement, quelle commande (chemin complet), et quand le relancer ; `[Install]` dit quand l'activer. `daemon-reload` fait relire les unités ; `systemctl start` démarre ; `status` résume : actif, PID, mémoire, processus.

## Le journal

@@cmd ch06/02-journal@@

Ce que le programme écrit sur sa sortie arrive dans le **journal**, avec la date et le nom du service. `journalctl -u catalogue` le lit, `-f` le suit en direct, `--since "10 min ago"` filtre. Il faut `sudo`, ou appartenir au groupe `adm`, pour lire les messages des services.

## La panne

@@cmd ch06/03-panne@@

`Restart=on-failure` : le processus a été tué (`status=9/KILL`), systemd l'a relancé deux secondes plus tard (`RestartSec=2`). Le service est de nouveau actif, sans personne.

## Au démarrage de la machine

@@cmd ch06/04-enable@@

`enable` crée un lien : le service démarrera avec la machine. On redémarre le serveur, depuis Windows :

@@cmd ch06/05-redemarrer@@

## L'arrêt, et le code 143

@@cmd ch06/06-stop@@

systemd envoie `TERM`, et le catalogue s'arrête proprement... mais systemd note un **échec** : la JVM se termine avec le code 143 (128 + 15, le numéro du signal `TERM`), que systemd ne connaît pas comme un succès. Une surcharge (*drop-in*) corrige l'unité sans la réécrire :

@@cmd ch06/07-code-143@@

`Deactivated successfully` : l'arrêt est maintenant compris. Toutes les unités Java devraient porter `SuccessExitStatus=143`.

<div class="box piege" markdown="1">
Piège : un service ne voit pas votre environnement

Dans votre terminal, `LANG`, `PATH` et vos variables sont réglés par vos fichiers de démarrage ; un service n'en reçoit rien. Sans `LANG=C.UTF-8` dans l'unité, le catalogue écrirait des « ? » à la place des accents dans le journal ; sans chemin complet dans `ExecStart`, une commande trouvée dans votre terminal est introuvable pour systemd. Tout ce dont le service a besoin s'écrit dans l'unité (`Environment=`, `EnvironmentFile=`).
</div>

## Les services de la machine

@@cmd ch06/08-unites@@

| Commande | Rôle |
|---|---|
| `systemctl start / stop / restart nom` | démarrer, arrêter, redémarrer |
| `systemctl status nom` | état, PID, dernières lignes du journal |
| `systemctl enable / disable nom` | lancer ou non au démarrage |
| `systemctl daemon-reload` | relire les unités modifiées |
| `journalctl -u nom -f` | suivre le journal d'un service |

<div class="box tp" markdown="1">
TP guidé 6 — Un service qui ne démarre pas

1. Dans l'unité, remplacez `catalogue-1.0.jar` par `catalogue-9.9.jar`, puis `daemon-reload` et `restart`.
2. Lisez `systemctl status` et `journalctl -u catalogue -n 20` : quelle erreur ?
3. Combien de fois systemd essaie-t-il de relancer ? Corrigez et redémarrez.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre `start` et `enable` ?
2. ★ Où un service écrit-il ses messages, et comment les lire ?
3. ★★ Pourquoi `SuccessExitStatus=143` ?
4. ★★★ Comparez la relance par systemd et le « gardien » du mini-projet 5.
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★ — Deux catalogues

Créez une seconde unité, `catalogue-essai`, qui lance le catalogue sur le port 9090 avec un autre fichier de livres. Démarrez les deux, vérifiez-les avec `curl`, puis lisez leurs deux journaux.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une unité : `[Unit]`, `[Service]` (`User`, `ExecStart`, `Environment`, `Restart`), `[Install]`.
- `systemctl start/stop/status/enable`, `daemon-reload` ; `journalctl -u nom`.
- Pour Java : `SuccessExitStatus=143`, `LANG=C.UTF-8`, chemins complets.
</div>

# Le réseau et SSH {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- connaître son adresse et ses ports ouverts ;
- joindre une autre machine par son nom ;
- se connecter en SSH avec une clé, et copier des fichiers.
</div>

<div class="box clair" markdown="1">
En clair

Une machine a une **adresse IP** ; un programme qui attend des connexions **écoute** sur un **port** (8080 pour le catalogue, 22 pour SSH). **SSH** ouvre un shell sur une machine distante, par une connexion chiffrée ; on s'y identifie par une **clé**, plus sûre qu'un mot de passe.
</div>

## Adresses et ports

@@cmd ch07/01-adresses@@

`lo` est l'interface locale (127.0.0.1, la machine elle-même) ; `eth0`, la carte réseau, ici sur le réseau Docker `biblio-linux`.

@@cmd ch07/02-ports@@

`ss -tln` : les ports TCP en écoute (`-t`), sans traduire les numéros (`-n`). 22 : le serveur SSH ; 8080 : le catalogue (`-p` montre le processus, pour ceux d'awa) ; `127.0.0.11` est le serveur de noms intégré à Docker. Une adresse `0.0.0.0` ou `*` accepte les connexions de partout, `127.0.0.1` de la machine seulement.

## Depuis le poste

@@cmd ch07/03-poste@@

Le nom `serveur` est traduit en adresse (`getent hosts`), la machine répond (`ping`), et le catalogue aussi (`curl`).

## SSH avec une clé

Une **paire de clés** : la clé **privée** reste sur le poste, secrète ; la clé **publique** se dépose sur les serveurs. Le serveur prouve que vous détenez la clé privée sans qu'elle voyage.

@@cmd ch07/04-cle@@

`-N ""` : sans phrase de passe, pour l'atelier ; sur votre vrai poste, mettez-en une. Remarquez les droits : `600` pour la clé privée, que seul son propriétaire peut lire. La clé n'est pas encore connue du serveur :

@@cmd ch07/05-ssh-erreur@@

À la première connexion, SSH a enregistré l'empreinte du serveur (`known_hosts`) : s'il changeait un jour, SSH refuserait de se connecter. Il faut déposer la clé publique dans `~/.ssh/authorized_keys` du serveur. D'habitude, `ssh-copy-id serveur` le fait, avec le mot de passe ; ici, les mots de passe sont interdits, et l'administrateur la dépose depuis Windows :

@@cmd ch07/06-autoriser@@

@@cmd ch07/07-ssh@@

`ssh serveur "commandes"` exécute des commandes à distance ; `scp fichier serveur:` copie un fichier dans le dossier personnel distant (`rsync` fait de même, en ne copiant que ce qui a changé).

<div class="box piege" markdown="1">
Piège : SSH qui lit votre entrée

`ssh` lit son entrée standard, pour l'envoyer à la commande distante. Dans un script lancé par `bash < script.sh`, ou dans une boucle `while read ligne; do ssh ...; done < liste`, il avale la suite du script ou de la liste : la boucle s'arrête après le premier serveur. Le banc d'exécution de ce livre est tombé dans ce piège. Solution : `ssh -n`, ou `ssh ... < /dev/null`.
</div>

<div class="box tp" markdown="1">
TP guidé 7 — Un raccourci SSH

1. Sur le poste, créez `~/.ssh/config` avec un bloc `Host bib`, `HostName serveur`, `User awa`.
2. Connectez-vous avec `ssh bib`.
3. Copiez le journal du catalogue du serveur vers le poste avec `scp bib:catalogue.log .`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quel port écoute le catalogue ? Quelle commande le montre ?
2. ★ Quelle clé ne doit jamais quitter le poste ?
3. ★★ Pourquoi interdire les mots de passe sur un serveur SSH (`PasswordAuthentication no`) ?
4. ★★★ Le catalogue écoute sur `*:8080`. Que changerait une écoute sur `127.0.0.1:8080` pour le poste ?
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★ — Le rapport à distance

Depuis le poste, en une seule commande `ssh`, faites produire au serveur le rapport du mini-projet 2, et enregistrez-le sur le poste (`ssh serveur "..." > rapport.txt`).
</div>

<div class="box retenir" markdown="1">
À retenir

- `ip -brief address`, `ss -tlnp`, `getent hosts`, `ping`, `curl`.
- `ssh-keygen`, `authorized_keys` (clé publique), clé privée en `600` ; `ssh serveur "commande"`, `scp`.
- Pas de mot de passe sur un serveur exposé : des clés.
</div>

# Les scripts bash et les tâches planifiées {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire un script avec variables, arguments, conditions, boucles et fonctions ;
- le rendre robuste avec `set -euo pipefail` ;
- écrire une sauvegarde avec rotation ;
- planifier une tâche avec cron.
</div>

<div class="box clair" markdown="1">
En clair

Un **script** est un fichier de commandes, qu'on exécute comme un programme. Tout ce que vous avez tapé jusqu'ici peut y aller, avec en plus des variables, des conditions et des boucles. Un bon script fait une chose, la fait bien, et **s'arrête** à la première erreur.
</div>

## Un premier script

@@file bash scripts/bonjour.sh@@

@@cmd ch08/01-bonjour@@

La première ligne, `#!/bin/bash` (le *shebang*), dit quel programme exécute le fichier. `nom=valeur` (sans espaces autour du `=`) crée une variable, `$nom` la lit, `${1:-inconnu}` donne le premier argument ou une valeur par défaut, `$(commande)` la sortie d'une commande. `[ ... ]` teste : `-lt` (inférieur), `-eq`, `-gt`, `-z` (chaîne vide), `-f` (fichier existant), `-r` (lisible).

## Boucles, fonctions et erreurs

@@file bash scripts/statuts.sh@@

@@cmd ch08/02-statuts@@

`for statut in 200 404 500` parcourt une liste ; `compter` est une fonction, appelée comme une commande ; `$(( ))` calcule. Un message d'erreur va sur la sortie d'erreur (`>&2`), et `exit 1` signale l'échec à qui a lancé le script :

@@cmd ch08/03-statuts-erreur@@

## set -euo pipefail

Sans précaution, bash continue après une erreur :

@@file bash scripts/fragile.sh@@

@@cmd ch08/04-fragile@@

Le `cd` a échoué, et la suite s'est exécutée dans le dossier personnel : si la dernière ligne avait été `rm *.csv`, `livres.csv` aurait disparu. La ligne `set -euo pipefail`, en tête de script, l'évite : `-e` arrête le script à la première commande en échec, `-u` refuse une variable non définie, `-o pipefail` fait échouer un tube si l'une de ses commandes échoue.

<div class="box piege" markdown="1">
Piège : `rm -rf "$dossier/"*` avec une variable vide

Si `dossier` est vide, la commande devient `rm -rf /*` : tout le système. `set -u` arrête le script sur une variable non définie, mais pas sur une variable définie et vide. Vérifiez les variables avant toute suppression (`[ -n "$dossier" ] || exit 1`), mettez-les entre guillemets, et préférez un chemin qui ne peut pas devenir la racine.
</div>

## Une sauvegarde avec rotation

@@file bash scripts/sauvegarde.sh@@

@@cmd ch08/05-sauvegarde@@

Quatre sauvegardes, trois gardées : la plus ancienne a été supprimée. `tar -czf` crée une archive compressée, `tar -tzf` en liste le contenu, sans l'extraire.

## Vérifier, et planifier

@@file bash scripts/verifier.sh@@

@@cmd ch08/06-verifier@@

Un script qui répond par son code de retour se combine avec `&&` et `||`. **cron** lance des commandes à heure fixe ; chaque ligne de la `crontab` a cinq champs : minute, heure, jour du mois, mois, jour de la semaine (`*` = tous) :

| Ligne | Quand |
|---|---|
| `*/5 * * * *` | toutes les 5 minutes |
| `30 2 * * *` | chaque jour à 2 h 30 |
| `0 7 * * 1` | chaque lundi à 7 h |

@@cmd ch08/07-cron@@

La vérification a tourné toute seule, à la minute pile. `crontab -r` supprime la planification. Sur une machine avec systemd, un **timer** fait la même chose, avec le journal en plus : c'est ce qu'utilise le chapitre 9.

<div class="box tp" markdown="1">
TP guidé 8 — Améliorer la sauvegarde

1. Ajoutez à `sauvegarde.sh` un troisième argument facultatif : le nombre d'archives à garder (`${3:-3}`).
2. Faites-lui refuser un dossier source qui n'existe pas, avec un message sur la sortie d'erreur et le code 1.
3. Testez les deux cas, et vérifiez le code de retour avec `echo $?`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ À quoi sert la ligne `#!/bin/bash` ?
2. ★ Pourquoi `nom = Awa` (avec espaces) échoue-t-il ?
3. ★★ Que fait `set -e` ? Qu'aurait fait `fragile.sh` avec lui ?
4. ★★★ Écrivez la ligne de crontab qui lance la sauvegarde du lundi au vendredi à 19 h.
</div>

<div class="box projet" markdown="1">
Mini-projet 8 ★★★ — L'alerte

Écrivez `alerte.sh` : il appelle `verifier.sh` ; en cas d'échec, il ajoute une ligne à `alertes.log` et, si c'est le troisième échec d'affilée, tente un `sudo systemctl restart catalogue`. Planifiez-le toutes les minutes et testez-le en arrêtant le catalogue.
</div>

<div class="box retenir" markdown="1">
À retenir

- `#!/bin/bash`, `set -euo pipefail` ; variables sans espaces autour de `=`, toujours entre guillemets.
- `if [ ... ]`, `for ... in`, fonctions, `$(...)`, `$((...))`, `exit` avec un code.
- `tar -czf` / `-tzf` ; cron : cinq champs ; ou un timer systemd.
</div>

# Projet de synthèse : déployer le catalogue {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- installer le catalogue comme un vrai service : utilisateur dédié, dossiers standard, protections ;
- le déployer depuis le poste, par SSH, avec un script ;
- planifier sa sauvegarde ;
- revenir à la version précédente en une commande.
</div>

<div class="box clair" markdown="1">
En clair

Le service du chapitre 6 tournait sous l'utilisateur awa, depuis son dossier personnel : pratique pour apprendre, mauvais en production. On range maintenant chaque chose à sa place, avec le moins de droits possible, et on automatise la mise en service des nouvelles versions.
</div>

## Où ranger quoi

| Quoi | Où | Propriétaire |
|---|---|---|
| le programme (JAR) | `/opt/catalogue` | `root` : le service ne peut pas le modifier |
| la configuration | `/etc/catalogue/catalogue.env` | `root`, lisible par le groupe `catalogue` |
| les données | `/var/lib/catalogue` | l'utilisateur `catalogue` |
| les sauvegardes | `/var/backups/catalogue` | `root` |
| les messages | le journal (`journalctl -u catalogue`) | systemd |

Une nouvelle version du catalogue, la 1.1, est construite, et copiée sur le poste avec le script de déploiement :

@@cmd ch09/01-versions@@

## Préparer le serveur, une fois

L'unité définitive :

@@file ini deploiement/catalogue.service@@

`User=catalogue` : un utilisateur **système**, sans mot de passe ni shell, qui ne sert qu'à ce service. `ProtectSystem=strict` rend tout le disque en lecture seule pour le service, sauf `ReadWritePaths` ; `ProtectHome` lui cache les dossiers personnels ; `NoNewPrivileges` l'empêche de gagner des droits. `-Xmx128m` limite la mémoire de la JVM. Le script de préparation crée l'utilisateur, les dossiers et installe les unités :

@@file bash deploiement/preparer-serveur.sh@@

`install` copie un fichier en fixant en même temps propriétaire, groupe et droits. On retire le service d'essai du chapitre 6, puis on prépare :

@@cmd ch09/02-preparer@@

## Déployer depuis le poste

@@file bash deploiement/deployer.sh@@

Le JAR est installé sous son numéro de version, et un **lien symbolique** `catalogue.jar` désigne la version active : changer de version, c'est changer le lien.

@@cmd ch09/03-deployer@@

## Contrôler

@@cmd ch09/04-controle@@

Le catalogue tourne sous l'utilisateur `catalogue`, et le lien désigne la 1.1. L'utilisateur du service ne peut pas modifier son propre programme :

@@cmd ch09/05-securite-erreur@@

Si le catalogue avait une faille, l'attaquant obtiendrait les droits de `catalogue` : il ne pourrait ni remplacer le programme, ni lire les dossiers personnels, ni écrire ailleurs que dans `/var/lib/catalogue`.

## La sauvegarde de la nuit

@@file ini deploiement/sauvegarde-catalogue.timer@@

@@cmd ch09/06-sauvegarde@@

Le timer lancera la sauvegarde chaque nuit à 2 h 30 ; `Persistent=true` la rattrape au démarrage si la machine était éteinte à l'heure prévue. On l'a lancée une fois à la main pour vérifier : le script du chapitre 8 a servi tel quel.

## Revenir en arrière

La version 1.1 pose un problème ? On redéploie la 1.0, toujours présente sur le poste :

@@cmd ch09/07-retour-arriere@@

<div class="box piege" markdown="1">
Piège : déployer à la main

Copier un JAR par `scp` puis redémarrer à la main fonctionne... jusqu'au jour où l'on oublie une étape, ou où l'on se trompe de serveur. Un script de déploiement, versionné avec le code, fait toujours la même chose et **vérifie** le résultat. L'étape suivante est de le faire jouer par le pipeline du tome *Intégration et livraison continues*, ou de décrire le serveur avec Ansible (tome *Terraform et Ansible*) : `preparer-serveur.sh` en est une version à la main.
</div>

<div class="box tp" markdown="1">
TP guidé 9 — Une version 1.2

1. Modifiez `Catalogue.java` (par exemple, ajoutez le nombre de livres à la réponse de `/sante`).
2. Construisez la 1.2, copiez-la sur le poste, déployez-la.
3. Lisez le journal du service pendant le déploiement (`sudo journalctl -u catalogue -f` dans un autre terminal).
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi le JAR appartient-il à `root` et non à `catalogue` ?
2. ★ Que désigne `/opt/catalogue/catalogue.jar` après le retour arrière ?
3. ★★ Que se passe-t-il si `deployer.sh` est lancé avec une version qui n'existe pas sur le poste ?
4. ★★★ Le déploiement coupe le catalogue pendant une ou deux secondes. Comment l'éviter avec deux serveurs ?
</div>

<div class="box projet" markdown="1">
Mini-projet 9 ★★★ — Le déploiement complet

Ajoutez à `deployer.sh` : le refus d'une version absente ; une sauvegarde avant le déploiement (`ssh serveur sudo systemctl start sauvegarde-catalogue`) ; et, si la vérification échoue, le retour automatique à la version précédente (lue avec `readlink`).
</div>

<div class="box retenir" markdown="1">
À retenir

- Programme dans `/opt`, configuration dans `/etc`, données dans `/var/lib`, sauvegardes dans `/var/backups`.
- Un utilisateur système par service ; protections systemd (`ProtectSystem`, `NoNewPrivileges`).
- Versions côte à côte et lien symbolique : déployer et revenir en arrière = changer le lien.
- Un déploiement se scripte, se vérifie, et se versionne.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés sont des réponses rédigées. Ceux qui s'appuient sur un résultat d'un chapitre le citent ; les commandes proposées pour les autres n'ont pas été exécutées pour ce livre (« non exécuté »).

## Chapitre 0

**Exercice 1** — Le noyau gère le matériel et les processus ; Debian est une distribution : le noyau, des milliers de programmes et l'outil pour les installer.

**Exercice 2** — Utilisateur `awa`, machine `serveur`, dossier courant `~` (le dossier personnel) ; `$` : un utilisateur ordinaire (`#` pour root).

**Exercice 3** — Un conteneur n'a pas de noyau à lui : il utilise celui de la machine qui l'héberge, ici la machine virtuelle WSL 2 de Docker Desktop.

**Mini-projet 0** (non exécuté) — `echo "$(hostname) : $(grep PRETTY_NAME /etc/os-release | cut -d'"' -f2), noyau $(uname -r), $(nproc) processeurs, $(date +%F)"`.

## Chapitre 1

**Exercice 1** — `/home/awa/livres.csv` ; depuis `/home` : `awa/livres.csv`.

**Exercice 2** — `rmdir` ne supprime qu'un dossier vide ; `atelier` contenait encore le dossier `projets`, et ce qu'il contient.

**Exercice 3** — Avec un seul fichier `.csv`, `cp` le copie sous le **nom** `sauvegarde` ; avec plusieurs, il échoue (« target 'sauvegarde/' is not a directory »). D'où `mkdir -p` d'abord (non exécuté).

**Exercice 4** — `rm -- -f` ou `rm ./-f` : `--` signale la fin des options.

**Mini-projet 1** (non exécuté) — `mkdir -p projet/src/main/java/fr/exemple projet/src/test/java/fr/exemple projet/src/main/resources && touch projet/pom.xml && find projet`.

## Chapitre 2

**Exercice 1** (non exécuté) — `grep -c "/sante" acces.log`.

**Exercice 2** — `>` remplace le contenu du fichier, `>>` ajoute à la fin.

**Exercice 3** — `uniq` ne regroupe que des lignes identiques **qui se suivent** ; `sort` les rapproche.

**Exercice 4** (non exécuté) — `isbn=$(grep -o "/livres/[0-9]\{13\}" acces.log | sort | uniq -c | sort -rn | head -1 | grep -o "[0-9]\{13\}")` puis `grep "^$isbn" livres.csv | cut -d";" -f2` : d'après le chapitre 2, *Le Petit Prince*.

**Mini-projet 2** (non exécuté) — Une suite de `echo "== titre" >> rapport.txt` et des commandes du chapitre, chacune avec `>> rapport.txt`.

## Chapitre 3

**Exercice 1** — Fichier ; propriétaire lecture et écriture, groupe lecture, autres rien : `640`.

**Exercice 2** — `750`.

**Exercice 3** — Tout le monde peut y créer des fichiers ; le `t` (*sticky bit*) empêche chacun d'effacer les fichiers des autres.

**Exercice 4** — Non : les droits du propriétaire s'appliquent à lui, même s'ils sont plus faibles que ceux des autres. Mais en tant que propriétaire, elle peut changer les droits : `chmod u+r`.

**Mini-projet 3** (non exécuté) — `groupadd stagiaires` ; `useradd -m -G stagiaires lea` (idem pour un second) ; `setfacl` ou un groupe propriétaire de `achats.txt` avec lecture seule ; `/srv/depot` en `1777` ou `1770` avec le groupe `stagiaires` (le `1` : le *sticky bit*).

## Chapitre 4

**Exercice 1** — Il met à jour la liste des paquets disponibles ; il n'installe rien.

**Exercice 2** — La JRE exécute des programmes Java ; le JDK contient en plus `javac`, `jar` et les outils de développement.

**Exercice 3** (non exécuté) — `dpkg -S /usr/bin/ssh` : `openssh-client`.

**Exercice 4** — Les mises à jour de sécurité corrigent des failles sans changer le comportement ; une version majeure change le comportement et doit être testée avant.

**Mini-projet 4** (non exécuté) — `sudo apt-get install -y maven`, `mvn -version`. En production, on déploie un JAR déjà construit (par le pipeline) : un outil de construction y est inutile, et c'est un logiciel de plus à tenir à jour.

## Chapitre 5

**Exercice 1** — `kill` envoie `TERM` : le programme peut s'arrêter proprement ; `kill -9` envoie `KILL` : le noyau l'arrête sans le prévenir.

**Exercice 2** — `0`.

**Exercice 3** — Le shell qui l'a lancé s'est terminé ; un processus orphelin est adopté par le processus 1, systemd.

**Exercice 4** — Un processus arrêté par un signal se termine, par convention, avec le code 128 + numéro du signal : 128 + 15 (`TERM`) = 143 ; 137 pour `KILL` (9).

**Mini-projet 5** (non exécuté) — `pgrep -f catalogue-1.0.jar > /dev/null || (CATALOGUE_DONNEES=livres.csv nohup java -jar catalogue-1.0.jar > catalogue.log 2>&1 &)`. Il faut le relancer soi-même, il ne garde pas de journal, ne limite pas les relances, et ne démarre pas avec la machine.

## Chapitre 6

**Exercice 1** — `start` démarre maintenant ; `enable` fait démarrer le service avec la machine.

**Exercice 2** — Sur sa sortie standard, recueillie dans le journal de systemd ; `sudo journalctl -u nom`.

**Exercice 3** — La JVM finit avec le code 143 après un `TERM` ; sans cette ligne, systemd note un échec à chaque arrêt normal (chapitre 6, avant et après la correction).

**Exercice 4** — systemd surveille en continu, relance aussitôt, journalise, limite le nombre de relances et démarre le service avec la machine ; le gardien ne fait qu'une vérification ponctuelle.

**Mini-projet 6** (non exécuté) — Copie de l'unité avec `Environment=CATALOGUE_PORT=9090 CATALOGUE_DONNEES=/home/awa/essai.csv LANG=C.UTF-8` ; `curl localhost:9090/sante` ; `sudo journalctl -u catalogue-essai`.

## Chapitre 7

**Exercice 1** — 8080 ; `ss -tlnp` (chapitre 7).

**Exercice 2** — La clé privée, `~/.ssh/id_ed25519`.

**Exercice 3** — Les mots de passe se devinent par essais répétés ; une clé ne se devine pas, et une clé volée se retire d'un seul serveur sans changer de mot de passe partout.

**Exercice 4** — Le catalogue n'accepterait plus que les connexions venues du serveur lui-même : `curl http://serveur:8080` depuis le poste échouerait (« Connection refused »).

**Mini-projet 7** (non exécuté) — `ssh serveur 'grep -c " 404 " acces.log; ...' > rapport.txt`, ou `ssh serveur bash < rapport.sh > rapport.txt` (ici, lire l'entrée est voulu).

## Chapitre 8

**Exercice 1** — Elle indique le programme qui interprète le fichier quand on l'exécute directement (`./script.sh`).

**Exercice 2** — Le shell comprend « lancer la commande `nom` avec les arguments `=` et `Awa` ».

**Exercice 3** — Il arrête le script à la première commande en échec : `fragile.sh` se serait arrêté après le `cd`, sans rien lister.

**Exercice 4** — `0 19 * * 1-5 /home/awa/scripts/sauvegarde.sh /home/awa/atelier /home/awa/sauvegardes`.

**Mini-projet 8** (non exécuté) — Un compteur dans un fichier (`echo $((n + 1)) > echecs.txt`), remis à zéro en cas de succès ; au troisième échec, `sudo systemctl restart catalogue` et une ligne dans `alertes.log`.

## Chapitre 9

**Exercice 1** — Pour que le service, s'il était piraté, ne puisse pas remplacer son propre programme (chapitre 9 : `Permission denied`).

**Exercice 2** — `/opt/catalogue/catalogue-1.0.jar` (chapitre 9, dernière commande).

**Exercice 3** — `scp` échoue (fichier introuvable) ; `set -e` arrête le script à l'étape 1, et le serveur n'est pas touché.

**Exercice 4** — Placer un répartiteur de charge devant les deux serveurs (tome *Terraform et Ansible*), et déployer un serveur à la fois en le retirant du répartiteur le temps du redémarrage.

**Mini-projet 9** (non exécuté) — `[ -f "$jar" ] || { echo "version absente" >&2; exit 1; }` ; `precedente=$(ssh serveur readlink /opt/catalogue/catalogue.jar)` avant l'étape 2 ; en cas d'échec de la vérification, `ssh serveur "sudo ln -sfn $precedente /opt/catalogue/catalogue.jar && sudo systemctl restart catalogue"`.

# Aide-mémoire : les commandes {.annexe .b}

## Fichiers et texte

| Commande | Rôle |
|---|---|
| `pwd`, `ls -l`, `cd`, `mkdir -p`, `touch` | se repérer, créer |
| `cp`, `mv`, `rm`, `rm -r`, `rmdir` | copier, déplacer, supprimer |
| `cat`, `less`, `head -n`, `tail -n`, `tail -f` | lire |
| `grep -c -i -v -o -E`, `find -name -type -size` | chercher |
| `sort -n -r -t -k`, `uniq -c`, `cut -d -f`, `wc -l` | trier, compter, découper |
| `>`, `>>`, `2>`, `2>&1`, `<`, `\|` | rediriger, enchaîner |

## Système

| Commande | Rôle |
|---|---|
| `id`, `sudo`, `useradd`, `groupadd`, `usermod -aG` | utilisateurs |
| `chmod 640`, `chmod u+x`, `chown u:g`, `umask` | droits |
| `apt update / install / remove`, `dpkg -l -L -S` | paquets |
| `ps -ef`, `pgrep -a`, `top`, `kill`, `kill -9` | processus |
| `uptime`, `free -m`, `df -h`, `nproc` | ressources |
| `systemctl start / stop / status / enable`, `journalctl -u -f` | services |
| `ip -brief address`, `ss -tlnp`, `ping`, `curl` | réseau |
| `ssh-keygen`, `ssh`, `scp`, `rsync` | à distance |
| `crontab -e -l -r`, `systemctl list-timers` | planifier |

## Script bash

```bash
#!/bin/bash
set -euo pipefail
nom=${1:-defaut}                    # argument, ou valeur par défaut
if [ -f "$nom" ]; then echo "existe"; elif [ -z "$nom" ]; then exit 1; fi
for x in a b c; do echo "$x"; done
fonction() { echo "argument : $1"; }
resultat=$(commande)                 # sortie d'une commande
echo $(( 2 + 3 ))                    # calcul
commande || { echo "échec" >&2; exit 1; }
```

## Unité systemd pour une application Java

```ini
[Service]
User=application
EnvironmentFile=/etc/application/application.env
Environment=LANG=C.UTF-8
ExecStart=/usr/bin/java -jar /opt/application/application.jar
SuccessExitStatus=143
Restart=on-failure
```

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages et documents suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni jeu de données n'en est repris. L'application, les données, les scripts et les fichiers de déploiement ont été écrits pour ce livre.

| Chapitres | Ouvrage |
|---|---|
| 0 à 5, 8 | Jean-Paul Armspach, Pierre Colin, Frédérique Ostré-Waerzeggers, *Linux. Initiation et utilisation* — le système de fichiers, les commandes, les droits, les processus, le shell et ses scripts. |
| 5, 7 | Joëlle Delacroix, *Linux. Programmation système et réseau* — processus, signaux, codes de retour, communication réseau. |
| 4, 6, 9 | Documentation de Debian (*Debian Reference*, manuel d'`apt`) et pages de manuel de systemd (`systemd.service`, `systemd.exec`, `systemd.timer`). |
| 7 | Documentation d'OpenSSH (`ssh`, `ssh-keygen`, `sshd_config`). |
| 0, 9 | Les tomes précédents de la série : *Docker et Kubernetes* (les conteneurs), *Terraform et Ansible* (SSH, préparation des serveurs), *Intégration et livraison continues* (le déploiement automatisé), *Spring AI* (le piège de l'encodage). |
