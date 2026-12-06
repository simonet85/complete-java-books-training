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

```docker
# Une machine Linux pour l'atelier : Debian 12, démarrée par systemd comme un vrai serveur.
# On y travaille sous l'utilisateur « awa », qui a le droit d'utiliser sudo.
# Java n'est PAS installé : on l'installe au chapitre 5, avec apt.
FROM debian:12
ENV LANG=C.UTF-8 TZ=Europe/Paris
RUN apt-get update \
 && apt-get install -y --no-install-recommends \
        systemd systemd-sysv dbus sudo openssh-server openssh-client \
        procps psmisc iproute2 iputils-ping curl less nano file cron \
 && rm -rf /var/lib/apt/lists/* \
 && ln -sf /usr/share/zoneinfo/Europe/Paris /etc/localtime \
 && systemctl mask getty@tty1.service console-getty.service systemd-logind.service \
 && useradd --create-home --shell /bin/bash awa \
 && echo "awa ALL=(ALL) NOPASSWD:ALL" > /etc/sudoers.d/awa \
 && sed -i 's/^#\?PasswordAuthentication.*/PasswordAuthentication no/' /etc/ssh/sshd_config
STOPSIGNAL SIGRTMIN+3
CMD ["/sbin/init"]
```

On la construit, puis on démarre deux machines reliées par un réseau privé :

```bash
# sous Windows, dans Git Bash (dossier bibliotheque-linux)
docker build --tag bibliotheque-linux serveur > /dev/null 2>&1
docker image ls bibliotheque-linux --format "{{.Repository}}  {{.Size}}"
```

<p class="res">Résultat</p>

```text
bibliotheque-linux  284MB
```

```bash
# sous Windows, dans Git Bash (dossier bibliotheque-linux)
docker network create biblio-linux > /dev/null
for machine in serveur poste; do
    docker run --detach --name $machine --hostname $machine --network biblio-linux \
        --privileged --cgroupns=host --volume /sys/fs/cgroup:/sys/fs/cgroup:rw bibliotheque-linux > /dev/null
done
docker ps --filter network=biblio-linux --format "{{.Names}}  {{.Image}}  {{.Status}}"
```

<p class="res">Résultat</p>

```text
poste  bibliotheque-linux  Up 1 second
serveur  bibliotheque-linux  Up 3 seconds
```

`--privileged` et le volume `/sys/fs/cgroup` permettent à **systemd** de démarrer dans le conteneur, comme sur un vrai serveur ; on ne le fait que pour cet atelier. `outils.sh` règle `MSYS_NO_PATHCONV=1` : sans cela, Git Bash transforme `/sys/fs/cgroup` en chemin Windows.

On construit l'application avec le JDK de Windows, et on copie dans le serveur l'application et les fichiers de l'atelier :

```bash
#!/bin/bash
# Construit catalogue-VERSION.jar avec le JDK 17 du poste Windows (javac et jar, sans Maven).
# Usage : bash catalogue/construire.sh 1.0
set -e
cd "$(dirname "$0")"
VERSION=$1
rm -rf build && mkdir build
javac --release 17 -encoding UTF-8 -d build src/Catalogue.java   # le source est en UTF-8
echo "$VERSION" > build/version.txt
jar --create --file "catalogue-$VERSION.jar" --main-class Catalogue -C build .
rm -rf build
ls -l "catalogue-$VERSION.jar" | awk '{print $5, $NF}'
```

```bash
# sous Windows, dans Git Bash (dossier bibliotheque-linux)
bash catalogue/construire.sh 1.0
docker cp donnees/. serveur:/home/awa/
docker cp catalogue/catalogue-1.0.jar serveur:/home/awa/
docker cp scripts serveur:/home/awa/scripts
docker cp deploiement serveur:/home/awa/deploiement
docker exec serveur chown -R awa:awa /home/awa
docker exec -u awa serveur ls /home/awa
```

<p class="res">Résultat</p>

```text
3527 catalogue-1.0.jar
acces.log
catalogue-1.0.jar
deploiement
livres.csv
scripts
```

<div class="box piege" markdown="1">
Piège : `javac` sous Windows et les accents

La première version de `construire.sh` appelait `javac` sans `-encoding UTF-8`. Sous Windows, `javac` lit alors le source en Windows-1252 : le catalogue affichait « dÃ©marrÃ© » au lieu de « démarré ». Le tome *Spring AI* avait rencontré le même piège avec un fichier lu par Java. Écrivez toujours l'encodage : `javac -encoding UTF-8`, `<project.build.sourceEncoding>` dans Maven.
</div>

## Les premières commandes

Pour entrer dans le serveur : `docker exec -it -u awa -w /home/awa serveur bash`. L'invite `awa@serveur:~$` dit qui vous êtes, sur quelle machine, et dans quel dossier (`~` : votre dossier personnel). Les commandes de ce livre s'y tapent, sauf indication contraire en commentaire.

```bash
whoami
hostname
uname -sr
grep PRETTY_NAME /etc/os-release
echo $SHELL
date "+%Y-%m-%d %H:%M"
```

<p class="res">Résultat</p>

```text
awa
serveur
Linux 6.6.87.2-microsoft-standard-WSL2
PRETTY_NAME="Debian GNU/Linux 12 (bookworm)"
/bin/bash
2026-12-06 23:05
```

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

```bash
pwd
ls
ls -l
```

<p class="res">Résultat</p>

```text
/home/awa
acces.log
catalogue-1.0.jar
deploiement
livres.csv
scripts
total 20
-rwxr-xr-x 1 awa awa 2435 Dec  6 22:52 acces.log
-rwxr-xr-x 1 awa awa 3527 Dec  6 23:04 catalogue-1.0.jar
drwxr-xr-x 2 awa awa 4096 Dec  6 22:55 deploiement
-rwxr-xr-x 1 awa awa  374 Dec  6 22:52 livres.csv
drwxr-xr-x 2 awa awa 4096 Dec  6 22:55 scripts
```

`pwd` donne le dossier courant ; `ls` le contenu ; `ls -l` le détail : type et droits (chapitre 3), propriétaire, groupe, taille, date, nom. Un `d` en tête signale un dossier.

## L'arborescence

```bash
ls /
ls -ld /etc /home /opt /tmp /var/log
```

<p class="res">Résultat</p>

```text
bin
boot
dev
etc
home
lib
lib64
media
mnt
opt
proc
root
run
sbin
srv
sys
tmp
usr
var
drwxr-xr-x 1 root root 4096 Dec  6 23:04 /etc
drwxr-xr-x 1 root root 4096 Dec  6 22:53 /home
drwxr-xr-x 2 root root 4096 Nov 23 01:00 /opt
drwxrwxrwt 1 root root 4096 Dec  6 23:05 /tmp
drwxr-xr-x 1 root root 4096 Dec  6 22:53 /var/log
```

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

```bash
cd /var/log
pwd
cd ..
pwd
cd ~
pwd
cd scripts && pwd
```

<p class="res">Résultat</p>

```text
/var/log
/var
/home/awa
/home/awa/scripts
```

`cd` change de dossier ; `..` est le dossier parent, `.` le dossier courant, `~` votre dossier personnel. `cd scripts` est relatif : il part du dossier courant.

## Créer, copier, déplacer

```bash
mkdir -p atelier/projets/catalogue
touch atelier/notes.txt
cp livres.csv atelier/projets/
mv atelier/notes.txt atelier/projets/catalogue/
find atelier
```

