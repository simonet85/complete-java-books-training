% Réseaux
<style>
/* propre au tome Réseaux : étiquette « Résultat » et sorties des commandes */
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
  <div class="t">Réseaux<br>comprendre et diagnostiquer les communications</div>
  <div class="s">Adresses et routes, ports et prises, DNS, HTTP, TLS,<br>proxy et répartition, capture de paquets, diagnostic</div>
  <div class="rule"></div>
  <div class="m">Debian 12 · deux machines Docker · OpenJDK 17 · nginx · dnsmasq · tcpdump<br>Projet fil rouge : rendre le catalogue de la bibliothèque joignable, sûr et réparti</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le dix-septième de la série. Les tomes précédents ont posé les applications de la bibliothèque sur des machines : un serveur Linux (tome *Linux*), un conteneur (tome *Docker et Kubernetes*), un pipeline (tome *Intégration et livraison continues*). Reste ce qui les relie : le **réseau**. Pourquoi `curl` répond-il parfois `Connection refused`, parfois `Could not resolve host`, parfois une erreur de certificat ? Pourquoi le nom de la base fonctionne-t-il sur une machine et pas sur l'autre ? Ce tome répond en construisant, sur deux machines, tout ce qui se passe entre un client et un serveur : adresses et routes, ports et prises, noms, HTTP, TLS, proxy, puis les outils qui montrent les paquets.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Deux vraies machines, et un vrai réseau entre elles

On n'apprend pas les réseaux en regardant des schémas. Le livre démarre donc, avec Docker Desktop, deux machines Debian 12 complètes : `serveur` (172.30.0.10) et `client` (172.30.0.11), reliées par un réseau privé `biblio-reseaux` (172.30.0.0/24). Toutes les commandes du livre y ont été exécutées, et chaque bloc **Résultat** est leur sortie réelle. Les adresses MAC, numéros de ports éphémères et durées seront différents chez vous.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Docker Desktop, Git Bash et Java 17 sous Windows (pour construire le catalogue et les petits outils du livre), et une connexion Internet (le chapitre 0 installe les outils réseau avec `apt` dans l'image). Avoir lu le tome *Linux* aide, sans être nécessaire : chaque commande est expliquée.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Les fondations</p>
<p><span class="n">0</span>L'atelier : deux machines et leurs outils</p>
<p><span class="n">1</span>Adresses, masques et routes</p>
<p><span class="n">2</span>Ports et prises : TCP, le dialogue</p>
<p class="tp-part">Les protocoles du quotidien</p>
<p><span class="n">3</span>Les noms : DNS</p>
<p><span class="n">4</span>HTTP, la conversation du web</p>
<p><span class="n">5</span>TLS, le canal chiffré</p>
<p class="tp-part">Autour du serveur</p>
<p><span class="n">6</span>Proxy et répartition de charge</p>
<p><span class="n">7</span>Diagnostiquer : la méthode et les outils</p>
<p><span class="n">8</span>Projet de synthèse : le catalogue joignable, sûr et réparti</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : adressage, diagnostic, nginx</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

Le **catalogue** de la bibliothèque est la petite application Java 17 du tome *Linux* : un serveur web qui sert la liste des livres, sans bibliothèque. On l'a enrichie, pour ce tome, d'une route `/entetes` qui renvoie les en-têtes de la requête reçue : elle servira à voir ce que les clients, puis le proxy, ajoutent au passage. Le code est dans `code/bibliotheque-reseaux` :

| Dossier | Contenu |
|---|---|
| `Dockerfile` | l'image des deux machines Debian 12 (iproute2, dnsutils, netcat, tcpdump, nginx, dnsmasq, OpenJDK 17) |
| `catalogue/` | l'application (`Catalogue.java`) et `construire.sh`, qui en fait un JAR |
| `donnees/` | `livres.csv`, et `livres-2.csv`, une variante pour voir la répartition entre deux instances |
| `outils/` | quatre petits programmes Java 17 : calcul de sous-réseau, serveur et client d'écho, résolveur, client HTTPS |
| `chapitres/`, `sorties/` | les commandes de chaque chapitre, et leurs résultats |

</section>

# L'atelier : deux machines et leurs outils {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- savoir ce qu'est un réseau IP, une interface, une route ;
- démarrer les deux machines de l'atelier ;
- lire l'identité réseau d'une machine : adresse, passerelle, serveur de noms.
</div>

<div class="box clair" markdown="1">
En clair

Un **réseau** relie des machines qui peuvent s'envoyer des paquets. Chaque machine y a une **adresse IP**, une suite de quatre nombres (172.30.0.10). Pour sortir de son réseau, elle passe par une **passerelle** (172.30.0.1, ici le routeur de Docker). Pour joindre une machine par son **nom**, elle interroge un **serveur de noms** (DNS). Tout le reste — web, messagerie, base de données — n'est que du dialogue par paquets entre ces adresses et des **ports**.
</div>

## Pourquoi un atelier

Un réseau ne se voit pas. Pour comprendre pourquoi une requête échoue, il faut pouvoir regarder les deux bouts : la machine qui demande, celle qui répond, et ce qui circule entre elles. L'atelier du livre est donc minimal et complet : deux machines Debian 12, sans écran, sur un réseau privé dont on connaît toutes les adresses. On peut tout casser, tout observer, et recommencer en une commande.

L'image des machines :

```docker
# Une machine Debian 12 pour l'atelier réseau : outils de diagnostic, nginx, dnsmasq et un JRE 17.
# Les deux machines du livre (serveur et client) utilisent la même image ; leur rôle vient de leur nom.
FROM debian:12
ENV LANG=C.UTF-8 TZ=Europe/Paris
RUN apt-get update \
 && apt-get install -y --no-install-recommends \
        iproute2 iputils-ping dnsutils netcat-openbsd tcpdump openssl ca-certificates \
        curl nginx dnsmasq openjdk-17-jre-headless procps psmisc less sudo \
 && rm -rf /var/lib/apt/lists/* \
 && ln -sf /usr/share/zoneinfo/Europe/Paris /etc/localtime \
 && useradd --create-home --shell /bin/bash awa \
 && echo "awa ALL=(ALL) NOPASSWD:ALL" > /etc/sudoers.d/awa \
 && rm -f /etc/nginx/sites-enabled/default \
 && mkdir -p /atelier
CMD ["sleep", "infinity"]
```

`dnsutils` fournit `dig`, `netcat-openbsd` fournit `nc`, `tcpdump` regarde les paquets, `nginx` sera le serveur TLS et le proxy, `dnsmasq` le serveur de noms, et `openjdk-17-jre-headless` fait tourner le catalogue et les outils. Pas de systemd ici : chaque machine est un conteneur qui garde un shell ouvert (`sleep infinity`), et les programmes se lancent à la main — c'est justement le sujet.

## Démarrer les machines

On construit l'image, puis on crée le réseau et les deux machines :

```bash
# sous Windows, dans Git Bash (dossier bibliotheque-reseaux)
docker build --tag bibliotheque-reseaux . > /dev/null 2>&1
docker image ls bibliotheque-reseaux --format "{{.Repository}}  {{.Size}}"
```

<p class="res">Résultat</p>

```text
bibliotheque-reseaux  606MB
```

```bash
# sous Windows, dans Git Bash (dossier bibliotheque-reseaux)
docker network create --subnet 172.30.0.0/24 biblio-reseaux > /dev/null
docker run --detach --name serveur --hostname serveur --network biblio-reseaux --ip 172.30.0.10 bibliotheque-reseaux > /dev/null
docker run --detach --name client --hostname client --network biblio-reseaux --ip 172.30.0.11 bibliotheque-reseaux > /dev/null
docker ps --filter network=biblio-reseaux --format "{{.Names}}  {{.Status}}"
docker inspect --format "{{.Name}}  {{range .NetworkSettings.Networks}}{{.IPAddress}}{{end}}" serveur client
```

<p class="res">Résultat</p>

```text
client  Up 2 seconds
serveur  Up 9 seconds
/serveur  172.30.0.10
/client  172.30.0.11
```

Le réseau `biblio-reseaux` est déclaré en 172.30.0.0/24, et chaque machine reçoit son adresse fixe : 172.30.0.10 pour le serveur, 172.30.0.11 pour le client. Docker les branche sur ce réseau et leur donne aussi une **passerelle** vers l'extérieur, 172.30.0.1, utile pour installer des paquets et joindre Internet.

On construit ensuite le catalogue et les outils avec le JDK de Windows, et on les copie dans les deux machines :

```bash
# sous Windows, dans Git Bash (dossier bibliotheque-reseaux)
bash catalogue/construire.sh 1.0
bash outils/construire.sh
for machine in serveur client; do
    docker cp donnees/. $machine:/home/awa/
    docker cp catalogue/catalogue-1.0.jar $machine:/home/awa/
    docker cp outils/outils-reseau.jar $machine:/home/awa/
    docker exec $machine chown -R awa:awa /home/awa
done
docker exec -u awa serveur ls /home/awa
```

<p class="res">Résultat</p>

```text
3831 catalogue-1.0.jar
8277 outils-reseau.jar
catalogue-1.0.jar
livres-2.csv
livres.csv
outils-reseau.jar
```

`docker cp` copie un fichier de Windows vers un conteneur ; `chown` rend le tout lisible par l'utilisateur `awa`, celui sous lequel les chapitres s'exécutent.

## L'identité réseau du serveur

```bash
whoami
hostname
grep PRETTY_NAME /etc/os-release
ip -brief address show eth0
ip route
cat /etc/resolv.conf
cat /etc/hosts
ping -c 2 client
ip -V
dig -v
curl --version | head -1
openssl version
nginx -v 2>&1
tcpdump --version | head -1
java -version 2>&1 | head -1
```

<p class="res">Résultat</p>

```text
awa
serveur
PRETTY_NAME="Debian GNU/Linux 12 (bookworm)"
eth0@if72        UP             172.30.0.10/24 
default via 172.30.0.1 dev eth0 
172.30.0.0/24 dev eth0 proto kernel scope link src 172.30.0.10 
# Generated by Docker Engine.
# This file can be edited; Docker Engine will not make further changes once it
# has been modified.

nameserver 127.0.0.11
options ndots:0

# Based on host file: '/etc/resolv.conf' (internal resolver)
# ExtServers: [host(192.168.65.7)]
# Overrides: []
# Option ndots from: internal
127.0.0.1	localhost
::1	localhost ip6-localhost ip6-loopback
fe00::	ip6-localnet
ff00::	ip6-mcastprefix
ff02::1	ip6-allnodes
ff02::2	ip6-allrouters
172.30.0.10	serveur
PING client (172.30.0.11) 56(84) bytes of data.
64 bytes from client.biblio-reseaux (172.30.0.11): icmp_seq=1 ttl=64 time=1.42 ms
64 bytes from client.biblio-reseaux (172.30.0.11): icmp_seq=2 ttl=64 time=0.511 ms

--- client ping statistics ---
2 packets transmitted, 2 received, 0% packet loss, time 1000ms
rtt min/avg/max/mdev = 0.511/0.964/1.418/0.453 ms
ip utility, iproute2-6.1.0, libbpf 1.1.2
DiG 9.18.49-1~deb12u3-Debian
curl 7.88.1 (x86_64-pc-linux-gnu) libcurl/7.88.1 OpenSSL/3.0.22 zlib/1.2.13 brotli/1.0.9 zstd/1.5.4 libidn2/2.3.3 libpsl/0.21.2 (+libidn2/2.3.3) libssh2/1.10.0 nghttp2/1.52.0 librtmp/2.3 OpenLDAP/2.5.13
OpenSSL 3.0.22 25 Aug 2026 (Library: OpenSSL 3.0.22 25 Aug 2026)
nginx version: nginx/1.22.1
tcpdump version 4.99.3
openjdk version "17.0.21.1" 2026-11-17
```

Trois fichiers et une commande disent tout :

