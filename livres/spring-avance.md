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

```java
    @Bean
    public Clock horloge(@Value("${bibliotheque.date}") String date) {
        ZoneId zone = ZoneId.of("Europe/Paris");
        return Clock.fixed(LocalDate.parse(date).atStartOfDay(zone).toInstant(), zone);
    }
}
```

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

```properties
# --- Redis et cache ---------------------------------------------------------------
spring.data.redis.host=localhost
spring.data.redis.port=6380
spring.data.redis.database=1
spring.cache.type=redis
spring.cache.redis.time-to-live=60s
spring.cache.redis.key-prefix=biblio:
spring.cache.redis.use-key-prefix=true
spring.cache.redis.cache-null-values=false
# les métriques de cache sont publiées par Actuator (cache.gets, cache.puts...)
management.metrics.enable.cache=true
```

La base Redis logique `1` isole l'atelier d'autres usages sur la même instance. Le préfixe `biblio:` rend les clés lisibles dans `redis-cli`. Le cache a une durée de vie de 60 secondes, valeur volontairement courte pour observer les expirations.

## Vérifier la chaîne

Trois commandes mesurent le point de départ. La première donne les versions :

```bash
java -version 2>&1 | head -1
./mvnw -v 2>&1 | grep '^Apache Maven'
```

<p class="res">Résultat</p>

```text
java version "17.0.12" 2024-07-16 LTS
Apache Maven 3.10.2 (61b8bc355f4c4325463c22aa9afe4e7811a290f8)
```

La deuxième exécute la suite complète et lit les rapports Surefire :

```bash
tests
```

<p class="res">Résultat</p>

```text
19 tests, 0 échec(s), 0 erreur(s), 0 ignoré(s)
```

La troisième interroge la vue métier `/etat`, qui agrège quatre compteurs :

```bash
api /etat
```

<p class="res">Résultat</p>

```text
{
  "livres" : 4,
  "empruntsEnCours" : 2,
  "amendes" : 0,
  "lignesAudit" : 0
}
```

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

```java
package fr.exemple.bibliotheque.aop;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Surveille {

    String value();
}
```

L'aspect intercepte toutes les méthodes annotées. Il mesure la durée, incrémente un compteur et laisse l'exception remonter :

```java
@Around("@annotation(surveille)")
public Object mesurer(ProceedingJoinPoint appel, Surveille surveille) throws Throwable {
    long debut = System.nanoTime();
    try {
        return appel.proceed();
    } finally {
        long duree = (System.nanoTime() - debut) / 1_000_000;
        compteurs.computeIfAbsent(surveille.value(), cle -> new AtomicLong()).incrementAndGet();
        journal.info("[aop] {} duree={}ms", surveille.value(), duree);
    }
}
```

`@Around` reçoit un `ProceedingJoinPoint` : c'est le point d'entrée vers la méthode réelle. `proceed()` exécute la cible. Le `finally` garantit la mesure même si la méthode lève une exception. `@Order(1)` fixe la priorité si plusieurs aspects visent la même méthode.

Le service de démonstration expose trois chemins :

```java
package fr.exemple.bibliotheque.aop;

import org.springframework.stereotype.Service;

@Service
public class DemoAopService {

    @Surveille("demo.externe")
    public String appeleeParLeControleur() {
        return "externe";
    }

    public String appeleeEnInterne() {
        return this.methodeInterne();
    }

    @Surveille("demo.interne")
    public String methodeInterne() {
        return "interne";
    }
}
```

- `appeleeParLeControleur()` est appelée depuis l'extérieur : le proxy s'applique.
- `methodeInterne()` est aussi appelée depuis l'extérieur : le proxy s'applique.
- `appeleeEnInterne()` appelle `this.methodeInterne()` : le proxy est contourné.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="405" viewBox="0 0 780 405" role="img">
<defs>
<marker id="px-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="px-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="px-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="px-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="px-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="px-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="px-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="405.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Le conteneur ne donne pas le bean, mais son proxy</text><rect x="24.0" y="62.0" width="150.0" height="70.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.6"/><text x="99.0" y="88.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2f7ed8" font-weight="700" text-anchor="middle">DemoAopControleur</text><text x="99.0" y="106.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">appel depuis l'extérieur</text><rect x="224.0" y="62.0" width="166.0" height="70.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.8"/><text x="307.0" y="88.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#0f3a5f" font-weight="700" text-anchor="middle">proxy CGLIB</text><text x="307.0" y="106.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#8a96a3" font-weight="400" text-anchor="middle">SurveillanceAspect</text><rect x="440.0" y="62.0" width="168.0" height="70.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="524.0" y="88.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#2e9b4f" font-weight="700" text-anchor="middle">DemoAopService</text><text x="524.0" y="106.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">objet cible</text><line x1="174.0" y1="97.0" x2="224.0" y2="97.0" stroke="#2f7ed8" stroke-width="2" marker-end="url(#px-b)"/><text x="199.0" y="88.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#2f7ed8" font-weight="400" text-anchor="middle">appel</text><line x1="390.0" y1="97.0" x2="440.0" y2="97.0" stroke="#0f3a5f" stroke-width="2" marker-end="url(#px-a)"/><text x="415.0" y="88.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#0f3a5f" font-weight="400" text-anchor="middle">proceed</text><line x1="524.0" y1="132.0" x2="524.0" y2="176.0" stroke="#2e9b4f" stroke-width="2" marker-end="url(#px-g)"/><text x="580.0" y="158.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#2e9b4f" font-weight="400" text-anchor="middle">méthode mesurée</text><rect x="360.0" y="176.0" width="210.0" height="76.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="465.0" y="201.0" font-family="Consolas, 'Courier New', monospace" font-size="11" fill="#1f2328" font-weight="600" text-anchor="middle">appeleeEnInterne()</text><text x="465.0" y="220.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#8a96a3" font-weight="400" text-anchor="middle">this.methodeInterne()</text><text x="465.0" y="239.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="600" text-anchor="middle">auto-invocation</text><line x1="524.0" y1="252.0" x2="524.0" y2="286.0" stroke="#d9472b" stroke-width="1.8" stroke-dasharray="4 4"/><line x1="514.0" y1="276.0" x2="534.0" y2="296.0" stroke="#d9472b" stroke-width="1.8"/><line x1="534.0" y1="276.0" x2="514.0" y2="296.0" stroke="#d9472b" stroke-width="1.8"/><text x="524.0" y="316.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="600" text-anchor="middle">le proxy est contourné</text><rect x="604.0" y="176.0" width="148.0" height="76.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.5" stroke-dasharray="5 4"/><text x="678.0" y="200.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#d9472b" font-weight="700" text-anchor="middle">aspect non exécuté</text><text x="678.0" y="219.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">aucun compteur</text><text x="678.0" y="237.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">aucune transaction</text><rect x="30.0" y="332.0" width="720.0" height="48.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.4" stroke-dasharray="5 4"/><text x="390.0" y="352.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#7b4bb3" font-weight="700" text-anchor="middle">Règle : traverser le proxy à chaque fois qu'un conseil doit s'appliquer.</text><text x="390.0" y="370.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#8a96a3" font-weight="400" text-anchor="middle">Un appel interne à this ne déclenche ni aspect, ni transaction, ni cache.</text>
</svg><figcaption>Le contrôleur reçoit un proxy, pas le service nu. Les deux premiers appels passent par l'aspect ; l'auto-invocation reste dans l'objet cible et n'exécute aucun conseil.</figcaption></figure>

## Mesurer les trois chemins

Le contrôleur remet les compteurs à zéro, effectue les trois appels et renvoie les différences :

```bash
api /demo/aop
```

<p class="res">Résultat</p>

```text
{
  "externe" : "externe",
  "interne" : "interne",
  "autoInvocation" : "interne",
  "externesComptes" : 1,
  "internesComptes" : 1
}
```

Trois appels à `methodeInterne`, mais `internesComptes` vaut 1. Le premier appel direct est compté ; l'auto-invocation ne l'est pas. `externesComptes` vaut 1 pour un seul appel externe. Le résultat est volontairement contre-intuitif : le code source contient trois exécutions de la méthode annotée, l'aspect n'en voit qu'une.

## Pourquoi le proxy change de type