<p class="res">Résultat</p>

```text
atelier
atelier/projets
atelier/projets/livres.csv
atelier/projets/catalogue
atelier/projets/catalogue/notes.txt
```

`mkdir -p` crée un dossier et ses parents ; `touch` un fichier vide ; `cp source destination` copie ; `mv` déplace ou renomme ; `find atelier` liste tout ce que contient un dossier.

`rm` supprime un fichier, `rmdir` un dossier **vide** :

```bash
rm atelier/projets/livres.csv
rmdir atelier
```

<p class="res">Résultat</p>

```text
rmdir: failed to remove 'atelier': Directory not empty
```

<div class="box piege" markdown="1">
Piège : pas de corbeille

`rm` supprime pour de bon : il n'y a pas de corbeille. `rm -r dossier` supprime un dossier et tout son contenu, sans confirmation ; `rm -rf` y ajoute « sans jamais se plaindre ». Avant un `rm -r`, faites un `ls` avec le même argument, et ne tapez jamais `rm -rf` avec une variable que vous n'avez pas vérifiée (chapitre 8).
</div>

## Les espaces et les jokers

Le shell découpe une commande aux espaces :

```bash
touch "liste des achats.txt"
ls -l liste*
rm liste des achats.txt
```

<p class="res">Résultat</p>

```text
-rw-r--r-- 1 awa awa 0 Dec  6 23:05 liste des achats.txt
rm: cannot remove 'liste': No such file or directory
rm: cannot remove 'des': No such file or directory
rm: cannot remove 'achats.txt': No such file or directory
```

`rm` a reçu trois noms, `liste`, `des` et `achats.txt`, dont aucun n'existe. Des guillemets font un seul argument :

```bash
rm "liste des achats.txt"
ls liste* 2>/dev/null || echo "plus de liste"
```

<p class="res">Résultat</p>

```text
plus de liste
```

Les **jokers** désignent plusieurs fichiers : `*` remplace n'importe quelle suite de caractères, `?` un seul caractère. C'est le shell qui les remplace par les noms trouvés, avant de lancer la commande :

```bash
ls *.csv *.log
ls /etc/*.conf | head -4
echo scripts/*.sh
```

<p class="res">Résultat</p>

```text
acces.log
livres.csv
/etc/adduser.conf
/etc/debconf.conf
/etc/deluser.conf
/etc/e2scrub.conf
scripts/bonjour.sh scripts/fragile.sh scripts/sauvegarde.sh scripts/statuts.sh scripts/verifier.sh
```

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

```bash
head -3 acces.log
tail -2 acces.log
wc -l acces.log livres.csv
```

<p class="res">Résultat</p>

```text
2026-12-05 09:04:34 192.168.1.35 GET /livres/abc 404 6ms
2026-12-05 09:14:42 192.168.1.21 GET /livres/9782070612758 200 19ms
2026-12-05 09:18:43 192.168.1.21 GET /sante 200 86ms
2026-12-05 12:31:28 10.0.0.7 GET /livres/9782253010692 200 8ms
2026-12-05 12:38:24 192.168.1.20 GET /livres/9782253096337 200 49ms
  38 acces.log
   7 livres.csv
  45 total
```

`head` montre le début, `tail` la fin, `wc -l` compte les lignes. Pour un long fichier, `less fichier` permet de défiler (espace, `/mot` pour chercher, `q` pour quitter). `tail -f fichier` suit un journal qui grandit : indispensable pour regarder un serveur travailler.

## Chercher dans un fichier

```bash
grep " 404 " acces.log
grep -c " 500 " acces.log
grep -i "hugo" livres.csv
```

<p class="res">Résultat</p>

```text
2026-12-05 09:04:34 192.168.1.35 GET /livres/abc 404 6ms
2026-12-05 09:27:08 192.168.1.20 GET /livres/abc 404 38ms
2026-12-05 09:52:38 10.0.0.7 GET /livres/9782070612759 404 73ms
2026-12-05 10:12:45 192.168.1.21 GET /livres/9782070612759 404 80ms
2026-12-05 11:33:23 192.168.1.20 GET /livres/978000000000 404 43ms
2026-12-05 12:07:23 192.168.1.35 GET /livres/978000000000 404 41ms
2
9782253096337;Les Misérables;Victor Hugo;1862;1
9782253009689;Notre-Dame de Paris;Victor Hugo;1831;1
```

`grep motif` garde les lignes qui contiennent le motif ; `-c` les compte, `-i` ignore la casse, `-v` garde celles qui ne le contiennent **pas**.

## Le tube

Les trois livres les plus consultés :

```bash
grep -o "/livres/[0-9]\{13\}" acces.log | sort | uniq -c | sort -rn | head -3
```

<p class="res">Résultat</p>

```text
      7 /livres/9782070612758
      6 /livres/9782070360024
      5 /livres/9782253010692
```

Lisez de gauche à droite : `grep -o` extrait les chemins `/livres/` suivis de 13 chiffres ; `sort` les trie, pour que les identiques se suivent ; `uniq -c` les compte ; `sort -rn` trie par nombre décroissant ; `head -3` garde les trois premiers. Le nombre de requêtes par heure :

```bash
cut -d" " -f2 acces.log | cut -c1-2 | sort | uniq -c
```

<p class="res">Résultat</p>

```text
     10 09
     11 10
      9 11
      8 12
```

`cut -d" " -f2` garde le 2e champ (séparé par des espaces) : l'heure ; `cut -c1-2` ses deux premiers caractères. Sur le fichier des livres, séparé par des points-virgules, les titres et auteurs triés par auteur :

```bash
tail -n +2 livres.csv | cut -d";" -f2,3 | sort -t";" -k2
```

<p class="res">Résultat</p>

```text
L'Étranger;Albert Camus
Les Trois Mousquetaires;Alexandre Dumas
Le Petit Prince;Antoine de Saint-Exupéry
Vingt mille lieues sous les mers;Jules Verne
Les Misérables;Victor Hugo
Notre-Dame de Paris;Victor Hugo
```

## Rediriger

| Écriture | Effet |
|---|---|
| `commande > fichier` | la sortie va dans le fichier (remplacé) |
| `commande >> fichier` | la sortie est ajoutée à la fin du fichier |
| `commande 2> fichier` | les **messages d'erreur** vont dans le fichier |
| `commande 2> /dev/null` | les messages d'erreur sont jetés |
| `commande < fichier` | le fichier devient l'entrée de la commande |

```bash
grep " 500 " acces.log > erreurs.txt
wc -l < erreurs.txt
date >> erreurs.txt
tail -1 erreurs.txt
ls fichier-absent 2> messages.txt || echo "code de ls : $?"
cat messages.txt
ls fichier-absent 2> /dev/null || echo "(message jeté)"
```

<p class="res">Résultat</p>

```text
2
Sun Dec  6 23:05:08 CET 2026
code de ls : 2
ls: cannot access 'fichier-absent': No such file or directory
(message jeté)
```

Un programme a deux sorties : la sortie standard (les résultats) et la sortie d'erreur (les messages). `>` ne redirige que la première : c'est pour cela qu'un message d'erreur reste à l'écran quand on redirige un résultat.

## Chercher des fichiers

```bash
find ~ -name "*.csv"
find /etc -name "*.conf" -newer /etc/hostname 2>/dev/null | head -3
find ~ -type f -size +2k
```