- `ip addr` : l'interface `eth0` porte `172.30.0.10/24` ; le `/24` est le **masque**, c'est-à-dire l'étendue du réseau local (chapitre 1) ;
- `ip route` : `default via 172.30.0.1` est la **route par défaut** : tout ce qui n'est pas dans 172.30.0.0/24 part par la passerelle ;
- `/etc/resolv.conf` : `nameserver 127.0.0.11` est le serveur de noms **intégré à Docker**, qui connaît les noms des conteneurs du réseau ;
- `/etc/hosts` : Docker y inscrit `172.30.0.10 serveur`, le nom de la machine elle-même.

`ping client` montre le nom résolu (`client.biblio-reseaux`) : Docker a donné aux machines un nom pleinement qualifié dans le domaine du réseau. Le reste de la sortie liste les versions des outils du livre : `ip`, `dig`, `curl`, `openssl`, `nginx`, `tcpdump`, `java`. C'est notre boîte à outils pour tout le tome.

## L'identité réseau du client

```bash
# sur la machine client
whoami
hostname
ip -brief address show eth0
ip route
cat /etc/resolv.conf
ping -c 2 serveur
getent hosts serveur
ip neigh show
```

<p class="res">Résultat</p>

```text
awa
client
eth0@if73        UP             172.30.0.11/24 
default via 172.30.0.1 dev eth0 
172.30.0.0/24 dev eth0 proto kernel scope link src 172.30.0.11 
# Generated by Docker Engine.
# This file can be edited; Docker Engine will not make further changes once it
# has been modified.

nameserver 127.0.0.11
options ndots:0

# Based on host file: '/etc/resolv.conf' (internal resolver)
# ExtServers: [host(192.168.65.7)]
# Overrides: []
# Option ndots from: internal
PING serveur (172.30.0.10) 56(84) bytes of data.
64 bytes from serveur.biblio-reseaux (172.30.0.10): icmp_seq=1 ttl=64 time=0.476 ms
64 bytes from serveur.biblio-reseaux (172.30.0.10): icmp_seq=2 ttl=64 time=0.086 ms

--- serveur ping statistics ---
2 packets transmitted, 2 received, 0% packet loss, time 1000ms
rtt min/avg/max/mdev = 0.086/0.281/0.476/0.195 ms
172.30.0.10     serveur
172.30.0.10 dev eth0 lladdr be:75:8c:5b:7d:6f REACHABLE
```

Même structure, adresse différente. Le client joint le serveur par son nom (`ping serveur`, `getent hosts serveur`), et `ip neigh` montre sa **table des voisins** : l'adresse MAC du serveur, apprise en interrogeant le réseau local (chapitre 1). Le nom est traduit, l'adresse est joignable, le dialogue peut commencer.

<div class="box piege" markdown="1">
Piège : `127.0.0.1` et `0.0.0.0` ne sont pas des adresses comme les autres

`127.0.0.1` (ou `localhost`) désigne **la machine elle-même** : un serveur qui écoute là n'est joignable que depuis sa machine. `0.0.0.0` (ou `*`) signifie « toutes mes interfaces » : un programme qui écoute sur `*:8080` accepte les connexions des autres machines, et souvent aussi celles de la machine elle-même. Un `curl 127.0.0.1:8080` qui marche ne prouve donc **pas** que le service est joignable depuis le client ; il faut essayer depuis l'autre machine.
</div>

<div class="box tp" markdown="1">
TP guidé 0 — La fiche d'identité

1. Sur le serveur, affichez `hostname`, `ip -brief address`, `ip route` et `cat /etc/resolv.conf`.
2. Depuis le client, joignez le serveur par son adresse (172.30.0.10), puis par son nom (`serveur`).
3. Depuis le client, lancez `getent hosts serveur` puis `ip neigh` : retrouvez l'adresse MAC du serveur.
4. Arrêtez le serveur (`docker stop serveur` depuis Git Bash), puis `ping serveur` depuis le client. Que dit le message d'erreur ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle est l'adresse IP du client ? Quel fichier la donne ?
2. ★ Que signifie `default via 172.30.0.1` ?
3. ★★ Le nom `serveur` est-il dans `/etc/hosts` du client ? Qui le traduit alors ?
4. ★★★ Après `docker stop serveur`, pourquoi `ping serveur` dit-il « Name or service not known » plutôt que « Destination Host Unreachable » ?
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★★ — L'inventaire de l'atelier

Depuis Git Bash, écrivez un script qui affiche, pour chaque machine, son nom, son adresse, sa passerelle et son serveur DNS (`docker exec ... sh -c '...'`). Le script doit fonctionner même si une des deux machines est arrêtée (message clair dans ce cas).
</div>

<div class="box retenir" markdown="1">
À retenir

- Une machine a une **adresse IP** avec un masque, une **passerelle** et un **serveur de noms**.
- `ip addr`, `ip route`, `ip neigh`, `cat /etc/resolv.conf`, `/etc/hosts`.
- `127.0.0.1` = soi-même ; `0.0.0.0` = toutes les interfaces ; un test local ne prouve rien pour les autres machines.
- Deux machines de l'atelier : `serveur` 172.30.0.10, `client` 172.30.0.11, réseau 172.30.0.0/24.
</div>

# Adresses, masques et routes {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire une adresse IPv4 et un masque (`/24`, `/26`) ;
- calculer l'adresse de réseau, la diffusion et le nombre d'hôtes ;
- comprendre une route, une passerelle et la table des voisins.
</div>

<div class="box clair" markdown="1">
En clair

Une adresse IPv4 est un nombre de **32 bits**, écrit en quatre octets (172.30.0.10). Le **masque** dit quels bits identifient le réseau et lesquels identifient la machine : en `/24`, les 24 premiers bits sont le réseau (172.30.0), les 8 derniers l'hôte (10). Deux machines ne se parlent directement que si elles sont dans le **même réseau** ; sinon, elles passent par une **passerelle**. La **route** est la règle qui choisit par où sortir chaque paquet ; la **table des voisins** garde l'adresse matérielle (MAC) de la machine suivante sur le réseau local.
</div>

## Lire une interface

```bash
# sur la machine client
ip -brief address show eth0
ip -4 address show eth0
ip route
ip route get 172.30.0.10
```

<p class="res">Résultat</p>

```text
eth0@if73        UP             172.30.0.11/24 
2: eth0@if73: <BROADCAST,MULTICAST,UP,LOWER_UP> mtu 1500 qdisc noqueue state UP group default  link-netnsid 0
    inet 172.30.0.11/24 brd 172.30.0.255 scope global eth0
       valid_lft forever preferred_lft forever
default via 172.30.0.1 dev eth0 
172.30.0.0/24 dev eth0 proto kernel scope link src 172.30.0.11 
172.30.0.10 dev eth0 src 172.30.0.11 uid 1000 
    cache
```

La ligne `inet 172.30.0.11/24` dit : adresse 172.30.0.11, masque 24 bits, donc réseau 172.30.0.0, diffusion 172.30.0.255, et 254 adresses utilisables (1 à 254). L'adresse `.0` désigne le réseau, `.255` la diffusion : aucune machine ne peut les prendre. `brd 172.30.0.255` le confirme.

`ip route` liste deux routes : le réseau local (`172.30.0.0/24 dev eth0`, joignable directement) et la route par défaut (`default via 172.30.0.1`). `ip route get 172.30.0.10` demande à la machine **par où** elle enverrait un paquet vers cette adresse : par `eth0`, depuis `172.30.0.11`. C'est la commande qui tranche les discussions : elle montre la décision, pas la théorie.

## Le voisin

Pour envoyer un paquet à 172.30.0.10 sur le même réseau, la machine a besoin de l'adresse **MAC** de la carte du serveur : elle la demande par le protocole **ARP** au premier échange, et la garde.

```bash
# sur la machine client
ping -c 2 172.30.0.10
ip neigh show 172.30.0.10
ping -c 2 serveur
ip neigh show 172.30.0.10
```

<p class="res">Résultat</p>

```text
PING 172.30.0.10 (172.30.0.10) 56(84) bytes of data.
64 bytes from 172.30.0.10: icmp_seq=1 ttl=64 time=0.712 ms
64 bytes from 172.30.0.10: icmp_seq=2 ttl=64 time=0.121 ms

--- 172.30.0.10 ping statistics ---
2 packets transmitted, 2 received, 0% packet loss, time 1001ms
rtt min/avg/max/mdev = 0.121/0.416/0.712/0.295 ms
172.30.0.10 dev eth0 lladdr be:75:8c:5b:7d:6f REACHABLE 
PING serveur (172.30.0.10) 56(84) bytes of data.
64 bytes from serveur.biblio-reseaux (172.30.0.10): icmp_seq=1 ttl=64 time=1.41 ms
64 bytes from serveur.biblio-reseaux (172.30.0.10): icmp_seq=2 ttl=64 time=0.087 ms

--- serveur ping statistics ---
2 packets transmitted, 2 received, 0% packet loss, time 1008ms
rtt min/avg/max/mdev = 0.087/0.747/1.408/0.660 ms
172.30.0.10 dev eth0 lladdr be:75:8c:5b:7d:6f REACHABLE
```

La sortie de `ip neigh` est la même après un `ping` par adresse et par nom : `172.30.0.10 dev eth0 lladdr d2:... REACHABLE`. L'état `REACHABLE` signifie que le voisin a répondu récemment. Le nom n'intervient qu'avant : une fois l'adresse connue, tout le reste est identique. On voit aussi le nom qualifié `serveur.biblio-reseaux` : Docker fournit le nom court comme un alias.

## Calculer un sous-réseau

Le découpage en sous-réseaux (le **subnetting**) est un calcul de bits. Pour le rendre sûr, le livre l'écrit en Java. Le cœur de l'outil :

```java
record Bloc(long adresse, int prefixe) {

    long masque() {
        return prefixe == 0 ? 0 : (0xFFFFFFFFL << (32 - prefixe)) & 0xFFFFFFFFL;
    }

    long reseau() {
        return adresse & masque();
    }

    long diffusion() {
        return reseau() | (~masque() & 0xFFFFFFFFL);
    }

    long hotes() {
        return prefixe >= 31 ? 0 : (1L << (32 - prefixe)) - 2;
    }

    boolean contient(long ip) {
        return (ip & masque()) == reseau();
    }
}
```

Le masque d'un préfixe `/n` s'obtient en mettant les `n` bits de poids fort à 1. Le réseau est l'adresse **ET** le masque ; la diffusion, le réseau **OU** le complément du masque ; les hôtes valent `2^(32-n) - 2` (on retire l'adresse de réseau et celle de diffusion). L'outil vérifie ses propres résultats avant d'afficher :

```bash
java -cp outils-reseau.jar SousReseau
```

<p class="res">Résultat</p>

```text
192.168.1.130/26 -> réseau 192.168.1.128, diffusion 192.168.1.191, 62 hôtes
10.20.0.0/8 -> réseau 10.0.0.0, diffusion 10.255.255.255, 16777214 hôtes
172.30.0.0/24 -> réseau 172.30.0.0, diffusion 172.30.0.255, 254 hôtes
172.30.0.10 appartient à 172.30.0.0/24 : vrai
172.30.1.10 appartient à 172.30.0.0/24 : faux
tous les contrôles passent
```

Trois exemples suffisent à fixer les idées : un `/26` découpe un réseau en quatre, avec 62 hôtes par morceau ; un `/8` est immense (16 millions d'hôtes) ; le `/24` de l'atelier en compte 254. La dernière ligne, « tous les contrôles passent », est une **assertion** : si le calcul était faux, le programme s'arrêterait sur une exception au lieu d'afficher un résultat trompeur.

<div class="box piege" markdown="1">
Piège : `/24` ne veut pas dire 24 machines

Le nombre après la barre oblique est un nombre de **bits de réseau**, pas d'hôtes. `/24` = 24 bits de réseau, 8 bits d'hôtes, 254 machines ; `/26` = 26 bits de réseau, 6 bits d'hôtes, 62 machines. Plus le préfixe est grand, plus le réseau est petit. Et `192.168.1.130/26` n'est pas un réseau : c'est une **adresse** dans le réseau `192.168.1.128/26` (128 à 191).
</div>

<div class="box tp" markdown="1">
TP guidé 1 — Le découpage à la main

1. Sans outil, calculez le réseau, la diffusion et le nombre d'hôtes de `10.0.5.200/27`.
2. Vérifiez avec l'outil Java (ajoutez le cas dans `SousReseau.java`, ou calculez en shell avec `ipcalc` si vous l'installez).
3. Depuis le client, prouvez avec `ip route get` que `172.30.0.10` sort par `eth0` et que `127.0.0.1` sort par `lo`.
4. Videz la table des voisins (`sudo ip neigh flush all`), puis `ping` le serveur et regardez `ip neigh` se remplir.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Combien d'hôtes utilisables dans un `/26` ? Et dans un `/20` ?
2. ★ `172.30.0.10/24` et `172.30.1.10/24` sont-ils dans le même réseau ?
3. ★★ Pourquoi l'adresse de diffusion ne peut-elle pas être attribuée à une machine ?
4. ★★★ Le client n'a pas de route vers 172.30.0.0/24 (on l'a supprimée), mais garde la route par défaut. Que se passe-t-il pour un ping vers 172.30.0.10 ? Et si la passerelle elle-même est injoignable ?
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — Le plan d'adressage

