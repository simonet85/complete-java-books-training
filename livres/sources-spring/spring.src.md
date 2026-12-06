% Spring Boot
<style>
/* propre au tome Spring Boot : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.4pt; line-height: 1.25; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Spring Boot<br>l'API de la bibliothèque</div>
  <div class="s">Initializr, beans et injection, configuration et profils,<br>Spring Data JPA, API REST et validation, tests avec Testcontainers, Actuator</div>
  <div class="rule"></div>
  <div class="m">Spring Boot 4.2 · Java 17 · Oracle 21c XE · Docker Desktop<br>Projet fil rouge : la bibliothèque du tome <em>Quarkus</em>, réécrite en Spring Boot, comparée pas à pas</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le dixième de la série. Au tome 2, vous avez écrit l'API de la bibliothèque avec **Quarkus**. Ici, on écrit la même API avec **Spring Boot**, le cadre Java le plus répandu en entreprise. Mêmes livres, mêmes membres, mêmes règles d'emprunt : seul l'outil change, ce qui permet de voir ce qui est propre à chacun et ce qui est commun (JPA, Bean Validation, JSON, REST).

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Chaque résultat a été obtenu, pas imaginé

Toutes les commandes de ce livre ont été exécutées dans Git Bash, sous Windows 11, avec Java 17 et Docker Desktop. Chaque bloc **Résultat** est la sortie réelle, copiée par programme. Les chapitres partagent la même base Oracle de développement, que l'application remet à zéro à chaque démarrage : chaque chapitre part des mêmes données.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir lu

Le tome *Quarkus* (une API REST, l'injection, Hibernate) et le tome *JPA approfondi* (entités, relations, transactions) : ce livre s'appuie sur eux sans tout réexpliquer. Docker Desktop doit être installé (tome *Docker et Kubernetes*) : la base Oracle y tourne.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Les bases</p>
<p><span class="n">0</span>L'atelier : Spring Boot et Spring Initializr</p>
<p><span class="n">1</span>Premier lancement : l'application, Oracle et Docker Compose</p>
<p><span class="n">2</span>Les beans et l'injection de dépendances</p>
<p><span class="n">3</span>La configuration : propriétés, variables et profils</p>
<p class="tp-part">L'API</p>
<p><span class="n">4</span>Spring Data JPA : des interfaces à la place des requêtes</p>
<p><span class="n">5</span>L'API REST : contrôleurs, validation et erreurs</p>
<p><span class="n">6</span>Les tests : unitaires, tranches et application complète</p>
<p class="tp-part">En production</p>
<p><span class="n">7</span>Actuator et mise en production</p>
<p><span class="n">8</span>Projet de synthèse : la bibliothèque complète, et Quarkus en regard</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : annotations et propriétés</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

L'API du tome 2, à l'identique : `/livres` (catalogue, recherche par auteur ou par titre), `/membres` (inscription), `/emprunts` (emprunter, rendre, retards, pénalités). Trois règles : un livre ne s'emprunte qu'une fois à la fois, un membre a au plus trois emprunts en cours, un emprunt dure 21 jours et chaque jour de retard coûte 0,50 €. Le code complet est dans `code/bibliotheque-spring`.

</section>

# L'atelier : Spring Boot et Spring Initializr {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- situer Spring, Spring Boot et leurs modules ;
- créer un projet avec Spring Initializr ;
- lire le `pom.xml` produit : le parent et les *starters*.
</div>

<div class="box clair" markdown="1">
En clair

**Spring** est un ensemble de bibliothèques Java (injection de dépendances, web, accès aux données, transactions...). **Spring Boot** les assemble et les configure pour vous : vous déclarez ce dont vous avez besoin (« du web, du JPA, Oracle »), Boot choisit des réglages par défaut raisonnables et démarre un serveur web intégré. C'est le même rôle que Quarkus, avec vingt ans d'histoire derrière lui.
</div>

## Spring, Spring Boot, Quarkus

| | Spring Boot | Quarkus (tome 2) |
|---|---|---|
| Injection de dépendances | Spring Framework (le conteneur « IoC ») | CDI (ArC) |
| API REST | Spring Web MVC (`@RestController`) | Jakarta REST (`@Path`) |
| Accès aux données | Spring Data JPA (interfaces) | Hibernate ORM + Panache |
| Serveur web | Tomcat intégré | Vert.x |
| Configuration | `application.properties`, profils | `application.properties`, profils `%dev` |
| Base de dev sans installation | Docker Compose, Testcontainers | Dev Services |
| Surveillance | Actuator | SmallRye Health, Micrometer |

Ce qui ne change pas : les entités **JPA** (`@Entity`, `@ManyToOne`), la validation **Bean Validation** (`@NotBlank`, `@Valid`), le JSON produit à partir de records Java. Ce que vous avez appris aux tomes 2 et 5 sert tel quel.

## Spring Initializr

Spring Initializr (https://start.spring.io) fabrique un projet prêt à compiler. On peut le remplir dans un navigateur, dans IntelliJ IDEA (*New Project › Spring Boot*), ou en ligne de commande, comme ici : une requête HTTP qui renvoie une archive zip.

@@cmd ch00/01-initializr@@

`mvnw` et `mvnw.cmd` sont le *Maven Wrapper* (tome 2) : pas besoin d'installer Maven. `BibliothequeSpringApplication.java` contient la méthode `main`. Les trois fichiers de `src/test` préparent déjà les tests avec Testcontainers (chapitre 6).

## Le pom : un parent et des starters

@@cmd ch00/02-starters@@

Le **parent** `spring-boot-starter-parent` fixe les versions de plusieurs centaines de bibliothèques compatibles entre elles : aucune dépendance ne porte de numéro de version, sauf le parent. Les **starters** sont des paquets de dépendances : `spring-boot-starter-webmvc` apporte Spring MVC, Tomcat et Jackson (JSON) ; `spring-boot-starter-data-jpa` apporte Hibernate, Spring Data et le pool de connexions HikariCP. Spring Boot 4 découpe aussi les tests par module : chaque starter a son `-test`.

<div class="box piege" markdown="1">
Piège : « 4.2.0.RELEASE »

Jusqu'à Spring Boot 2, les versions finissaient par `.RELEASE`. Ce n'est plus le cas, mais Initializr accepte encore ce suffixe et l'écrit tel quel dans le `pom.xml` : le projet ne se construit pas.

@@cmd ch00/03-release-erreur@@

Écrivez `bootVersion=4.2.0`, sans suffixe.
</div>

## Les outils

@@cmd ch00/04-outils@@

Java 17 suffit : Spring Boot 4 l'exige au minimum. Docker Desktop fera tourner Oracle, en développement et pendant les tests. Le projet du livre, dans `code/bibliotheque-spring`, est celui d'Initializr, complété au fil des chapitres.

<div class="box tp" markdown="1">
TP guidé 0 — Votre projet

1. Générez le projet avec la commande `curl` ci-dessus (ou depuis https://start.spring.io, mêmes choix), puis décompressez-le.
2. Ouvrez-le dans IntelliJ IDEA (*File › Open*, choisir le dossier) : IDEA reconnaît le projet Maven.
3. Repérez dans le `pom.xml` le parent, les starters et la version de Java.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi les dépendances du `pom.xml` n'ont-elles pas de numéro de version ?
2. ★ Quel starter faut-il pour écrire une API REST ? Lequel pour Spring Data JPA ?
3. ★★ Générez un projet avec seulement `dependencies=web`. Quelles dépendances contient son `pom.xml` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 0 ★ — Quarkus et Spring

Reprenez le `pom.xml` du tome 2. Pour chaque extension Quarkus (`quarkus-rest-jackson`, `quarkus-hibernate-orm-panache`, `quarkus-hibernate-validator`...), trouvez le starter Spring Boot qui joue le même rôle.
</div>

<div class="box retenir" markdown="1">
À retenir

- Spring Boot configure Spring pour vous, à partir des dépendances présentes.
- Spring Initializr crée le projet : `start.spring.io`, ou IntelliJ IDEA.
- Le parent fixe toutes les versions ; les starters regroupent les dépendances d'un usage.
</div>

# Premier lancement : l'application, Oracle et Docker Compose {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre `@SpringBootApplication` et l'auto-configuration ;
- lancer l'application avec `./mvnw spring-boot:run` ;
- laisser Spring Boot démarrer Oracle avec Docker Compose ;
- écrire un premier contrôleur REST.
</div>

<div class="box clair" markdown="1">
En clair

Au démarrage, Spring Boot regarde ce qui se trouve dans le projet : Tomcat ? il démarre un serveur web. Un pilote Oracle et JPA ? il crée une source de données et Hibernate. Un fichier `compose.yaml` ? il lance les conteneurs qu'il décrit et y connecte l'application. C'est l'**auto-configuration** : vous ne configurez que ce qui s'écarte des choix par défaut.
</div>

## Le point d'entrée

@@frag java src/main/java/fr/exemple/bibliotheque/BibliothequeSpringApplication.java|/**|EOF@@

`SpringApplication.run` crée le **contexte** Spring : l'ensemble des objets de l'application (les *beans*), reliés entre eux. Le paquet de cette classe compte : Spring cherche les classes annotées dans `fr.exemple.bibliotheque` et ses sous-paquets (`livre`, `membre`, `emprunt`, `commun`), et nulle part ailleurs.

## La base : Docker Compose

Quarkus démarrait une base tout seul (Dev Services, tome 2). Spring Boot fait la même chose de deux façons : avec **Testcontainers** pendant les tests (chapitre 6), et avec **Docker Compose** pendant le développement. Il suffit d'un `compose.yaml` à la racine du projet et de la dépendance `spring-boot-docker-compose` :

@@file yaml compose.yaml@@

@@frag xml pom.xml|<!-- en développement|<dependency>\n<groupId>com.oracle@@

Au démarrage, Spring Boot lance `docker compose up`, attend que le conteneur soit **sain** (la sonde `healthcheck`), lit son port et ses identifiants, puis crée la connexion. Rien à écrire dans `application.properties`.

## Lancer

Dans un terminal, `./mvnw spring-boot:run` compile et lance l'application ; elle tourne jusqu'à `Ctrl+C`. Pour ce livre, un raccourci la lance en arrière-plan et rend la main quand elle est prête, et un autre l'arrête :

@@frag bash outils.sh|# demarrer|# journal MOTIF@@

Premier démarrage, base comprise :

@@cmd ch01/01-demarrer@@

Le premier démarrage attend Oracle : environ deux minutes sur le poste du livre, le temps qu'Oracle ouvre sa base. Tomcat écoute ensuite le port 8080.

## Le premier contrôleur

@@frag java src/main/java/fr/exemple/bibliotheque/commun/AccueilController.java|/** La page|EOF@@

`@RestController` : chaque méthode répond à une requête HTTP, et ce qu'elle renvoie est écrit en JSON par Jackson. `@GetMapping("/")` associe la méthode à `GET /`. `@Value` injecte une propriété de configuration (chapitre 3).

@@cmd ch01/02-accueil@@

Le second appel montre déjà le catalogue : les tables ont été créées par Hibernate, puis remplies par `data.sql` (chapitre 4).

## Une base qui reste allumée

@@cmd ch01/03-compose@@

Le port 1523 du poste mène au port 1521 du conteneur. La propriété suivante change le comportement par défaut, qui arrête les conteneurs avec l'application :

@@frag properties src/main/resources/application.properties|# Attendre qu'Oracle|# --- JPA@@

@@cmd ch01/04-relancer@@

Le second démarrage ne prend que quelques secondes : Oracle tournait encore.

<div class="box piege" markdown="1">
Piège : prêt, ce n'est pas démarré

Un conteneur Oracle ouvre son port bien avant que la base accepte des connexions. Sans la sonde `healthcheck` de `compose.yaml`, Spring Boot considérerait la base prête dès le port ouvert, et l'application échouerait au démarrage. Avec la sonde, Spring Boot attend l'état « healthy ».
</div>

<div class="box tp" markdown="1">
TP guidé 1 — Lancer la bibliothèque

1. Dans `code/bibliotheque-spring`, lancez `./mvnw spring-boot:run` et lisez le journal : conteneur, Tomcat, `Started`.
2. Dans un second terminal : `curl localhost:8080/` puis `curl localhost:8080/livres`.
3. Arrêtez avec `Ctrl+C`, puis vérifiez avec `docker compose ps` qu'Oracle tourne toujours. Relancez : c'est immédiat.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Pourquoi l'application ne trouverait-elle pas un contrôleur placé dans le paquet `fr.exemple.autre` ?
2. ★ À quoi sert le `healthcheck` de `compose.yaml` ?
3. ★★ Ajoutez à `AccueilController` un champ `version`, lu dans une propriété `bibliotheque.version` de `application.properties`.
</div>

<div class="box projet" markdown="1">
Mini-projet 1 ★ — Arrêter la base

Avec `docker compose stop`, arrêtez Oracle, puis relancez l'application. Que se passe-t-il, et combien de temps ? Que fait `docker compose down`, et en quoi diffère-t-il de `stop` ?
</div>

<div class="box retenir" markdown="1">
À retenir

- `@SpringBootApplication` : configuration, auto-configuration, recherche des classes du paquet.
- `./mvnw spring-boot:run` lance l'application en développement.
- `compose.yaml` + `spring-boot-docker-compose` : la base démarre avec l'application.
- `@RestController` + `@GetMapping` : une méthode, une adresse ; le résultat devient du JSON.
</div>

# Les beans et l'injection de dépendances {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- déclarer des beans : `@Component`, `@Service`, `@Bean` ;
- injecter par le constructeur ;
- choisir une implémentation par la configuration ;
- publier et écouter des événements.
</div>

<div class="box clair" markdown="1">
En clair

Un **bean** est un objet créé et relié par Spring. Vous ne faites pas `new ServiceEmprunt(...)` : vous déclarez la classe, et Spring fabrique l'objet en lui passant ce que demande son constructeur. C'est l'injection de dépendances du tome 2 ; seules les annotations changent.
</div>

## Déclarer un bean

| Annotation | Pour | Équivalent CDI (tome 2) |
|---|---|---|
| `@Component` | une classe quelconque | `@ApplicationScoped` |
| `@Service` | un service métier (un `@Component` nommé ainsi) | `@ApplicationScoped` |
| `@RestController` | un contrôleur web | `@Path` |
| `@Bean` sur une méthode | un objet d'une classe qui n'est pas à nous | `@Produces` |

Par défaut, un bean Spring est un **singleton** : un seul objet pour toute l'application, comme `@ApplicationScoped`.

Le service des emprunts reçoit tout par son constructeur :

@@frag java src/main/java/fr/exemple/bibliotheque/emprunt/ServiceEmprunt.java|/** Les règles|@Transactional\n    public Emprunt emprunter@@

Un seul constructeur : Spring s'en sert, sans `@Autowired`. Les champs sont `final` : une fois créé, le service ne change plus, et un test peut le construire à la main avec d'autres objets.

`Clock` est une classe du JDK : on ne peut pas l'annoter. Une méthode `@Bean` dit comment la fabriquer :

@@frag java src/main/java/fr/exemple/bibliotheque/commun/HorlogeConfiguration.java|/**|EOF@@

## Une interface, deux implémentations

Le service ne connaît que l'interface `PolitiqueRetard`. Deux classes l'implémentent ; une condition de Spring Boot choisit celle qui devient un bean :

@@frag java src/main/java/fr/exemple/bibliotheque/emprunt/PolitiqueStandard.java|/** Chaque jour|EOF@@

@@frag java src/main/java/fr/exemple/bibliotheque/emprunt/PolitiqueClemente.java|/** Les trois|EOF@@

Une classe de test ordinaire vérifie les deux calculs, sans démarrer Spring : c'est le bénéfice de l'injection par constructeur.

@@frag java src/test/java/fr/exemple/bibliotheque/emprunt/PolitiqueRetardTest.java|/** Un test|EOF@@

@@cmd ch02/01-test-unitaire@@

Dans l'application, Germinal devait revenir le 23 novembre ; au 1er décembre, Koffi (membre 2) a 8 jours de retard. La même requête, avec chacune des politiques :

@@cmd ch02/02-politiques@@

8 × 0,50 = 4,00 € ; puis (8 − 3) × 0,50 = 2,50 €. Le code n'a pas changé, seule une propriété.

## Ce que Spring a décidé

L'option `--debug` imprime le **rapport des conditions** : pour chaque auto-configuration et chaque bean conditionnel, ce qui a été retenu et pourquoi.

@@cmd ch02/03-conditions@@

C'est le même mécanisme qui décide, dans Spring Boot lui-même, de créer Tomcat, Hibernate ou la connexion Oracle.

<div class="box piege" markdown="1">
Piège : deux beans pour une interface

Sans les `@ConditionalOnProperty`, les deux politiques seraient des beans, et le démarrage échouerait : « *required a single bean, but 2 were found* ». Il faut alors en désigner une : `@Primary` sur la classe préférée, ou `@Qualifier("...")` sur le paramètre du constructeur.
</div>

## Les événements

Après un emprunt, le service publie un événement ; il ne sait pas qui l'écoute.

@@frag java src/main/java/fr/exemple/bibliotheque/emprunt/ServiceEmprunt.java|Emprunt emprunt = emprunts.save|return emprunt;@@

@@frag java src/main/java/fr/exemple/bibliotheque/emprunt/JournalEmprunts.java|/**|EOF@@

`@TransactionalEventListener` attend la validation (*commit*) de la transaction : un emprunt refusé ou annulé n'est pas compté. Deux demandes pour le même livre, la seconde refusée (409) :

@@cmd ch02/04-evenement@@

Une seule ligne : la seconde demande a levé une exception, sa transaction a été annulée, l'événement n'a jamais été publié. Le compteur `bibliotheque.emprunts` sera lu au chapitre 7.

<div class="box piege" markdown="1">
Piège : « n° » introuvable dans le journal

Sous Windows, Java 17 écrit sa sortie dans l'encodage de la console (Windows-1252), pas en UTF-8 : le « ° » du message devient un octet que `grep "Emprunt n°"` ne reconnaît pas, et la première version de ce chapitre ne trouvait rien. La propriété `logging.charset.console=UTF-8` fixe l'encodage du journal.
</div>

<div class="box tp" markdown="1">
TP guidé 2 — Changer de politique

1. Lancez l'application avec `--bibliotheque.aujourdhui=2026-12-01` et lisez `/emprunts/penalites/2`.
2. Relancez avec en plus `--bibliotheque.politique=clemente` : la pénalité baisse.
3. Lancez avec `--debug` et cherchez `PolitiqueClemente` dans le journal.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Que fait Spring d'une classe annotée `@Service` ?
2. ★ Pourquoi `Clock` est-elle déclarée par une méthode `@Bean` plutôt qu'annotée ?
3. ★★ Avec `--bibliotheque.penalite-par-jour=1`, combien Koffi doit-il au 1er décembre ? Vérifiez.
4. ★★★ Retirez les deux `@ConditionalOnProperty` et lancez : lisez le message d'erreur, puis corrigez avec `@Primary`.
</div>

<div class="box projet" markdown="1">
Mini-projet 2 ★★ — Un second écouteur

Écrivez un bean `AlerteLimite` qui écoute `EmpruntEffectue` et écrit un avertissement au journal quand le membre atteint sa limite d'emprunts. Il reçoit `EmpruntRepository` et `BibliothequeProprietes` par son constructeur ; le service ne change pas.
</div>

<div class="box retenir" markdown="1">
À retenir

- `@Component`, `@Service`, `@RestController` déclarent des beans ; `@Bean` fabrique un objet d'une autre bibliothèque.
- Injection par constructeur : champs `final`, pas d'`@Autowired`, tests sans Spring.
- `@ConditionalOnProperty` choisit un bean selon la configuration ; `--debug` dit pourquoi.
- `ApplicationEventPublisher` publie ; `@EventListener` ou `@TransactionalEventListener` écoute.
</div>

# La configuration : propriétés, variables et profils {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire `application.properties` et ses familles de propriétés ;
- regrouper ses réglages dans un record `@ConfigurationProperties` validé ;
- changer un réglage sans recompiler : ligne de commande, variable d'environnement ;
- séparer développement et production avec les profils.
</div>

<div class="box clair" markdown="1">
En clair

Une **propriété** est un réglage nommé : `server.port`, `spring.jpa.hibernate.ddl-auto`, `bibliotheque.max-emprunts`. Spring Boot en lit plusieurs sources, de la moins forte à la plus forte : `application.properties`, le fichier du profil actif, les variables d'environnement, la ligne de commande. La dernière qui parle a raison.
</div>

## Le fichier de l'application

@@file properties src/main/resources/application.properties@@

Les préfixes disent qui lit quoi : `spring.*` pour Spring Boot (base, JPA, Jackson...), `management.*` pour Actuator (chapitre 7), `logging.*` pour le journal, `info.*` pour `/actuator/info`. Le préfixe `bibliotheque.*` est le nôtre.

<div class="box piege" markdown="1">
Piège : les accents dans un `.properties`

Spring Boot lit `application.properties` en **ISO-8859-1**, comme Java l'a toujours fait pour ces fichiers. Un « è » écrit en UTF-8 y devient « Ã¨ » dans l'application. Écrivez les caractères accentués en échappement Unicode (`\u00e8` pour è, `\u00e9` pour é), ou utilisez `application.yaml`, lu en UTF-8. Les commentaires, eux, peuvent rester accentués : ils ne sont pas lus. Même famille d'ennui pour `data.sql`, lu dans l'encodage de Windows sans la ligne `spring.sql.init.encoding=UTF-8`.
</div>

## Nos réglages dans un record

Plutôt que des `@Value` éparpillés, un record réunit les réglages de la bibliothèque, avec leurs valeurs par défaut et leurs contraintes :

@@frag java src/main/java/fr/exemple/bibliotheque/commun/BibliothequeProprietes.java|/**|EOF@@

`max-emprunts` (dans le fichier) devient `maxEmprunts` (dans Java) : Spring Boot accepte les tirets, les majuscules et les soulignés, c'est la **liaison souple** (*relaxed binding*). Le record est injecté comme n'importe quel bean ; le service y lit `proprietes.maxEmprunts()`.

## Sur la ligne de commande

Une limite d'un seul emprunt, le temps d'un essai :

@@cmd ch03/01-ligne-de-commande@@

Le premier emprunt passe (201), le second est refusé : la propriété de la ligne de commande l'emporte sur celle du fichier (3).

## Par une variable d'environnement

C'est ainsi que Docker, Kubernetes ou un serveur passent la configuration (tome 6) : `bibliotheque.duree-jours` devient `BIBLIOTHEQUE_DUREE_JOURS` (majuscules, points et tirets remplacés par `_`).

@@cmd ch03/02-variable@@

Emprunté le 1er décembre, à rendre le 15 : 14 jours au lieu de 21.

## Une valeur refusée

`@Validated` et `@Min(1)` font vérifier les réglages au démarrage. Une limite de 0 emprunt n'a pas de sens :

@@cmd ch03/03-invalide-erreur@@

L'application refuse de démarrer, et dit pourquoi. Mieux vaut un échec immédiat et clair qu'une bibliothèque qui refuse tous les emprunts sans qu'on sache pourquoi.

## Les profils

Un **profil** est un jeu de réglages qui s'ajoute aux autres. `application-prod.properties` n'est lu que si le profil `prod` est actif (`SPRING_PROFILES_ACTIVE=prod`) ; ses lignes l'emportent sur `application.properties` :

@@file properties src/main/resources/application-prod.properties@@

C'est l'équivalent des préfixes `%prod.` de Quarkus (tome 2). On l'essaie au chapitre 7, avec l'application emballée.

<div class="box tp" markdown="1">
TP guidé 3 — Régler la bibliothèque

1. Lancez avec `--bibliotheque.max-emprunts=1` et faites deux emprunts pour le membre 1.
2. Arrêtez, puis lancez avec la variable `BIBLIOTHEQUE_DUREE_JOURS=14` : lisez `finPrevue`.
3. Lancez avec `--bibliotheque.max-emprunts=0` et lisez le message d'erreur.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quel nom de variable d'environnement correspond à `bibliotheque.penalite-par-jour` ?
2. ★ Le fichier dit `max-emprunts=3`, la variable `BIBLIOTHEQUE_MAX_EMPRUNTS=2`, la ligne de commande `--bibliotheque.max-emprunts=5`. Quelle valeur l'application utilise-t-elle ?
3. ★★ Ajoutez à `BibliothequeProprietes` une contrainte : la durée d'un emprunt ne dépasse pas 60 jours. Que se passe-t-il avec `--bibliotheque.duree-jours=90` ?
</div>

<div class="box projet" markdown="1">
Mini-projet 3 ★★ — Un profil « vacances »

Créez `application-vacances.properties` : emprunts de 42 jours, 5 emprunts au plus. Lancez avec `--spring.profiles.active=vacances` et vérifiez les deux règles par des requêtes.
</div>

<div class="box retenir" markdown="1">
À retenir

- Ordre de priorité : fichier < fichier du profil < variable d'environnement < ligne de commande.
- `@ConfigurationProperties` + record + `@Validated` : des réglages typés, documentés et vérifiés au démarrage.
- `a.b-c` ↔ `A_B_C` dans l'environnement ; `--a.b-c=...` sur la ligne de commande.
- `application.properties` est lu en ISO-8859-1 ; `data.sql` doit déclarer son encodage.
</div>

# Spring Data JPA : des interfaces à la place des requêtes {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire les entités et les créer dans Oracle ;
- charger des données de démonstration ;
- déclarer un repository : une interface, sans classe ;
- dériver une requête du nom d'une méthode, ou l'écrire avec `@Query` ;
- tester la couche de données avec `@DataJpaTest`.
</div>

<div class="box clair" markdown="1">
En clair

Avec Panache (tome 2), on héritait de méthodes toutes faites. Spring Data va plus loin : on écrit une **interface**, et Spring écrit la classe au démarrage. Même les requêtes sont devinées : `findByAuteurOrderByAnnee(auteur)` devient `select ... where auteur = ? order by annee`.
</div>

## Les entités

Les entités sont du JPA standard, sans rien de propre à Spring :

@@frag java src/main/java/fr/exemple/bibliotheque/livre/Livre.java|/** Un livre|protected Livre()@@

`GenerationType.IDENTITY` confie la numérotation à Oracle (colonne *identité*, tome 4) : les lignes de `data.sql` n'ont pas à fournir d'identifiant. Un emprunt relie un livre et un membre, comme au tome 5 :

@@frag java src/main/java/fr/exemple/bibliotheque/emprunt/Emprunt.java|@Entity|protected Emprunt()@@

## Les tables et les données

`spring.jpa.hibernate.ddl-auto=create-drop` fait créer les tables par Hibernate au démarrage, et les supprimer à l'arrêt. `spring.jpa.defer-datasource-initialization=true` attend qu'elles existent pour exécuter `data.sql` :

@@file sql src/main/resources/data.sql@@

Les noms de colonnes suivent la convention de Spring Boot : `finPrevue` devient `fin_prevue`, la relation `livre` devient `livre_id`.

## Les repositories

@@frag java src/main/java/fr/exemple/bibliotheque/livre/LivreRepository.java|/**|EOF@@

`JpaRepository<Livre, Long>` (entité, type de l'identifiant) apporte `save`, `findById`, `findAll`, `count`, `delete`... Les autres méthodes sont **dérivées de leur nom** : `findBy`, `existsBy`, `countBy`, puis des propriétés de l'entité reliées par `And`, `Or`, et des mots-clés (`Containing`, `IgnoreCase`, `IsNull`, `OrderBy`...). Une faute de nom (`findByAuter`) est détectée au démarrage, pas à la première requête.

@@frag java src/main/java/fr/exemple/bibliotheque/emprunt/EmpruntRepository.java|public interface|EOF@@

`LivreId` traverse la relation (`livre.id`). Quand le nom deviendrait trop long, `@Query` reçoit la requête JPQL (tome 5), avec un paramètre nommé.

## Voir le SQL

L'option `spring.jpa.show-sql=true` imprime chaque requête envoyée à Oracle. Une recherche par auteur, puis un emprunt :

@@cmd ch04/01-sql@@

On reconnaît `findByAuteurOrderByAnnee` (le `where` et le `order by`), puis, pour l'emprunt, la lecture du livre (`findByIsbn`) et du membre (`findById`), les vérifications du service (`existsBy...` : une seule ligne demandée, `fetch first ? rows only` ; `countBy...` : un `count`), puis l'`insert`.

<div class="box piege" markdown="1">
Piège : `open-in-view`

Par défaut, Spring Boot garde la session JPA ouverte jusqu'à l'écriture du JSON (*open session in view*) : une relation paresseuse lue dans le contrôleur déclenche alors une requête en dehors de toute transaction, sans qu'on la voie. On le coupe (`spring.jpa.open-in-view=false`) : tout ce qui sera écrit en JSON est chargé dans le service ou le contrôleur, dans la transaction.
</div>

## Tester la couche de données

`@DataJpaTest` démarre une **tranche** de l'application : entités, repositories et base, sans le web ni les services. Ici, la base est un vrai Oracle, dans un conteneur lancé par Testcontainers (chapitre 6), avec les données de `data.sql`. Chaque test est annulé (*rollback*) à la fin.

@@frag java src/test/java/fr/exemple/bibliotheque/emprunt/EmpruntRepositoryTest.java|/**|EOF@@

@@cmd ch04/02-datajpatest@@

Le conteneur Oracle compte pour l'essentiel de la durée ; les tests eux-mêmes prennent quelques secondes.

<div class="box tp" markdown="1">
TP guidé 4 — Le SQL de Spring Data

1. Lancez avec `--spring.jpa.show-sql=true`.
2. Appelez `/livres?auteur=Victor Hugo` (`%20` pour l'espace) et lisez la requête dans le journal.
3. Appelez `/livres?titre=mis` : comment `IgnoreCase` se traduit-il en SQL ?
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Écrivez la méthode qui compte les livres d'un genre.
2. ★ Que renvoie `existsByIsbn`, et pourquoi est-ce mieux que `findByIsbn(...).isPresent()` ?
3. ★★ Écrivez la méthode des emprunts d'un membre qui ne sont pas encore rendus, triés par date de fin prévue.
4. ★★★ Écrivez avec `@Query` la liste des titres jamais empruntés.
</div>

<div class="box projet" markdown="1">
Mini-projet 4 ★★ — Les livres les plus empruntés

Ajoutez à `EmpruntRepository` une requête `@Query` qui renvoie, pour chaque livre, son titre et son nombre d'emprunts, du plus emprunté au moins emprunté (un record comme résultat : `select new ...`). Testez-la dans `EmpruntRepositoryTest`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Entités : du JPA standard ; `IDENTITY` laisse Oracle numéroter.
- `ddl-auto=create-drop` + `data.sql` : une base neuve à chaque démarrage, en développement seulement.
- `JpaRepository<E, ID>` : CRUD fourni ; méthodes dérivées du nom ; `@Query` pour le reste.
- `show-sql` montre le SQL ; `@DataJpaTest` teste la tranche de données.
</div>

# L'API REST : contrôleurs, validation et erreurs {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire les cinq opérations d'une ressource : lister, lire, créer, modifier, supprimer ;
- choisir le code HTTP de chaque réponse ;
- valider le corps des requêtes ;
- traduire les exceptions en réponses d'erreur standard (`ProblemDetail`).
</div>

<div class="box clair" markdown="1">
En clair

Un contrôleur reçoit la requête, la transforme en appel Java, et transforme le résultat en réponse : un code (200, 201, 204, 400, 404, 409) et un corps JSON. Il ne contient pas les règles métier : celles-ci sont dans le service ou, pour un catalogue simple, se résument à des appels au repository.
</div>

## Le contrôleur des livres

@@frag java src/main/java/fr/exemple/bibliotheque/livre/LivreController.java|/** Le catalogue|private Livre charger@@

| Spring MVC | Jakarta REST (tome 2) | Rôle |
|---|---|---|
| `@RequestMapping("/livres")` | `@Path("/livres")` | le chemin de la ressource |
| `@GetMapping`, `@PostMapping`... | `@GET`, `@POST`... | la méthode HTTP |
| `@PathVariable` | `@PathParam` | un morceau du chemin |
| `@RequestParam` | `@QueryParam` | un paramètre `?nom=valeur` |
| `@RequestBody` | (implicite) | le corps JSON |
| `ResponseEntity` | `Response` | code, en-têtes et corps |

Le corps échangé est un record, jamais l'entité : le client ne voit que ce qu'on choisit de montrer, et la validation porte sur ce qu'il envoie.

@@frag java src/main/java/fr/exemple/bibliotheque/livre/LivreDto.java|/** Ce que|public static LivreDto depuis@@

## Créer, modifier, supprimer

@@cmd ch05/01-crud@@

201 à la création, avec l'en-tête `Location` (l'option `-i` de `curl` montre les en-têtes, `grep` n'en garde que deux lignes), 200 avec le livre modifié, 204 (aucun contenu) à la suppression, puis 404 : le livre n'existe plus.

## Les erreurs

Les exceptions métier sont traduites en réponses une fois pour toutes, pour tous les contrôleurs :

@@frag java src/main/java/fr/exemple/bibliotheque/commun/GestionErreurs.java|/**|EOF@@

`ProblemDetail` est le format d'erreur normalisé du Web (RFC 9457) : `title`, `status`, `detail`, et des propriétés libres, comme ici `champs`. `@Valid` déclenche la validation du record ; une violation lève `MethodArgumentNotValidException`, traduite en 400 avec le message de chaque champ.

@@cmd ch05/02-erreurs@@

Deux erreurs, deux codes : 400 (données invalides, champ par champ, en français grâce à `spring.web.locale=fr`), 409 (Germinal est déjà emprunté : règle métier).

## Une erreur qui n'en est pas une : les accents de `curl`

On inscrit Awa une seconde fois, avec la même adresse : on attend 409.

@@cmd ch05/03-accents@@

La première réponse est un 400, au format par défaut de Spring Boot (`timestamp`, `error`, `path`) : le JSON n'a même pas pu être lu. Le journal dit pourquoi : *Invalid UTF-8*. Sous Windows, Git Bash passe les arguments de `curl` dans l'encodage de Windows : le « é » de « Koné » n'arrive pas en UTF-8. Le même texte, écrit dans un fichier (en UTF-8) et envoyé avec `--data-binary @fichier`, est lu correctement, et la règle métier répond enfin : 409.

<div class="box piege" markdown="1">
Piège : tester avec des accents sous Windows

Pour envoyer du JSON accentué depuis Git Bash, passez par un fichier (`--data-binary @fichier.json`), ou utilisez le client HTTP d'IntelliJ IDEA. L'API n'y est pour rien : un vrai client (navigateur, application) envoie de l'UTF-8.
</div>

<div class="box piege" markdown="1">
Piège : `@Valid` oublié

Sans `@Valid` devant `@RequestBody`, les annotations du record (`@NotBlank`, `@Pattern`...) ne sont pas vérifiées : un livre sans titre entre dans la base, ou casse sur une contrainte Oracle avec une erreur 500 incompréhensible. Le test `isbn_invalide_400_sans_toucher_a_la_base` du chapitre 6 garde ce point.
</div>

<div class="box tp" markdown="1">
TP guidé 5 — Le cycle de vie d'un livre

1. Créez *La Peste* (ISBN 9782070368228) avec `curl -X POST`, et lisez l'en-tête `Location` avec `curl -i`.
2. Modifiez son genre avec `PUT`, puis supprimez-le avec `DELETE`.
3. Envoyez un livre sans titre et avec un ISBN de 8 caractères : lisez les deux messages.
4. Inscrivez « Awa Koné » une seconde fois, depuis un fichier : 409.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quel code HTTP pour : une création réussie ? une suppression réussie ? un ISBN inconnu ?
2. ★ Appelez `/livres?titre=MIS`. Quel livre revient, et pourquoi malgré les majuscules ?
3. ★★ Inscrivez un nouveau membre, lisez-le par `/membres/{id}`, puis demandez le membre 99.
4. ★★★ Ajoutez `GET /membres/{id}/emprunts`, qui liste les emprunts d'un membre (404 si le membre n'existe pas).
</div>

<div class="box projet" markdown="1">
Mini-projet 5 ★★ — Pagination

Le catalogue grandira. Remplacez `findAll(Sort)` par `findAll(Pageable)` et acceptez `?page=0&size=2` : Spring Data fournit `Pageable` et `Page<Livre>`. Quelle forme prend la réponse JSON ?
</div>

<div class="box retenir" markdown="1">
À retenir

- `@RestController` + `@RequestMapping` + `@GetMapping`/`@PostMapping`/`@PutMapping`/`@DeleteMapping`.
- Des records en entrée et en sortie ; `@Valid @RequestBody` pour valider.
- `ResponseEntity.created(...)` : 201 + `Location` ; `@ResponseStatus(NO_CONTENT)` : 204.
- `@RestControllerAdvice` + `@ExceptionHandler` + `ProblemDetail` : des erreurs uniformes.
</div>

# Les tests : unitaires, tranches et application complète {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- choisir le bon niveau de test : unitaire, tranche, application complète ;
- tester un contrôleur seul avec `@WebMvcTest` et une doublure Mockito ;
- tester l'application entière sur un vrai Oracle avec Testcontainers ;
- vérifier les événements publiés.
</div>

<div class="box clair" markdown="1">
En clair

Plus un test démarre de choses, plus il est sûr et plus il est lent. Un test **unitaire** ne démarre rien (chapitre 2). Un test de **tranche** démarre une couche : le web seul (`@WebMvcTest`) ou les données seules (`@DataJpaTest`, chapitre 4). Un test **complet** (`@SpringBootTest`) démarre toute l'application, base comprise. On écrit beaucoup des premiers, quelques-uns des derniers.
</div>

## Une base pour les tests : Testcontainers

Initializr a préparé la configuration de test ; on l'a seulement adaptée à l'image Oracle de la série :

@@frag java src/test/java/fr/exemple/bibliotheque/TestcontainersConfiguration.java|/**|EOF@@

`@ServiceConnection` fait le travail de Docker Compose au chapitre 1 : Spring Boot lit l'adresse, le port et les identifiants du conteneur. Chaque exécution des tests part d'une base neuve, détruite à la fin : aucun test ne dépend de ce qu'a laissé le précédent.

<div class="box piege" markdown="1">
Piège : un conteneur partagé, arrêté trop tôt

Spring garde en cache le contexte de chaque classe de test, et les ferme tous à la fin. Si Spring arrête le conteneur en fermant le premier contexte, le second essaie ensuite de supprimer ses tables sur une base disparue : les tests passent, mais Maven attend 30 secondes avant de couper (« *Surefire is going to kill self fork JVM* »). `destroyMethod = ""` laisse l'arrêt à Testcontainers.
</div>

## La tranche web : `@WebMvcTest`

@@frag java src/test/java/fr/exemple/bibliotheque/livre/LivreControllerTest.java|/**|EOF@@

Seuls le contrôleur, `GestionErreurs` et Jackson sont chargés : pas de base, pas de service. `@MockitoBean` remplace le repository par une **doublure** dont on dicte les réponses (`when(...).thenReturn(...)`) et dont on vérifie les appels (`verify(livres, never()).save(any())`). `MockMvcTester` envoie de fausses requêtes HTTP au contrôleur, sans serveur, et `assertThat` vérifie la réponse : statut, puis un champ du JSON.

## L'application complète : `@SpringBootTest`

@@frag java src/test/java/fr/exemple/bibliotheque/BibliothequeApiTest.java|/**|EOF@@

Trois choix rendent ces tests stables :

- `bibliotheque.aujourdhui=2026-12-01` fixe la date du jour : les retards et les dates de fin ne changent pas d'un jour à l'autre ;
- `@Transactional` annule chaque test à la fin : chacun retrouve les données de `data.sql` ;
- `@RecordApplicationEvents` enregistre les événements publiés pendant le test : on vérifie qu'un emprunt réussi en publie un, et qu'un emprunt refusé n'en publie pas.

## Lancer toute la série

@@cmd ch06/01-tests@@

Douze tests, cinq classes. Les durées disent tout : les tests unitaires et la tranche web en quelques millisecondes ou secondes, la première classe qui a besoin d'Oracle porte le démarrage du conteneur. Les suivantes réutilisent le même conteneur et le même contexte Spring.

<div class="box tp" markdown="1">
TP guidé 6 — Casser, puis réparer

1. Dans `LivreDto`, retirez le `message` de `@Pattern` et relancez `./mvnw test -Dtest=LivreControllerTest` : quel test échoue, et que dit-il ?
2. Remettez le message ; relancez.
3. Lancez toute la série avec `./mvnw test` et repérez la classe qui démarre Oracle.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelle annotation pour tester un contrôleur sans base ? Pour tester un repository ?
2. ★ Pourquoi fixer la date du jour dans `BibliothequeApiTest` ?
3. ★★ Écrivez dans `LivreControllerTest` un test : `DELETE` d'un ISBN inconnu renvoie 404.
4. ★★★ Écrivez dans `BibliothequeApiTest` un test : rendre deux fois le même emprunt renvoie 409 la seconde fois.
</div>

<div class="box projet" markdown="1">
Mini-projet 6 ★★ — Tester les membres

Écrivez `MembreControllerTest` (`@WebMvcTest`) : une inscription valide (201), une adresse invalide (400, message du champ `email`), une adresse déjà utilisée (409). Le repository est une doublure.
</div>

<div class="box retenir" markdown="1">
À retenir

- Unitaire (rien), tranche (`@WebMvcTest`, `@DataJpaTest`), complet (`@SpringBootTest`).
- `@MockitoBean` remplace un bean par une doublure ; `MockMvcTester` appelle le web sans serveur.
- Testcontainers + `@ServiceConnection` : un vrai Oracle, neuf à chaque série de tests.
- Date fixée, `@Transactional`, événements enregistrés : des tests qui ne dépendent ni du jour ni de l'ordre.
</div>

# Actuator et mise en production {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- surveiller l'application : santé, informations, métriques ;
- emballer l'application dans un seul fichier `jar` ;
- la lancer avec le profil `prod` et une configuration venue de l'environnement.
</div>

<div class="box clair" markdown="1">
En clair

**Actuator** ajoute des adresses techniques sous `/actuator` : la santé de l'application et de sa base (pour Kubernetes, tome 6), ses informations, ses métriques (pour un tableau de bord). Ensuite, `./mvnw package` produit un `jar` exécutable qui contient tout, Tomcat compris : `java -jar` suffit à le lancer, sur n'importe quel serveur avec Java 17.
</div>

## Santé, informations, métriques

@@cmd ch07/01-actuator@@

`/actuator/health/db` vérifie la connexion à Oracle. `/actuator/info` reprend les propriétés `info.*`. `/actuator/metrics/bibliotheque.emprunts` est notre compteur du chapitre 2, incrémenté après le commit de l'emprunt. Les sondes de Kubernetes (tome 6) s'appellent `/actuator/health/liveness` et `/actuator/health/readiness`.

<div class="box piege" markdown="1">
Piège : ce qu'Actuator montre

`/actuator/health` avec `show-details=always` affiche aussi l'espace disque, et le chemin complet du dossier de l'application : un renseignement sur le serveur, que des inconnus n'ont pas à lire. D'autres points (`env`, `configprops`, `heapdump`) montrent la configuration, voire la mémoire, mots de passe compris. N'exposez que ce qui sert (`management.endpoints.web.exposure.include`), sans détails en production, et jamais `shutdown`.
</div>

## Le jar exécutable

@@cmd ch07/02-package@@

Le jar contient les classes de l'application et, dans `BOOT-INF/lib`, toutes ses dépendances : le pilote Oracle, Tomcat... mais pas `spring-boot-docker-compose` (la commande le cherche, et ne trouve aucune ligne) : le plugin Maven l'écarte, car en production on ne démarre pas de base avec l'application.

## Le profil `prod`

Le profil `prod` (chapitre 3) garde les tables, ne charge pas les données de démonstration, ferme Actuator. La base est donnée par trois variables d'environnement ; pour l'essai, c'est la base de développement, à l'adresse que Compose lui a donnée :

@@cmd ch07/03-prod@@

Le catalogue est vide : en production, pas de `data.sql`, et `ddl-auto=update` a créé des tables vides (la base de développement les avait supprimées à son arrêt). Le livre ajouté répond 201, et `/actuator/shutdown` n'existe plus (404). On arrête l'application, et on la relance :

@@cmd ch07/04-prod-relance@@

*La Peste* est toujours là : contrairement au développement (`create-drop`), le profil `prod` conserve les données d'un démarrage à l'autre.

<div class="box tp" markdown="1">
TP guidé 7 — En production

1. `./mvnw package -DskipTests`, puis repérez le jar dans `target/`.
2. Définissez les trois variables `SPRING_DATASOURCE_*` et `SPRING_PROFILES_ACTIVE=prod`, puis `java -jar target/bibliotheque-spring-0.0.1-SNAPSHOT.jar`.
3. Ajoutez un livre, arrêtez (`Ctrl+C`), relancez : le livre est toujours là.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Quelles adresses Actuator utiliserait Kubernetes pour ses sondes ?
2. ★ Pourquoi le jar ne contient-il pas `spring-boot-docker-compose` ?
3. ★★ En profil `prod`, que répond `/actuator/health` ? Et `/actuator/metrics` ?
4. ★★★ Écrivez le `Dockerfile` de l'application, sur le modèle de celui du tome 6.
</div>

<div class="box projet" markdown="1">
Mini-projet 7 ★★ — Une métrique de plus

Ajoutez un compteur `bibliotheque.retours`, incrémenté à chaque retour de livre (un nouvel événement `RetourEffectue`, écouté comme `EmpruntEffectue`). Vérifiez-le sur `/actuator/metrics`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Actuator : `/actuator/health` (et `/db`, `/liveness`, `/readiness`), `/info`, `/metrics`.
- N'exposer que le nécessaire ; pas de détails ni de `shutdown` en production.
- `./mvnw package` : un jar exécutable, `java -jar` le lance.
- `SPRING_PROFILES_ACTIVE=prod` + `SPRING_DATASOURCE_*` : la même application, configurée par son environnement.
</div>

# Projet de synthèse : la bibliothèque complète, et Quarkus en regard {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- dérouler une journée de la bibliothèque de bout en bout ;
- relire le service des emprunts, cœur de l'application ;
- comparer, ligne à ligne, l'application Spring Boot et celle du tome 2.
</div>

<div class="box clair" markdown="1">
En clair

Tout ce qu'on a vu se retrouve dans un seul parcours : une inscription (contrôleur, validation), un emprunt (service, règles, événement), un retour en retard (date du jour, politique de pénalité), puis les métriques. On le joue au 1er décembre 2026, date fixée par la configuration.
</div>

## Le service, relu

@@frag java src/main/java/fr/exemple/bibliotheque/emprunt/ServiceEmprunt.java|@Transactional\n    public Emprunt emprunter|private LocalDate aujourdhui@@

`@Transactional(readOnly = true)` sur la classe, `@Transactional` sur les méthodes qui écrivent : chaque appel public est une transaction, validée à la fin ou annulée si une exception sort. Dans `rendre`, aucun `save` : l'entité lue est suivie par JPA (tome 5), sa modification est écrite au commit.

## Une journée à la bibliothèque

Fatou s'inscrit et emprunte *Candide* ; on regarde les retards :

@@cmd ch08/01-scenario@@

Koffi rapporte *Germinal* avec 8 jours de retard ; on lit ses pénalités, puis on essaie de rendre le livre une seconde fois :

@@cmd ch08/02-retour@@

Le retour est daté du 1er décembre ; la pénalité reste due (4,00 €) ; plus aucun retard en cours ; le second retour est refusé (409).

## Quarkus et Spring Boot, côte à côte

| Sujet | Quarkus (tome 2) | Spring Boot (ce livre) |
|---|---|---|
| Créer le projet | code.quarkus.io | start.spring.io |
| Lancer en développement | `./mvnw quarkus:dev` (rechargement à chaud) | `./mvnw spring-boot:run` |
| Base de développement | Dev Services | Docker Compose |
| Base de test | Dev Services | Testcontainers + `@ServiceConnection` |
| Un bean | `@ApplicationScoped` | `@Component`, `@Service` |
| Fabriquer un objet | `@Produces` | `@Bean` |
| Événements | `Event<T>.fire`, `@Observes` | `ApplicationEventPublisher`, `@EventListener` |
| Ressource REST | `@Path`, `@GET`, `@PathParam` | `@RestController`, `@GetMapping`, `@PathVariable` |
| Erreurs | `@ServerExceptionMapper` | `@RestControllerAdvice`, `@ExceptionHandler` |
| Données | Panache (Active Record ou Repository) | Spring Data (interfaces, requêtes dérivées) |
| Réglages typés | `@ConfigMapping` | `@ConfigurationProperties` |
| Profils | `%dev.`, `%prod.` dans un fichier | `application-prod.properties` |
| Santé et métriques | SmallRye Health, Micrometer | Actuator, Micrometer |
| Livrable | `quarkus-app/` ou exécutable natif | jar exécutable |

Les entités, la validation, les records JSON et les tests JUnit sont **identiques**. Quarkus démarre plus vite et vise les conteneurs et le natif ; Spring Boot offre l'écosystème le plus vaste et le plus demandé. Savoir l'un, c'est déjà savoir la moitié de l'autre.

<div class="box tp" markdown="1">
TP guidé 8 — La journée complète

1. Lancez avec `--bibliotheque.aujourdhui=2026-12-01`.
2. Inscrivez un membre, faites-lui emprunter un livre, listez les retards.
3. Rendez *Germinal* (emprunt 1), lisez les pénalités du membre 2, puis la métrique `bibliotheque.emprunts`.
</div>

<div class="box exo" markdown="1">
Exercices

1. ★ Dans `rendre`, pourquoi n'y a-t-il pas d'appel à `save` ?
2. ★★ Rejouez la journée avec `--bibliotheque.politique=clemente`. Combien doit Koffi ?
3. ★★ Que se passe-t-il si Fatou tente d'emprunter *Candide* une seconde fois ? Et un quatrième livre ?
</div>

<div class="box projet" markdown="1">
Mini-projet 8 ★★★ — Les réservations

Un membre peut réserver un livre déjà emprunté ; au retour du livre, la réservation la plus ancienne devient un emprunt. Écrivez l'entité `Reservation`, son repository, `POST /reservations`, et l'écouteur qui transforme la réservation à chaque retour (un événement `RetourEffectue`). Testez-le dans `BibliothequeApiTest`.
</div>

<div class="box retenir" markdown="1">
À retenir

- Contrôleur (HTTP) → service (règles, transaction) → repository (données) ; les événements relient sans dépendre.
- La date du jour, injectée par une `Clock`, rend l'application testable et démontrable.
- Quarkus et Spring Boot partagent JPA, Bean Validation, JSON et JUnit ; seuls l'injection, le web et les outils changent de nom.
</div>

# Corrigés des exercices et des mini-projets {.annexe .a}

Les corrigés sont des réponses rédigées. Ceux qui s'appuient sur une commande ont été exécutés : leur résultat est imprimé. Le code proposé pour les autres n'a pas été exécuté pour ce livre (« non exécuté ») ; les résultats vérifiés sont ceux des chapitres et des 12 tests du projet.

## Chapitre 0

**Exercice 1** — Le parent `spring-boot-starter-parent` déclare les versions de toutes les bibliothèques qu'il connaît (section `dependencyManagement`), choisies pour fonctionner ensemble. Changer la version du parent met tout à jour d'un coup.

**Exercice 2** — `spring-boot-starter-webmvc` pour l'API REST ; `spring-boot-starter-data-jpa` pour Spring Data JPA (avec Hibernate et HikariCP).

**Exercice 3** — Deux dépendances : `spring-boot-starter-webmvc` et, pour les tests, `spring-boot-starter-webmvc-test` (non exécuté).

**Mini-projet 0** — `quarkus-rest-jackson` → `spring-boot-starter-webmvc` ; `quarkus-hibernate-orm-panache` → `spring-boot-starter-data-jpa` ; `quarkus-hibernate-validator` → `spring-boot-starter-validation` ; `quarkus-jdbc-postgresql` → le pilote seul (`ojdbc17` ici) ; `quarkus-junit5` + `rest-assured` → `spring-boot-starter-webmvc-test`.

## Chapitre 1

**Exercice 1** — `@SpringBootApplication` ne cherche les classes annotées que dans son propre paquet (`fr.exemple.bibliotheque`) et ses sous-paquets. `fr.exemple.autre` est à côté, pas dessous : le contrôleur n'est jamais créé, et ses adresses répondent 404.

**Exercice 2** — À ne déclarer le conteneur prêt que lorsque la base accepte des connexions ; Spring Boot attend cet état avant de connecter l'application.

**Exercice 3** — Dans `application.properties` : `bibliotheque.version=1.0` ; dans le contrôleur, un second paramètre `@Value("${bibliotheque.version}") String version` et un champ `version` dans le record `Accueil` (non exécuté).

**Mini-projet 1** — Avec Oracle arrêté (`stop`), Spring Boot le redémarre (`docker compose up`) et attend la sonde : la base existe déjà, le démarrage est plus court qu'au premier lancement (non exécuté). `down` supprime le conteneur : le démarrage suivant recrée tout, comme au chapitre 1 (environ deux minutes).

## Chapitre 2

**Exercice 1** — Il crée un objet de la classe au démarrage (un seul, par défaut), en passant au constructeur les beans qu'il demande, et le passe à son tour à ceux qui le demandent.

**Exercice 2** — `Clock` est une classe du JDK : on ne peut pas y ajouter d'annotation. La méthode `@Bean` dit comment la fabriquer ; elle permet aussi de choisir entre l'horloge réelle et une date fixe.

**Exercice 3** — 8 jours × 1 € = 8 € :

@@cmd ch02/x01-penalite@@

**Exercice 4** — Le démarrage échoue : le constructeur de `ServiceEmprunt` demande une `PolitiqueRetard` et en trouve deux. Avec `@Primary` sur `PolitiqueStandard`, c'est elle qui est injectée ; `PolitiqueClemente` reste un bean, utilisable avec `@Qualifier` (non exécuté).

**Mini-projet 2** — Un `@Component` dont la méthode `@TransactionalEventListener void surEmprunt(EmpruntEffectue e)` compte `emprunts.countByMembreIdAndRetourIsNull(e.idMembre())` et écrit `LOG.warn(...)` quand le nombre atteint `proprietes.maxEmprunts()` (non exécuté).

## Chapitre 3

**Exercice 1** — `BIBLIOTHEQUE_PENALITE_PAR_JOUR`.

**Exercice 2** — 5 : la ligne de commande l'emporte sur la variable, qui l'emporte sur le fichier.

**Exercice 3** — `@DefaultValue("21") @Positive @Max(60) int dureeJours` ; avec 90, le démarrage échoue avec le même rapport que pour `max-emprunts=0`, sur la propriété `bibliotheque.dureeJours` (non exécuté).

**Mini-projet 3** — `application-vacances.properties` contient `bibliotheque.duree-jours=42` et `bibliotheque.max-emprunts=5`. Un emprunt du 1er décembre doit revenir le 12 janvier ; le cinquième emprunt passe, le sixième reçoit 409 (non exécuté).

## Chapitre 4

**Exercice 1** — `long countByGenre(String genre);`

**Exercice 2** — Un `boolean`. La requête produite ne lit que l'identifiant et s'arrête à la première ligne trouvée (`fetch first ? rows only`, chapitre 4).

**Exercice 3** — `List<Emprunt> findByMembreIdAndRetourIsNullOrderByFinPrevue(Long idMembre);` (non exécuté).

**Exercice 4** — `@Query("select l.titre from Livre l where not exists (select e from Emprunt e where e.livre = l)") List<String> jamaisEmpruntes();` (non exécuté).

**Mini-projet 4** — `record Popularite(String titre, long emprunts)` et `@Query("select new fr.exemple.bibliotheque.emprunt.Popularite(e.livre.titre, count(e)) from Emprunt e group by e.livre.titre order by count(e) desc")`. Avec `data.sql`, une seule ligne : Germinal, 1 (non exécuté).

## Chapitre 5

**Exercice 1** — 201 Created ; 204 No Content ; 404 Not Found.

**Exercice 2** — *Les Misérables* : `Containing` cherche le morceau n'importe où dans le titre, et `IgnoreCase` ne tient pas compte des majuscules.

@@cmd ch05/x01-titre@@

**Exercice 3** — Le nouveau membre reçoit le numéro 3 ; le membre 99 n'existe pas :

@@cmd ch05/x02-membres@@

**Exercice 4** — Dans `MembreController`, injecter aussi `EmpruntRepository` ; `@GetMapping("/{id}/emprunts")` vérifie `membres.existsById(id)` (sinon `RessourceIntrouvableException`), puis renvoie `emprunts.findByMembreId(id)` converti en `EmpruntDto` (non exécuté).

**Mini-projet 5** — `public Page<LivreDto> lister(Pageable page)` et `livres.findAll(page).map(LivreDto::depuis)`. La réponse contient la liste `content` (les livres de la page) et les informations de pagination : taille, numéro de page, nombre total de livres et de pages (non exécuté).

## Chapitre 6

**Exercice 1** — `@WebMvcTest` ; `@DataJpaTest`.

**Exercice 2** — Les retards, les pénalités et les dates de fin dépendent du jour : sans date fixe, un test vert aujourd'hui échouerait dans un mois.

**Exercice 3** — `when(livres.findByIsbn("0000000000000")).thenReturn(Optional.empty());` puis `assertThat(mvc.delete().uri("/livres/0000000000000")).hasStatus(HttpStatus.NOT_FOUND);` (non exécuté).

**Exercice 4** — `mvc.post().uri("/emprunts/1/retour")` deux fois : 200, puis 409 avec `detail` = « l'emprunt n° 1 est déjà rendu » (non exécuté ; le comportement est celui du chapitre 8).

**Mini-projet 6** — Même structure que `LivreControllerTest`, avec `@WebMvcTest(MembreController.class)`, `@MockitoBean MembreRepository`, `when(membres.existsByEmail(...))` et `when(membres.save(any()))` (non exécuté).

## Chapitre 7

**Exercice 1** — `/actuator/health/liveness` et `/actuator/health/readiness`.

**Exercice 2** — Le plugin Maven de Spring Boot l'écarte : ce module ne sert qu'en développement, pour démarrer la base avec l'application.

**Exercice 3** — La santé, sans détails ; les métriques ne sont plus exposées :

@@cmd ch07/x01-prod-actuator@@

**Exercice 4** — `FROM eclipse-temurin:17-jre`, `COPY target/bibliotheque-spring-0.0.1-SNAPSHOT.jar /app/app.jar`, `EXPOSE 8080`, `USER 1001`, `ENTRYPOINT ["java", "-jar", "/app/app.jar"]` ; la configuration arrive par `-e SPRING_PROFILES_ACTIVE=prod -e SPRING_DATASOURCE_URL=...` (non exécuté).

**Mini-projet 7** — Un record `RetourEffectue(Long idEmprunt)` publié par `rendre`, et dans `JournalEmprunts` un second compteur et une seconde méthode `@TransactionalEventListener` (non exécuté).

## Chapitre 8

**Exercice 1** — L'emprunt a été lu dans la transaction : JPA le suit, et écrit sa modification au commit (tome 5).

**Exercice 2** — (8 − 3) × 0,50 = 2,50 € :

@@cmd ch08/x01-clemente@@

**Exercice 3** — *Candide* une seconde fois : 409, le livre est déjà emprunté. Un quatrième livre : 409, limite atteinte.

@@cmd ch08/x02-limites@@

**Mini-projet 8** — Entité `Reservation` (livre, membre, date) ; `ReservationRepository.findFirstByLivreIdOrderByDate(...)` ; un écouteur de `RetourEffectue` qui, s'il trouve une réservation, appelle `service.emprunter(...)` pour son membre et supprime la réservation (non exécuté).

# Aide-mémoire : annotations et propriétés {.annexe .b}

## Commandes

| Commande | Effet |
|---|---|
| `./mvnw spring-boot:run` | lancer en développement (Compose démarre la base) |
| `./mvnw spring-boot:run -Dspring-boot.run.arguments="--a.b=c"` | avec des propriétés |
| `./mvnw test` / `-Dtest=Classe` | tous les tests / une classe |
| `./mvnw package` | le jar exécutable, dans `target/` |
| `java -jar target/app.jar --a.b=c` | lancer le jar |
| `docker compose ps` / `down` | la base de développement / la supprimer |

## Annotations

| Annotation | Rôle |
|---|---|
| `@SpringBootApplication` | point d'entrée, auto-configuration |
| `@Component`, `@Service` | un bean |
| `@Configuration` + `@Bean` | fabriquer un bean |
| `@ConditionalOnProperty` | un bean selon une propriété |
| `@ConfigurationProperties` + `@Validated` | réglages typés et vérifiés |
| `@Value("${...}")` | une propriété |
| `@RestController`, `@RequestMapping` | un contrôleur REST |
| `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` | une opération |
| `@PathVariable`, `@RequestParam`, `@RequestBody` | les entrées |
| `@Valid` | valider le corps |
| `@ResponseStatus` | le code HTTP |
| `@RestControllerAdvice` + `@ExceptionHandler` | traduire les exceptions |
| `@Transactional` | une transaction |
| `@Query` | une requête JPQL écrite |
| `@TransactionalEventListener`, `@EventListener` | écouter un événement |
| `@SpringBootTest`, `@WebMvcTest`, `@DataJpaTest` | test complet, tranche web, tranche données |
| `@MockitoBean` | une doublure |
| `@ServiceConnection` | connecter un conteneur de test |

## Propriétés

| Propriété | Rôle |
|---|---|
| `server.port` | le port (8080) |
| `spring.datasource.url`, `.username`, `.password` | la base |
| `spring.jpa.hibernate.ddl-auto` | `create-drop`, `update`, `validate`, `none` |
| `spring.jpa.show-sql` | imprimer le SQL |
| `spring.jpa.open-in-view` | à mettre à `false` |
| `spring.sql.init.mode`, `.encoding` | exécuter `data.sql`, son encodage |
| `spring.profiles.active` | les profils actifs |
| `spring.docker.compose.lifecycle-management` | `start-and-stop`, `start-only`, `none` |
| `management.endpoints.web.exposure.include` | les points Actuator exposés |
| `management.endpoint.health.show-details` | `never`, `always` |
| `logging.level.<paquet>` | le niveau du journal |

# Sources {.annexe .c}

Ce livre a été écrit à partir des ouvrages et documents suivants, reformulés et appliqués à l'exemple de la bibliothèque ; aucun exemple, texte ni jeu de données n'en est repris, et tout le code a été écrit et exécuté pour ce livre.

| Chapitres | Ouvrage |
|---|---|
| 0 à 8 | Christian Ullenboom, *Spring Boot 3 and Spring Framework 6*, Rheinwerk Publishing — conteneur Spring, configuration, Spring Data, Spring Web, tests, Actuator (ce livre suit Spring Boot 4.2 : starters par module, `@MockitoBean`, `MockMvcTester`). |
| 0 à 8 | Documentation de référence de Spring Boot — https://docs.spring.io/spring-boot/ |
| 4 | Documentation de Spring Data JPA (requêtes dérivées, `@Query`) — https://docs.spring.io/spring-data/jpa/reference/ |
| 1, 6 | Spring Boot et Docker Compose, Testcontainers — https://docs.spring.io/spring-boot/reference/features/dev-services.html et https://java.testcontainers.org/ |
| 5 | RFC 9457, *Problem Details for HTTP APIs* — https://www.rfc-editor.org/rfc/rfc9457 |
| 0 à 8 | Les tomes précédents de la série : *Quarkus* (la même API), *JPA approfondi* (entités, transactions), *SQL et Oracle* (Oracle, colonnes identité), *Docker et Kubernetes* (conteneurs, sondes). |