<p class="res">Résultat</p>

```text
/home/awa/livres.csv
/etc/resolv.conf
/home/awa/.bashrc
/home/awa/catalogue-1.0.jar
/home/awa/acces.log
```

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

```bash
id
grep -E "^(root|awa):" /etc/passwd
ls -l livres.csv
ls -ld /home/awa /etc/shadow
```

<p class="res">Résultat</p>

```text
uid=1000(awa) gid=1000(awa) groups=1000(awa)
root:x:0:0:root:/root:/bin/bash
awa:x:1000:1000::/home/awa:/bin/bash
-rwxr-xr-x 1 awa awa 374 Dec  6 22:52 livres.csv
-rw-r----- 1 root shadow  574 Dec  6 22:53 /etc/shadow
drwxr-xr-x 1 awa  awa    4096 Dec  6 23:05 /home/awa
```

`id` donne votre numéro d'utilisateur (`uid`), votre groupe principal et vos groupes. `/etc/passwd` liste les comptes : nom, numéro, groupe, dossier personnel, shell. Dans `-rw-r----- 1 root shadow ... /etc/shadow`, on lit :

| `-` | `rw-` | `r--` | `---` | `root` | `shadow` |
|---|---|---|---|---|---|
| type (fichier) | propriétaire : lire, écrire | groupe : lire | autres : rien | propriétaire | groupe |

`/etc/shadow` contient les mots de passe chiffrés : awa ne peut pas le lire.

```bash
cat /etc/shadow
```

<p class="res">Résultat</p>

```text
cat: /etc/shadow: Permission denied
```

## sudo

`sudo commande` exécute une commande en tant que `root`, si vous en avez le droit (fichier `/etc/sudoers`) :

```bash
sudo head -3 /etc/shadow | cut -d: -f1,2
```

<p class="res">Résultat</p>

```text
root:*
daemon:*
bin:*
```

Sur un vrai serveur, `sudo` demande **votre** mot de passe ; dans l'atelier, awa n'en a pas, et la règle `NOPASSWD` du Dockerfile l'en dispense. Toutes les actions faites par `sudo` sont journalisées.

## Utilisateurs et groupes

Koffi rejoint l'équipe ; awa et lui forment le groupe `bibliothecaires` :

```bash
sudo useradd --create-home --shell /bin/bash koffi
sudo groupadd bibliothecaires
sudo usermod --append --groups bibliothecaires awa
sudo usermod --append --groups bibliothecaires koffi
getent group bibliothecaires
id koffi
```

<p class="res">Résultat</p>

```text
bibliothecaires:x:1002:awa,koffi
uid=1001(koffi) gid=1001(koffi) groups=1001(koffi),1002(bibliothecaires)
```

`usermod --append --groups` ajoute un groupe sans retirer les autres : sans `--append`, l'utilisateur perdrait tous ses autres groupes secondaires.

## Un dossier partagé

```bash
sudo mkdir /srv/partage
sudo chown awa:bibliothecaires /srv/partage
sudo chmod 2770 /srv/partage
ls -ld /srv/partage
echo "acheter : Germinal" > /srv/partage/achats.txt
chmod 640 /srv/partage/achats.txt
ls -l /srv/partage
sudo -u koffi cat /srv/partage/achats.txt
```

<p class="res">Résultat</p>

```text
drwxrws--- 2 awa bibliothecaires 4096 Dec  6 23:05 /srv/partage
total 4
-rw-r----- 1 awa bibliothecaires 19 Dec  6 23:05 achats.txt
acheter : Germinal
```

`chown awa:bibliothecaires` change propriétaire et groupe. `chmod` change les droits, en octal : chaque chiffre additionne `r` = 4, `w` = 2, `x` = 1, pour le propriétaire, le groupe, les autres. `770` : tout pour le propriétaire et le groupe, rien pour les autres ; le `2` devant (bit **setgid**, le `s` de `rws`) fait que les fichiers créés dans le dossier appartiennent au groupe `bibliothecaires`, et non au groupe de leur créateur. `640` sur la liste : awa lit et écrit, le groupe lit. Koffi, du groupe, peut la lire ; un autre utilisateur, non :

```bash
sudo -u nobody cat /srv/partage/achats.txt
```

<p class="res">Résultat</p>

```text
cat: /srv/partage/achats.txt: Permission denied
```

## Les droits par défaut, et l'exécution

```bash
umask
touch nouveau.txt
mkdir nouveau-dossier
ls -ld nouveau*
```

<p class="res">Résultat</p>

```text
0022
drwxr-xr-x 2 awa awa 4096 Dec  6 23:05 nouveau-dossier
-rw-r--r-- 1 awa awa    0 Dec  6 23:05 nouveau.txt
```

Le **umask** retire des droits à la création : `022` retire l'écriture au groupe et aux autres, d'où `644` pour un fichier et `755` pour un dossier.

Un script ne s'exécute que s'il a le droit `x` :

```bash
chmod a-x scripts/bonjour.sh
ls -l scripts/bonjour.sh
./scripts/bonjour.sh Awa
```

<p class="res">Résultat</p>

```text
-rw-r--r-- 1 awa awa 455 Dec  6 22:57 scripts/bonjour.sh
bash: line 4: ./scripts/bonjour.sh: Permission denied
```

```bash
chmod u+x scripts/bonjour.sh
ls -l scripts/bonjour.sh
./scripts/bonjour.sh Awa
```

<p class="res">Résultat</p>

```text
-rwxr--r-- 1 awa awa 455 Dec  6 22:57 scripts/bonjour.sh
Bonsoir, Awa ! Il est 23:05 sur serveur.
```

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

```bash
java -version
```

<p class="res">Résultat</p>

```text
bash: line 2: java: command not found
```

Le code de retour `127` signifie « commande introuvable » : le shell a cherché `java` dans les dossiers de la variable `PATH` (chapitre 5), sans le trouver.

## Chercher, puis installer