La bibliothèque ouvre trois agences, chacune avec au plus 50 machines, dans le réseau 192.168.10.0/24. Proposez un découpage en trois sous-réseaux (préfixe, adresses de réseau et de diffusion, plage utilisable), puis vérifiez chaque proposition avec l'outil du chapitre.
</div>

<div class="box retenir" markdown="1">
À retenir

- Adresse IPv4 = 32 bits ; `/n` = `n` bits de réseau ; réseau = adresse ET masque ; diffusion = réseau OU complément.
- Hôtes utiles = `2^(32-n) - 2`.
- Même réseau = dialogue direct (ARP, adresse MAC) ; sinon, passerelle et route par défaut.
- `ip addr`, `ip route`, `ip route get`, `ip neigh`.
</div>

# Ports et prises : TCP, le dialogue {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer adresse et port, écoute et connexion ;
- suivre une connexion TCP de l'ouverture à la fermeture ;
- reconnaître une connexion refusée.
</div>

<div class="box clair" markdown="1">
En clair

Une adresse IP mène à une **machine** ; un **port** (0 à 65535) mène à un **programme** sur cette machine. Un serveur **écoute** sur un port : il attend des connexions. Un client **ouvre** une connexion vers `adresse:port`. En **TCP**, la connexion est un dialogue fiable : les deux côtés se saluent (ouverture), échangent des octets dans l'ordre, puis se disent au revoir (fermeture). En **UDP**, pas de connexion ni de garantie : des datagrammes, comme des cartes postales. Le web, SSH, les bases de données utilisent TCP.
</div>

## Un serveur qui écoute

Le plus petit serveur possible : il ouvre une **prise** (socket) sur un port, accepte une connexion, lit une ligne, répond, ferme.

```java
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Un serveur TCP qui renvoie chaque ligne reçue, précédée de « reçu : » et suivie de « au revoir ».
 * Il sert au chapitre 2 à voir une prise (socket) à l'écoute, une connexion, un échange, une fermeture.
 *
 *   java -cp outils-reseau.jar ServeurEcho 9000
 */
public class ServeurEcho {

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(args[0]);
        try (ServerSocket ecoute = new ServerSocket(port)) {
            System.out.println("écoute sur le port " + port + " (adresse locale " + ecoute.getLocalPort() + ")");
            while (true) {
                try (Socket connexion = ecoute.accept()) {
                    System.out.println("connexion de " + connexion.getInetAddress().getHostAddress());
                    BufferedReader entree = new BufferedReader(
                            new InputStreamReader(connexion.getInputStream(), StandardCharsets.UTF_8));
                    PrintWriter sortie = new PrintWriter(connexion.getOutputStream(), true, StandardCharsets.UTF_8);
                    String ligne = entree.readLine();
                    System.out.println("reçu : " + ligne);
                    sortie.println("reçu : " + ligne);
                    sortie.println("au revoir");
                    System.out.println("réponse envoyée, connexion fermée");
                }
            }
        }
    }
}
```

On le lance en arrière-plan, et on regarde le port :

```bash
nohup java -cp outils-reseau.jar ServeurEcho 9000 > /tmp/echo.log 2>&1 &
ss -lntp | grep 9000
cat /tmp/echo.log
```

<p class="res">Résultat</p>

```text
LISTEN 0      50                 *:9000             *:*    users:(("java",pid=94,fd=5))
```

`ss -lntp` liste les prises **en écoute** (`-l`), TCP (`-t`), sans traduire les numéros (`-n`), avec le processus (`-p`). La ligne `*:9000` dit que le serveur accepte les connexions sur toutes ses interfaces, port 9000. Le journal confirme : « écoute sur le port 9000 ».

## Un client qui se connecte

```bash
# sur la machine client
java -cp outils-reseau.jar ClientEcho 172.30.0.10 9000 bonjour
java -cp outils-reseau.jar ClientEcho serveur 9000 "un livre, deux lecteurs"
nc -zv 172.30.0.10 9000
ss -tan | grep 9000 | head -4 || true
```

<p class="res">Résultat</p>

```text
connecté à /172.30.0.10:9000 depuis 172.30.0.11
envoyé : bonjour
reçu : reçu : bonjour
reçu : au revoir
connexion fermée par le serveur
connecté à serveur/172.30.0.10:9000 depuis 172.30.0.11
envoyé : un livre, deux lecteurs
reçu : reçu : un livre, deux lecteurs
reçu : au revoir
connexion fermée par le serveur
Connection to 172.30.0.10 9000 port [tcp/*] succeeded!
```

Le client Java se connecte deux fois : par l'adresse, puis par le nom. À chaque fois, le serveur journalise « connexion de 172.30.0.11 », lit la ligne, répond deux lignes, ferme. Côté client, `nc -zv` teste le port sans rien envoyer : `succeeded` signifie que la prise est ouverte et accepte la connexion.

La dernière commande, `ss -tan`, montre l'état des connexions : les deux connexions du client sont passées par `TIME-WAIT`. C'est la fin normale d'un TCP : celui qui ferme le premier garde l'état quelques dizaines de secondes, pour être sûr que l'autre a bien reçu la fermeture et qu'aucun vieux paquet ne se mêlera à une future connexion sur le même couple de ports.

## Quand personne n'écoute

```bash
# sur la machine client
nc -zv 172.30.0.10 9999
```

<p class="res">Résultat</p>

```text
nc: connect to 172.30.0.10 port 9999 (tcp) failed: Connection refused
```

`Connection refused` n'est pas un silence : la machine a **répondu**, et sa réponse est « rien n'écoute sur ce port ». Le paquet est arrivé, le système a cherché un programme en écoute sur 9999, n'en a pas trouvé, et a renvoyé un refus. C'est très différent d'un pare-feu qui **jette** le paquet sans répondre : le client attend alors jusqu'au délai d'expiration. Retenez la distinction, elle revient au chapitre 7.

<div class="box piege" markdown="1">
Piège : un port occupé, et le programme meurt au démarrage

Deux programmes ne peuvent pas écouter sur le même port de la même interface. Le second échoue immédiatement (`Address already in use`). C'est fréquent en développement : un ancien processus tourne encore. `ss -lntp` montre qui tient le port, `pgrep -a java` le retrouve, `kill` l'arrête. Dans l'atelier, on fera exactement cela au chapitre 6.
</div>

<div class="box tp" markdown="1">
TP guidé 2 — Le dialogue à la main

1. Depuis le client, envoyez une ligne au serveur d'écho avec `printf 'bonjour\n' | nc -N 172.30.0.10 9000`.
2. Regardez le journal du serveur (`cat /tmp/echo.log`) : la ligne reçue y apparaît.
3. Lancez un deuxième serveur d'écho sur 9001, puis connectez-vous aux deux ports avec `nc -zv`.
4. Depuis le client, lancez `ss -tan | grep 9000` juste après une connexion : retrouvez `TIME-WAIT` et expliquez-le.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle est la différence entre une adresse et un port ?
2. ★ Que signifie `LISTEN` dans `ss` ? Et `TIME-WAIT` ?
3. ★★ Pourquoi `nc -zv` suffit-il pour savoir qu'un service est là, sans rien lui envoyer ?
4. ★★★ Un pare-feu jette les paquets vers le port 9000. Que voit le client, et en combien de temps ? Comment le distinguer d'un serveur arrêté ?
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — Le protocole du catalogue

Imaginez un protocole texte sur le port 9100 : le client envoie `LIVRE 978-2-...`, le serveur répond `OK titre` ou `INCONNU`. Écrivez le serveur (en réutilisant `ServeurEcho`) et un client `nc`, puis testez trois cas : livre connu, inconnu, ligne mal formée.
</div>

<div class="box retenir" markdown="1">
À retenir

- Adresse = machine, port = programme ; un serveur **écoute**, un client **se connecte**.
- TCP : ouverture, échange ordonné et fiable, fermeture (`TIME-WAIT`).
- `ss -lntp` (écoute), `ss -tan` (connexions), `nc -zv` (test de port).
- `Connection refused` = réponse explicite ; un paquet jeté = attente puis expiration.
</div>

# Les noms : DNS {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre à quoi sert un serveur de noms, et comment une machine le choisit ;
- installer un petit DNS pour la bibliothèque, avec un nom et un alias ;
- lire une réponse DNS, son TTL et ses erreurs.
</div>

<div class="box clair" markdown="1">
En clair

Les machines se joignent par adresse, les humains par **nom** (`catalogue.bibliotheque.test`). Le **DNS** traduit les uns en les autres : la machine envoie une **question** (« adresse de ce nom ? ») à un **serveur de noms**, qui répond une ou plusieurs **adresses** avec une **durée de vie** (TTL) pendant laquelle la réponse peut être gardée en cache. Le serveur à interroger est dans `/etc/resolv.conf` ; `/etc/hosts` est une petite table locale, consultée avant lui.
</div>

## Le DNS de l'atelier

Plutôt que de dépendre d'Internet, on installe **dnsmasq** sur le serveur et on lui confie la zone `bibliotheque.test` :

```bash
sudo tee /etc/dnsmasq-bibliotheque.conf > /dev/null <<'EOF'
# Le DNS de l'atelier : le nom de la bibliothèque, et tout le reste confié au DNS de Docker.
port=53
no-resolv
server=127.0.0.11
host-record=catalogue.bibliotheque.test,172.30.0.10
cname=www.bibliotheque.test,catalogue.bibliotheque.test
EOF
sudo dnsmasq --conf-file=/etc/dnsmasq-bibliotheque.conf
dig @127.0.0.1 catalogue.bibliotheque.test A +short
dig @127.0.0.1 www.bibliotheque.test A +short
dig @127.0.0.1 inconnu.bibliotheque.test A +noall +comments
```

<p class="res">Résultat</p>

```text
172.30.0.10
catalogue.bibliotheque.test.
172.30.0.10
;; Got answer:
;; ->>HEADER<<- opcode: QUERY, status: SERVFAIL, id: 26991
;; flags: qr rd ra; QUERY: 1, ANSWER: 0, AUTHORITY: 0, ADDITIONAL: 0
```

Quatre réglages : `port=53`, le port du DNS ; `no-resolv`, ne pas lire `/etc/resolv.conf` pour savoir à qui demander ; `server=127.0.0.11`, confier au DNS de Docker tout ce qui n'est pas dans notre zone ; `host-record`, le nom du catalogue et son adresse ; `cname`, l'alias `www`. Les deux `dig` montrent la réponse : l'alias renvoie d'abord un **CNAME** vers le nom canonique, puis son adresse. Le troisième montre une erreur : `inconnu.bibliotheque.test` n'existe pas ; dnsmasq répond `SERVFAIL` (il a interrogé le DNS de Docker, qui refuse de répondre pour ce domaine, et traduit ce refus en échec).

## Le client change de serveur de noms

Le client interroge encore le DNS de Docker. On lui donne dnsmasq, après avoir gardé une copie du fichier :

