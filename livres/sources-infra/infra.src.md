% Terraform et Ansible
<style>
/* propre au tome Terraform et Ansible : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.4pt; line-height: 1.25; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Terraform et Ansible<br>l'infrastructure en code</div>
  <div class="s">Créer des serveurs avec Terraform, les configurer avec Ansible :<br>état, variables, inventaires, playbooks, rôles, modèles et idempotence</div>
  <div class="rule"></div>
  <div class="m">Terraform 1.17 · Ansible 2.18 · Docker Desktop · Debian 12 · Oracle Database 21c XE<br>Projet fil rouge : déployer l'API de la bibliothèque sur ses serveurs, suite du tome <em>Docker et Kubernetes</em></div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le huitième de la série. Au tome 6, Docker et Kubernetes faisaient tourner la bibliothèque dans des conteneurs. Beaucoup d'entreprises livrent encore leurs applications sur des **serveurs**, des machines qu'il faut créer, installer et configurer. Faites à la main, ces opérations sont lentes, oubliées d'une fois sur l'autre, et différentes d'un serveur à l'autre. Ce livre les écrit en **code** : **Terraform** crée les serveurs, **Ansible** les configure et y déploie l'API de la bibliothèque.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Chaque résultat a été obtenu, pas imaginé

Toutes les commandes de ce livre ont été exécutées dans Git Bash, sous Windows 11, avec Terraform 1.17.3, Ansible 2.18 et Docker Desktop. Chaque bloc **Résultat** est la sortie réelle, copiée par programme ; quand une commande se termine par `| tail`, `| grep` ou `| sed`, ce filtrage fait partie de la commande montrée. Les chapitres s'enchaînent sur la même infrastructure. Les identifiants et les durées changent d'une exécution à l'autre.
</div>

<div class="box clair" markdown="1">
Des « serveurs » dans Docker

Pour apprendre sans compte chez un hébergeur ni carte bancaire, les serveurs de ce livre sont des **conteneurs Debian** qui se comportent comme de petites machines : on s'y connecte en SSH, on y installe des paquets, on y lance des services. Terraform les crée avec le fournisseur **Docker** au lieu d'un fournisseur de nuage (AWS, Azure, Scaleway…) : le code change de fournisseur, pas de principe. L'annexe B montre à quoi ressemble la même ressource chez un hébergeur.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Terraform</p>
<p><span class="n">0</span>L'atelier : l'infrastructure en code</p>
<p><span class="n">1</span>Premier fichier Terraform : init, plan, apply, destroy</p>
<p><span class="n">2</span>Variables, sorties et remplacements</p>
<p><span class="n">3</span>L'infrastructure de la bibliothèque</p>
<p class="tp-part">Ansible</p>
<p><span class="n">4</span>Ansible : inventaire et commandes ad hoc</p>
<p><span class="n">5</span>Le premier playbook, et l'idempotence</p>
<p><span class="n">6</span>Rôles, modèles et gestionnaires : déployer l'API</p>
<p class="tp-part">Synthèse</p>
<p><span class="n">7</span>Projet de synthèse : nouvelle version, troisième serveur</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : Terraform et Ansible</p>
<p><span class="n">C</span>Sources</p>
</div>

</section>

# L'atelier : l'infrastructure en code {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce que veut dire « l'infrastructure en code » ;
- distinguer le rôle de Terraform et celui d'Ansible ;
- installer Terraform, et un poste de contrôle pour Ansible.
</div>

<div class="box clair" markdown="1">
En clair

Avec **l'infrastructure en code**, on ne clique plus dans une console d'administration : on **décrit** dans des fichiers texte les serveurs, réseaux et logiciels voulus, et un outil se charge d'y arriver. Les fichiers se relisent, se versionnent avec Git (tome 0), se rejouent à l'identique : dix serveurs se configurent comme un seul.
</div>

## Deux outils, deux métiers

| | Terraform | Ansible |
|---|---|---|
| Son métier | **créer** l'infrastructure : machines, réseaux, disques, bases gérées | **configurer** des machines qui existent : paquets, fichiers, services, déploiements |
| Comment il décrit | l'état voulu, dans le langage HCL (fichiers `.tf`) | des listes de tâches en YAML, les *playbooks* |
| Comment il agit | par les interfaces (API) des fournisseurs : un hébergeur, Docker… | en se connectant aux machines par SSH |
| Ce qu'il retient | un **état** (`terraform.tfstate`) : ce qu'il a créé | rien : il regarde la machine à chaque passage |

Les deux se complètent : Terraform crée les serveurs et écrit la liste qu'Ansible lira, Ansible les configure. C'est exactement ce que fait ce livre.

## Installer Terraform

Terraform est un seul fichier exécutable. Téléchargez l'archive pour Windows sur le site de HashiCorp, vérifiez son empreinte SHA-256 avec le fichier `SHA256SUMS` publié à côté, et décompressez `terraform.exe` dans un dossier du `PATH`, ici `C:\tools\terraform`.

@@cmd ch00/01-versions@@

## Un poste de contrôle pour Ansible

Ansible ne s'installe pas sous Windows : il lui faut une machine Linux pour piloter les autres. On le fait donc tourner dans un **conteneur**, construit à partir de cette recette :

@@file dockerfile ansible/controle/Dockerfile@@

@@file bash ansible/controle/entree.sh@@

@@cmd ch00/02-poste-de-controle@@

La première ligne, `http2: server: error reading preface…`, est un message interne de Docker Desktop, qui apparaît ici à chaque construction : il est sans conséquence, la construction a réussi et son identifiant (`sha256:…`) suit. `config file = None` est normal à ce stade : il n'y a pas encore de dossier `ansible/` monté dans le conteneur.

Pour ne pas retaper la longue commande `docker run` à chaque fois, le projet définit une petite fonction Bash, `controle`, qu'on utilisera dans tout le livre :

@@frag bash outils.sh|# La commande « controle »|# Attend qu'une adresse@@

`--network bibliotheque-infra` place le poste de contrôle sur le même réseau que les serveurs (chapitre 3) ; les deux `-v` lui donnent les fichiers d'Ansible et la clé SSH. `$(pwd -W)` donne le dossier courant sous sa forme Windows (`C:/…`), que Docker Desktop comprend.

<div class="box tp" markdown="1">
TP guidé 0 — Préparer l'atelier

1. Installez Terraform dans `C:\tools\terraform` et ajoutez ce dossier au `PATH` ; vérifiez avec `terraform version`.
2. Dans `code/bibliotheque-infra`, construisez le poste de contrôle et affichez la version d'Ansible.
3. Ajoutez la fonction `controle` à votre session : `source outils.sh`. Sous Git Bash, gardez `export MSYS_NO_PATHCONV=1` (tome 6).
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pour chacune de ces tâches, Terraform ou Ansible ? (a) créer trois serveurs ; (b) installer Java dessus ; (c) ouvrir un port vers l'extérieur ; (d) copier un fichier de configuration.
2. ★ Pourquoi Ansible tourne-t-il dans un conteneur dans ce livre ?
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — Ce que vous avez fait à la main

Dressez la liste de tout ce que vous avez installé ou réglé à la main sur votre poste depuis le tome 0 (JDK, Maven, Docker, Oracle…). Lesquelles de ces étapes relèveraient de Terraform, lesquelles d'Ansible, si c'était un serveur ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Infrastructure en code : décrire dans des fichiers versionnés, laisser l'outil faire.
- Terraform **crée** (HCL, état) ; Ansible **configure** (YAML, SSH, sans état).
- Ansible ne tourne pas sous Windows : un poste de contrôle Linux, ici un conteneur.
</div>

# Premier fichier Terraform : init, plan, apply, destroy {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire une configuration Terraform minimale ;
- suivre le cycle `init` → `plan` → `apply` → `destroy` ;
- comprendre l'**état** de Terraform.
</div>

<div class="box clair" markdown="1">
En clair

On ne dit pas à Terraform « crée un réseau » : on lui dit « il **doit exister** un réseau nommé ainsi ». Terraform compare ce qui est décrit à ce qui existe, et calcule les actions pour passer de l'un à l'autre : c'est le **plan**. Relancé une seconde fois, il ne fait rien, puisque tout est déjà comme décrit.
</div>

## Le fichier

@@file hcl etapes/01-premier/main.tf@@

Trois blocs. `terraform { required_providers … }` déclare le **fournisseur** (*provider*) nécessaire : le module qui sait parler à Docker, publié par `kreuzwerker`, en version 3.6 ou plus (mais moins que 4). `provider "docker" {}` le configure ; vide, il utilise le Docker du poste. Chaque bloc `resource "type" "nom"` décrit une **ressource** : son type (`docker_network`), un nom local pour Terraform (`essai`), et ses réglages.

## `init` : préparer le dossier

@@cmd ch01/01-init@@

`terraform init` télécharge le fournisseur dans le dossier caché `.terraform`, et note la version exacte choisie dans `.terraform.lock.hcl` : ce fichier-là se versionne, pour que toute l'équipe utilise la même version.

## `plan` : ce qui va se passer

@@cmd ch01/02-plan@@

Le `+` signifie « sera créé ». `(known after apply)` : la valeur ne sera connue qu'une fois la ressource créée (l'identifiant, par exemple). La dernière ligne résume : 2 à créer, 0 à modifier, 0 à détruire. `plan` ne change **rien** : il montre.

## `apply` : le faire

@@cmd ch01/03-apply@@

`apply` recalcule le plan, puis l'exécute ; `-auto-approve` évite la question de confirmation (« Enter a value: yes »), utile dans un script, à manier avec prudence. Le réseau existe bien dans Docker.

## L'état

Terraform garde la trace de ce qu'il a créé dans le fichier `terraform.tfstate` :

@@cmd ch01/04-etat@@

C'est grâce à cet état qu'un second `plan` sait qu'il n'y a rien à faire :

@@cmd ch01/05-rien-a-faire@@

*Refreshing state* : Terraform relit chaque ressource réelle, la compare à l'état et à la configuration, et ne trouve aucune différence.

## `destroy` : tout supprimer

@@cmd ch01/06-destroy@@

`destroy` supprime tout ce que l'état contient, et rien d'autre.

<div class="box piege" markdown="1">
Piège : l'état est précieux

Si `terraform.tfstate` est perdu, Terraform ne sait plus ce qu'il a créé : un `apply` tenterait de tout recréer (et échouerait sur les noms déjà pris), un `destroy` ne supprimerait rien. En équipe, l'état se range dans un **stockage partagé** et verrouillé (un *backend* : un compartiment de stockage chez l'hébergeur, Terraform Cloud…), jamais sur un seul poste. Et il ne se versionne pas dans Git : il peut contenir des secrets (chapitre 3).
</div>

<div class="box tp" markdown="1">
TP guidé 1 — Le cycle complet

1. Dans `etapes/01-premier`, lancez `init`, `plan`, `apply`, puis `docker network ls`.
2. Supprimez le réseau à la main (`docker network rm bibliotheque-essai`), puis lancez `terraform plan` : que propose Terraform ?
3. Terminez par `terraform destroy`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que fait chacune des commandes `init`, `plan`, `apply`, `destroy` ? Laquelle ne change jamais rien ?
2. ★★ Pourquoi versionner `.terraform.lock.hcl`, mais pas `terraform.tfstate` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — Un volume de plus

Ajoutez à `etapes/01-premier/main.tf` un second volume, `bibliotheque-essai-sauvegardes`. Que dit `plan` ? Appliquez, vérifiez avec `docker volume ls`, puis détruisez.
</div>

<div class="box retenir" markdown="1">
À retenir

- `required_providers` + `provider` + `resource "type" "nom" { … }`.
- `init` (une fois par dossier), `plan` (montrer), `apply` (faire), `destroy` (défaire).
- L'état (`terraform.tfstate`) : ce que Terraform a créé. Partagé en équipe, jamais dans Git.
</div>

# Variables, sorties et remplacements {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- sortir les réglages dans des **variables** ;
- afficher des résultats avec des **sorties** (*outputs*) ;
- reconnaître dans un plan une modification qui **remplace** une ressource.
</div>

<div class="box clair" markdown="1">
En clair

Une même configuration sert souvent plusieurs fois : en test et en production, avec deux ou dix serveurs. Les réglages qui changent deviennent des **variables**, avec une valeur par défaut. Et certaines modifications ne peuvent pas se faire sur place : Terraform doit alors **détruire puis recréer** la ressource, ce qu'un plan signale toujours.
</div>

## Une variable et une sortie

@@file hcl etapes/02-variables/main.tf@@

`variable "nom_du_reseau"` déclare une variable, utilisée sous la forme `var.nom_du_reseau`. `output` déclare une sortie : une valeur que Terraform affiche à la fin d'`apply`, et rend à la demande avec `terraform output`. `docker_network.essai.id` désigne un **attribut** de la ressource, connu seulement après sa création.

@@cmd ch02/01-avec-variable@@

## Une modification qui remplace

On donne une autre valeur à la variable, en ligne de commande (`-var`), et l'on regarde seulement le plan :

@@cmd ch02/02-changer-le-nom@@

`-/+` et `must be replaced` : un réseau Docker ne se renomme pas, Terraform devra le détruire puis en créer un nouveau. La ligne fautive est marquée `# forces replacement`. Le `~` signale une valeur qui change.

@@cmd ch02/03-destroy@@

<div class="box piege" markdown="1">
Piège : un remplacement qui efface des données

Remplacer un réseau est sans conséquence. Remplacer le **volume** de la base Oracle (chapitre 3) en changeant son nom **effacerait toute la base**. Lisez chaque plan avant de l'appliquer, et cherchez-y `must be replaced` et `destroy`. Pour une ressource qui ne doit jamais disparaître, Terraform propose `lifecycle { prevent_destroy = true }`, qui fait échouer tout plan qui la détruirait.
</div>

<div class="box tp" markdown="1">
TP guidé 2 — Variables

1. Appliquez `etapes/02-variables`, puis lisez `terraform output`.
2. Créez un fichier `terraform.tfvars` contenant `nom_du_reseau = "bibliotheque-test"`, puis lancez `plan` : la valeur du fichier remplace la valeur par défaut.
3. Détruisez tout.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Donnez trois façons de fixer la valeur d'une variable.
2. ★★ Dans un plan, que signifient `+`, `-`, `~` et `-/+` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — Protéger la base

Ajoutez `lifecycle { prevent_destroy = true }` à une ressource de `etapes/02-variables`, appliquez, puis tentez de changer son nom ou de détruire : quel message obtenez-vous ? Retirez la protection pour pouvoir nettoyer.
</div>

<div class="box retenir" markdown="1">
À retenir

- `variable` (avec `default`, `type`, `description`), utilisée par `var.nom` ; `-var`, `terraform.tfvars`.
- `output` pour afficher et transmettre des résultats ; `ressource.nom.attribut` pour lire un attribut.
- `-/+ must be replaced` : destruction puis recréation. Lire chaque plan.
</div>

# L'infrastructure de la bibliothèque {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- décrire une infrastructure complète : réseau, base, clé SSH, serveurs ;
- créer plusieurs ressources identiques avec `count` ;
- attendre qu'un service soit prêt ;
- générer l'inventaire d'Ansible à partir de ce que Terraform a créé.
</div>

<div class="box clair" markdown="1">
En clair

L'infrastructure de la bibliothèque compte une base Oracle, deux serveurs pour l'API et un répartiteur de charge, tous sur un même réseau. Terraform crée aussi une paire de clés SSH, installe la clé publique sur chaque serveur, et écrit la liste des serveurs dans le format qu'Ansible attend.
</div>

## Les fichiers

Le dossier `terraform/` répartit la configuration par sujet : Terraform lit **tous** les fichiers `.tf` du dossier comme un seul.

@@file hcl terraform/versions.tf@@

@@file hcl terraform/variables.tf@@

`sensitive = true` : Terraform n'affichera jamais cette valeur, ni dans les plans, ni dans les sorties.

## La base

@@frag hcl terraform/main.tf|# --- La base Oracle|# --- La clé SSH@@

On retrouve l'image, le volume et les variables d'environnement des tomes 4 et 6. `${var.mot_de_passe_oracle}` insère une variable dans un texte. Les références d'une ressource à l'autre, comme `docker_image.oracle.image_id`, donnent aussi à Terraform l'**ordre** de création : l'image et le volume avant le conteneur. `healthcheck` et `wait = true` font attendre `apply` jusqu'à ce que la base soit prête, comme le `service_healthy` de Compose (tome 6).

## Les serveurs

Un « serveur » de ce livre est un conteneur Debian avec SSH et Python, ce qu'Ansible attend d'une machine :

@@file dockerfile serveur/Dockerfile@@

@@file bash serveur/demarrer.sh@@

@@frag hcl terraform/main.tf|# --- La clé SSH|# --- L'inventaire@@

`tls_private_key` fabrique une paire de clés ; `local_sensitive_file` écrit la clé privée sur le poste, pour Ansible. `docker_image` avec un bloc `build` construit l'image des serveurs. `count = var.serveurs_api` crée **autant de serveurs que demandé** : `count.index` vaut 0, puis 1, d'où les noms `infra-api-1` et `infra-api-2`. Seul le répartiteur publie un port sur le poste.

## L'inventaire pour Ansible

@@frag hcl terraform/main.tf|# --- L'inventaire|EOF@@

@@file text terraform/inventaire.tftpl@@

`templatefile` remplit un modèle : la boucle `%{ for … }` écrit un nom de serveur par ligne. `docker_container.api[*].name` désigne la liste des noms de tous les serveurs d'API.

@@file hcl terraform/outputs.tf@@

## Créer l'infrastructure

@@cmd ch03/01-init@@

@@cmd ch03/02-plan@@

Onze ressources, chacune marquée `#` dans le plan ; on n'en montre ici que les titres.

@@cmd ch03/03-apply@@

Terraform crée en parallèle tout ce qui ne dépend de rien, puis le reste dans l'ordre des références. La base est la dernière à être « créée » : `apply` a attendu que son contrôle de santé réussisse, ce qui prend plusieurs minutes au premier démarrage, le temps de copier la base dans le volume.

@@cmd ch03/04-resultat@@

<div class="box piege" markdown="1">
Piège : des secrets dans l'état

`sensitive` cache une valeur à l'**écran**, pas dans l'**état** : `terraform.tfstate` contient en clair le mot de passe d'Oracle et la clé privée SSH. C'est une raison de plus pour ne jamais le versionner (le `.gitignore` du projet l'exclut, avec la clé et l'inventaire) et de le ranger, en équipe, dans un stockage chiffré aux accès limités.
</div>

<div class="box tp" markdown="1">
TP guidé 3 — L'infrastructure

1. Dans `terraform/`, lancez `init`, `plan` puis `apply`, et suivez dans Docker Desktop les conteneurs qui apparaissent.
2. Lisez `ansible/inventaire.ini` et `terraform output`.
3. Connectez-vous à la main à un serveur, pour voir : `docker exec -it infra-api-1 bash`. Quel système ? Java est-il installé ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Comment Terraform sait-il qu'il doit créer l'image avant le conteneur Oracle ?
2. ★★ Que désignent `count.index` et `docker_container.api[*].name` ?
3. ★★ Pourquoi la clé privée est-elle écrite avec `local_sensitive_file` plutôt que `local_file` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★★ — Un serveur de supervision

Ajoutez un serveur `infra-supervision` (même image), dans un nouveau groupe `[supervision]` de l'inventaire. Que montre le plan avant l'application ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Tous les `.tf` d'un dossier forment une seule configuration ; les références fixent l'ordre.
- `count` pour des ressources identiques ; `[*]` pour la liste de leurs attributs.
- `templatefile` pour écrire un fichier à partir de l'infrastructure créée.
- `sensitive` masque à l'écran, pas dans l'état.
</div>

# Ansible : inventaire et commandes ad hoc {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire un inventaire et le fichier de réglages d'Ansible ;
- joindre les serveurs par SSH avec le module `ping` ;
- lancer une commande sur un groupe de serveurs ;
- lire les **faits** qu'Ansible collecte.
</div>

<div class="box clair" markdown="1">
En clair

Ansible n'installe rien sur les serveurs : il s'y connecte en **SSH**, y envoie un petit programme Python (un **module**), l'exécute et en lit le résultat. Pour savoir où aller, il lit un **inventaire** : la liste des serveurs, rangés en **groupes**. Ici, Terraform l'a écrit au chapitre 3.
</div>

## Les réglages

@@file ini ansible/ansible.cfg@@

`remote_user` : l'utilisateur SSH sur les serveurs (`deploy`, créé dans l'image) ; `private_key_file` : la clé, recopiée par le poste de contrôle (chapitre 0).

<div class="box piege" markdown="1">
Piège : un `ansible.cfg` ignoré sans bruit

Au premier essai, Ansible ne voyait aucun serveur : `No inventory was parsed`. Le dossier `ansible/`, partagé depuis Windows, apparaît dans le conteneur comme modifiable par tout le monde ; par sécurité, Ansible **refuse** alors de lire le `ansible.cfg` du dossier courant (*being run in a world writable directory … ignoring it*). La parade documentée : désigner le fichier explicitement, avec la variable `ANSIBLE_CONFIG`, comme le fait le `Dockerfile` du poste de contrôle (chapitre 0).
</div>

## Joindre les serveurs

@@cmd ch04/01-ping@@

`ansible all -m ping` : sur tous les serveurs (`all`), lancer le module `ping`. Ce n'est pas le `ping` réseau : il vérifie qu'Ansible se connecte en SSH, avec la bonne clé, et trouve Python. Chaque serveur répond `pong`.

## Une commande sur un groupe

@@cmd ch04/02-commande@@

`api` : le groupe de l'inventaire ; `-m command -a "…"` : le module `command`, avec la commande à lancer. Les deux serveurs sont sous Debian 12.15. `CHANGED` : Ansible ne sait pas ce que fait une commande quelconque, il considère donc qu'elle a pu changer quelque chose.

## Les faits

Avant chaque *playbook*, Ansible collecte des **faits** sur chaque serveur : système, mémoire, adresses, disques… Le module `setup` les montre ; on filtre ici sur la distribution :

@@cmd ch04/03-faits@@

Ces faits sont des variables, utilisables dans les tâches et les modèles (`ansible_distribution_release` vaut `bookworm`).

<div class="box tp" markdown="1">
TP guidé 4 — Commandes ad hoc

1. Lancez `controle ansible all -m ping`, puis la même chose sur le seul groupe `repartiteur`.
2. Affichez la mémoire des serveurs : `controle ansible all -m setup -a "filter=ansible_memtotal_mb"`.
3. Arrêtez un serveur (`docker stop infra-api-2`), relancez le `ping` : que dit Ansible ? Redémarrez-le avec `docker start`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que faut-il, sur un serveur, pour qu'Ansible puisse le gérer ?
2. ★★ Quelle différence entre le module `ping` d'Ansible et la commande réseau `ping` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Un inventaire à la main

Écrivez un inventaire `essai.ini` avec un seul groupe, `premier`, qui contient `infra-api-1`, et lancez le module `ping` dessus avec l'option `-i essai.ini`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Inventaire : des serveurs rangés en groupes ; `all` les désigne tous.
- `ansible groupe -m module -a "arguments"` : une commande ad hoc.
- Ansible se connecte en SSH et a besoin de Python sur le serveur ; rien d'autre.
- Les faits (`setup`) décrivent chaque serveur et deviennent des variables.
</div>

# Le premier playbook, et l'idempotence {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire un *playbook* : des tâches pour un groupe de serveurs ;
- lire le compte rendu d'Ansible ;
- comprendre l'**idempotence**, la propriété la plus importante d'Ansible.
</div>

<div class="box clair" markdown="1">
En clair

Un **playbook** est un fichier YAML qui dit : sur tel groupe, exécuter ces tâches, dans cet ordre. Chaque tâche appelle un module en décrivant un **état voulu** (« le paquet Java est installé »), pas une action (« installe Java »). Si l'état est déjà atteint, la tâche ne fait rien.
</div>

## Le playbook

@@file yaml ansible/java.yml@@

`hosts: api` : le groupe visé. `become: true` : les tâches s'exécutent en `root`, par `sudo`, puisque installer un paquet l'exige. Chaque tâche a un `name`, qui apparaît dans le compte rendu, et appelle un module, ici `ansible.builtin.apt`, le gestionnaire de paquets de Debian : `name` est le paquet voulu, `update_cache` rafraîchit d'abord la liste des paquets.

@@cmd ch05/01-premier-playbook@@

*Gathering Facts* est la collecte du chapitre 4, faite automatiquement. La tâche est `changed` sur les deux serveurs : Java vient d'y être installé. Le récapitulatif (*PLAY RECAP*) compte, par serveur, les tâches réussies (`ok`), celles qui ont changé quelque chose (`changed`) et celles qui ont échoué (`failed`).

## L'idempotence

On relance exactement le même playbook :

@@cmd ch05/02-idempotence@@

`changed=0` : Java était déjà installé, Ansible n'a rien fait. C'est l'**idempotence** : appliquer un playbook une ou dix fois donne le même résultat. On peut donc le relancer sans crainte, pour remettre un serveur dans l'état voulu, ou pour vérifier qu'il y est encore.

@@cmd ch05/03-verifier@@

<div class="box piege" markdown="1">
Piège : `command` et `shell` ne sont pas idempotents

Les modules `command` et `shell` lancent une commande sans savoir ce qu'elle fait : ils annoncent `changed` à chaque passage, et la relancent même si c'est inutile ou dangereux. Préférez toujours un module qui décrit un état (`apt`, `file`, `template`, `copy`…), et, si une commande est inévitable, dites à Ansible quand elle est déjà faite, avec `creates` (chapitre 6).
</div>

<div class="box tp" markdown="1">
TP guidé 5 — Playbook

1. Lancez `controle ansible-playbook java.yml` deux fois, et comparez les récapitulatifs.
2. Ajoutez au playbook une tâche qui installe le paquet `curl`, relancez : quelles tâches sont `changed` ?
3. Lancez le playbook avec `--check` : Ansible dit ce qu'il **ferait**, sans rien faire.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que signifient `ok`, `changed` et `failed` dans le récapitulatif ?
2. ★★ Qu'est-ce que l'idempotence, et pourquoi est-ce si utile ?
3. ★★ Que montre `ansible-playbook java.yml --check`, Java étant déjà installé ?
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★ — Un utilisateur de service

Ajoutez à `java.yml` une tâche qui crée un utilisateur système `bibliotheque` sans mot de passe (module `ansible.builtin.user`, `system: true`). Relancez deux fois et vérifiez l'idempotence.
</div>

<div class="box retenir" markdown="1">
À retenir

- Playbook : `hosts`, `become`, `tasks` ; chaque tâche = un `name` + un module + un état voulu.
- Récapitulatif : `ok`, `changed`, `failed` par serveur.
- Idempotence : relancer ne change rien si tout est déjà en place ; `--check` pour essayer à blanc.
</div>

# Rôles, modèles et gestionnaires : déployer l'API {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- ranger les tâches en **rôles** réutilisables ;
- écrire des fichiers de configuration avec des **modèles** Jinja2 ;
- redémarrer un service seulement quand il le faut, avec des **gestionnaires** ;
- déployer l'API de la bibliothèque derrière un répartiteur de charge.
</div>

<div class="box clair" markdown="1">
En clair

Un **rôle** regroupe tout ce qu'il faut pour un métier de serveur : ses tâches, ses modèles de fichiers, ses fichiers à copier, ses gestionnaires. Le rôle `api` fait d'une machine Debian un serveur de l'API ; le rôle `repartiteur` en fait un répartiteur de charge.
</div>

## L'organisation

```text
ansible/
  site.yml                    le playbook : quel rôle pour quel groupe
  group_vars/all.yml          les variables communes
  roles/api/
    tasks/main.yml            les tâches
    handlers/main.yml         les gestionnaires
    templates/*.j2            les modèles de fichiers
    files/                    les fichiers copiés tels quels (l'application)
  roles/repartiteur/          même organisation
```

@@file yaml ansible/site.yml@@

@@file yaml ansible/group_vars/all.yml@@

Les variables de `group_vars/all.yml` valent pour tous les serveurs.

## Le rôle `api`

@@file yaml ansible/roles/api/tasks/main.yml@@

`unarchive` copie l'archive de l'application et la décompresse sur le serveur. `template` écrit un fichier à partir d'un modèle. `notify` prévient un gestionnaire **si la tâche a changé quelque chose**. Les serveurs étant des conteneurs sans gestionnaire de services (`systemd`), supervisor y est démarré par la commande `service` ; `creates` rend cette tâche idempotente : si le fichier existe déjà, supervisor tourne, Ansible ne fait rien.

@@file ini ansible/roles/api/templates/bibliotheque-api.conf.j2@@

Le modèle décrit l'API à **supervisor**, un petit gestionnaire de processus qui la lance et la relance si elle s'arrête. Les `{{ … }}` sont remplacés par les variables : l'adresse de la base, le mot de passe, la version. C'est l'équivalent des variables d'environnement de Compose et de Kubernetes au tome 6.

@@file yaml ansible/roles/api/handlers/main.yml@@

Un **gestionnaire** (*handler*) ne s'exécute qu'à la fin du jeu, une seule fois, et seulement s'il a été notifié : l'API ne redémarre que si l'application ou sa configuration a changé.

## Le rôle `repartiteur`

@@file yaml ansible/roles/repartiteur/tasks/main.yml@@

@@file text ansible/roles/repartiteur/templates/bibliotheque.conf.j2@@

La boucle Jinja2 `{% for serveur in groups['api'] %}` écrit une ligne par serveur du groupe `api` de l'inventaire : le répartiteur connaît toujours **tous** les serveurs, même quand on en ajoute (chapitre 7).

## Déployer

L'application est celle du tome 6, déjà compilée ; on l'emballe dans une archive pour le rôle :

@@cmd ch06/01-emballer@@

@@cmd ch06/02-deployer@@

Les deux jeux s'exécutent l'un après l'autre. Les gestionnaires (*RUNNING HANDLER*) ferment chaque jeu : l'API est redémarrée, nginx rechargé.

@@cmd ch06/03-appeler@@

Les réponses de `/version` alternent entre les deux serveurs : nginx répartit les requêtes à tour de rôle. *Germinal* est enregistré dans l'Oracle créé par Terraform.

@@cmd ch06/04-idempotence@@

Relancé, le déploiement ne change rien, et l'API n'est pas redémarrée : aucune tâche ne l'a notifiée.

<div class="box piege" markdown="1">
Piège : un mot de passe en clair dans le dépôt

`group_vars/all.yml` contient le mot de passe d'Oracle en clair : acceptable pour l'atelier, jamais pour un vrai projet. Ansible fournit **Vault** : `ansible-vault encrypt_string` chiffre une valeur, que l'on colle dans le fichier ; `ansible-playbook --ask-vault-pass` la déchiffre au lancement (non exécuté pour ce livre).
</div>

<div class="box tp" markdown="1">
TP guidé 6 — Déployer

1. Emballez l'application, lancez `site.yml`, puis appelez `/version` plusieurs fois sur `localhost:8088`.
2. Lisez le fichier généré sur le répartiteur : `controle ansible repartiteur -m command -a "cat /etc/nginx/conf.d/bibliotheque.conf"`.
3. Lisez le journal de l'API sur un serveur : `controle ansible infra-api-1 -b -m command -a "tail -n 5 /var/log/bibliotheque-api.log"`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle différence entre une tâche et un gestionnaire ? Quand un gestionnaire s'exécute-t-il ?
2. ★★ Pourquoi la répartition reste-t-elle juste quand on ajoute un serveur, sans modifier le modèle ?
3. ★★ Que contient, après le déploiement, le fichier de configuration de nginx sur le répartiteur ?
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★★ — Un message de maintenance

Ajoutez au rôle `repartiteur` une variable `maintenance` (fausse par défaut). Quand elle est vraie, le modèle de nginx renvoie une page « Bibliothèque en maintenance » au lieu de transmettre les requêtes. Essayez avec `-e maintenance=true`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Rôle : `tasks/`, `handlers/`, `templates/`, `files/` ; `site.yml` associe rôles et groupes.
- `template` + Jinja2 (`{{ variable }}`, `{% for %}`) : des fichiers de configuration calculés.
- `notify` + `handlers` : redémarrer seulement si quelque chose a changé.
- Des secrets : Ansible Vault, jamais en clair dans Git.
</div>

# Projet de synthèse : nouvelle version, troisième serveur {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- livrer une nouvelle version en changeant une variable ;
- ajouter un serveur avec Terraform, puis le configurer avec Ansible ;
- tout détruire proprement.
</div>

<div class="box clair" markdown="1">
En clair

Avec l'infrastructure en code, les changements deviennent des modifications de code, rejouées par les outils : une variable pour la version, un nombre pour les serveurs. Terraform et Ansible ne refont que ce qui a changé.
</div>

## Une nouvelle version

La version affichée par l'API vient de la variable `version` d'Ansible. On la change au lancement, avec `-e` (*extra vars*), qui l'emporte sur `group_vars` :

@@cmd ch07/01-nouvelle-version@@

Seules deux tâches changent sur chaque serveur d'API : la configuration de supervisor (la variable `BIBLIOTHEQUE_VERSION` a changé), et donc le gestionnaire qui redémarre l'API. Java, l'archive et nginx ne bougent pas.

@@cmd ch07/02-verifier-version@@

## Un troisième serveur

On ajoute un serveur en changeant une seule valeur, la variable `serveurs_api` de Terraform :

@@cmd ch07/03-trois-serveurs@@

Le plan ne crée que `api[2]`, le troisième serveur, et remplace l'inventaire, dont le contenu a changé. Terraform n'a pas touché aux autres ressources.

@@cmd ch07/04-configurer-le-troisieme@@

Le nouveau serveur reçoit tout (Java, l'application, supervisor) ; sur les deux autres, rien ne change ; sur le répartiteur, seul le modèle de nginx change, puisque le groupe `api` compte maintenant trois serveurs, et nginx est rechargé.

@@cmd ch07/05-verifier@@

Trois serveurs répondent à tour de rôle, en version 1.1, et tous lisent la même base : *Germinal* est toujours là.

## Tout détruire

@@cmd ch07/06-detruire@@

<div class="box piege" markdown="1">
Piège : Ansible ne défait pas

Retirer une tâche d'un playbook ne **désinstalle** rien : Ansible n'a pas d'état, il ne sait pas ce qu'une ancienne version du playbook avait installé. Pour retirer quelque chose, on écrit une tâche qui décrit son absence (`state: absent`). Terraform, lui, détruit ce qui disparaît de sa configuration, grâce à son état. C'est la différence fondamentale entre les deux outils.
</div>

<div class="box tp" markdown="1">
TP guidé 7 — Le cycle de vie complet

1. Recréez toute l'infrastructure (`terraform apply`) et déployez (`site.yml`).
2. Livrez la version 1.2, puis passez à trois serveurs et configurez le troisième.
3. Revenez à deux serveurs (`-var serveurs_api=2`) : que détruit Terraform ? Relancez `site.yml` : que devient la configuration de nginx ?
4. Détruisez tout.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi seules deux tâches changent-elles lors du passage à la version 1.1 ?
2. ★★ Pourquoi l'inventaire est-il « remplacé » par Terraform lors du passage à trois serveurs ?
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★★ — Une mise à jour sans coupure

Avec trois serveurs, un `site.yml` redémarre l'API partout presque en même temps : le service est coupé quelques secondes. Utilisez le mot-clé `serial: 1` sur le jeu des serveurs d'API, pour les traiter un par un. Que faudrait-il ajouter pour retirer chaque serveur du répartiteur pendant son redémarrage ?
</div>

<div class="box retenir" markdown="1">
À retenir

- Changer une variable, relancer : seul ce qui dépend de la variable change.
- Terraform crée et détruit ce qui change dans sa configuration ; Ansible configure ce qui existe.
- Ansible ne défait pas : décrire l'absence (`state: absent`).
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés marqués d'une commande ont été exécutés comme le reste du livre, et le résultat est la sortie réelle. Les autres sont des réponses rédigées ; celles marquées « non exécuté » décrivent un comportement qui n'a pas été vérifié pour ce livre.

## Chapitre 0

**Exercice 1** — (a) Terraform ; (b) Ansible ; (c) Terraform (une règle de pare-feu ou un port publié fait partie de l'infrastructure) ; (d) Ansible.

**Exercice 2** — Ansible ne s'installe pas sous Windows ; le conteneur fournit un poste de contrôle Linux, sur le même réseau que les serveurs.

**Mini-projet 0** — Réponse personnelle. Le JDK, Maven ou Docker installés sur un serveur relèveraient d'Ansible (paquets, fichiers) ; la machine elle-même, son disque et son accès réseau, de Terraform.

## Chapitre 1

**Exercice 1** — `init` prépare le dossier (télécharge les fournisseurs) ; `plan` calcule et montre les actions, **sans rien changer** ; `apply` les exécute ; `destroy` supprime tout ce que l'état contient.

**Exercice 2** — Le fichier de verrouillage garantit que toute l'équipe utilise les mêmes versions de fournisseurs ; l'état décrit des ressources réelles, change à chaque `apply`, se partage par un stockage dédié et peut contenir des secrets.

**Mini-projet 1** — Le plan annonce `1 to add` : seul le nouveau volume est créé, les deux ressources existantes ne bougent pas (non exécuté).

## Chapitre 2

**Exercice 1** — La valeur par défaut (`default`), un fichier `terraform.tfvars`, l'option `-var` en ligne de commande (et aussi une variable d'environnement `TF_VAR_nom`).

**Exercice 2** — `+` créer, `-` détruire, `~` modifier sur place, `-/+` détruire puis recréer (remplacer).

**Mini-projet 2** — Terraform refuse le plan : `Instance cannot be destroyed`, car la ressource porte `prevent_destroy` (non exécuté).

## Chapitre 3

**Exercice 1** — Par la référence `docker_image.oracle.image_id` dans le conteneur : Terraform en déduit une dépendance, et crée l'image d'abord.

**Exercice 2** — `count.index` est le numéro de l'exemplaire en cours de création (0, 1…) ; `docker_container.api[*].name` est la liste des noms de tous les exemplaires.

**Exercice 3** — `local_sensitive_file` marque le contenu comme sensible : Terraform ne l'affiche pas dans les plans, et crée le fichier avec des droits restreints sur un système qui les gère.

**Mini-projet 3** — Une ressource `docker_container "supervision"` copiée sur le répartiteur (sans `ports`), une ligne `[supervision]` et son nom dans `inventaire.tftpl`, passé à `templatefile`. Le plan crée le conteneur et remplace l'inventaire (non exécuté).

## Chapitre 4

**Exercice 1** — Un accès SSH avec la clé d'Ansible, et Python 3 ; pour les tâches d'administration, `sudo` pour l'utilisateur de connexion. Rien d'autre à installer.

**Exercice 2** — La commande `ping` teste seulement que la machine répond sur le réseau. Le module `ping` d'Ansible teste toute la chaîne : connexion SSH, authentification par la clé, présence de Python.

**Mini-projet 4** — Un fichier `essai.ini` contenant `[premier]` puis `infra-api-1`, et `controle ansible premier -i essai.ini -m ping` (non exécuté).

## Chapitre 5

**Exercice 1** — `ok` : tâche réussie ; `changed` : tâche réussie qui a modifié le serveur ; `failed` : tâche en échec (le jeu s'arrête pour ce serveur).

**Exercice 2** — Appliquer un playbook une ou plusieurs fois donne le même état final, et un second passage ne change rien. On peut le relancer à tout moment pour remettre un serveur en conformité, sans risque.

**Exercice 3** — Ansible simule chaque tâche : rien n'est à changer, puisque Java est déjà installé.

@@cmd ch05/x01-a-blanc@@

**Mini-projet 5** — Une tâche `ansible.builtin.user` avec `name: bibliotheque`, `system: true` et `shell: /usr/sbin/nologin` ; `changed` au premier passage, `ok` au second (non exécuté).

## Chapitre 6

**Exercice 1** — Une tâche s'exécute à chaque passage ; un gestionnaire seulement s'il a été notifié par une tâche qui a changé quelque chose, une seule fois, à la fin du jeu.

**Exercice 2** — Le modèle ne contient pas la liste des serveurs : il la calcule à chaque passage à partir du groupe `api` de l'inventaire, que Terraform tient à jour.

**Exercice 3**

@@cmd ch06/x01-configuration-generee@@

**Mini-projet 6** — Dans le modèle : `{% if maintenance %} location / { return 503 "Bibliothèque en maintenance"; } {% else %} …proxy_pass… {% endif %}`, et `maintenance: false` dans `group_vars/all.yml` (non exécuté).

## Chapitre 7

**Exercice 1** — Seul le modèle de supervisor dépend de la variable `version` : c'est la seule tâche qui change, et elle notifie le gestionnaire de redémarrage. Les autres décrivent un état déjà atteint.

**Exercice 2** — Son contenu, calculé par `templatefile`, change (un nom de plus) ; or le fournisseur `local` ne sait pas modifier un fichier sur place, il le recrée.

**Mini-projet 7** — `serial: 1` traite un serveur après l'autre, et le service reste assuré par les autres. Pour aller plus loin, une tâche déléguée au répartiteur (`delegate_to`) retire le serveur de la configuration de nginx avant le redémarrage, et l'y remet après (non exécuté).

# Aide-mémoire : Terraform et Ansible {.annexe .b}

## Terraform

| Commande | Effet |
|---|---|
| `terraform init` | préparer le dossier, télécharger les fournisseurs |
| `terraform plan` (`-var nom=valeur`) | montrer les actions |
| `terraform apply` (`-auto-approve`) | appliquer |
| `terraform destroy` | tout détruire |
| `terraform output` | afficher les sorties |
| `terraform state list`, `state show ressource` | lire l'état |
| `terraform fmt`, `terraform validate` | mettre en forme, vérifier |

| Écriture HCL | Sens |
|---|---|
| `resource "type" "nom" { … }` | une ressource |
| `variable "v" { default = … }`, `var.v` | une variable |
| `output "o" { value = … }` | une sortie |
| `type.nom.attribut`, `type.nom[*].attribut` | un attribut, celui de chaque exemplaire |
| `count = n`, `count.index` | n exemplaires |
| `"${…}"`, `templatefile(fichier, { … })` | texte calculé |
| `sensitive = true`, `lifecycle { prevent_destroy = true }` | masquer, protéger |

## Le même serveur chez un hébergeur

Chez un hébergeur, seul le fournisseur et le type de ressource changent. Par exemple, pour une machine virtuelle chez AWS (non exécuté pour ce livre) :

```hcl
resource "aws_instance" "api" {
  count         = var.serveurs_api
  ami           = "ami-…"            # l'image Debian 12 de la région
  instance_type = "t3.small"
  key_name      = aws_key_pair.deploy.key_name
  tags          = { Name = "infra-api-${count.index + 1}" }
}
```

## Ansible

| Commande | Effet |
|---|---|
| `ansible groupe -m module -a "args"` | commande ad hoc |
| `ansible-playbook site.yml` | jouer un playbook |
| `--check`, `--limit serveur`, `-e var=valeur` | à blanc, limiter, variable en plus |
| `ansible-vault encrypt_string` | chiffrer un secret |

| Module | Usage |
|---|---|
| `ping`, `setup`, `command` | tester, collecter les faits, lancer une commande |
| `apt` | paquets Debian |
| `file`, `copy`, `unarchive`, `template` | dossiers, fichiers, archives, modèles |
| `user` | utilisateurs |

| Mot-clé de playbook | Sens |
|---|---|
| `hosts`, `become`, `tasks`, `roles` | qui, en root ou non, quoi |
| `notify`, `handlers` | gestionnaires |
| `creates` | ne pas relancer une commande déjà faite |
| `serial` | traiter les serveurs par lots |

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages et documents suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni jeu de données n'en est repris, et toutes les commandes ont été écrites et exécutées pour ce livre.

| Chapitres | Ouvrage |
|---|---|
| 0 à 3, 7 | Yevgeniy Brikman, *Terraform: Up & Running*, 3e édition, O'Reilly — progression du cours : ressources, état, variables, sorties, plans. |
| 0, 4 à 7 | Bas Meijer, Lorin Hochstein, René Moser, *Ansible: Up and Running*, 3e édition (version préliminaire), O'Reilly — inventaires, playbooks, rôles, modèles, gestionnaires. |
| 0 à 3 | Documentation de Terraform et du fournisseur `kreuzwerker/docker` — https://developer.hashicorp.com/terraform/docs et https://registry.terraform.io/providers/kreuzwerker/docker/latest/docs |
| 4 à 7 | Documentation d'Ansible — https://docs.ansible.com/ |
| 3, 6 | Les tomes précédents de la série : *SQL et Oracle* (la base), *Docker et Kubernetes* (l'API et son image), *Git et IntelliJ IDEA* (versionner). |