`apt-get update` télécharge la liste à jour des paquets des dépôts (rien n'est installé) :

```bash
sudo apt-get update | tail -2
```

<p class="res">Résultat</p>

```text
Fetched 9427 kB in 11s (861 kB/s)
Reading package lists...
```

```bash
apt-cache search --names-only "openjdk-.*-jre-headless"
apt-cache policy openjdk-17-jre-headless | sed -n "1,3p"
```

<p class="res">Résultat</p>

```text
openjdk-17-jre-headless - OpenJDK Java runtime, using Hotspot JIT (headless)
openjdk-17-jre-headless:
  Installed: (none)
  Candidate: 17.0.21.1+2-1~deb12u1
```

Debian 12 propose OpenJDK 17 : `jre` pour exécuter seulement, `jdk` pour aussi compiler ; `headless` : sans interface graphique, ce qu'il faut sur un serveur. `apt-cache policy` donne la version qui serait installée.

```bash
sudo DEBIAN_FRONTEND=noninteractive apt-get install --yes --no-install-recommends \
    openjdk-17-jre-headless > installation.log 2>&1
grep -c "^Setting up" installation.log
java -version
command -v java
readlink -f "$(command -v java)"
```

<p class="res">Résultat</p>

```text
25
openjdk version "17.0.21.1" 2026-11-17
OpenJDK Runtime Environment (build 17.0.21.1+2-1-deb12u1-Debian)
OpenJDK 64-Bit Server VM (build 17.0.21.1+2-1-deb12u1-Debian, mixed mode, sharing)
/usr/bin/java
/usr/lib/jvm/java-17-openjdk-amd64/bin/java
```

25 paquets ont été installés : Java et ses dépendances. `/usr/bin/java` est un lien vers le vrai programme, dans `/usr/lib/jvm` : Debian peut ainsi installer plusieurs Java et choisir lequel `java` désigne (`update-alternatives`).

## Ce qui est installé

```bash
dpkg -l openjdk-17-jre-headless | tail -1
dpkg -L openjdk-17-jre-headless | grep -c "^/usr/lib/jvm"
dpkg -S /usr/bin/curl
```

<p class="res">Résultat</p>

```text
ii  openjdk-17-jre-headless:amd64 17.0.21.1+2-1~deb12u1 amd64        OpenJDK Java runtime, using Hotspot JIT (headless)
268
curl: /usr/bin/curl
```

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

```bash
CATALOGUE_DONNEES=livres.csv nohup java -jar catalogue-1.0.jar > catalogue.log 2>&1 &
sleep 2
cat catalogue.log
curl -s localhost:8080/sante
```

<p class="res">Résultat</p>

```text
2026-12-06 23:06:55 catalogue 1.0 démarré sur le port 8080, données : /home/awa/livres.csv, processus 3784
ok, version 1.0
```

`CATALOGUE_DONNEES=livres.csv` passe une variable d'environnement au seul programme lancé ; `nohup` le protège de la fermeture du terminal ; `> catalogue.log 2>&1` envoie ses deux sorties dans un fichier ; `&` le lance en **arrière-plan** : le shell rend la main tout de suite. Le catalogue lit sa configuration ainsi :

```java
int port = Integer.parseInt(System.getenv().getOrDefault("CATALOGUE_PORT", "8080"));
Path donnees = Path.of(System.getenv().getOrDefault("CATALOGUE_DONNEES", "livres.csv"));
```

## Observer

```bash
pgrep -a java
ps -o pid,ppid,user,rss,etime,comm -C java
ps -ef | head -4
```

<p class="res">Résultat</p>

```text
3784 java -jar catalogue-1.0.jar
    PID    PPID USER       RSS     ELAPSED COMMAND
   3784       1 awa      49304       00:02 java
UID          PID    PPID  C STIME TTY          TIME CMD
root           1       0  0 23:04 ?        00:00:00 /sbin/init
root          29       1  0 23:04 ?        00:00:00 /lib/systemd/systemd-journald
root          45       1  0 23:04 ?        00:00:00 /usr/sbin/cron -f
```

`pgrep -a java` trouve les processus par leur nom. `ps -o` choisit les colonnes : `PPID` est le parent (1 : systemd a adopté le programme quand le shell qui l'avait lancé s'est terminé), `RSS` la mémoire réelle en Ko, `ELAPSED` le temps écoulé. `ps -ef` liste tout : le processus 1 est `systemd` (`/sbin/init`).

Le noyau décrit chaque processus dans `/proc/PID` :

```bash
pid=$(pgrep java)
tr "\0" "\n" < /proc/$pid/environ | grep CATALOGUE
grep -E "^(Name|State|Threads|VmRSS)" /proc/$pid/status
readlink /proc/$pid/cwd
```

<p class="res">Résultat</p>

```text
CATALOGUE_DONNEES=livres.csv
Name:	java
State:	S (sleeping)
VmRSS:	   49304 kB
Threads:	21
/home/awa
```

L'environnement du processus, son état, sa mémoire, ses 21 fils d'exécution (*threads*, ceux de la JVM), son dossier courant : tout se lit comme des fichiers. `top` (ou `htop`, à installer) affiche les processus en continu, triés par consommation.

## Arrêter : TERM et KILL

`kill PID` envoie le signal `TERM` (numéro 15). Le catalogue a prévu ce cas :

```java
// Exécuté quand on demande l'arrêt (signal TERM, Ctrl+C) ; jamais après un KILL.
Runtime.getRuntime().addShutdownHook(new Thread(() -> {
    journal("arrêt propre demandé : le serveur s'arrête");
    serveur.stop(0);
}));
```

```bash
kill $(pgrep java)
sleep 1
tail -2 catalogue.log
pgrep java || echo "plus aucun java"
```

<p class="res">Résultat</p>

```text
2026-12-06 23:06:57 GET /sante 200
2026-12-06 23:06:58 arrêt propre demandé : le serveur s'arrête
plus aucun java
```

La JVM a exécuté le *shutdown hook* : « arrêt propre demandé ». Avec `kill -9` (signal `KILL`), le noyau arrête le processus sans le prévenir :

```bash
CATALOGUE_DONNEES=livres.csv nohup java -jar catalogue-1.0.jar > catalogue.log 2>&1 &
sleep 2
kill -9 $(pgrep java)
sleep 1
tail -1 catalogue.log
pgrep java || echo "plus aucun java"
```

<p class="res">Résultat</p>

```text
bash: line 5:  3845 Killed                  CATALOGUE_DONNEES=livres.csv nohup java -jar catalogue-1.0.jar > catalogue.log 2>&1
2026-12-06 23:07:00 catalogue 1.0 démarré sur le port 8080, données : /home/awa/livres.csv, processus 3845
plus aucun java
```

Pas de message d'arrêt : le programme n'a rien pu faire. Le shell signale « Killed ».

<div class="box piege" markdown="1">
Piège : `kill -9` d'abord

`kill -9` « marche toujours », d'où l'habitude de commencer par lui. Mais un programme tué ainsi ne ferme pas ses fichiers ni ses connexions, n'achève pas ses transactions, ne vide pas ses tampons : un fichier à moitié écrit, une base qui attend une validation. On envoie d'abord `TERM`, on attend quelques secondes, et `KILL` seulement si le programme ne répond plus. C'est exactement ce que fait systemd (chapitre 6).
</div>

## Ressources de la machine

```bash
uptime
free -m
df -h / | tail -1
nproc
```

<p class="res">Résultat</p>

```text
 23:07:02 up  5:37,  0 user,  load average: 22.69, 14.40, 10.26
               total        used        free      shared  buff/cache   available
Mem:            4415        2878         184         986        2517        1537
Swap:           8192         820        7371
overlay        1007G   18G  938G   2% /
2
```

`uptime` : depuis quand la machine tourne, et la **charge** (le nombre moyen de processus qui veulent le processeur, sur 1, 5 et 15 minutes) ; `free -m` : la mémoire en Mo ; `df -h /` : la place sur le disque ; `nproc` : le nombre de processeurs. La charge élevée vient ici de la machine Windows qui héberge Docker, très occupée au moment de l'exécution.

## Codes de retour et environnement

Chaque commande se termine par un **code de retour** : `0` pour un succès, autre chose pour un échec. `$?` donne celui de la dernière commande ; `&&` enchaîne si la précédente a réussi, `||` si elle a échoué :

```bash
grep -q Hugo livres.csv
echo "grep a trouvé : code $?"
grep -q Zola livres.csv || echo "grep n a rien trouvé : code $?"
ls fichier-absent 2>/dev/null || echo "ls a échoué : code $?"
grep -q Verne livres.csv && echo "Verne est au catalogue"
```

<p class="res">Résultat</p>

```text
grep a trouvé : code 0
grep n a rien trouvé : code 1
ls a échoué : code 2
Verne est au catalogue
```

Les **variables d'environnement** sont transmises par un processus à ceux qu'il lance. `PATH` dit où chercher les commandes ; `export` rend une variable visible des programmes lancés ensuite :

```bash
echo "HOME=$HOME"
echo "PATH=$PATH"
export CATALOGUE_PORT=9090
env | grep CATALOGUE
CATALOGUE_DONNEES=livres.csv nohup java -jar catalogue-1.0.jar > catalogue-9090.log 2>&1 &
sleep 2
curl -s localhost:9090/sante
kill $(pgrep java)
```

<p class="res">Résultat</p>

```text
HOME=/home/awa
PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin
CATALOGUE_PORT=9090
ok, version 1.0
```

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

```bash
sudo tee /etc/systemd/system/catalogue.service > /dev/null <<FIN
[Unit]
Description=Le catalogue de la bibliothèque (version d essai)
After=network.target

[Service]
User=awa
WorkingDirectory=/home/awa
Environment=CATALOGUE_DONNEES=/home/awa/livres.csv LANG=C.UTF-8
ExecStart=/usr/bin/java -jar /home/awa/catalogue-1.0.jar
Restart=on-failure
RestartSec=2

[Install]
WantedBy=multi-user.target
FIN
sudo systemctl daemon-reload
sudo systemctl start catalogue
sleep 2
systemctl status catalogue --no-pager | head -9
```

<p class="res">Résultat</p>

```text
● catalogue.service - Le catalogue de la bibliothèque (version d essai)
     Loaded: loaded (/etc/systemd/system/catalogue.service; disabled; preset: enabled)
     Active: active (running) since Sun 2026-12-06 23:07:10 CET; 2s ago
   Main PID: 3951 (java)
      Tasks: 21 (limit: 5287)
     Memory: 22.5M
        CPU: 589ms
     CGroup: /docker/7a730ae15113cf9818c1beac229a3bef56a28f60d83adc08f65bf51a0a66aa1a/system.slice/catalogue.service
             └─3951 /usr/bin/java -jar /home/awa/catalogue-1.0.jar
```

`[Unit]` décrit le service et ce qu'il attend (`After=network.target`) ; `[Service]` dit comment le lancer : sous quel utilisateur, dans quel dossier, avec quel environnement, quelle commande (chemin complet), et quand le relancer ; `[Install]` dit quand l'activer. `daemon-reload` fait relire les unités ; `systemctl start` démarre ; `status` résume : actif, PID, mémoire, processus.

## Le journal

```bash
curl -s localhost:8080/livres | head -2
sudo journalctl -u catalogue --no-pager | tail -3
```

<p class="res">Résultat</p>

```text
isbn;titre;auteur;annee;exemplaires
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
Dec 06 23:07:10 serveur systemd[1]: Started catalogue.service - Le catalogue de la bibliothèque (version d essai).
Dec 06 23:07:11 serveur java[3951]: 2026-12-06 23:07:11 catalogue 1.0 démarré sur le port 8080, données : /home/awa/livres.csv, processus 3951
Dec 06 23:07:13 serveur java[3951]: 2026-12-06 23:07:13 GET /livres 200
```

Ce que le programme écrit sur sa sortie arrive dans le **journal**, avec la date et le nom du service. `journalctl -u catalogue` le lit, `-f` le suit en direct, `--since "10 min ago"` filtre. Il faut `sudo`, ou appartenir au groupe `adm`, pour lire les messages des services.

## La panne

```bash
sudo kill -9 $(pgrep java)
sleep 4
sudo journalctl -u catalogue --no-pager | grep -E "status=9|Scheduled restart|démarré" | tail -3
systemctl is-active catalogue
```

<p class="res">Résultat</p>

```text
Dec 06 23:07:14 serveur systemd[1]: catalogue.service: Main process exited, code=killed, status=9/KILL
Dec 06 23:07:16 serveur systemd[1]: catalogue.service: Scheduled restart job, restart counter is at 1.
Dec 06 23:07:16 serveur java[3995]: 2026-12-06 23:07:16 catalogue 1.0 démarré sur le port 8080, données : /home/awa/livres.csv, processus 3995
active
```

`Restart=on-failure` : le processus a été tué (`status=9/KILL`), systemd l'a relancé deux secondes plus tard (`RestartSec=2`). Le service est de nouveau actif, sans personne.

## Au démarrage de la machine

```bash
sudo systemctl enable catalogue 2>&1
systemctl is-enabled catalogue
```

<p class="res">Résultat</p>

```text
Created symlink /etc/systemd/system/multi-user.target.wants/catalogue.service → /etc/systemd/system/catalogue.service.
enabled
```

`enable` crée un lien : le service démarrera avec la machine. On redémarre le serveur, depuis Windows :

```bash
# sous Windows, dans Git Bash (dossier bibliotheque-linux)
docker restart serveur > /dev/null
sleep 8
docker exec serveur systemctl is-active catalogue
docker exec serveur curl -s localhost:8080/sante
```

<p class="res">Résultat</p>

```text
active
ok, version 1.0
```

## L'arrêt, et le code 143

```bash
sudo systemctl stop catalogue
sudo journalctl -u catalogue --no-pager | tail -4
sudo systemctl start catalogue
```

<p class="res">Résultat</p>

```text
Dec 06 23:08:02 serveur systemd[1]: catalogue.service: Main process exited, code=exited, status=143/n/a
Dec 06 23:08:02 serveur systemd[1]: catalogue.service: Failed with result 'exit-code'.
Dec 06 23:08:02 serveur systemd[1]: Stopped catalogue.service - Le catalogue de la bibliothèque (version d essai).
Dec 06 23:08:03 serveur systemd[1]: catalogue.service: Consumed 2.261s CPU time.
```

systemd envoie `TERM`, et le catalogue s'arrête proprement... mais systemd note un **échec** : la JVM se termine avec le code 143 (128 + 15, le numéro du signal `TERM`), que systemd ne connaît pas comme un succès. Une surcharge (*drop-in*) corrige l'unité sans la réécrire :

```bash
sudo mkdir -p /etc/systemd/system/catalogue.service.d
printf "[Service]\nSuccessExitStatus=143\n" | sudo tee /etc/systemd/system/catalogue.service.d/java.conf
sudo systemctl daemon-reload
sudo systemctl restart catalogue
sleep 2
sudo systemctl stop catalogue
sudo journalctl -u catalogue --no-pager | tail -2
sudo systemctl start catalogue
```

<p class="res">Résultat</p>

```text
[Service]
SuccessExitStatus=143
Dec 06 23:08:16 serveur systemd[1]: catalogue.service: Deactivated successfully.
Dec 06 23:08:16 serveur systemd[1]: Stopped catalogue.service - Le catalogue de la bibliothèque (version d essai).
```

`Deactivated successfully` : l'arrêt est maintenant compris. Toutes les unités Java devraient porter `SuccessExitStatus=143`.

<div class="box piege" markdown="1">
Piège : un service ne voit pas votre environnement

Dans votre terminal, `LANG`, `PATH` et vos variables sont réglés par vos fichiers de démarrage ; un service n'en reçoit rien. Sans `LANG=C.UTF-8` dans l'unité, le catalogue écrirait des « ? » à la place des accents dans le journal ; sans chemin complet dans `ExecStart`, une commande trouvée dans votre terminal est introuvable pour systemd. Tout ce dont le service a besoin s'écrit dans l'unité (`Environment=`, `EnvironmentFile=`).
</div>

## Les services de la machine

```bash
systemctl list-units --type=service --state=running --no-pager --no-legend
```

<p class="res">Résultat</p>

```text
  catalogue.service        loaded active running Le catalogue de la bibliothèque (version d essai)
  cron.service             loaded active running Regular background program processing daemon
  dbus.service             loaded active running D-Bus System Message Bus
  ssh.service              loaded active running OpenBSD Secure Shell server
  systemd-journald.service loaded active running Journal Service
```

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

```bash
ip -brief address
hostname -I
```

<p class="res">Résultat</p>

```text
lo               UNKNOWN        127.0.0.1/8 ::1/128 
eth0@if178       UP             172.19.0.2/16 
172.19.0.2
```

`lo` est l'interface locale (127.0.0.1, la machine elle-même) ; `eth0`, la carte réseau, ici sur le réseau Docker `biblio-linux`.

```bash
ss -tln
ss -tlnp | grep java
```

<p class="res">Résultat</p>

```text
State  Recv-Q Send-Q Local Address:Port  Peer Address:PortProcess
LISTEN 0      4096      127.0.0.11:45617      0.0.0.0:*          
LISTEN 0      128          0.0.0.0:22         0.0.0.0:*          
LISTEN 0      50                 *:8080             *:*          
LISTEN 0      128             [::]:22            [::]:*          
LISTEN 0      50                 *:8080             *:*    users:(("java",pid=168,fd=5))
```

`ss -tln` : les ports TCP en écoute (`-t`), sans traduire les numéros (`-n`). 22 : le serveur SSH ; 8080 : le catalogue (`-p` montre le processus, pour ceux d'awa) ; `127.0.0.11` est le serveur de noms intégré à Docker. Une adresse `0.0.0.0` ou `*` accepte les connexions de partout, `127.0.0.1` de la machine seulement.

## Depuis le poste

```bash
# sur la machine poste
getent hosts serveur
ping -c 2 serveur | tail -2
curl -s http://serveur:8080/sante
```

<p class="res">Résultat</p>

```text
172.19.0.2      serveur
2 packets transmitted, 2 received, 0% packet loss, time 1002ms
rtt min/avg/max/mdev = 0.076/1.011/1.947/0.935 ms
ok, version 1.0
```

Le nom `serveur` est traduit en adresse (`getent hosts`), la machine répond (`ping`), et le catalogue aussi (`curl`).

## SSH avec une clé

Une **paire de clés** : la clé **privée** reste sur le poste, secrète ; la clé **publique** se dépose sur les serveurs. Le serveur prouve que vous détenez la clé privée sans qu'elle voyage.

```bash
# sur la machine poste
ssh-keygen -t ed25519 -N "" -C "awa@poste" -f ~/.ssh/id_ed25519 > /dev/null
ls -l ~/.ssh
```

<p class="res">Résultat</p>

```text
Created directory '/home/awa/.ssh'.
total 8
-rw------- 1 awa awa 399 Dec  6 23:08 id_ed25519
-rw-r--r-- 1 awa awa  91 Dec  6 23:08 id_ed25519.pub
```

`-N ""` : sans phrase de passe, pour l'atelier ; sur votre vrai poste, mettez-en une. Remarquez les droits : `600` pour la clé privée, que seul son propriétaire peut lire. La clé n'est pas encore connue du serveur :

```bash
# sur la machine poste
ssh -o StrictHostKeyChecking=accept-new -o BatchMode=yes serveur hostname
```

<p class="res">Résultat</p>

```text
Warning: Permanently added 'serveur' (ED25519) to the list of known hosts.
awa@serveur: Permission denied (publickey).
```

À la première connexion, SSH a enregistré l'empreinte du serveur (`known_hosts`) : s'il changeait un jour, SSH refuserait de se connecter. Il faut déposer la clé publique dans `~/.ssh/authorized_keys` du serveur. D'habitude, `ssh-copy-id serveur` le fait, avec le mot de passe ; ici, les mots de passe sont interdits, et l'administrateur la dépose depuis Windows :

```bash
# sous Windows, dans Git Bash (dossier bibliotheque-linux)
docker exec poste cat /home/awa/.ssh/id_ed25519.pub \
  | docker exec -i -u awa serveur sh -c "mkdir -p ~/.ssh && cat >> ~/.ssh/authorized_keys"
docker exec -u awa serveur sh -c "chmod 700 ~/.ssh && chmod 600 ~/.ssh/authorized_keys && ls -la ~/.ssh"
```

<p class="res">Résultat</p>

```text
total 16
drwx------ 2 awa awa 4096 Dec  6 23:08 .
drwxr-xr-x 1 awa awa 4096 Dec  6 23:08 ..
-rw------- 1 awa awa   91 Dec  6 23:08 authorized_keys
```

```bash
# sur la machine poste
ssh serveur "hostname; whoami; uptime"
echo "Germinal, Zola : à commander" > note.txt
scp note.txt serveur:
ssh serveur cat note.txt
```

<p class="res">Résultat</p>

```text
serveur
awa
 23:08:27 up  5:38,  0 user,  load average: 49.67, 25.07, 14.37
Germinal, Zola : à commander
```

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

```bash
#!/bin/bash
# Premier script : une variable, un argument, une condition, une commande dans une chaîne.
nom=${1:-inconnu}                 # le premier argument, ou « inconnu » s'il manque
heure=$(date +%H)                 # $( ) : la sortie d'une commande
if [ "$heure" -lt 12 ]; then
    salut="Bonjour"
elif [ "$heure" -lt 18 ]; then
    salut="Bon après-midi"
else
    salut="Bonsoir"
fi
echo "$salut, $nom ! Il est $(date +%H:%M) sur $(hostname)."
```

```bash
./scripts/bonjour.sh Awa
./scripts/bonjour.sh
```

<p class="res">Résultat</p>

```text
Bonsoir, Awa ! Il est 23:08 sur serveur.
Bonsoir, inconnu ! Il est 23:08 sur serveur.
```

La première ligne, `#!/bin/bash` (le *shebang*), dit quel programme exécute le fichier. `nom=valeur` (sans espaces autour du `=`) crée une variable, `$nom` la lit, `${1:-inconnu}` donne le premier argument ou une valeur par défaut, `$(commande)` la sortie d'une commande. `[ ... ]` teste : `-lt` (inférieur), `-eq`, `-gt`, `-z` (chaîne vide), `-f` (fichier existant), `-r` (lisible).

## Boucles, fonctions et erreurs

```bash
#!/bin/bash
# Compte les réponses d'un journal d'accès par code de statut.
# Usage : statuts.sh FICHIER
set -euo pipefail

compter() {                        # une fonction : $1 est son premier argument
    grep -c " $1 " "$journal" || true
}

journal=$1
if [ ! -r "$journal" ]; then
    echo "fichier illisible : $journal" >&2
    exit 1
fi
total=$(wc -l < "$journal")
echo "$total requêtes dans $journal"
for statut in 200 404 500; do
    n=$(compter "$statut")
    echo "  $statut : $n ($(( n * 100 / total )) %)"
done
```

```bash
chmod +x scripts/*.sh
./scripts/statuts.sh acces.log
```

<p class="res">Résultat</p>

```text
38 requêtes dans acces.log
  200 : 30 (78 %)
  404 : 6 (15 %)
  500 : 2 (5 %)
```

`for statut in 200 404 500` parcourt une liste ; `compter` est une fonction, appelée comme une commande ; `$(( ))` calcule. Un message d'erreur va sur la sortie d'erreur (`>&2`), et `exit 1` signale l'échec à qui a lancé le script :

```bash
./scripts/statuts.sh absent.log
echo "jamais affiché"
```

<p class="res">Résultat</p>

```text
fichier illisible : absent.log
```

## set -euo pipefail

Sans précaution, bash continue après une erreur :

```bash
#!/bin/bash
# Un script fragile : si le cd échoue, la suite s'exécute quand même... dans le mauvais dossier.
cd /home/awa/brouillons
echo "fichiers à effacer dans $(pwd) :"
ls *.csv
```

```bash
./scripts/fragile.sh || true
```

<p class="res">Résultat</p>

```text
./scripts/fragile.sh: line 3: cd: /home/awa/brouillons: No such file or directory
fichiers à effacer dans /home/awa :
livres.csv
```

Le `cd` a échoué, et la suite s'est exécutée dans le dossier personnel : si la dernière ligne avait été `rm *.csv`, `livres.csv` aurait disparu. La ligne `set -euo pipefail`, en tête de script, l'évite : `-e` arrête le script à la première commande en échec, `-u` refuse une variable non définie, `-o pipefail` fait échouer un tube si l'une de ses commandes échoue.

<div class="box piege" markdown="1">
Piège : `rm -rf "$dossier/"*` avec une variable vide

Si `dossier` est vide, la commande devient `rm -rf /*` : tout le système. `set -u` arrête le script sur une variable non définie, mais pas sur une variable définie et vide. Vérifiez les variables avant toute suppression (`[ -n "$dossier" ] || exit 1`), mettez-les entre guillemets, et préférez un chemin qui ne peut pas devenir la racine.
</div>

## Une sauvegarde avec rotation

```bash
#!/bin/bash
# Sauvegarde un dossier dans une archive datée, et ne garde que les 3 plus récentes.
# Usage : sauvegarde.sh DOSSIER DESTINATION
set -euo pipefail

source=$1
destination=$2
garder=3

mkdir -p "$destination"
archive="$destination/sauvegarde-$(date +%Y%m%d-%H%M%S).tar.gz"
tar -czf "$archive" -C "$(dirname "$source")" "$(basename "$source")"
echo "archive créée : $archive ($(du -h "$archive" | cut -f1))"

# les plus récentes d'abord ; tout ce qui vient après la 3e est supprimé
ls -1t "$destination"/sauvegarde-*.tar.gz | tail -n +$((garder + 1)) | while read -r vieille; do
    rm -- "$vieille"
    echo "ancienne archive supprimée : $vieille"
done
```

```bash
for i in 1 2 3 4; do
    ./scripts/sauvegarde.sh /home/awa/atelier /home/awa/sauvegardes
    sleep 1
done
ls -1 sauvegardes
tar -tzf "$(ls -1t sauvegardes/*.tar.gz | head -1)"
```

<p class="res">Résultat</p>

```text
archive créée : /home/awa/sauvegardes/sauvegarde-20261206-230831.tar.gz (4.0K)
archive créée : /home/awa/sauvegardes/sauvegarde-20261206-230832.tar.gz (4.0K)
archive créée : /home/awa/sauvegardes/sauvegarde-20261206-230833.tar.gz (4.0K)
archive créée : /home/awa/sauvegardes/sauvegarde-20261206-230835.tar.gz (4.0K)
ancienne archive supprimée : /home/awa/sauvegardes/sauvegarde-20261206-230831.tar.gz
sauvegarde-20261206-230832.tar.gz
sauvegarde-20261206-230833.tar.gz
sauvegarde-20261206-230835.tar.gz
atelier/
atelier/projets/
atelier/projets/catalogue/
atelier/projets/catalogue/notes.txt
```

Quatre sauvegardes, trois gardées : la plus ancienne a été supprimée. `tar -czf` crée une archive compressée, `tar -tzf` en liste le contenu, sans l'extraire.

## Vérifier, et planifier

```bash
#!/bin/bash
# Le catalogue répond-il ? Code de retour 0 si oui, 1 sinon (pour cron, ou pour && et ||).
adresse=${1:-http://localhost:8080/sante}
if reponse=$(curl --silent --fail --max-time 3 "$adresse"); then
    echo "$(date '+%F %T') ok : $reponse"
else
    echo "$(date '+%F %T') ÉCHEC : $adresse ne répond pas" >&2
    exit 1
fi
```

```bash
./scripts/verifier.sh && echo "tout va bien"
./scripts/verifier.sh http://localhost:9999/sante || echo "alerte : le catalogue ne répond pas"
```

<p class="res">Résultat</p>

```text
2026-12-06 23:08:36 ok : ok, version 1.0
tout va bien
2026-12-06 23:08:36 ÉCHEC : http://localhost:9999/sante ne répond pas
alerte : le catalogue ne répond pas
```

Un script qui répond par son code de retour se combine avec `&&` et `||`. **cron** lance des commandes à heure fixe ; chaque ligne de la `crontab` a cinq champs : minute, heure, jour du mois, mois, jour de la semaine (`*` = tous) :

| Ligne | Quand |
|---|---|
| `*/5 * * * *` | toutes les 5 minutes |
| `30 2 * * *` | chaque jour à 2 h 30 |
| `0 7 * * 1` | chaque lundi à 7 h |

```bash
echo "* * * * * /home/awa/scripts/verifier.sh >> /home/awa/verification.log 2>&1" | crontab -
crontab -l
systemctl is-active cron
sleep 70
cat verification.log
crontab -r
```

<p class="res">Résultat</p>

```text
* * * * * /home/awa/scripts/verifier.sh >> /home/awa/verification.log 2>&1
active
2026-12-06 23:09:01 ok : ok, version 1.0
```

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

```bash
# sous Windows, dans Git Bash (dossier bibliotheque-linux)
bash catalogue/construire.sh 1.1
docker cp catalogue/catalogue-1.0.jar poste:/home/awa/
docker cp catalogue/catalogue-1.1.jar poste:/home/awa/
docker cp deploiement/deployer.sh poste:/home/awa/
docker exec poste chown awa:awa /home/awa/catalogue-1.0.jar /home/awa/catalogue-1.1.jar /home/awa/deployer.sh
docker exec poste chmod +x /home/awa/deployer.sh
```

<p class="res">Résultat</p>

```text
3527 catalogue-1.1.jar
```

## Préparer le serveur, une fois

L'unité définitive :

```ini
# Le catalogue, installé comme un vrai service (chapitre 9).
[Unit]
Description=Le catalogue de la bibliothèque
After=network.target

[Service]
# un utilisateur à lui, sans mot de passe ni shell : s'il est piraté, il ne peut presque rien
User=catalogue
Group=catalogue
EnvironmentFile=/etc/catalogue/catalogue.env
# un service ne reçoit pas l'environnement de votre session : sans LANG, Java écrit « ? » à la place des accents
Environment=LANG=C.UTF-8
ExecStart=/usr/bin/java -Xmx128m -jar /opt/catalogue/catalogue.jar
# Java finit avec le code 143 quand on lui demande de s'arrêter (signal TERM) : c'est un arrêt normal
SuccessExitStatus=143
Restart=on-failure
RestartSec=2
# protections : le service ne voit le disque qu'en lecture, sauf son dossier de données
ProtectSystem=strict
ProtectHome=true
ReadWritePaths=/var/lib/catalogue
NoNewPrivileges=true

[Install]
WantedBy=multi-user.target
```

`User=catalogue` : un utilisateur **système**, sans mot de passe ni shell, qui ne sert qu'à ce service. `ProtectSystem=strict` rend tout le disque en lecture seule pour le service, sauf `ReadWritePaths` ; `ProtectHome` lui cache les dossiers personnels ; `NoNewPrivileges` l'empêche de gagner des droits. `-Xmx128m` limite la mémoire de la JVM. Le script de préparation crée l'utilisateur, les dossiers et installe les unités :

```bash
#!/bin/bash
# À lancer une fois, avec sudo, sur le serveur : l'utilisateur, les dossiers, les services.
set -euo pipefail
ici=$(dirname "$0")

useradd --system --no-create-home --shell /usr/sbin/nologin catalogue
install -d -o root -g root -m 755 /opt/catalogue /etc/catalogue
install -d -o catalogue -g catalogue -m 750 /var/lib/catalogue
install -o root -g catalogue -m 640 "$ici/catalogue.env" /etc/catalogue/catalogue.env
install -o catalogue -g catalogue -m 640 "$ici/../livres.csv" /var/lib/catalogue/livres.csv
install -m 755 "$ici/../scripts/sauvegarde.sh" /usr/local/bin/sauvegarde.sh
install -m 644 "$ici"/catalogue.service "$ici"/sauvegarde-catalogue.* /etc/systemd/system/
systemctl daemon-reload
systemctl enable catalogue.service sauvegarde-catalogue.timer
systemctl start sauvegarde-catalogue.timer
echo "serveur prêt"
```

`install` copie un fichier en fixant en même temps propriétaire, groupe et droits. On retire le service d'essai du chapitre 6, puis on prépare :

```bash
sudo systemctl disable --now catalogue 2>&1
sudo rm /etc/systemd/system/catalogue.service
sudo ./deploiement/preparer-serveur.sh 2>&1
```

<p class="res">Résultat</p>

```text
Removed "/etc/systemd/system/multi-user.target.wants/catalogue.service".
Created symlink /etc/systemd/system/multi-user.target.wants/catalogue.service → /etc/systemd/system/catalogue.service.
Created symlink /etc/systemd/system/timers.target.wants/sauvegarde-catalogue.timer → /etc/systemd/system/sauvegarde-catalogue.timer.
serveur prêt
```

## Déployer depuis le poste

```bash
#!/bin/bash
# Depuis le poste : envoie une version du catalogue sur le serveur, l'active, et vérifie.
# Usage : ./deployer.sh VERSION
set -euo pipefail

version=$1
serveur=serveur
jar=catalogue-$version.jar

echo "1. envoi de $jar"
scp -q "$jar" "$serveur:/tmp/$jar"
echo "2. installation et redémarrage"
ssh "$serveur" "sudo install -o root -g root -m 644 /tmp/$jar /opt/catalogue/$jar \
    && sudo ln -sfn /opt/catalogue/$jar /opt/catalogue/catalogue.jar \
    && sudo systemctl restart catalogue && rm /tmp/$jar"
echo "3. vérification"
for essai in 1 2 3 4 5 6 7 8 9 10; do
    if reponse=$(curl --silent --fail "http://$serveur:8080/sante"); then
        echo "   le serveur répond : $reponse"
        exit 0
    fi
    sleep 1
done
echo "   le serveur ne répond pas : voir sudo journalctl -u catalogue" >&2
exit 1
```

Le JAR est installé sous son numéro de version, et un **lien symbolique** `catalogue.jar` désigne la version active : changer de version, c'est changer le lien.

```bash
# sur la machine poste
./deployer.sh 1.1
```

<p class="res">Résultat</p>

```text
1. envoi de catalogue-1.1.jar
2. installation et redémarrage
3. vérification
   le serveur répond : ok, version 1.1
```

## Contrôler

```bash
systemctl is-active catalogue
ps -o user:10,pid,rss,cmd -C java
ls -l /opt/catalogue
sudo journalctl -u catalogue --no-pager | tail -1
```

<p class="res">Résultat</p>

```text
active
USER           PID   RSS CMD
catalogue      495 48092 /usr/bin/java -Xmx128m -jar /opt/catalogue/catalogue.jar
total 4
-rw-r--r-- 1 root root 3527 Dec  6 23:09 catalogue-1.1.jar
lrwxrwxrwx 1 root root   32 Dec  6 23:09 catalogue.jar -> /opt/catalogue/catalogue-1.1.jar
Dec 06 23:09:57 serveur java[495]: 2026-12-06 23:09:57 GET /sante 200
```

Le catalogue tourne sous l'utilisateur `catalogue`, et le lien désigne la 1.1. L'utilisateur du service ne peut pas modifier son propre programme :

```bash
sudo -u catalogue touch /opt/catalogue/pirate.txt
```

<p class="res">Résultat</p>

```text
touch: cannot touch '/opt/catalogue/pirate.txt': Permission denied
```

Si le catalogue avait une faille, l'attaquant obtiendrait les droits de `catalogue` : il ne pourrait ni remplacer le programme, ni lire les dossiers personnels, ni écrire ailleurs que dans `/var/lib/catalogue`.

## La sauvegarde de la nuit

```ini
[Unit]
Description=Sauvegarde du catalogue, chaque nuit

[Timer]
OnCalendar=*-*-* 02:30:00
Persistent=true

[Install]
WantedBy=timers.target
```

```bash
systemctl list-timers sauvegarde-catalogue.timer --no-pager
sudo systemctl start sauvegarde-catalogue.service
sudo journalctl -u sauvegarde-catalogue --no-pager | grep archive
sudo ls /var/backups/catalogue
```

<p class="res">Résultat</p>

```text
NEXT                        LEFT          LAST PASSED UNIT                       ACTIVATES
Mon 2026-12-07 02:30:00 CET 3h 20min left -    -      sauvegarde-catalogue.timer sauvegarde-catalogue.service

1 timers listed.
Pass --all to see loaded but inactive timers, too.
Dec 06 23:09:58 serveur sauvegarde.sh[544]: archive créée : /var/backups/catalogue/sauvegarde-20261206-230958.tar.gz (4.0K)
sauvegarde-20261206-230958.tar.gz
```

Le timer lancera la sauvegarde chaque nuit à 2 h 30 ; `Persistent=true` la rattrape au démarrage si la machine était éteinte à l'heure prévue. On l'a lancée une fois à la main pour vérifier : le script du chapitre 8 a servi tel quel.

## Revenir en arrière

La version 1.1 pose un problème ? On redéploie la 1.0, toujours présente sur le poste :

```bash
# sur la machine poste
./deployer.sh 1.0
ssh serveur ls -l /opt/catalogue/catalogue.jar
```

<p class="res">Résultat</p>

```text
1. envoi de catalogue-1.0.jar
2. installation et redémarrage
3. vérification
   le serveur répond : ok, version 1.0
lrwxrwxrwx 1 root root 32 Dec  6 23:09 /opt/catalogue/catalogue.jar -> /opt/catalogue/catalogue-1.0.jar
```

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