Par défaut, Spring AOP crée un proxy **CGLIB**, sous-classe de la classe cible. Le bean injecté est donc une sous-classe, pas l'instance créée par le constructeur. Deux conséquences pratiques :

1. Une classe `final` ne peut pas être sous-classée : l'aspect ne s'applique pas.
2. Une méthode `final`, `private` ou `static` ne peut pas être interceptée : CGLIB ne peut pas la redéfinir.

Si la classe implémente une interface, Spring peut choisir un proxy JDK, qui n'expose que les méthodes de l'interface. Un contrôleur qui injecte le type concret échoue alors avec un `ClassCastException`. La règle d'atelier : injecter des types concrets quand on utilise CGLIB, ou programmer contre l'interface quand on choisit JDK. Le défaut de Spring Boot 4 est CGLIB.

## Les tests de l'aspect

Deux tests isolent les deux comportements :

```java
package fr.exemple.bibliotheque.aop;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class SurveillanceAspectTest {

    @Autowired
    private DemoAopService service;
    @Autowired
    private SurveillanceAspect aspect;

    @BeforeEach
    void remettreAZero() {
        aspect.remettreAZero();
    }

    @Test
    void compteLesAppelsExternes() {
        service.appeleeParLeControleur();

        assertEquals(1, aspect.executions("demo.externe"));
    }

    @Test
    void compteUnAppelDirectMaisPasLautoInvocation() {
        service.methodeInterne();
        service.appeleeEnInterne();

        assertEquals(1, aspect.executions("demo.interne"));
    }
}
```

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

```java
@Transactional(propagation = Propagation.REQUIRES_NEW)
public void enregistrerDansNouvelleTransaction(String type, String reference, String message) {
    ecrire(type, reference, message);
}

@Transactional(propagation = Propagation.REQUIRED)
public void enregistrerAvecLaTransaction(String type, String reference, String message) {
    ecrire(type, reference, message);
}
```

`ecrire` est privée et appelée depuis les deux méthodes publiques : l'appel est interne au bean, mais les méthodes publiques ont déjà été interceptées par le proxy. La propagation est donc appliquée à l'entrée, pas à l'écriture elle-même.

Le service de démonstration ouvre une transaction, écrit, puis lève une exception métier **non vérifiée** :

```java
package fr.exemple.bibliotheque.audit;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import fr.exemple.bibliotheque.commun.RegleMetierException;

@Service
public class ServiceTransactionDemo {

    private final JournalAuditService audit;
    private final JournalAuditRepository journal;
    private final Clock horloge;

    public ServiceTransactionDemo(JournalAuditService audit, JournalAuditRepository journal, Clock horloge) {
        this.audit = audit;
        this.journal = journal;
        this.horloge = horloge;
    }

    @Transactional
    public void nouvelleTransactionSurvit() {
        audit.enregistrerDansNouvelleTransaction("DEMO_REQUIRES_NEW", "1",
                "Ligne écrite dans une transaction indépendante");
        throw new RegleMetierException("ROLLBACK_VOLONTAIRE",
                "La transaction appelante est annulée, la ligne indépendante reste");
    }

    @Transactional
    public void transactionCouranteDisparait() {
        audit.enregistrerAvecLaTransaction("DEMO_REQUIRED", "1",
                "Ligne écrite dans la transaction appelante");
        throw new RegleMetierException("ROLLBACK_VOLONTAIRE",
                "La transaction appelante est annulée, la ligne disparaît avec elle");
    }

    @Transactional
    public void autoInvocationIgnoreLeProxy() {
        ecrireEnNouvelleTransaction();
        throw new RegleMetierException("ROLLBACK_VOLONTAIRE",
                "L'appel interne contourne le proxy : la propagation n'est pas appliquée");
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void ecrireEnNouvelleTransaction() {
        journal.save(new JournalAudit("DEMO_AUTO_INVOCATION", "1",
                "Cette ligne devait survivre mais rejoint la transaction appelante",
                LocalDateTime.now(horloge)));
    }
}
```

`RegleMetierException` étend `RuntimeException`. Par défaut, Spring annule la transaction sur une exception non vérifiée. Les trois scénarios ne diffèrent que par la propagation et le chemin d'appel.

## Trois scénarios, trois résultats

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="430" viewBox="0 0 780 430" role="img">
<defs>
<marker id="tx-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="tx-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="tx-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="tx-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="tx-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="tx-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="tx-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="430.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="27.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Trois appels, trois devenirs de la ligne d'audit</text><rect x="24.0" y="48.0" width="232.0" height="264.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="140.0" y="72.0" font-family="Consolas, 'Courier New', monospace" font-size="12" fill="#2e9b4f" font-weight="700" text-anchor="middle">REQUIRES_NEW</text><rect x="40.0" y="88.0" width="200.0" height="38.0" rx="8" fill="#e6eef6" stroke="#8a96a3" stroke-width="1.2"/><text x="140.0" y="112.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">service appelant @Transactional</text><line x1="140.0" y1="126.0" x2="140.0" y2="154.0" stroke="#2e9b4f" stroke-width="2" marker-end="url(#tx-g)"/><text x="140.0" y="146.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#2e9b4f" font-weight="400" text-anchor="middle">audit</text><rect x="40.0" y="154.0" width="200.0" height="70.0" rx="8" fill="#f4f5f7" stroke="#2e9b4f" stroke-width="1.4"/><text x="140.0" y="174.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#1f2328" font-weight="600" text-anchor="middle">nouvelle transaction</text><text x="140.0" y="192.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">audit commité</text><text x="140.0" y="212.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="400" text-anchor="middle">externe rollback</text><rect x="40.0" y="232.0" width="200.0" height="50.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.2" stroke-dasharray="4 3"/><text x="140.0" y="252.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="600" text-anchor="middle">exception métier</text><text x="140.0" y="268.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">1 ligne conservée</text><rect x="274.0" y="48.0" width="232.0" height="264.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.6"/><text x="390.0" y="72.0" font-family="Consolas, 'Courier New', monospace" font-size="12" fill="#2f7ed8" font-weight="700" text-anchor="middle">REQUIRED</text><rect x="290.0" y="88.0" width="200.0" height="38.0" rx="8" fill="#e6eef6" stroke="#8a96a3" stroke-width="1.2"/><text x="390.0" y="112.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">service appelant @Transactional</text><line x1="390.0" y1="126.0" x2="390.0" y2="154.0" stroke="#2f7ed8" stroke-width="2" marker-end="url(#tx-b)"/><text x="390.0" y="146.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#2f7ed8" font-weight="400" text-anchor="middle">audit</text><rect x="290.0" y="154.0" width="200.0" height="70.0" rx="8" fill="#f4f5f7" stroke="#2f7ed8" stroke-width="1.4"/><text x="390.0" y="174.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#1f2328" font-weight="600" text-anchor="middle">même transaction</text><text x="390.0" y="192.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">audit dans la tx</text><text x="390.0" y="212.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="400" text-anchor="middle">rollback global</text><rect x="290.0" y="232.0" width="200.0" height="50.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.2" stroke-dasharray="4 3"/><text x="390.0" y="252.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="600" text-anchor="middle">exception métier</text><text x="390.0" y="268.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2f7ed8" font-weight="700" text-anchor="middle">0 ligne conservée</text><rect x="524.0" y="48.0" width="232.0" height="264.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.6"/><text x="640.0" y="72.0" font-family="Consolas, 'Courier New', monospace" font-size="12" fill="#d9472b" font-weight="700" text-anchor="middle">auto-invocation</text><rect x="540.0" y="88.0" width="200.0" height="38.0" rx="8" fill="#e6eef6" stroke="#8a96a3" stroke-width="1.2"/><text x="640.0" y="112.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">service appelant @Transactional</text><line x1="640.0" y1="126.0" x2="640.0" y2="154.0" stroke="#d9472b" stroke-width="2" marker-end="url(#tx-r)"/><text x="640.0" y="146.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="400" text-anchor="middle">audit</text><rect x="540.0" y="154.0" width="200.0" height="70.0" rx="8" fill="#f4f5f7" stroke="#d9472b" stroke-width="1.4"/><text x="640.0" y="174.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#1f2328" font-weight="600" text-anchor="middle">this.ecrire()</text><text x="640.0" y="192.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">proxy contourné</text><text x="640.0" y="212.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="400" text-anchor="middle">rollback global</text><rect x="540.0" y="232.0" width="200.0" height="50.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.2" stroke-dasharray="4 3"/><text x="640.0" y="252.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="600" text-anchor="middle">exception métier</text><text x="640.0" y="268.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#d9472b" font-weight="700" text-anchor="middle">0 ligne conservée</text><rect x="40.0" y="320.0" width="700.0" height="44.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.2" stroke-dasharray="4 3"/><text x="390.0" y="340.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#0f3a5f" font-weight="700" text-anchor="middle">La propagation ne s'applique qu'au franchissement d'un proxy.</text><text x="390.0" y="357.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">Même transaction pour REQUIRED ; transaction suspendue puis reprise pour REQUIRES_NEW.</text><text x="390.0" y="394.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#c26a00" font-weight="400" text-anchor="middle">Le rollback par défaut vise les RuntimeException ; une exception vérifiée ne suffit pas.</text>
</svg><figcaption>REQUIRES_NEW valide la ligne d'audit avant le rollback de l'appelante. REQUIRED la place dans la même transaction : elle disparaît. L'auto-invocation ne traverse pas le proxy : la propagation demandée n'est jamais appliquée.</figcaption></figure>

