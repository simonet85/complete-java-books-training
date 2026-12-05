% Docker et Kubernetes
<style>
/* propre au tome Docker et Kubernetes : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.4pt; line-height: 1.25; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Docker et Kubernetes<br>livrer la bibliothèque</div>
  <div class="s">Images et conteneurs, volumes et réseaux, Dockerfile,<br>Docker Compose, Pods, Deployments, Services, stockage, sondes et mises à jour</div>
  <div class="rule"></div>
  <div class="m">Docker Desktop · Kubernetes 1.36 · Quarkus 3.27 · Oracle Database 21c XE<br>Projet fil rouge : l'API de la bibliothèque, suite des livres <em>Apprendre Quarkus</em>, <em>SQL et Oracle</em> et <em>JPA approfondi</em></div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le sixième et dernier de la série. *Apprendre Quarkus* a construit l'API REST de la bibliothèque et s'arrêtait sur une phrase : la mettre en conteneur, « c'est l'étape naturelle suivante ». La voici. On apprend à faire tourner Oracle et l'API dans des **conteneurs Docker**, à les décrire ensemble avec **Docker Compose**, puis à les confier à **Kubernetes**, qui les relance, les répartit et les met à jour sans interruption.

Chaque chapitre suit le même plan que les livres précédents : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Chaque résultat a été obtenu, pas imaginé

Toutes les commandes de ce livre ont été exécutées dans Git Bash, sous Windows 11, avec Docker Desktop et son Kubernetes. Chaque bloc marqué **Résultat** est la sortie réelle, copiée par programme. Les commandes sont dans `code/bibliotheque-conteneurs/chapitres`, une par fichier, et chaque chapitre repart de zéro. Les identifiants, les dates et les durées changent d'une exécution à l'autre : les vôtres seront différents.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Docker</p>
<p><span class="n">0</span>L'atelier : Docker Desktop et un premier conteneur</p>
<p><span class="n">1</span>Images et conteneurs : Oracle en une commande</p>
<p><span class="n">2</span>Volumes et réseaux : garder les données, se trouver par son nom</p>
<p><span class="n">3</span>Construire l'image de l'API : le Dockerfile</p>
<p><span class="n">4</span>Docker Compose : toute la bibliothèque en un fichier</p>
<p class="tp-part">Kubernetes</p>
<p><span class="n">5</span>Premiers pas : Pods et Deployments</p>
<p><span class="n">6</span>Services, ConfigMap et Secret : relier l'API à la base</p>
<p><span class="n">7</span>Stockage et santé : volumes persistants et sondes</p>
<p><span class="n">8</span>Projet de synthèse : passer à l'échelle et mettre à jour</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : docker, docker compose et kubectl</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

On part de l'API du tome 2, presque inchangée : seul le pilote de base de données passe de PostgreSQL à **Oracle**, la base des tomes 4 et 5. On lance d'abord Oracle seul dans un conteneur (chapitres 1 et 2), on fabrique l'image de l'API (chapitre 3), on assemble les deux avec Compose (chapitre 4). Puis on recommence avec Kubernetes : un Pod, un Deployment (chapitre 5), des Services et une configuration (chapitre 6), un stockage qui survit aux pannes (chapitre 7), et enfin plusieurs exemplaires de l'API, mis à jour sans coupure (chapitre 8).

</section>

# L'atelier : Docker Desktop et un premier conteneur {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce qu'est un conteneur, et en quoi il diffère d'une machine virtuelle ;
- vérifier Docker Desktop et son Kubernetes ;
- lancer un premier conteneur, et lire ce qu'il contient.
</div>

<div class="box clair" markdown="1">
En clair

Un **conteneur** est un programme lancé dans une boîte : il voit son propre système de fichiers, ses propres processus et son propre réseau, comme s'il était seul sur la machine. Ce qu'il y a dans la boîte au départ s'appelle une **image** : un modèle figé, qu'on télécharge ou qu'on fabrique. Une image, beaucoup de conteneurs possibles, comme une classe et ses objets.
</div>

## Conteneur ou machine virtuelle ?

| | Machine virtuelle | Conteneur |
|---|---|---|
| Ce qu'elle contient | un système d'exploitation complet, avec son noyau | une application et ses fichiers ; le **noyau est celui de l'hôte** |
| Démarrage | des dizaines de secondes, voire des minutes | le temps de lancer le programme |
| Taille | plusieurs Go | de quelques Mo à quelques Go |
| Isolation | très forte (matériel simulé) | forte, mais le noyau est partagé |

Les conteneurs de ce livre sont des conteneurs **Linux**. Sous Windows, Docker Desktop fait donc tourner une petite machine virtuelle Linux, par WSL 2, et les conteneurs partagent **son** noyau. L'exercice 3 le vérifie.

## Docker Desktop et Kubernetes

Docker Desktop réunit le **moteur** Docker (le service qui lance les conteneurs), la commande **`docker`** (le client qui lui parle) et, si on l'active, un **cluster Kubernetes** d'un seul nœud, avec la commande **`kubectl`**. Pour ce livre, Kubernetes est activé dans *Settings > Kubernetes*, avec le mode de création **kubeadm** : dans ce mode, le cluster utilise directement les images de Docker, sans copie.

```bash
docker version --format 'Docker : client {{.Client.Version}}, moteur {{.Server.Version}} ({{.Server.Os}}/{{.Server.Arch}})'
kubectl version
```

<p class="res">Résultat</p>

```text
Docker : client 29.8.2, moteur 29.8.2 (linux/amd64)
Client Version: v1.36.1
Kustomize Version: v5.8.1
Server Version: v1.36.1
```

Le client et le moteur ont la même version ; le moteur tourne sous `linux/amd64`, dans la machine virtuelle. `kubectl version` montre la version du client et celle du cluster (*Server Version*).

## Un premier conteneur

On utilise une image qui servira tout le livre : **`gvenzl/oracle-xe:21-slim-faststart`**, la base Oracle XE du tome SQL, avec une base déjà créée pour démarrer vite. On ne va pas encore lancer Oracle : on demande juste au conteneur d'afficher un fichier de son système.

```bash
docker run --rm --entrypoint cat gvenzl/oracle-xe:21-slim-faststart /etc/os-release
```

<p class="res">Résultat</p>

```text
NAME="Oracle Linux Server"
VERSION="8.10"
ID="ol"
ID_LIKE="fedora"
VARIANT="Server"
VARIANT_ID="server"
VERSION_ID="8.10"
PLATFORM_ID="platform:el8"
PRETTY_NAME="Oracle Linux Server 8.10"
ANSI_COLOR="0;31"
CPE_NAME="cpe:/o:oracle:linux:8:10:server"
HOME_URL="https://linux.oracle.com/"
BUG_REPORT_URL="https://github.com/oracle/oracle-linux"

ORACLE_BUGZILLA_PRODUCT="Oracle Linux 8"
ORACLE_BUGZILLA_PRODUCT_VERSION=8.10
ORACLE_SUPPORT_PRODUCT="Oracle Linux"
ORACLE_SUPPORT_PRODUCT_VERSION=8.10
```

Le conteneur contient un **Oracle Linux 8.10** complet (ses fichiers, pas son noyau), alors que la machine est sous Windows. Trois options :

| Option | Rôle |
|---|---|
| `--rm` | supprimer le conteneur dès qu'il s'arrête |
| `--entrypoint cat` | remplacer le programme de démarrage prévu par l'image (son *entrypoint*, qui démarre Oracle) par `cat` |
| `/etc/os-release` | l'argument donné à `cat` |

Le conteneur a affiché le fichier, puis s'est arrêté, puisque son programme était fini : **un conteneur vit aussi longtemps que son programme principal**.

```bash
docker image ls gvenzl/oracle-xe
```

<p class="res">Résultat</p>

```text
IMAGE                                ID             DISK USAGE   CONTENT SIZE   EXTRA
gvenzl/oracle-xe:21-slim-faststart   f82bccdf6020       5.92GB         1.23GB   U
```

L'image occupe 5,9 Go sur le disque une fois décompressée, pour 1,2 Go téléchargés (*content size*).

<div class="box tp" markdown="1">
TP guidé 0 — Préparer le poste

1. Installez Docker Desktop, puis activez Kubernetes : *Settings > Kubernetes > Enable Kubernetes*, mode **kubeadm**. Attendez que l'icône Kubernetes passe au vert.
2. Dans Git Bash, lancez `docker version` et `kubectl get nodes`.
3. Téléchargez l'image Oracle : `docker pull gvenzl/oracle-xe:21-slim-faststart` (1,2 Go), puis lancez la commande `cat` ci-dessus.
4. Sous Git Bash, tapez `export MSYS_NO_PATHCONV=1` au début de chaque session : sinon, Git Bash transforme les chemins Linux comme `/etc/os-release` en chemins Windows avant de les passer à `docker`. Une exception, au chapitre 3 : `./mvnw` a besoin de cette conversion.
</div>

<div class="box piege" markdown="1">
Piège : « Docker Desktop is unable to start »

Docker Desktop a besoin de WSL 2 et d'espace libre sur le disque qui contient ses données (par défaut C:). Disque plein, ou disque de données placé sur un lecteur que WSL ne peut pas monter (erreur `E_ACCESSDENIED`), et le moteur ne démarre plus. Libérez de la place, ou ramenez l'emplacement des données sur C: (*Settings > Resources > Advanced*), puis `wsl --shutdown` et relancez Docker Desktop.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Donnez deux différences entre un conteneur et une machine virtuelle.
2. ★ Pourquoi la commande `cat` a-t-elle besoin de `--entrypoint` avec l'image Oracle ?
3. ★★ Affichez la version du noyau vue depuis un conteneur (`uname -r`). Est-ce un noyau Windows ? Oracle Linux ?
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — Image et conteneur

Expliquez, avec l'image Oracle comme exemple, la différence entre une image et un conteneur, en reprenant la comparaison classe / objet du tome *Core Java*.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une image est un modèle figé ; un conteneur est une image en train de tourner, avec sa propre couche modifiable.
- Les conteneurs partagent le noyau de l'hôte : sous Windows, celui de la machine virtuelle Linux de Docker Desktop.
- Un conteneur vit aussi longtemps que son programme principal ; `--entrypoint` le remplace.
- Docker Desktop fournit aussi Kubernetes ; en mode kubeadm, il partage les images de Docker.
</div>

# Images et conteneurs : Oracle en une commande {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lancer un conteneur en arrière-plan, avec un nom, un port et des variables d'environnement ;
- lire son journal, exécuter une commande à l'intérieur ;
- l'arrêter, le relancer, le supprimer.
</div>

<div class="box clair" markdown="1">
En clair

Dans le tome SQL, une seule commande `docker run` a suffi pour obtenir une base Oracle prête à servir. On la décortique ici. Retenez trois mots : le conteneur a un **nom** pour qu'on le désigne, un **port publié** pour qu'on le joigne depuis le poste, et des **variables d'environnement** pour le configurer.
</div>

## Lancer Oracle

```bash
docker run -d --name bibliotheque-oracle -p 1523:1521 \
  -e ORACLE_PASSWORD=bibliotheque_system \
  -e APP_USER=bibliotheque -e APP_USER_PASSWORD=bibliotheque \
  gvenzl/oracle-xe:21-slim-faststart
docker ps
```

<p class="res">Résultat</p>

```text
0379e5535f555fb3f65ec2b51e11b2f87140a7fd9da096e6c3de80f3c1e4aabb
CONTAINER ID   IMAGE                                COMMAND                  CREATED                  STATUS                  PORTS                                         NAMES
0379e5535f55   gvenzl/oracle-xe:21-slim-faststart   "container-entrypoin…"   Less than a second ago   Up Less than a second   0.0.0.0:1523->1521/tcp, [::]:1523->1521/tcp   bibliotheque-oracle
```

| Option | Rôle |
|---|---|
| `-d` | en arrière-plan (*detached*) : la commande rend la main et affiche l'identifiant du conteneur |
| `--name bibliotheque-oracle` | un nom, utilisé par toutes les commandes suivantes |
| `-p 1523:1521` | le port 1521 du conteneur est publié sur le port 1523 du poste |
| `-e ORACLE_PASSWORD=…` | le mot de passe de `SYS` et `SYSTEM` |
| `-e APP_USER=…`, `-e APP_USER_PASSWORD=…` | l'image crée cet utilisateur au premier démarrage, dans la base `XEPDB1` |

`docker ps` liste les conteneurs en marche. La colonne `PORTS` se lit « le port 1523 de toutes les adresses du poste (`0.0.0.0`) mène au port 1521 du conteneur ». On utilise 1523 pour ne pas gêner le conteneur `biblio-oracle` des tomes SQL et JPA, sur 1522.

## Le journal

Un conteneur écrit son journal sur sa sortie standard ; Docker le garde.

```bash
docker logs bibliotheque-oracle | tail -n 6
```

<p class="res">Résultat</p>

```text
2026-12-05T18:27:31.792450+00:00
Pluggable database XEPDB1 opened read write
Starting background process CJQ0
2026-12-05T18:27:32.138692+00:00
CJQ0 started with pid=63, OS id=216 
Completed: ALTER DATABASE OPEN
```

Oracle a ouvert la base enfichable `XEPDB1`. Plus haut dans le journal (`docker logs` sans `tail`), l'image a affiché `DATABASE IS READY TO USE!` : la base accepte les connexions.

## Entrer dans le conteneur

`docker exec` lance une commande **dans** un conteneur qui tourne. Le conteneur Oracle contient SQL*Plus ; on lui envoie une requête par l'entrée standard (`-i`) :

```bash
echo "SELECT USER FROM dual;" \
  | docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 bibliotheque-oracle sqlplus -s bibliotheque/bibliotheque@//localhost/XEPDB1
```

<p class="res">Résultat</p>

```text
USER
--------------------------------------------------------------------------------
BIBLIOTHEQUE
```

On est bien connecté en `BIBLIOTHEQUE`, l'utilisateur créé par `APP_USER`. Pour une session interactive, comme au tome SQL : `docker exec -it bibliotheque-oracle sqlplus bibliotheque/bibliotheque@//localhost/XEPDB1`. Depuis le poste, SQL Developer joindrait la même base sur `localhost:1523`.

## Arrêter, relancer, supprimer

```bash
docker stop bibliotheque-oracle
docker ps -a --filter name=bibliotheque-oracle --format 'table {{.Names}}\t{{.Status}}'
docker start bibliotheque-oracle
docker ps -a --filter name=bibliotheque-oracle --format 'table {{.Names}}\t{{.Status}}\t{{.Ports}}'
```

<p class="res">Résultat</p>

```text
bibliotheque-oracle
NAMES                 STATUS
bibliotheque-oracle   Exited (137) Less than a second ago
bibliotheque-oracle
NAMES                 STATUS                  PORTS
bibliotheque-oracle   Up Less than a second   0.0.0.0:1523->1521/tcp, [::]:1523->1521/tcp
```

`docker stop` arrête le conteneur sans le supprimer : `docker ps -a` (*all*) le montre `Exited`. Le code 137 signifie que le programme a été terminé par un signal (128 + 9, `SIGKILL`) : `docker stop` envoie d'abord `SIGTERM`, puis `SIGKILL` si le programme tarde. `docker start` relance le **même** conteneur, avec ses fichiers.

```bash
docker rm -f bibliotheque-oracle
docker ps -a --filter name=bibliotheque-oracle
```

<p class="res">Résultat</p>

```text
bibliotheque-oracle
CONTAINER ID   IMAGE     COMMAND   CREATED   STATUS    PORTS     NAMES
```

`docker rm -f` arrête et supprime le conteneur : `docker ps -a` ne le liste plus. Tout ce qu'il avait écrit (ici, toute la base Oracle) est perdu. Le chapitre 2 règle ce problème.

<div class="box piege" markdown="1">
Piège : modifier un conteneur à la main

Un conteneur se jette et se recrée : c'est sa force. Tout ce que vous y changez à la main (un fichier modifié par `docker exec`, un paquet installé) disparaît avec lui. Ce qui doit durer va dans l'**image** (chapitre 3), dans un **volume** (chapitre 2) ou dans la **configuration** passée au lancement (`-e`).
</div>

<div class="box tp" markdown="1">
TP guidé 1 — Le cycle de vie

1. Lancez Oracle comme ci-dessus, puis suivez son démarrage avec `docker logs -f bibliotheque-oracle` (`Ctrl + C` pour quitter le suivi, pas le conteneur).
2. Ouvrez une session SQL*Plus interactive avec `docker exec -it`, créez une table, insérez une ligne.
3. Faites `docker stop` puis `docker start` : la ligne est-elle toujours là ? Puis `docker rm -f` et relancez avec `docker run` : et maintenant ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre `docker stop` et `docker rm` ? Entre `docker start` et `docker run` ?
2. ★★ Que se passe-t-il si l'on lance un second conteneur Oracle avec le même `-p 1523:1521` ? Essayez.
3. ★★ Quelles variables d'environnement l'image Oracle définit-elle déjà ? (Indice : `docker image inspect` et l'option `--format`.)
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — Deux bases côte à côte

Lancez deux conteneurs Oracle indépendants, `oracle-test` et `oracle-formation`, joignables depuis le poste sur deux ports différents, avec deux utilisateurs applicatifs différents. Vérifiez chacun avec `docker exec` et SQL*Plus, puis supprimez-les.
</div>

<div class="box retenir" markdown="1">
À retenir

- `docker run -d --name … -p poste:conteneur -e VAR=valeur image` : lancer.
- `docker ps` (`-a` pour tous), `docker logs`, `docker exec -i`/`-it` : observer et entrer.
- `docker stop` / `start` gardent le conteneur ; `docker rm -f` le supprime, avec tout ce qu'il contenait.
- Ce qui doit durer ne va pas dans le conteneur.
</div>

# Volumes et réseaux : garder les données, se trouver par son nom {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- ranger les fichiers d'Oracle dans un **volume**, qui survit au conteneur ;
- créer un **réseau** où les conteneurs se joignent par leur nom ;
- inspecter volumes et réseaux.
</div>

<div class="box clair" markdown="1">
En clair

Un **volume** est un dossier géré par Docker, branché dans le conteneur à un endroit choisi : ce que le conteneur y écrit est en réalité écrit dehors, et reste quand le conteneur disparaît. Un **réseau** Docker relie des conteneurs entre eux ; sur un réseau créé par nous, chacun est joignable par son **nom**, comme une machine sur un réseau d'entreprise.
</div>

## Un réseau, un volume, une base

```bash
docker network create bibliotheque
docker volume create bibliotheque-donnees
docker run -d --name bibliotheque-oracle --network bibliotheque \
  -v bibliotheque-donnees:/opt/oracle/oradata \
  -e ORACLE_PASSWORD=bibliotheque_system \
  -e APP_USER=bibliotheque -e APP_USER_PASSWORD=bibliotheque \
  gvenzl/oracle-xe:21-slim-faststart
```

<p class="res">Résultat</p>

```text
ba0c4aa9185e7c74be88c8713272daa4187f52ff85b3c95c40e314f2ebdc7662
bibliotheque-donnees
06459b0b6beaf8122b781ce8a09792e06d63562324c723b050629a3d3d96ffe0
```

`docker network create` et `docker volume create` affichent l'identifiant ou le nom de ce qu'ils créent. Deux options nouvelles pour `docker run` : `--network bibliotheque` branche le conteneur sur le réseau, et `-v bibliotheque-donnees:/opt/oracle/oradata` monte le volume à l'endroit où l'image range les fichiers de la base. Plus de `-p` : on n'a pas besoin de joindre la base depuis le poste, seulement depuis d'autres conteneurs.

Au premier démarrage sur un volume vide, l'image y copie sa base toute prête, puis crée l'utilisateur `bibliotheque` : c'est pourquoi ce démarrage est plus long (environ une minute et demie ici).

## Les données survivent au conteneur

On écrit une ligne en base, puis on supprime le conteneur et on en crée un nouveau, branché sur le même volume :

```bash
docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 bibliotheque-oracle sqlplus -s bibliotheque/bibliotheque@//localhost/XEPDB1 <<'SQL'
CREATE TABLE note (texte VARCHAR2(100));
INSERT INTO note VALUES ('écrit avant la suppression du conteneur');
COMMIT;
SQL
```

<p class="res">Résultat</p>

```text
Table created.

1 row created.

Commit complete.
```

```bash
docker rm -f bibliotheque-oracle
docker run -d --name bibliotheque-oracle --network bibliotheque \
  -v bibliotheque-donnees:/opt/oracle/oradata \
  -e ORACLE_PASSWORD=bibliotheque_system \
  gvenzl/oracle-xe:21-slim-faststart
echo "SELECT texte FROM note;" \
  | docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 bibliotheque-oracle sqlplus -s bibliotheque/bibliotheque@//localhost/XEPDB1
```

<p class="res">Résultat</p>

```text
bibliotheque-oracle
874db6a986427940b519692264d6f7d858cd19c06893ea958d7ccf9ca143257a

TEXTE
--------------------------------------------------------------------------------
écrit avant la suppression du conteneur
```

La ligne est toujours là : la base est dans le volume, pas dans le conteneur. Le second `docker run` n'a pas besoin de `APP_USER` : l'utilisateur existe déjà dans les fichiers de la base. La variable `NLS_LANG` passée à `docker exec` indique à SQL*Plus que le texte est en UTF-8, comme au tome SQL : sans elle, « écrit » arriverait abîmé.

## Se joindre par son nom

Un **autre** conteneur, branché sur le même réseau, joint la base sous le nom `bibliotheque-oracle`. On réutilise l'image Oracle, qui contient le client SQL*Plus, en remplaçant son programme de démarrage :

```bash
echo "SELECT 'joint par son nom' AS message FROM dual;" \
  | docker run --rm -i --network bibliotheque --entrypoint sqlplus \
      gvenzl/oracle-xe:21-slim-faststart -s bibliotheque/bibliotheque@//bibliotheque-oracle/XEPDB1
```

<p class="res">Résultat</p>

```text
MESSAGE
-----------------
joint par son nom
```

L'adresse de connexion `//bibliotheque-oracle/XEPDB1` utilise le **nom du conteneur** : le réseau `bibliotheque` fournit un service DNS qui le traduit en adresse IP.

```bash
docker network inspect bibliotheque --format '{{range .Containers}}{{.Name}} {{.IPv4Address}}{{"\n"}}{{end}}'
docker volume ls --filter name=bibliotheque
```

<p class="res">Résultat</p>

```text
bibliotheque-oracle 172.19.0.2/16

DRIVER    VOLUME NAME
local     bibliotheque-donnees
```

Le conteneur a reçu une adresse privée du réseau ; elle peut changer d'un démarrage à l'autre, le nom non. C'est pourquoi on se connecte toujours par le nom.

<div class="box piege" markdown="1">
Piège : le réseau par défaut

Sans `--network`, un conteneur est branché sur le réseau `bridge` par défaut, où **les noms ne sont pas résolus** : il faudrait utiliser des adresses IP, qui changent. Créez toujours un réseau pour votre application (Docker Compose le fait pour vous, chapitre 4).
</div>

<div class="box tp" markdown="1">
TP guidé 2 — Survivre à la suppression

1. Reproduisez les cinq commandes du chapitre.
2. Supprimez le conteneur **et** le volume (`docker volume rm bibliotheque-donnees`), puis relancez Oracle : la table `note` existe-t-elle encore ?
3. Lancez `docker run --rm -it --network bibliotheque --entrypoint sqlplus gvenzl/oracle-xe:21-slim-faststart bibliotheque/bibliotheque@//bibliotheque-oracle/XEPDB1` : vous avez une session interactive depuis un conteneur client.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre un volume nommé (`-v bibliotheque-donnees:/chemin`) et un dossier du poste monté dans le conteneur (`-v /c/Users/…:/chemin`) ?
2. ★★ Pourquoi le second `docker run` n'a-t-il pas besoin des variables `APP_USER` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — Où sont les données ?

Trouvez, avec `docker volume inspect`, où Docker range réellement le volume `bibliotheque-donnees`. Ce chemin existe-t-il sur Windows ? Pourquoi ?
</div>

<div class="box retenir" markdown="1">
À retenir

- `docker volume create` et `-v volume:/chemin` : les données vivent hors du conteneur.
- `docker network create` et `--network` : les conteneurs se joignent par leur nom.
- Une base de données dans un conteneur sans volume perd tout à la suppression.
- On publie un port (`-p`) seulement pour ce qui doit être joint depuis le poste.
</div>

# Construire l'image de l'API : le Dockerfile {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- adapter l'API du tome 2 à Oracle et à la configuration par l'environnement ;
- écrire un `Dockerfile` et construire une image ;
- comprendre les **couches** et le **cache** ;
- lancer l'API dans un conteneur, à côté d'Oracle.
</div>

<div class="box clair" markdown="1">
En clair

Un **Dockerfile** est la recette d'une image : partir d'une image existante (Java 17), y copier notre application, dire quel port elle écoute et quelle commande la démarre. `docker build` exécute la recette ; chaque instruction produit une **couche**, que Docker garde en cache pour la fois suivante.
</div>

## L'API, version Oracle

Le projet `code/bibliotheque-conteneurs/api` est l'API du tome 2, avec trois changements. Dans `pom.xml`, le pilote :

```xml
        <!-- Changement 1 : le pilote Oracle à la place de PostgreSQL -->
        <dependency>
            <groupId>io.quarkus</groupId>
            <artifactId>quarkus-jdbc-oracle</artifactId>
        </dependency>
        <!-- Changement 2 : /q/health, interrogé par Docker et Kubernetes -->
        <dependency>
            <groupId>io.quarkus</groupId>
            <artifactId>quarkus-smallrye-health</artifactId>
        </dependency>
```

`quarkus-jdbc-oracle` remplace `quarkus-jdbc-postgresql`, et `quarkus-smallrye-health` ajoute les adresses `/q/health/…`, qui disent si l'application va bien. Docker et Kubernetes s'en serviront. Ensuite, la configuration :

```properties
# --- Base de données -----------------------------------------------------------
# Oracle. L'adresse, l'utilisateur et le mot de passe ne sont PAS écrits ici :
# ils arrivent par des variables d'environnement, fournies par Docker ou Kubernetes :
#   QUARKUS_DATASOURCE_JDBC_URL, QUARKUS_DATASOURCE_USERNAME, QUARKUS_DATASOURCE_PASSWORD
quarkus.datasource.db-kind=oracle

# Les tables sont créées au démarrage si elles n'existent pas (comme au tome 2, en production).
quarkus.hibernate-orm.schema-management.strategy=update

# --- Version de l'application -----------------------------------------------------
# Lue par GET /version ; la variable d'environnement BIBLIOTHEQUE_VERSION la remplace (chapitre 8).
bibliotheque.version=1.0
```

L'adresse de la base n'est **pas** dans le fichier : Quarkus la lit dans la variable d'environnement `QUARKUS_DATASOURCE_JDBC_URL` (le nom de la propriété en majuscules, les points remplacés par `_`). La même image servira ainsi partout : sur le poste, avec Compose, dans Kubernetes. Enfin, une petite ressource `GET /version` rend la version et le nom du conteneur qui répond : elle servira à voir Kubernetes répartir et remplacer les conteneurs.

## Le Dockerfile

```dockerfile
# L'image de l'API de la bibliothèque.
# À construire APRÈS « ./mvnw package » : on copie l'application déjà compilée.

# 1. Le point de départ : Java 17 (JRE) sur une petite Red Hat Linux, fourni par Red Hat.
FROM registry.access.redhat.com/ubi9/openjdk-17-runtime:1.23

# 2. Les fichiers de l'application, du moins souvent modifié au plus souvent modifié
#    (les bibliothèques d'abord : leur couche reste en cache quand seul notre code change).
COPY --chown=185 target/quarkus-app/lib/ /deployments/lib/
COPY --chown=185 target/quarkus-app/*.jar /deployments/
COPY --chown=185 target/quarkus-app/app/ /deployments/app/
COPY --chown=185 target/quarkus-app/quarkus/ /deployments/quarkus/

# 3. La version, fixée à la construction : docker build --build-arg VERSION=1.1 ...
ARG VERSION=1.0
ENV BIBLIOTHEQUE_VERSION=${VERSION}

# 4. Le port écouté, l'utilisateur (pas root) et la commande de démarrage.
EXPOSE 8080
USER 185
ENV JAVA_OPTS_APPEND="-Dquarkus.http.host=0.0.0.0 -Djava.util.logging.manager=org.jboss.logmanager.LogManager"
ENV JAVA_APP_JAR="/deployments/quarkus-run.jar"
ENTRYPOINT ["/opt/jboss/container/java/run/run-java.sh"]
```

| Instruction | Rôle |
|---|---|
| `FROM` | l'image de départ : ici, Java 17 (sans le compilateur) sur Red Hat UBI 9 |
| `COPY` | copier des fichiers du projet dans l'image ; `--chown=185` les donne à l'utilisateur 185 |
| `ARG` | un paramètre de construction (`--build-arg`) |
| `ENV` | une variable d'environnement, présente dans chaque conteneur |
| `EXPOSE` | documente le port écouté (ne le publie pas) |
| `USER` | l'utilisateur qui exécute l'application : pas `root` |
| `ENTRYPOINT` | la commande lancée au démarrage |

Le Dockerfile copie une application **déjà compilée** : on lance d'abord Maven sur le poste. Il est inspiré de celui que Quarkus a généré au tome 2 (`src/main/docker/Dockerfile.jvm`). Le fichier `.dockerignore` limite ce que `docker build` envoie au moteur :

```text
# Ce que « docker build » n'envoie pas au moteur : tout, sauf l'application compilée.
*
!target/quarkus-app/
```

## Compiler, puis construire

```bash
cd api
env -u MSYS_NO_PATHCONV ./mvnw -q package
ls target/quarkus-app
```

<p class="res">Résultat</p>

```text
app
lib
quarkus
quarkus-app-dependencies.txt
quarkus-run.jar
```

`env -u MSYS_NO_PATHCONV` lance `./mvnw` **sans** la variable conseillée au chapitre 0 : le wrapper Maven passe à Java (un programme Windows) des chemins comme `/c/Users/…`, que Git Bash doit convertir ; sans conversion, Java ne trouve pas Maven (`Could not find or load main class`). Hors de Git Bash (PowerShell, Linux, macOS), un simple `./mvnw package` suffit.

```bash
docker build -t bibliotheque-api:1.0 api
```

<p class="res">Résultat</p>

```text
2026/12/05 18:35:29 http2: server: error reading preface from client //./pipe/dockerDesktopLinuxEngine: file has already been closed
#0 building with "desktop-linux" instance using docker driver

#1 [internal] load build definition from Dockerfile
#1 transferring dockerfile:
#1 transferring dockerfile: 1.20kB 0.0s done
#1 DONE 0.2s

#2 [internal] load metadata for registry.access.redhat.com/ubi9/openjdk-17-runtime:1.23
#2 DONE 2.6s

#3 [internal] load .dockerignore
#3 transferring context: 152B done
#3 DONE 0.0s

#4 [internal] load build context
#4 transferring context: 15.59MB 5.0s
#4 ...

#5 [1/5] FROM registry.access.redhat.com/ubi9/openjdk-17-runtime:1.23@sha256:fa3c2446421eb01846d5eb6e32af1c6d5e86cfbd9e068e5006de4bcd129d7ac2
#5 resolve registry.access.redhat.com/ubi9/openjdk-17-runtime:1.23@sha256:fa3c2446421eb01846d5eb6e32af1c6d5e86cfbd9e068e5006de4bcd129d7ac2 0.1s done
#5 sha256:f3b3e17011e70b2e5539522acefeb3c68e2b0a7413904803b0cef7458be0842c 29.36MB / 40.01MB 8.1s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 9.44MB / 89.69MB 8.1s
#5 sha256:f3b3e17011e70b2e5539522acefeb3c68e2b0a7413904803b0cef7458be0842c 31.46MB / 40.01MB 8.7s
#5 sha256:f3b3e17011e70b2e5539522acefeb3c68e2b0a7413904803b0cef7458be0842c 33.55MB / 40.01MB 9.3s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 14.68MB / 89.69MB 9.6s
#5 sha256:f3b3e17011e70b2e5539522acefeb3c68e2b0a7413904803b0cef7458be0842c 35.65MB / 40.01MB 9.8s
#5 sha256:f3b3e17011e70b2e5539522acefeb3c68e2b0a7413904803b0cef7458be0842c 37.75MB / 40.01MB 10.2s
#5 sha256:f3b3e17011e70b2e5539522acefeb3c68e2b0a7413904803b0cef7458be0842c 39.85MB / 40.01MB 10.8s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 19.73MB / 89.69MB 10.8s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 25.17MB / 89.69MB 13.5s
#5 extracting sha256:f3b3e17011e70b2e5539522acefeb3c68e2b0a7413904803b0cef7458be0842c
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 30.41MB / 89.69MB 14.0s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 35.65MB / 89.69MB 14.9s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 40.89MB / 89.69MB 15.7s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 46.14MB / 89.69MB 16.8s
#5 ...

#4 [internal] load build context
#4 transferring context: 58.36MB 17.3s done
#4 DONE 17.3s

#5 [1/5] FROM registry.access.redhat.com/ubi9/openjdk-17-runtime:1.23@sha256:fa3c2446421eb01846d5eb6e32af1c6d5e86cfbd9e068e5006de4bcd129d7ac2
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 51.04MB / 89.69MB 17.4s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 55.57MB / 89.69MB 18.0s
#5 extracting sha256:f3b3e17011e70b2e5539522acefeb3c68e2b0a7413904803b0cef7458be0842c 5.7s done
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 60.82MB / 89.69MB 19.7s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 66.06MB / 89.69MB 20.7s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 71.30MB / 89.69MB 21.8s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 77.59MB / 89.69MB 22.4s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 82.84MB / 89.69MB 23.0s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 88.08MB / 89.69MB 23.6s
#5 sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 89.69MB / 89.69MB 24.0s done
#5 extracting sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b
#5 extracting sha256:0852d8b696f42aa3c6420e98d8b0d76f02007c8716bda605138e76d63cb8e41b 7.9s done
#5 DONE 32.2s

#6 [2/5] COPY --chown=185 target/quarkus-app/lib/ /deployments/lib/
#6 DONE 1.0s

#7 [3/5] COPY --chown=185 target/quarkus-app/*.jar /deployments/
#7 DONE 0.0s

#8 [4/5] COPY --chown=185 target/quarkus-app/app/ /deployments/app/
#8 DONE 0.0s

#9 [5/5] COPY --chown=185 target/quarkus-app/quarkus/ /deployments/quarkus/
#9 DONE 0.1s

#10 exporting to image
#10 exporting layers
#10 exporting layers 2.6s done
#10 exporting manifest sha256:ca3e315822789bfb090800e3bd80de554c9b8473dfeb929dcc628183628b99e6 0.0s done
#10 exporting config sha256:7714f245657930a22ef02c0de029b88b003a6e8429ef74ba6f2d5ff603f39560 0.0s done
#10 exporting attestation manifest sha256:e968bdf10c146a13da5835d5148b3e14d8fad3c03349e95a1c82a6b1204a9cc4 0.0s done
#10 exporting manifest list sha256:ef6dabe51333b434675c01a4ee240aaa9ddbb77b9a9f9a7a99f944a603d43b3c
#10 exporting manifest list sha256:ef6dabe51333b434675c01a4ee240aaa9ddbb77b9a9f9a7a99f944a603d43b3c 0.0s done
#10 naming to docker.io/library/bibliotheque-api:1.0 done
#10 unpacking to docker.io/library/bibliotheque-api:1.0
#10 unpacking to docker.io/library/bibliotheque-api:1.0 12.0s done
#10 DONE 14.8s

View build details: docker-desktop://dashboard/build/desktop-linux/desktop-linux/w9z7z8a5i1aiveqkc9mfno3xf
```

`docker build -t bibliotheque-api:1.0 api` construit à partir du dossier `api` (le **contexte**) et nomme l'image `bibliotheque-api`, avec l'**étiquette** (*tag*) `1.0`. Les étapes `[1/5]` à `[5/5]` correspondent aux instructions `FROM` et `COPY` du Dockerfile ; le reste (`ARG`, `ENV`, `USER`…) ne fait que noter des réglages.

```bash
docker image ls bibliotheque-api
docker image history bibliotheque-api:1.0 --format '{{.Size}}\t{{.CreatedBy}}' | head -n 12 | cut -c1-95
```

<p class="res">Résultat</p>

```text
IMAGE                  ID             DISK USAGE   CONTENT SIZE   EXTRA
bibliotheque-api:1.0   ef6dabe51333        624MB          181MB        
0B	ENTRYPOINT ["/opt/jboss/container/java/run/r…
0B	ENV JAVA_APP_JAR=/deployments/quarkus-run.jar
0B	ENV JAVA_OPTS_APPEND=-Dquarkus.http.host=0.0…
0B	USER 185
0B	EXPOSE [8080/tcp]
0B	ENV BIBLIOTHEQUE_VERSION=1.0
0B	ARG VERSION=1.0
991kB	COPY --chown=185 target/quarkus-app/quarkus/…
45.1kB	COPY --chown=185 target/quarkus-app/app/ /de…
12.3kB	COPY --chown=185 target/quarkus-app/*.jar /d…
57.7MB	COPY --chown=185 target/quarkus-app/lib/ /de…
276MB	/bin/sh -c #(nop) USER 185
```

`docker image history` liste les couches, de la plus récente à la plus ancienne. Les bibliothèques (`lib/`) pèsent 57,7 Mo ; notre propre code (`app/`), quelques dizaines de Ko. Le reste de l'image vient de l'image de départ.

## Le cache

On recompile l'application, puis on reconstruit l'image :

```bash
(cd api && env -u MSYS_NO_PATHCONV ./mvnw -q package)
docker build -t bibliotheque-api:1.0 api 2>&1 | grep -E '^#[0-9]+ (\[[0-9]/[0-9]\]|CACHED)'
```

<p class="res">Résultat</p>

```text
#4 [1/5] FROM registry.access.redhat.com/ubi9/openjdk-17-runtime:1.23@sha256:fa3c2446421eb01846d5eb6e32af1c6d5e86cfbd9e068e5006de4bcd129d7ac2
#6 [2/5] COPY --chown=185 target/quarkus-app/lib/ /deployments/lib/
#6 CACHED
#7 [3/5] COPY --chown=185 target/quarkus-app/*.jar /deployments/
#8 [4/5] COPY --chown=185 target/quarkus-app/app/ /deployments/app/
#9 [5/5] COPY --chown=185 target/quarkus-app/quarkus/ /deployments/quarkus/
```

Docker n'a refait que les étapes dont les fichiers ont changé ; pour les autres, il reprend la couche en cache (`CACHED`). C'est pourquoi le Dockerfile copie les **bibliothèques d'abord** : elles changent rarement, leur couche de 57 Mo est réutilisée, et seule la petite couche de notre code est refaite. Dès qu'une étape est refaite, toutes les suivantes le sont aussi.

## Lancer l'API

La base du chapitre 2 tourne sur le réseau `bibliotheque` ; on y branche l'API :

```bash
docker run -d --name bibliotheque-api --network bibliotheque -p 8080:8080 \
  -e QUARKUS_DATASOURCE_JDBC_URL=jdbc:oracle:thin:@//bibliotheque-oracle:1521/XEPDB1 \
  -e QUARKUS_DATASOURCE_USERNAME=bibliotheque \
  -e QUARKUS_DATASOURCE_PASSWORD=bibliotheque \
  bibliotheque-api:1.0
docker logs bibliotheque-api 2>&1 | grep "io.quarkus" | cut -c1-150
```

<p class="res">Résultat</p>

```text
ea57fe65d48fe6a101f6789f8adddc8d1540faf1f66efcec89e6147000abd960
2026-12-05 18:37:06,309 INFO  [io.quarkus] (main) bibliotheque-api 1.0.0 on JVM (powered by Quarkus 3.27.6.1) started in 10.674s. Listening on: http:/
2026-12-05 18:37:06,310 INFO  [io.quarkus] (main) Profile prod activated. 
2026-12-05 18:37:06,310 INFO  [io.quarkus] (main) Installed features: [agroal, cdi, hibernate-orm, hibernate-orm-panache, hibernate-validator, jdbc-or
```

`Profile prod activated` : `java -jar` (lancé par l'image) active le profil de production, comme au tome 2. L'API est publiée sur le port 8080 du poste.

```bash
curl -s -X POST localhost:8080/livres -H 'Content-Type: application/json' -d @donnees/germinal.json; echo
curl -s localhost:8080/livres; echo
curl -s localhost:8080/version; echo
```

<p class="res">Résultat</p>

```text
{"isbn":"9782253004226","titre":"Germinal","auteur":"Émile Zola","genre":"roman","annee":1885}
[{"isbn":"9782253004226","titre":"Germinal","auteur":"Émile Zola","genre":"roman","annee":1885}]
{"version":"1.0","conteneur":"ea57fe65d48f"}
```

Le livre est créé dans Oracle. Le JSON est lu dans un fichier (`-d @donnees/germinal.json`) : sous Windows, Git Bash transmet mal les accents tapés directement dans la commande. `/version` répond `1.0`, et le nom du conteneur est son identifiant court.

```bash
curl -s localhost:8080/q/health/ready
```

<p class="res">Résultat</p>

```text
{
    "status": "UP",
    "checks": [
        {
            "name": "Database connections health check",
            "status": "UP",
            "data": {
                "<default>": "UP"
            }
        }
    ]
}
```

L'adresse `/q/health/ready` répond `UP` : l'application est prête, et le contrôle intégré a vérifié qu'elle obtient une connexion à la base.

<div class="box piege" markdown="1">
Piège : `localhost` dans un conteneur

Dans un conteneur, `localhost` désigne **le conteneur lui-même**. Une API configurée avec `jdbc:oracle:thin:@//localhost:1521/XEPDB1` chercherait Oracle dans son propre conteneur, et échouerait. On utilise le nom du conteneur de la base sur le réseau commun (`bibliotheque-oracle`), ou, avec Compose et Kubernetes, le nom du service.
</div>

<div class="box tp" markdown="1">
TP guidé 3 — Votre image

1. Compilez (`./mvnw package` dans `api`), construisez l'image, lancez-la comme ci-dessus.
2. Créez Germinal et Candide (fichiers `donnees/*.json`), puis listez les livres.
3. Modifiez un message de `LivreResource`, recompilez, reconstruisez : quelles étapes sont `CACHED` ?
4. Déplacez la ligne `COPY … lib/` **après** celle de `app/` et recommencez l'étape 3 : que constatez-vous ? Remettez l'ordre d'origine.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi copier les bibliothèques avant le code de l'application ?
2. ★★ À quoi sert le `.dockerignore` ? Que se passerait-il sans lui ?
3. ★★ Lancez un second conteneur de l'API, sur le port 8081, en remplaçant la version par `1.0-essai`, sans reconstruire l'image.
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★★ — Le poids de l'image

L'image pèse 624 Mo sur le disque. D'après `docker image history`, d'où vient l'essentiel de ce poids ? Proposez deux pistes pour une image plus légère, et dites ce que chacune coûterait.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un Dockerfile : `FROM`, `COPY`, `ENV`, `EXPOSE`, `USER`, `ENTRYPOINT` ; `docker build -t nom:étiquette dossier`.
- Une instruction, une couche ; les couches inchangées viennent du cache. Mettre en premier ce qui change le moins.
- La configuration (adresse de la base, mots de passe) arrive par l'environnement, jamais dans l'image.
- Dans un conteneur, `localhost`, c'est le conteneur.
</div>

# Docker Compose : toute la bibliothèque en un fichier {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- décrire Oracle et l'API dans un fichier `compose.yaml` ;
- démarrer, observer et arrêter l'ensemble en une commande ;
- attendre que la base soit prête avant de lancer l'API.
</div>

<div class="box clair" markdown="1">
En clair

Les chapitres 1 à 3 ont demandé une dizaine de commandes, avec des options à ne pas oublier. **Docker Compose** les remplace par un fichier qui décrit l'application : les **services** (Oracle, l'API), leurs réglages, et ce qui les relie. `docker compose up` crée tout ; `docker compose down` supprime tout.
</div>

## Le fichier `compose.yaml`

```yaml
# La bibliothèque complète : Oracle + l'API, lancées ensemble par « docker compose up ».
name: bibliotheque

services:

  oracle:
    image: gvenzl/oracle-xe:21-slim-faststart
    environment:
      ORACLE_PASSWORD: bibliotheque_system      # mot de passe de SYS et SYSTEM
      APP_USER: bibliotheque                    # utilisateur créé au premier démarrage
      APP_USER_PASSWORD: bibliotheque
    volumes:
      - donnees:/opt/oracle/oradata             # les fichiers de la base survivent au conteneur
    healthcheck:                                # « en bonne santé » = la base répond
      test: ["CMD", "healthcheck.sh"]
      interval: 10s
      timeout: 5s
      retries: 30
      start_period: 20s

  api:
    build: ./api                                # construite à partir de api/Dockerfile
    image: bibliotheque-api:1.0
    environment:
      QUARKUS_DATASOURCE_JDBC_URL: jdbc:oracle:thin:@//oracle:1521/XEPDB1   # « oracle » = le service
      QUARKUS_DATASOURCE_USERNAME: bibliotheque
      QUARKUS_DATASOURCE_PASSWORD: bibliotheque
    ports:
      - "8080:8080"
    depends_on:
      oracle:
        condition: service_healthy              # attendre que la base soit prête

volumes:
  donnees:
```

On y retrouve chaque option des chapitres précédents, rangée par service : `image`, `environment` (les `-e`), `volumes` (les `-v`), `ports` (les `-p`). Trois nouveautés :

- `build: ./api` : Compose construit lui-même l'image si elle manque, et la nomme selon `image` ;
- pas de réseau déclaré : Compose en crée un pour l'application, où **chaque service est joignable par son nom** (d'où `@//oracle:1521` dans l'adresse JDBC) ;
- `healthcheck` et `depends_on … service_healthy` : Compose lance le script `healthcheck.sh` de l'image Oracle toutes les 10 secondes, et ne démarre l'API que lorsque la base est déclarée « en bonne santé ».

## Démarrer

```bash
docker compose up -d
```

<p class="res">Résultat</p>

```text
 Network bibliotheque_default Creating 
 Volume bibliotheque_donnees Creating 
 Network bibliotheque_default Creating 
 Volume bibliotheque_donnees Creating 
 Volume bibliotheque_donnees Created 
 Volume bibliotheque_donnees Created 
 Network bibliotheque_default Created 
 Network bibliotheque_default Created 
 Container bibliotheque-oracle-1 Creating 
 Container bibliotheque-oracle-1 Created 
 Container bibliotheque-api-1 Creating 
 Container bibliotheque-api-1 Created 
 Container bibliotheque-oracle-1 Starting 
 Container bibliotheque-oracle-1 Started 
 Container bibliotheque-oracle-1 Waiting 
 Container bibliotheque-oracle-1 Healthy 
 Container bibliotheque-api-1 Starting 
 Container bibliotheque-api-1 Started
```

Compose crée le volume `bibliotheque_donnees` et le réseau `bibliotheque_default` (préfixés par le nom du projet, `bibliotheque`), puis les conteneurs `bibliotheque-oracle-1` et `bibliotheque-api-1`. Il attend que la base soit `Healthy` avant de démarrer l'API.

```bash
docker compose ps --format 'table {{.Service}}\t{{.Status}}\t{{.Ports}}'
```

<p class="res">Résultat</p>

```text
SERVICE   STATUS                    PORTS
api       Up 24 seconds             0.0.0.0:8080->8080/tcp, [::]:8080->8080/tcp
oracle    Up 57 seconds (healthy)
```

## Utiliser la bibliothèque

On ajoute un livre, une membre, puis un emprunt :

```bash
curl -s -X POST localhost:8080/livres -H 'Content-Type: application/json' -d @donnees/germinal.json; echo
curl -s -X POST localhost:8080/membres -H 'Content-Type: application/json' -d @donnees/awa.json; echo
curl -s -X POST localhost:8080/emprunts -H 'Content-Type: application/json' -d @donnees/emprunt-germinal.json; echo
```

<p class="res">Résultat</p>

```text
{"isbn":"9782253004226","titre":"Germinal","auteur":"Émile Zola","genre":"roman","annee":1885}
{"id":1,"nom":"Awa Koné","email":"awa@exemple.fr"}
{"id":1,"isbn":"9782253004226","titre":"Germinal","idMembre":1,"debut":"2026-12-05","finPrevue":"2026-12-26","retour":null}
```

L'emprunt est enregistré pour 21 jours, avec la date du jour du conteneur. Le journal de l'API montre la ligne écrite par l'observateur `JournalEmprunts` du tome 2 :

```bash
docker compose logs api | tail -n 3 | cut -c1-150
```

<p class="res">Résultat</p>

```text
api-1  | 2026-12-05 18:39:57,473 INFO  [io.quarkus] (main) Profile prod activated. 
api-1  | 2026-12-05 18:39:57,474 INFO  [io.quarkus] (main) Installed features: [agroal, cdi, hibernate-orm, hibernate-orm-panache, hibernate-validator
api-1  | 2026-12-05 18:40:02,979 INFO  [fr.exe.bib.emp.JournalEmprunts] (executor-thread-1) Emprunt n° 1 : livre 9782253004226, membre 1
```

## Arrêter, relancer, tout supprimer

```bash
docker compose down
docker compose up -d
curl -s localhost:8080/livres; echo
```

<p class="res">Résultat</p>

```text
 Container bibliotheque-api-1 Stopping 
 Container bibliotheque-api-1 Stopped 
 Container bibliotheque-api-1 Removing 
 Container bibliotheque-api-1 Removed 
 Container bibliotheque-oracle-1 Stopping 
 Container bibliotheque-oracle-1 Stopped 
 Container bibliotheque-oracle-1 Removing 
 Container bibliotheque-oracle-1 Removed 
 Network bibliotheque_default Removing 
 Network bibliotheque_default Removed 
 Network bibliotheque_default Creating 
 Network bibliotheque_default Creating 
 Network bibliotheque_default Created 
 Network bibliotheque_default Created 
 Container bibliotheque-oracle-1 Creating 
 Container bibliotheque-oracle-1 Created 
 Container bibliotheque-api-1 Creating 
 Container bibliotheque-api-1 Created 
 Container bibliotheque-oracle-1 Starting 
 Container bibliotheque-oracle-1 Started 
 Container bibliotheque-oracle-1 Waiting 
 Container bibliotheque-oracle-1 Healthy 
 Container bibliotheque-api-1 Starting 
 Container bibliotheque-api-1 Started 
[{"isbn":"9782253004226","titre":"Germinal","auteur":"Émile Zola","genre":"roman","annee":1885}]
```

`docker compose down` arrête et supprime les conteneurs et le réseau, mais **garde le volume** : après `up`, Germinal est toujours là. Pour tout effacer, données comprises :

```bash
docker compose down --volumes
docker volume ls --filter name=bibliotheque
```

<p class="res">Résultat</p>

```text
 Container bibliotheque-api-1 Stopping 
 Container bibliotheque-api-1 Stopped 
 Container bibliotheque-api-1 Removing 
 Container bibliotheque-api-1 Removed 
 Container bibliotheque-oracle-1 Stopping 
 Container bibliotheque-oracle-1 Stopped 
 Container bibliotheque-oracle-1 Removing 
 Container bibliotheque-oracle-1 Removed 
 Network bibliotheque_default Removing 
 Volume bibliotheque_donnees Removing 
 Network bibliotheque_default Removed 
 Volume bibliotheque_donnees Removed 
DRIVER    VOLUME NAME
```

<div class="box piege" markdown="1">
Piège : `depends_on` sans condition

`depends_on: [oracle]` tout court attend seulement que le **conteneur** Oracle soit démarré, pas que la **base** soit prête, ce qui prend une minute. L'API démarrerait trop tôt et échouerait à se connecter. Il faut un `healthcheck` sur la base et `condition: service_healthy`.
</div>

<div class="box tp" markdown="1">
TP guidé 4 — Compose

1. Dans `code/bibliotheque-conteneurs`, lancez `docker compose up -d`, puis suivez les deux journaux avec `docker compose logs -f`.
2. Créez Germinal, Awa Koné et un emprunt avec les fichiers de `donnees/`, puis consultez `GET /emprunts/penalites/1`.
3. Faites `docker compose down`, puis `up -d` : l'emprunt est-il toujours là ? Puis `down --volumes` et `up -d` ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que se passerait-il en remplaçant `condition: service_healthy` par `condition: service_started` ?
2. ★★ Quelle commande liste les services d'un fichier Compose sans rien lancer ?
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Deux API

On voudrait deux conteneurs de l'API derrière la même base, avec `docker compose up -d --scale api=2`. Pourquoi cela échoue-t-il avec le fichier actuel, et que faudrait-il changer ?
</div>

<div class="box retenir" markdown="1">
À retenir

- `compose.yaml` décrit les services ; `docker compose up -d` / `ps` / `logs` / `down`.
- Chaque service est joignable par son nom sur le réseau créé par Compose.
- `healthcheck` + `depends_on … condition: service_healthy` pour attendre une base.
- `down` garde les volumes ; `down --volumes` les supprime.
</div>

# Premiers pas : Pods et Deployments {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce que Kubernetes ajoute à Docker ;
- décrire un objet dans un fichier YAML et l'appliquer avec `kubectl apply` ;
- lancer Oracle dans un **Pod**, puis dans un **Deployment** qui le recrée tout seul.
</div>

<div class="box clair" markdown="1">
En clair

Avec Docker, on donne des **ordres** : lance ce conteneur, arrête celui-là. Avec Kubernetes, on décrit un **état souhaité** (« je veux un Oracle et deux API ») et Kubernetes s'occupe en permanence d'y parvenir : si un conteneur meurt, il en relance un ; si une machine tombe, il déplace le travail. Sur un vrai cluster, ces machines (les **nœuds**) sont des dizaines ; Docker Desktop en fournit une seule, ce qui suffit pour apprendre.
</div>

## Le cluster et les namespaces

```bash
kubectl get nodes
kubectl create namespace bibliotheque
```

<p class="res">Résultat</p>

```text
NAME             STATUS   ROLES           AGE   VERSION
docker-desktop   Ready    control-plane   88m   v1.36.1
namespace/bibliotheque created
```

Un seul nœud, `docker-desktop`, prêt (`Ready`), qui joue aussi le rôle de **plan de contrôle** (*control-plane*) : la partie de Kubernetes qui décide. Un **namespace** est un espace de noms : on y range tous les objets de la bibliothèque, pour les retrouver et les supprimer d'un coup. D'où l'option `-n bibliotheque` sur chaque commande.

## Un Pod

Le **Pod** est la plus petite unité que Kubernetes fait tourner : un ou plusieurs conteneurs qui partagent une adresse réseau. On le décrit en YAML :

```yaml
# Un Pod : le plus petit objet que Kubernetes fait tourner (ici, un seul conteneur Oracle).
apiVersion: v1
kind: Pod
metadata:
  name: oracle
  labels:
    app: oracle
spec:
  containers:
    - name: oracle
      image: gvenzl/oracle-xe:21-slim-faststart
      env:
        - name: ORACLE_PASSWORD
          value: bibliotheque_system
        - name: APP_USER
          value: bibliotheque
        - name: APP_USER_PASSWORD
          value: bibliotheque
      ports:
        - containerPort: 1521
```

Tout objet Kubernetes a la même forme : `apiVersion` et `kind` (quel type d'objet), `metadata` (son nom, ses **étiquettes**), `spec` (l'état souhaité). Ici, un conteneur, avec l'image et les variables d'environnement du chapitre 1.

```bash
kubectl apply -n bibliotheque -f k8s/05-premiers-pas/oracle-pod.yaml
kubectl get pods -n bibliotheque
```

<p class="res">Résultat</p>

```text
pod/oracle created
NAME     READY   STATUS              RESTARTS   AGE
oracle   0/1     ContainerCreating   0          0s
```

`kubectl apply -f` envoie le fichier au cluster ; le Pod est d'abord `Pending` (en attente de démarrage), puis `Running`. Comme au chapitre 1, on lit son journal et on entre dedans, avec `kubectl logs` et `kubectl exec` :

```bash
kubectl logs -n bibliotheque oracle | grep "READY TO USE"
echo "SELECT USER FROM dual;" \
  | kubectl exec -i -n bibliotheque oracle -- sqlplus -s bibliotheque/bibliotheque@//localhost/XEPDB1
```

<p class="res">Résultat</p>

```text
DATABASE IS READY TO USE!

USER
--------------------------------------------------------------------------------
BIBLIOTHEQUE
```

`kubectl exec -i … -- commande` : tout ce qui suit `--` est la commande lancée dans le conteneur.

## Un Pod seul ne revient pas

```bash
kubectl delete pod oracle -n bibliotheque
kubectl get pods -n bibliotheque
```

<p class="res">Résultat</p>

```text
pod "oracle" deleted from bibliotheque namespace
No resources found in bibliotheque namespace.
```

Le Pod a disparu, et rien ne le remplace : on a donné un ordre (« lance ce Pod »), pas un état souhaité.

## Le Deployment : un état souhaité

```yaml
# Un Deployment : « je veux UN Pod Oracle, toujours ». Kubernetes le recrée s'il disparaît.
apiVersion: apps/v1
kind: Deployment
metadata:
  name: oracle
spec:
  replicas: 1
  selector:                     # les Pods qui appartiennent à ce Deployment...
    matchLabels:
      app: oracle
  template:                     # ... et le modèle pour en créer de nouveaux
    metadata:
      labels:
        app: oracle
    spec:
      containers:
        - name: oracle
          image: gvenzl/oracle-xe:21-slim-faststart
          env:
            - name: ORACLE_PASSWORD
              value: bibliotheque_system
            - name: APP_USER
              value: bibliotheque
            - name: APP_USER_PASSWORD
              value: bibliotheque
          ports:
            - containerPort: 1521
```

Un **Deployment** dit « je veux `replicas: 1` Pod construit sur ce modèle (`template`) ». Le `selector` lui dit quels Pods sont les siens : ceux qui portent l'étiquette `app: oracle`.

```bash
kubectl apply -n bibliotheque -f k8s/05-premiers-pas/oracle-deployment.yaml
kubectl get deployments,replicasets,pods -n bibliotheque
```

<p class="res">Résultat</p>

```text
deployment.apps/oracle created
NAME                     READY   UP-TO-DATE   AVAILABLE   AGE
deployment.apps/oracle   1/1     1            1           5s

NAME                              DESIRED   CURRENT   READY   AGE
replicaset.apps/oracle-6fd848fb   1         1         1       5s

NAME                        READY   STATUS    RESTARTS   AGE
pod/oracle-6fd848fb-nj9rf   1/1     Running   0          5s
```

Trois objets apparaissent, emboîtés : le **Deployment** gère un **ReplicaSet** (un exemplaire par version du modèle), qui gère le **Pod**. Le nom du Pod, `oracle-6fd848fb-…`, se compose du nom du Deployment, d'un code du modèle et d'un suffixe au hasard. On supprime maintenant ce Pod :

```bash
kubectl delete pod -n bibliotheque -l app=oracle
kubectl get pods -n bibliotheque
```

<p class="res">Résultat</p>

```text
pod "oracle-6fd848fb-nj9rf" deleted from bibliotheque namespace
NAME                    READY   STATUS    RESTARTS   AGE
oracle-6fd848fb-8vlbj   1/1     Running   0          33s
```

Un **nouveau** Pod, au nom différent, tourne déjà depuis une demi-minute : le ReplicaSet a vu qu'il manquait un Pod et en a créé un aussitôt, pendant que `kubectl delete` attendait la fin de l'arrêt de l'ancien. `1/1` dit seulement que le conteneur tourne, pas que la base répond : on apprendra au chapitre 7 à le dire à Kubernetes. C'est l'**autoréparation**. Mais attention : le nouveau Pod est une base **neuve**, les données de l'ancien sont perdues. Le chapitre 7 y remédie.

<div class="box piege" markdown="1">
Piège : modifier un Pod géré par un Deployment

Un Pod créé par un Deployment ne se modifie pas : on modifie le **Deployment** (le fichier, puis `kubectl apply`), et Kubernetes remplace les Pods. Un Pod corrigé à la main serait remplacé à la prochaine occasion par un Pod conforme au modèle.
</div>

<div class="box tp" markdown="1">
TP guidé 5 — Pods et Deployments

1. Créez le namespace, appliquez `oracle-pod.yaml`, puis suivez le Pod avec `kubectl get pods -n bibliotheque -w` (`Ctrl + C` pour quitter).
2. Lisez sa description complète : `kubectl describe pod oracle -n bibliotheque`. Repérez la partie *Events*, en bas.
3. Supprimez le Pod, appliquez `oracle-deployment.yaml`, puis supprimez le Pod du Deployment : notez le nom du nouveau Pod.
4. Changez `replicas: 1` en `replicas: 2` et réappliquez : combien de Pods Oracle tournent ? Remettez `1`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre un Pod et un Deployment ? Lequel utilise-t-on en pratique ?
2. ★★ `kubectl` accepte des noms courts : `po`, `deploy`… Quelle commande les liste ?
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★ — Lire les étiquettes

Avec `kubectl get pods -n bibliotheque --show-labels`, regardez les étiquettes du Pod Oracle. Que se passe-t-il si l'on retire l'étiquette `app` du Pod (`kubectl label pod <nom> app-`) ? Prévoyez la réponse avant d'essayer, en relisant le rôle du `selector`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Kubernetes maintient un état souhaité, décrit en YAML : `apiVersion`, `kind`, `metadata`, `spec`.
- `kubectl apply -f`, `get`, `describe`, `logs`, `exec`, `delete` ; `-n` pour le namespace.
- Pod : des conteneurs qui tournent ; Deployment → ReplicaSet → Pods : un nombre de Pods maintenu.
- Les étiquettes et les sélecteurs relient les objets entre eux.
</div>

# Services, ConfigMap et Secret : relier l'API à la base {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- donner à Oracle une adresse stable dans le cluster, avec un **Service** ;
- passer la configuration de l'API par une **ConfigMap**, les mots de passe par un **Secret** ;
- lancer deux exemplaires de l'API et les joindre depuis le poste.
</div>

<div class="box clair" markdown="1">
En clair

Les Pods vont et viennent, et leur adresse IP change à chaque fois. Un **Service** est une adresse **stable**, avec un nom, qui transmet le trafic aux Pods du moment, choisis par leurs étiquettes. C'est le rôle que jouaient le nom de conteneur (chapitre 2) et le nom de service Compose (chapitre 4).
</div>

## Les mots de passe dans un Secret

```yaml
# Les mots de passe, à part : un Secret. (Pour le livre, ils sont écrits ici en clair ;
# dans un vrai projet, ce fichier ne serait pas dans Git.)
apiVersion: v1
kind: Secret
metadata:
  name: identifiants-oracle
type: Opaque
stringData:
  mot-de-passe-system: bibliotheque_system
  mot-de-passe-bibliotheque: bibliotheque
```

Un **Secret** range des données sensibles à part des Deployments : on peut en limiter l'accès, et ne pas les mettre dans le même dépôt que le reste. `stringData` permet de les écrire en clair dans le fichier ; Kubernetes les stocke encodées.

## Oracle et son Service

```yaml
# Oracle : un Deployment (le Pod) et un Service (son adresse stable, « oracle », dans le cluster).
apiVersion: apps/v1
kind: Deployment
metadata:
  name: oracle
spec:
  replicas: 1
  selector:
    matchLabels:
      app: oracle
  template:
    metadata:
      labels:
        app: oracle
    spec:
      containers:
        - name: oracle
          image: gvenzl/oracle-xe:21-slim-faststart
          env:
            - name: APP_USER
              value: bibliotheque
            - name: ORACLE_PASSWORD
              valueFrom:
                secretKeyRef: { name: identifiants-oracle, key: mot-de-passe-system }
            - name: APP_USER_PASSWORD
              valueFrom:
                secretKeyRef: { name: identifiants-oracle, key: mot-de-passe-bibliotheque }
          ports:
            - containerPort: 1521
---
apiVersion: v1
kind: Service
metadata:
  name: oracle
spec:
  selector:
    app: oracle                 # le trafic va aux Pods qui portent cette étiquette
  ports:
    - port: 1521
```

Deux nouveautés. Les mots de passe sont lus dans le Secret (`valueFrom: secretKeyRef`). Et le fichier contient un second objet, après `---` : le **Service** `oracle`, qui transmet le port 1521 aux Pods étiquetés `app: oracle`. Dans le cluster, la base s'appelle désormais simplement `oracle`.

```bash
kubectl create namespace bibliotheque
kubectl apply -n bibliotheque -f k8s/06-services/secret.yaml -f k8s/06-services/oracle.yaml
```

<p class="res">Résultat</p>

```text
namespace/bibliotheque created
secret/identifiants-oracle created
deployment.apps/oracle created
service/oracle created
```

```bash
kubectl get pods,services -n bibliotheque
```

<p class="res">Résultat</p>

```text
NAME                          READY   STATUS    RESTARTS   AGE
pod/oracle-6c69bcb47d-vbgj2   1/1     Running   0          2m40s

NAME             TYPE        CLUSTER-IP       EXTERNAL-IP   PORT(S)    AGE
service/oracle   ClusterIP   10.101.145.144   <none>        1521/TCP   2m40s
```

Le Service a reçu une adresse fixe dans le cluster (`CLUSTER-IP`). Son type, `ClusterIP`, est le type par défaut : joignable depuis les Pods, pas depuis le poste.

## L'API : ConfigMap, deux réplicas et un NodePort

```yaml
# La configuration de l'API, hors de l'image : une ConfigMap, lue comme variables d'environnement.
apiVersion: v1
kind: ConfigMap
metadata:
  name: api-config
data:
  QUARKUS_DATASOURCE_JDBC_URL: jdbc:oracle:thin:@//oracle:1521/XEPDB1
  QUARKUS_DATASOURCE_USERNAME: bibliotheque
```

Une **ConfigMap** contient de la configuration non secrète. L'API la reçoit en bloc comme variables d'environnement (`envFrom`), et son mot de passe vient du Secret :

```yaml
# L'API : deux Pods identiques, et un Service qui les rend joignables depuis le poste (port 30080).
apiVersion: apps/v1
kind: Deployment
metadata:
  name: api
spec:
  replicas: 2
  selector:
    matchLabels:
      app: api
  template:
    metadata:
      labels:
        app: api
    spec:
      containers:
        - name: api
          image: bibliotheque-api:1.0           # l'image construite au chapitre 3
          envFrom:
            - configMapRef: { name: api-config }
          env:
            - name: QUARKUS_DATASOURCE_PASSWORD
              valueFrom:
                secretKeyRef: { name: identifiants-oracle, key: mot-de-passe-bibliotheque }
          ports:
            - containerPort: 8080
---
apiVersion: v1
kind: Service
metadata:
  name: api
spec:
  type: NodePort                # ouvert sur le nœud, donc sur localhost avec Docker Desktop
  selector:
    app: api
  ports:
    - port: 8080
      nodePort: 30080
```

`replicas: 2` : deux Pods identiques. Le Service `api` est de type `NodePort` : il ouvre le port 30080 sur le nœud. Avec Docker Desktop, le nœud est la machine elle-même : l'API répond sur `localhost:30080`. L'image `bibliotheque-api:1.0` est celle du chapitre 3 : en mode kubeadm, le cluster la trouve directement parmi les images de Docker.

```bash
kubectl apply -n bibliotheque -f k8s/06-services/api-config.yaml -f k8s/06-services/api.yaml
kubectl rollout status deployment/api -n bibliotheque
kubectl get pods -n bibliotheque
```

<p class="res">Résultat</p>

```text
configmap/api-config created
deployment.apps/api created
service/api created
Waiting for deployment spec update to be observed...
Waiting for deployment spec update to be observed...
Waiting for deployment "api" rollout to finish: 0 out of 2 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 0 of 2 updated replicas are available...
Waiting for deployment "api" rollout to finish: 1 of 2 updated replicas are available...
deployment "api" successfully rolled out
NAME                      READY   STATUS    RESTARTS   AGE
api-554c6ff6f8-4fcgx      1/1     Running   0          52s
api-554c6ff6f8-58l2m      1/1     Running   0          52s
oracle-6c69bcb47d-vbgj2   1/1     Running   0          3m35s
```

`kubectl rollout status` attend que le Deployment ait tous ses Pods. Deux Pods `api-…`, un Pod `oracle-…`.

```bash
curl -s -X POST localhost:30080/livres -H 'Content-Type: application/json' -d @donnees/germinal.json; echo
curl -s localhost:30080/livres; echo
```

<p class="res">Résultat</p>

```text
{"isbn":"9782253004226","titre":"Germinal","auteur":"Émile Zola","genre":"roman","annee":1885}
[{"isbn":"9782253004226","titre":"Germinal","auteur":"Émile Zola","genre":"roman","annee":1885}]
```

## La répartition

Le Service répartit les requêtes entre les Pods de l'API. `GET /version` dit quel conteneur répond :

```bash
for i in 1 2 3 4 5 6; do curl -s localhost:30080/version; echo; done
```

<p class="res">Résultat</p>

```text
{"version":"1.0","conteneur":"api-554c6ff6f8-4fcgx"}
{"version":"1.0","conteneur":"api-554c6ff6f8-4fcgx"}
{"version":"1.0","conteneur":"api-554c6ff6f8-4fcgx"}
{"version":"1.0","conteneur":"api-554c6ff6f8-58l2m"}
{"version":"1.0","conteneur":"api-554c6ff6f8-58l2m"}
{"version":"1.0","conteneur":"api-554c6ff6f8-58l2m"}
```

Les noms de conteneur sont ceux des Pods de l'API : chaque nouvelle connexion est envoyée à l'un des Pods prêts, choisi au hasard. Ce n'est pas un tour de rôle strict : sur quelques requêtes, un Pod peut en recevoir bien plus que l'autre ; sur des milliers, la charge s'équilibre. Si un Pod tombe, le Service n'envoie plus rien vers lui.

<div class="box piege" markdown="1">
Piège : un Secret n'est pas chiffré

```bash
kubectl get secret identifiants-oracle -n bibliotheque -o jsonpath='{.data.mot-de-passe-bibliotheque}'; echo
kubectl get secret identifiants-oracle -n bibliotheque -o jsonpath='{.data.mot-de-passe-bibliotheque}' | base64 -d; echo
```

<p class="res">Résultat</p>

```text
YmlibGlvdGhlcXVl
bibliotheque
```

Ce que Kubernetes montre d'un Secret est seulement **encodé** en Base64, une écriture réversible : `base64 -d` rend le mot de passe. Un Secret protège par les **droits d'accès** au cluster, pas par le chiffrement. Ne versionnez jamais un vrai mot de passe dans un fichier `secret.yaml` ; en entreprise, les secrets viennent d'un coffre (un gestionnaire de secrets).
</div>

<div class="box tp" markdown="1">
TP guidé 6 — Relier l'API

1. Appliquez les quatre fichiers de `k8s/06-services`, dans l'ordre du chapitre, et attendez la fin de chaque démarrage.
2. Créez Germinal et Candide sur `localhost:30080`, puis appelez `/version` plusieurs fois.
3. Supprimez l'un des deux Pods de l'API pendant que vous appelez `/livres` en boucle (`for i in $(seq 20); do curl -s localhost:30080/livres; echo; sleep 1; done`). Le service est-il interrompu ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre un Service `ClusterIP` et un Service `NodePort` ? Lequel pour Oracle, lequel pour l'API, et pourquoi ?
2. ★★ Comment voir à quels Pods (quelles adresses) le Service `api` envoie le trafic ?
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★ — Changer la configuration

On veut que l'API affiche la version `1.0-k8s` sans reconstruire l'image. Que faut-il ajouter, et où ? Les Pods déjà lancés voient-ils le changement ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Service : un nom et une adresse stables devant des Pods choisis par étiquettes ; `ClusterIP` (interne) ou `NodePort` (ouvert sur le nœud).
- ConfigMap pour la configuration, Secret pour les mots de passe ; `envFrom`, `valueFrom`.
- Un Secret est encodé en Base64, pas chiffré.
- Plusieurs réplicas derrière un Service : la charge est répartie.
</div>

# Stockage et santé : volumes persistants et sondes {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- garder les données d'Oracle avec un **PersistentVolumeClaim** ;
- dire à Kubernetes quand un Pod est prêt et vivant, avec des **sondes** ;
- réserver des ressources ;
- tout appliquer en une commande avec **Kustomize**.
</div>

<div class="box clair" markdown="1">
En clair

Au chapitre 5, Oracle repartait d'une base vide à chaque nouveau Pod. Il lui faut un **volume persistant**, comme au chapitre 2. Et Kubernetes doit savoir quand un Pod est **prêt** à recevoir du trafic, et s'il est encore **vivant** : il pose la question à intervalles réguliers, avec des **sondes**.
</div>

## Un volume qui survit aux Pods

```yaml
apiVersion: v1
kind: PersistentVolumeClaim
metadata:
  name: oracle-donnees
spec:
  accessModes: [ReadWriteOnce]  # un seul nœud à la fois peut l'écrire
  resources:
    requests:
      storage: 5Gi
```

Un **PersistentVolumeClaim** (PVC) est une **demande** de stockage : 5 Go, accessibles en écriture par un seul nœud à la fois (`ReadWriteOnce`). Kubernetes y répond en créant un **PersistentVolume** grâce à la classe de stockage par défaut ; avec Docker Desktop, c'est un dossier de sa machine virtuelle (classe `hostpath`). Le Deployment d'Oracle monte ce volume là où l'image range la base :

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: oracle
spec:
  replicas: 1
  strategy:
    type: Recreate              # arrêter l'ancien Pod avant de démarrer le nouveau (un seul écrivain)
  selector:
    matchLabels:
      app: oracle
  template:
    metadata:
      labels:
        app: oracle
    spec:
      initContainers:           # lancé jusqu'au bout AVANT le conteneur principal
        - name: copier-la-base
          image: gvenzl/oracle-xe:21-slim-faststart
          # Un volume Kubernetes arrive vide : on y copie la base toute prête de l'image,
          # la première fois seulement (Docker, lui, le fait tout seul pour un volume nommé).
          command: ["sh", "-c", "[ -d /volume/XE ] || cp -a /opt/oracle/oradata/. /volume/"]
          volumeMounts:
            - name: donnees
              mountPath: /volume
      containers:
        - name: oracle
          image: gvenzl/oracle-xe:21-slim-faststart
          env:
            - name: APP_USER
              value: bibliotheque
            - name: ORACLE_PASSWORD
              valueFrom:
                secretKeyRef: { name: identifiants-oracle, key: mot-de-passe-system }
            - name: APP_USER_PASSWORD
              valueFrom:
                secretKeyRef: { name: identifiants-oracle, key: mot-de-passe-bibliotheque }
          ports:
            - containerPort: 1521
          volumeMounts:
            - name: donnees
              mountPath: /opt/oracle/oradata
          readinessProbe:       # « prêt » quand le script de l'image dit que la base répond
            exec:
              command: [healthcheck.sh]
            periodSeconds: 10
            timeoutSeconds: 5
          resources:
            requests: { memory: 1Gi, cpu: 250m }
      volumes:
        - name: donnees
          persistentVolumeClaim:
            claimName: oracle-donnees
```

Quatre ajouts par rapport au chapitre 6 :

- un **conteneur d'initialisation** (`initContainers`), lancé jusqu'au bout avant le conteneur principal : il copie la base toute prête de l'image dans le volume, la première fois seulement (encadré ci-dessous) ;
- `strategy: Recreate` : lors d'un remplacement, arrêter l'ancien Pod **avant** de démarrer le nouveau, puisque deux Oracle ne peuvent pas écrire les mêmes fichiers ;
- une **sonde de disponibilité** (`readinessProbe`) : le script `healthcheck.sh` de l'image, déjà utilisé par Compose au chapitre 4. Tant qu'il échoue, le Pod n'est pas « prêt », et son Service ne lui envoie rien ;
- des **ressources** demandées (`requests`) : 1 Gio de mémoire et un quart de processeur, réservés sur le nœud.

<div class="box piege" markdown="1">
Piège : un volume Kubernetes arrive vide

Au chapitre 2, le volume Docker vide a été **rempli avec ce que l'image contenait** à cet endroit : la variante `faststart` y range sa base déjà créée, et Oracle l'a trouvée. Un volume persistant Kubernetes, lui, est monté **vide**, et cache ce que l'image contenait. Sans le conteneur d'initialisation, Oracle démarre sans fichiers de base, s'arrête, et le Pod redémarre en boucle (`CrashLoopBackOff`) : c'est ce qui s'est passé au premier essai de ce chapitre. Le test `[ -d /volume/XE ]` évite de recopier la base, et d'écraser les données, aux démarrages suivants.
</div>

## Les sondes de l'API

```yaml
          startupProbe:         # le démarrage peut être long : jusqu'à 30 × 5 s
            httpGet: { path: /q/health/started, port: 8080 }
            periodSeconds: 5
            failureThreshold: 30
          readinessProbe:       # prêt à recevoir du trafic (la base répond)
            httpGet: { path: /q/health/ready, port: 8080 }
            periodSeconds: 5
          livenessProbe:        # toujours vivant ; sinon Kubernetes redémarre le conteneur
            httpGet: { path: /q/health/live, port: 8080 }
            periodSeconds: 10
          lifecycle:
            preStop:            # avant l'arrêt : encore 5 s de service, le temps que le
              exec:             # Service cesse d'envoyer du trafic vers ce Pod
                command: ["sleep", "5"]
```

Quarkus fournit une adresse par question, grâce à `smallrye-health` :

| Sonde | Adresse | Question | Si la réponse est non |
|---|---|---|---|
| `startupProbe` | `/q/health/started` | as-tu fini de démarrer ? | on attend (jusqu'à 30 × 5 s) ; les autres sondes attendent aussi |
| `readinessProbe` | `/q/health/ready` | peux-tu servir ? (la base répond-elle ?) | le Service ne t'envoie plus de requêtes |
| `livenessProbe` | `/q/health/live` | es-tu encore vivant ? | Kubernetes redémarre le conteneur |

Le crochet `preStop` est exécuté juste avant l'arrêt d'un Pod : `sleep 5` le laisse servir encore cinq secondes, le temps que le Service cesse de lui envoyer des requêtes (chapitre 8). Les `limits` plafonnent la mémoire : au-delà de 512 Mio, le conteneur est arrêté et redémarré.

## Tout en une commande : Kustomize

```yaml
# Toute la bibliothèque en une commande : kubectl apply -k k8s/final
namespace: bibliotheque         # chaque objet est placé dans ce namespace
resources:
  - namespace.yaml
  - secret.yaml
  - api-config.yaml
  - oracle.yaml
  - api.yaml
```

Un fichier `kustomization.yaml` liste les manifestes d'une application ; `kubectl apply -k dossier` les applique tous, en plaçant chaque objet dans le namespace indiqué.

```bash
kubectl apply -k k8s/final
```

<p class="res">Résultat</p>

```text
namespace/bibliotheque created
configmap/api-config created
secret/identifiants-oracle created
service/api created
service/oracle created
persistentvolumeclaim/oracle-donnees created
deployment.apps/api created
deployment.apps/oracle created
```

```bash
kubectl rollout status deployment/oracle -n bibliotheque --timeout=10m
kubectl rollout status deployment/api -n bibliotheque --timeout=10m
kubectl get pods,pvc -n bibliotheque
```

<p class="res">Résultat</p>

```text
Waiting for deployment "oracle" rollout to finish: 0 out of 1 new replicas have been updated...
Waiting for deployment "oracle" rollout to finish: 0 of 1 updated replicas are available...
deployment "oracle" successfully rolled out
Waiting for deployment "api" rollout to finish: 0 of 2 updated replicas are available...
Waiting for deployment "api" rollout to finish: 1 of 2 updated replicas are available...
deployment "api" successfully rolled out
NAME                        READY   STATUS    RESTARTS      AGE
pod/api-5979dfbf7c-7dfmh    1/1     Running   3 (90s ago)   4m17s
pod/api-5979dfbf7c-jqs2j    1/1     Running   3 (90s ago)   4m17s
pod/oracle-689664f6-rcs7w   1/1     Running   0             4m17s

NAME                                   STATUS   VOLUME                                     CAPACITY   ACCESS MODES   STORAGECLASS   VOLUMEATTRIBUTESCLASS   AGE
persistentvolumeclaim/oracle-donnees   Bound    pvc-588ecb67-0a82-4450-b95d-c32ade598abc   5Gi        RWO            hostpath       <unset>                 4m18s
```

Le PVC est `Bound` (lié) à un volume créé pour lui. Les Pods sont `1/1` prêts : pour Oracle, cela veut dire maintenant que la base répond, pas seulement que le conteneur tourne. Remarquez la colonne `RESTARTS` de l'API : `apply -k` a lancé l'API en même temps que la base. Tant qu'Oracle n'était pas prêt, Hibernate ne pouvait pas se connecter au démarrage, l'API s'arrêtait en erreur, et Kubernetes la relançait, en espaçant les essais. Après quelques redémarrages, la base répondait. C'est l'autoréparation au travail ; on pourrait l'éviter avec un conteneur d'initialisation qui attend la base, comme pour Oracle.

```bash
curl -s -X POST localhost:30080/livres -H 'Content-Type: application/json' -d @donnees/germinal.json; echo
curl -s -X POST localhost:30080/livres -H 'Content-Type: application/json' -d @donnees/candide.json; echo
```

<p class="res">Résultat</p>

```text
{"isbn":"9782253004226","titre":"Germinal","auteur":"Émile Zola","genre":"roman","annee":1885}
{"isbn":"9782070408504","titre":"Candide","auteur":"Voltaire","genre":"conte","annee":1759}
```

## Perdre la base, et la retrouver

On supprime le Pod d'Oracle, comme au chapitre 5, et l'on regarde, une vingtaine de secondes plus tard, l'état des Pods et les derniers échecs de sonde :

```bash
kubectl delete pod -n bibliotheque -l app=oracle
kubectl get pods -n bibliotheque
kubectl get events -n bibliotheque --sort-by=.lastTimestamp --field-selector reason=Unhealthy \
  -o custom-columns=POD:.involvedObject.name,MESSAGE:.message | tail -n 2
```

<p class="res">Résultat</p>

```text
pod "oracle-689664f6-rcs7w" deleted from bibliotheque namespace
NAME                    READY   STATUS    RESTARTS        AGE
api-5979dfbf7c-7dfmh    0/1     Running   3 (2m22s ago)   5m9s
api-5979dfbf7c-jqs2j    0/1     Running   3 (2m22s ago)   5m9s
oracle-689664f6-dnt2j   0/1     Running   0               45s
api-5979dfbf7c-7dfmh    Readiness probe failed: HTTP probe failed with statuscode: 503
api-5979dfbf7c-jqs2j    Readiness probe failed: HTTP probe failed with statuscode: 503
```

Le nouveau Pod Oracle démarre, mais la base n'est pas encore prête. Les Pods de l'API tournent toujours (`Running`), mais ne sont plus prêts (`0/1`) : `/q/health/ready` répond `503`, puisque la base est injoignable. Le Service cesse de leur envoyer du trafic, au lieu de servir des erreurs. Ils ne sont **pas** redémarrés : leur sonde de vie, elle, répond toujours.

```bash
kubectl rollout status deployment/oracle -n bibliotheque --timeout=10m
kubectl get pods -n bibliotheque
curl -s localhost:30080/livres; echo
```

<p class="res">Résultat</p>

```text
Waiting for deployment "oracle" rollout to finish: 0 of 1 updated replicas are available...
deployment "oracle" successfully rolled out
NAME                    READY   STATUS    RESTARTS        AGE
api-5979dfbf7c-7dfmh    1/1     Running   3 (2m41s ago)   5m28s
api-5979dfbf7c-jqs2j    1/1     Running   3 (2m41s ago)   5m28s
oracle-689664f6-dnt2j   1/1     Running   0               64s
[{"isbn":"9782070408504","titre":"Candide","auteur":"Voltaire","genre":"conte","annee":1759},{"isbn":"9782253004226","titre":"Germinal","auteur":"Émile Zola","genre":"roman","annee":1885}]
```

Le nouveau Pod Oracle a retrouvé la base sur le volume : Germinal et Candide sont toujours là. Les Pods de l'API sont redevenus prêts tout seuls, sans redémarrer.

<div class="box piege" markdown="1">
Piège : une sonde de vie qui dépend de la base

Si `livenessProbe` vérifiait la base, chaque panne de la base ferait redémarrer **tous** les Pods de l'API, en boucle, sans rien réparer. La sonde de vie ne doit tester que l'application elle-même ; les dépendances vont dans la sonde de disponibilité. C'est exactement la répartition que fait Quarkus entre `/live` et `/ready`.
</div>

<div class="box tp" markdown="1">
TP guidé 7 — Panne et retour

1. Appliquez `k8s/final` avec `kubectl apply -k`, puis suivez les Pods avec `kubectl get pods -n bibliotheque -w`.
2. Créez deux livres, puis supprimez le Pod Oracle. Pendant le redémarrage, appelez `localhost:30080/livres` : quelle réponse obtenez-vous ?
3. Lisez les sondes et les événements d'un Pod de l'API avec `kubectl describe pod -n bibliotheque -l app=api`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre `readinessProbe` et `livenessProbe` ? Que fait Kubernetes quand chacune échoue ?
2. ★★ Pourquoi `strategy: Recreate` pour Oracle, alors que l'API garde la stratégie par défaut ?
3. ★★ Quel objet Kubernetes a créé le dossier qui contient la base, et comment le voir ?
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★★ — Une sonde de démarrage pour Oracle

Le premier démarrage d'Oracle sur un volume vide prend une à deux minutes. Ajoutez au conteneur Oracle une `startupProbe` (avec `healthcheck.sh`) qui laisse jusqu'à 5 minutes, puis une `livenessProbe`. Pourquoi la sonde de vie seule, sans sonde de démarrage, serait-elle dangereuse ici ?
</div>

<div class="box retenir" markdown="1">
À retenir

- PersistentVolumeClaim : une demande de stockage, satisfaite par un PersistentVolume ; les données survivent aux Pods.
- `startupProbe`, `readinessProbe`, `livenessProbe` : démarré, prêt, vivant. Les dépendances dans « prêt », jamais dans « vivant ».
- `requests` réserve, `limits` plafonne.
- `kubectl apply -k` applique un dossier décrit par `kustomization.yaml`.
</div>

# Projet de synthèse : passer à l'échelle et mettre à jour {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- changer le nombre de Pods de l'API ;
- déployer une nouvelle version sans interruption ;
- revenir à la version précédente ;
- tout supprimer proprement.
</div>

<div class="box clair" markdown="1">
En clair

Toute la bibliothèque tourne dans Kubernetes. Reste à la faire vivre : ajouter des exemplaires de l'API quand la charge monte, et livrer une nouvelle version **progressivement**, Pod par Pod, sans que les utilisateurs voient de coupure, avec la possibilité de faire marche arrière.
</div>

## Passer à trois Pods

```bash
kubectl scale deployment/api -n bibliotheque --replicas=3
kubectl rollout status deployment/api -n bibliotheque
kubectl get pods -n bibliotheque -l app=api
```

<p class="res">Résultat</p>

```text
deployment.apps/api scaled
Waiting for deployment "api" rollout to finish: 2 of 3 updated replicas are available...
deployment "api" successfully rolled out
NAME                   READY   STATUS    RESTARTS      AGE
api-5979dfbf7c-5ljkx   1/1     Running   4 (46s ago)   4m7s
api-5979dfbf7c-77rds   1/1     Running   0             16s
api-5979dfbf7c-fvngb   1/1     Running   4 (56s ago)   4m8s
```

`kubectl scale` change `replicas` ; le ReplicaSet crée le Pod manquant. Le Service l'inclut dès que sa sonde de disponibilité répond. En pratique, on modifierait plutôt `replicas` dans `api.yaml`, pour que le fichier reste la référence.

## Une nouvelle version

La version 1.1 de l'API est la même application, construite avec un autre argument : c'est le `ARG VERSION` du Dockerfile (chapitre 3).

```bash
docker build -q --build-arg VERSION=1.1 -t bibliotheque-api:1.1 api
kubectl set image deployment/api -n bibliotheque api=bibliotheque-api:1.1
kubectl rollout status deployment/api -n bibliotheque
```

<p class="res">Résultat</p>

```text
sha256:e8cf2eed7be3fa059c4adfb3763a76930bc6252c6ae9f5280a14a65afacd5122
deployment.apps/api image updated
Waiting for deployment spec update to be observed...
Waiting for deployment "api" rollout to finish: 1 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 1 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 1 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 2 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 2 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 2 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 2 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 1 old replicas are pending termination...
Waiting for deployment "api" rollout to finish: 1 old replicas are pending termination...
Waiting for deployment "api" rollout to finish: 1 old replicas are pending termination...
deployment "api" successfully rolled out
```

`docker build -q` n'affiche que l'identifiant de l'image. `kubectl set image` change l'image du modèle des Pods : un nouveau ReplicaSet est créé, et Kubernetes remplace les Pods **progressivement** (stratégie `RollingUpdate`, par défaut) : il démarre un nouveau Pod, attend qu'il soit prêt, arrête un ancien, et recommence. À tout moment, des Pods prêts servent les requêtes.

```bash
for i in 1 2 3; do curl -s localhost:30080/version; echo; done
kubectl rollout history deployment/api -n bibliotheque
```

<p class="res">Résultat</p>

```text
{"version":"1.0","conteneur":"api-5979dfbf7c-5ljkx"}
{"version":"1.1","conteneur":"api-59bbd6bc8b-6flz6"}
{"version":"1.1","conteneur":"api-59bbd6bc8b-jkzfq"}
deployment.apps/api 
REVISION  CHANGE-CAUSE
1         <none>
2         <none>
```

La première réponse vient encore de la version `1.0` : un ancien Pod, déjà retiré du Deployment, qui finit de servir pendant son `preStop` (chapitre 7). Les suivantes viennent des nouveaux Pods, en `1.1`, aux noms nouveaux. Aucune requête n'a échoué. `kubectl rollout history` liste les **révisions** du Deployment : la première (1.0, au départ), la seconde (1.1).

## Revenir en arrière

```bash
kubectl rollout undo deployment/api -n bibliotheque
kubectl rollout status deployment/api -n bibliotheque
for i in 1 2 3; do curl -s localhost:30080/version; echo; done
```

<p class="res">Résultat</p>

```text
Warning: resource deployments/api was previously managed with 'kubectl apply'. Rolling back will not update the kubectl.kubernetes.io/last-applied-configuration annotation, which may cause unexpected behavior on future 'kubectl apply' operations. Consider using 'kubectl apply' with your previous configuration file instead.
deployment.apps/api rolled back
Waiting for deployment "api" rollout to finish: 0 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 1 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 1 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 1 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 1 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 2 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 2 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 2 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 2 out of 3 new replicas have been updated...
Waiting for deployment "api" rollout to finish: 1 old replicas are pending termination...
Waiting for deployment "api" rollout to finish: 1 old replicas are pending termination...
Waiting for deployment "api" rollout to finish: 1 old replicas are pending termination...
deployment "api" successfully rolled out
{"version":"1.0","conteneur":"api-5979dfbf7c-r4t8v"}
{"version":"1.0","conteneur":"api-5979dfbf7c-z9mxl"}
{"version":"1.0","conteneur":"api-5979dfbf7c-m2pnw"}
```

`kubectl rollout undo` revient à la révision précédente : Kubernetes reprend l'ancien ReplicaSet et remplace de nouveau les Pods, de la même façon progressive. L'API répond `1.0`. L'avertissement rappelle que le Deployment avait été créé par `kubectl apply` : le fichier `api.yaml` et le cluster ne disent plus la même chose. C'est un signe de plus qu'il vaut mieux faire ces changements dans les fichiers (exercice 2).

## Tout supprimer

```bash
kubectl delete -k k8s/final
```

<p class="res">Résultat</p>

```text
namespace "bibliotheque" deleted
configmap "api-config" deleted from bibliotheque namespace
secret "identifiants-oracle" deleted from bibliotheque namespace
service "api" deleted from bibliotheque namespace
service "oracle" deleted from bibliotheque namespace
persistentvolumeclaim "oracle-donnees" deleted from bibliotheque namespace
deployment.apps "api" deleted from bibliotheque namespace
deployment.apps "oracle" deleted from bibliotheque namespace
```

`kubectl delete -k` supprime tout ce que `apply -k` avait créé, y compris le namespace et le PVC ; le volume, dont la politique de récupération est `Delete`, est supprimé avec lui.

<div class="box piege" markdown="1">
Piège : la requête qui tombe sur un Pod qui s'arrête

À la première exécution de ce chapitre, sans le crochet `preStop` du chapitre 7, un appel lancé juste après la mise à jour a reçu une réponse vide (`curl` code 52). Retirer un Pod du Service prend un court instant ; pendant ce temps, une connexion peut encore arriver sur un ancien Pod qui a déjà reçu l'ordre de s'arrêter. Le `sleep 5` du `preStop` le fait servir quelques secondes de plus : avec lui, la même exécution n'a eu aucune erreur.
</div>

<div class="box piege" markdown="1">
Piège : l'étiquette `latest`

Si l'on construit toujours `bibliotheque-api:latest`, `kubectl set image` ne voit aucun changement (l'image s'appelle pareil), et `rollout undo` ne sait pas revenir à « l'ancienne latest ». Donnez à chaque version une étiquette distincte (`1.0`, `1.1`) : c'est ce qui rend les mises à jour et les retours en arrière fiables.
</div>

<div class="box tp" markdown="1">
TP guidé 8 — Livrer

1. Appliquez `k8s/final`, puis passez à trois Pods.
2. Dans un second terminal, appelez `/version` en boucle (`while true; do curl -s localhost:30080/version; echo; sleep 0.5; done`).
3. Construisez la 1.1 et lancez `kubectl set image` : observez la boucle passer de `1.0` à `1.1` sans erreur.
4. Revenez en arrière avec `rollout undo`, puis supprimez tout avec `kubectl delete -k k8s/final`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi la mise à jour progressive ne coupe-t-elle pas le service ? Quel rôle y joue la sonde de disponibilité ?
2. ★★ Que faut-il changer, et où, pour que la version 1.1 devienne la référence durable du dépôt, plutôt qu'un `kubectl set image` tapé à la main ?
</div>

<div class="box projet" markdown="1">
Mini-projet 8 ★★★ — La bibliothèque en production

Dressez la liste de ce qui manque à ce déploiement pour un vrai service public : pensez aux mots de passe, au nom de domaine et au HTTPS, aux sauvegardes de la base, aux mises à jour du schéma (le `schema-management.strategy=update` du tome 2) et à la base elle-même. Pour chaque point, dites quel outil ou quel objet Kubernetes s'en chargerait.
</div>

<div class="box retenir" markdown="1">
À retenir

- `kubectl scale` change le nombre de Pods ; mieux : modifier `replicas` dans le fichier.
- `kubectl set image` déclenche une mise à jour progressive ; `rollout status`, `history`, `undo`.
- Une étiquette d'image par version.
- `kubectl delete -k` supprime toute l'application.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés marqués d'une commande ont été exécutés comme le reste du livre, et le résultat est la sortie réelle. Les autres sont des réponses rédigées ; celles marquées « non exécuté » décrivent un comportement qui n'a pas été vérifié pour ce livre.

## Chapitre 0

**Exercice 1** — Une machine virtuelle contient un système complet, avec son propre noyau, et simule une machine ; un conteneur ne contient que l'application et ses fichiers, et partage le noyau de l'hôte. Conséquences : le conteneur démarre en quelques secondes au lieu de dizaines, et pèse moins lourd.

**Exercice 2** — L'image Oracle a un *entrypoint*, `container-entrypoint.sh`, qui démarre la base : tout ce qu'on écrit après le nom de l'image lui est passé en argument. Pour lancer un autre programme, on remplace l'entrypoint.

**Exercice 3** — Ni l'un ni l'autre : le noyau Linux de la machine virtuelle WSL 2 de Docker Desktop (`microsoft-standard-WSL2`), partagé par tous les conteneurs.

```bash
docker run --rm --entrypoint uname gvenzl/oracle-xe:21-slim-faststart -r
```

<p class="res">Résultat</p>

```text
6.6.87.2-microsoft-standard-WSL2
```

**Mini-projet 0** — L'image `gvenzl/oracle-xe:21-slim-faststart` est la classe : un modèle figé, téléchargé une fois. Chaque `docker run` crée un objet, un conteneur, avec son propre nom, son propre état et sa propre couche modifiable ; on peut en créer autant qu'on veut à partir de la même image.

## Chapitre 1

**Exercice 1** — `stop` arrête le conteneur et le garde, avec ses fichiers ; `rm` le supprime. `start` relance un conteneur existant ; `run` en crée un nouveau à partir d'une image.

**Exercice 2** — Le second conteneur est créé, mais ne peut pas démarrer : le port 1523 du poste est déjà pris.

```bash
docker run -d --name bibliotheque-oracle-2 -p 1523:1521 -e ORACLE_PASSWORD=bibliotheque_system gvenzl/oracle-xe:21-slim-faststart
```

<p class="res">Résultat</p>

```text
822f6e0177b1cb02f6d479c77ec77c6cc920ffed2034e929794b7cd9dfb7ae06
docker: Error response from daemon: failed to set up container networking: driver failed programming external connectivity on endpoint bibliotheque-oracle-2 (2491a8200715ffdd5084481412e8c329be561264a25fd07a9dd4b4d9a3a0fdc7): Bind for 0.0.0.0:1523 failed: port is already allocated

Run 'docker run --help' for more information
```

**Exercice 3**

```bash
docker image inspect gvenzl/oracle-xe:21-slim-faststart --format '{{range .Config.Env}}{{println .}}{{end}}'
```

<p class="res">Résultat</p>

```text
PATH=/usr/local/sbin:/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin:/opt/oracle/product/21c/dbhomeXE/bin:/opt/oracle
ORACLE_BASE=/opt/oracle
ORACLE_BASE_CONFIG=/opt/oracle
ORACLE_BASE_HOME=/opt/oracle/homes/OraDBHome21cXE
ORACLE_HOME=/opt/oracle/product/21c/dbhomeXE
ORACLE_SID=XE
NLS_LANG=.AL32UTF8
```

**Mini-projet 1** — Deux `docker run -d`, avec deux noms (`--name oracle-test`, `--name oracle-formation`), deux ports du poste (`-p 1524:1521`, `-p 1525:1521`) et deux `APP_USER` ; le port **du conteneur** reste 1521 pour les deux, puisque chacun a son propre réseau. Vérification : `docker exec -i oracle-test sqlplus …` puis la même chose pour l'autre ; nettoyage : `docker rm -f oracle-test oracle-formation` (non exécuté).

## Chapitre 2

**Exercice 1** — Un volume nommé est créé et géré par Docker, dans sa machine virtuelle ; on ne s'occupe pas de son emplacement. Un dossier du poste monté (*bind mount*) est choisi par nous, et visible dans l'explorateur de fichiers ; pratique pour du code source, mais plus lent sous Windows et soumis aux droits du système de fichiers. Pour une base de données, le volume nommé.

**Exercice 2** — `APP_USER` n'agit qu'au **premier** démarrage, quand la base est créée sur un volume vide. Au second, la base existe déjà dans le volume, avec l'utilisateur dedans.

**Mini-projet 2**

```bash
docker volume inspect bibliotheque-donnees --format '{{.Mountpoint}}'
```

<p class="res">Résultat</p>

```text
/var/lib/docker/volumes/bibliotheque-donnees/_data
```

Ce chemin est **dans la machine virtuelle Linux** de Docker Desktop, pas sur Windows : on ne le trouve pas dans l'explorateur. Les données sont dans le disque virtuel de Docker Desktop.

## Chapitre 3

**Exercice 1** — Les bibliothèques changent rarement ; leur couche, la plus lourde, reste en cache quand seul notre code change. Copiées après le code, elles seraient recopiées à chaque modification, puisque toute étape refaite oblige à refaire les suivantes.

**Exercice 2** — Il limite le **contexte** envoyé au moteur par `docker build`. Sans lui, tout le dossier `api` partirait, y compris les sources et les fichiers intermédiaires de `target/` : une construction plus lente, et le risque d'envoyer des fichiers qui n'ont rien à faire dans l'image.

**Exercice 3** — La version est une variable d'environnement : `-e` la remplace au lancement.

```bash
docker run -d --name bibliotheque-api-test --network bibliotheque -p 8081:8080 \
  -e QUARKUS_DATASOURCE_JDBC_URL=jdbc:oracle:thin:@//bibliotheque-oracle:1521/XEPDB1 \
  -e QUARKUS_DATASOURCE_USERNAME=bibliotheque -e QUARKUS_DATASOURCE_PASSWORD=bibliotheque \
  -e BIBLIOTHEQUE_VERSION=1.0-essai \
  bibliotheque-api:1.0 > /dev/null
curl -s localhost:8081/version; echo
```

<p class="res">Résultat</p>

```text
{"version":"1.0-essai","conteneur":"715baabf97a3"}
```

**Mini-projet 3** — L'essentiel vient de l'image de départ (Java 17 et Red Hat UBI), loin devant les bibliothèques (58 Mo) et notre code. Pistes : une image de départ plus petite (une distribution minimale avec seulement le JRE), au prix d'outils en moins pour déboguer dans le conteneur ; ou la compilation **native** de Quarkus (GraalVM), qui produit un exécutable sans JVM, au prix d'une construction bien plus longue et de quelques limites sur la réflexion (non exécuté).

## Chapitre 4

**Exercice 1** — L'API démarrerait dès que le conteneur Oracle est lancé, avant que la base n'accepte les connexions ; Hibernate échouerait à la connexion au démarrage, et l'API s'arrêterait en erreur (non exécuté).

**Exercice 2**

```bash
docker compose config --services
```

<p class="res">Résultat</p>

```text
oracle
api
```

**Mini-projet 4** — Les deux conteneurs voudraient publier le **même** port 8080 du poste : le second ne peut pas démarrer. Il faudrait retirer `ports` du service `api` et placer devant un répartiteur (un service de plus, par exemple un serveur web configuré en *reverse proxy*), seul à publier un port ; c'est ce que fait le Service de Kubernetes au chapitre 6 (non exécuté).

## Chapitre 5

**Exercice 1** — Un Pod est un ou plusieurs conteneurs qui tournent ; s'il disparaît, il n'est pas remplacé. Un Deployment maintient un nombre de Pods à partir d'un modèle, les remplace s'ils disparaissent et gère les mises à jour. En pratique, on écrit des Deployments, jamais des Pods seuls.

**Exercice 2**

```bash
kubectl api-resources | grep -E '^(NAME|pods|deployments|services|configmaps|secrets|persistentvolumeclaims|namespaces) '
```

<p class="res">Résultat</p>

```text
NAME                                SHORTNAMES   APIVERSION                        NAMESPACED   KIND
configmaps                          cm           v1                                true         ConfigMap
namespaces                          ns           v1                                false        Namespace
persistentvolumeclaims              pvc          v1                                true         PersistentVolumeClaim
pods                                po           v1                                true         Pod
secrets                                          v1                                true         Secret
services                            svc          v1                                true         Service
deployments                         deploy       apps/v1                           true         Deployment
```

**Mini-projet 5** — Le Pod perd l'étiquette `app: oracle` : il ne correspond plus au `selector` du ReplicaSet, qui le « lâche ». Il continue de tourner, orphelin, et le ReplicaSet, à qui il manque désormais un Pod, en crée un nouveau : deux Oracle tournent (non exécuté).

## Chapitre 6

**Exercice 1** — `ClusterIP` : une adresse joignable seulement depuis le cluster ; `NodePort` : en plus, un port ouvert sur chaque nœud, joignable depuis l'extérieur. Oracle en `ClusterIP` : seule l'API doit le joindre, inutile de l'exposer. L'API en `NodePort` : on veut l'appeler depuis le poste.

**Exercice 2** — Les **EndpointSlices** du Service listent les adresses des Pods prêts :

```bash
kubectl get endpointslices -n bibliotheque -l kubernetes.io/service-name=api
```

<p class="res">Résultat</p>

```text
NAME        ADDRESSTYPE   PORTS   ENDPOINTS             AGE
api-j565l   IPv4          8080    10.1.0.23,10.1.0.22   57s
```

**Mini-projet 6** — Ajouter `BIBLIOTHEQUE_VERSION: "1.0-k8s"` à la ConfigMap `api-config` et réappliquer. Les Pods déjà lancés ne voient pas le changement : les variables d'environnement sont lues au démarrage du conteneur. Il faut les recréer, par exemple avec `kubectl rollout restart deployment/api -n bibliotheque` (non exécuté).

## Chapitre 7

**Exercice 1** — Readiness : « peux-tu servir ? » ; en cas d'échec, le Pod est retiré du Service, sans redémarrage. Liveness : « es-tu vivant ? » ; en cas d'échec répété, le conteneur est redémarré.

**Exercice 2** — Le volume est `ReadWriteOnce`, et deux bases Oracle ne peuvent pas ouvrir les mêmes fichiers. La stratégie par défaut, `RollingUpdate`, démarrerait le nouveau Pod avant d'arrêter l'ancien ; `Recreate` arrête l'ancien d'abord, au prix d'une courte coupure. L'API, sans état, profite au contraire du remplacement progressif.

**Exercice 3** — Un **PersistentVolume**, créé automatiquement par la classe de stockage `hostpath` pour répondre au PVC :

```bash
kubectl get pv
```

<p class="res">Résultat</p>

```text
NAME                                       CAPACITY   ACCESS MODES   RECLAIM POLICY   STATUS   CLAIM                         STORAGECLASS   VOLUMEATTRIBUTESCLASS   REASON   AGE
pvc-588ecb67-0a82-4450-b95d-c32ade598abc   5Gi        RWO            Delete           Bound    bibliotheque/oracle-donnees   hostpath       <unset>                          5m30s
```

**Mini-projet 7** — Une `startupProbe` `exec: [healthcheck.sh]` avec `periodSeconds: 10` et `failureThreshold: 30` (5 minutes), puis une `livenessProbe` identique, avec un seuil court. Sans sonde de démarrage, la sonde de vie échouerait pendant la création de la base et Kubernetes redémarrerait le conteneur avant la fin, indéfiniment (non exécuté).

## Chapitre 8

**Exercice 1** — Kubernetes ne retire un ancien Pod qu'une fois un nouveau **prêt**, au sens de la sonde de disponibilité : il y a toujours des Pods prêts derrière le Service. Sans sonde, un nouveau Pod serait jugé prêt dès son démarrage, avant que Quarkus ne réponde, et des requêtes échoueraient.

**Exercice 2** — Remplacer `image: bibliotheque-api:1.0` par `bibliotheque-api:1.1` dans `k8s/final/api.yaml`, valider le changement dans Git, puis `kubectl apply -k k8s/final`. Le dépôt dit alors toujours ce qui tourne ; c'est le principe des déploiements pilotés par Git (*GitOps*).

**Mini-projet 8** — Mots de passe : un gestionnaire de secrets, pas un fichier dans Git. Nom de domaine et HTTPS : un **Ingress** (ou la *Gateway API*) et un certificat, par exemple géré par cert-manager. Sauvegardes : des exports réguliers de la base (Data Pump ou RMAN pour Oracle) vers un stockage externe, et des restaurations testées. Schéma : des migrations versionnées (Flyway ou Liquibase) au lieu de `update`. La base : souvent un service géré hors du cluster, ou un opérateur Kubernetes dédié, plutôt qu'un simple Deployment.

# Aide-mémoire : docker, docker compose et kubectl {.annexe .b}

## Docker

| Commande | Effet |
|---|---|
| `docker run -d --name n -p 8080:8080 -e V=x -v vol:/chemin --network r image` | créer et lancer un conteneur |
| `docker ps`, `docker ps -a` | conteneurs en marche, tous |
| `docker logs [-f] n` | journal (suivi) |
| `docker exec -it n commande` | lancer une commande dans le conteneur |
| `docker stop n`, `docker start n`, `docker rm -f n` | arrêter, relancer, supprimer |
| `docker image ls`, `docker image history`, `docker image inspect` | images, couches, détails |
| `docker build -t nom:étiquette [--build-arg A=x] dossier` | construire une image |
| `docker volume create/ls/inspect/rm` | volumes |
| `docker network create/ls/inspect/rm` | réseaux |

## Docker Compose

| Commande | Effet |
|---|---|
| `docker compose up -d [--build]` | créer et lancer tous les services |
| `docker compose ps`, `logs [-f] [service]` | état, journaux |
| `docker compose down [--volumes]` | tout supprimer (et les volumes) |
| `docker compose config --services` | lister les services |

## kubectl

| Commande | Effet |
|---|---|
| `kubectl get nodes`, `get pods,services -n ns` | lister |
| `kubectl apply -f fichier.yaml`, `apply -k dossier` | créer ou mettre à jour |
| `kubectl describe pod nom -n ns` | détails et événements |
| `kubectl logs [-f] pod`, `exec -it pod -- cmd` | journal, commande dans un Pod |
| `kubectl delete -f`, `delete -k`, `delete pod nom` | supprimer |
| `kubectl scale deployment/n --replicas=3` | changer le nombre de Pods |
| `kubectl set image deployment/n conteneur=image:étiquette` | nouvelle version |
| `kubectl rollout status/history/undo deployment/n` | suivre, historique, revenir |

## Objets Kubernetes du livre

| Objet | Rôle | Chapitre |
|---|---|---|
| Namespace | ranger les objets d'une application | 5 |
| Pod | un ou plusieurs conteneurs qui tournent | 5 |
| Deployment, ReplicaSet | maintenir N Pods, mettre à jour | 5, 8 |
| Service (`ClusterIP`, `NodePort`) | adresse stable devant des Pods | 6 |
| ConfigMap, Secret | configuration, données sensibles | 6 |
| PersistentVolumeClaim, PersistentVolume | stockage durable | 7 |

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages et documents suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni jeu de données n'en est repris, et toutes les commandes ont été écrites et exécutées pour ce livre.

| Chapitres | Ouvrage |
|---|---|
| 0 à 4 | Vincent Sesto, Onur Yılmaz et al., *The Docker Workshop*, Packt Publishing, 2020 — progression du cours : conteneurs, images et Dockerfile, volumes, réseaux, Compose. |
| 5 à 8 | Zachary Arnold, Sahil Dua, Wei Huang et al., *The Kubernetes Workshop*, Packt Publishing, 2020 — progression du cours : Pods, Deployments, Services, ConfigMaps et Secrets, stockage, sondes. |
| 0 à 4 | Documentation de Docker (Docker Desktop, Dockerfile, Compose) — https://docs.docker.com/ |
| 5 à 8 | Documentation de Kubernetes — https://kubernetes.io/docs/ |
| 1 à 8 | Image `gvenzl/oracle-xe` — https://hub.docker.com/r/gvenzl/oracle-xe |
| 3, 7 | Guides Quarkus : *Building a Container Image*, *SmallRye Health* — https://quarkus.io/guides/ |
| 0 à 8 | Les tomes précédents de la série : *Apprendre Quarkus* (l'API), *SQL et Oracle* (Oracle dans Docker). |
