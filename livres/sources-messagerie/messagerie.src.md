% Messagerie et événements
<style>
/* propre au tome Messagerie : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.4pt; line-height: 1.25; }
/* le code très long (annexes A et B) se coupe au lieu d'élargir la page, ce qui réduirait tout le livre */
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Messagerie<br>et événements</div>
  <div class="s">Événements Spring, Apache Kafka, sujets et partitions,<br>producteurs et consommateurs, groupes, erreurs et lettres mortes, tests, tâches planifiées</div>
  <div class="rule"></div>
  <div class="m">Apache Kafka 4.4 · Spring Boot 4.2 · Spring for Apache Kafka · Java 17 · Docker Desktop<br>Projet fil rouge : la bibliothèque du tome <em>Spring Boot</em> prévient ses membres, par messages</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le onzième de la série. Au tome 10, l'API de la bibliothèque, écrite en **Spring Boot**, faisait tout elle-même, dans une seule application. Ici, elle **publie ce qui se passe** (un emprunt, un retour, un retard) sous forme de messages, et une seconde application, les **notifications**, les lit pour prévenir les membres. Entre les deux : **Apache Kafka**, le courtier de messages le plus répandu.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Chaque résultat a été obtenu, pas imaginé

Toutes les commandes de ce livre ont été exécutées dans Git Bash, sous Windows 11, avec Java 17 et Docker Desktop, dans l'ordre des chapitres. Chaque bloc **Résultat** est la sortie réelle, copiée par programme. Les chapitres se suivent : Kafka garde ses messages d'un chapitre à l'autre, et les positions (*offsets*) affichées en tiennent compte.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir lu

Le tome *Spring Boot* (beans, configuration, Spring Data JPA, tests avec Testcontainers, Actuator) : ce livre reprend son application. Docker Desktop doit être installé (tome *Docker et Kubernetes*) : Oracle et Kafka y tournent.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Les bases</p>
<p><span class="n">0</span>L'atelier : pourquoi des messages, et un courtier Kafka</p>
<p><span class="n">1</span>Les événements dans l'application</p>
<p><span class="n">2</span>Kafka à la main : sujets, partitions, positions, groupes</p>
<p class="tp-part">Deux applications</p>
<p><span class="n">3</span>Publier : la bibliothèque écrit dans Kafka</p>
<p><span class="n">4</span>Consommer : l'application des notifications</p>
<p><span class="n">5</span>Quand un message pose problème : nouvelles tentatives et lettres mortes</p>
<p class="tp-part">Qualité et synthèse</p>
<p><span class="n">6</span>Les tests, avec un vrai Kafka</p>
<p><span class="n">7</span>Projet de synthèse : les rappels de retard</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : commandes, annotations et propriétés</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

L'API du tome 10 : livres, membres, emprunts (un livre ne s'emprunte qu'une fois à la fois, trois emprunts au plus, 21 jours, 0,50 € par jour de retard). On lui ajoute trois **messages** : `EMPRUNT`, `RETOUR` et `RETARD`. Une seconde application, `notifications`, les lit et écrit au membre (« vous avez emprunté « Candide », à rendre le 22 décembre »). Le code complet est dans `code/bibliotheque-messagerie` :

| Dossier | Contenu |
|---|---|
| `compose.yaml` | Oracle (comme au tome 10) et un courtier Kafka |
| `bibliotheque/` | l'API du tome 10, qui publie ses messages |
| `notifications/` | la nouvelle application, qui les lit |
| `outils.sh` | les raccourcis des commandes du livre |
| `chapitres/` | les commandes de chaque chapitre ; `sorties/` : leurs résultats |

</section>

# L'atelier : pourquoi des messages, et un courtier Kafka {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre ce qu'un message apporte par rapport à un appel direct ;
- connaître le vocabulaire de Kafka : courtier, sujet, partition, position, producteur, consommateur, groupe ;
- démarrer un courtier Kafka avec Docker Compose ;
- se servir des outils en ligne de commande de Kafka.
</div>

<div class="box clair" markdown="1">
En clair

Au lieu d'appeler directement l'application des notifications (« préviens Awa »), la bibliothèque **dépose un message** dans une boîte commune (« Awa a emprunté Candide »). Les notifications viennent le chercher quand elles peuvent. Si elles sont arrêtées, le message attend. Si demain une troisième application veut savoir qui emprunte quoi, elle lit la même boîte, sans rien changer à la bibliothèque. Cette boîte commune, c'est le **courtier** (*broker*) : ici, Apache Kafka.
</div>

## Appeler ou publier

| | Appel direct (REST) | Message (Kafka) |
|---|---|---|
| L'émetteur connaît le destinataire | oui : son adresse | non : seulement le sujet |
| Le destinataire doit être démarré | oui, sinon erreur | non : le message attend |
| L'émetteur attend la réponse | oui | non |
| Ajouter un destinataire | modifier l'émetteur | lancer un nouveau lecteur |
| Ce qu'on perd | — | la réponse immédiate, et la simplicité |

Le message convient quand l'émetteur n'a pas besoin de la réponse pour continuer : « un emprunt a eu lieu » est un **fait**, que d'autres peuvent apprendre plus tard. Une question (« ce livre est-il disponible ? ») reste un appel direct.

## Le vocabulaire de Kafka

| Terme | Anglais | Ce que c'est |
|---|---|---|
| courtier | *broker* | le serveur Kafka, qui garde les messages |
| sujet | *topic* | une file de messages, désignée par un nom : `bibliotheque.emprunts` |
| partition | *partition* | un sujet est découpé en partitions, lues en parallèle |
| position | *offset* | le numéro d'un message dans sa partition : 0, 1, 2... |
| clé | *key* | facultative ; même clé ⇒ même partition |
| producteur | *producer* | celui qui écrit dans un sujet |
| consommateur | *consumer* | celui qui lit un sujet |
| groupe | *consumer group* | des consommateurs qui se partagent les partitions d'un sujet |

Deux différences avec une file d'attente ordinaire. Un message lu **n'est pas effacé** : Kafka le garde (sept jours par défaut), et chaque groupe retient seulement **où il en est**, partition par partition. Et l'ordre n'est garanti **qu'à l'intérieur d'une partition**.

## Le courtier dans Docker

Le fichier `compose.yaml` du tome 10 contenait Oracle ; on y ajoute Kafka :

@@frag yaml compose.yaml|  kafka:|EOF@@

L'image officielle `apache/kafka` démarre un courtier complet, en mode **KRaft** : Kafka gère lui-même ses métadonnées, sans le logiciel ZooKeeper qu'il fallait installer à côté avant ; depuis Kafka 4, ZooKeeper n'est plus pris en charge. Pour les commandes du livre, un raccourci de `outils.sh` lance les outils de Kafka **dans** le conteneur :

@@frag bash outils.sh|# kafka OUTIL|# attendre URL@@

@@cmd ch00/01-kafka@@

`--wait` attend que la sonde (*healthcheck*) réponde : le courtier est prêt. Oracle n'est pas démarré : on a nommé le seul service `kafka`. Au tome 10, c'est l'application qui démarrait Oracle ; le chapitre 1 montre ce que change ce Kafka déjà lancé.

<div class="box piege" markdown="1">
Piège : des chemins Windows dans le conteneur

Sans `MSYS_NO_PATHCONV=1`, Git Bash prend `/opt/kafka/bin/kafka-topics.sh` pour un chemin de Windows et le transforme (`C:/Program Files/Git/opt/...`) avant de le passer à Docker : le conteneur ne trouve pas l'outil. La variable coupe cette conversion, pour cette commande seulement.
</div>

<div class="box tp" markdown="1">
TP guidé 0 — L'atelier