```bash
# sur la machine client
dig @172.30.0.10 catalogue.bibliotheque.test A +short
sudo cp /etc/resolv.conf /etc/resolv.conf.docker
sudo sh -c 'printf "nameserver 172.30.0.10\noptions edns0\n" > /etc/resolv.conf'
cat /etc/resolv.conf
getent hosts catalogue.bibliotheque.test
getent hosts serveur
java -cp outils-reseau.jar Resolveur catalogue.bibliotheque.test www.bibliotheque.test
```

<p class="res">Résultat</p>

```text
172.30.0.10
nameserver 172.30.0.10
options edns0
172.30.0.10     catalogue.bibliotheque.test
172.30.0.10     serveur
catalogue.bibliotheque.test -> 1 adresse(s), nom canonique catalogue.bibliotheque.test
  172.30.0.10
www.bibliotheque.test -> 1 adresse(s), nom canonique catalogue.bibliotheque.test
  172.30.0.10
```

`dig @172.30.0.10` interroge directement notre serveur. Puis le client réécrit `/etc/resolv.conf` : désormais, **toutes** ses résolutions passent par dnsmasq. `getent hosts catalogue...` le confirme, et `getent hosts serveur` montre que dnsmasq **transmet** au DNS de Docker les noms qu'il ne connaît pas : le nom de conteneur continue de fonctionner. Le petit programme `Resolveur` fait la même chose en Java et affiche le nom canonique : pour `www`, c'est le nom cible du CNAME.

<div class="box piege" markdown="1">
Piège : le cache et le TTL

Chaque réponse DNS porte un **TTL** : le temps, en secondes, pendant lequel le demandeur peut la garder. Un TTL de 3600 signifie qu'une machine peut continuer à joindre l'ancienne adresse pendant une heure après un changement. C'est pourquoi on baisse le TTL **avant** de déménager un service, jamais après. dnsmasq, pour un nom local, répond avec un TTL de 0 : pas de cache, la réponse est toujours fraîche.
</div>

## Lire une réponse, et le TTL

```bash
# sur la machine client
dig catalogue.bibliotheque.test A
dig @127.0.0.11 serveur A +short
```

<p class="res">Résultat</p>

```text
; <<>> DiG 9.18.49-1~deb12u3-Debian <<>> catalogue.bibliotheque.test A
;; global options: +cmd
;; Got answer:
;; ->>HEADER<<- opcode: QUERY, status: NOERROR, id: 65210
;; flags: qr aa rd ra; QUERY: 1, ANSWER: 1, AUTHORITY: 0, ADDITIONAL: 1

;; OPT PSEUDOSECTION:
; EDNS: version: 0, flags:; udp: 1232
;; QUESTION SECTION:
;catalogue.bibliotheque.test.	IN	A

;; ANSWER SECTION:
catalogue.bibliotheque.test. 0	IN	A	172.30.0.10

;; Query time: 0 msec
;; SERVER: 172.30.0.10#53(172.30.0.10) (UDP)
;; WHEN: Mon Dec 07 23:00:49 CET 2026
;; MSG SIZE  rcvd: 72

172.30.0.10
```

Le TTL est la première colonne des réponses (`0` ici). Le `dig @127.0.0.11 serveur` montre le DNS de Docker répondant pour un nom de conteneur : c'est lui qui fournit `172.30.0.10`. Deux serveurs, deux rôles : dnsmasq pour la zone de la bibliothèque, Docker pour les noms des machines de l'atelier.

<div class="box tp" markdown="1">
TP guidé 3 — Ajouter un nom

1. Ajoutez à la configuration dnsmasq un nom `livres.bibliotheque.test` pour 172.30.0.10, redémarrez dnsmasq, et vérifiez avec `dig`.
2. Ajoutez un alias `catalogue2` (CNAME) vers `catalogue.bibliotheque.test` ; vérifiez la chaîne CNAME puis A.
3. Demandez un nom inexistant avec `dig` : repérez `NXDOMAIN` et le temps de réponse.
4. Remettez `/etc/resolv.conf` du client sur le DNS de Docker (`cp /etc/resolv.conf.docker /etc/resolv.conf`) puis remettez-le sur dnsmasq : que change chaque configuration ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Où une machine lit-elle l'adresse de son serveur de noms ?
2. ★ Que fait `getent hosts` de plus que `ping` ?
3. ★★ Pourquoi `www.bibliotheque.test` répond-il par un CNAME puis une adresse, et non directement une adresse ?
4. ★★★ Vous déménagez le catalogue de 172.30.0.10 à 172.30.0.12. Quelles précautions, dans quel ordre, pour éviter une coupure ?
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★ — Le DNS des agences

Trois agences doivent joindre la bibliothèque sous trois noms (`paris.bibliotheque.test`, `lyon...`, `lille...`), tous alias du même serveur. Écrivez la configuration dnsmasq, vérifiez chaque nom avec `dig` et `getent`, puis expliquez quel nom apparaît comme canonique.
</div>

<div class="box retenir" markdown="1">
À retenir

- DNS : question → réponse(s) avec TTL ; `/etc/hosts` avant `/etc/resolv.conf`.
- dnsmasq : `host-record` pour un nom, `cname` pour un alias, `server=` pour déléguer le reste.
- `dig nom`, `dig @serveur nom`, `getent hosts` ; `SERVFAIL` quand le nom ne se résout pas (un serveur de zone répondrait `NXDOMAIN`).
- Baisser le TTL **avant** de changer une adresse.
</div>

# HTTP, la conversation du web {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire une requête et une réponse HTTP ;
- reconnaître les codes de statut et les en-têtes utiles ;
- comprendre le keep-alive, et voir les en-têtes qu'un client envoie.
</div>

<div class="box clair" markdown="1">
En clair

**HTTP** est un protocole **texte** : le client envoie une **requête** (`GET /livres HTTP/1.1`, des en-têtes, parfois un corps), le serveur répond un **statut** (`200 OK`, `404 Not Found`), des **en-têtes** et un **corps**. En HTTP/1.1, la connexion TCP peut rester ouverte pour plusieurs requêtes (**keep-alive**) ; en HTTP/2, plusieurs requêtes voyagent en parallèle sur une seule connexion. HTTP ne dit rien du chiffrement : c'est TLS (chapitre 5) qui s'en charge, dessous.
</div>

## Le serveur du catalogue

```bash
nohup java -jar catalogue-1.0.jar > /tmp/catalogue-a.log 2>&1 &
ss -lntp | grep 8080
curl -sS http://127.0.0.1:8080/sante
cat /tmp/catalogue-a.log
```

<p class="res">Résultat</p>

```text
LISTEN 0      50                 *:8080             *:*    users:(("java",pid=157,fd=5))
ok, version 1.0
2026-12-07 23:00:53 catalogue 1.0 démarré sur le port 8080, données : /home/awa/livres.csv, processus 157
```

Le catalogue écoute sur 8080 et journalise chaque requête. On le joint d'abord en local (`127.0.0.1`), puis depuis le client, par le nom que le chapitre 3 a installé.

## Une requête, une réponse

```bash
# sur la machine client
curl -sS http://catalogue.bibliotheque.test:8080/sante
curl -sS -D - -o /dev/null http://catalogue.bibliotheque.test:8080/livres
curl -sS http://catalogue.bibliotheque.test:8080/livres | head -3
curl -sS -o /dev/null -w "%{http_code}\n" http://catalogue.bibliotheque.test:8080/inconnu
```

<p class="res">Résultat</p>

```text
ok, version 1.0
HTTP/1.1 200 OK
Date: Mon, 07 Dec 2026 22:00:59 GMT
Content-type: text/plain; charset=utf-8
Content-length: 374

isbn;titre;auteur;annee;exemplaires
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
9782253096337;Les Misérables;Victor Hugo;1862;1
404
```

`curl -sS` affiche le corps silencieusement ; `-D -` affiche les **en-têtes de réponse** (`HTTP/1.1 200 OK`, `Content-type: text/plain; charset=utf-8`, la longueur, la date). Le corps de `/livres` est le fichier CSV, ligne à ligne. La dernière commande demande une route inconnue : le serveur répond **404**, et `-w "%{http_code}"` affiche le code seul. Un 404 est une réponse HTTP parfaitement réussie au niveau réseau : la connexion s'est ouverte, le serveur a répondu. L'erreur est dans le statut, pas dans le transport.

## Une connexion pour plusieurs requêtes

```bash
# sur la machine client
curl -sv -o /dev/null http://catalogue.bibliotheque.test:8080/sante http://catalogue.bibliotheque.test:8080/livres 2>&1 | grep -E "Connected|Re-using|GET|HTTP/"
```

<p class="res">Résultat</p>

```text
* Connected to catalogue.bibliotheque.test (172.30.0.10) port 8080 (#0)
> GET /sante HTTP/1.1
< HTTP/1.1 200 OK
* Re-using existing connection #0 with host catalogue.bibliotheque.test
> GET /livres HTTP/1.1
< HTTP/1.1 200 OK
```

`curl -v` raconte la connexion : `Connected to catalogue...` une seule fois, puis deux `GET`, et entre les deux `Re-using existing connection`. La connexion TCP a été ouverte une fois et réutilisée : c'est le **keep-alive** d'HTTP/1.1. Sans lui, chaque requête paierait une ouverture TCP (et, en HTTPS, une négociation TLS).

## Les en-têtes vus par le serveur

```bash
# sur la machine client
curl -sS -H "X-Client: atelier" http://catalogue.bibliotheque.test:8080/entetes
```

<p class="res">Résultat</p>

```text
Accept: */*
Host: catalogue.bibliotheque.test:8080
User-agent: curl/7.88.1
X-client: atelier
```