Premier scénario : audit dans une nouvelle transaction.

```bash
api /demo/transactions/nouvelle -X POST
```

<p class="res">Résultat</p>

```text
{
  "mode" : "nouvelle",
  "type" : "DEMO_REQUIRES_NEW",
  "lignesConservees" : 1,
  "message" : "ROLLBACK_VOLONTAIRE : La transaction appelante est annulée, la ligne indépendante reste"
}
```

La ligne d'audit est validée par la transaction interne avant que l'exception n'annule la transaction externe. `lignesConservees` vaut 1 : le journal garde la trace de l'opération, même si l'opération a échoué. C'est le comportement attendu d'un audit de sécurité.

Deuxième scénario : audit dans la transaction courante.

```bash
api /demo/transactions/courante -X POST
```

<p class="res">Résultat</p>

```text
{
  "mode" : "courante",
  "type" : "DEMO_REQUIRED",
  "lignesConservees" : 0,
  "message" : "ROLLBACK_VOLONTAIRE : La transaction appelante est annulée, la ligne disparaît avec elle"
}
```

La ligne rejoint la transaction appelante. Quand celle-ci est annulée, la ligne disparaît avec elle : `lignesConservees` vaut 0. C'est cohérent : l'audit n'est pas indépendant du métier, il en fait partie.

Troisième scénario : auto-invocation.

```bash
api /demo/transactions/auto -X POST
```

<p class="res">Résultat</p>

```text
{
  "mode" : "auto",
  "type" : "DEMO_AUTO_INVOCATION",
  "lignesConservees" : 0,
  "message" : "ROLLBACK_VOLONTAIRE : L'appel interne contourne le proxy : la propagation n'est pas appliquée"
}
```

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

```java
package fr.exemple.bibliotheque.audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import fr.exemple.bibliotheque.commun.RegleMetierException;

@SpringBootTest
@ActiveProfiles("test")
class ServiceTransactionDemoTest {

    @Autowired
    private ServiceTransactionDemo demo;
    @Autowired
    private JournalAuditRepository journal;

    @Test
    void uneNouvelleTransactionSurvitAuRollback() {
        long avant = journal.countByType("DEMO_REQUIRES_NEW");

        assertThrows(RegleMetierException.class, () -> demo.nouvelleTransactionSurvit());

        assertEquals(avant + 1, journal.countByType("DEMO_REQUIRES_NEW"));
    }

    @Test
    void laTransactionCouranteDisparait() {
        long avant = journal.countByType("DEMO_REQUIRED");

        assertThrows(RegleMetierException.class, () -> demo.transactionCouranteDisparait());

        assertEquals(avant, journal.countByType("DEMO_REQUIRED"));
    }

    @Test
    void lautoInvocationIgnoreLeProxy() {
        long avant = journal.countByType("DEMO_AUTO_INVOCATION");

        assertThrows(RegleMetierException.class, () -> demo.autoInvocationIgnoreLeProxy());

        assertEquals(avant, journal.countByType("DEMO_AUTO_INVOCATION"));
    }
}
```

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

```java
package fr.exemple.bibliotheque.cache;

import java.time.Duration;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import tools.jackson.databind.jsontype.BasicPolymorphicTypeValidator;

@Configuration
@ConditionalOnProperty(name = "spring.cache.type", havingValue = "redis", matchIfMissing = true)
public class CacheConfiguration {

    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connexion) {
        RedisCacheConfiguration config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(60))
                .prefixCacheNameWith("biblio:")
                .disableCachingNullValues()
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(GenericJacksonJsonRedisSerializer.builder()
                                .enableDefaultTyping(BasicPolymorphicTypeValidator.builder()
                                        .allowIfSubType("fr.exemple.")
                                        .allowIfSubType("java.util.")
                                        .build())
                                .build()));
        return RedisCacheManager.builder(connexion).cacheDefaults(config).build();
    }
}
```

Le sérialiseur `GenericJacksonJsonRedisSerializer` écrit le type Java dans le JSON (`@class`). C'est nécessaire pour relire un `LivreVue` sans connaître le type à l'avance, mais c'est aussi un risque : un `@class` arbitraire peut désérialiser une classe indésirable. Le `BasicPolymorphicTypeValidator` limite les types autorisés aux paquets `fr.exemple.` et `java.util.`. Cette liste est une frontière de sécurité, pas un détail.

Le cache est conditionné à `spring.cache.type=redis`. En test local, `simple` utilise une `ConcurrentMapCache` en mémoire ; en production, `redis` partage les valeurs entre instances. Le même code métier fonctionne avec les deux.

## La méthode mémoïsable

```java
@Cacheable(cacheNames = "livres", key = "#isbn")
@Surveille("catalogue.parIsbn")
@Transactional(readOnly = true)
public LivreVue parIsbn(String isbn) {
    lecturesBase.incrementAndGet();
    Livre livre = livres.findById(isbn)
            .orElseThrow(() -> new RegleMetierException("LIVRE_INTROUVABLE",
                    "Aucun livre avec l'ISBN " + isbn));
    return new LivreVue(livre.getIsbn(), livre.getTitre(), livre.getAuteur(),
            livre.getExemplaires(), livre.getDisponibles());
}
```

La clé est l'ISBN, préfixée par le nom du cache : `biblio:livres::9782221256107`. Le double deux-points vient du séparateur par défaut entre le nom et la clé. `@Transactional(readOnly = true)` est appliquée après le cache : un hit ne traverse même pas la transaction.

`tous()` utilise une clé constante `'tous'`. Une liste complète n'a pas d'identifiant naturel ; la clé constante signifie « la liste entière ». Toute invalidation de cette liste doit donc viser `tous`, pas un ISBN.

## Première lecture, deuxième lecture

Le contrôleur de démonstration vide la clé, remet le compteur à zéro, lit deux fois et attend la présence effective dans Redis entre les deux lectures :

```java
public BilanCache lireDeuxFois(@PathVariable String isbn) {
    evict("livres", isbn);
    long avant = catalogue.lecturesBase();
    LivreVue premier = catalogue.parIsbn(isbn);
    attendreCache(isbn, true);
    LivreVue second = catalogue.parIsbn(isbn);
    return new BilanCache(premier, second, catalogue.lecturesBase() - avant);
}
```

