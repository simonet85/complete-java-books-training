% Spring avancé
<style>
/* propre au tome Spring avancé : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.1pt; line-height: 1.28; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.3pt; line-height: 1.23; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
td:first-child code { white-space: nowrap; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Spring<br>avancé</div>
  <div class="s">AOP et proxys, transactions et propagation,<br>cache Redis, planification, Spring Batch, Actuator</div>
  <div class="rule"></div>
  <div class="m">Java 17 · Spring Boot 4.2 · Redis 7 · Spring Batch 6.1 · Testcontainers<br>Projet fil rouge : la bibliothèque, instrumentée sans être réécrite</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le vingt-troisième de la série. Les tomes précédents ont construit la bibliothèque, l'ont testée, conteneurisée, sécurisée et observée. Ce tome-ci ne change ni le modèle métier ni les écrans : il ajoute les mécanismes qui font la différence entre une application qui fonctionne sur un poste et une application qui tient en production. **AOP**, **transactions**, **cache**, **planification**, **traitement par lots** et **points de contrôle** sont les six sujets du programme.

Le fil rouge reste la bibliothèque : livres, adhérents, emprunts, amendes. Le code est un projet Spring Boot autonome, avec H2 pour la persistance, Redis pour le cache et le verrou, et un serveur HTTP sur le port 8097. Chaque chapitre part d'un problème concret, montre l'annotation ou l'API, puis prouve le comportement par une commande exécutée. Les résultats ne sont pas des illustrations : ils sortent du dossier `sorties/`, écrit par la campagne.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Des sorties réelles, pas des sorties idéales

Toutes les commandes du livre ont été exécutées, et chaque bloc **Résultat** est leur sortie réelle : 19 tests passent, les deux lectures du cache ne touchent la base qu'une fois, l'emprunt invalide la clé après commit, le job d'amendes écrit 2 lignes puis 0 à la relance. La campagne repart d'une base vide, d'un Redis vide et d'une horloge fixée au 20 décembre 2026. Les durées Maven et les identifiants de threads ne sont pas reproduits : ils varient d'une machine à l'autre.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Docker et Python 3. Docker fait tourner Redis 7 sur le port 6380 ; l'application utilise H2 dans un fichier local et Redis dans la base logique 1. Git Bash exécute les scripts de campagne. Une connexion Internet est nécessaire au premier lancement, pour télécharger les dépendances Maven et l'image Redis.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Observer le cadre</p>
<p><span class="n">1</span>L'atelier : un socle pour observer Spring</p>
<p><span class="n">2</span>AOP et proxys : ce que le conteneur interpose</p>
<p><span class="n">3</span>Transactions et propagation</p>
<p class="tp-part">Accélérer sans mentir</p>
<p><span class="n">4</span>Cache Redis : la première lecture paie</p>
<p><span class="n">5</span>Invalider après le commit</p>
<p><span class="n">6</span>Planification et verrou distribué</p>
<p class="tp-part">Traiter en masse et vérifier</p>
<p><span class="n">7</span>Spring Batch : le job des amendes</p>
<p><span class="n">8</span>Relancer sans doubler</p>
<p><span class="n">9</span>Santé, métriques et surface d'observation</p>
<p><span class="n">10</span>Campagne complète et bilan</p>
<p><span class="n">A</span>Corrigés des exercices</p>
<p><span class="n">B</span>Aide-mémoire : annotations, Redis, endpoints</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

Le projet est dans `code/bibliotheque-spring-avance`. Il tient en 41 fichiers Java de production et 7 de test, répartis par responsabilité :

| Paquet | Contenu |
|---|---|
| `livre`, `membre`, `emprunt` | entités JPA, dépôts, service d'emprunt, vues JSON |
| `catalogue` | lectures mémoïsables et compteur de lectures base |
| `aop` | annotation `@Surveille`, aspect `@Around`, service de démonstration |
| `audit` | journal d'audit et scénarios de propagation |
| `cache` | configuration Redis et écouteur d'invalidation |
| `planification` | tâche `@Scheduled` et verrou Redis |
| `batch` | job, step, lecteur JDBC, processeur d'amendes, contrôleur |
| `commun` | horloge fixe, exception métier, gestionnaire d'erreurs |
| `demo` | contrôleurs de démonstration et vue `/etat` |

Trois commandes suffisent pour explorer : `./mvnw test` pour les 19 tests, `docker compose up -d` pour Redis, et `python executer.py` pour rejouer toute la campagne et réécrire `sorties/`. L'application se lance avec `java -jar target/bibliotheque-spring-avance-0.0.1-SNAPSHOT.jar` après `./mvnw -DskipTests package`.

Le socle commun mérite un coup d'œil : l'horloge est **fixe**, pas système :

@@frag java commun/HorlogeConfiguration.java|@Bean|EOF@@

Cette horloge rend les démonstrations reproductibles : au 20 décembre 2026, l'emprunt du 1<sup>er</sup> novembre a 28 jours de retard, celui du 20 novembre en a 9. Sans elle, les montants changeraient chaque jour et le livre ne pourrait pas citer de résultats stables.

</section>

# L'atelier : un socle pour observer Spring {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lancer l'application et lire son état initial ;
- situer les six mécanismes du tome dans le projet ;
- vérifier la chaîne Java, Maven et les 19 tests ;
- comprendre pourquoi une horloge fixe et une base remise à zéro rendent les preuves reproductibles.
</div>

<div class="box clair" markdown="1">
En clair

Spring n'est pas une bibliothèque qu'on appelle : c'est un **conteneur** qui instancie vos classes, les assemble et interpose des objets intermédiaires. La plupart des fonctionnalités avancées — transactions, cache, aspects, planification — reposent sur ce mécanisme de **proxy**. Comprendre un seul schéma mental, le proxy, permet ensuite de comprendre pourquoi une annotation fonctionne ici et pas là. Ce chapitre installe l'atelier et son état de référence : quatre livres, deux emprunts en cours, aucune amende, aucune ligne d'audit.
</div>

## Ce que l'atelier contient

L'application est un serveur Spring Boot 4.2 qui expose des routes JSON. Elle utilise H2 en fichier pour ne pas dépendre d'un SGBD externe, Redis 7 pour le cache et le verrou, et Spring Batch pour les amendes. Le fichier `application.properties` fixe les ports et les règles :

@@frag properties application.properties|# --- Redis et cache|# --- Spring Batch@@

La base Redis logique `1` isole l'atelier d'autres usages sur la même instance. Le préfixe `biblio:` rend les clés lisibles dans `redis-cli`. Le cache a une durée de vie de 60 secondes, valeur volontairement courte pour observer les expirations.

## Vérifier la chaîne

Trois commandes mesurent le point de départ. La première donne les versions :

@@cmd ch01/01-versions@@

La deuxième exécute la suite complète et lit les rapports Surefire :

@@cmd ch01/02-tests@@

La troisième interroge la vue métier `/etat`, qui agrège quatre compteurs :

@@cmd ch01/03-etat-initial@@

Quatre livres, deux emprunts non rendus, aucune amende, aucune ligne d'audit : c'est l'état de `data.sql`, chargé au démarrage. Les deux emprunts en cours sont ceux d'Alice et de Bob ; l'emprunt 3 est déjà rendu et ne compte pas. Les amendes seront créées par le job du chapitre 7, pas par le chargement initial.

## Les six mécanismes du tome

| Mécanisme | Annotation ou API | Question à laquelle il répond |
|---|---|---|
| AOP | `@Aspect`, `@Around`, `@Surveille` | comment ajouter un comportement sans modifier la méthode ? |
| Transaction | `@Transactional`, `Propagation` | quelles écritures vivent et meurent ensemble ? |
| Cache | `@Cacheable`, `CacheManager` | comment éviter de recalculer une lecture ? |
| Invalidation | `@TransactionalEventListener` | quand retirer une valeur devenue fausse ? |
| Planification | `@Scheduled`, verrou Redis | comment exécuter une tâche récurrente une seule fois ? |
| Batch | `Job`, `Step`, `chunk` | comment traiter un stock de données par blocs ? |

Ces mécanismes ne sont pas indépendants. Le cache s'appuie sur le proxy ; l'invalidation s'appuie sur la transaction ; le verrou protège une tâche planifiée ; le batch utilise les transactions par chunk. Le tome les présente dans cet ordre parce que chacun réutilise le précédent.

<div class="box piege" markdown="1">
Piège : confondre « ça marche » et « c'est prouvé »

Une application qui répond `200` ne prouve pas que le cache fonctionne, ni que la transaction a été appliquée. Il faut une **observation** : un compteur de lectures base, une clé Redis absente, un nombre d'écritures Batch. Tout le tome consiste à rendre ces observations visibles et stables. La vue `/etat` et les contrôleurs de démonstration existent pour cela ; ils ne font pas partie du métier.
</div>

## TP guidé : lire un état, pas un log

1. Démarrez Redis : `docker compose up -d`.
2. Construisez le jar : `./mvnw -DskipTests package`.
3. Lancez le jar et attendez que `/etat` réponde.
4. Appelez `GET /etat` : vous devez retrouver les quatre compteurs du résultat ci-dessus.
5. Appelez deux fois `GET /livres/9782221256107` : la première lecture touche la base, la seconde viendra du cache au chapitre 4.
6. Arrêtez l'application : `Ctrl+C`. Redis peut rester démarré.

La campagne automatisée fait exactement ces étapes, plus la remise à zéro de `donnees/` et de Redis. C'est ce qui garantit que les identifiants d'emprunt repartent de 10 et que les résultats sont comparables d'un chapitre à l'autre.

## Exercices

★ **1.1** Combinez `/etat` et `/livres` : combien de livres sont indisponibles ? Lequel ?

★★ **1.2** Pourquoi la campagne supprime-t-elle le dossier `donnees/` avant de construire le jar, alors que H2 pourrait réutiliser le fichier ?

★★★ **1.3** Proposez deux compteurs supplémentaires qui rendraient observables la planification et le cache sans lire les logs. Où les brancheriez-vous ?

## Mini-projet

Écrivez un script `etat.sh` qui appelle `/etat` et affiche une ligne par compteur, dans un ordre stable. Il doit échouer avec un code non nul si un compteur est négatif. Ce script servira de sonde dans la campagne du chapitre 10.

## À retenir

- Spring est un conteneur qui assemble et interpose ; les mécanismes avancés passent par des proxys.
- L'état initial est stable : 4 livres, 2 emprunts, 0 amende, 0 audit.
- Une preuve est une observation chiffrée, pas un code HTTP.
- Une horloge fixe et une remise à zéro rendent la campagne reproductible.

# AOP et proxys : ce que le conteneur interpose {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- écrire une annotation métier et un aspect `@Around` ;
- expliquer pourquoi le conteneur injecte un proxy et non l'objet nu ;
- mesurer la différence entre appel externe, appel direct et auto-invocation ;
- reconnaître les limites d'un proxy CGLIB.
</div>

<div class="box clair" markdown="1">
En clair

L'**AOP** (programmation orientée aspect) sert à appliquer un même comportement transversal — journalisation, mesure, sécurité, transaction — à plusieurs méthodes sans le copier dans chacune. Spring réalise cela en enveloppant le bean dans un **proxy** : l'appelant croit appeler le service, mais il appelle d'abord l'intercepteur, qui décide d'exécuter ou non la méthode cible. L'aspect ne voit que les appels qui **traversent le proxy**. Un appel interne `this.methode()` ne le traverse pas.
</div>

## Une annotation, un aspect

L'annotation `@Surveille` porte un nom de compteur. Elle est conservée à l'exécution, sinon l'aspect ne pourrait pas la lire :

@@file java aop/Surveille.java@@

L'aspect intercepte toutes les méthodes annotées. Il mesure la durée, incrémente un compteur et laisse l'exception remonter :

@@frag java aop/SurveillanceAspect.java|@Around|public long executions@@

`@Around` reçoit un `ProceedingJoinPoint` : c'est le point d'entrée vers la méthode réelle. `proceed()` exécute la cible. Le `finally` garantit la mesure même si la méthode lève une exception. `@Order(1)` fixe la priorité si plusieurs aspects visent la même méthode.

Le service de démonstration expose trois chemins :

@@file java aop/DemoAopService.java@@

- `appeleeParLeControleur()` est appelée depuis l'extérieur : le proxy s'applique.
- `methodeInterne()` est aussi appelée depuis l'extérieur : le proxy s'applique.
- `appeleeEnInterne()` appelle `this.methodeInterne()` : le proxy est contourné.

@@fig proxy|Le contrôleur reçoit un proxy, pas le service nu. Les deux premiers appels passent par l'aspect ; l'auto-invocation reste dans l'objet cible et n'exécute aucun conseil.@@

## Mesurer les trois chemins

Le contrôleur remet les compteurs à zéro, effectue les trois appels et renvoie les différences :

@@cmd ch02/01-aop@@

Trois appels à `methodeInterne`, mais `internesComptes` vaut 1. Le premier appel direct est compté ; l'auto-invocation ne l'est pas. `externesComptes` vaut 1 pour un seul appel externe. Le résultat est volontairement contre-intuitif : le code source contient trois exécutions de la méthode annotée, l'aspect n'en voit qu'une.

## Pourquoi le proxy change de type

Par défaut, Spring AOP crée un proxy **CGLIB**, sous-classe de la classe cible. Le bean injecté est donc une sous-classe, pas l'instance créée par le constructeur. Deux conséquences pratiques :

1. Une classe `final` ne peut pas être sous-classée : l'aspect ne s'applique pas.
2. Une méthode `final`, `private` ou `static` ne peut pas être interceptée : CGLIB ne peut pas la redéfinir.

Si la classe implémente une interface, Spring peut choisir un proxy JDK, qui n'expose que les méthodes de l'interface. Un contrôleur qui injecte le type concret échoue alors avec un `ClassCastException`. La règle d'atelier : injecter des types concrets quand on utilise CGLIB, ou programmer contre l'interface quand on choisit JDK. Le défaut de Spring Boot 4 est CGLIB.

## Les tests de l'aspect

Deux tests isolent les deux comportements :

@@file java aop/SurveillanceAspectTest.java@@

Le premier appelle une seule fois `appeleeParLeControleur` et attend 1. Le second appelle `methodeInterne` puis `appeleeEnInterne` et attend 1, pas 2. Ces tests documentent le proxy mieux qu'un commentaire : ils échoueraient si quelqu'un remplaçait l'auto-invocation par un appel au proxy.

<div class="box piege" markdown="1">
Piège : l'auto-invocation

C'est la cause n°1 des annotations « qui ne marchent pas ». `this.methode()` ne repasse pas par le proxy. Les solutions sont : déplacer la méthode dans un autre bean, injecter le proxy dans lui-même (déconseillé), ou utiliser `AopContext.currentProxy()` avec `exposeProxy=true` (fragile). La meilleure solution reste de **changer de bean** : un service d'audit séparé, comme au chapitre suivant.
</div>

## TP guidé : ajouter un aspect de journalisation

1. Créez `@Trace` avec un niveau et un booléen `arguments`.
2. Écrivez un aspect `@Around("@annotation(trace)")` qui journalise le nom de la méthode et la durée.
3. Annotez `CatalogueService.parIsbn`.
4. Appelez `/livres/{isbn}` et vérifiez que la trace apparaît une fois par appel externe.
5. Appelez la méthode depuis une autre méthode du même service : la trace ne doit pas apparaître.

## Exercices

★ **2.1** Pourquoi `SurveillanceAspect` utilise-t-il un `ConcurrentHashMap` et des `AtomicLong` plutôt qu'un `HashMap` et des `long` ?

★★ **2.2** Le contrôleur remet-il les compteurs à zéro ? Si non, comment interpréter `externesComptes` d'un deuxième appel ?

★★★ **2.3** Un aspect `@Around` peut décider de ne pas appeler `proceed()`. Donnez un cas métier où c'est légitime et un cas où c'est dangereux.

## Mini-projet

Remplacez les compteurs en mémoire par un `MeterRegistry` Micrometer : un compteur `aop.executions` étiqueté par nom. Exposez le résultat via `/actuator/metrics/aop.executions`. Vous relierez ainsi l'AOP au chapitre 9.

## À retenir

- Spring AOP interpose un proxy ; l'aspect ne voit que les appels qui le traversent.
- `@Around` + `proceed()` permet de mesurer, court-circuiter ou enrichir un appel.
- L'auto-invocation contourne le proxy : aspect, transaction et cache ne s'appliquent pas.
- Un test qui compte les exécutions vaut mieux qu'une affirmation dans un commentaire.

# Transactions et propagation {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- expliquer ce qu'une transaction ajoute à un appel de méthode ;
- distinguer `REQUIRED` et `REQUIRES_NEW` par une expérience ;
- comprendre pourquoi une exception métier annule les écritures ;
- reconnaître les cas où la propagation est ignorée.
</div>

<div class="box clair" markdown="1">
En clair

Une **transaction** regroupe des écritures en une unité : soit toutes sont visibles, soit aucune. Spring ouvre et ferme la transaction autour de la méthode grâce au même proxy que l'AOP. `REQUIRED` rejoint la transaction en cours si elle existe, sinon en ouvre une. `REQUIRES_NEW` suspend la transaction en cours et en ouvre une indépendante : elle peut être validée même si l'appelante échoue. C'est ce comportement que l'atelier mesure avec le journal d'audit.
</div>

## Un journal, deux propagations

`JournalAuditService` expose deux méthodes qui écrivent la même ligne, mais dans deux transactions différentes :

@@frag java audit/JournalAuditService.java|@Transactional(propagation = Propagation.REQUIRES_NEW)|private void ecrire@@

`ecrire` est privée et appelée depuis les deux méthodes publiques : l'appel est interne au bean, mais les méthodes publiques ont déjà été interceptées par le proxy. La propagation est donc appliquée à l'entrée, pas à l'écriture elle-même.

Le service de démonstration ouvre une transaction, écrit, puis lève une exception métier **non vérifiée** :

@@file java audit/ServiceTransactionDemo.java@@

`RegleMetierException` étend `RuntimeException`. Par défaut, Spring annule la transaction sur une exception non vérifiée. Les trois scénarios ne diffèrent que par la propagation et le chemin d'appel.

## Trois scénarios, trois résultats

@@fig propagation|REQUIRES_NEW valide la ligne d'audit avant le rollback de l'appelante. REQUIRED la place dans la même transaction : elle disparaît. L'auto-invocation ne traverse pas le proxy : la propagation demandée n'est jamais appliquée.@@

Premier scénario : audit dans une nouvelle transaction.

@@cmd ch03/01-nouvelle@@

La ligne d'audit est validée par la transaction interne avant que l'exception n'annule la transaction externe. `lignesConservees` vaut 1 : le journal garde la trace de l'opération, même si l'opération a échoué. C'est le comportement attendu d'un audit de sécurité.

Deuxième scénario : audit dans la transaction courante.

@@cmd ch03/02-courante@@

La ligne rejoint la transaction appelante. Quand celle-ci est annulée, la ligne disparaît avec elle : `lignesConservees` vaut 0. C'est cohérent : l'audit n'est pas indépendant du métier, il en fait partie.

Troisième scénario : auto-invocation.

@@cmd ch03/03-auto@@

`autoInvocationIgnoreLeProxy` appelle `ecrireEnNouvelleTransaction()` par `this`. Le proxy n'est pas traversé, l'annotation `REQUIRES_NEW` n'est jamais lue, la ligne rejoint la transaction courante et disparaît. Le code **semble** demander une nouvelle transaction ; le résultat prouve le contraire.

## Ce que le proxy transactionnel fait exactement

À l'entrée d'une méthode `@Transactional`, l'intercepteur :

1. demande au `PlatformTransactionManager` une transaction selon la propagation ;
2. exécute la méthode ;
3. valide si aucune exception bloquante n'est levée ;
4. annule si une `RuntimeException` ou une `Error` remonte.

Le point 4 explique pourquoi `RegleMetierException` provoque le rollback. Une exception **vérifiée** (`throws IOException`) ne le provoquerait pas, sauf `rollbackFor = Exception.class`. Une exception attrapée dans la méthode ne le provoque pas non plus : l'intercepteur ne la voit pas.

`readOnly = true` est une indication, pas une garantie. Hibernate peut désactiver le dirty checking, mais rien n'empêche un `save` dans une transaction read-only selon le fournisseur. Le code doit rester honnête : ne pas écrire dans une méthode déclarée en lecture.

## Les tests de propagation

Trois tests vérifient les trois devenirs :

@@file java audit/ServiceTransactionDemoTest.java@@

Ils comptent les lignes **avant** et **après** l'exception. Le test `uneNouvelleTransactionSurvitAuRollback` attend `avant + 1` ; les deux autres attendent `avant`. Ces tests ne dépendent pas de l'ordre d'exécution : ils comparent des différences, pas des valeurs absolues.

<div class="box piege" markdown="1">
Piège : la transaction n'est pas une propriété de l'objet

Une méthode `@Transactional` appelée par `this` n'ouvre aucune transaction. Une méthode privée ne peut pas être interceptée. Une méthode appelée depuis un autre thread ne partage pas la transaction. Enfin, une méthode `@Transactional` appelée depuis un contrôleur passe par le proxy, mais l'appel depuis un `@PostConstruct` ou un listener non Spring peut ne pas passer. La règle est toujours la même : **vérifier qui appelle**.
</div>

## TP guidé : un audit qui survit

1. Créez un service `AuditEchec` avec une méthode `REQUIRES_NEW`.
2. Dans `ServiceEmprunt.emprunter`, appelez-le juste avant de lever `QUOTA_ATTEINT`.
3. Vérifiez que la ligne d'audit reste en base après le refus.
4. Déplacez l'appel dans la même classe, par `this` : la ligne doit disparaître.
5. Expliquez la différence en une phrase.

## Exercices

★ **3.1** Pourquoi `JournalAuditService.ecrire` est-elle privée ? Que se passerait-il si elle était publique et annotée `REQUIRES_NEW`, appelée par `enregistrerAvecLaTransaction` ?

★★ **3.2** Une exception vérifiée est levée dans une méthode `@Transactional`. Que fait Spring par défaut ? Comment changer ce comportement ?

★★★ **3.3** Deux threads appellent simultanément `emprunter` sur le dernier exemplaire. La transaction suffit-elle à empêcher la surréservation ? Justifiez.

## Mini-projet

Ajoutez une table `audit_echec` et un aspect qui, sur toute `RegleMetierException`, écrit une ligne dans une transaction indépendante. Le livre doit conserver la trace des refus métier sans annuler l'audit avec la transaction fautive.

## À retenir

- Une transaction est ouverte par le proxy, pas par l'annotation seule.
- `REQUIRED` partage ; `REQUIRES_NEW` suspend et ouvre une transaction indépendante.
- Le rollback par défaut vise les exceptions non vérifiées.
- L'auto-invocation contourne le proxy et donc la propagation.

# Cache Redis : la première lecture paie {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- activer le cache Spring et choisir Redis comme gestionnaire ;
- expliquer la clé, le TTL, le préfixe et la sérialisation JSON ;
- prouver qu'une deuxième lecture ne touche pas la base ;
- distinguer un cache local d'un cache partagé.
</div>

<div class="box clair" markdown="1">
En clair

Un **cache** garde le résultat d'un calcul coûteux pour le rendre au prochain appelant. Ici, le calcul est une lecture H2 : `CatalogueService.parIsbn`. La première lecture exécute la méthode et range le résultat dans Redis ; la deuxième est servie par l'intercepteur, sans exécuter la méthode. Le compteur `lecturesBase` rend le phénomène visible : il n'augmente qu'une fois pour deux lectures. Un cache est donc un **contrat de fraîcheur** : il faut décider combien de temps une valeur peut être fausse.
</div>

## Configurer Redis comme cache

`@EnableCaching` active les intercepteurs. La configuration crée un `RedisCacheManager` avec quatre décisions : TTL de 60 secondes, préfixe `biblio:`, pas de mise en cache des `null`, sérialisation JSON typée.

@@file java cache/CacheConfiguration.java@@

Le sérialiseur `GenericJacksonJsonRedisSerializer` écrit le type Java dans le JSON (`@class`). C'est nécessaire pour relire un `LivreVue` sans connaître le type à l'avance, mais c'est aussi un risque : un `@class` arbitraire peut désérialiser une classe indésirable. Le `BasicPolymorphicTypeValidator` limite les types autorisés aux paquets `fr.exemple.` et `java.util.`. Cette liste est une frontière de sécurité, pas un détail.

Le cache est conditionné à `spring.cache.type=redis`. En test local, `simple` utilise une `ConcurrentMapCache` en mémoire ; en production, `redis` partage les valeurs entre instances. Le même code métier fonctionne avec les deux.

## La méthode mémoïsable

@@frag java catalogue/CatalogueService.java|@Cacheable(cacheNames = "livres"|@Cacheable(cacheNames = "catalogue"@@

La clé est l'ISBN, préfixée par le nom du cache : `biblio:livres::9782221256107`. Le double deux-points vient du séparateur par défaut entre le nom et la clé. `@Transactional(readOnly = true)` est appliquée après le cache : un hit ne traverse même pas la transaction.

`tous()` utilise une clé constante `'tous'`. Une liste complète n'a pas d'identifiant naturel ; la clé constante signifie « la liste entière ». Toute invalidation de cette liste doit donc viser `tous`, pas un ISBN.

## Première lecture, deuxième lecture

Le contrôleur de démonstration vide la clé, remet le compteur à zéro, lit deux fois et attend la présence effective dans Redis entre les deux lectures :

@@frag java demo/DemoCacheControleur.java|public BilanCache lireDeuxFois|@GetMapping("/invalidation")@@

L'attente est nécessaire : Redis est un autre processus, l'écriture n'est pas instantanée du point de vue du test. Sans elle, la deuxième lecture pourrait arriver avant que la première n'ait rangé la valeur, et le compteur afficherait 2. Ce n'est pas un défaut du cache, c'est une course d'observation.

@@fig cache|La première lecture est un MISS : la méthode s'exécute, lit H2 et range le JSON dans Redis. La deuxième est un HIT : l'intercepteur répond sans exécuter la méthode, donc sans incrémenter le compteur de lectures base.@@

@@cmd ch04/01-deux-lectures@@

Les deux objets renvoyés sont identiques, mais `lecturesBase` vaut 1. La deuxième valeur vient du cache. Le contrôleur renvoie `lecturesBase` comme différence, pas comme valeur absolue : il peut donc être appelé plusieurs fois sans fausser la mesure.

## Ce que Redis contient vraiment

La valeur brute montre le JSON typé et la clé exacte :

@@cmd ch04/02-valeur-redis@@

@@cmd ch04/03-cles@@

Le champ `@class` est ajouté par le sérialiseur. Sans lui, Redis contiendrait un JSON sans indication de type, et la relecture produirait une `LinkedHashMap` au lieu d'un `LivreVue`. Le `record` implémente `Serializable` par prudence, même si le sérialiseur JSON n'en a pas strictement besoin.

## Cache local ou cache partagé

| Critère | `ConcurrentMapCache` | Redis |
|---|---|---|
| Portée | une JVM | toutes les instances |
| Survie au redémarrage | non | oui, selon la persistance Redis |
| TTL | non natif | oui |
| Sérialisation | références Java | JSON ou binaire |
| Usage atelier | tests unitaires | application et tests d'intégration |

Le cache local est plus rapide et ne demande aucun serveur, mais chaque instance a sa propre copie : une invalidation sur l'instance A ne touche pas l'instance B. Redis partage la valeur et l'invalidation, au prix d'un aller-retour réseau et d'une sérialisation.

Le test `CacheRedisTest` utilise **Testcontainers** : il démarre un conteneur Redis 7.0.0, injecte son hôte et son port par `@DynamicPropertySource`, puis vérifie la sérialisation, l'invalidation et le verrou. Le test ne dépend donc pas du Redis de l'atelier, ni d'un port fixe.

<div class="box piege" markdown="1">
Piège : oublier que la clé fait partie du contrat

`@Cacheable` sans `key` utilise les paramètres ; deux méthodes différentes peuvent produire la même clé si elles partagent un cache et un paramètre. Ici, les noms `livres` et `catalogue` séparent les espaces. Changer la signature de `parIsbn` sans changer la clé peut servir une ancienne valeur à la nouvelle méthode. La clé est une API : elle doit être stable, lisible et testée.
</div>

## TP guidé : mesurer un TTL

1. Lisez un livre, puis vérifiez la clé avec `redis-cli`.
2. Attendez plus de 60 secondes.
3. Vérifiez que la clé a disparu : `EXISTS` renvoie 0.
4. Relisez le livre : `lecturesBase` augmente à nouveau.
5. Modifiez le TTL à 5 secondes et refaites l'expérience.

## Exercices

★ **4.1** Pourquoi le contrôleur attend-il la présence de la clé avant la deuxième lecture ? Que se passerait-il sans attente ?

★★ **4.2** Le cache `catalogue` utilise la clé `'tous'`. Comment invalideriez-vous uniquement la liste, sans toucher aux fiches par ISBN ?

★★★ **4.3** Un attaquant peut-il provoquer une saturation de Redis en appelant `/livres/{isbn}` avec des millions d'ISBN inexistants ? Quelle protection ajouteriez-vous ?

## Mini-projet

Ajoutez un cache `auteurs` qui mémorise la liste des livres d'un auteur. Choisissez une clé, un TTL et une stratégie d'invalidation. Écrivez un test qui prouve le hit, puis l'invalidation après un emprunt.

## À retenir

- `@Cacheable` transforme un appel en lecture de cache, avec une clé dérivée des paramètres.
- Redis partage le cache entre instances ; le cache local ne le partage pas.
- TTL, préfixe et sérialisation sont des décisions de production.
- Un hit ne touche ni la base ni la transaction.

# Invalider après le commit

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- publier un événement métier dans la transaction d'emprunt ;
- écouter cet événement **après** le commit ;
- prouver que le cache est invalidé au bon moment ;
- distinguer invalidation, expiration et mise à jour.
</div>

<div class="box clair" markdown="1">
En clair

Un cache devient faux dès que la donnée source change. La question n'est pas « faut-il invalider ? » mais « **quand** ? ». Si l'on retire la clé avant le commit, un rollback laisse un cache vide alors que la base n'a pas changé : ce n'est pas grave, la prochaine lecture recalculera. Si l'on retire la clé après un commit réussi, on est certain que la base a changé. Le risque inverse — invalider une valeur qui n'a pas encore changé — produit un cache faux si un lecteur concurrent recharge avant le commit. La règle d'atelier : **invalider après le commit**.
</div>

## Un événement, pas un appel direct

`ServiceEmprunt` publie `EmpruntEffectue` dans sa transaction :

@@frag java emprunt/ServiceEmprunt.java|audit.enregistrerAvecLaTransaction("EMPRUNT"|return vue(emprunt);@@

L'événement contient l'ISBN, l'identifiant d'emprunt et le type (`OUVERT` ou `RENDU`). Il ne contient pas le livre entier : un événement doit rester petit et stable.

@@file java emprunt/EmpruntEffectue.java@@

L'écouteur utilise `@TransactionalEventListener` avec `phase = AFTER_COMMIT` :

@@file java cache/CacheInvalidationListener.java@@

Deux conséquences. D'abord, l'écouteur ne s'exécute pas si la transaction est annulée : aucune invalidation inutile. Ensuite, l'écouteur s'exécute **après** que la base a validé : la prochaine lecture verra le nouvel état. Si l'écouteur échoue, la transaction métier est déjà validée ; il faut journaliser et éventuellement réessayer, pas annuler l'emprunt.

@@fig invalidation|L'emprunt est validé en base, puis l'événement AFTER_COMMIT déclenche l'éviction. La lecture suivante recalcule et recharge le cache avec la valeur à jour.@@

## Le scénario complet

Le contrôleur d'invalidation enchaîne deux lectures, un emprunt, une relecture, un retour et une dernière lecture. Il attend la présence ou l'absence de la clé à chaque étape :

@@cmd ch05/01-invalidation@@

Lecture par lecture :

| Étape | Lectures base cumulées | Pourquoi |
|---|---|---|
| deux lectures avant emprunt | 1 | la deuxième est un hit |
| après emprunt | 2 | la clé a été évincée, la lecture recalcule |
| après retour | 3 | le retour a de nouveau évincé |

`enCacheApresRetour` vaut `false` : au moment où le contrôleur vérifie, le retour vient d'être validé et l'écouteur a évincé la clé. Ensuite, `lecturesApresRetour` vaut 3 : la dernière lecture a recalculé et remis la clé. Le test `EXISTS` suivant confirme que la clé est bien recréée :

@@cmd ch05/02-apres-invalidation@@

Cette valeur `1` n'est pas une contradiction avec `enCacheApresRetour = false` : l'ordre est différent. Le contrôleur observe l'absence juste après le retour ; la commande suivante observe la présence après une nouvelle lecture. Un cache n'est pas un état figé, c'est une suite d'événements.

## Expiration, invalidation, mise à jour

| Stratégie | Déclencheur | Avantage | Risque |
|---|---|---|---|
| expiration (TTL) | temps | simple, aucune logique | valeur fausse jusqu'à 60 s |
| invalidation (evict) | écriture | précise, immédiate | oubli d'un chemin d'écriture |
| mise à jour (put) | écriture | pas de recalcul | valeur calculée peut être fausse |
| write-through | écriture | cohérent | couplage fort au cache |

L'atelier combine expiration et invalidation : le TTL borne la casse en cas d'oubli, l'événement rend la mise à jour immédiate. La mise à jour directe (`@CachePut`) est séduisante mais dangereuse : elle suppose que l'écrivain sait calculer exactement la même vue que le lecteur.

<div class="box piege" markdown="1">
Piège : évincer avant le commit

Un `cache.evict()` appelé dans la transaction, avant le commit, peut être suivi d'un rollback. La clé est partie, la base n'a pas changé : ce n'est qu'une perte de cache, acceptable. Le vrai danger est l'inverse : un lecteur recharge la clé **avant** le commit, lit l'ancienne valeur, et la nouvelle transaction valide ensuite. Le cache reste faux jusqu'au TTL. `AFTER_COMMIT` supprime cette fenêtre.
</div>

## Les tests d'invalidation

`CacheLocalTest` prouve le comportement sans Redis : deux lectures, un emprunt, une lecture, un retour, une lecture ; les compteurs attendent 1, 2, 3. `CacheRedisTest` prouve le même scénario avec un vrai Redis et vérifie en plus que la clé disparaît puis réapparaît. Le test local est rapide ; le test Redis est réaliste. Les deux sont nécessaires : l'un documente la logique, l'autre la sérialisation et le réseau.

## TP guidé : un cache qui ment

1. Remplacez `AFTER_COMMIT` par `BEFORE_COMMIT`.
2. Provoquez un rollback après l'emprunt (par exemple en forçant une exception dans le contrôleur).
3. Vérifiez que la clé a été évincée alors que la base n'a pas changé.
4. Remettez `AFTER_COMMIT` et constatez que la clé reste en place sur rollback.
5. Notez la différence dans le compte rendu.

## Exercices

★ **5.1** Pourquoi l'écouteur ne reçoit-il pas l'événement si la transaction est annulée ?

★★ **5.2** L'événement contient `isbn`, `empruntId` et `type`. Pourquoi ne pas y mettre le `LivreVue` complet ?

★★★ **5.3** Deux instances A et B partagent Redis. A invalide après commit, B avait chargé la clé juste avant. Décrivez la fenêtre de incohérence et deux façons de la réduire.

## Mini-projet

Ajoutez un événement `LivreModifie` publié par un nouveau service d'administration. L'écouteur doit évincer la fiche et la liste. Écrivez un test qui prouve que les deux clés disparaissent après commit, et qu'aucune ne disparaît sur rollback.

## À retenir

- Invalider après le commit garantit que la base a réellement changé.
- `@TransactionalEventListener(AFTER_COMMIT)` découple l'écriture de l'invalidation.
- TTL et invalidation sont complémentaires : l'un borne l'oubli, l'autre corrige vite.
- Un cache est un contrat de fraîcheur, pas une copie magique.

# Planification et verrou distribué

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- planifier une tâche récurrente avec `@Scheduled` ;
- comprendre `fixedDelay` et `fixedRate` ;
- protéger une tâche contre l'exécution simultanée sur plusieurs instances ;
- libérer un verrou Redis sans effacer celui d'un autre.
</div>

<div class="box clair" markdown="1">
En clair

Une tâche planifiée s'exécute à intervalle régulier sans requête cliente. Sur une seule instance, `@Scheduled` suffit. Sur plusieurs instances — le cas normal en production — chaque instance déclencherait la même tâche au même moment : doublons, doubles écritures, pics de charge. Il faut un **verrou distribué** : un emplacement partagé que seule une instance peut prendre. Redis s'y prête avec `SET clé jeton NX PX durée` : la commande est atomique, le jeton identifie le propriétaire, la durée évite un verrou éternel après un crash.
</div>

## La tâche

`TacheRetards` compte les emprunts en retard toutes les secondes. Elle est désactivée sous le profil `test` pour ne pas perturber les tests :

@@frag java planification/TacheRetards.java|@Scheduled|public TacheVue vue@@

`fixedDelayString` attend la fin de l'exécution avant de compter le délai. `fixedRate` compterait depuis le début et pourrait empiler les exécutions si la tâche dure plus que la période. Pour une tâche qui touche une base, `fixedDelay` est presque toujours le bon choix.

Le verrou est pris avant la lecture, libéré dans un `finally`. Si l'acquisition échoue, le compteur `refus` augmente et la tâche ne fait rien. La vue expose `executions`, `refus`, `retards` et la date de dernière exécution : quatre observations pour une tâche invisible.

## Le verrou Redis

@@file java planification/VerrouRedis.java@@

`setIfAbsent(cle, jeton, duree)` correspond à `SET clé jeton NX PX durée`. Si la clé existe, Redis ne fait rien et renvoie `false`. Le jeton est un UUID : il permet de vérifier que le libérateur est bien le propriétaire. La libération utilise un script Lua :

```lua
if redis.call('get', KEYS[1]) == ARGV[1] then
  return redis.call('del', KEYS[1])
else
  return 0
end
```

Ce script est atomique : entre le `GET` et le `DEL`, personne ne peut s'intercaler. Sans lui, un `GET` suivi d'un `DEL` applicatif pourrait supprimer le verrou d'un autre client si le premier a expiré entre les deux commandes.

@@fig verrou|Les deux instances tentent le même SET NX. Une seule obtient la clé et exécute ; l'autre compte un refus. La libération compare le jeton avant de supprimer.@@

## Mesurer la tâche et le verrou

@@cmd ch06/01-tache@@

`retards = 2` correspond aux deux emprunts non rendus dont la date de fin est dépassée au 20 décembre 2026. `refus = 0` est normal : une seule instance tourne dans l'atelier, elle prend toujours le verrou. La tâche a bien été exécutée au moins une fois.

La démonstration du verrou simule deux clients :

@@cmd ch06/02-verrou@@

Le premier acquiert, le second échoue, le premier libère. Le test `unSeulClientObtientLeVerrou` vérifie la même chose, puis vérifie qu'une deuxième libération renvoie `false` : le jeton n'est plus le bon, ou la clé n'existe plus.

## Durée du verrou et durée de la tâche

Le TTL vaut 800 ms, la tâche s'exécute en quelques millisecondes. La marge est volontairement courte pour l'atelier. En production, le TTL doit couvrir la durée **maximale** de la tâche, sinon le verrou expire pendant l'exécution et une autre instance démarre en parallèle. Deux stratégies :

- **TTL large** : simple, mais un crash bloque la tâche jusqu'à expiration.
- **Renouvellement** : un thread prolonge le TTL tant que la tâche vit, puis la libération compare le jeton.

Le renouvellement ajoute de la complexité et un risque : si le thread de renouvellement meurt, le verrou expire. Pour les tâches courtes de l'atelier, un TTL large suffit. Pour les tâches longues, une bibliothèque comme ShedLock ou un ordonnanceur centralisé est plus sûre qu'un verrou maison.

<div class="box piege" markdown="1">
Piège : un verrou sans propriétaire

`SET NX` sans jeton, puis `DEL` à la fin, ne permet pas de savoir qui possède le verrou. Si la tâche A dépasse le TTL, la tâche B prend le verrou, puis A termine et exécute `DEL` : elle supprime le verrou de B. Le jeton et le script Lua corrigent exactement ce scénario. Le code doit toujours libérer **son** verrou, pas « le » verrou.
</div>

## Plusieurs instances, même tâche

Sur deux instances, chaque `@Scheduled` se déclenche. Le verrou ne réduit pas le nombre de déclenchements : il réduit le nombre d'**exécutions utiles**. Les refus sont normaux et doivent être observés, pas cachés. Un taux de refus proche de 50 % sur deux instances est le signe que la tâche est courte et que les deux planifications se chevauchent ; ce n'est pas une erreur.

## TP guidé : deux instances

1. Lancez l'application sur le port 8097.
2. Lancez une seconde instance avec `--server.port=8098`, en gardant le même Redis.
3. Appelez `/demo/planification` sur les deux ports.
4. Observez `executions` et `refus` : les deux instances comptent leurs propres exécutions, mais une seule détient le verrou à la fois.
5. Arrêtez la première instance pendant qu'elle tient le verrou : la seconde doit attendre le TTL de 800 ms.

## Exercices

★ **6.1** Pourquoi `fixedDelay` est-il préférable à `fixedRate` pour une tâche qui lit la base ?

★★ **6.2** Le TTL est de 800 ms et la tâche dure 2 secondes. Décrivez ce qui se passe sur deux instances.

★★★ **6.3** Un redémarrage de Redis efface le verrou. La tâche peut-elle s'exécuter deux fois ? Comment rendre le traitement idempotent ?

## Mini-projet

Ajoutez une tâche `purgerAudit` qui supprime les lignes d'audit de plus de 30 jours, avec un verrou Redis et un compteur de suppressions. Écrivez un test qui simule deux instances et vérifie qu'une seule supprime.

## À retenir

- `@Scheduled` s'exécute sur chaque instance ; un verrou distribué limite les exécutions utiles.
- `SET NX PX` est atomique ; le jeton identifie le propriétaire.
- La libération doit comparer le jeton, idéalement en Lua.
- Le TTL doit être supérieur à la durée normale de la tâche.

# Spring Batch : le job des amendes

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- décomposer un traitement en `Job`, `Step` et `chunk` ;
- lire les emprunts en retard avec un `JdbcCursorItemReader` ;
- transformer chaque emprunt en amende avec un `ItemProcessor` ;
- écrire par lots et vérifier les compteurs lus/écrits.
</div>

<div class="box clair" markdown="1">
En clair

Un **traitement par lots** lit un stock, le transforme et l'écrit, sans interaction utilisateur. Spring Batch organise ce travail en **job** (le tout) et **steps** (les étapes). Une step de type **chunk** lit N éléments, les traite, puis les écrit en une transaction : si l'écriture échoue, seul le chunk courant est annulé. Ce découpage limite la mémoire, isole les erreurs et rend le traitement reprenable. L'atelier calcule les amendes des emprunts en retard au 20 décembre 2026.
</div>

## Le job et la step

@@file java batch/BatchConfiguration.java@@

`JobBuilder` crée un job nommé `amendesJob`, composé d'une seule step. `StepBuilder.chunk(10, transactions)` signifie : lire jusqu'à 10 éléments, traiter, écrire, valider la transaction, recommencer. Le lecteur est un `JdbcCursorItemReader` : il garde un curseur ouvert sur le résultat SQL et lit ligne par ligne, sans charger toute la table.

La requête sélectionne les emprunts non rendus dont la date de fin est antérieure à la date du job :

```sql
SELECT id, isbn, membre_id, debut, fin_prevue
FROM emprunt
WHERE retour IS NULL AND fin_prevue < ?
ORDER BY id
```

Le paramètre vient de `jobParameters['date']`. Le lecteur est `@StepScope` : il est créé au moment de l'exécution de la step, avec les paramètres du job. Un bean singleton ne pourrait pas recevoir un paramètre variable.

## Le processeur

@@file java batch/AmendeProcessor.java@@

Le processeur calcule les jours de retard entre `finPrevue` et la date de référence, multiplie par la pénalité quotidienne (0,50 €) et construit une `Amende`. Il vérifie d'abord `existsByEmpruntId` : si une amende existe déjà pour cet emprunt, il renvoie `null`. En Spring Batch, un processeur qui renvoie `null` **filtre** l'élément : il n'est pas écrit. C'est la première barrière d'idempotence.

La table `amende` ajoute une contrainte d'unicité sur `emprunt_id` : même si le processeur était contourné, la base refuserait le doublon. Deux barrières valent mieux qu'une.

## Le contrôleur de lancement

@@frag java batch/BatchControleur.java|@PostMapping("/amendes")|@GetMapping("/amendes")@@

Le lanceur reçoit deux paramètres : `date` (la référence métier) et `run.id` (un identifiant unique). Sans `run.id`, relancer le même job avec la même date produirait une `JobInstanceAlreadyCompleteException` : Spring Batch considère qu'une instance est définie par ses paramètres. `run.id` force une nouvelle instance à chaque appel.

Le contrôleur renvoie le statut, le code de sortie, les compteurs de la step et le total d'amendes. C'est un bilan, pas un log.

## Le premier passage

@@fig batch|Le lanceur crée une instance de job. La step lit les emprunts en retard par chunk de dix, le processeur filtre les doublons, l'écrivain enregistre les amendes. Le JobRepository conserve l'historique dans les tables BATCH_*.@@

@@cmd ch07/01-lancement@@

Deux emprunts lus, deux amendes écrites. La date de référence est le 20 décembre 2026 :

| Emprunt | Fin prévue | Jours de retard | Montant |
|---|---|---|---|
| 1, Le Petit Prince | 22 novembre 2026 | 28 | 14,00 € |
| 2, Clean Code | 11 décembre 2026 | 9 | 4,50 € |

@@cmd ch07/02-amendes@@

Les identifiants d'amende sont 1 et 2, les montants sont calculés par `BigDecimal`, pas par `double`. Le champ `creeLe` vaut `2026-12-20T00:00:00` parce que l'horloge est fixe à minuit. En production, il vaudrait l'heure réelle.

## JobRepository et métadonnées

Spring Boot 4 utilise par défaut un `ResourcelessJobRepository`, qui garde les exécutions en mémoire. Pour consulter l'historique après redémarrage et pour `JobExplorer`, il faut un dépôt JDBC. La dépendance `spring-boot-batch-jdbc` et la propriété `spring.batch.jdbc.initialize-schema=always` créent les tables `BATCH_JOB_INSTANCE`, `BATCH_JOB_EXECUTION`, `BATCH_STEP_EXECUTION` et leurs sœurs dans H2.

Sans cette dépendance, `/batch/executions` renverrait une liste vide : le job a bien tourné, mais aucune trace persistante n'existe. C'est un piège classique de Spring Boot 4, dont le défaut a changé par rapport aux versions précédentes.

<div class="box piege" markdown="1">
Piège : les paramètres font l'identité du job

Deux lancements avec exactement les mêmes paramètres sont la **même** instance de job. Spring Batch refuse de la rejouer si elle est terminée. Ajouter `run.id` est la solution standard pour un job lancé à la demande. Pour un job planifié, la date ou un horodatage joue ce rôle. Ne jamais mettre un paramètre aléatoire « pour que ça passe » sans comprendre l'identité métier : la reprise et l'idempotence en dépendent.
</div>

## TP guidé : changer la pénalité

1. Modifiez `bibliotheque.penalite-par-jour` à 0,75 €.
2. Relancez l'application et le job avec une nouvelle date.
3. Vérifiez que les montants changent, mais que les jours de retard restent identiques.
4. Remettez 0,50 €.
5. Expliquez pourquoi le processeur ne relit pas la pénalité depuis la base à chaque élément.

## Exercices

★ **7.1** Pourquoi le lecteur est-il `@StepScope` et non singleton ?

★★ **7.2** Un processeur renvoie `null` pour un emprunt déjà traité. Est-ce une erreur ? Que deviennent les compteurs lus/écrits ?

★★★ **7.3** Le job échoue au 7<sup>e</sup> élément d'un chunk de 10. Que se passe-t-il pour les 6 premiers ? Comment Spring Batch reprend-il ?

## Mini-projet

Ajoutez une step `relanceAdherents` qui lit les amendes impayées et écrit un fichier CSV des adhérents à relancer. Utilisez un `FlatFileItemWriter` et vérifiez les compteurs. Le job devient multi-step : `amendesStep` puis `relanceStep`.

## À retenir

- Un job est une suite de steps ; une step chunk lit, traite et écrit par blocs.
- `JdbcCursorItemReader` limite la mémoire ; `@StepScope` reçoit les paramètres.
- Un processeur qui renvoie `null` filtre l'élément.
- `run.id` distingue deux lancements ; le JobRepository JDBC conserve l'historique.

# Relancer sans doubler

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- relancer le même job avec les mêmes données métier ;
- vérifier que les écritures ne doublent pas ;
- lire l'historique des exécutions avec `JobExplorer` ;
- distinguer idempotence, reprise et nouvelle exécution.
</div>

<div class="box clair" markdown="1">
En clair

Relancer un traitement est normal : après un incident, une correction ou un changement de règle, on veut rejouer. Le danger est de **doubler** les effets. Un job est **idempotent** si le rejouer avec les mêmes entrées produit le même état final. Ici, la clé métier est l'emprunt : une amende par emprunt. Le processeur filtre les emprunts déjà condamnés, et la base impose l'unicité. La relance lit donc les mêmes deux emprunts, mais n'écrit rien.
</div>

## Relancer avec un nouveau `run.id`

Le contrôleur ajoute `System.nanoTime()` à chaque appel : la deuxième exécution est une nouvelle instance, pas un rejeu de la première. C'est volontaire. Un **rejeu** reprend une instance échouée ; une **relance** crée une nouvelle instance avec les mêmes paramètres métier. Les deux sont utiles, mais ce ne sont pas les mêmes opérations.

@@cmd ch08/01-relance@@

Même date, même statut, même nombre de lectures, mais `ecrits = 0` et `totalAmendes = 2`. Le processeur a filtré les deux emprunts déjà traités. La contrainte d'unicité n'a même pas eu à intervenir.

## Lire l'historique

`JobExplorer` interroge le JobRepository. Le contrôleur liste les instances du job, puis leurs exécutions :

@@frag java batch/BatchControleur.java|@GetMapping("/executions")|public record BilanBatch@@

`getJobInstances("amendesJob", 0, 20)` renvoie les instances, et `getJobExecutions` leurs exécutions. Chaque `StepExecution` porte les compteurs lus et écrits. Le résultat montre les deux passages, du plus récent au plus ancien :

@@cmd ch08/02-executions@@

| Exécution | Statut | Lus | Écrits |
|---|---|---|---|
| 2 | COMPLETED | 2 | 0 |
| 1 | COMPLETED | 2 | 2 |

Les compteurs racontent l'histoire mieux qu'un log : le premier passage a créé, le second a constaté. Le total d'amendes reste 2. Si le second passage avait écrit 2, le total serait 4 et l'idempotence serait cassée.

## Trois niveaux de protection

| Niveau | Mécanisme | Ce qu'il protège |
|---|---|---|
| processeur | `existsByEmpruntId` | évite de construire un doublon |
| base | contrainte `unique(emprunt_id)` | refuse un doublon concurrent |
| job | paramètres et statut | évite de rejouer une instance terminée |

Le processeur est une optimisation : il évite un travail inutile. La contrainte est la garantie : même si deux jobs tournent en parallèle, la base refuse le second doublon. Les paramètres sont la troisième barrière : ils empêchent un rejeu accidentel, mais `run.id` les rend uniques, donc ils ne protègent pas contre un doublon métier. Il faut les trois, à des niveaux différents.

<div class="box piege" markdown="1">
Piège : confondre reprise et relance

Une **reprise** (`restart`) continue une instance échouée à partir de son dernier point de sauvegarde. Une **relance** crée une nouvelle instance avec de nouveaux paramètres. Si vous ajoutez `run.id` à chaque appel, vous ne reprenez jamais : vous relancez. Si vous voulez reprendre, ne changez pas les paramètres et utilisez `JobOperator.restart`. Le choix dépend de ce que l'échec a laissé derrière lui.
</div>

## Le cas du chunk interrompu

Un chunk de 10 est une transaction. Si l'écriture échoue au 7<sup>e</sup> élément, les 10 écritures du chunk sont annulées, pas seulement la 7<sup>e</sup>. Spring Batch enregistre la position du dernier chunk validé. Une reprise recommence au chunk suivant. C'est pourquoi les compteurs `readCount` et `writeCount` peuvent différer après un échec : les lectures déjà effectuées ne sont pas rejouées si le lecteur est transactionnel, mais un curseur JDBC peut avoir avancé.

Pour un job d'amendes, la reprise est moins utile que la relance idempotente : les données changent peu, et une relance complète coûte deux lectures. Pour un job de plusieurs millions de lignes, la reprise est indispensable.

## TP guidé : casser l'idempotence

1. Supprimez temporairement `existsByEmpruntId` du processeur.
2. Supprimez la contrainte d'unicité de l'entité `Amende`.
3. Relancez le job deux fois.
4. Comptez les amendes : le total doit doubler.
5. Remettez les deux protections et vérifiez le retour à 2.

## Exercices

★ **8.1** Pourquoi le second passage lit-il encore 2 éléments alors qu'il n'écrit rien ?

★★ **8.2** La contrainte d'unicité est en base, le filtre est dans le processeur. Lequel suffit en théorie ? Lequel suffit en pratique ? Justifiez.

★★★ **8.3** Deux instances lancent le job au même instant avec des `run.id` différents. Que se passe-t-il ? Comment rendre le job sûr dans ce cas ?

## Mini-projet

Ajoutez un paramètre `seuilJours` au job : seules les amendes dont le retard dépasse le seuil sont écrites. Relancez avec deux seuils différents et vérifiez que les amendes déjà créées ne sont ni modifiées ni dupliquées. Discutez : faut-il mettre à jour une amende existante ou en créer une nouvelle ?

## À retenir

- Idempotence : rejouer les mêmes entrées ne change pas l'état final.
- Le processeur filtre, la base contraint, les paramètres distinguent les instances.
- `run.id` crée une nouvelle instance ; il ne reprend pas une instance échouée.
- Les compteurs lus/écrits racontent l'histoire du job.

# Santé, métriques et surface d'observation

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- exposer et lire les endpoints Actuator essentiels ;
- distinguer une vue métier (`/etat`) d'une sonde technique (`/actuator/health`) ;
- vérifier l'état final après la campagne ;
- limiter la surface exposée en production.
</div>

<div class="box clair" markdown="1">
En clair

Une application en production doit répondre à trois questions : **est-elle vivante ?**, **que fait-elle ?**, **que s'est-il passé ?** Actuator répond à la première avec `/actuator/health`, à la deuxième avec les métriques, et les journaux à la troisième. Une vue métier comme `/etat` complète le tableau : elle ne dit pas si le processus va bien, elle dit combien de livres, d'emprunts et d'amendes existent. Les deux sont nécessaires : un serveur `UP` peut avoir perdu ses données, et une base correcte peut cacher un pool de connexions saturé.
</div>

## Ce que l'application expose

La configuration Actuator limite les endpoints à `health`, `info`, `metrics` et `shutdown` :

@@frag properties application.properties|# --- Actuator|# --- Réglages de l'atelier@@

`show-details=always` est pratique en atelier : la réponse health détaille H2, Redis, disque. En production, `when-authorized` ou `never` évite de révéler la topologie. `shutdown` est exposé sans authentification : c'est une **démonstration**, pas une configuration à copier. Un endpoint shutdown ouvert permet à n'importe qui d'arrêter l'application.

## La vue métier

`/etat` est un contrôleur ordinaire qui agrège quatre dépôts :

@@file java demo/EtatControleur.java@@

Il ne dépend pas d'Actuator : il dépend des dépôts JPA. C'est une projection métier, utile pour la campagne et pour un tableau de bord. Elle pourrait être enrichie (chiffre d'affaires, retards par formule) sans toucher à la santé technique.

@@fig observation|La même application se lit à quatre niveaux : la vue métier, la sonde de santé, les métriques de cache et les sorties de campagne. Chacun répond à une question différente.@@

## L'état après la campagne

Après les chapitres précédents, l'état a changé :

@@cmd ch09/01-etat@@

Les quatre livres sont toujours là, deux emprunts restent en cours, deux amendes ont été créées par le job, et trois lignes d'audit correspondent aux opérations de démonstration : un emprunt, un retour et une ligne indépendante `REQUIRES_NEW`. Cette vue est la **somme** des effets de tous les chapitres : c'est ce qui rend la campagne intéressante.

La sonde de santé :

@@cmd ch09/02-health@@

Le statut `UP` signifie que les indicateurs configurés répondent : H2, Redis, disque. Il ne prouve pas que le job a bien tourné, ni que le cache est cohérent. C'est une sonde de disponibilité, pas une preuve métier.

Le catalogue complet :

@@cmd ch09/03-livres@@

Les disponibilités racontent les emprunts : Le Petit Prince a 1 exemplaire disponible sur 2, Clean Code 0 sur 1, Dune 2 sur 2, Le Nom de la rose 1 sur 1. Les livres sont triés par ISBN, pas par titre : `978013...` avant `978207...`. Un tri stable facilite les comparaisons de campagne.

## Métriques de cache

Actuator publie les métriques Micrometer du cache : `cache.gets`, `cache.puts`, `cache.evictions`, avec des tags par cache. Après deux lectures, `cache.gets` compte deux appels et `cache.puts` un seul. Après une invalidation, `cache.evictions` augmente. Ces métriques sont plus fines que le compteur `lecturesBase` : elles distinguent hits, misses et évictions.

Pour les lire : `GET /actuator/metrics/cache.gets`. Pour un tag précis : `GET /actuator/metrics/cache.gets?tag=cache:livres`. La réponse contient le nom, la description, les mesures et les tags disponibles. C'est la matière première d'un tableau de bord Grafana ou d'une alerte.

## Surface d'observation et sécurité

| Endpoint | Public ? | Contenu | Risque |
|---|---|---|---|
| `/etat` | selon l'application | compteurs métier | faible, mais révèle l'activité |
| `/actuator/health` | souvent oui | statut et détails | détails = topologie |
| `/actuator/metrics` | non | performances, tags | fingerprint technique |
| `/actuator/shutdown` | **non** | arrêt | déni de service |
| `/batch/executions` | non | historique des jobs | données internes |

La règle est simple : exposer le minimum, protéger le reste par authentification ou réseau. En atelier, tout est ouvert pour la démonstration ; en production, `management.endpoints.web.exposure.include=health` est un bon point de départ.

<div class="box piege" markdown="1">
Piège : confondre santé et correction

Un health `UP` avec une base vide est vert. Un health `DOWN` avec toutes les données intactes est rouge. La santé mesure la capacité à répondre, pas la qualité du résultat. Il faut des **indicateurs métier** : nombre d'amendes attendues, âge de la dernière exécution Batch, taux de hit du cache. Actuator fournit le transport, pas la sémantique.
</div>

## TP guidé : une sonde métier

1. Ajoutez à `/etat` un champ `derniereExecutionBatch` lu dans le JobRepository.
2. Ajoutez un champ `tauxHitCache` calculé à partir des métriques.
3. Faites échouer le job volontairement : la sonde doit passer au rouge.
4. Corrigez et vérifiez le retour au vert.
5. Discutez : la sonde doit-elle être dans Actuator ou dans un contrôleur métier ?

## Exercices

★ **9.1** Pourquoi `/actuator/health` peut-il être `UP` alors que le cache Redis est vide ?

★★ **9.2** `show-details=always` révèle la version de H2 et l'hôte Redis. Pourquoi est-ce un problème en production ?

★★★ **9.3** Concevez une sonde qui détecte « le job d'amendes n'a pas tourné depuis 25 heures ». Quelles données lire, et quel statut renvoyer ?

## Mini-projet

Ajoutez un endpoint `/bilan` qui combine `/etat`, le nombre d'exécutions Batch et le taux de hit du cache. Il doit répondre en un seul appel JSON, avec un champ `statut` (`OK`, `DEGRADE`, `KO`) calculé par des seuils. C'est la base d'un tableau de bord d'exploitation.

## À retenir

- Actuator répond à la disponibilité ; `/etat` répond au métier.
- Les métriques de cache distinguent hits, misses et évictions.
- N'exposez jamais `shutdown` sans protection.
- Une sonde utile mesure aussi la fraîcheur des traitements, pas seulement le processus.

# Campagne complète et bilan

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre comment la campagne enchaîne build, démarrage et scripts ;
- vérifier que les 23 sorties sont réelles et cohérentes ;
- distinguer ce qui est prouvé de ce qui ne l'est pas ;
- identifier les limites et le prochain tome.
</div>

<div class="box clair" markdown="1">
En clair

Une **campagne** est un programme qui rejoue tous les scénarios du livre dans un ordre connu, sur un état remis à zéro, et enregistre chaque sortie. Elle transforme une série d'exemples en **preuve reproductible**. Ici, `executer.py` démarre Redis, supprime les données, construit le jar, lance l'application, exécute les scripts chapitre par chapitre et écrit leurs sorties dans `sorties/`. Le livre assemble ensuite ces fichiers, sans jamais recopier un résultat à la main.
</div>

## Le déroulé de la campagne

Le script suit toujours le même ordre :

1. `docker compose up -d` démarre Redis 7.
2. `remise-a-zero.sh` supprime `donnees/`, les logs et vide Redis.
3. `./mvnw -DskipTests package` construit le jar.
4. Le jar démarre sur le port 8097.
5. La campagne attend que `/etat` réponde.
6. Chaque script de `chapitres/chNN/` est exécuté avec `outils.sh`.
7. La sortie est écrite dans `sorties/chNN/NN-nom.txt`.
8. L'application est arrêtée et la base nettoyée.

Le script supprime aussi `sorties/` au début. Sans cela, un fichier d'une campagne précédente pourrait être compté par le dernier script, qui compte justement les fichiers de sortie. C'est un détail de campagne, pas de Spring : la mesure doit porter sur la campagne courante.

## Le bilan final

@@cmd ch10/01-bilan@@

Les compteurs sont ceux du chapitre 9 : 4 livres, 2 emprunts, 2 amendes, 3 lignes d'audit. La campagne n'a pas « ajouté » de données après le bilan ; elle a exécuté les scénarios dans l'ordre.

Le nombre de sorties :

@@cmd ch10/02-sorties@@

Le script affiche **22** : au moment du `find`, le fichier `02-sorties.txt` n'existe pas encore. Une fois écrit, le dossier en contient **23**. Ce n'est pas une erreur de mesure, mais le compteur qui ne peut pas encore se compter lui-même ; le tableau ci-dessous recense les 23 fichiers. Chaque bloc **Résultat** du livre pointe vers l'un d'eux.

| Chapitre | Sorties | Ce qu'elles prouvent |
|---|---|---|
| 1 | 3 | versions, 19 tests, état initial |
| 2 | 1 | comptage AOP et auto-invocation |
| 3 | 3 | REQUIRES_NEW, REQUIRED, auto-invocation |
| 4 | 3 | hit, JSON Redis, clé |
| 5 | 2 | invalidation et recréation |
| 6 | 2 | tâche et verrou |
| 7 | 2 | lancement et amendes |
| 8 | 2 | relance et historique |
| 9 | 3 | état, santé, catalogue |
| 10 | 2 | bilan et comptage |

## Ce qui est vérifié

- Les 19 tests passent : aspect, propagation, cache local, cache Redis avec Testcontainers, emprunt, batch.
- Deux lectures de cache ne produisent qu'une lecture base.
- Un emprunt invalide la clé après commit ; un retour aussi.
- La tâche planifiée compte les retards et le verrou refuse le second client.
- Le job lit 2 emprunts, écrit 2 amendes au premier passage, 0 au second.
- Les tables Batch contiennent deux exécutions terminées.
- L'état final est cohérent avec les scénarios.

## Ce qui n'est pas vérifié

- **La charge** : aucun test de milliers d'appels simultanés, aucun profil de performance.
- **La haute disponibilité Redis** : un seul nœud, pas de Sentinel ni de Cluster.
- **La sécurité** : Actuator est ouvert, `shutdown` est exposé, aucune authentification.
- **Les transactions distribuées** : H2 et Redis ne partagent pas de transaction ; l'invalidation est « au mieux ».
- **Le renouvellement du verrou** : le TTL de 800 ms suffit à l'atelier, pas à une tâche longue.
- **La reprise Batch après échec** : la relance idempotente est testée, pas le restart d'une instance échouée.
- **Le temps réel** : l'horloge est fixe ; les fuseaux, l'heure d'été et les changements d'heure ne sont pas traités.

Ces limites ne sont pas des défauts cachés : elles sont le programme des tomes suivants. Un livre honnête dit ce qu'il ne prouve pas.

## Rejouer et comparer

Pour rejouer : `python executer.py`. Pour comparer deux campagnes, versionnez `sorties/` et utilisez `git diff --stat`. Les fichiers qui changent sans modification de code signalent une dépendance au temps, à l'ordre ou à l'environnement. Les identifiants d'emprunt et d'amende sont stables parce que la base repart de zéro ; les durées et les identifiants de threads ne le sont pas et ne sont pas écrits dans le livre.

## Et après ?

Le tome 24 prolongera ce socle vers la **résilience** : délais, retries, disjoncteurs, files d'attente et idempotence des consommateurs. Les mécanismes de ce tome — proxy, transaction, cache, verrou, batch — y réapparaîtront, mais avec des défaillances à gérer. Un cache qui tombe, un verrou qui expire, un job qui échoue : ce sont des scénarios de résilience, pas des exceptions.

## Exercices

★ **10.1** Pourquoi la campagne supprime-t-elle `sorties/` avant de commencer ? Quel bug cela évite-t-il ?

★★ **10.2** Le test Redis utilise Testcontainers, mais la campagne utilise le Redis de `compose.yaml`. Quels risques cette différence introduit-elle ?

★★★ **10.3** Proposez une campagne qui vérifie l'idempotence du job sur trois relances et compare les compteurs. Quelles sorties produirait-elle ?

## Mini-projet

Écrivez `verifier.py` qui lit `sorties/` et vérifie cinq invariants : 19 tests sans échec, `lecturesBase = 1`, `enCacheApresRetour = false`, deux exécutions Batch, 23 fichiers (22 au moment du comptage, plus le fichier de comptage). Le script doit échouer avec un code non nul et un message précis si un invariant est cassé.

## À retenir

- Une campagne reproductible transforme des exemples en preuves.
- 23 sorties réelles couvrent les six mécanismes du tome.
- 19 tests vérifient la mécanique, pas la charge ni la sécurité.
- Les limites doivent être écrites : elles guident le tome suivant.

# Annexe A — Corrigés des exercices {.annexe .a}

**Chapitre 1.** ★ Clean Code est indisponible (`disponibles = 0` sur 1 exemplaire) ; Le Petit Prince a encore 1 exemplaire. ★★ Sans remise à zéro, H2 conserve les emprunts et les amendes, la séquence continue et les compteurs ne correspondent plus au livre. La campagne doit prouver un état initial connu. ★★★ Par exemple `executionsPlanification` et `hitsCache`, exposés par `/etat` ou par des compteurs Micrometer. Les brancher dans `TacheRetards.vue()` et dans un intercepteur de cache évite de lire les logs.

**Chapitre 2.** ★ Les deux structures sont thread-safe : plusieurs requêtes HTTP peuvent incrémenter les compteurs en parallèle. Un `HashMap` + `long` perdrait des incréments et pourrait corrompre la map. ★★ Non, le contrôleur ne remet pas à zéro : `externesComptes` est une différence calculée avant/après, donc un deuxième appel renvoie encore 1. Le total interne, lui, vaut 2. ★★★ Court-circuiter est légitime pour un cache ou une autorisation ; c'est dangereux pour une validation métier qui doit toujours s'exécuter, car l'appelant croira que la méthode a eu lieu.

**Chapitre 3.** ★ `ecrire` est privée pour empêcher un appel externe non intercepté et pour cacher le détail. Si elle était publique et annotée, l'appel depuis `enregistrerAvecLaTransaction` passerait par `this` et la propagation serait ignorée : la ligne rejoindrait la transaction appelante. ★★ Spring ne rollback pas sur une exception vérifiée par défaut. Il faut `@Transactional(rollbackFor = Exception.class)` ou une `RuntimeException`. ★★★ Non : deux transactions peuvent lire le même `disponibles = 1` et décrémenter chacune à 0. Il faut un verrou pessimiste (`SELECT ... FOR UPDATE`) ou une mise à jour conditionnelle atomique.

**Chapitre 4.** ★ Sans attente, la deuxième lecture peut précéder l'écriture Redis et rater le cache : le compteur afficherait 2. L'attente rend l'observation déterministe sans changer le cache. ★★ `cache.evict("catalogue", "tous")` suffit : la liste a sa propre clé. Les fiches par ISBN restent valides si elles n'ont pas changé. ★★★ Oui, un cache rempli d'ISBN inexistants est une attaque par pollution. Protection : ne pas cacher les absences (`disableCachingNullValues`), limiter la taille, filtrer le format ISBN, rate limiter et TTL court.

**Chapitre 5.** ★ L'événement est publié dans la transaction ; `AFTER_COMMIT` ne le livre que si la transaction est validée. Un rollback ne déclenche donc pas l'écouteur. ★★ Pour garder l'événement petit, stable et sérialisable. Le `LivreVue` peut avoir changé entre la publication et l'écoute ; l'écouteur doit relire l'état courant, pas un état figé. ★★★ B peut charger juste avant le commit de A et remettre l'ancienne valeur après l'éviction. Réductions : invalider deux fois (avant et après commit), utiliser un délai court, ou versionner les clés.

**Chapitre 6.** ★ Avec `fixedRate`, une tâche plus longue que la période empile les exécutions ; `fixedDelay` attend la fin et garde une charge prévisible. ★★ Le verrou expire pendant l'exécution : une deuxième instance démarre en parallèle. Il faut augmenter le TTL au-delà de la durée maximale ou renouveler le verrou. ★★★ Oui, un redémarrage Redis efface le verrou. Il faut rendre la tâche idempotente : clé métier unique, `upsert`, ou journal de traitement avec un identifiant d'exécution.

**Chapitre 7.** ★ Le lecteur dépend du paramètre `date` du job, qui n'existe qu'au lancement. Un singleton serait créé avant et garderait une valeur vide ou celle d'un autre job. ★★ Ce n'est pas une erreur : c'est un filtrage. Les compteurs affichent 2 lus et 0 écrit, car les deux éléments sont filtrés après lecture. ★★★ Le chunk de 10 est une transaction : les 7 premiers éléments sont annulés avec les 3 autres. Spring Batch reprend au chunk suivant après le dernier chunk validé ; les compteurs de reprise dépendent du lecteur et du repository.

**Chapitre 8.** ★ Parce que le lecteur relit la source : le filtre est dans le processeur, après la lecture. Le job ne sait pas qu'un élément sera filtré avant de l'avoir lu. ★★ En théorie, la contrainte de base suffit à garantir l'unicité. En pratique, le filtre évite des exceptions et des logs bruyants, et permet un compteur d'écriture à 0. Les deux sont utiles : l'un est une optimisation, l'autre une garantie. ★★★ Les deux jobs lisent les mêmes emprunts et tentent d'écrire ; la contrainte unique en refuse un, qui échoue. Pour être sûr, il faut un verrou de job (ShedLock) ou une clé d'idempotence en base avec `INSERT ... ON CONFLICT DO NOTHING`.

**Chapitre 9.** ★ La santé vérifie que Redis répond, pas qu'il contient les bonnes clés. Un cache vide est un cache froid, pas une panne. ★★ Les détails révèlent la version exacte, l'hôte, le port et parfois les variables d'environnement : autant d'informations pour un attaquant. ★★★ Lire la dernière `BATCH_JOB_EXECUTION` de `amendesJob` et comparer `END_TIME` à maintenant ; renvoyer `DOWN` ou `OUT_OF_SERVICE` au-delà de 25 heures, avec un détail `derniereExecution`.

**Chapitre 10.** ★ Pour que le comptage des sorties ne prenne pas en compte un fichier ancien. Cela évite un total faux (23 au lieu de 22) et garantit que chaque fichier vient de la campagne courante. ★★ Le Redis de Testcontainers est isolé et jetable ; celui de la campagne est partagé avec l'atelier et peut contenir des clés résiduelles. La remise à zéro (`FLUSHDB`) réduit le risque, mais un Redis externe mal configuré peut fausser les tests. ★★★ Trois POST puis `/batch/executions` et `/batch/amendes` ; les sorties attendues sont `ecrits = 2, 0, 0` et un total constant de 2. Un script `verifier.py` peut comparer les compteurs et échouer si le total change.

# Annexe B — Aide-mémoire {.annexe .b}

## Annotations et API

| Annotation / API | Rôle | Piège principal |
|---|---|---|
| `@Aspect`, `@Around`, `proceed()` | comportement transversal | auto-invocation |
| `@Order` | priorité des aspects | ordre des transactions |
| `@Transactional` | unité d'écriture | appel interne, exception vérifiée |
| `Propagation.REQUIRED` | rejoindre ou ouvrir | rollback global |
| `Propagation.REQUIRES_NEW` | suspendre et ouvrir | pool de connexions |
| `@Cacheable` | mémoïser | clé, TTL, null |
| `@CacheEvict` | invalider | avant/après commit |
| `@TransactionalEventListener` | réagir après commit | transaction annulée |
| `@Scheduled` | tâche récurrente | fixedRate vs fixedDelay |
| `Job`, `Step`, `chunk` | traitement par lots | paramètres, reprise |
| `@StepScope` | bean par exécution | singleton |
| `JobExplorer` | historique | dépôt JDBC |

## Redis utile

```bash
docker compose exec -T redis redis-cli -n 1 keys 'biblio:*'
docker compose exec -T redis redis-cli -n 1 get 'biblio:livres::9782221256107'
docker compose exec -T redis redis-cli -n 1 ttl 'biblio:livres::9782221256107'
docker compose exec -T redis redis-cli -n 1 exists 'biblio:livres::9782221256107'
docker compose exec -T redis redis-cli -n 1 flushdb
```

`TTL` renvoie `-2` si la clé n'existe pas, `-1` si elle n'a pas d'expiration. `FLUSHDB` vide la base logique courante ; `FLUSHALL` vide toutes les bases, à éviter.

## Endpoints de l'atelier

| Méthode | Chemin | Réponse |
|---|---|---|
| GET | `/etat` | compteurs métier |
| GET | `/livres` | catalogue |
| GET | `/livres/{isbn}` | fiche, cacheable |
| GET | `/demo/aop` | compteurs AOP |
| POST | `/demo/transactions/{mode}` | `nouvelle`, `courante`, `auto` |
| GET | `/demo/cache/{isbn}` | deux lectures et compteur |
| GET | `/demo/cache/invalidation` | emprunt, retour, cache |
| GET | `/demo/planification` | exécutions, refus, retards |
| POST | `/demo/planification/verrou` | deux acquisitions |
| POST | `/batch/amendes?date=...` | lance un job |
| GET | `/batch/amendes` | liste des amendes |
| GET | `/batch/executions` | historique Batch |
| GET | `/actuator/health` | santé |
| GET | `/actuator/metrics` | métriques |

## Commandes utiles

```bash
./mvnw test                                   # 19 tests
./mvnw -DskipTests package                    # jar
docker compose up -d                          # Redis 6380
java -jar target/bibliotheque-spring-avance-0.0.1-SNAPSHOT.jar
python executer.py                            # campagne et sorties
redis-cli -n 1 keys 'biblio:*'                # clés de cache
```

## Codes métier

| Code | Sens | Effet |
|---|---|---|
| `LIVRE_INTROUVABLE` | ISBN absent | 400 |
| `ADHERENT_INTROUVABLE` | identifiant absent | 400 |
| `ADHERENT_INACTIF` | compte désactivé | 400 |
| `INDISPONIBLE` | plus d'exemplaire | 400 |
| `QUOTA_ATTEINT` | quota de la formule | 400 |
| `DEJA_RENDU` | double retour | 400 |
| `ROLLBACK_VOLONTAIRE` | démonstration de propagation | 400 |

## Choisir un mécanisme

| Besoin | Mécanisme | Alternative |
|---|---|---|
| Mesurer sans modifier | AOP | Micrometer |
| Grouper des écritures | transaction | compensation |
| Éviter un recalcul | cache | précalcul |
| Exécuter une tâche unique | verrou Redis | ShedLock, base |
| Traiter un stock | Spring Batch | boucle paginée |
| Surveiller | Actuator | Prometheus, OTel |

# Annexe C — Sources {.annexe .c}

- Spring Framework, documentation officielle : <https://docs.spring.io/spring-framework/reference/> — AOP, transactions, cache, événements.
- Spring Boot, documentation officielle : <https://docs.spring.io/spring-boot/> — Actuator, configuration, Testcontainers.
- Spring Batch, documentation officielle : <https://docs.spring.io/spring-batch/> — Job, Step, chunk, JobRepository, JobExplorer.
- Spring Data Redis, documentation officielle : <https://docs.spring.io/spring-data/redis/> — RedisCacheManager, sérialisation, scripts Lua.
- Redis, documentation : <https://redis.io/docs/> — `SET NX PX`, expiration, scripts Lua, base logique.
- Testcontainers for Java : <https://java.testcontainers.org/> — conteneurs jetables, `@Container`, `@DynamicPropertySource`.
- JUnit 5 : <https://junit.org/junit5/> — tests, assertions, cycle de vie.
- Micrometer : <https://micrometer.io/> — compteurs, métriques de cache, intégration Actuator.
- *Mastering Java Persistence API (JPA)*, ouvrage présent dans `Assets/` — a servi de repère pour les transactions, le verrouillage et le cache de second niveau ; aucun texte ni exemple n'en a été recopié.
- *Spring Boot and Angular* (Devlin Basilan Duldulao), ouvrage présent dans `Assets/` — a servi de repère général pour l'organisation d'une application Spring Boot ; aucun contenu n'en a été recopié.
- *The Docker Workshop*, ouvrage présent dans `Assets/` — a servi de repère pour l'usage d'un conteneur de service en atelier ; aucun texte ni jeu de données n'en a été recopié.

Les extraits de code de ce tome sont originaux et appartiennent à la série. Les scénarios, les ISBN et les adhérents sont fictifs. Les livres de `Assets/` ont servi de plan et de référence ; ils ne sont pas cités comme source de code.