La route `/entetes` renvoie les en-têtes reçus, un par ligne. On y trouve ceux du client (`Host`, `User-agent`, `Accept`), et celui que `curl -H` a ajouté : `X-client: atelier` (le serveur Java met les noms d'en-têtes en minuscules). Les en-têtes `X-...` sont libres : c'est ainsi qu'on transporte un identifiant de corrélation, une version d'API ou, au chapitre 6, l'adresse d'origine derrière un proxy.

<div class="box piege" markdown="1">
Piège : un code 404 n'est pas une panne réseau

`curl` sans `-f` considère un 404 comme un succès (code de sortie 0) : la requête HTTP a abouti. Pour qu'un script échoue sur un statut d'erreur, utilisez `curl -f` (ou testez `-w "%{http_code}"`). À l'inverse, `Connection refused` ou `Could not resolve host` sont des échecs **avant** HTTP : il n'y a pas eu de réponse HTTP du tout. Savoir dans quelle couche on se trouve est la moitié du diagnostic.
</div>

<div class="box tp" markdown="1">
TP guidé 4 — Explorer l'API

1. Demandez `/sante`, `/livres`, `/entetes`, puis `/inconnu` ; notez statut et corps de chacun.
2. Ajoutez deux en-têtes avec `curl -H`, et retrouvez-les dans `/entetes`.
3. Envoyez une requête `POST /livres` avec `curl -X POST -d 'x'` : que répond le serveur ? Le serveur web du catalogue ne vérifie pas la méthode — est-ce un problème ?
4. Depuis le client, mesurez le temps de deux requêtes successives avec et sans keep-alive (`curl -v` ou `--no-keepalive`).
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle est la différence entre un statut 404 et une erreur « Connection refused » ?
2. ★ Citez trois en-têtes de requête et trois en-têtes de réponse.
3. ★★ Pourquoi le keep-alive économise-t-il du temps, surtout en HTTPS ?
4. ★★★ Un proxy ajoute `X-Forwarded-For`. Pourquoi le serveur ne peut-il pas se fier à un en-tête `X-Forwarded-For` envoyé directement par un client ?
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Le client HTTP en Java

Écrivez un client Java 17 qui envoie `GET /livres`, lit le statut, les en-têtes et les cinq premières lignes du corps, avec `HttpClient`. Comparez avec `curl -v` : mêmes informations, autre outil.
</div>

<div class="box retenir" markdown="1">
À retenir

- HTTP : requête (méthode, chemin, en-têtes, corps) → réponse (statut, en-têtes, corps).
- 2xx succès, 3xx redirection, 4xx erreur du client, 5xx erreur du serveur.
- Keep-alive : une connexion TCP pour plusieurs requêtes (`Re-using existing connection`).
- Un 404 est une réponse ; `Connection refused` n'en est pas une.
</div>

# TLS, le canal chiffré {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre un certificat, une autorité de certification et une chaîne de confiance ;
- mettre le catalogue derrière HTTPS avec nginx ;
- vérifier un certificat depuis le client : `openssl`, `curl`, Java.
</div>

<div class="box clair" markdown="1">
En clair

**TLS** chiffre une connexion TCP et prouve l'identité du serveur. Le serveur présente un **certificat** : un document signé qui lie un **nom** (`catalogue.bibliotheque.test`) à une **clé publique**. Le client vérifie deux choses : la signature remonte à une **autorité de certification** (CA) de confiance, et le nom demandé figure dans le certificat (champ **SAN**, *Subject Alternative Name*). Ensuite seulement, les deux côtés dérivent des clés de session et échangent des octets chiffrés. HTTPS = HTTP dans TLS.
</div>

## Fabriquer une autorité et un certificat

Pour l'atelier, on joue le rôle de l'autorité : une CA locale signe le certificat du serveur.

```bash
sudo mkdir -p /etc/nginx/tls
cd /etc/nginx/tls
sudo openssl req -x509 -newkey rsa:2048 -nodes -days 30 \
    -keyout ca.key -out ca.crt -subj "/CN=CA de la bibliotheque" \
    -addext "basicConstraints=critical,CA:TRUE" \
    -addext "keyUsage=critical,keyCertSign,cRLSign" 2>/dev/null
sudo openssl req -newkey rsa:2048 -nodes \
    -keyout serveur.key -out serveur.csr -subj "/CN=catalogue.bibliotheque.test" 2>/dev/null
printf 'subjectAltName=DNS:catalogue.bibliotheque.test\n' > /tmp/san.ext
sudo openssl x509 -req -in serveur.csr -CA ca.crt -CAkey ca.key -CAcreateserial -days 30 \
    -out serveur.crt -extfile /tmp/san.ext
sudo keytool -importcert -noprompt -alias ca -file ca.crt \
    -keystore truststore.p12 -storetype PKCS12 -storepass changeit 2>&1 | tail -1
sudo chmod 644 ca.crt serveur.crt truststore.p12
sudo openssl x509 -in serveur.crt -noout -subject -issuer -ext subjectAltName
```

<p class="res">Résultat</p>

```text
Certificate request self-signature ok
subject=CN = catalogue.bibliotheque.test
Certificate was added to keystore
subject=CN = catalogue.bibliotheque.test
issuer=CN = CA de la bibliotheque
X509v3 Subject Alternative Name: 
    DNS:catalogue.bibliotheque.test
```

`req -x509` crée la CA (auto-signée, `CA:TRUE`) ; `req -new` crée la demande du serveur ; `x509 -req` la signe avec la CA, en ajoutant le **SAN** `DNS:catalogue.bibliotheque.test`, lu dans un petit fichier `/tmp/san.ext` (`sudo` ferme les descripteurs hérités : une substitution de processus `<(...)` ne lui survivrait pas). Le certificat n'a que 30 jours, comme un vrai certificat court. `keytool` convertit la CA en **magasin de confiance** PKCS12 pour Java (`truststore.p12`) : c'est la liste des autorités auxquelles la JVM croit.

<div class="box piege" markdown="1">
Piège : le nom doit être dans le SAN

Les navigateurs et les clients modernes n'utilisent plus le champ `CN` pour vérifier le nom : ils lisent le **SAN**. Un certificat parfaitement signé, mais dont le SAN ne contient pas le nom demandé, est refusé (`no alternative certificate subject name matches`). C'est aussi pour cela qu'un certificat ne vaut pas pour une adresse IP, sauf si l'IP est dans le SAN.
</div>

## nginx en façade

Le catalogue écoute en HTTP sur 8080, sans chiffrement. On place **nginx** devant lui : il termine TLS et transmet la requête en clair, en local.

```bash
sudo tee /etc/nginx/sites-enabled/bibliotheque.conf > /dev/null <<'EOF'
server {
    listen 443 ssl http2;
    server_name catalogue.bibliotheque.test;

    ssl_certificate     /etc/nginx/tls/serveur.crt;
    ssl_certificate_key /etc/nginx/tls/serveur.key;

    location / {
        proxy_pass http://127.0.0.1:8080;
    }
}
EOF
sudo nginx -t
sudo nginx
ss -lntp | grep 443
curl -sS --cacert /etc/nginx/tls/ca.crt \
    --resolve catalogue.bibliotheque.test:443:127.0.0.1 \
    https://catalogue.bibliotheque.test/sante
```

<p class="res">Résultat</p>

```text
nginx: the configuration file /etc/nginx/nginx.conf syntax is ok
nginx: configuration file /etc/nginx/nginx.conf test is successful
LISTEN 0      511          0.0.0.0:443        0.0.0.0:*                                 
ok, version 1.0
```

`listen 443 ssl http2` : nginx écoute en HTTPS et annonce HTTP/2 ; `ssl_certificate` et sa clé ; `proxy_pass http://127.0.0.1:8080` : la requête est transmise au catalogue, en local. Le `curl --resolve` joint `catalogue.bibliotheque.test:443` sur `127.0.0.1` sans toucher à `/etc/hosts` : pratique pour tester avant de changer le DNS.

## Copier la confiance sur le client

Le client a besoin de la CA pour vérifier le serveur (et Java de son magasin) :

```bash
# sous Windows, dans Git Bash (dossier bibliotheque-reseaux)
rm -rf .copie-tls
mkdir -p .copie-tls
docker cp serveur:/etc/nginx/tls/ca.crt .copie-tls/ca.crt
docker cp serveur:/etc/nginx/tls/truststore.p12 .copie-tls/truststore.p12
docker cp .copie-tls/ca.crt client:/home/awa/ca.crt
docker cp .copie-tls/truststore.p12 client:/home/awa/truststore.p12
docker exec -u root client chown awa:awa /home/awa/ca.crt /home/awa/truststore.p12
docker exec -w /home/awa client ls -l ca.crt truststore.p12
```

<p class="res">Résultat</p>

```text
-rwxr-xr-x 1 awa awa 1168 Dec  7 23:01 ca.crt
-rwxr-xr-x 1 awa awa 1190 Dec  7 23:01 truststore.p12
```

`docker cp` ne copie pas directement d'un conteneur à l'autre : on passe par un dossier du projet (`.copie-tls`, ignoré par Git), puis on copie vers le client et on rend les fichiers à `awa`.

## Vérifier depuis le client

```bash
# sur la machine client
openssl s_client -connect catalogue.bibliotheque.test:443 \
    -servername catalogue.bibliotheque.test -CAfile ca.crt -verify_return_error </dev/null 2>&1 \
    | grep -E "subject=|issuer=|Verification|verify return code|Protocol|Cipher is"
echo | openssl s_client -connect catalogue.bibliotheque.test:443 -CAfile ca.crt 2>/dev/null \
    | openssl x509 -noout -ext subjectAltName
curl -sS --cacert ca.crt https://catalogue.bibliotheque.test/sante
curl -sS --cacert ca.crt --http2 -o /dev/null \
    -w "HTTP/%{http_version} %{http_code}\n" https://catalogue.bibliotheque.test/livres
java -Djavax.net.ssl.trustStore=truststore.p12 -Djavax.net.ssl.trustStorePassword=changeit \
    -cp outils-reseau.jar ClientHttps https://catalogue.bibliotheque.test/livres
```

<p class="res">Résultat</p>

```text
subject=CN = catalogue.bibliotheque.test
issuer=CN = CA de la bibliotheque
Verification: OK
New, TLSv1.3, Cipher is TLS_AES_256_GCM_SHA384
X509v3 Subject Alternative Name: 
    DNS:catalogue.bibliotheque.test
ok, version 1.0
HTTP/2 200
GET https://catalogue.bibliotheque.test/livres
code : 200
type : text/plain; charset=utf-8
chiffrement : TLS_AES_256_GCM_SHA384
première ligne du corps : isbn;titre;auteur;annee;exemplaires
```

Trois vérifications, trois niveaux :

- `openssl s_client` montre la chaîne (`subject`, `issuer`), le résultat de la vérification, le protocole (TLS 1.3) et la suite de chiffrement (AES-GCM) négociés ;
- `curl --cacert` refait la vérification avec **notre** CA, puis lit la réponse ; `--http2` et `-w "HTTP/%{http_version}"` prouvent que nginx négocie HTTP/2 ;
- le programme Java `ClientHttps` utilise le magasin `truststore.p12` (`-Djavax.net.ssl.trustStore=...`), affiche le code, le type, la suite de chiffrement, puis la première ligne du corps.

<div class="box tp" markdown="1">
TP guidé 5 — Le certificat à la loupe

1. Affichez les dates et le SAN du certificat : `openssl x509 -in /etc/nginx/tls/serveur.crt -noout -dates -ext subjectAltName`.
2. Depuis le client, testez `curl --cacert ca.crt https://catalogue.bibliotheque.test/sante` : qui a signé ? Qui a vérifié ?
3. Regénérez un certificat avec un SAN `DNS:catalogue.bibliotheque.test,DNS:www.bibliotheque.test` et vérifiez les deux noms.
4. Retirez `--cacert` : que dit curl ? Quel code de sortie ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle est la différence entre la clé privée et le certificat ?
2. ★ À quoi sert le magasin de confiance de Java ?
3. ★★ Pourquoi un certificat auto-signé n'est-il pas « sûr » malgré son chiffrement ?
4. ★★★ Expliquez, dans l'ordre, ce qui se passe quand un client ouvre `https://catalogue.bibliotheque.test/livres`.
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★ — Le renouvellement

Écrivez un script qui vérifie la date d'expiration du certificat (`openssl x509 -checkend`) et, s'il expire dans moins de 7 jours, le régénère et recharge nginx. Testez avec un certificat de 30 jours et une alerte à 31 jours.
</div>

<div class="box retenir" markdown="1">
À retenir

- TLS : certificat signé par une CA, nom dans le **SAN**, puis clés de session.
- nginx termine TLS (`listen 443 ssl http2`) et transmet en HTTP local.
- Clients : `openssl s_client`, `curl --cacert`, Java `trustStore`.
- Un certificat sans le bon nom dans le SAN est refusé, même bien signé.
</div>

# Proxy et répartition de charge {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer proxy inverse, répartition de charge et terminaison TLS ;
- répartir les requêtes entre deux instances du catalogue ;
- comprendre la panne d'une instance, et ce que le proxy en fait.
</div>

<div class="box clair" markdown="1">
En clair

Un **proxy inverse** reçoit les requêtes des clients et les transmet à un ou plusieurs serveurs **en amont** (*upstream*). Il peut terminer TLS, ajouter des en-têtes (`X-Forwarded-For`, `X-Forwarded-Proto`), et **répartir** les requêtes entre plusieurs instances : c'est l'équilibrage de charge. Le client ne voit qu'une adresse, un port, un nom ; derrière, plusieurs machines travaillent. Si une instance tombe, le proxy peut la retirer et envoyer ailleurs.
</div>

## Une deuxième instance

On lance une seconde copie du catalogue, sur 8081, avec un autre fichier de livres :

```bash
CATALOGUE_PORT=8081 CATALOGUE_DONNEES=livres-2.csv \
    nohup java -jar catalogue-1.0.jar > /tmp/catalogue-b.log 2>&1 &
ss -lntp | grep -E ":808[01]"
curl -sS http://127.0.0.1:8081/livres | head -2
```

<p class="res">Résultat</p>

```text
LISTEN 0      50                 *:8081             *:*    users:(("java",pid=263,fd=5))
LISTEN 0      50                 *:8080             *:*    users:(("java",pid=157,fd=5))
isbn;titre;auteur;annee;exemplaires
9782253004226;Le Rouge et le Noir;Stendhal;1830;1
```

Deux programmes, deux ports, deux jeux de données. Le fichier `livres-2.csv` commence par un autre livre, ce qui rendra la répartition visible.

## Le proxy répartiteur

```bash
sudo tee -a /etc/nginx/sites-enabled/bibliotheque.conf > /dev/null <<'EOF'

upstream catalogue {
    server 127.0.0.1:8080;
    server 127.0.0.1:8081;
}

server {
    listen 8082;
    server_name _;

    location / {
        proxy_pass http://catalogue;
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-For $remote_addr;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
EOF
sudo nginx -t
sudo nginx -s reload
ss -lntp | grep 8082
for i in 1 2 3 4; do curl -sS http://127.0.0.1:8082/livres | sed -n 2p; done
```

<p class="res">Résultat</p>

```text
nginx: the configuration file /etc/nginx/nginx.conf syntax is ok
nginx: configuration file /etc/nginx/nginx.conf test is successful
2026/12/07 23:01:22 [notice] 309#309: signal process started
LISTEN 0      511          0.0.0.0:8082       0.0.0.0:*                                 
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
9782253004226;Le Rouge et le Noir;Stendhal;1830;1
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
```

Le bloc `upstream catalogue` liste les deux instances ; sans précision, nginx alterne (**round-robin**). Le `server 8082` expose ce groupe. `proxy_set_header` ajoute ce que le serveur en amont doit savoir : le nom demandé (`Host`), l'adresse du client (`X-Forwarded-For`), le protocole d'origine (`X-Forwarded-Proto`). Le test local montre les deux jeux de données : `Le Petit Prince` sur l'instance 8080, `Le Rouge et le Noir` sur l'instance 8081.

## Vu du client

```bash
# sur la machine client
for i in 1 2 3 4; do
    curl -sS http://catalogue.bibliotheque.test:8082/livres | sed -n 2p
done
curl -sS -H "X-Client: atelier" http://catalogue.bibliotheque.test:8082/entetes
```

<p class="res">Résultat</p>

```text
9782253004226;Le Rouge et le Noir;Stendhal;1830;1
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
9782253004226;Le Rouge et le Noir;Stendhal;1830;1
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
Accept: */*
Connection: close
Host: catalogue.bibliotheque.test
User-agent: curl/7.88.1
X-client: atelier
X-forwarded-for: 172.30.0.11
X-forwarded-proto: http
```

Quatre requêtes, quatre réponses qui alternent entre les deux jeux de données : le client ne sait pas qu'il parle à deux serveurs. `/entetes` montre ce que le proxy a ajouté : `X-Forwarded-For: 172.30.0.11` (le client), `X-Forwarded-Proto: http`, et le `Host` d'origine. Sans ces en-têtes, l'amont prendrait toutes les requêtes pour des requêtes locales de nginx.

## Une instance tombe

```bash
ss -lntp 'sport = :8081'
kill "$(ss -lntp 'sport = :8081' | grep -o 'pid=[0-9]*' | cut -d= -f2)"
ss -lntp | grep -E ":808[01]"
for i in 1 2 3 4; do
    curl -sS http://127.0.0.1:8082/livres | sed -n 2p
done
sudo tail -2 /var/log/nginx/error.log
```

<p class="res">Résultat</p>

```text
State  Recv-Q Send-Q Local Address:Port Peer Address:PortProcess
LISTEN 0      50                 *:8081            *:*    users:(("java",pid=263,fd=5))
LISTEN 0      50                 *:8080             *:*    users:(("java",pid=157,fd=5))
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
2026/12/07 23:01:31 [error] 311#311: *31 connect() failed (111: Connection refused) while connecting to upstream, client: 127.0.0.1, server: _, request: "GET /livres HTTP/1.1", upstream: "http://127.0.0.1:8081/livres", host: "127.0.0.1:8082"
```

`ss -lntp 'sport = :8081'` donne le processus qui écoute, et `kill` l'arrête. Les requêtes suivantes réussissent toutes : nginx a marqué l'instance morte (`connect() failed`) et envoie tout sur 8080, le temps du `fail_timeout` (10 secondes par défaut). Le journal d'erreur garde la trace : c'est exactement ce qu'on veut pouvoir lire un jour de panne.

<div class="box piege" markdown="1">
Piège : une session, deux serveurs

Le round-robin suppose que les serveurs sont **interchangeables**. Si l'état est gardé en mémoire (une session de connexion, un panier), la requête suivante peut tomber sur l'autre instance et ne rien trouver. Solutions : état partagé (base, cache), ou **affinité** (`ip_hash`), ou sessions signées côté client. Un répartiteur ne corrige pas une application qui garde son état localement.
</div>

<div class="box tp" markdown="1">
TP guidé 6 — La répartition sous contrôle

1. Relevez dix réponses de `:8082/livres` : combien de chaque instance ? L'ordre est-il strictement alterné ?
2. Ajoutez une troisième instance sur 8083 (autre port, autre fichier) et mettez à jour l'`upstream`.
3. Coupez 8080 puis 8081 : que se passe-t-il quand toutes les instances sont mortes ? Quel statut renvoie nginx ?
4. Remplacez le round-robin par `ip_hash` et vérifiez que le client garde la même instance.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre un proxy inverse et un répartiteur de charge ?
2. ★ Pourquoi transmettre `X-Forwarded-For` et `X-Forwarded-Proto` ?
3. ★★ Que fait nginx quand une instance refuse la connexion ? Que fait-il si elle ne répond plus du tout ?
4. ★★★ Deux instances écrivent dans le même fichier de livres. Quels problèmes pose la répartition pour une application qui modifie des données ?
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★ — Le tableau de bord du répartiteur

Écrivez un petit script qui interroge `:8082/entetes` dix fois, compte les réponses par instance (ajoutez un en-tête `X-Instance` côté nginx avec `add_header`), et affiche la répartition. Lancez-le avant et après avoir coupé une instance.
</div>

<div class="box retenir" markdown="1">
À retenir

- Proxy inverse : reçoit, ajoute des en-têtes, transmet ; terminaison TLS possible.
- `upstream` + `server` : round-robin ; `fail_timeout` retire une instance en panne.
- `X-Forwarded-For`, `X-Forwarded-Proto`, `Host` : ce que l'amont doit savoir.
- Le client ne voit qu'une adresse ; la répartition exige des instances interchangeables.
</div>

# Diagnostiquer : la méthode et les outils {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- suivre une méthode en couches : lien, adresse, port, nom, TLS, HTTP ;
- capturer et lire des paquets avec `tcpdump` ;
- reconnaître les erreurs classiques, et savoir laquelle correspond à quelle couche.
</div>

<div class="box clair" markdown="1">
En clair

Diagnostiquer, c'est **descendre les couches** : la carte réseau est-elle active ? l'adresse et la route sont-elles bonnes ? le port écoute-t-il ? le nom se résout-il ? le certificat est-il accepté ? HTTP répond-il ? À chaque couche, un outil : `ip`, `ping`, `ss`, `nc`, `dig`, `openssl`, `curl -v`, et `tcpdump` pour voir les paquets eux-mêmes. On ne devine pas : on regarde.
</div>

## Voir les paquets

```bash
sudo tcpdump -U -i any -nn -c 20 tcp port 8080 > /tmp/capture.txt 2>&1 &
pgrep -a tcpdump
```

<p class="res">Résultat</p>

```text
356 tcpdump -U -i any -nn -c 20 tcp port 8080
```

`tcpdump -i any -nn` capture sur toutes les interfaces, sans résoudre noms ni ports ; `-c 20` s'arrête après 20 paquets ; `-U` écrit au fil de l'eau dans le fichier. La capture tourne en arrière-plan ; pendant ce temps, le client fait du trafic.

```bash
# sur la machine client
curl -sS http://catalogue.bibliotheque.test:8080/sante
curl -sS http://catalogue.bibliotheque.test:8080/livres | head -2
nc -zv catalogue.bibliotheque.test 8080
```

<p class="res">Résultat</p>

```text
ok, version 1.0
isbn;titre;auteur;annee;exemplaires
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
Connection to catalogue.bibliotheque.test (172.30.0.10) 8080 port [tcp/http-alt] succeeded!
```

Puis on lit la capture :

```bash
sudo pkill tcpdump || true
pgrep -a tcpdump || echo "plus de capture en cours"
wc -l /tmp/capture.txt
cat /tmp/capture.txt
```

<p class="res">Résultat</p>

```text
plus de capture en cours
26 /tmp/capture.txt
tcpdump: data link type LINUX_SLL2
tcpdump: verbose output suppressed, use -v[v]... for full protocol decode
listening on any, link-type LINUX_SLL2 (Linux cooked v2), snapshot length 262144 bytes
23:01:40.946333 eth0  In  IP 172.30.0.11.49932 > 172.30.0.10.8080: Flags [S], seq 882503891, win 64240, options [mss 1460,sackOK,TS val 3630591249 ecr 0,nop,wscale 7], length 0
23:01:40.946356 eth0  Out IP 172.30.0.10.8080 > 172.30.0.11.49932: Flags [S.], seq 3121720511, ack 882503892, win 65160, options [mss 1460,sackOK,TS val 1187278690 ecr 3630591249,nop,wscale 7], length 0
23:01:40.946380 eth0  In  IP 172.30.0.11.49932 > 172.30.0.10.8080: Flags [.], ack 1, win 502, options [nop,nop,TS val 3630591249 ecr 1187278690], length 0
23:01:40.946547 eth0  In  IP 172.30.0.11.49932 > 172.30.0.10.8080: Flags [P.], seq 1:102, ack 1, win 502, options [nop,nop,TS val 3630591249 ecr 1187278690], length 101: HTTP: GET /sante HTTP/1.1
23:01:40.946553 eth0  Out IP 172.30.0.10.8080 > 172.30.0.11.49932: Flags [.], ack 102, win 509, options [nop,nop,TS val 1187278690 ecr 3630591249], length 0
23:01:40.979417 eth0  Out IP 172.30.0.10.8080 > 172.30.0.11.49932: Flags [P.], seq 1:118, ack 102, win 509, options [nop,nop,TS val 1187278723 ecr 3630591249], length 117: HTTP: HTTP/1.1 200 OK
23:01:40.979475 eth0  In  IP 172.30.0.11.49932 > 172.30.0.10.8080: Flags [.], ack 118, win 502, options [nop,nop,TS val 3630591282 ecr 1187278723], length 0
23:01:40.980523 eth0  Out IP 172.30.0.10.8080 > 172.30.0.11.49932: Flags [P.], seq 118:134, ack 102, win 509, options [nop,nop,TS val 1187278724 ecr 3630591282], length 16: HTTP
23:01:40.980574 eth0  In  IP 172.30.0.11.49932 > 172.30.0.10.8080: Flags [.], ack 134, win 502, options [nop,nop,TS val 3630591283 ecr 1187278724], length 0
23:01:40.980857 eth0  In  IP 172.30.0.11.49932 > 172.30.0.10.8080: Flags [F.], seq 102, ack 134, win 502, options [nop,nop,TS val 3630591284 ecr 1187278724], length 0
23:01:40.987986 eth0  Out IP 172.30.0.10.8080 > 172.30.0.11.49932: Flags [F.], seq 134, ack 103, win 509, options [nop,nop,TS val 1187278732 ecr 3630591284], length 0
23:01:40.988038 eth0  In  IP 172.30.0.11.49932 > 172.30.0.10.8080: Flags [.], ack 135, win 502, options [nop,nop,TS val 3630591291 ecr 1187278732], length 0
23:01:41.023696 eth0  In  IP 172.30.0.11.49934 > 172.30.0.10.8080: Flags [S], seq 2424062686, win 64240, options [mss 1460,sackOK,TS val 3630591326 ecr 0,nop,wscale 7], length 0
23:01:41.023714 eth0  Out IP 172.30.0.10.8080 > 172.30.0.11.49934: Flags [S.], seq 2477979056, ack 2424062687, win 65160, options [mss 1460,sackOK,TS val 1187278767 ecr 3630591326,nop,wscale 7], length 0
23:01:41.023736 eth0  In  IP 172.30.0.11.49934 > 172.30.0.10.8080: Flags [.], ack 1, win 502, options [nop,nop,TS val 3630591327 ecr 1187278767], length 0
23:01:41.025060 eth0  In  IP 172.30.0.11.49934 > 172.30.0.10.8080: Flags [P.], seq 1:103, ack 1, win 502, options [nop,nop,TS val 3630591328 ecr 1187278767], length 102: HTTP: GET /livres HTTP/1.1
23:01:41.025077 eth0  Out IP 172.30.0.10.8080 > 172.30.0.11.49934: Flags [.], ack 103, win 509, options [nop,nop,TS val 1187278769 ecr 3630591328], length 0
23:01:41.031797 eth0  Out IP 172.30.0.10.8080 > 172.30.0.11.49934: Flags [P.], seq 1:119, ack 103, win 509, options [nop,nop,TS val 1187278776 ecr 3630591328], length 118: HTTP: HTTP/1.1 200 OK
23:01:41.031854 eth0  In  IP 172.30.0.11.49934 > 172.30.0.10.8080: Flags [.], ack 119, win 502, options [nop,nop,TS val 3630591335 ecr 1187278776], length 0
23:01:41.032919 eth0  Out IP 172.30.0.10.8080 > 172.30.0.11.49934: Flags [P.], seq 119:493, ack 103, win 509, options [nop,nop,TS val 1187278777 ecr 3630591335], length 374: HTTP
20 packets captured
30 packets received by filter
0 packets dropped by kernel
```

On y retrouve le dialogue TCP complet : `Flags [S]` (ouverture demandée), `[S.]` (accordée), `[.]` (accusé), `[P.]` (données : la requête HTTP), `[F.]` (fermeture). Les numéros de séquence montrent l'ordre ; les ports éphémères du client (par exemple 41234) changent à chaque connexion. C'est la preuve, au niveau du fil, de ce que les chapitres précédents ont décrit.

## Les erreurs classiques

Quatre pannes, une par couche :

```bash
# sur la machine client
nc -zv catalogue.bibliotheque.test 8081
```

<p class="res">Résultat</p>

```text
nc: connect to catalogue.bibliotheque.test (172.30.0.10) port 8081 (tcp) failed: Connection refused
```

**Port fermé.** `Connection refused` : la machine répond, mais rien n'écoute. La couche réseau va bien ; le service est absent (au chapitre 6, on a tué l'instance 8081).