1. Dans `code/bibliotheque-messagerie`, lancez `docker compose up -d --wait kafka`.
2. Chargez les raccourcis : `source outils.sh`, puis `kafka topics --version`.
3. Lisez le journal du courtier : `docker compose logs kafka | tail`. Cherchez « Kafka Server started ».
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ La bibliothèque envoie « Awa a emprunté Candide » alors que les notifications sont arrêtées. Que devient le message ?
2. ★ Classez en « appel direct » ou « message » : vérifier qu'un livre est disponible ; prévenir la comptabilité qu'une pénalité est due ; afficher le catalogue.
3. ★★ Un sujet a 3 partitions. Peut-on garantir que tous les messages du sujet sont lus dans l'ordre où ils ont été écrits ? Et ceux d'un même membre ?
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — La carte des échanges

Dessinez (sur papier ou en UML, tome *UML*) les deux applications, le courtier et le sujet. Pour chacun des trois messages (`EMPRUNT`, `RETOUR`, `RETARD`), indiquez qui l'écrit, qui le lit, et ce que voit le membre.
</div>

<div class="box retenir" markdown="1">
À retenir

- Un message annonce un fait ; l'émetteur n'attend pas, et ne connaît pas ses lecteurs.
- Kafka range les messages dans des **sujets**, découpés en **partitions** ; chaque message a une **position**.
- Les messages lus restent dans Kafka ; chaque **groupe** retient où il en est.
- Un courtier de développement : une image `apache/kafka`, mode KRaft, dans `compose.yaml`.
</div>

# Les événements dans l'application {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- publier un événement avec `ApplicationEventPublisher` ;
- distinguer les trois façons de l'écouter : synchrone, asynchrone, après validation ;
- lire dans le journal sur quel fil d'exécution tourne chaque écouteur ;
- choisir le bon écouteur selon ce qu'il fait.
</div>

<div class="box clair" markdown="1">
En clair

Avant Kafka, il y a plus simple : les **événements de Spring**, à l'intérieur d'une seule application. Le service annonce « un emprunt a eu lieu » ; les classes que cela intéresse l'écoutent. Le tome 10 en avait un exemple (le journal des emprunts). On en ajoute deux, pour voir que le **moment** où un écouteur est appelé change tout.
</div>

## Un événement : un record