L'attente est nécessaire : Redis est un autre processus, l'écriture n'est pas instantanée du point de vue du test. Sans elle, la deuxième lecture pourrait arriver avant que la première n'ait rangé la valeur, et le compteur afficherait 2. Ce n'est pas un défaut du cache, c'est une course d'observation.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="410" viewBox="0 0 780 410" role="img">
<defs>
<marker id="ca-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ca-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ca-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ca-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ca-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ca-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ca-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="410.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="27.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Deux lectures, un seul accès à la base</text><rect x="24.0" y="66.0" width="120.0" height="62.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.6"/><text x="84.0" y="90.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2f7ed8" font-weight="700" text-anchor="middle">client HTTP</text><text x="84.0" y="108.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">GET /demo/cache</text><rect x="174.0" y="66.0" width="126.0" height="62.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.6"/><text x="237.0" y="90.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#0f3a5f" font-weight="700" text-anchor="middle">contrôleur</text><text x="237.0" y="108.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">deux appels</text><rect x="330.0" y="66.0" width="150.0" height="62.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.8"/><text x="405.0" y="88.0" font-family="Consolas, 'Courier New', monospace" font-size="11" fill="#0f3a5f" font-weight="700" text-anchor="middle">@Cacheable</text><text x="405.0" y="107.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">proxy + intercepteur</text><line x1="144.0" y1="97.0" x2="174.0" y2="97.0" stroke="#2f7ed8" stroke-width="2" marker-end="url(#ca-b)"/><line x1="300.0" y1="97.0" x2="330.0" y2="97.0" stroke="#0f3a5f" stroke-width="2" marker-end="url(#ca-a)"/><rect x="540.0" y="36.0" width="210.0" height="92.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.6"/><text x="645.0" y="58.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#c26a00" font-weight="700" text-anchor="middle">Redis db 1</text><text x="645.0" y="77.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">biblio:livres::ISBN</text><text x="645.0" y="95.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">JSON typé, TTL 60 s</text><text x="645.0" y="113.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="600" text-anchor="middle">première lecture : MISS</text><line x1="480.0" y1="82.0" x2="540.0" y2="82.0" stroke="#c26a00" stroke-width="2" marker-end="url(#ca-o)"/><line x1="540.0" y1="112.0" x2="480.0" y2="112.0" stroke="#2e9b4f" stroke-width="2" stroke-dasharray="5 3" marker-end="url(#ca-g)"/><text x="510.0" y="132.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#2e9b4f" font-weight="400" text-anchor="middle">PUT</text><rect x="500.0" y="172.0" width="240.0" height="100.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="620.0" y="196.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#2e9b4f" font-weight="700" text-anchor="middle">H2</text><text x="620.0" y="216.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">livres.findById(isbn)</text><text x="620.0" y="234.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">compteur lecturesBase++</text><text x="620.0" y="252.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="600" text-anchor="middle">seulement sur MISS</text><line x1="405.0" y1="128.0" x2="405.0" y2="222.0" stroke="#8a96a3" stroke-width="1.4" stroke-dasharray="4 3"/><line x1="405.0" y1="222.0" x2="500.0" y2="222.0" stroke="#2e9b4f" stroke-width="2"/><text x="452.0" y="213.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="600" text-anchor="middle">MISS</text><rect x="540.0" y="302.0" width="210.0" height="66.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.4" stroke-dasharray="5 4"/><text x="645.0" y="324.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#2f7ed8" font-weight="700" text-anchor="middle">deuxième lecture</text><text x="645.0" y="342.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">premier MISS, second HIT</text><text x="645.0" y="359.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">total base = 1</text><line x1="480.0" y1="97.0" x2="540.0" y2="326.0" stroke="#2f7ed8" stroke-width="1.2" stroke-dasharray="4 3" marker-end="url(#ca-b)"/><rect x="30.0" y="286.0" width="440.0" height="58.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.4" stroke-dasharray="5 4"/><text x="250.0" y="307.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#7b4bb3" font-weight="700" text-anchor="middle">Clé = cacheNames + :: + key</text><text x="250.0" y="325.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">ttl 60 s, null non caché, sérialiseur JSON avec type</text>
</svg><figcaption>La première lecture est un MISS : la méthode s'exécute, lit H2 et range le JSON dans Redis. La deuxième est un HIT : l'intercepteur répond sans exécuter la méthode, donc sans incrémenter le compteur de lectures base.</figcaption></figure>

```bash
api /demo/cache/9782221256107
```

<p class="res">Résultat</p>

```text
{
  "premier" : {
    "isbn" : "9782221256107",
    "titre" : "Dune",
    "auteur" : "Frank Herbert",
    "exemplaires" : 2,
    "disponibles" : 2
  },
  "second" : {
    "isbn" : "9782221256107",
    "titre" : "Dune",
    "auteur" : "Frank Herbert",
    "exemplaires" : 2,
    "disponibles" : 2
  },
  "lecturesBase" : 1
}
```

Les deux objets renvoyés sont identiques, mais `lecturesBase` vaut 1. La deuxième valeur vient du cache. Le contrôleur renvoie `lecturesBase` comme différence, pas comme valeur absolue : il peut donc être appelé plusieurs fois sans fausser la mesure.

## Ce que Redis contient vraiment

La valeur brute montre le JSON typé et la clé exacte :

```bash
docker compose exec -T redis redis-cli -n 1 --raw get 'biblio:livres::9782221256107'
```

<p class="res">Résultat</p>

```text
{"@class":"fr.exemple.bibliotheque.livre.LivreVue","isbn":"9782221256107","titre":"Dune","auteur":"Frank Herbert","exemplaires":2,"disponibles":2}
```

```bash
docker compose exec -T redis redis-cli -n 1 keys 'biblio:*'
```

<p class="res">Résultat</p>

```text
biblio:livres::9782221256107
```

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

```java
audit.enregistrerAvecLaTransaction("EMPRUNT", emprunt.getId().toString(),
        "Emprunt de " + isbn + " par " + membreId);
evenements.publishEvent(new EmpruntEffectue(isbn, emprunt.getId(),
        EmpruntEffectue.TypeEmprunt.OUVERT));
```

L'événement contient l'ISBN, l'identifiant d'emprunt et le type (`OUVERT` ou `RENDU`). Il ne contient pas le livre entier : un événement doit rester petit et stable.

```java
package fr.exemple.bibliotheque.emprunt;

public record EmpruntEffectue(String isbn, Long empruntId, TypeEmprunt type) {

    public enum TypeEmprunt {
        OUVERT, RENDU
    }
}
```

L'écouteur utilise `@TransactionalEventListener` avec `phase = AFTER_COMMIT` :

```java
package fr.exemple.bibliotheque.cache;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import fr.exemple.bibliotheque.emprunt.EmpruntEffectue;

@Component
public class CacheInvalidationListener {

    private static final Logger journal = LoggerFactory.getLogger(CacheInvalidationListener.class);

    private final CacheManager caches;

    public CacheInvalidationListener(CacheManager caches) {
        this.caches = caches;
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void surEmprunt(EmpruntEffectue evenement) {
        evict("livres", evenement.isbn());
        evict("catalogue", "tous");
        journal.info("[cache] invalidation apres commit isbn={} type={}",
                evenement.isbn(), evenement.type());
    }

    private void evict(String nom, String cle) {
        Cache cache = caches.getCache(nom);
        if (cache != null) {
            cache.evict(cle);
        }
    }
}
```