```bash
# sur la machine client
dig inconnu.bibliotheque.test A +noall +comments | grep -i status
curl -sS http://inconnu.bibliotheque.test:8080/livres
```

<p class="res">Résultat</p>

```text
;; ->>HEADER<<- opcode: QUERY, status: SERVFAIL, id: 19967
curl: (6) Could not resolve host: inconnu.bibliotheque.test
```

**Nom inconnu.** `SERVFAIL` côté DNS, `Could not resolve host` côté curl : l'échec est **avant** TCP. Rien ne part vers le serveur : l'adresse n'a jamais été trouvée.

```bash
# sur la machine client
curl -sS https://catalogue.bibliotheque.test/livres
```

<p class="res">Résultat</p>

```text
curl: (60) SSL certificate problem: unable to get local issuer certificate
More details here: https://curl.se/docs/sslcerts.html

curl failed to verify the legitimacy of the server and therefore could not
establish a secure connection to it. To learn more about this situation and
how to fix it, please visit the web page mentioned above.
```

**CA inconnue.** La connexion TCP s'ouvre, TLS commence, mais le client ne connaît pas l'autorité qui a signé : il refuse (`unable to get local issuer certificate`). C'est un refus **volontaire**, pas un défaut de chiffrement.

```bash
# sur la machine client
curl -sS --cacert ca.crt https://172.30.0.10/livres
```