@@frag java bibliotheque/src/main/java/fr/exemple/bibliotheque/emprunt/EmpruntEffectue.java|/** Événement|EOF@@

Le service publie l'événement juste après avoir enregistré l'emprunt, dans sa transaction :

@@frag java bibliotheque/src/main/java/fr/exemple/bibliotheque/emprunt/ServiceEmprunt.java|@Transactional\n    public Emprunt emprunter|@Transactional\n    public Emprunt rendre@@

## Trois écouteurs, trois moments

Le premier est **synchrone** : `publishEvent` l'appelle tout de suite, sur le même fil, et attend qu'il ait fini.

@@frag java bibliotheque/src/main/java/fr/exemple/bibliotheque/emprunt/AuditEmprunts.java|/**|EOF@@

Le deuxième est **asynchrone** : `@Async` le fait tourner sur un autre fil, et le service n'attend pas. Il faut l'autoriser une fois, sur la classe principale :

@@frag java bibliotheque/src/main/java/fr/exemple/bibliotheque/BibliothequeSpringApplication.java|@SpringBootApplication|@ConfigurationPropertiesScan@@

@@frag java bibliotheque/src/main/java/fr/exemple/bibliotheque/emprunt/AccuseReception.java|/**|EOF@@

Le troisième est celui du tome 10 : `@TransactionalEventListener` attend la **validation** (*commit*) de la transaction.

@@frag java bibliotheque/src/main/java/fr/exemple/bibliotheque/emprunt/JournalEmprunts.java|    @TransactionalEventListener|EOF@@

Le format du journal affiche maintenant le **fil d'exécution** entre crochets :

```properties
logging.pattern.console=%d{HH:mm:ss.SSS} %-5level [%15.15thread] %logger{20} : %msg%n
```

## Démarrer et emprunter

Lançons l'application comme au tome 10 :

@@cmd ch01/01-demarrer-erreur@@

<div class="box piege" markdown="1">
Piège : un service déjà lancé, et Oracle ne démarre pas

Avec `lifecycle-management=start-only`, Spring Boot ne lance `docker compose up` que si **aucun** service du fichier ne tourne. Kafka tourne depuis le chapitre 0 : Spring Boot conclut que l'atelier est déjà démarré (« *skipping startup* »), ne démarre pas Oracle, et ne trouve donc aucune base à laquelle se connecter. La règle de ce livre : démarrer **tout** `compose.yaml` d'abord, puis l'application.
</div>

`docker compose up -d --wait`, sans nom de service, démarre Oracle (environ deux minutes la première fois) et attend sa sonde. Le raccourci `demarrer_bibliotheque` lance ensuite `./mvnw spring-boot:run` en arrière-plan et attend que l'application soit prête ; son journal est dans `bibliotheque.log`. La date du jour est fixée au 1er décembre 2026, comme au tome 10 :

@@cmd ch01/02-demarrer@@

Cette fois, Spring Boot trouve les services lancés, et lit dans `compose.yaml` comment se connecter à Oracle. Awa (membre 1) emprunte *L'Étranger* :

@@cmd ch01/03-emprunt@@

Lisez les crochets (le format n'en garde que les 15 derniers caractères : `nio-8080-exec-2` est le fil `http-nio-8080-exec-2` de Tomcat) :

| Écouteur | Fil | Transaction | Conséquence |
|---|---|---|---|
| `AuditEmprunts` | `http-nio-8080-exec-…`, celui de la requête | en cours | une exception annulerait l'emprunt ; la réponse attend |
| `AccuseReception` | `task-1`, un autre fil | aucune | la réponse n'attend pas ; mais l'emprunt n'est peut-être pas encore validé |
| `JournalEmprunts` | celui de la requête | validée | appelé seulement si l'emprunt est enregistré |

<div class="box piege" markdown="1">
Piège : l'écouteur asynchrone qui lit trop tôt

`AccuseReception` tourne pendant que la transaction de l'emprunt est peut-être encore ouverte. S'il relisait l'emprunt en base, il pourrait ne pas le trouver ; et si l'emprunt échouait ensuite, l'accusé de réception serait parti quand même. Pour tout ce qui sort de l'application (un courriel, un message Kafka), on attend la validation : `@TransactionalEventListener`, éventuellement combiné avec `@Async`.
</div>

## Pourquoi pas seulement des événements Spring ?

Les événements de Spring restent **dans la mémoire** de l'application : si elle s'arrête, ceux qui n'ont pas été traités sont perdus, et une autre application ne peut pas les écouter. C'est ce que Kafka va ajouter : des événements **gardés sur disque**, lisibles par d'autres applications. Le service, lui, ne changera pas : il continuera à publier ses événements Spring, et un écouteur de plus les recopiera dans Kafka (chapitre 3).

<div class="box tp" markdown="1">
TP guidé 1 — Le fil de chaque écouteur

1. Démarrez l'atelier (`docker compose up -d --wait`), puis l'application (`demarrer_bibliotheque --bibliotheque.aujourdhui=2026-12-01`).
2. Empruntez *L'Étranger* pour le membre 1, puis une seconde fois : la seconde demande reçoit 409.
3. Dans `bibliotheque.log`, comptez les lignes « audit », « accusé » et « journal » de chaque demande. Expliquez la différence.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quel écouteur est appelé pour un emprunt refusé (409) : l'audit, l'accusé de réception, le journal ?
2. ★ Que se passe-t-il si `AuditEmprunts` lève une exception ?
3. ★★ Retirez `@EnableAsync` de la classe principale. Sur quel fil tourne alors `AccuseReception` ?
4. ★★★ Écrivez un écouteur `@Async @TransactionalEventListener` : sur quel fil tourne-t-il, et à quel moment ?
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★★ — L'événement du retour

`ServiceEmprunt.rendre` publie déjà `RetourEffectue` (le chapitre 3 s'en sert). Écrivez un écouteur qui, après validation, écrit au journal « retour de *titre* avec *n* jours de retard », seulement quand il y a du retard.
</div>

<div class="box retenir" markdown="1">
À retenir

- `ApplicationEventPublisher.publishEvent(objet)` publie ; l'événement est un simple record.
- `@EventListener` : synchrone, même fil, même transaction.
- `@Async` (avec `@EnableAsync`) : un autre fil, pas de transaction, l'émetteur n'attend pas.
- `@TransactionalEventListener` : après la validation ; c'est le bon moment pour prévenir l'extérieur.
- Les événements Spring restent en mémoire, dans une seule application.
- Spring Boot ne démarre `compose.yaml` que si aucun de ses services ne tourne : démarrez tout l'atelier avant l'application.
</div>

# Kafka à la main : sujets, partitions, positions, groupes {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lister et décrire les sujets ;
- écrire et lire des messages avec les outils de la console ;
- voir l'effet d'une clé sur le choix de la partition ;
- suivre un groupe de consommateurs : positions, retard (*lag*), retour en arrière.
</div>

<div class="box clair" markdown="1">
En clair

Avant d'écrire du Java, on manipule Kafka à la main, comme on a manipulé Oracle avec SQL\*Plus. Deux outils suffisent : un **producteur** qui envoie des lignes de texte, un **consommateur** qui les affiche. Kafka ne regarde pas le contenu des messages : pour lui, ce sont des octets.
</div>

## Les sujets

Au démarrage, la bibliothèque a créé son sujet (on verra comment au chapitre 3) :

@@cmd ch02/01-sujets@@

Un seul sujet pour l'instant. `bibliotheque.emprunts` a trois partitions, et une seule copie (`ReplicationFactor: 1`), car il n'y a qu'un courtier. En production, on en fait tourner au moins trois, et chaque partition est copiée sur trois d'entre eux : la panne d'un courtier ne perd rien.

## Écrire et lire

Un sujet d'essai à deux partitions, trois messages avec une **clé** (le texte avant `:`), puis la lecture depuis le début :

@@cmd ch02/02-ecrire-lire@@

Les deux messages de la clé `awa` sont dans la **même partition**, aux positions 0 et 1 : Kafka choisit la partition en calculant une empreinte (*hash*) de la clé. `moussa` est tombé dans l'autre. Avec d'autres clés, deux membres peuvent aussi partager une partition : la répartition dépend seulement de l'empreinte (`koffi`, essayé d'abord, tombait avec `awa` dans la partition 0). Le consommateur lit les partitions l'une après l'autre : l'ordre d'écriture n'est garanti qu'à l'intérieur de chacune.

<div class="box piege" markdown="1">
Piège : un lecteur qui ne lit rien

La première version de ce chapitre limitait la lecture à cinq secondes (`--timeout-ms 5000`) : le consommateur s'arrêtait avant d'avoir rejoint son groupe, sans rien afficher. `--max-messages 3` le fait s'arrêter dès qu'il a lu trois messages, quel que soit le temps nécessaire.
</div>

## Les groupes et leurs positions

Un consommateur qui donne un nom de groupe (`--group lecteurs`) fait **retenir sa position** par Kafka. On lit les trois messages, puis on en écrit un quatrième, sans le lire :

@@cmd ch02/03-groupe@@

Kafka range ces positions dans un sujet interne, `__consumer_offsets`, créé à la première lecture d'un groupe (`kafka topics --list` le montre maintenant). `describe` donne, pour chaque partition, la position du groupe (`CURRENT-OFFSET`), la fin de la partition (`LOG-END-OFFSET`) et leur différence, le **retard** (`LAG`) : un message attend le groupe `lecteurs` dans une partition. `--reset-offsets --to-earliest` ramène le groupe au début : il relira tout. C'est ainsi qu'on rejoue des messages, par exemple après avoir corrigé un programme (chapitre 4). `--execute` est obligatoire : sans lui, Kafka affiche seulement ce qu'il ferait.

<div class="box tp" markdown="1">
TP guidé 2 — Deux lecteurs du même groupe

1. Ouvrez deux terminaux. Dans chacun : `source outils.sh` puis `kafka console-consumer --topic essais --group duo --formatter-property print.partition=true` (sans `-T`, il reste ouvert).
2. Dans un troisième, écrivez des messages avec les clés `awa` et `moussa`.
3. Observez : chaque lecteur reçoit les messages d'une seule partition. Arrêtez l'un des deux (Ctrl+C) et écrivez encore : l'autre reçoit tout.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle commande affiche les sujets du courtier ?
2. ★ Le groupe `lecteurs` a un retard de 3 sur une partition. Que cela signifie-t-il ?
3. ★★ On écrit dix messages sans clé dans `essais`. Dans quelles partitions vont-ils ?
4. ★★★ Remettez le groupe `lecteurs` à la position 1 de la partition 0 seulement (`--reset-offsets --to-offset 1 --topic essais:0`), puis décrivez le groupe.
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — Le registre des visites

Créez un sujet `visites` à trois partitions. Écrivez une dizaine de messages « membre:livre consulté » pour trois membres. Lisez le sujet avec deux groupes différents : chacun reçoit tous les messages. Lisez-le avec deux lecteurs d'un même groupe : ils se les partagent.
</div>

<div class="box retenir" markdown="1">
À retenir

- `kafka-topics` : `--list`, `--describe`, `--create --partitions N`.
- `kafka-console-producer` écrit, `kafka-console-consumer` lit ; `--from-beginning` relit tout.
- Même clé ⇒ même partition ⇒ ordre garanti.
- Un groupe garde sa position par partition ; `LAG` = ce qu'il lui reste à lire.
- `kafka-consumer-groups --reset-offsets ... --execute` fait revenir un groupe en arrière.
</div>

# Publier : la bibliothèque écrit dans Kafka {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- ajouter Kafka à une application Spring Boot ;
- créer un sujet au démarrage ;
- définir le format des messages : un contrat en JSON ;
- envoyer avec `KafkaTemplate`, après la validation de la transaction.
</div>

<div class="box clair" markdown="1">
En clair

La bibliothèque publie déjà des événements Spring. Il suffit d'un écouteur de plus, qui recopie chaque événement dans Kafka. Le service des emprunts ne sait pas que Kafka existe.
</div>

## La dépendance et la configuration

Un starter :

@@frag xml bibliotheque/pom.xml|<dependency>\n<groupId>org.springframework.boot\n<artifactId>spring-boot-starter-kafka</artifactId>|<!-- en développement@@

et l'adresse du courtier, avec la façon d'écrire la clé et la valeur :

@@frag properties bibliotheque/src/main/resources/application.properties|# --- Kafka|EOF@@

Spring Boot fabrique alors un `KafkaTemplate`, l'objet qui envoie les messages. Il fabrique aussi un `KafkaAdmin`, qui crée au démarrage les sujets déclarés comme beans :

@@frag java bibliotheque/src/main/java/fr/exemple/bibliotheque/commun/KafkaConfiguration.java|/** Le sujet|EOF@@

## Le contrat : le message en JSON

Le message n'est pas l'événement Spring : c'est ce que les **autres** applications verront. Un record à part, avec un champ `type` :

@@frag java bibliotheque/src/main/java/fr/exemple/bibliotheque/emprunt/MessageEmprunt.java|/**|EOF@@

<div class="box piege" markdown="1">
Piège : le nom de la classe Java dans le message

Par défaut, le sérialiseur JSON de Spring ajoute au message un en-tête `__TypeId__` qui contient le nom complet de la classe : `fr.exemple.bibliotheque.emprunt.MessageEmprunt`. Un lecteur Spring s'en sert pour recréer l'objet, et il échoue si cette classe n'existe pas chez lui : les deux applications seraient liées par leur code. `spring.json.add.type.headers=false` retire l'en-tête : le seul contrat est le JSON.
</div>

## L'écouteur qui publie

@@frag java bibliotheque/src/main/java/fr/exemple/bibliotheque/emprunt/PublicationKafka.java|/**|EOF@@

Trois choses à remarquer :

- `@TransactionalEventListener` : le message ne part que si l'emprunt est **validé** en base. Un emprunt refusé n'envoie rien.
- La **clé** est le numéro du membre : les messages d'un même membre sont dans la même partition, donc lus dans l'ordre (son emprunt avant son retour).
- `send` ne bloque pas. Il rend un `CompletableFuture` ; `whenComplete` est appelé quand le courtier a répondu, avec la partition et la position du message.

## Un retour, et ce qu'il y a dans le sujet

Koffi rend *Germinal* (emprunt n° 1), en retard depuis le 23 novembre :

@@cmd ch03/01-retour@@

Deux messages : l'application lancée au chapitre 1 contenait déjà cet écouteur, et l'emprunt de *L'Étranger* a été publié lui aussi. Awa (clé `1`) est dans la partition 0, Koffi (clé `2`) dans la partition 2. Lisons le sujet avec l'outil de la console :

@@cmd ch03/02-lire@@

Le JSON, tel que les autres applications le recevront ; la clé est le numéro du membre.

<div class="box piege" markdown="1">
Piège : la base et Kafka ne sont pas une seule transaction

Le message part **après** la validation. Si Kafka est injoignable à ce moment-là, l'emprunt est enregistré mais le message est perdu : `whenComplete` reçoit l'erreur et l'écrit au journal, rien de plus. Pour ne jamais perdre un message, on l'écrit dans une table de la base, dans la même transaction que l'emprunt, et un programme à part l'envoie ensuite (le modèle de la **boîte d'envoi**, *transactional outbox*). C'est au-delà de ce livre ; retenez que « enregistrer puis publier » a cette faiblesse.
</div>

<div class="box tp" markdown="1">
TP guidé 3 — Suivre ses messages

1. Empruntez *Candide* pour le membre 2. Dans `bibliotheque.log`, notez la partition et la position du message.
2. Rendez ce livre (`POST /emprunts/{id}/retour`) : le message `RETOUR` va-t-il dans la même partition ? Pourquoi ?
3. Lisez le sujet avec `kafka console-consumer ... --formatter-property print.offset=true`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quel bean Spring Boot fournit-il pour envoyer des messages ? Et pour créer les sujets ?
2. ★ Pourquoi la clé est-elle le numéro du membre, et pas le numéro de l'emprunt ?
3. ★★ Que contiendrait le message si `spring.json.add.type.headers` restait à `true` ? Qui en souffrirait ?
4. ★★★ Remplacez `@TransactionalEventListener` par `@EventListener` dans `PublicationKafka`, puis empruntez un livre déjà emprunté : un message part-il ?
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★ — Le message d'inscription

À chaque inscription d'un membre, publiez un message `{"type": "INSCRIPTION", "idMembre": ..., "nom": ...}` dans un nouveau sujet `bibliotheque.membres` (une partition). Un événement Spring `MembreInscrit`, publié par le service des membres, et un écouteur après validation.
</div>

<div class="box retenir" markdown="1">
À retenir

- `spring-boot-starter-kafka` ; `spring.kafka.bootstrap-servers` ; sérialiseurs de clé et de valeur.
- Un bean `NewTopic` (`TopicBuilder`) crée le sujet au démarrage s'il n'existe pas.
- Le message est un contrat JSON, distinct des classes internes ; pas d'en-tête de type.
- `KafkaTemplate.send(sujet, clé, valeur)` est asynchrone : le résultat arrive dans `whenComplete`.
- Publier après la validation : `@TransactionalEventListener`.
</div>

# Consommer : l'application des notifications {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- créer une seconde application avec Spring Initializr ;
- lire un sujet avec `@KafkaListener` ;
- convertir le JSON en objet sans partager de code ;
- lancer deux instances et voir les partitions se répartir ;
- relire des messages déjà traités.
</div>

<div class="box clair" markdown="1">
En clair

Les notifications sont une application à part : leur propre projet, leur propre port (8081), leur propre cycle de vie. Elles ne connaissent ni la base de la bibliothèque, ni son code. Elles lisent le sujet `bibliotheque.emprunts`, et écrivent un texte au membre. Dans ce livre, « écrire au membre » veut dire : garder le texte en mémoire et l'afficher sur `GET /notifications`.
</div>

## Le projet

Spring Initializr, avec les dépendances *Spring for Apache Kafka*, *Spring Web*, *Spring Boot Actuator* et *Testcontainers* :

```bash
curl -s https://start.spring.io/starter.zip -d type=maven-project -d bootVersion=4.2.0 \
     -d javaVersion=17 -d groupId=fr.exemple -d artifactId=notifications -d name=notifications \
     -d packageName=fr.exemple.notifications -d dependencies=kafka,web,actuator,testcontainers \
     -o notifications.zip
```

La configuration : le port, le courtier, et ce qu'on fait la première fois.

@@file properties notifications/src/main/resources/application.properties@@

`auto-offset-reset=earliest` : un groupe qui n'a **aucune position** enregistrée commence au début du sujet. Sans cette ligne (`latest`, la valeur par défaut), il ne lirait que les messages arrivés après son premier démarrage, et les deux messages des chapitres précédents seraient ignorés.

## Le message, côté lecteur

Une **copie** du contrat, dans le paquet des notifications :

@@frag java notifications/src/main/java/fr/exemple/notifications/EvenementEmprunt.java|/**|EOF@@

Les noms des champs sont ceux du JSON. Si la bibliothèque ajoute un champ, ce record l'ignore ; si elle en renomme un, il vaudra `null` ici. Le contrat se change donc avec précaution, et en prévenant les lecteurs.

## L'écouteur

@@frag java notifications/src/main/java/fr/exemple/notifications/Notificateur.java|/**|EOF@@

`@KafkaListener` crée un consommateur du groupe `notifications`, et appelle la méthode pour chaque message. Le paramètre `EvenementEmprunt` est rempli à partir du texte JSON par le convertisseur, déclaré comme bean :

@@frag java notifications/src/main/java/fr/exemple/notifications/KafkaConfiguration.java|    /** Le texte JSON|    /** Le sujet des messages@@

`@Header` donne accès aux informations de Kafka : ici, la partition et la position du message.

## Première instance

@@cmd ch04/01-notifications@@

L'instance a reçu les trois partitions, puis a lu les deux messages qui l'attendaient : l'emprunt d'Awa et le retour de Koffi.

## Deux instances, un groupe

Une seconde instance, sur le port 8082, rejoint le même groupe. Kafka **répartit** à nouveau les partitions (*rebalance*) :

@@cmd ch04/02-deux-instances@@

Chaque partition n'est lue que par une instance du groupe. Une troisième instance aurait une partition ; une quatrième n'en aurait aucune, et attendrait. Le nombre de partitions est donc la limite du parallélisme d'un groupe.

Inscrivons Fatou (membre 3), puis trois emprunts pour trois membres différents :

@@cmd ch04/03-repartition@@

Chaque message est allé à l'instance qui possède la partition de son membre : Koffi (2) et Fatou (3) partagent la partition 2, lue par 8081 ; Awa (1) est dans la partition 0, lue par 8082. Le groupe est à jour :

@@cmd ch04/04-groupe@@

Aucun des trois membres n'a sa clé dans la partition 1 : elle est vide, et le groupe n'y a aucune position (`-`). Avec trois membres seulement, la répartition est inégale ; avec des milliers, elle s'équilibre.

## Relire

On arrête les deux instances, on ramène le groupe au début, et on relance une seule instance :

@@cmd ch04/05-rejouer@@

Les notifications ont été **envoyées une seconde fois**. C'est utile après une correction (un message mal formulé, une adresse fausse), mais il faut s'en souvenir : un lecteur Kafka doit supporter de recevoir deux fois le même message. On dit qu'il doit être **idempotent** : en mémorisant les numéros déjà traités, par exemple.

<div class="box piege" markdown="1">
Piège : on ne déplace pas un groupe actif

`--reset-offsets` refuse de modifier les positions d'un groupe dont des membres sont connectés : ils sont en train de les faire avancer. C'est pourquoi les deux instances sont arrêtées d'abord (exercice : essayez sans les arrêter, et lisez le refus).
</div>

<div class="box tp" markdown="1">
TP guidé 4 — Panne d'une instance

1. Lancez deux instances (8081 et 8082) et notez leurs partitions.
2. Arrêtez celle de 8082 (`arreter 8082`). Dans le journal de 8081, cherchez « partitions assigned » : elle a repris toutes les partitions.
3. Empruntez un livre : 8081 envoie la notification, quel que soit le membre.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que fait `auto-offset-reset=earliest` pour un groupe qui a déjà une position ?
2. ★ Le sujet a trois partitions. Combien d'instances du groupe `notifications` peuvent travailler en même temps ?
3. ★★ Lancez une instance avec `--spring.kafka.consumer.group-id=archives` et un autre `groupId` dans l'annotation : reçoit-elle les messages déjà lus par `notifications` ? Pourquoi ?
4. ★★★ Rendez le `Notificateur` idempotent : un même `type` et `idEmprunt` ne produit qu'une notification.
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Les statistiques

Une troisième application, `statistiques` (port 8083), lit le même sujet dans son propre groupe et compte les emprunts par titre : `GET /statistiques` rend `{"Candide": 2, ...}`. La bibliothèque ne change pas.
</div>

<div class="box retenir" markdown="1">
À retenir

- `@KafkaListener(topics = ..., groupId = ...)` : une méthode appelée pour chaque message.
- Le JSON devient un objet grâce à `StringJacksonJsonMessageConverter` ; le lecteur a sa propre copie du contrat.
- Les instances d'un groupe se partagent les partitions ; deux groupes reçoivent chacun tout.
- `auto-offset-reset` ne sert qu'au premier démarrage d'un groupe.
- Rejouer est possible : un lecteur doit supporter les doublons.
</div>

# Quand un message pose problème : nouvelles tentatives et lettres mortes {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre pourquoi un message en erreur peut bloquer toute une partition ;
- configurer de nouvelles tentatives ;
- écarter un message dans un sujet d'erreurs (« lettres mortes ») ;
- vérifier que la lecture continue.
</div>

<div class="box clair" markdown="1">
En clair

Un lecteur Kafka lit une partition **dans l'ordre**. S'il ne peut pas traiter un message et le retente indéfiniment, les messages suivants de la partition attendent derrière lui. Il faut donc décider : réessayer un peu (une base momentanément indisponible), puis **mettre le message de côté** et passer au suivant. Le sujet où l'on met les messages de côté s'appelle un sujet de **lettres mortes** (*dead letter topic*).
</div>

## La stratégie d'erreur

@@frag java notifications/src/main/java/fr/exemple/notifications/KafkaConfiguration.java|    /** Le sujet des messages|EOF@@

`DefaultErrorHandler` est le gestionnaire d'erreurs de Spring for Apache Kafka. On lui donne :

- un **délai entre les tentatives** : `FixedBackOff(1000L, 2)`, deux nouvelles tentatives à une seconde d'intervalle ;
- un **récupérateur** appelé quand elles sont épuisées : `DeadLetterPublishingRecoverer` recopie le message dans le sujet des erreurs, avec des en-têtes qui décrivent l'exception. La lambda choisit le sujet, et écrit une ligne au journal.

Spring Boot remarque ce bean et l'attache à tous les `@KafkaListener` de l'application.

## Un message illisible

Quelqu'un écrit dans le sujet un texte qui n'est pas du JSON :

@@cmd ch05/01-illisible@@

Pas de nouvelle tentative : une erreur de lecture du JSON (`StreamReadException`, de Jackson) ne se corrigera pas en attendant, et Spring l'écarte tout de suite. Un tel message s'appelle une **pilule empoisonnée** (*poison pill*).

## Un type inconnu

Un message bien formé, mais d'un type que le `Notificateur` ne connaît pas (`PRET`) : le `switch` lève `IllegalArgumentException`.

@@cmd ch05/02-type-inconnu@@

Cette fois, deux nouvelles tentatives (« *Record in retry* »), puis le message est écarté. Les deux messages sont dans le sujet des erreurs :

@@cmd ch05/03-sujet-erreurs@@

Et la lecture continue : un nouvel emprunt, pour Fatou, est bien notifié.

@@cmd ch05/04-la-suite@@

<div class="box piege" markdown="1">
Piège : le sujet des erreurs qu'on ne lit jamais

Un sujet de lettres mortes n'est utile que si quelqu'un le lit. Sans surveillance, les erreurs s'y accumulent en silence, et des membres ne sont jamais prévenus. En production, on suit son nombre de messages (une alerte dès qu'il augmente), on corrige la cause, puis on renvoie les messages dans le sujet principal.
</div>

<div class="box tp" markdown="1">
TP guidé 5 — Lire les en-têtes d'une erreur

1. Lisez le sujet des erreurs avec `--formatter-property print.headers=true`.
2. Repérez les en-têtes `kafka_dlt-exception-message` et `kafka_dlt-original-offset`.
3. Retrouvez, dans le sujet principal, le message d'origine à cette position.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi ne pas retenter indéfiniment un message en erreur ?
2. ★ Combien de fois le `Notificateur` a-t-il été appelé pour le message de type `PRET` ?
3. ★★ Remplacez `FixedBackOff(1000L, 2)` par `ExponentialBackOff` : 1 s, puis 2 s, puis 4 s, au plus 3 tentatives. Écrivez le code.
4. ★★★ Faites en sorte qu'un type inconnu soit écarté **sans** nouvelle tentative, comme un message illisible (`addNotRetryableExceptions`).
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★★ — Rejouer les lettres mortes

Écrivez dans `notifications` une adresse `POST /erreurs/rejouer` qui lit tous les messages du sujet des erreurs et les renvoie dans `bibliotheque.emprunts`. Testez-la après avoir ajouté le type `PRET` au `switch`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Une partition se lit dans l'ordre : un message bloqué bloque ceux qui le suivent.
- `DefaultErrorHandler` : quelques tentatives (`FixedBackOff`), puis un récupérateur.
- `DeadLetterPublishingRecoverer` recopie le message en erreur dans un autre sujet, avec la cause en en-tête.
- Les erreurs de conversion ne sont pas retentées.
- Un sujet de lettres mortes se surveille et se traite.
</div>

# Les tests, avec un vrai Kafka {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- démarrer Kafka pour les tests avec Testcontainers ;
- tester un consommateur : écrire un message, attendre son effet ;
- tester un producteur : déclencher l'action, lire le message ;
- comprendre ce qui prend du temps à la fin des tests.
</div>

<div class="box clair" markdown="1">
En clair

Comme Oracle au tome 10, Kafka est démarré par **Testcontainers** dans un conteneur neuf, et `@ServiceConnection` donne son adresse à Spring Boot. La difficulté nouvelle est le temps : un message est traité **plus tard**, sur un autre fil. Le test doit attendre, sans attendre trop.
</div>

## Tester le consommateur

Spring Initializr a préparé la configuration de test des notifications ; on y a seulement remplacé l'image proposée par celle de `compose.yaml` :

@@frag java notifications/src/test/java/fr/exemple/notifications/TestcontainersConfiguration.java|@TestConfiguration|EOF@@

Le test écrit un message dans le sujet, et attend la notification avec **Awaitility** (fourni par `spring-boot-starter-test`) : `await().atMost(...).untilAsserted(...)` répète la vérification jusqu'à ce qu'elle réussisse, ou échoue au bout du délai. Un second test vérifie le chemin des lettres mortes, avec un consommateur de test :

@@frag java notifications/src/test/java/fr/exemple/notifications/NotificateurTest.java|/** L'application|EOF@@

@@cmd ch06/01-notifications@@

<div class="box piege" markdown="1">
Piège : `Thread.sleep` dans un test

Attendre « cinq secondes, puis vérifier » donne un test lent quand tout va bien, et faux quand la machine est chargée. Awaitility vérifie toutes les 100 millisecondes : il s'arrête dès que c'est bon, et n'échoue qu'au bout du délai maximal.
</div>

## Tester le producteur

Côté bibliothèque, la configuration de test démarre Oracle **et** Kafka :

@@frag java bibliotheque/src/test/java/fr/exemple/bibliotheque/TestcontainersConfiguration.java|@TestConfiguration|EOF@@

Le test parcourt tout le chemin : une requête HTTP, la transaction, l'écouteur, Kafka. Puis un consommateur de test lit le message :

@@frag java bibliotheque/src/test/java/fr/exemple/bibliotheque/PublicationKafkaTest.java|/**|EOF@@

Pas de `@Transactional` sur ce test : il annulerait la transaction à la fin du test, et le message, qui attend la validation, ne partirait jamais. Les douze tests du tome 10 et ce nouveau test :

@@cmd ch06/02-bibliotheque@@

<div class="box piege" markdown="1">
Piège : « Surefire is going to kill self fork JVM »

À la fin des tests, Spring Boot **arrête et supprime** les conteneurs qu'il a reçus comme beans, Oracle et Kafka. `destroyMethod = ""` empêche Spring de le faire lui-même ; c'est alors le module Testcontainers de Spring Boot qui s'en charge, à la fermeture. Sur un poste modeste, supprimer ces deux conteneurs prend plus de 30 secondes. Or Maven n'accorde que 30 secondes à la machine Java des tests pour s'arrêter : il la coupe, avec ce message d'erreur, alors que tous les tests sont passés. On lui accorde plus de temps dans le `pom.xml` :

@@frag xml bibliotheque/pom.xml|<plugin>\n<!-- À la fin des tests|</plugins>@@
</div>

<div class="box tp" markdown="1">
TP guidé 6 — Un test qui échoue pour de bon

1. Dans `NotificateurTest`, changez le texte attendu (« 9 jours de retard »).
2. Lancez `./mvnw test` : le test échoue au bout de 30 secondes, avec le contenu de la boîte d'envoi dans le message d'erreur.
3. Remettez le bon texte.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi `PublicationKafkaTest` n'est-il pas `@Transactional` ?
2. ★ Que fait `KafkaTestUtils.getSingleRecord` si aucun message n'arrive ?
3. ★★ Écrivez un test du `Notificateur` sans Kafka : un test unitaire qui appelle `recevoir` directement avec un `EvenementEmprunt`.
4. ★★★ Testez qu'un retour avec retard produit un message `RETOUR` avec `joursDeRetard` égal à 8 (Germinal, au 1er décembre).
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★ — Le test des rappels

Écrivez un test de `ServiceEmprunt.publierRappels()` avec `@RecordApplicationEvents` (tome 10, chapitre 6) : au 1er décembre, un seul événement `RetardConstate`, pour Germinal.
</div>

<div class="box retenir" markdown="1">
À retenir

- `KafkaContainer` + `@ServiceConnection` : un Kafka neuf pour les tests, sans configuration.
- Consommateur : écrire avec `KafkaTemplate`, attendre l'effet avec Awaitility.
- Producteur : déclencher l'action, lire avec `KafkaTestUtils.getSingleRecord`.
- Pas de `@Transactional` sur un test dont le message attend la validation.
- Arrêter les conteneurs prend du temps : `forkedProcessExitTimeoutInSeconds`.
</div>

# Projet de synthèse : les rappels de retard {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lancer une tâche à heure fixe avec `@Scheduled` et une expression *cron* ;
- assembler tout le parcours : planification, événement, transaction, Kafka, notification ;
- relire l'architecture et ses limites.
</div>

<div class="box clair" markdown="1">
En clair

Chaque matin à 8 h, la bibliothèque cherche les emprunts en retard et publie un message `RETARD` pour chacun. Les notifications en font un rappel au membre. Aucune des deux applications n'attend l'autre.
</div>

## La tâche planifiée

Le service publie un événement `RetardConstate` par retard :

@@frag java bibliotheque/src/main/java/fr/exemple/bibliotheque/emprunt/ServiceEmprunt.java|/** Publie un événement RetardConstate|private LocalDate aujourdhui@@

Une classe le lance à heure fixe (avec `@EnableScheduling` sur la classe principale, chapitre 1) :

@@frag java bibliotheque/src/main/java/fr/exemple/bibliotheque/emprunt/RappelsPlanifies.java|/** Chaque jour|EOF@@

L'expression *cron* a six champs : secondes, minutes, heures, jour du mois, mois, jour de la semaine.

| Expression | Signification |
|---|---|
| `0 0 8 * * *` | chaque jour à 8 h 00 min 00 s |
| `0 0 8 * * MON-FRI` | du lundi au vendredi à 8 h |
| `0 */15 * * * *` | toutes les quinze minutes |
| `*/30 * * * * *` | toutes les trente secondes |

`publierRappels` tourne dans une transaction : celle, en lecture seule, que la classe `ServiceEmprunt` déclare pour toutes ses méthodes (`@Transactional(readOnly = true)`, tome 10). C'est indispensable : un `@TransactionalEventListener` n'est appelé qu'après la validation d'une transaction ; un événement publié hors transaction serait ignoré, sans erreur. Pour ne pas attendre 8 h, on fixe l'horaire par une variable d'environnement (tome 10, chapitre 3) :

@@cmd ch07/01-rappels@@

Ce chapitre a été exécuté à part, après une remise à zéro de l'atelier (`docker compose down`) : Kafka est neuf, et les positions repartent de 0. Germinal a pourtant été rendu au chapitre 3 : mais au redémarrage, la base de développement a été recréée et remplie par `data.sql` (`create-drop`, tome 10), et l'emprunt de Germinal par Koffi y est de nouveau en cours. Toutes les trente secondes, le même rappel repart : en production, l'horaire quotidien évite d'en envoyer plusieurs le même jour.

## Le parcours complet

1. `RappelsPlanifies` se réveille (fil `scheduling-1`) et appelle le service.
2. Le service lit les retards dans Oracle et publie un `RetardConstate` par retard.
3. `PublicationKafka` en fait un message `RETARD`, clé = membre, dans `bibliotheque.emprunts`.
4. Une instance de `notifications`, celle qui lit la partition de ce membre, le reçoit.
5. Le `Notificateur` écrit le rappel ; en cas d'erreur, deux tentatives puis le sujet des erreurs.

## Arrêter l'atelier

@@cmd ch07/02-fin@@

Les applications sont arrêtées ; Oracle et Kafka tournent encore (`start-only`, tome 10) : le prochain démarrage sera rapide. `docker compose down` les supprimerait, avec leurs données.

## Ce qu'on a gagné, ce qu'on a payé

| Gagné | Payé |
|---|---|
| la bibliothèque répond sans attendre les notifications | un courtier de plus à installer, surveiller, sauvegarder |
| les notifications peuvent être arrêtées : les messages attendent | une notification arrive « un peu plus tard », pas tout de suite |
| une nouvelle application lit les mêmes faits sans rien changer | le format des messages devient un contrat à faire évoluer avec soin |
| plusieurs instances se partagent le travail | les doublons possibles : des lecteurs idempotents |
| les messages en erreur sont mis de côté | un sujet d'erreurs à surveiller |

Pour aller plus loin : la **boîte d'envoi transactionnelle** (*outbox*, chapitre 3) pour ne jamais perdre un message ; un **registre de schémas** (*schema registry*) pour faire évoluer le contrat ; **Kafka Streams** pour calculer en continu sur les messages. Le tome suivant, *Spring AI*, ajoute à la bibliothèque un assistant capable de recommander des livres.

<div class="box tp" markdown="1">
TP guidé 7 — Une journée à la bibliothèque

1. Lancez Kafka, Oracle, la bibliothèque (au 1er décembre) et une instance des notifications.
2. Inscrivez un membre, faites-lui emprunter deux livres, rendez-en un.
3. Déclenchez les rappels tout de suite : `curl -X POST localhost:8080/emprunts/rappels`.
4. Lisez `GET localhost:8081/notifications` : retrouvez chaque étape de la journée.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Écrivez l'expression *cron* « chaque lundi à 9 h 30 ».
2. ★ Si `notifications` est arrêtée à 8 h, que deviennent les rappels ?
3. ★★ La bibliothèque tourne en trois exemplaires (trois instances) : combien de rappels chaque membre reçoit-il chaque matin ? Proposez une solution.
4. ★★★ Ajoutez `@Transactional` à `publierRappels`, puis `@Transactional(propagation = Propagation.NOT_SUPPORTED)` : qu'est-ce qui change pour `PublicationKafka` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★★ — La pénalité à la comptabilité

À chaque retour en retard, la bibliothèque publie déjà un message `RETOUR` avec les jours de retard. Écrivez une application `comptabilite` (port 8084, son propre groupe) qui calcule la pénalité (0,50 € par jour) et tient le total par membre sur `GET /comptes`. Ajoutez un test avec Testcontainers.
</div>

<div class="box retenir" markdown="1">
À retenir

- `@EnableScheduling` + `@Scheduled(cron = "...")` : une tâche à heure fixe ; l'horaire vient de la configuration.
- Un `@TransactionalEventListener` n'est appelé que si l'événement est publié dans une transaction (ou avec `fallbackExecution = true`).
- Un message découple l'émetteur et les lecteurs, au prix d'un courtier, d'un contrat et de doublons possibles.
- Toute l'architecture du livre tient en quatre éléments : événement, sujet, groupe, sujet d'erreurs.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés sont des réponses rédigées. Ceux qui découlent d'un résultat imprimé dans un chapitre le citent. Le code proposé pour les autres n'a pas été exécuté pour ce livre (« non exécuté ») ; les résultats vérifiés sont ceux des chapitres et des 15 tests des deux projets.

## Chapitre 0

**Exercice 1** — Il reste dans le sujet. Quand les notifications redémarrent, leur groupe reprend à sa position et lit le message (vérifié au chapitre 4 : la première instance lit les deux messages écrits avant son démarrage).

**Exercice 2** — Disponibilité d'un livre : appel direct (on attend la réponse). Pénalité à la comptabilité : message (un fait, la bibliothèque n'attend rien). Catalogue : appel direct.

**Exercice 3** — Non pour le sujet entier : l'ordre n'est garanti qu'à l'intérieur d'une partition. Oui pour un membre, si sa clé est son numéro : tous ses messages vont dans la même partition.

**Mini-projet 0** — `EMPRUNT` et `RETOUR` : écrits par la bibliothèque à chaque emprunt et retour ; `RETARD` : écrit par la tâche planifiée. Tous trois sont lus par les notifications (groupe `notifications`) ; le membre voit un texte par message.

## Chapitre 1

**Exercice 1** — L'audit et l'accusé de réception ne sont pas appelés non plus : l'exception (« déjà emprunté ») est levée avant `publishEvent`. Aucun des trois.

**Exercice 2** — L'exception remonte dans `publishEvent`, donc dans `emprunter` : la transaction est annulée, l'emprunt n'est pas enregistré, et la requête reçoit une erreur 500 (non exécuté).

**Exercice 3** — `@Async` est ignoré : l'accusé de réception tourne sur le fil de la requête, dans la transaction (« transaction : true »), et la réponse l'attend (non exécuté).

**Exercice 4** — Sur un fil `task-…`, après la validation de la transaction : le meilleur des deux pour prévenir l'extérieur sans retarder la réponse (non exécuté).

**Mini-projet 1** — Un `@Component` avec `@TransactionalEventListener void surRetour(RetourEffectue e)` qui écrit `LOG.info("retour de {} avec {} jours de retard", e.titre(), e.joursDeRetard())` si `e.joursDeRetard() > 0` (non exécuté).

## Chapitre 2

**Exercice 1** — `kafka topics --list` (dans le conteneur : `kafka-topics.sh --bootstrap-server localhost:9092 --list`).

**Exercice 2** — Trois messages de cette partition ont été écrits et pas encore lus par le groupe.

**Exercice 3** — Sans clé, le producteur remplit une partition par lots (*sticky partitioner*), puis passe à l'autre : la répartition n'est pas un message sur deux, et dépend du rythme d'écriture (non exécuté).

**Exercice 4** — `kafka consumer-groups --group lecteurs --reset-offsets --to-offset 1 --topic essais:0 --execute` ; `--describe` montre `CURRENT-OFFSET` 1 sur la partition 0, et un retard égal à la fin de la partition moins 1 (non exécuté).

**Mini-projet 2** — Deux groupes : chacun lit les dix messages. Deux lecteurs d'un groupe : l'un reçoit deux partitions, l'autre une, et la somme fait dix (non exécuté).

## Chapitre 3

**Exercice 1** — `KafkaTemplate` pour envoyer ; `KafkaAdmin`, qui crée les sujets déclarés comme beans `NewTopic`.

**Exercice 2** — Pour que tous les messages d'un membre soient dans la même partition, donc dans l'ordre : son emprunt avant son retour. Avec le numéro de l'emprunt, l'emprunt et le retour d'un même livre resteraient ensemble, mais pas les messages d'un même membre.

**Exercice 3** — Le même JSON, plus un en-tête `__TypeId__` = `fr.exemple.bibliotheque.emprunt.MessageEmprunt`. Un lecteur Spring qui se fie aux en-têtes chercherait cette classe et échouerait ; un lecteur dans un autre langage l'ignorerait.

**Exercice 4** — Non : la demande est refusée avant `publishEvent`. Mais un emprunt qui échouerait **après** la publication (une contrainte en base au moment de la validation) aurait envoyé un message pour un emprunt qui n'existe pas (non exécuté).

**Mini-projet 3** — `record MembreInscrit(Long id, String nom)` publié dans `ServiceMembre.inscrire` ; `NewTopic` `bibliotheque.membres` à une partition ; un écouteur `@TransactionalEventListener` qui envoie `Map.of("type", "INSCRIPTION", "idMembre", ..., "nom", ...)` avec la clé `String.valueOf(id)`. Le `KafkaTemplate<String, MessageEmprunt>` ne convient pas : il faut un `KafkaTemplate<String, Object>` (non exécuté).

## Chapitre 4

**Exercice 1** — Rien : le groupe reprend à sa position. `auto-offset-reset` ne sert que lorsqu'il n'en a pas (premier démarrage, ou position expirée).

**Exercice 2** — Trois, une par partition ; une quatrième resterait inactive.

**Exercice 3** — Oui : un autre groupe a ses propres positions. N'en ayant aucune, il commence au début (`earliest`) et reçoit tout (non exécuté). Attention : `groupId` dans l'annotation l'emporte sur la propriété ; il faut le changer là, ou le lire de la configuration : `groupId = "${notifications.groupe:notifications}"`.

**Exercice 4** — Un `Set<String>` synchronisé des clés `type + "-" + idEmprunt` déjà traitées ; si `add` rend `false`, la méthode s'arrête. En mémoire, il ne survit pas à un redémarrage : en production, une table (non exécuté).

**Mini-projet 4** — Copie de `EvenementEmprunt` ; `@KafkaListener(topics = "bibliotheque.emprunts", groupId = "statistiques")` ; une `ConcurrentHashMap<String, Integer>` avec `merge(titre, 1, Integer::sum)` pour le type `EMPRUNT` ; `GET /statistiques` la renvoie (non exécuté).

## Chapitre 5

**Exercice 1** — La partition serait bloquée : les messages suivants, même corrects, ne seraient jamais lus.

**Exercice 2** — Trois fois : la première, puis deux nouvelles tentatives (`FixedBackOff(1000L, 2)`). Le journal montre deux « *Record in retry* », puis l'envoi vers le sujet des erreurs.

**Exercice 3** — `ExponentialBackOff recul = new ExponentialBackOff(1000L, 2.0); recul.setMaxAttempts(3);` puis `new DefaultErrorHandler(versErreurs, recul)` (non exécuté).

**Exercice 4** — `gestion.addNotRetryableExceptions(IllegalArgumentException.class);` sur le `DefaultErrorHandler` avant de le renvoyer. Le message `PRET` part alors au sujet des erreurs dès le premier échec (non exécuté).

**Mini-projet 5** — Un consommateur créé à la demande (`ConsumerFactory.createConsumer("rejeu", null)`), abonné au sujet des erreurs, qui lit jusqu'à ne plus rien recevoir et renvoie chaque valeur avec `KafkaTemplate.send("bibliotheque.emprunts", clé, valeur)`, puis valide sa position (`commitSync`) (non exécuté).

## Chapitre 6

**Exercice 1** — Un test `@Transactional` annule sa transaction à la fin ; l'emprunt n'est jamais validé, et `PublicationKafka`, qui attend la validation, n'envoie rien : le test attendrait un message qui ne viendra pas.

**Exercice 2** — Il lève une exception au bout du délai (30 secondes ici) : le test échoue.

**Exercice 3** — `new Notificateur(boite).recevoir(new EvenementEmprunt("EMPRUNT", 1L, 1L, "9782070408504", "Candide", LocalDate.of(2026, 12, 22), 0), 0, 0)` puis `assertThat(boite.toutes()).containsExactly("membre 1 : vous avez emprunté « Candide », à rendre le 2026-12-22")` ; le test doit être dans le paquet `fr.exemple.notifications` (méthode non publique) (non exécuté).

**Exercice 4** — Même structure que `PublicationKafkaTest`, avec `POST /emprunts/1/retour` et `.contains("\"type\":\"RETOUR\"").contains("\"joursDeRetard\":8")` ; utiliser un autre groupe de test, et chercher le message `RETOUR` parmi ceux du sujet (le test des emprunts y a aussi écrit) (non exécuté).

**Mini-projet 6** — `@SpringBootTest(properties = "bibliotheque.aujourdhui=2026-12-01") @RecordApplicationEvents`, injecter `ApplicationEvents evenements`, appeler `service.publierRappels()` (résultat 1) puis `assertThat(evenements.stream(RetardConstate.class)).singleElement().extracting(RetardConstate::titre).isEqualTo("Germinal")` (non exécuté).

## Chapitre 7

**Exercice 1** — `0 30 9 * * MON`.

**Exercice 2** — Ils attendent dans le sujet ; au redémarrage, le groupe les lit et les rappels partent, en retard.

**Exercice 3** — Trois : chaque instance a sa tâche planifiée. Solutions : n'activer la tâche que sur une instance (une propriété), ou prendre un verrou partagé en base avant de publier (bibliothèque ShedLock), ou rendre les notifications idempotentes (chapitre 4, exercice 4).

**Exercice 4** — Rien de visible : la méthode est déjà dans une transaction, en lecture seule, déclarée sur la classe. Avec `@Transactional` (lecture et écriture), les messages partent toujours après la validation. En revanche, avec `@Transactional(propagation = Propagation.NOT_SUPPORTED)`, la méthode tournerait hors transaction, et `PublicationKafka` ne serait plus appelé : aucun rappel ne partirait, sans aucune erreur (non exécuté).

**Mini-projet 7** — Copie du contrat, `@KafkaListener(groupId = "comptabilite")`, pour le type `RETOUR` avec `joursDeRetard > 0` : `comptes.merge(idMembre, new BigDecimal("0.50").multiply(BigDecimal.valueOf(jours)), BigDecimal::add)`. Test : comme `NotificateurTest`, avec un message `RETOUR` de 8 jours et l'attente de 4,00 € pour le membre (non exécuté).

# Aide-mémoire : commandes, annotations et propriétés {.annexe .b}

## Commandes de Kafka

Dans le conteneur : `/opt/kafka/bin/kafka-OUTIL.sh --bootstrap-server localhost:9092 ...` ; dans ce livre, `kafka OUTIL ...`.

| Commande | Effet |
|---|---|
| `kafka topics --list` | les sujets |
| `kafka topics --describe --topic T` | partitions, copies |
| `kafka topics --create --topic T --partitions N` | créer un sujet |
| `kafka console-producer --topic T` | écrire des lignes (une ligne = un message) |
| `... --reader-property parse.key=true --reader-property key.separator=:` | lignes « clé:valeur » |
| `kafka console-consumer --topic T --from-beginning --max-messages N` | lire N messages depuis le début |
| `... --formatter-property print.partition=true` (`print.offset`, `print.key`, `print.headers`) | afficher partition, position, clé, en-têtes |
| `kafka consumer-groups --describe --group G` | positions et retard d'un groupe |
| `kafka consumer-groups --group G --topic T --reset-offsets --to-earliest --execute` | revenir au début (groupe inactif) |

## Annotations et classes

| Élément | Rôle |
|---|---|
| `ApplicationEventPublisher.publishEvent(e)` | publier un événement Spring |
| `@EventListener` | écouter, de façon synchrone |
| `@Async` + `@EnableAsync` | exécuter sur un autre fil |
| `@TransactionalEventListener` | écouter après la validation de la transaction |
| `@Scheduled(cron = "...")` + `@EnableScheduling` | tâche à heure fixe |
| `NewTopic`, `TopicBuilder` | déclarer un sujet, créé au démarrage |
| `KafkaTemplate.send(sujet, clé, valeur)` | envoyer ; rend un `CompletableFuture` |
| `@KafkaListener(topics, groupId)` | lire un sujet |
| `@Header(KafkaHeaders.RECEIVED_PARTITION)`, `OFFSET` | partition et position du message lu |
| `StringJacksonJsonMessageConverter` | texte JSON → paramètre de l'écouteur |
| `DefaultErrorHandler`, `FixedBackOff` | nouvelles tentatives |
| `DeadLetterPublishingRecoverer` | recopier un message en erreur dans un autre sujet |
| `KafkaContainer` + `@ServiceConnection` | Kafka pour les tests |
| `KafkaTestUtils.getSingleRecord` ; `await().untilAsserted` | lire / attendre dans un test |

## Propriétés

| Propriété | Exemple |
|---|---|
| `spring.kafka.bootstrap-servers` | `localhost:9092` |
| `spring.kafka.producer.key-serializer` | `org.apache.kafka.common.serialization.StringSerializer` |
| `spring.kafka.producer.value-serializer` | `org.springframework.kafka.support.serializer.JacksonJsonSerializer` |
| `spring.kafka.producer.properties.spring.json.add.type.headers` | `false` |
| `spring.kafka.consumer.auto-offset-reset` | `earliest` (premier démarrage d'un groupe) |
| `spring.kafka.consumer.key-deserializer`, `value-deserializer` | `org.apache.kafka.common.serialization.StringDeserializer` |
| `spring.kafka.consumer.group-id` | groupe par défaut des `@KafkaListener` |
| `logging.level.org.apache.kafka` | `warn` : des clients moins bavards |

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages et documents suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni jeu de données n'en est repris, et tout le code a été écrit et exécuté pour ce livre.

| Chapitres | Ouvrage |
|---|---|
| 1, 7 | Christian Ullenboom, *Spring Boot 3 and Spring Framework 6*, Rheinwerk Publishing — événements de l'application, `@Async`, `@Scheduled` (ce livre suit Spring Boot 4.2). |
| 0, 2 | Documentation d'Apache Kafka (concepts, outils en ligne de commande, mode KRaft) — https://kafka.apache.org/documentation/ |
| 3 à 6 | Documentation de référence de Spring for Apache Kafka (`KafkaTemplate`, `@KafkaListener`, gestion des erreurs, lettres mortes, tests) — https://docs.spring.io/spring-kafka/reference/ |
| 3, 4, 6 | Documentation de Spring Boot (Kafka, Testcontainers) — https://docs.spring.io/spring-boot/ |
| 6 | Testcontainers, module Kafka — https://java.testcontainers.org/modules/kafka/ ; Awaitility — http://www.awaitility.org/ |
| 0 à 7 | Les tomes précédents de la série : *Spring Boot* (l'application, les tests, Actuator), *Docker et Kubernetes* (conteneurs, Compose), *UML* (diagrammes). |