Deux conséquences. D'abord, l'écouteur ne s'exécute pas si la transaction est annulée : aucune invalidation inutile. Ensuite, l'écouteur s'exécute **après** que la base a validé : la prochaine lecture verra le nouvel état. Si l'écouteur échoue, la transaction métier est déjà validée ; il faut journaliser et éventuellement réessayer, pas annuler l'emprunt.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="400" viewBox="0 0 780 400" role="img">
<defs>
<marker id="iv-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="iv-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="iv-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="iv-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="iv-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="iv-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="iv-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="400.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="27.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Invalider après le commit, jamais avant</text><rect x="46.0" y="62.0" width="120.0" height="76.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.7"/><text x="106.0" y="84.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#2f7ed8" font-weight="700" text-anchor="middle">1</text><text x="106.0" y="104.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#1f2328" font-weight="600" text-anchor="middle">lecture</text><text x="106.0" y="122.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">MISS, puis cache</text><rect x="188.0" y="62.0" width="120.0" height="76.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.7"/><text x="248.0" y="84.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#0f3a5f" font-weight="700" text-anchor="middle">2</text><text x="248.0" y="104.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#1f2328" font-weight="600" text-anchor="middle">emprunt</text><text x="248.0" y="122.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">tx ouverte</text><rect x="330.0" y="62.0" width="120.0" height="76.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.7"/><text x="390.0" y="84.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#2e9b4f" font-weight="700" text-anchor="middle">3</text><text x="390.0" y="104.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#1f2328" font-weight="600" text-anchor="middle">commit</text><text x="390.0" y="122.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">état durable</text><rect x="472.0" y="62.0" width="120.0" height="76.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.7"/><text x="532.0" y="84.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#7b4bb3" font-weight="700" text-anchor="middle">4</text><text x="532.0" y="104.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#1f2328" font-weight="600" text-anchor="middle">événement</text><text x="532.0" y="122.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">AFTER_COMMIT</text><rect x="614.0" y="62.0" width="120.0" height="76.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.7"/><text x="674.0" y="84.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#c26a00" font-weight="700" text-anchor="middle">5</text><text x="674.0" y="104.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#1f2328" font-weight="600" text-anchor="middle">evict</text><text x="674.0" y="122.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">cache vidé</text><line x1="166.0" y1="100.0" x2="188.0" y2="100.0" stroke="#8a96a3" stroke-width="2" marker-end="url(#iv-y)"/><line x1="308.0" y1="100.0" x2="330.0" y2="100.0" stroke="#8a96a3" stroke-width="2" marker-end="url(#iv-y)"/><line x1="450.0" y1="100.0" x2="472.0" y2="100.0" stroke="#8a96a3" stroke-width="2" marker-end="url(#iv-y)"/><line x1="592.0" y1="100.0" x2="614.0" y2="100.0" stroke="#8a96a3" stroke-width="2" marker-end="url(#iv-y)"/><rect x="46.0" y="176.0" width="262.0" height="92.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.5"/><text x="177.0" y="200.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#0f3a5f" font-weight="700" text-anchor="middle">ServiceEmprunt.emprunter</text><text x="177.0" y="220.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">livre.emprunterUn()</text><text x="177.0" y="238.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">audit + emprunt enregistrés</text><text x="177.0" y="256.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#7b4bb3" font-weight="400" text-anchor="middle">publishEvent(EmpruntEffectue)</text><rect x="330.0" y="176.0" width="244.0" height="92.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.5"/><text x="452.0" y="200.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#7b4bb3" font-weight="700" text-anchor="middle">CacheInvalidationListener</text><text x="452.0" y="220.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">@TransactionalEventListener</text><text x="452.0" y="238.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">phase = AFTER_COMMIT</text><text x="452.0" y="256.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#c26a00" font-weight="400" text-anchor="middle">evict(livres, isbn)</text><rect x="614.0" y="176.0" width="120.0" height="92.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.5"/><text x="674.0" y="200.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#c26a00" font-weight="700" text-anchor="middle">Redis</text><text x="674.0" y="220.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">clé absente</text><text x="674.0" y="240.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">lecture suivante</text><text x="674.0" y="258.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#2e9b4f" font-weight="600" text-anchor="middle">recalcul</text><line x1="308.0" y1="222.0" x2="330.0" y2="222.0" stroke="#7b4bb3" stroke-width="2" marker-end="url(#iv-p)"/><line x1="574.0" y1="222.0" x2="614.0" y2="222.0" stroke="#c26a00" stroke-width="2" marker-end="url(#iv-o)"/><rect x="46.0" y="310.0" width="688.0" height="54.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.4" stroke-dasharray="5 4"/><text x="390.0" y="331.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#d9472b" font-weight="700" text-anchor="middle">Un evict avant commit peut être annulé par un rollback : le cache reste faux.</text><text x="390.0" y="348.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">Après commit, l'événement est certain ; le prochain lecteur recharge la vérité.</text>
</svg><figcaption>L'emprunt est validé en base, puis l'événement AFTER_COMMIT déclenche l'éviction. La lecture suivante recalcule et recharge le cache avec la valeur à jour.</figcaption></figure>

## Le scénario complet

Le contrôleur d'invalidation enchaîne deux lectures, un emprunt, une relecture, un retour et une dernière lecture. Il attend la présence ou l'absence de la clé à chaque étape :

```bash
api /demo/cache/invalidation
```

<p class="res">Résultat</p>

```text
{
  "isbn" : "9782221256107",
  "emprunt" : 10,
  "lecturesApresDeuxLectures" : 1,
  "lecturesApresEmprunt" : 2,
  "enCacheApresRetour" : false,
  "lecturesApresRetour" : 3
}
```

Lecture par lecture :

| Étape | Lectures base cumulées | Pourquoi |
|---|---|---|
| deux lectures avant emprunt | 1 | la deuxième est un hit |
| après emprunt | 2 | la clé a été évincée, la lecture recalcule |
| après retour | 3 | le retour a de nouveau évincé |

`enCacheApresRetour` vaut `false` : au moment où le contrôleur vérifie, le retour vient d'être validé et l'écouteur a évincé la clé. Ensuite, `lecturesApresRetour` vaut 3 : la dernière lecture a recalculé et remis la clé. Le test `EXISTS` suivant confirme que la clé est bien recréée :

```bash
docker compose exec -T redis redis-cli -n 1 exists 'biblio:livres::9782221256107'
```

<p class="res">Résultat</p>

```text
1
```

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

```java
@Scheduled(fixedDelayString = "${bibliotheque.tache.delai}")
public void signalerLesRetards() {
    String jeton = verrou.acquerir(CLE_VERROU, dureeVerrou);
    if (jeton == null) {
        refus.incrementAndGet();
        return;
    }
    try {
        List<Emprunt> retards = emprunts.findAllByRetourIsNullAndFinPrevueBeforeOrderByFinPrevueAsc(
                LocalDate.now(horloge));
        derniersRetards = retards.size();
        executions.incrementAndGet();
        derniereExecution = Instant.now();
        journal.info("[tache] {} emprunt(s) en retard", retards.size());
    } finally {
        verrou.liberer(CLE_VERROU, jeton);
    }
}
```

`fixedDelayString` attend la fin de l'exécution avant de compter le délai. `fixedRate` compterait depuis le début et pourrait empiler les exécutions si la tâche dure plus que la période. Pour une tâche qui touche une base, `fixedDelay` est presque toujours le bon choix.

Le verrou est pris avant la lecture, libéré dans un `finally`. Si l'acquisition échoue, le compteur `refus` augmente et la tâche ne fait rien. La vue expose `executions`, `refus`, `retards` et la date de dernière exécution : quatre observations pour une tâche invisible.

## Le verrou Redis

```java
package fr.exemple.bibliotheque.planification;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;

@Component
public class VerrouRedis {

    private static final RedisScript<Long> SUPPRIMER_SI_MIEN = new DefaultRedisScript<>(
            "if redis.call('get', KEYS[1]) == ARGV[1] then return redis.call('del', KEYS[1]) else return 0 end",
            Long.class);

    private final StringRedisTemplate redis;

    public VerrouRedis(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public String acquerir(String cle, Duration duree) {
        String jeton = UUID.randomUUID().toString();
        Boolean obtenu = redis.opsForValue().setIfAbsent(cle, jeton, duree);
        return Boolean.TRUE.equals(obtenu) ? jeton : null;
    }

    public boolean liberer(String cle, String jeton) {
        Long resultat = redis.execute(SUPPRIMER_SI_MIEN, List.of(cle), jeton);
        return resultat != null && resultat == 1L;
    }
}
```

`setIfAbsent(cle, jeton, duree)` correspond à `SET clé jeton NX PX durée`. Si la clé existe, Redis ne fait rien et renvoie `false`. Le jeton est un UUID : il permet de vérifier que le libérateur est bien le propriétaire. La libération utilise un script Lua :

```lua
if redis.call('get', KEYS[1]) == ARGV[1] then
  return redis.call('del', KEYS[1])
else
  return 0
end
```