<p class="res">Résultat</p>

```text
curl: (60) SSL: no alternative certificate subject name matches target host name '172.30.0.10'
More details here: https://curl.se/docs/sslcerts.html

curl failed to verify the legitimacy of the server and therefore could not
establish a secure connection to it. To learn more about this situation and
how to fix it, please visit the web page mentioned above.
```

**Mauvais nom.** La CA est connue, la signature est bonne, mais le nom demandé (ici l'adresse IP) ne figure pas dans le SAN : `no alternative certificate subject name matches`. Le certificat est valide, il ne vaut simplement pas pour ce nom.

<div class="box piege" markdown="1">
Piège : capturer demande des droits, et du discernement

`tcpdump` lit l'interface : il faut être root (`sudo`). Sur un vrai serveur, une capture peut contenir des données sensibles (en clair, en HTTP) : on capture peu, on filtre (`port 8080`), on supprime le fichier après usage. Et on ne capture jamais « tout » sans raison : le volume noie l'information.
</div>

<div class="box tp" markdown="1">
TP guidé 7 — La méthode en couches

1. Sur le client, cassez volontairement la résolution : videz temporairement `/etc/resolv.conf` (gardez la copie !). Testez `curl`, puis `dig`, puis `ping 172.30.0.10`. Quelle couche est en cause ?
2. Rétablissez, puis arrêtez nginx sur le serveur (`sudo nginx -s stop`). Que dit `curl https://...:443` ? Et `nc -zv ... 443` ?
3. Relancez une capture filtrée sur `port 443` pendant un `curl` réussi : retrouvez l'ouverture TCP, la négociation TLS et les données.
4. Écrivez un tableau : symptôme → couche → commande de vérification.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quels drapeaux TCP voyez-vous à l'ouverture d'une connexion ? À la fermeture ?
2. ★ Quelle commande teste un port sans envoyer de données applicatives ?
3. ★★ Un `ping` échoue mais `curl` réussit. Comment est-ce possible ?
4. ★★★ Un client reçoit `Connection timed out` au lieu de `Connection refused`. Que peut-on en déduire sur le chemin des paquets ?
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★★ — La valise de diagnostic

Écrivez un script `diagnostic.sh nom port` qui vérifie, dans l'ordre : résolution du nom, joignabilité (ping), port ouvert (nc), certificat (openssl), réponse HTTP (curl), et affiche pour chaque étape OK/KO avec la commande utilisée. Testez-le sur les quatre pannes du chapitre.
</div>

<div class="box retenir" markdown="1">
À retenir

- Descendre les couches : lien → IP → port → nom → TLS → HTTP.
- `tcpdump -i any -nn -c N port 8080` ; lire `[S]`, `[S.]`, `[P.]`, `[F.]`.
- `Connection refused` (port), `NXDOMAIN` (nom), erreur de CA (TLS), erreur de SAN (nom du certificat).
- Chaque symptôme désigne une couche ; la commande qui la vérifie est connue.
</div>

# Projet de synthèse : le catalogue joignable, sûr et réparti {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- mettre bout à bout DNS, HTTPS, répartition et journaux ;
- vérifier chaque couche depuis le client, dans l'ordre ;
- savoir ce qu'on regarde quand « ça ne marche pas ».
</div>

<div class="box clair" markdown="1">
En clair

Le catalogue est maintenant joignable **par son nom**, en **HTTPS**, derrière un **répartiteur** vers deux instances, avec un **DNS** local et des **journaux** des deux côtés. Ce chapitre ne rajoute rien : il remet tout en marche ensemble, et vérifie, couche par couche, depuis le client. C'est la répétition générale du diagnostic : on ne croit pas que ça marche, on le prouve.
</div>

## Tout remettre en place

```bash
CATALOGUE_PORT=8081 CATALOGUE_DONNEES=livres-2.csv \
    nohup java -jar catalogue-1.0.jar > /tmp/catalogue-b.log 2>&1 &
sudo tee /etc/nginx/sites-enabled/bibliotheque.conf > /dev/null <<'EOF'
upstream catalogue {
    server 127.0.0.1:8080;
    server 127.0.0.1:8081;
}

server {
    listen 443 ssl http2;
    server_name catalogue.bibliotheque.test;

    ssl_certificate     /etc/nginx/tls/serveur.crt;
    ssl_certificate_key /etc/nginx/tls/serveur.key;

    location / {
        proxy_pass http://catalogue;
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-For $remote_addr;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
EOF
sudo nginx -t
sudo nginx -s reload
ss -lntp | grep -E ":443|:808[0-2]"
```

<p class="res">Résultat</p>

```text
nginx: the configuration file /etc/nginx/nginx.conf syntax is ok
nginx: configuration file /etc/nginx/nginx.conf test is successful
2026/12/07 23:02:17 [notice] 432#432: signal process started
LISTEN 0      511          0.0.0.0:443        0.0.0.0:*                                 
LISTEN 0      50                 *:8081             *:*    users:(("java",pid=375,fd=5))
LISTEN 0      50                 *:8080             *:*    users:(("java",pid=157,fd=5))
```

On relance la seconde instance (tuée au chapitre 6), et on réécrit le `server 443` pour qu'il répartisse entre les deux instances, en gardant TLS et les en-têtes `X-Forwarded-*`. `nginx -t` valide la configuration avant le rechargement ; `nginx -s reload` l'applique sans couper les connexions en cours.

## Vérifier depuis le client

```bash
# sur la machine client
getent hosts catalogue.bibliotheque.test
for i in 1 2 3 4; do
    curl -sS --cacert ca.crt https://catalogue.bibliotheque.test/livres | sed -n 2p
done
curl -sS --cacert ca.crt --http2 -o /dev/null \
    -w "HTTP/%{http_version} %{http_code}\n" https://catalogue.bibliotheque.test/sante
curl -sS --cacert ca.crt -H "X-Client: atelier" https://catalogue.bibliotheque.test/entetes
```

<p class="res">Résultat</p>

```text
172.30.0.10     catalogue.bibliotheque.test
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
9782253004226;Le Rouge et le Noir;Stendhal;1830;1
9782070612758;Le Petit Prince;Antoine de Saint-Exupéry;1943;2
HTTP/2 200
Accept: */*
Connection: close
Host: catalogue.bibliotheque.test
User-agent: curl/7.88.1
X-client: atelier
X-forwarded-for: 172.30.0.11
X-forwarded-proto: https
```

La vérification suit les chapitres :

1. **Nom** : `getent hosts` donne l'adresse — le DNS répond.
2. **Répartition** : les quatre réponses font apparaître les deux jeux de données (`Le Petit Prince` et `Le Rouge et le Noir`) — les deux instances répondent, via nginx (l'ordre dépend du répartiteur et de la première connexion).
3. **HTTP/2** : `HTTP/2 200` — TLS et ALPN ont négocié h2.
4. **En-têtes** : `/entetes` montre `Host: catalogue.bibliotheque.test`, `X-Forwarded-For: 172.30.0.11`, `X-Forwarded-Proto: https` — le proxy a transmis l'origine et le protocole.

## Les journaux

```bash
tail -2 /tmp/catalogue-a.log
tail -2 /tmp/catalogue-b.log
sudo tail -4 /var/log/nginx/access.log
```

<p class="res">Résultat</p>

```text
2026-12-07 23:02:25 GET /livres 200
2026-12-07 23:02:25 GET /entetes 200
2026-12-07 23:02:25 GET /livres 200
2026-12-07 23:02:25 GET /sante 200
172.30.0.11 - - [07/Dec/2026:23:02:25 +0100] "GET /livres HTTP/2.0" 200 424 "-" "curl/7.88.1"
172.30.0.11 - - [07/Dec/2026:23:02:25 +0100] "GET /livres HTTP/2.0" 200 374 "-" "curl/7.88.1"
172.30.0.11 - - [07/Dec/2026:23:02:25 +0100] "GET /sante HTTP/2.0" 200 16 "-" "curl/7.88.1"
172.30.0.11 - - [07/Dec/2026:23:02:25 +0100] "GET /entetes HTTP/2.0" 200 160 "-" "curl/7.88.1"
```

Trois journaux, trois points de vue : le catalogue A et le catalogue B disent ce qu'ils ont reçu et quand ; nginx dit qui a demandé quoi, avec quel statut et quelle taille. En cas d'incident, on commence par l'heure : on retrouve la requête dans nginx, puis dans l'instance concernée. Si elle manque côté amont, le problème est dans le proxy ; si elle y est avec une erreur, il est dans l'application.

<div class="box piege" markdown="1">
Piège : croire que « ça marche » sans preuve

Un `curl` réussi prouve une requête, pas un service : il peut être tombé sur la seule instance vivante, ou sur un cache. Les vérifications de ce chapitre sont volontairement **multiples** : nom, deux instances, protocole, en-têtes, journaux. En production, on ajoute des sondes régulières et des alertes ; c'est le sujet du tome *Observabilité*.
</div>

<div class="box tp" markdown="1">
TP guidé 8 — La répétition générale

1. Refaites chaque vérification depuis le client, en notant la commande et le résultat attendu.
2. Coupez l'instance B ; vérifiez que HTTPS continue de répondre (répartition sur A), puis relancez B.
3. Changez le DNS pour pointer `catalogue.bibliotheque.test` vers 172.30.0.11 (le client), faites un `curl` : que se passe-t-il à chaque couche ?
4. Rétablissez, et vérifiez que tout remarche sans redémarrer nginx.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Listez, dans l'ordre, les couches traversées par `curl https://catalogue.bibliotheque.test/livres`.
2. ★ Où cherchez-vous si nginx répond 502 ? Et si le DNS échoue ?
3. ★★ Pourquoi recharger nginx (`-s reload`) plutôt que l'arrêter et le relancer ?
4. ★★★ Le certificat expire demain. Décrivez les étapes (certificat, nginx, clients) et ce qui casse si l'une est oubliée.
</div>

<div class="box projet" markdown="1">
Mini-projet 8 ★★★ — Le compte rendu d'exploitation

Rédigez une page de « recette » de l'atelier : pour chaque couche (DNS, TCP 443, TLS, HTTP/2, répartition, journaux), la commande de vérification, le résultat attendu et l'erreur typique. C'est le document qu'on garde quand l'atelier est éteint.
</div>

<div class="box retenir" markdown="1">
À retenir

- La chaîne complète : DNS → TCP 443 → TLS → HTTP/2 → nginx → une instance.
- Vérifier chaque couche **séparément**, depuis la machine concernée.
- Journaux des deux côtés : nginx (accès) et applications ; l'heure fait le lien.
- « Ça marche » se prouve ; sinon, on descend les couches.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

## Chapitre 0

1. 172.30.0.11, donné par `ip addr` (et par Docker, qui l'a attribuée au démarrage).
2. Que tout paquet dont la destination n'est pas dans un réseau connu part vers 172.30.0.1, la passerelle.
3. Non : `/etc/hosts` du client ne contient que son propre nom. C'est le DNS de Docker (127.0.0.11) qui traduit `serveur`, car les deux conteneurs sont sur le même réseau Docker.
4. Parce que Docker retire aussi l'entrée du DNS quand la machine s'arrête : le nom n'existe plus, donc l'échec est une résolution (« Name or service not known »), pas un routage.

## Chapitre 1

1. `/26` : 62 hôtes ; `/20` : 4094 hôtes (`2^12 - 2`).
2. Non : 172.30.0.0/24 et 172.30.1.0/24 sont deux réseaux différents.
3. Parce qu'elle désigne « toutes les machines du réseau » : un paquet envoyé là va à toutes, pas à une seule.
4. Avec la seule route par défaut, le ping vers 172.30.0.10 part vers la passerelle, qui le renvoie probablement vers le réseau local ; si la passerelle ne répond pas, le ping échoue par expiration, alors que la machine visée est peut-être joignable directement. C'est le piège classique d'une route manquante.

Corrigé de l'exercice du TP (route get) :

```bash
# sur la machine client
ip route get 127.0.0.1
ip route get 172.30.0.10
```

<p class="res">Résultat</p>

```text
local 127.0.0.1 dev lo src 127.0.0.1 uid 1000 
    cache <local> 
172.30.0.10 dev eth0 src 172.30.0.11 uid 1000 
    cache
```

`127.0.0.1` sort par `lo` (jamais par le réseau) ; `172.30.0.10` sort par `eth0`, depuis l'adresse du client.

## Chapitre 2

1. L'adresse mène à la machine ; le port, au programme qui écoute sur cette machine.
2. `LISTEN` : une prise attend des connexions ; `TIME-WAIT` : une connexion fermée par ce côté, gardée un moment.
3. Parce que l'ouverture TCP suffit : si la connexion s'établit, un programme écoute et accepte ; on peut la refermer aussitôt.
4. Le client attend jusqu'au délai d'expiration (`Connection timed out`) au lieu de recevoir un refus immédiat. Un serveur arrêté, lui, répond par un refus.

Corrigé (envoi avec `nc`) :

```bash
# sur la machine client
printf 'bonjour depuis nc\n' | nc -N 172.30.0.10 9000
```

<p class="res">Résultat</p>

```text
reçu : bonjour depuis nc
au revoir
```

## Chapitre 3

1. Dans `/etc/resolv.conf` (ligne `nameserver`), après consultation de `/etc/hosts`, de `nsswitch.conf` et du cache local.
2. `getent hosts` interroge les mêmes sources que les applications (fichiers, DNS), sans envoyer de paquet lui-même, et affiche la réponse normalisée.
3. Parce que `www` est un **alias** : le CNAME dit « ce nom est un autre nom de catalogue... », et le client (ou le résolveur) redemande l'adresse du nom canonique. La réponse complète contient les deux enregistrements.
4. Baisser le TTL (par exemple à 60 s) au moins une durée de TTL avant, changer l'adresse, vérifier depuis un client, puis remonter le TTL. Oublier l'ordre laisse des clients sur l'ancienne adresse pendant tout le TTL.

## Chapitre 4

1. Un 404 est une réponse HTTP (le transport a réussi) ; `Connection refused` est un échec TCP (personne n'écoute), avant toute réponse HTTP.
2. Requête : `Host`, `User-Agent`, `Accept` (et `X-Client`, ajouté). Réponse : `Content-Type`, `Content-Length`, `Date`.
3. Parce que l'ouverture TCP (et la négociation TLS) coûte des allers-retours : une seule connexion pour plusieurs requêtes les amortit.
4. Parce que n'importe quel client peut envoyer cet en-tête : seul un proxy de confiance doit l'ajouter (ou l'écraser), et le serveur ne doit faire confiance qu'aux requêtes venant de ce proxy.

## Chapitre 5

1. La clé privée reste secrète et sert à prouver l'identité (signature, déchiffrement) ; le certificat est public et lie le nom à la clé publique, signé par une CA.
2. Il contient les CA auxquelles la JVM fait confiance pour vérifier les certificats des serveurs qu'elle contacte.
3. Parce que le chiffrement protège contre l'écoute, pas contre l'usurpation : sans CA de confiance, rien ne prouve que le serveur est bien celui qu'il prétend être.
4. Résolution DNS → ouverture TCP 443 → ClientHello (nom, versions) → certificat présenté → vérification (CA, SAN) → clés de session → requête HTTP/2 chiffrée → réponse → fermeture.

## Chapitre 6

1. Le proxy inverse transmet ; le répartiteur choisit, parmi plusieurs amonts, à qui transmettre.
2. Pour que l'amont connaisse l'adresse réelle du client et le protocole d'origine, et construise des URL et des journaux corrects.
3. Si la connexion est refusée, nginx essaie l'amont suivant et marque le premier indisponible pour `fail_timeout` ; s'il ne répond plus (timeout), même chose après le délai.
4. Écritures concurrentes, données incohérentes, sessions perdues : la répartition exige une base partagée et des transactions, ou des instances sans état.

## Chapitre 7

1. Ouverture : `[S]`, `[S.]`, `[.]` ; fermeture : `[F.]` et les accusés.
2. `nc -zv hôte port` (ou `ss` côté serveur pour l'écoute).
3. Parce qu'ICMP peut être filtré alors que TCP passe : le ping teste une couche différente du service.
4. Un paquet jeté sans réponse (pare-feu, route absente) : le client attend jusqu'à expiration, au lieu de recevoir un refus immédiat.

## Chapitre 8

1. Application (`curl`) → DNS → TCP 443 → TLS → HTTP/2 → nginx → HTTP/1.1 local → catalogue → réponse.
2. 502 : nginx n'a pas pu joindre ou comprendre l'amont (instance morte, port faux) ; DNS : résolution du nom (serveur de noms, zone, TTL).
3. Parce que `reload` recharge la configuration sans couper les connexions en cours ; un arrêt interrompt les clients.
4. Régénérer le certificat (CA et SAN corrects), recharger nginx, distribuer la nouvelle CA si elle a changé. Oublier nginx laisse l'ancien certificat ; oublier les clients casse la vérification ; oublier la CA casse tout client qui ne la connaît pas.

# Aide-mémoire : adressage, diagnostic, nginx {.annexe .b}

## Adressage et routes

| Commande | Rôle |
|---|---|
| `ip -brief address`, `ip addr` | adresses des interfaces |
| `ip route`, `ip route get ADRESSE` | table de routage ; décision pour une destination |
| `ip neigh` | table des voisins (adresses MAC) |
| `ping -c 2 HOTE` | joignabilité ICMP |
| `ss -lntp`, `ss -tan` | prises en écoute, connexions |
| `nc -zv HOTE PORT` | test d'un port TCP |
| `dig NOM`, `dig @SERVEUR NOM`, `dig -x IP` | requêtes DNS |
| `getent hosts NOM` | résolution « comme les applications » |

## HTTP et diagnostic

| Commande | Rôle |
|---|---|
| `curl -sS URL` | corps seul, erreurs affichées |
| `curl -D - -o /dev/null URL` | en-têtes de réponse |
| `curl -v URL` | connexion, requête, réponse |
| `curl -w "%{http_code} %{http_version}\n"` | statut et version |
| `curl --http2` | forcer HTTP/2 (ALPN) |
| `curl -f` | échouer sur un statut 4xx/5xx |
| `sudo tcpdump -i any -nn -c 20 port 8080` | capturer 20 paquets |

## TLS

| Commande | Rôle |
|---|---|
| `openssl req -x509 ...` | créer une CA auto-signée |
| `openssl req -new ...`, `openssl x509 -req ...` | demande et signature d'un certificat |
| `openssl x509 -in cert.crt -noout -subject -issuer -dates -ext subjectAltName` | lire un certificat |
| `openssl s_client -connect HOTE:443 -CAfile ca.crt` | tester un serveur TLS |
| `keytool -importcert ... -keystore truststore.p12` | CA dans un magasin Java |
| `java -Djavax.net.ssl.trustStore=...` | magasin de confiance d'une JVM |

## nginx

```nginx
upstream catalogue {
    server 127.0.0.1:8080;
    server 127.0.0.1:8081;
}

server {
    listen 443 ssl http2;
    server_name catalogue.bibliotheque.test;
    ssl_certificate     /etc/nginx/tls/serveur.crt;
    ssl_certificate_key /etc/nginx/tls/serveur.key;
    location / {
        proxy_pass http://catalogue;
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-For $remote_addr;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```

`nginx -t` valide, `nginx -s reload` applique sans couper, `nginx -s stop` arrête.

## dnsmasq (zone locale)

```ini
port=53
no-resolv
server=127.0.0.11
host-record=catalogue.bibliotheque.test,172.30.0.10
cname=www.bibliotheque.test,catalogue.bibliotheque.test
```

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages et documents suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni jeu de données n'en est repris. L'application, les données, les scripts et les fichiers de configuration ont été écrits pour ce livre.

| Chapitres | Ouvrage |
|---|---|
| 1 à 7 | Jean-Noël Launay, *Les réseaux informatiques par la pratique* — adressage et sous-réseaux, couches, ports, DNS, HTTP, chiffrement, diagnostic. |
| 3, 4 | Pages de manuel de `dig`, `resolv.conf` et documentation de dnsmasq. |
| 4, 5, 6 | Documentation de nginx (`ngx_http_proxy_module`, `ngx_http_ssl_module`, `upstream`) et pages de manuel de `curl` et `openssl`. |
| 4, 5 | RFC 9110 (sémantique HTTP), RFC 9112 (HTTP/1.1), RFC 9113 (HTTP/2), RFC 8446 (TLS 1.3). |
| 0, 8 | Les tomes précédents de la série : *Linux* (les machines, le catalogue), *Docker et Kubernetes* (le réseau de conteneurs), *Observabilité* (les sondes et alertes, annoncé). |