Ce script est atomique : entre le `GET` et le `DEL`, personne ne peut s'intercaler. Sans lui, un `GET` suivi d'un `DEL` applicatif pourrait supprimer le verrou d'un autre client si le premier a expiré entre les deux commandes.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="405" viewBox="0 0 780 405" role="img">
<defs>
<marker id="vr-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="vr-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="vr-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="vr-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="vr-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="vr-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="vr-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="405.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="27.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Un seul planificateur exécute la tâche</text><rect x="24.0" y="58.0" width="190.0" height="92.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.6"/><text x="119.0" y="82.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#2f7ed8" font-weight="700" text-anchor="middle">instance A</text><text x="119.0" y="102.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">@Scheduled</text><text x="119.0" y="120.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">toutes les secondes</text><text x="119.0" y="138.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">jeton A-7f3</text><rect x="24.0" y="180.0" width="190.0" height="92.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="119.0" y="204.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#2e9b4f" font-weight="700" text-anchor="middle">instance B</text><text x="119.0" y="224.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">@Scheduled</text><text x="119.0" y="242.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">même tâche</text><text x="119.0" y="260.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">jeton B-91c</text><rect x="296.0" y="60.0" width="200.0" height="120.0" rx="8" fill="#e6eef6" stroke="#c26a00" stroke-width="1.8"/><text x="396.0" y="84.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#c26a00" font-weight="700" text-anchor="middle">Redis</text><text x="396.0" y="104.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">SET clé jeton</text><text x="396.0" y="121.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">NX PX 800</text><text x="396.0" y="141.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">biblio:verrou:retards</text><text x="396.0" y="162.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">TTL = 800 ms</text><line x1="214.0" y1="104.0" x2="296.0" y2="104.0" stroke="#2f7ed8" stroke-width="2" marker-end="url(#vr-b)"/><line x1="214.0" y1="226.0" x2="296.0" y2="150.0" stroke="#2e9b4f" stroke-width="2" marker-end="url(#vr-g)"/><text x="258.0" y="94.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#2f7ed8" font-weight="400" text-anchor="middle">SET NX</text><text x="258.0" y="205.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#2e9b4f" font-weight="400" text-anchor="middle">SET NX</text><rect x="544.0" y="58.0" width="206.0" height="60.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.5"/><text x="647.0" y="80.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">A : OK</text><text x="647.0" y="99.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">exécute et libère</text><rect x="544.0" y="132.0" width="206.0" height="60.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.5"/><text x="647.0" y="154.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#d9472b" font-weight="700" text-anchor="middle">B : refusé</text><text x="647.0" y="173.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">refus++</text><line x1="496.0" y1="96.0" x2="544.0" y2="88.0" stroke="#2e9b4f" stroke-width="2" marker-end="url(#vr-g)"/><line x1="496.0" y1="138.0" x2="544.0" y2="160.0" stroke="#d9472b" stroke-width="2" marker-end="url(#vr-r)"/><rect x="40.0" y="304.0" width="700.0" height="62.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.5" stroke-dasharray="5 4"/><text x="390.0" y="324.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#7b4bb3" font-weight="700" text-anchor="middle">Libération atomique : GET == jeton puis DEL, dans un script Lua.</text><text x="390.0" y="342.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">Le TTL protège du crash ; il doit rester supérieur à la durée normale de la tâche.</text><text x="390.0" y="359.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="400" text-anchor="middle">Sans comparaison de jeton, un client lent peut effacer le verrou d'un autre.</text>
</svg><figcaption>Les deux instances tentent le même SET NX. Une seule obtient la clé et exécute ; l'autre compte un refus. La libération compare le jeton avant de supprimer.</figcaption></figure>

## Mesurer la tâche et le verrou

```bash
api /demo/planification | python -c "import json, sys; d = json.load(sys.stdin); print('retards =', d['retards']); print('refus =', d['refus']); print('tâche exécutée =', d['executions'] > 0)"
```

<p class="res">Résultat</p>

```text
retards = 2
refus = 0
tâche exécutée = True
```

`retards = 2` correspond aux deux emprunts non rendus dont la date de fin est dépassée au 20 décembre 2026. `refus = 0` est normal : une seule instance tourne dans l'atelier, elle prend toujours le verrou. La tâche a bien été exécutée au moins une fois.

La démonstration du verrou simule deux clients :

```bash
api /demo/planification/verrou -X POST
```

<p class="res">Résultat</p>

```text
{
  "premierAcquis" : true,
  "secondAcquis" : false,
  "libere" : true
}
```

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

```java
package fr.exemple.bibliotheque.batch;

import java.time.LocalDate;

import javax.sql.DataSource;

import org.springframework.batch.core.configuration.annotation.StepScope;
import org.springframework.batch.core.job.Job;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.Step;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.infrastructure.item.database.JdbcCursorItemReader;
import org.springframework.batch.infrastructure.item.database.builder.JdbcCursorItemReaderBuilder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class BatchConfiguration {

    @Bean
    public Job amendesJob(JobRepository depotJobs, Step amendesStep) {
        return new JobBuilder("amendesJob", depotJobs)
                .start(amendesStep)
                .build();
    }

    @Bean
    public Step amendesStep(JobRepository depotJobs, PlatformTransactionManager transactions,
            JdbcCursorItemReader<EmpruntRetard> lecteurRetards, AmendeProcessor processeur,
            AmendeRepository amendes) {
        return new StepBuilder("amendesStep", depotJobs)
                .<EmpruntRetard, Amende>chunk(10, transactions)
                .reader(lecteurRetards)
                .processor(processeur)
                .writer(amendes::saveAll)
                .build();
    }

    @Bean
    @StepScope
    public JdbcCursorItemReader<EmpruntRetard> lecteurRetards(DataSource source,
            @Value("#{jobParameters['date']}") String date) {
        return new JdbcCursorItemReaderBuilder<EmpruntRetard>()
                .name("lecteurRetards")
                .dataSource(source)
                .sql("""
                        SELECT id, isbn, membre_id, debut, fin_prevue
                        FROM emprunt
                        WHERE retour IS NULL AND fin_prevue < ?
                        ORDER BY id
                        """)
                .preparedStatementSetter(ps -> ps.setString(1, date))
                .rowMapper((rs, numero) -> new EmpruntRetard(
                        rs.getLong("id"),
                        rs.getString("isbn"),
                        rs.getString("membre_id"),
                        rs.getObject("debut", LocalDate.class),
                        rs.getObject("fin_prevue", LocalDate.class)))
                .build();
    }
}
```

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

```java
package fr.exemple.bibliotheque.batch;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import org.springframework.batch.infrastructure.item.ItemProcessor;

@Component
public class AmendeProcessor implements ItemProcessor<EmpruntRetard, Amende> {

    private final AmendeRepository amendes;
    private final Clock horloge;
    private final BigDecimal penaliteParJour;
    private LocalDate reference;

    public AmendeProcessor(AmendeRepository amendes, Clock horloge,
            @Value("${bibliotheque.penalite-par-jour}") BigDecimal penaliteParJour) {
        this.amendes = amendes;
        this.horloge = horloge;
        this.penaliteParJour = penaliteParJour;
    }

    public void setReference(LocalDate reference) {
        this.reference = reference;
    }

    @Override
    public Amende process(EmpruntRetard emprunt) {
        if (amendes.existsByEmpruntId(emprunt.id())) {
            return null;
        }
        LocalDate date = reference != null ? reference : LocalDate.now(horloge);
        long jours = ChronoUnit.DAYS.between(emprunt.finPrevue(), date);
        BigDecimal montant = penaliteParJour.multiply(BigDecimal.valueOf(jours));
        return new Amende(emprunt.id(), emprunt.isbn(), emprunt.membreId(), jours, montant,
                LocalDateTime.now(horloge));
    }
}
```

Le processeur calcule les jours de retard entre `finPrevue` et la date de référence, multiplie par la pénalité quotidienne (0,50 €) et construit une `Amende`. Il vérifie d'abord `existsByEmpruntId` : si une amende existe déjà pour cet emprunt, il renvoie `null`. En Spring Batch, un processeur qui renvoie `null` **filtre** l'élément : il n'est pas écrit. C'est la première barrière d'idempotence.

La table `amende` ajoute une contrainte d'unicité sur `emprunt_id` : même si le processeur était contourné, la base refuserait le doublon. Deux barrières valent mieux qu'une.

## Le contrôleur de lancement

```java
@PostMapping("/amendes")
public BilanBatch lancer(@RequestParam(required = false) String date) throws Exception {
    String reference = date != null ? date : LocalDate.now(horloge).toString();
    JobParameters parametres = new JobParametersBuilder()
            .addString("date", reference)
            .addLong("run.id", System.nanoTime())
            .toJobParameters();
    JobExecution execution = lanceur.run(amendesJob, parametres);
    StepExecution etape = execution.getStepExecutions().iterator().next();
    return new BilanBatch("amendesJob", reference, execution.getStatus().name(),
            execution.getExitStatus().getExitCode(), etape.getReadCount(), etape.getWriteCount(),
            amendes.count());
}
```

Le lanceur reçoit deux paramètres : `date` (la référence métier) et `run.id` (un identifiant unique). Sans `run.id`, relancer le même job avec la même date produirait une `JobInstanceAlreadyCompleteException` : Spring Batch considère qu'une instance est définie par ses paramètres. `run.id` force une nouvelle instance à chaque appel.

Le contrôleur renvoie le statut, le code de sortie, les compteurs de la step et le total d'amendes. C'est un bilan, pas un log.

## Le premier passage

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="420" viewBox="0 0 780 420" role="img">
<defs>
<marker id="ba-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ba-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ba-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ba-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ba-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ba-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ba-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="420.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="27.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Un job, une étape, des chunks de dix</text><rect x="24.0" y="54.0" width="150.0" height="70.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.6"/><text x="99.0" y="78.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#2f7ed8" font-weight="700" text-anchor="middle">POST /batch</text><text x="99.0" y="97.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">/amendes?date=...</text><rect x="210.0" y="54.0" width="150.0" height="70.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.8"/><text x="285.0" y="78.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#0f3a5f" font-weight="700" text-anchor="middle">JobLauncher</text><text x="285.0" y="97.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">run.id unique</text><line x1="174.0" y1="89.0" x2="210.0" y2="89.0" stroke="#2f7ed8" stroke-width="2" marker-end="url(#ba-b)"/><rect x="398.0" y="42.0" width="214.0" height="94.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.6"/><text x="505.0" y="63.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#0f3a5f" font-weight="700" text-anchor="middle">amendesJob</text><rect x="414.0" y="76.0" width="182.0" height="46.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.3"/><text x="505.0" y="94.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#2e9b4f" font-weight="700" text-anchor="middle">amendesStep</text><text x="505.0" y="111.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">chunk(10, transactions)</text><line x1="360.0" y1="89.0" x2="398.0" y2="89.0" stroke="#0f3a5f" stroke-width="2" marker-end="url(#ba-a)"/><rect x="24.0" y="174.0" width="172.0" height="68.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.5"/><text x="110.0" y="196.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#c26a00" font-weight="700" text-anchor="middle">reader</text><text x="110.0" y="214.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">JdbcCursorItemReader</text><text x="110.0" y="231.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">emprunts en retard</text><rect x="238.0" y="174.0" width="172.0" height="68.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.5"/><text x="324.0" y="196.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#7b4bb3" font-weight="700" text-anchor="middle">processor</text><text x="324.0" y="214.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">AmendeProcessor</text><text x="324.0" y="231.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="400" text-anchor="middle">null si déjà traitée</text><rect x="452.0" y="174.0" width="172.0" height="68.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.5"/><text x="538.0" y="196.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#2e9b4f" font-weight="700" text-anchor="middle">writer</text><text x="538.0" y="214.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">amendes::saveAll</text><text x="538.0" y="231.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">transaction du chunk</text><line x1="196.0" y1="208.0" x2="238.0" y2="208.0" stroke="#c26a00" stroke-width="2" marker-end="url(#ba-o)"/><line x1="410.0" y1="208.0" x2="452.0" y2="208.0" stroke="#7b4bb3" stroke-width="2" marker-end="url(#ba-p)"/><line x1="505.0" y1="136.0" x2="505.0" y2="158.0" stroke="#0f3a5f" stroke-width="1.4" stroke-dasharray="4 3"/><line x1="505.0" y1="158.0" x2="110.0" y2="158.0" stroke="#0f3a5f" stroke-width="1.4" stroke-dasharray="4 3"/><line x1="110.0" y1="158.0" x2="110.0" y2="174.0" stroke="#0f3a5f" stroke-width="1.6" marker-end="url(#ba-a)"/><rect x="660.0" y="174.0" width="96.0" height="68.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.5"/><text x="708.0" y="196.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#d9472b" font-weight="700" text-anchor="middle">Amende</text><text x="708.0" y="214.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">table</text><text x="708.0" y="231.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">unique</text><line x1="624.0" y1="208.0" x2="660.0" y2="208.0" stroke="#2e9b4f" stroke-width="2" marker-end="url(#ba-g)"/><rect x="40.0" y="286.0" width="700.0" height="74.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.5" stroke-dasharray="4 3"/><text x="390.0" y="308.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#0f3a5f" font-weight="700" text-anchor="middle">JobRepository JDBC</text><text x="390.0" y="328.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">BATCH_JOB_INSTANCE · BATCH_JOB_EXECUTION · BATCH_STEP_EXECUTION</text><text x="390.0" y="347.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#2e9b4f" font-weight="400" text-anchor="middle">lus = 2, écrits = 2 au premier passage ; lus = 2, écrits = 0 à la relance</text><line x1="505.0" y1="136.0" x2="505.0" y2="286.0" stroke="#8a96a3" stroke-width="1.2" stroke-dasharray="3 3"/>
</svg><figcaption>Le lanceur crée une instance de job. La step lit les emprunts en retard par chunk de dix, le processeur filtre les doublons, l'écrivain enregistre les amendes. Le JobRepository conserve l'historique dans les tables BATCH_*.</figcaption></figure>

```bash
api '/batch/amendes?date=2026-12-20' -X POST
```

<p class="res">Résultat</p>

```text
{
  "job" : "amendesJob",
  "reference" : "2026-12-20",
  "statut" : "COMPLETED",
  "sortie" : "COMPLETED",
  "lus" : 2,
  "ecrits" : 2,
  "totalAmendes" : 2
}
```

Deux emprunts lus, deux amendes écrites. La date de référence est le 20 décembre 2026 :

| Emprunt | Fin prévue | Jours de retard | Montant |
|---|---|---|---|
| 1, Le Petit Prince | 22 novembre 2026 | 28 | 14,00 € |
| 2, Clean Code | 11 décembre 2026 | 9 | 4,50 € |

```bash
api /batch/amendes
```

<p class="res">Résultat</p>

```text
[ {
  "empruntId" : 1,
  "isbn" : "9782070612758",
  "membreId" : "A-001",
  "joursRetard" : 28,
  "montant" : 14.00,
  "creeLe" : "2026-12-20T00:00:00",
  "id" : 1
}, {
  "empruntId" : 2,
  "isbn" : "9780132350884",
  "membreId" : "A-002",
  "joursRetard" : 9,
  "montant" : 4.50,
  "creeLe" : "2026-12-20T00:00:00",
  "id" : 2
} ]
```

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

```bash
api '/batch/amendes?date=2026-12-20' -X POST
```

<p class="res">Résultat</p>

```text
{
  "job" : "amendesJob",
  "reference" : "2026-12-20",
  "statut" : "COMPLETED",
  "sortie" : "COMPLETED",
  "lus" : 2,
  "ecrits" : 0,
  "totalAmendes" : 2
}
```

Même date, même statut, même nombre de lectures, mais `ecrits = 0` et `totalAmendes = 2`. Le processeur a filtré les deux emprunts déjà traités. La contrainte d'unicité n'a même pas eu à intervenir.

## Lire l'historique

`JobExplorer` interroge le JobRepository. Le contrôleur liste les instances du job, puis leurs exécutions :

```java
@GetMapping("/executions")
public List<ExecutionBatch> executions() {
    return explorateur.getJobInstances("amendesJob", 0, 20).stream()
            .flatMap(instance -> explorateur.getJobExecutions(instance).stream())
            .map(execution -> new ExecutionBatch(execution.getId(), execution.getStatus().name(),
                    execution.getStepExecutions().stream().mapToLong(StepExecution::getReadCount).sum(),
                    execution.getStepExecutions().stream().mapToLong(StepExecution::getWriteCount).sum()))
            .toList();
}
```

`getJobInstances("amendesJob", 0, 20)` renvoie les instances, et `getJobExecutions` leurs exécutions. Chaque `StepExecution` porte les compteurs lus et écrits. Le résultat montre les deux passages, du plus récent au plus ancien :

```bash
api /batch/executions
```

<p class="res">Résultat</p>

```text
[ {
  "execution" : 2,
  "statut" : "COMPLETED",
  "lus" : 2,
  "ecrits" : 0
}, {
  "execution" : 1,
  "statut" : "COMPLETED",
  "lus" : 2,
  "ecrits" : 2
} ]
```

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

```properties
# --- Actuator ---------------------------------------------------------------------
management.endpoints.web.exposure.include=health,info,metrics,shutdown
management.endpoint.health.show-details=always
management.endpoint.shutdown.access=unrestricted
management.info.env.enabled=true
info.bibliotheque.tome=23
info.bibliotheque.description=La biblioth\u00e8que, Spring avancé
```

`show-details=always` est pratique en atelier : la réponse health détaille H2, Redis, disque. En production, `when-authorized` ou `never` évite de révéler la topologie. `shutdown` est exposé sans authentification : c'est une **démonstration**, pas une configuration à copier. Un endpoint shutdown ouvert permet à n'importe qui d'arrêter l'application.

## La vue métier

`/etat` est un contrôleur ordinaire qui agrège quatre dépôts :

```java
package fr.exemple.bibliotheque.demo;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import fr.exemple.bibliotheque.audit.JournalAuditRepository;
import fr.exemple.bibliotheque.batch.AmendeRepository;
import fr.exemple.bibliotheque.emprunt.EmpruntRepository;
import fr.exemple.bibliotheque.livre.LivreRepository;

@RestController
@RequestMapping("/etat")
public class EtatControleur {

    private final LivreRepository livres;
    private final EmpruntRepository emprunts;
    private final AmendeRepository amendes;
    private final JournalAuditRepository journal;

    public EtatControleur(LivreRepository livres, EmpruntRepository emprunts, AmendeRepository amendes,
            JournalAuditRepository journal) {
        this.livres = livres;
        this.emprunts = emprunts;
        this.amendes = amendes;
        this.journal = journal;
    }

    @GetMapping
    public Etat etat() {
        return new Etat(livres.count(), emprunts.countByRetourIsNull(), amendes.count(), journal.count());
    }

    public record Etat(long livres, long empruntsEnCours, long amendes, long lignesAudit) {
    }
}
```

Il ne dépend pas d'Actuator : il dépend des dépôts JPA. C'est une projection métier, utile pour la campagne et pour un tableau de bord. Elle pourrait être enrichie (chiffre d'affaires, retards par formule) sans toucher à la santé technique.

<figure class="schema"><svg xmlns="http://www.w3.org/2000/svg" width="780" height="380" viewBox="0 0 780 380" role="img">
<defs>
<marker id="ob-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ob-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ob-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ob-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ob-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ob-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ob-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="380.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="27.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">La même application, quatre points de vue</text><rect x="292.0" y="58.0" width="196.0" height="86.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.8"/><text x="390.0" y="84.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#0f3a5f" font-weight="700" text-anchor="middle">bibliothèque</text><text x="390.0" y="105.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#8a96a3" font-weight="400" text-anchor="middle">port 8097</text><text x="390.0" y="124.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">Spring Boot 4.2</text><rect x="30.0" y="220.0" width="165.0" height="96.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.6"/><text x="112.0" y="244.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2f7ed8" font-weight="700" text-anchor="middle">métier</text><text x="112.0" y="264.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">/etat</text><text x="112.0" y="283.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">livres, emprunts, amendes, audit</text><text x="112.0" y="301.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#2f7ed8" font-weight="600" text-anchor="middle">vérifié</text><line x1="390.0" y1="144.0" x2="112.0" y2="220.0" stroke="#2f7ed8" stroke-width="1.2" stroke-dasharray="4 3"/><rect x="215.0" y="220.0" width="165.0" height="96.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="297.0" y="244.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">santé</text><text x="297.0" y="264.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">/actuator/health</text><text x="297.0" y="283.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">statut global UP</text><text x="297.0" y="301.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#2e9b4f" font-weight="600" text-anchor="middle">vérifié</text><line x1="390.0" y1="144.0" x2="297.0" y2="220.0" stroke="#2e9b4f" stroke-width="1.2" stroke-dasharray="4 3"/><rect x="400.0" y="220.0" width="165.0" height="96.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.6"/><text x="482.0" y="244.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#c26a00" font-weight="700" text-anchor="middle">métriques</text><text x="482.0" y="264.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">/actuator/metrics</text><text x="482.0" y="283.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">cache.gets, cache.puts</text><text x="482.0" y="301.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#c26a00" font-weight="600" text-anchor="middle">vérifié</text><line x1="390.0" y1="144.0" x2="482.0" y2="220.0" stroke="#c26a00" stroke-width="1.2" stroke-dasharray="4 3"/><rect x="585.0" y="220.0" width="165.0" height="96.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.6"/><text x="667.0" y="244.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#7b4bb3" font-weight="700" text-anchor="middle">campagne</text><text x="667.0" y="264.0" font-family="Consolas, 'Courier New', monospace" font-size="8" fill="#1f2328" font-weight="400" text-anchor="middle">sorties/*.txt</text><text x="667.0" y="283.0" font-family="Segoe UI, Arial, sans-serif" font-size="8" fill="#8a96a3" font-weight="400" text-anchor="middle">23 fichiers, dont celui-ci</text><text x="667.0" y="301.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#7b4bb3" font-weight="600" text-anchor="middle">vérifié</text><line x1="390.0" y1="144.0" x2="667.0" y2="220.0" stroke="#7b4bb3" stroke-width="1.2" stroke-dasharray="4 3"/><rect x="40.0" y="336.0" width="700.0" height="30.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.2" stroke-dasharray="4 3"/><text x="390.0" y="355.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#d9472b" font-weight="400" text-anchor="middle">Exposer /actuator/** sans authentification révèle l'état interne : à réserver à l'atelier.</text>
</svg><figcaption>La même application se lit à quatre niveaux : la vue métier, la sonde de santé, les métriques de cache et les sorties de campagne. Chacun répond à une question différente.</figcaption></figure>

## L'état après la campagne

Après les chapitres précédents, l'état a changé :

```bash
api /etat
```

<p class="res">Résultat</p>

```text
{
  "livres" : 4,
  "empruntsEnCours" : 2,
  "amendes" : 2,
  "lignesAudit" : 3
}
```

Les quatre livres sont toujours là, deux emprunts restent en cours, deux amendes ont été créées par le job, et trois lignes d'audit correspondent aux opérations de démonstration : un emprunt, un retour et une ligne indépendante `REQUIRES_NEW`. Cette vue est la **somme** des effets de tous les chapitres : c'est ce qui rend la campagne intéressante.

La sonde de santé :

```bash
api /actuator/health | python -c "import json, sys; print('statut =', json.load(sys.stdin)['status'])"
```

<p class="res">Résultat</p>

```text
statut = UP
```

Le statut `UP` signifie que les indicateurs configurés répondent : H2, Redis, disque. Il ne prouve pas que le job a bien tourné, ni que le cache est cohérent. C'est une sonde de disponibilité, pas une preuve métier.

Le catalogue complet :

```bash
api /livres
```

<p class="res">Résultat</p>

```text
[ {
  "isbn" : "9780132350884",
  "titre" : "Clean Code",
  "auteur" : "Robert C. Martin",
  "exemplaires" : 1,
  "disponibles" : 0
}, {
  "isbn" : "9782070612758",
  "titre" : "Le Petit Prince",
  "auteur" : "Antoine de Saint-Exupéry",
  "exemplaires" : 2,
  "disponibles" : 1
}, {
  "isbn" : "9782221256107",
  "titre" : "Dune",
  "auteur" : "Frank Herbert",
  "exemplaires" : 2,
  "disponibles" : 2
}, {
  "isbn" : "9782253039397",
  "titre" : "Le Nom de la rose",
  "auteur" : "Umberto Eco",
  "exemplaires" : 1,
  "disponibles" : 1
} ]
```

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

```bash
api /etat
```

<p class="res">Résultat</p>

```text
{
  "livres" : 4,
  "empruntsEnCours" : 2,
  "amendes" : 2,
  "lignesAudit" : 3
}
```

Les compteurs sont ceux du chapitre 9 : 4 livres, 2 emprunts, 2 amendes, 3 lignes d'audit. La campagne n'a pas « ajouté » de données après le bilan ; elle a exécuté les scénarios dans l'ordre.

Le nombre de sorties :

```bash
find sorties -name '*.txt' | wc -l
```

<p class="res">Résultat</p>

```text
22
```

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
