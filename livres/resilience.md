% Résilience et systèmes distribués
<style>
/* propre au tome Résilience : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.1pt; line-height: 1.28; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.3pt; line-height: 1.23; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
.campagne p.res + .hl { break-inside: auto; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Résilience<br>réessayer, isoler, compenser</div>
  <div class="s">Resilience4j, idempotence, outbox transactionnelle,<br>Kafka, consommateur idempotent, sagas</div>
  <div class="rule"></div>
  <div class="m">Java 17 · Maven · H2 · Kafka 4.4 · Resilience4j 2.3<br>Projet fil rouge : la bibliothèque qui résiste aux pannes</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le vingt et unième de la série. Les tomes précédents ont construit la bibliothèque, l'ont déployée, testée, sécurisée et observée. Ils ont aussi montré Kafka (tome *Messagerie et événements*) et les tests d'intégration (tome *Tests avancés*). Ce tome-ci pose une question différente : **que fait le logiciel quand quelque chose casse ?** Un service qui répond trop lentement, une base qui refuse une écriture, un courtier Kafka qui redémarre, un adhérent inconnu au milieu d'une inscription. La **résilience** est l'ensemble des décisions qui permettent de continuer à rendre service, ou de s'arrêter proprement, quand le monde ne coopère pas.

Le fil rouge reste la bibliothèque : des emprunts, des adhérents, des réservations et des événements. Le code est un projet Java 17 autonome, sans Spring : Maven, Resilience4j, H2, le client Kafka et Jackson. Cette sobriété est volontaire. Les politiques de résilience se lisent mieux quand elles ne sont pas noyées dans un cadre applicatif, et chaque démonstration peut être rejouée en quelques secondes.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Des sorties réelles, et des identifiants qui changent

Toutes les commandes du livre ont été exécutées sur l'atelier, et chaque bloc **Résultat** est leur sortie réelle : les 28 tests passent, le courtier Kafka tourne dans Docker. En revanche, les identifiants d'événements sont des UUID tirés à chaque exécution, et les durées des démonstrations varient de quelques millisecondes. Les valeurs marquées comme identifiants seront donc différentes chez vous ; les compteurs, les états et les décisions, non.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Git Bash, Python 3 pour les scripts, Docker Desktop pour le seul chapitre Kafka, et une connexion Internet au premier lancement (dépendances Maven et image du courtier). Aucune base externe n'est nécessaire : H2 vit dans le processus, en mémoire pour les démonstrations et dans un fichier pour les essais libres.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Encaisser les pannes</p>
<p><span class="n">0</span>L'atelier : une bibliothèque qui tombe et se relève</p>
<p><span class="n">1</span>Idempotence : la clé qui absorbe le rejeu</p>
<p><span class="n">2</span>Réessai : quand la panne est passagère</p>
<p><span class="n">3</span>Disjoncteur : arrêter de frapper à une porte fermée</p>
<p><span class="n">4</span>Cloison et délai : isoler, borner, abandonner</p>
<p class="tp-part">Transactions distribuées</p>
<p><span class="n">5</span>Outbox transactionnelle : écrire et publier sans trou</p>
<p><span class="n">6</span>Consommateur idempotent : le doublon est normal</p>
<p><span class="n">7</span>Kafka de bout en bout : clé, groupe, rejeu</p>
<p><span class="n">8</span>Sagas : compenser ce qui a été fait</p>
<p class="tp-part">Synthèse et annexes</p>
<p><span class="n">9</span>Tester la résilience : scénarios, horloge, stabilité</p>
<p><span class="n">10</span>Campagne, incident et bilan</p>
<p><span class="n">A</span>Corrigés des exercices</p>
<p><span class="n">B</span>Aide-mémoire : politiques, SQL, Kafka</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

Le projet est dans `code/bibliotheque-resilience`. Il tient en quinze classes de production et six classes de test :

| Dossier | Contenu |
|---|---|
| `src/main/java/fr/exemple/resilience` | le domaine (emprunts, réservations, événements), les politiques Resilience4j, le client HTTP, l'outbox, le bus mémoire et Kafka, la saga, la démonstration `Demo` |
| `src/test/java/fr/exemple/resilience` | 28 tests JUnit 5, sans Docker sauf si vous lancez le chapitre Kafka |
| `chapitres/`, `sorties/` | les commandes de chaque chapitre et leurs résultats réels |
| `compose.yaml` | un courtier Kafka 4.4 en mode KRaft, pour le chapitre 7 |
| `outils.sh`, `executer.py`, `remise-a-zero.sh` | la campagne qui rejoue tout et enregistre les sorties |

Le service des adhérents est simulé par un petit serveur HTTP local (`StubAdherents`, port 8095 en usage manuel, port éphémère dans les tests). Six identifiants déclenchent six scénarios fixes : succès, panne, lenteur, deux pannes puis succès, panne permanente, inconnu. C'est ce qui rend les démonstrations déterministes sans dépendre d'un vrai système externe.

| Identifiant | Réponse du stub | Usage dans le livre |
|---|---|---|
| `A-001` | `200` immédiat, Alice Martin | cas nominal, saga réussie |
| `A-002` | `500` immédiat | épuisement du budget de réessai |
| `A-003` | `200` après 800 ms | cloison saturée, délai dépassé |
| `A-004` | `503` deux fois, puis `200` | réessai qui finit par réussir |
| `A-005` | `503` permanent | ouverture du disjoncteur, échec de saga |
| `A-006` | `404` | erreur métier non réessayée |

Ce tableau sert de **carte de test** : à la fin du livre, vous devez pouvoir dire, pour chaque identifiant, quelle politique réagit et pourquoi. Si un scénario ne produit pas la réaction attendue, c'est le réglage ou le code qu'il faut corriger, pas la démonstration.

</section>

# L'atelier : une bibliothèque qui tombe et se relève {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer **robustesse** (ne pas tomber) et **résilience** (se relever, ou dégrader proprement) ;
- situer les quatre modes de panne de l'atelier : lenteur, panne passagère, panne prolongée, saturation ;
- compiler le projet et lire le premier bilan des tests ;
- repérer, dans l'arborescence, la classe qui porte chaque politique.
</div>

<div class="box clair" markdown="1">
En clair

Un système distribué est un système où **une partie du monde est déjà en panne sans que vous le sachiez**. Le réseau oublie, retarde, duplique. Un service répond en deux secondes au lieu de vingt millisecondes. Un courtier redémarre. La résilience ne consiste pas à empêcher ces événements — on ne les empêche pas — mais à décider à l'avance ce qu'on fait : réessayer, attendre, refuser, isoler, compenser. Une politique de résilience est une **règle de décision explicite**, écrite dans le code et testée.
</div>

## Quatre pannes, quatre réponses

L'atelier raconte quatre histoires, et chaque chapitre ajoute une réponse :

| Panne | Symptôme | Réponse du tome |
|---|---|---|
| Le client rejoue une requête | deux emprunts pour un seul clic | **idempotence** (chapitre 1) |
| Le service échoue une fois sur trois | erreur visible, puis succès | **réessai** (chapitre 2) |
| Le service est durablement en panne | chaque appel attend et échoue | **disjoncteur** (chapitre 3) |
| Le service est lent et sature | files d'attente, fils bloqués | **cloison et délai** (chapitre 4) |

Les chapitres 5 à 8 changent d'échelle : il ne s'agit plus d'un appel, mais d'une **écriture métier** qui doit traverser deux systèmes (la base et Kafka) sans se perdre ni se dupliquer. On y trouve l'outbox transactionnelle, le consommateur idempotent, et la saga avec compensation.

## Compiler et mesurer le point de départ

Le projet se compile sans Spring, sans serveur d'application, sans base externe. La commande ci-dessous compile les quinze classes et affiche leurs noms :

```bash
compiler
echo
echo "Les sources de l'atelier :"
find src/main/java -name '*.java' | sort
```

<p class="res">Résultat</p>

```text
compilation : OK (26 classes)

Les sources de l'atelier :
src/main/java/fr/exemple/resilience/Adherents.java
src/main/java/fr/exemple/resilience/BaseDonnees.java
src/main/java/fr/exemple/resilience/BusEnMemoire.java
src/main/java/fr/exemple/resilience/BusEvenements.java
src/main/java/fr/exemple/resilience/BusKafka.java
src/main/java/fr/exemple/resilience/ClientAdherentsHttp.java
src/main/java/fr/exemple/resilience/ConsommateurIdempotent.java
src/main/java/fr/exemple/resilience/Demo.java
src/main/java/fr/exemple/resilience/EditeurOutbox.java
src/main/java/fr/exemple/resilience/Evenements.java
src/main/java/fr/exemple/resilience/OrchestrateurSaga.java
src/main/java/fr/exemple/resilience/PolitiquesResilience.java
src/main/java/fr/exemple/resilience/ServiceAdherents.java
src/main/java/fr/exemple/resilience/ServiceEmprunts.java
src/main/java/fr/exemple/resilience/StubAdherents.java
```

Le compte est un fait, pas une promesse : 26 fichiers `.class` pour quinze sources, car les classes internes (`record`, exceptions, implémentations anonymes) produisent aussi des fichiers. Ce n'est pas un indicateur de qualité ; c'est un moyen de vérifier que l'atelier est bien celui du livre.

Les tests, ensuite, sont la véritable photographie du socle :

```bash
tests
```

<p class="res">Résultat</p>

```text
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.477 s -- in fr.exemple.resilience.BaseDonneesTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.429 s -- in fr.exemple.resilience.ClientAdherentsHttpTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.034 s -- in fr.exemple.resilience.OrchestrateurSagaTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.161 s -- in fr.exemple.resilience.OutboxTest
[INFO] Tests run: 6, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 2.667 s -- in fr.exemple.resilience.ServiceAdherentsTest
[INFO] Tests run: 4, Failures: 0, Errors: 0, Skipped: 0, Time elapsed: 0.031 s -- in fr.exemple.resilience.ServiceEmpruntsTest
[INFO] Tests run: 28, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

Six classes, 28 tests, zéro échec. Les tests HTTP démarrent un vrai serveur sur un port éphémère ; les tests de résilience attendent de vraies millisecondes ; les tests de saga utilisent une base H2 en mémoire. Aucun n'a besoin de Docker : Kafka n'est sollicité que par la démonstration du chapitre 7.

<div class="box piege" markdown="1">
Les tests ne prouvent pas la production

28 tests verts prouvent que les décisions codées se comportent comme prévu sur six scénarios. Ils ne prouvent ni que le seuil du disjoncteur convient à votre trafic, ni que le délai de 250 ms est réaliste pour votre réseau, ni que la clé d'idempotence est conservée assez longtemps. Les tests valident la **mécanique** ; le réglage reste une affaire de mesure, et de terrain.
</div>

## Où lire quoi

Le parcours d'une requête est volontairement court. `Demo` appelle un service ; le service appelle un client HTTP ; le client appelle `StubAdherents`. Autour de cet appel, `PolitiquesResilience` fabrique les quatre politiques. Pour les événements, `BaseDonnees` tient les tables `emprunt`, `outbox` et `consommation` ; `EditeurOutbox` publie ; `BusKafka` ou `BusEnMemoire` transporte ; `ConsommateurIdempotent` filtre les doublons ; `OrchestrateurSaga` coordonne les étapes et les compensations.

Cette carte suffit pour commencer. Chaque chapitre isole une pièce, la fait parler, puis la remet dans l'ensemble.

## Le vocabulaire des pannes

Trois mots reviennent, et les confondre coûte cher. Une **faute** (`fault`) est une cause : un disque plein, un bug, un câble débranché. Une **erreur** (`error`) est un état interne incorrect produit par la faute : une exception, une valeur aberrante. Une **panne** (`failure`) est le symptôme observable : le service ne répond plus, ou répond faux. La résilience agit sur les trois niveaux : prévenir la faute (redondance), détecter l'erreur (validation, tests), contenir la panne (politiques de ce tome). Un disjoncteur ne répare pas un disque plein ; il évite que toute l'application attende le disque.

Deuxième distinction : **disponibilité** et **capacité**. Un service qui répond `503` en 5 ms est disponible au sens réseau, mais il ne rend pas le service métier. Un service qui répond en 30 s est techniquement disponible, mais inutilisable. Les politiques de résilience arbitrent entre ces deux dimensions : le fail-fast privilégie la latence au détriment de la réussite, la file d'attente fait l'inverse, et le cache tente de gagner sur les deux.

Troisième distinction : **délai** et **durée**. Un délai (`timeout`) est une limite qu'on s'impose ; une durée est ce qui se passe réellement. Confondre les deux conduit à des réglages faux : « le service répond en 2 s » n'est pas une raison pour fixer un délai à 2 s, car cette durée est déjà une moyenne dégradée. On règle un délai sur le **p99 acceptable**, pas sur le temps observé pendant l'incident.

## Exercices

**★** Pour chacune des quatre pannes du tableau, dire si elle est **transitoire** ou **durable**, et pourquoi la réponse change.

**★★** Lancer `./mvnw -q exec:java -Dexec.args="aide"` et expliquer chaque commande proposée.

**★★★** Proposer deux pannes qui ne sont couvertes par aucun chapitre, et esquisser la politique qui les traiterait.

## Mini-projet

Écrire un test qui démarre `StubAdherents`, appelle `A-003` avec un délai de 100 ms et vérifie qu'une `HttpTimeoutException` est levée **avant** que le serveur ait fini de dormir. Mesurer la durée du test : elle doit rester proche de 100 ms, pas de 800 ms.

## À retenir

- Résilience ≠ robustesse : on accepte la panne et on décide d'avance.
- Quatre pannes d'atelier : rejeu, panne passagère, panne durable, saturation.
- 28 tests réels couvrent la mécanique ; les seuils se règlent par la mesure.
- Une politique non testée est une intention, pas une garantie.

# Idempotence : la clé qui absorbe le rejeu {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre pourquoi un client rejoue une requête, même quand il a reçu une réponse ;
- distinguer une opération **idempotente** d'une opération **sûre** ;
- implémenter une clé d'idempotence avec une contrainte d'unicité en base ;
- lire le scénario de rejeu et vérifier qu'il ne crée qu'un seul emprunt.
</div>

<div class="box clair" markdown="1">
En clair

Une opération est **idempotente** si la répéter produit le même effet que l'exécuter une fois. `GET /livres/978-1` est idempotent et même sûr : il ne change rien. `DELETE /emprunts/42` est idempotent : après la première suppression, les suivantes ne changent plus l'état. `POST /emprunts` ne l'est pas : deux appels créent deux emprunts. Or un client ne sait pas toujours si son `POST` a été reçu. Le réseau peut perdre la réponse après que le serveur a écrit. Le client réessaie donc — et sans clé, il duplique.
</div>

## Le scénario, mesuré

La démonstration envoie deux fois la même clé `cle-001`, puis une clé différente :

```bash
demo idempotence
```

<p class="res">Résultat</p>

```text
== Idempotence : la clé absorbe le rejeu ==
appel 1 cle-001 : nouveau=true emprunt=1
appel 2 cle-001 : nouveau=false emprunt=1
appel 3 cle-002 : nouveau=true emprunt=2
lignes emprunt : 2
```

Les deux premiers appels renvoient `nouveau=false` et `emprunt=1` : le second n'a rien créé, il a **relu** le premier. Le troisième, avec `cle-002`, crée un second emprunt. La table contient deux lignes, pas trois. C'est tout l'objectif : le rejeu est absorbé par la clé.

## La clé et la contrainte

La clé est fournie par le client (ou par la passerelle) et attachée à l'intention métier : « cet emprunt de ce livre par cet adhérent ». Elle est stockée dans la ligne, avec une contrainte d'unicité :

```sql
s.execute("""
        CREATE TABLE IF NOT EXISTS emprunt (
          id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,
          isbn VARCHAR(32) NOT NULL,
          adherent VARCHAR(32) NOT NULL,
          cle_idempotence VARCHAR(64) UNIQUE,
          statut VARCHAR(16) NOT NULL DEFAULT 'ACTIF',
          cree_le TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)
```

La contrainte `UNIQUE` n'est pas un détail : elle transforme la règle « ne pas dupliquer » en **garantie de la base**. Même si deux fils, deux instances ou deux redémarrages se disputent la même clé, un seul `INSERT` passe ; l'autre reçoit une erreur SQL d'unicité (SQLState qui commence par `23`).

## La lecture avant l'écriture, puis la course

Le service fait d'abord une lecture : si la clé existe, il renvoie l'emprunt existant. Sinon il insère. Entre la lecture et l'insertion, une autre requête peut passer : c'est une **course**. Le code ne l'ignore pas ; il attrape l'erreur d'unicité et relit :

```java
package fr.exemple.resilience;

import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

public final class ServiceEmprunts {

    public record ResultatIdempotent(boolean nouveau, BaseDonnees.Emprunt emprunt) {}

    private final BaseDonnees base;

    public ServiceEmprunts(BaseDonnees base) {
        this.base = base;
    }

    /**
     * La clé est la barrière : un rejeu renvoie l'emprunt existant au lieu d'en créer un second.
     * L'unicité en base protège aussi deux appels concurrents.
     */
    public ResultatIdempotent emprunterIdempotent(String cle, String isbn, String adherent) throws SQLException {
        Optional<BaseDonnees.Emprunt> existant = base.empruntParCle(cle);
        if (existant.isPresent()) {
            return new ResultatIdempotent(false, existant.get());
        }
        try {
            return new ResultatIdempotent(true, base.insererEmprunt(cle, isbn, adherent));
        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                return new ResultatIdempotent(false, base.empruntParCle(cle).orElseThrow());
            }
            throw e;
        }
    }

    /** Emprunt et événement outbox dans une seule transaction. */
    public long emprunterAvecOutbox(String isbn, String adherent) throws SQLException {
        String evenementId = UUID.randomUUID().toString();
        return base.creerEmpruntAvecEvenement(
                isbn, adherent, Evenements.EMPRUNT_CREE,
                id -> Evenements.empruntCree(id, isbn, adherent), evenementId);
    }

    public long emprunterPourSaga(String isbn, String adherent) throws SQLException {
        return base.insererEmprunt("saga-" + UUID.randomUUID(), isbn, adherent).id();
    }
}
```

La méthode tient en une quinzaine de lignes utiles. La lecture rapide évite l'insertion dans le cas courant ; la contrainte et la relecture couvrent la course. C'est le patron classique : **optimiser le cas fréquent, garantir le cas rare**.

<div class="box piege" markdown="1">
Trois erreurs classiques

1. **Clé générée par le serveur** à chaque appel : elle change à chaque rejeu et ne protège rien. La clé doit être stable pour une intention donnée.
2. **Clé trop large** (`utilisateur` seul) : deux emprunts différents du même adhérent deviennent impossibles. La clé doit identifier *l'action*, pas la personne.
3. **Pas de purge** : la table des clés grossit indéfiniment. En production, on conserve la clé au moins aussi longtemps que le client peut rejouer (souvent 24 à 72 heures), puis on purge.
</div>

L'idempotence ne se limite pas à l'insertion : si l'emprunt déclenche un e-mail, un paiement ou un événement, ces effets doivent eux aussi être idempotents, ou porter la même clé. Une base propre avec deux e-mails envoyés n'est pas une opération idempotente.

## Exercices

**★** Expliquer pourquoi `PUT /livres/978-1` est idempotent alors que `POST /livres` ne l'est pas.

**★★** Ajouter une colonne `cree_le` et une requête de purge des clés de plus de 72 heures. Où la planifier ?

**★★★** Deux serveurs partagent la même base. Décrire précisément ce qui se passe si les deux reçoivent la même clé au même instant, puis si l'un tombe après l'insertion mais avant la réponse.

## Mini-projet

Ajouter au service une méthode `emprunterIdempotentAvecAdherent` qui vérifie l'adhérent avant l'insertion, tout en conservant la garantie d'unicité. Le test doit montrer qu'un rejeu avec un adhérent inconnu ne crée rien **et** ne renvoie pas l'emprunt existant d'un autre adhérent.

## À retenir

- Le rejeu est normal ; l'idempotence est la réponse.
- Une clé stable + une contrainte `UNIQUE` + une relecture = une seule ligne.
- La course entre lecture et écriture se règle par la base, pas par un `if`.
- Les effets de bord (mail, paiement, événement) doivent être idempotents eux aussi.

# Réessai : quand la panne est passagère {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer une erreur **transitoire** d'une erreur **définitive** ;
- configurer un réessai borné (`maxAttempts`, attente) avec Resilience4j ;
- vérifier qu'une exception métier n'est pas réessayée ;
- comprendre pourquoi le réessai exige une opération idempotente.
</div>

<div class="box clair" markdown="1">
En clair

Un réessai est une **seconde chance** donnée à une opération qui a échoué pour une raison temporaire : un paquet perdu, une connexion refusée pendant un redémarrage, un service qui répond `503` le temps de se mettre en route. Il ne faut pas réessayer une erreur définitive : un adhérent inconnu le restera, et réessayer ne fera que répéter la même réponse. La première décision est donc un **classement des erreurs**, pas un compteur de tentatives.
</div>

## Le scénario A-004 : deux pannes, puis le succès

Le stub des adhérents répond `503` aux deux premiers appels de `A-004`, puis `200` au troisième. La politique standard tente trois fois, avec 50 ms entre les essais :

```bash
demo retry
```

<p class="res">Résultat</p>

```text
== Réessai : deux pannes puis succès ==
A-004 : Claire Dubois (A-004), appels HTTP=3
A-002 : IndisponibleException, appels HTTP=3
```

`appels HTTP=3` est la preuve : le client a frappé trois fois, le service a fini par répondre. Dans le même programme, `A-002` échoue trois fois et l'exception remonte : le réessai a épuisé son budget. Le compteur est le même, la décision est différente, parce que le service ne guérit pas.

## La configuration

```java
public static Retry reessai(int tentatives, Duration attente) {
    return Retry.of("adherents", RetryConfig.custom()
            .maxAttempts(tentatives)
            .waitDuration(attente)
            .ignoreExceptions(Adherents.IntrouvableException.class)
            .build());
}
```

`maxAttempts(3)` compte la **tentative initiale** : trois appels au total, pas trois réessais après un premier appel. `waitDuration` est le temps entre deux tentatives. `ignoreExceptions(IntrouvableException.class)` dit une chose essentielle : une erreur métier connue ne consomme pas le budget. Sans cette clause, un `404` serait réessayé trois fois, pour rien.

En production, une attente fixe est rarement le bon choix. On préfère un **backoff exponentiel** avec un peu d'aléa : 100 ms, 200 ms, 400 ms, plafonné, plus une gigue de quelques dizaines de millisecondes. L'aléa évite que tous les clients réessaient au même instant et ne recreent la panne qu'ils essaient d'éviter.

<div class="box piege" markdown="1">
Le réessai peut aggraver la panne

Trois clients qui réessaient trois fois transforment 100 requêtes par seconde en 300, au moment précis où le service est déjà à genoux. C'est le **retry storm**. Trois garde-fous : un budget global (par exemple 10 % des requêtes), un backoff avec gigue, et un disjoncteur en amont (chapitre suivant) qui coupe avant que les réessais ne s'accumulent. Enfin, on ne réessaie **jamais** une opération non idempotente sans clé : un paiement réessayé deux fois est un paiement débité deux fois.
</div>

## Réessai et idempotence vont ensemble

Le réessai du chapitre 2 s'appuie sur l'idempotence du chapitre 1. Si l'emprunt n'était pas protégé par une clé, la deuxième tentative après une réponse perdue créerait un second emprunt. La règle se retient ainsi : **on peut réessayer ce qu'on peut répéter sans conséquence**. Pour le reste, on répare, on compense, ou on demande à l'utilisateur.

## Exercices

**★** Pourquoi `A-006` (adhérent inconnu) ne doit-il pas être réessayé ? Quel test le vérifie ?

**★★** Remplacer l'attente fixe par un backoff exponentiel avec gigue. Écrire le test qui vérifie que le délai total reste sous une borne.

**★★★** Ajouter un budget de réessai : au-delà de 10 % de requêtes réessayées sur une minute, les appels suivants échouent immédiatement. Décrire l'état à stocker et le comportement au redémarrage.

## Mini-projet

Écrire un petit serveur qui répond `503` pendant deux secondes, puis `200`, et comparer trois politiques : attente fixe 50 ms, attente fixe 500 ms, backoff 100/200/400 ms. Mesurer le nombre d'appels et la durée totale. Conclusion attendue : le backoff réduit la charge sans allonger démesurément le délai.

## À retenir

- Réessayer une erreur transitoire ; jamais une erreur métier définitive.
- `maxAttempts=3` signifie trois appels au total.
- Backoff exponentiel + gigue + budget : les trois ensemble.
- Le réessai n'est sûr que sur une opération idempotente.

# Disjoncteur : arrêter de frapper à une porte fermée {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- décrire les trois états d'un disjoncteur : fermé, ouvert, semi-ouvert ;
- régler une fenêtre glissante et un seuil de taux d'échec ;
- lire l'ouverture sur une série d'appels et expliquer le **fail-fast** ;
- distinguer le disjoncteur du réessai : l'un protège le service, l'autre protège la requête.
</div>

<div class="box clair" markdown="1">
En clair

Le réessai aide une requête à réussir. Le disjoncteur protège le **service appelé** et l'**appelant** : quand les échecs dépassent un seuil, il cesse d'envoyer des requêtes pendant un temps, au lieu de laisser chaque appel attendre son délai puis échouer. Il « ouvre le circuit ». Après une attente, il laisse passer quelques appels d'essai (semi-ouvert) ; si l'un réussit, il referme ; sinon, il rouvre. C'est un **coupe-circuit** électrique transposé au logiciel.
</div>

## Six appels, deux régimes

Le scénario appuie six fois sur `A-005`, qui échoue toujours. Le disjoncteur est réglé sur une fenêtre de quatre appels, un seuil de 50 % et une attente d'ouverture de 800 ms :

```bash
demo circuit
```

<p class="res">Résultat</p>

```text
== Disjoncteur : après quatre échecs, on ne frappe plus ==
appel 1 : IndisponibleException        etat=CLOSED
appel 2 : IndisponibleException        etat=CLOSED
appel 3 : IndisponibleException        etat=CLOSED
appel 4 : IndisponibleException        etat=OPEN
appel 5 : CallNotPermittedException    etat=OPEN
appel 6 : CallNotPermittedException    etat=OPEN
appels HTTP reçus par le stub : 12
```

Les quatre premiers appels échouent après trois tentatives chacun : `4 × 3 = 12` appels HTTP reçus par le stub. Le quatrième passage porte le taux d'échec à 100 % sur une fenêtre pleine, et le disjoncteur s'ouvre. Les appels 5 et 6 échouent **immédiatement** avec `CallNotPermittedException`, sans toucher le réseau. Le compteur reste à 12 : c'est tout le bénéfice du fail-fast.

## Le réglage

```java
public static CircuitBreaker disjoncteur() {
    return CircuitBreaker.of("adherents", CircuitBreakerConfig.custom()
            .slidingWindowSize(4)
            .minimumNumberOfCalls(4)
            .failureRateThreshold(50)
            .waitDurationInOpenState(Duration.ofMillis(800))
            .permittedNumberOfCallsInHalfOpenState(2)
            .build());
}
```

`slidingWindowSize(4)` est le nombre d'appels observés ; `minimumNumberOfCalls(4)` empêche d'ouvrir sur un échantillon trop petit (un seul échec sur un appel ne doit pas couper le service). `failureRateThreshold(50)` ouvre dès que la moitié de la fenêtre échoue. `waitDurationInOpenState(800 ms)` est la durée avant l'essai semi-ouvert ; `permittedNumberOfCallsInHalfOpenState(2)` limite les appels d'essai.

Les valeurs de l'atelier sont courtes pour être observables. En production, la fenêtre se compte en dizaines ou centaines d'appels, l'attente en secondes ou minutes, et le seuil dépend de la criticité : 50 % est courant pour une dépendance non critique, 80 % pour une dépendance dont on peut se passer.

<div class="box piege" markdown="1">
Un disjoncteur mal réglé est pire que pas de disjoncteur

Trop sensible, il s'ouvre sur un hoquet et transforme une panne locale en panne générale. Trop lent, il laisse passer toute la charge pendant une panne prolongée. Et surtout : un disjoncteur **ouvert** doit avoir une **sortie de secours** — une valeur par défaut, un cache, un message clair. Sinon il ne fait que remplacer une attente par une erreur immédiate, sans rendre de service. Enfin, un disjoncteur ne se partage pas naïvement entre plusieurs instances : chaque instance observe son propre trafic ; un état partagé demande un magasin externe.
</div>

## Réessai ou disjoncteur ?

Les deux se composent, mais dans un ordre précis. Dans `ServiceAdherents`, le réessai est **à l'intérieur** du disjoncteur : le disjoncteur compte des **décisions logiques** (après épuisement des tentatives), pas chaque tentative. Un appel qui réussit à la troisième tentative compte comme un succès ; un appel qui échoue trois fois compte comme un échec. Si l'ordre était inversé, chaque tentative pèserait dans la fenêtre et le disjoncteur s'ouvrirait trois fois plus vite.

## Le semi-ouvert, en pratique

Après les 800 ms d'ouverture, le disjoncteur laisse passer deux appels d'essai. Si l'un réussit, il se referme et la fenêtre repart à zéro ; si les deux échouent, il se rouvre pour une nouvelle période. Ce mécanisme évite deux erreurs symétriques : refermer trop vite sur un unique succès chanceux, et rester ouvert indéfiniment alors que la dépendance est revenue.

Le semi-ouvert est aussi une **période d'observation** : c'est le moment où l'on regarde les métriques de la dépendance, pas seulement le code de retour. Un service peut répondre `200` avec une latence de trois secondes ; le disjoncteur, réglé uniquement sur le taux d'échec, le considérera comme sain. Resilience4j permet d'ajouter un seuil de **appels lents** (`slowCallRateThreshold`, `slowCallDurationThreshold`) ; c'est le complément naturel du taux d'échec.

Enfin, l'état du disjoncteur est **local à l'instance**. Avec quatre instances, quatre disjoncteurs observent quatre échantillons différents ; l'un peut être ouvert quand les autres sont fermés. Ce n'est pas un bug : c'est une protection par instance. Si l'on veut un état global, il faut un magasin partagé (Redis, par exemple) et accepter le coût réseau et les problèmes de cohérence. Pour la plupart des services, l'état local suffit.

## Exercices

**★** Combien d'appels HTTP le stub aurait-il reçus sans disjoncteur, pour six appels logiques ? Expliquer l'écart avec 12.

**★★** Attendre 900 ms après l'ouverture, puis rappeler avec `A-004` (qui réussit au troisième essai). Décrire l'état du disjoncteur avant et après.

**★★★** Proposer un disjoncteur par **type** de dépendance (lecture de catalogue, notification, paiement) plutôt qu'un seul pour tous les appels. Quels seuils, et pourquoi ?

## Mini-projet

Brancher le disjoncteur sur un cache local : quand il est ouvert, `chercher(id)` renvoie la dernière valeur connue si elle existe, sinon une erreur explicite `ServiceIndisponible`. Mesurer le taux de réponses servies pendant une panne simulée de dix secondes.

## À retenir

- Fermé → ouvert sur seuil ; ouvert → semi-ouvert après attente ; succès → fermé.
- `minimumNumberOfCalls` évite d'ouvrir sur un échantillon minuscule.
- Le fail-fast économise le réseau et le temps de réponse.
- Réessai à l'intérieur, disjoncteur à l'extérieur ; et toujours une sortie de secours.

# Cloison et délai : isoler, borner, abandonner {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre la différence entre **isolation** (cloison) et **borne temporelle** (délai) ;
- régler un bulkhead à deux appels simultanés et observer les rejets immédiats ;
- composer les politiques dans le bon ordre ;
- reconnaître les limites d'un délai qui n'annule pas réellement l'appel.
</div>

<div class="box clair" markdown="1">
En clair

Une **cloison** (bulkhead) limite le nombre d'appels simultanés vers une dépendance. Si la limite est atteinte, les appels suivants sont refusés tout de suite, au lieu de s'empiler dans une file qui finira par saturer la mémoire. Un **délai** (timeout) borne le temps d'attente d'une réponse. Les deux répondent à la lenteur, mais pas de la même manière : la cloison protège les **ressources**, le délai protège le **temps de réponse**. Une dépendance lente peut épuiser un pool de fils sans jamais échouer ; seule la borne temporelle la révèle.
</div>

## Deux appels passent, quatre sont refusés

Six tâches appellent en même temps `A-003`, qui dort 800 ms. La cloison est réglée sur deux appels simultanés, sans attente :

```bash
demo bulkhead
```

<p class="res">Résultat</p>

```text
== Cloison : deux appels lents, le reste est refusé tout de suite ==
tâche : accepte
tâche : accepte
tâche : rejeté (cloison pleine)
tâche : rejeté (cloison pleine)
tâche : rejeté (cloison pleine)
tâche : rejeté (cloison pleine)
acceptés=2 rejetés=0
```

Deux tâches obtiennent un permis et attendent la réponse ; les quatre autres sont rejetées immédiatement (`BulkheadFullException`). Le tri des résultats rend la sortie déterministe. En production, ce rejet se traduit par une réponse `429` ou `503` rapide, et par une alerte : la cloison a fait son travail, mais la dépendance est sous-dimensionnée.

## Une réponse trop lente est abandonnée

Le même `A-003` est appelé avec un délai de 250 ms :

```bash
demo timeout
```

<p class="res">Résultat</p>

```text
== Délai : une réponse trop lente est abandonnée ==
A-003 : TimeoutException (le serveur dort 800 ms, limite 250 ms)
appels HTTP lancés : 1
```

`TimeoutException` au bout de 250 ms, alors que le serveur dort 800 ms. Le serveur, lui, continue de dormir : le délai libère l'appelant, il n'arrête pas forcément le travail distant. C'est une distinction capitale : un délai est une **décision locale d'abandon**, pas une annulation distribuée. Pour que le travail distant s'arrête, il faut un protocole d'annulation (annulation coopérative, identifiant de requête, compensation).

## Composer les politiques

Le code de `ServiceAdherents` empile les décorateurs dans un ordre choisi :

```java
public Adherents.Adherent chercher(String id) throws Exception {
    CheckedSupplier<Adherents.Adherent> appel = () -> client.chercher(id);
    Callable<Adherents.Adherent> avecDelai =
            delai.decorateFutureSupplier(() -> planificateur.submit(() -> executer(appel)));
    CheckedSupplier<Adherents.Adherent> protege = () -> avecDelai.call();
    protege = Retry.decorateCheckedSupplier(reessai, protege);
    protege = CircuitBreaker.decorateCheckedSupplier(disjoncteur, protege);
    protege = Bulkhead.decorateCheckedSupplier(cloison, protege);
    try {
        return protege.get();
    } catch (Exception e) {
        throw e;
    } catch (Throwable t) {
        throw new IllegalStateException(t);
    }
}
```

Lecture de l'extérieur vers l'intérieur : la **cloison** limite les appels logiques simultanés ; le **disjoncteur** décide si l'appel peut partir ; le **réessai** répète ; le **délai** borne chaque tentative. Cet ordre a des conséquences : un réessai ne consomme pas un nouveau permis de cloison (la cloison est à l'extérieur), et le disjoncteur voit le résultat final, pas chaque tentative. Il n'y a pas d'ordre universel : si l'on veut que chaque tentative pèse dans le disjoncteur, on inverse. Ce qui compte est de **choisir et de documenter**.

<div class="box piege" markdown="1">
Trois pièges de la lenteur

1. **File non bornée** : une cloison avec attente infinie devient une file d'attente qui grossit jusqu'à la panne mémoire. `maxWaitDuration(Duration.ZERO)` refuse au lieu d'empiler.
2. **Délai plus long que le client** : si le client abandonne à 1 s et que le serveur travaille 5 s, le travail est perdu et les ressources consommées. Aligner les délais de la chaîne.
3. **Délai sans annulation** : abandonner côté appelant ne libère pas la base, le fil ou la transaction côté serveur. Prévoir une limite côté serveur aussi.
</div>

## Quand les politiques se contredisent

Chaque politique a un coût, et les coûts s'additionnent. Une cloison de deux appels avec un réessai de trois tentatives peut retenir un permis pendant trois fois le délai, soit 750 ms avec la configuration de l'atelier. Si la dépendance est lente, la cloison reste pleine plus longtemps que prévu et les rejets augmentent. Ce n'est pas un défaut : c'est le prix de la protection. Il faut le **mesurer**, pas le supposer.

Un autre conflit classique oppose le délai et le réessai. Un délai de 250 ms avec trois tentatives autorise un appel à durer jusqu'à 750 ms, plus les attentes entre les essais. Si le client final abandonne à 1 s, la marge est mince. La règle pratique : `durée maximale ≈ délai × tentatives + attentes`, et cette durée doit rester sous le budget du client. Sinon, le client part avant que le service ait fini, et le travail est perdu.

Enfin, le cache et le disjoncteur doivent être pensés ensemble. Un cache qui sert une valeur périmée pendant l'ouverture du disjoncteur est une **dégradation gracieuse** ; un cache qui masque une panne de cohérence peut être pire que l'erreur. La question à poser n'est pas « peut-on servir du vieux ? » mais « quelle est la conséquence métier de servir du vieux, et pendant combien de temps ? ».

| Situation | Politique principale | Politique de secours |
|---|---|---|
| dépendance lente | délai + cloison | cache, réponse dégradée |
| dépendance en panne | disjoncteur | cache, valeur par défaut |
| erreur transitoire | réessai borné | alerte si le budget est dépassé |
| saturation | cloison | rejet rapide, `Retry-After` |

## Exercices

**★** Pourquoi une cloison de 2 avec une attente de 5 s n'est-elle pas équivalente à une cloison de 2 sans attente ? Décrire la file.

**★★** Modifier la démonstration pour que les quatre tâches rejetées reçoivent un message `service sature, reessayez dans 2 s`. Quel en-tête HTTP utiliser ?

**★★★** Concevoir une stratégie pour une dépendance dont 1 % des appels prennent 10 s : cloison, délai, disjoncteur, réessai. Justifier chaque réglage et l'ordre.

## Mini-projet

Ajouter un `TimeLimiter` de 1 s autour de la **saga** entière, pas seulement des appels HTTP. Que se passe-t-il si l'étape « créer l'emprunt » a réussi mais que la notification dépasse le délai ? La compensation doit-elle s'exécuter ? Écrire le test.

## À retenir

- Cloison : borne les appels simultanés ; rejet immédiat quand c'est plein.
- Délai : borne l'attente ; n'annule pas le travail distant.
- Ordre : cloison → disjoncteur → réessai → délai dans l'atelier.
- Une file non bornée est une panne différée.

# Outbox transactionnelle : écrire et publier sans trou {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- identifier le **double écrit** (base + bus) et ses deux issues : perte ou fantôme ;
- écrire l'emprunt et l'événement dans la **même transaction locale** ;
- publier l'outbox après coup, avec une sémantique **au moins une fois** ;
- lire le payload et vérifier que l'identifiant est le vrai, pas un pronostic.
</div>

<div class="box clair" markdown="1">
En clair

On veut deux choses à la fois : l'emprunt est enregistré **et** l'événement est publié. Écrire dans la base puis publier sur Kafka ne forme pas une transaction : si le programme tombe entre les deux, l'emprunt existe sans événement ; s'il publie avant de valider, l'événement existe sans emprunt. C'est le **double écrit**. L'outbox supprime le problème en écrivant l'événement dans une table de la **même base**, dans la **même transaction** que l'emprunt. Un éditeur séparé lit cette table et publie ensuite. La transaction locale garantit « les deux ou aucun » ; la publication devient une opération répétable, au moins une fois.
</div>

## L'emprunt et l'événement naissent ensemble

```bash
demo outbox
```

<p class="res">Résultat</p>

```text
== Outbox : l'emprunt et son événement naissent ensemble ==
emprunts créés : 1, 2
outbox avant publication : 2
publiés=2 restants=0
événement 6a34c9b8-d66d-467d-8fe8-b4edf39b5887 EMPRUNT_CREE {"empruntId":1,"isbn":"978-2-1234-5678-9","adherent":"A-001"}
événement 5a4fd554-135f-4566-bfb4-b84c82664190 EMPRUNT_CREE {"empruntId":2,"isbn":"978-2-0000-0000-1","adherent":"A-002"}
```

Deux emprunts, deux événements, zéro restant après publication. Les UUID sont les identifiants d'événement ; les payloads portent `empruntId: 1` et `empruntId: 2`, les identifiants réellement générés par H2. C'est un point de vigilance : si le payload était construit **avant** l'insertion, il contiendrait un identifiant provisoire ou faux. Le test `unEchecDuPayloadAnnuleLesDeuxEcritures` vérifie le corollaire : si la sérialisation du payload échoue, aucune des deux lignes n'est écrite.

## La transaction

La méthode ci-dessous désactive l'auto-commit, insère l'emprunt, récupère la clé générée, construit le payload avec **cet** identifiant, insère l'outbox, puis valide. Toute exception — SQL ou runtime — provoque un rollback :

```java
/** Emprunt et événement outbox dans la même transaction : les deux, ou aucun. */
public long creerEmpruntAvecEvenement(String isbn, String adherent, String type,
                                      java.util.function.LongFunction<String> payload,
                                      String evenementId) throws SQLException {
    boolean auto = connexion.getAutoCommit();
    connexion.setAutoCommit(false);
    try {
        long empruntId;
        try (PreparedStatement p = connexion.prepareStatement(
                "INSERT INTO emprunt (isbn, adherent, cle_idempotence) VALUES (?, ?, ?)",
                Statement.RETURN_GENERATED_KEYS)) {
            p.setString(1, isbn);
            p.setString(2, adherent);
            p.setString(3, "outbox-" + evenementId);
            p.executeUpdate();
            try (ResultSet r = p.getGeneratedKeys()) {
                r.next();
                empruntId = r.getLong(1);
            }
        }
        try (PreparedStatement p = connexion.prepareStatement(
                "INSERT INTO outbox (evenement_id, type, payload) VALUES (?, ?, ?)")) {
            p.setString(1, evenementId);
            p.setString(2, type);
            p.setString(3, payload.apply(empruntId));
            p.executeUpdate();
        }
        connexion.commit();
        return empruntId;
    } catch (SQLException | RuntimeException e) {
        connexion.rollback();
        throw e;
    } finally {
        connexion.setAutoCommit(auto);
    }
}

public void annulerEmprunt(long id) throws SQLException {
    try (PreparedStatement p = connexion.prepareStatement(
            "UPDATE emprunt SET statut = 'ANNULE' WHERE id = ?")) {
        p.setLong(1, id);
        p.executeUpdate();
    }
}

public String statutEmprunt(long id) throws SQLException {
    try (PreparedStatement p = connexion.prepareStatement("SELECT statut FROM emprunt WHERE id = ?")) {
        p.setLong(1, id);
        try (ResultSet r = p.executeQuery()) {
            r.next();
            return r.getString(1);
        }
    }
}
```

Le `finally` rétablit l'auto-commit, mais il ne valide pas : le `commit` explicite est la seule sortie heureuse. C'est une règle simple à vérifier en revue : **aucun `commit` dans un `finally`**.

## L'éditeur et la garantie « au moins une fois »

```java
package fr.exemple.resilience;

import java.sql.SQLException;
import java.util.List;

/**
 * Publie les lignes de l'outbox dans l'ordre, puis les marque publiées. Entre les deux, un
 * arrêt brutal provoque un doublon, jamais une perte : le consommateur doit être idempotent.
 */
public final class EditeurOutbox {

    public record Bilan(int publies, int restants) {}

    private final BaseDonnees base;
    private final BusEvenements bus;

    public EditeurOutbox(BaseDonnees base, BusEvenements bus) {
        this.base = base;
        this.bus = bus;
    }

    public Bilan publierLot(int maximum) throws Exception {
        List<BaseDonnees.EvenementOutbox> lot = base.outboxNonPublies(maximum);
        for (BaseDonnees.EvenementOutbox ligne : lot) {
            bus.publier(new BusEvenements.Evenement(ligne.evenementId(), ligne.type(), ligne.payload()));
            base.marquerPublie(ligne.id());
        }
        return new Bilan(lot.size(), restants());
    }

    public int restants() throws SQLException {
        return base.outboxNonPublies(Integer.MAX_VALUE).size();
    }
}
```

L'éditeur lit un lot trié par identifiant, publie chaque événement, puis marque la ligne publiée. S'il tombe entre la publication et le marquage, l'événement sera republié au redémarrage : c'est un **doublon**, pas une perte. La sémantique est « au moins une fois » (`at-least-once`). Le chapitre suivant montre comment le consommateur absorbe ce doublon.

Pourquoi ne pas marquer avant de publier ? Parce qu'un crash après le marquage perdrait l'événement. L'ordre publication → marquage est le seul qui préfère le doublon à la perte. C'est un choix explicite : dans un système distribué, on choisit souvent **au moins une fois** plutôt qu'**au plus une fois**, puis on rend le consommateur idempotent.

<div class="box piege" markdown="1">
L'outbox n'est pas une baguette magique

La table grossit : il faut une purge des lignes publiées (par exemple après sept jours), sinon elle devient un journal éternel. Le débit de l'éditeur doit suivre celui des écritures ; sinon l'outbox devient une file de retard. Enfin, l'ordre global n'est pas garanti si plusieurs éditeurs publient en parallèle : la clé Kafka (identifiant d'événement) garantit l'ordre par clé, pas l'ordre entre clés. Si l'ordre métier compte, il faut une clé de partition métier (par exemple `isbn`) et l'assumer.
</div>

## Exercices

**★** Décrire les deux issues du double écrit : perte d'événement et événement fantôme. Donner un exemple métier de chaque.

**★★** Ajouter une purge des lignes `publie = TRUE` de plus de sept jours et un test qui vérifie qu'une ligne non publiée n'est jamais purgée.

**★★★** Deux éditeurs tournent en parallèle. Comment éviter qu'ils publient la même ligne deux fois ? Quel compromis acceptez-vous ?

## Mini-projet

Remplacer `BusEnMemoire` par un éditeur qui échoue volontairement après la publication mais avant le marquage, puis relancer. Vérifier que le même événement est publié deux fois et que le consommateur idempotent n'agit qu'une fois. C'est la démonstration complète de la chaîne.

## À retenir

- Double écrit = perte ou fantôme ; outbox = transaction locale unique.
- Le payload se construit après l'insertion, avec l'identifiant réel.
- Publication puis marquage : au moins une fois, jamais zéro.
- Purger l'outbox, sinon elle devient un journal sans fin.

# Consommateur idempotent : le doublon est normal {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- accepter le doublon comme conséquence normale de l'« au moins une fois » ;
- mémoriser les identifiants consommés dans une table dédiée ;
- acquitter un doublon sans le retraiter ;
- distinguer l'idempotence du **transport** et celle des **effets métier**.
</div>

<div class="box clair" markdown="1">
En clair

Un bus « au moins une fois » peut livrer deux fois le même message : après un redémarrage, après une reprise de offset, après une publication répétée par l'outbox. Le consommateur ne peut pas empêcher la livraison ; il peut empêcher le **retraitement**. La table de consommation est son carnet : avant d'agir, il note l'identifiant ; s'il le connaît déjà, il acquitte et passe. C'est l'idempotence côté consommateur, le pendant de la clé côté producteur.
</div>

## Le même événement, deux passages

```bash
demo consommateur
```

<p class="res">Résultat</p>

```text
== Consommateur idempotent : le même événement deux fois, un seul traitement ==
passage 1 : traités=2 ignorés=0
passage 2 : traités=0 ignorés=2
lignes consommation : 2
```

Premier passage : deux événements traités. Second passage : deux ignorés. La table `consommation` contient deux lignes, pas quatre. Le résultat du traitement est donc le même quel que soit le nombre de livraisons.

## La mémoire du consommateur

La table est volontairement minuscule : l'identifiant de l'événement en clé primaire, la date de traitement. La clé primaire fait le travail : même si deux consommateurs traitent le même message en parallèle, un seul `INSERT` passe ; l'autre reçoit une violation d'unicité et peut acquitter.

```java
/** Vrai si l'événement a été traité, faux s'il était déjà connu. */
public boolean traiter(BusEvenements.Evenement evenement) throws SQLException {
    if (base.dejaConsomme(evenement.evenementId())) {
        return false;
    }
    base.marquerConsomme(evenement.evenementId());
    return true;
}
```

Le code de l'atelier est séquentiel : `dejaConsomme` puis `marquerConsomme`. En production, la fenêtre entre les deux peut être franchie par un autre consommateur. La clé primaire reste la garantie ; il faut attraper l'erreur d'unicité comme dans le service d'emprunt, ou faire un `INSERT ... ON CONFLICT DO NOTHING` selon la base.

<div class="box piege" markdown="1">
Idempotence du transport, idempotence du métier

Marquer l'identifiant ne suffit pas si l'effet métier n'est pas atomique avec ce marquage. Exemple : le consommateur envoie un e-mail puis marque l'événement ; s'il tombe entre les deux, l'e-mail sera renvoyé. La solution est de rendre l'effet idempotent (identifiant d'envoi stable, fournisseur qui déduplique) ou de traiter l'effet et le marquage dans une **même transaction locale** quand c'est possible. Un `UPDATE` de solde et un `INSERT` de consommation dans la même base peuvent partager une transaction ; un appel SMTP, non.
</div>

Deuxième piège : la **rétention**. Si la table est purgée trop tôt, un vieux message rejoué sera retraité. La durée de conservation doit couvrir la fenêtre de rejeu du bus (souvent la rétention du topic Kafka). Troisième piège : changer l'identifiant d'événement à chaque publication — il doit être stable, sinon la déduplication ne voit jamais de doublon.

## Exercices

**★** Pourquoi le consommateur ne peut-il pas simplement ignorer les doublons en se fiant au offset Kafka ?

**★★** Écrire la version concurrente de `traiter` avec `INSERT ... ON CONFLICT DO NOTHING` (H2 accepte `MERGE`), et un test à deux fils.

**★★★** Le consommateur doit envoyer un e-mail et mettre à jour un statut. Proposer une architecture où le doublon ne produit ni double e-mail ni statut incohérent.

## Mini-projet

Ajouter une table `notification` et faire du traitement « marquer la consommation + insérer la notification » une seule transaction. Rejouer le lot deux fois et vérifier qu'il n'y a qu'une notification par événement.

## À retenir

- Le doublon est une propriété du transport, pas un bug.
- Une table d'identifiants consommés = mémoire du consommateur.
- La clé primaire protège même en concurrence.
- L'effet métier doit être idempotent ou transactionnel avec le marquage.

# Kafka de bout en bout : clé, groupe, rejeu {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- démarrer un courtier Kafka local et créer un topic ;
- publier les événements de l'outbox avec une **clé** et un **en-tête** de type ;
- lire le même flux avec deux **groupes** différents et observer le rejeu ;
- expliquer le lien entre clé, partition et ordre.
</div>

<div class="box clair" markdown="1">
En clair

Kafka est un **journal distribué** : les messages sont ajoutés à la fin d'un topic, et les consommateurs avancent leur curseur (offset). Un topic est découpé en **partitions** ; une clé de message choisit la partition, et donc l'ordre : deux messages de même clé vont dans la même partition et sont lus dans l'ordre. Un **groupe de consommateurs** partage les partitions ; deux groupes différents lisent chacun l'intégralité du flux. C'est ce qui permet à l'outbox de publier une fois et à plusieurs abonnés de traiter indépendamment.
</div>

## Démarrer le courtier et créer le topic

```bash
demarrer_kafka
echo
echo "creation du topic emprunts :"
kafka topics --create --topic emprunts --partitions 1 --replication-factor 1
echo
echo "topics presents :"
kafka topics --list
```

<p class="res">Résultat</p>

```text
kafka : pret sur localhost:9092

creation du topic emprunts :
Created topic emprunts.

topics presents :
emprunts
```

Le `compose.yaml` lance un unique courtier en mode KRaft, sans ZooKeeper. Le topic `emprunts` a une partition et un facteur de réplication de 1 : c'est un atelier, pas une production. En production, trois réplications et plusieurs partitions sont le minimum pour survivre à la perte d'un courtier.

## Publier l'outbox, lire avec deux groupes

```bash
demo kafka
```

<p class="res">Résultat</p>

```text
== Kafka : publication puis deux lectures du même flux ==
publication : publiés=2 restants=0
groupe 1 : traités=2 ignorés=0
groupe 2 : traités=0 ignorés=2
lignes consommation : 2
```

Le premier groupe (`notifications-1-…`) traite les deux événements. Le second (`notifications-2-…`) relit **les mêmes** messages depuis le début, car son offset est indépendant. Il les ignore tous les deux : la table de consommation du chapitre 6 est commune aux deux groupes, ce qui montre la déduplication au niveau métier. En vrai, deux groupes représentent souvent deux services différents (notifications, statistiques) ; chacun aurait sa propre table de consommation.

## Relire le topic avec l'outil Kafka

```bash
echo "messages du topic emprunts, relus depuis le debut par un nouveau groupe :"
kafka console-consumer --topic emprunts --from-beginning --max-messages 2 \
    --group lecture-$RANDOM
```

<p class="res">Résultat</p>

```text
messages du topic emprunts, relus depuis le debut par un nouveau groupe :
{"empruntId":1,"isbn":"978-2-1234-5678-9","adherent":"A-001"}
{"empruntId":2,"isbn":"978-2-0000-0000-1","adherent":"A-002"}
Processed a total of 2 messages
```

Les deux payloads sont là, dans l'ordre de publication. La clé n'est pas affichée par défaut par `kafka-console-consumer` ; on peut l'ajouter avec `--property print.key=true`. L'en-tête `type` n'est pas affiché non plus : c'est un complément du payload, pas une donnée métier.

## Le code du bus Kafka

```java
public BusKafka(String bootstrap, String topic, String groupe) {
    this.topic = topic;
    Properties commun = new Properties();
    commun.put("bootstrap.servers", bootstrap);
    commun.put("key.serializer", StringSerializer.class.getName());
    commun.put("value.serializer", StringSerializer.class.getName());
    commun.put("max.block.ms", "5000");
    commun.put("request.timeout.ms", "3000");
    commun.put("delivery.timeout.ms", "5000");
    this.producteur = new KafkaProducer<>(commun);

    Properties lecture = new Properties();
    lecture.put("bootstrap.servers", bootstrap);
    lecture.put("group.id", groupe);
    lecture.put("key.deserializer", StringDeserializer.class.getName());
    lecture.put("value.deserializer", StringDeserializer.class.getName());
    lecture.put("auto.offset.reset", "earliest");
    lecture.put("default.api.timeout.ms", "5000");
    lecture.put("request.timeout.ms", "4000");
    this.consommateur = new KafkaConsumer<>(lecture);
}

@Override
public void publier(Evenement evenement) throws Exception {
    ProducerRecord<String, String> message = new ProducerRecord<>(
            topic, evenement.evenementId(), evenement.payload());
    message.headers().add("type", evenement.type().getBytes(StandardCharsets.UTF_8));
    producteur.send(message).get();
}

@Override
public List<Evenement> recevoir(int maximum, Duration attente) {
    consommateur.subscribe(List.of(topic));
    int essais = Math.max(1, (int) (attente.toMillis() / 200));
    List<Evenement> lot = new ArrayList<>();
    for (int i = 0; i < essais && lot.size() < maximum; i++) {
        ConsumerRecords<String, String> messages = consommateur.poll(Duration.ofMillis(200));
        for (ConsumerRecord<String, String> m : messages) {
            lot.add(new Evenement(m.key(), type(m), m.value()));
            if (lot.size() == maximum) {
                break;
            }
        }
    }
    return lot;
}
```

Le producteur envoie `evenementId` comme clé et `type` comme en-tête. Le consommateur s'abonne au topic, lit par lots de 200 ms et convertit chaque enregistrement en `Evenement`. Les délais sont volontairement courts (`max.block.ms`, `request.timeout.ms`, `delivery.timeout.ms`) pour que l'atelier échoue vite quand le courtier est absent, au lieu d'attendre une minute.

<div class="box piege" markdown="1">
Quatre réglages qui font mal

1. **Clé nulle** : sans clé, les messages sont répartis en tourniquet entre partitions ; deux événements du même emprunt peuvent être lus dans le désordre. Utilisez une clé métier stable.
2. **Groupe réutilisé** : un nouveau consommateur qui reprend le groupe d'un ancien repart de son offset, pas du début. Pour rejouer, changez de groupe ou réinitialisez l'offset.
3. **Auto-création de topic** : pratique en atelier, dangereuse en production (mauvais nombre de partitions, rétention par défaut). Créez le topic explicitement.
4. **Commit automatique** : Kafka peut valider l'offset avant que le traitement soit fini. Préférez un commit manuel après le traitement, ou acceptez le doublon et dédupliquez.
</div>

## Exercices

**★** Pourquoi deux messages de même clé sont-ils ordonnés, et deux messages de clés différentes ne le sont-ils pas ?

**★★** Ajouter `--property print.key=true --property print.headers=true` à la lecture et vérifier que la clé est bien l'UUID et l'en-tête `EMPRUNT_CREE`.

**★★★** Le topic a trois partitions et l'ordre par `isbn` est requis. Quelle clé choisir ? Que se passe-t-il si un ISBN devient très populaire (partition chaude) ?

## Mini-projet

Ajouter un troisième groupe qui compte les emprunts par ISBN dans une table d'agrégats, en réutilisant le consommateur idempotent. Vérifier qu'un rejeu du topic ne double pas les compteurs.

## À retenir

- Kafka est un journal : on ajoute à la fin, on lit par offset.
- Clé → partition → ordre ; pas de clé, pas d'ordre.
- Groupes indépendants pour des abonnés indépendants.
- Commit après traitement, ou déduplication côté consommateur.

# Sagas : compenser ce qui a été fait {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre pourquoi une transaction ACID ne traverse pas plusieurs services ;
- distinguer **orchestration** et **chorégraphie** ;
- dérouler une saga réserver → emprunter → notifier, avec compensation en cas d'échec ;
- vérifier les statuts finaux : `CONFIRMEE`, `ANNULE`, `ANNULEE`.
</div>

<div class="box clair" markdown="1">
En clair

Une saga est une **transaction distribuée sans transaction** : une suite d'étapes locales, chacune avec une **compensation** qui défait son effet si une étape ultérieure échoue. On ne peut pas « rollback » un service distant ; on peut lui demander d'annuler ce qu'il a fait (libérer une réservation, annuler un emprunt, rembourser). La compensation n'est pas un retour en arrière magique : c'est une **nouvelle action métier**, qui doit être idempotente et peut elle-même échouer. Une saga est donc un petit automate d'états, pas un `try/catch` géant.
</div>

## Succès et échec, côte à côte

La saga réserve un livre, vérifie l'adhérent, crée l'emprunt, puis notifie un contact. Le premier déroulement réussit ; le second échoue à la notification (`A-005` répond `503`) après avoir créé l'emprunt :

```bash
demo saga
```

<p class="res">Résultat</p>

```text
== Saga : succès confirmé, échec compensé ==
succès | réservation 1 : RESERVEE
succès | adhérent A-001 : Alice Martin
succès | emprunt 1 : ACTIF
succès | notification A-001 : envoyée
succès | réservation 1 : CONFIRMEE
résultat : confirmée
échec  | réservation 2 : RESERVEE
échec  | adhérent A-001 : Alice Martin
échec  | emprunt 2 : ACTIF
échec  | échec : HTTP 503 pour A-005
échec  | compensation emprunt 2 : ANNULE
échec  | compensation réservation 2 : ANNULEE
résultat : échouée
réservation 1 : CONFIRMEE
emprunt 1 : ACTIF
réservation 2 : ANNULEE
emprunt 2 : ANNULE
```

Le journal raconte exactement l'ordre : réservation, adhérent, emprunt, notification. En cas d'échec, deux compensations s'exécutent, dans l'ordre inverse des étapes réussies : l'emprunt est annulé, puis la réservation est annulée. Les statuts finaux le confirment : `CONFIRMEE`/`ACTIF` d'un côté, `ANNULEE`/`ANNULE` de l'autre.

## L'orchestrateur

```java
package fr.exemple.resilience;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Une saga orchestrée : réserver, créer l'emprunt, prévenir. Chaque étape réussie a une
 * compensation ; si la prévention échoue, l'emprunt est annulé puis la réservation libérée.
 */
public final class OrchestrateurSaga {

    public record Resultat(boolean reussie, long reservationId, Long empruntId,
                           List<String> journal, String motif) {}

    private final BaseDonnees base;
    private final ServiceEmprunts emprunts;
    private final Adherents adherents;

    public OrchestrateurSaga(BaseDonnees base, ServiceEmprunts emprunts, Adherents adherents) {
        this.base = base;
        this.emprunts = emprunts;
        this.adherents = adherents;
    }

    public Resultat derouler(String isbn, String adherent, String contact) throws SQLException {
        BaseDonnees.Reservation reservation = base.reserver(isbn);
        List<String> journal = new ArrayList<>();
        journal.add("réservation " + reservation.id() + " : RESERVEE");
        Long empruntId = null;
        try {
            Adherents.Adherent a = adherents.chercher(adherent);
            journal.add("adhérent " + a.id() + " : " + a.nom());
            empruntId = emprunts.emprunterPourSaga(isbn, adherent);
            journal.add("emprunt " + empruntId + " : ACTIF");
            Adherents.Adherent c = adherents.chercher(contact);
            journal.add("notification " + c.id() + " : envoyée");
            base.changerStatutReservation(reservation.id(), "CONFIRMEE");
            journal.add("réservation " + reservation.id() + " : CONFIRMEE");
            return new Resultat(true, reservation.id(), empruntId, journal, null);
        } catch (Exception e) {
            journal.add("échec : " + e.getMessage());
            if (empruntId != null) {
                base.annulerEmprunt(empruntId);
                journal.add("compensation emprunt " + empruntId + " : ANNULE");
            }
            base.changerStatutReservation(reservation.id(), "ANNULEE");
            journal.add("compensation réservation " + reservation.id() + " : ANNULEE");
            return new Resultat(false, reservation.id(), empruntId, journal, e.getMessage());
        }
    }
}
```

L'orchestrateur connaît les étapes et les compensations. C'est la version **orchestrée** : un composant central décide. La version **chorégraphiée** remplacerait les appels directs par des événements (réservation créée, emprunt créé, notification échouée) et chaque service réagirait. L'orchestration est plus facile à lire et à tester ; la chorégraphie découple davantage mais rend le flux global plus difficile à suivre. Pour une saga de quatre étapes, l'orchestration est le choix raisonnable.

<div class="box piege" markdown="1">
Ce que la compensation ne répare pas

La compensation défait l'**état**, pas le **temps** ni les **effets irréversibles**. Un e-mail envoyé ne peut pas être « non envoyé » ; un paiement peut être remboursé, mais les frais restent. Une compensation peut échouer : il faut alors une trace, une alerte et une reprise manuelle ou automatique. Enfin, entre l'étape réussie et sa compensation, l'état intermédiaire est visible : une réservation `RESERVEE` existe quelques millisecondes. C'est le **verrou sémantique** de la saga ; les autres acteurs doivent savoir l'interpréter.
</div>

Les compensations doivent être **idempotentes** : si l'orchestrateur tombe après avoir annulé l'emprunt mais avant d'avoir annulé la réservation, il rejouera la compensation de l'emprunt au redémarrage. `UPDATE ... SET statut='ANNULE' WHERE id=?` est idempotent ; une décrémentation de stock ne l'est pas. La règle : compenser par une **transition d'état**, pas par une soustraction.

## Exercices

**★** Pourquoi ne peut-on pas utiliser une transaction ACID entre la base des emprunts et le service de notification ?

**★★** Ajouter une étape « envoyer un e-mail » avec compensation « marquer l'e-mail comme annulé » (pas de suppression). Que devient le journal ?

**★★★** L'orchestrateur tombe après la réservation et avant l'emprunt. Comment reprendre la saga au redémarrage ? Décrire la table d'état et la machine à états.

## Mini-projet

Remplacer les appels directs de l'orchestrateur par des appels au bus (chorégraphie) : `ReservationCreee`, `EmpruntCree`, `NotificationEchouee`. Un service de compensation écoute et annule. Comparer le nombre de classes et la lisibilité avec la version orchestrée.

## À retenir

- Pas de transaction ACID distribuée : des étapes locales + des compensations.
- Orchestration : lisible ; chorégraphie : découplée, plus difficile à suivre.
- Compenser par transition d'état idempotente.
- Une compensation peut échouer : trace, alerte, reprise.

# Tester la résilience : scénarios, horloge, stabilité {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- choisir le bon niveau de test : unité, intégration HTTP, bout en bout Kafka ;
- rendre un scénario de panne **déterministe** malgré les latences réelles ;
- distinguer un test de mécanique d'un test de réglage ;
- éviter les tests fragiles qui échouent une fois sur vingt.
</div>

<div class="box clair" markdown="1">
En clair

Tester la résilience, c'est tester des **décisions dans la panne**. Le test ne vérifie pas seulement qu'un appel réussit : il vérifie que le réessai s'arrête après trois tentatives, que le disjoncteur s'ouvre au quatrième échec, que la cloison refuse le troisième appel simultané, que la compensation annule la réservation. Ces décisions dépendent du temps et de l'ordre ; un test mal écrit les observe par hasard et devient instable. Le sujet du chapitre est donc autant la **mécanique des tests** que les politiques elles-mêmes.
</div>

## Trois niveaux, trois coûts

L'atelier emploie trois niveaux, du plus rapide au plus lourd :

| Niveau | Ce qu'on teste | Coût | Exemple |
|---|---|---|---|
| unité | une règle, sans réseau | quelques millisecondes | `BaseDonneesTest`, `OrchestrateurSagaTest` |
| intégration HTTP | un vrai serveur, un vrai client | dizaines de millisecondes | `ClientAdherentsHttpTest`, `ServiceAdherentsTest` |
| bout en bout | Kafka, Docker, plusieurs groupes | secondes à minutes | chapitre Kafka de la campagne |

Les 28 tests automatiques s'arrêtent au deuxième niveau. La chaîne Kafka n'est **pas** dans la suite Maven : elle exige Docker, un courtier démarré et un topic créé. Elle est vérifiée par la campagne, chapitre par chapitre, avec des sorties réelles. Ce n'est pas un oubli : un test qui dépend d'un démon Docker n'est pas exécutable partout, et un test qui simule Kafka ne prouve pas la configuration du vrai courtier.

Pour rejouer un seul scénario pendant une mise au point, Maven accepte un filtre de classe et de méthode :

```bash
./mvnw -q -Dtest=ServiceAdherentsTest#leDisjoncteurSOuvreApresQuatreEchecs test
```

Le test isole la politique concernée, sans relancer les 28. C'est la commande à utiliser quand on modifie un seuil : elle rend le boucle de réglage courte, puis la suite complète confirme que rien d'autre n'a bougé.

## La carte des 28 tests

| Classe | Nombre | Décisions vérifiées |
|---|---:|---|
| `BaseDonneesTest` | 5 | transaction, rollback, outbox, consommation, statut |
| `ServiceEmpruntsTest` | 4 | clé idempotente, deux clés, événement, saga |
| `ClientAdherentsHttpTest` | 4 | six scénarios du stub, délai HTTP |
| `ServiceAdherentsTest` | 6 | réessai, disjoncteur, cloison, délai, erreur métier |
| `OutboxTest` | 5 | lot borné, marquage, doublon, attente |
| `OrchestrateurSagaTest` | 4 | succès, échec précoce, échec tardif, compensation |

Cette répartition n'est pas un hasard. Les tests de base vérifient les **invariants** ; les tests HTTP vérifient l'**intégration** ; les tests de politique vérifient les **seuils** ; les tests de saga vérifient l'**ordre des compensations**. Un seul test qui mélange tout serait plus court à écrire et plus difficile à diagnostiquer.

## Rendre le temps déterministe

Le scénario `A-003` dort 800 ms. Un test qui attend « environ 800 ms » est fragile : sur une machine chargée, il peut prendre 900 ms ou 1,2 s. L'atelier n'asserte donc pas la durée exacte ; il asserte le **résultat** : une `TimeoutException` avec un délai de 250 ms, et un seul appel HTTP. La latence réelle sert à provoquer la décision, pas à la mesurer.

Quand une politique dépend du temps (le semi-ouvert après 800 ms), deux options existent : attendre réellement, ou injecter une horloge. L'atelier n'ajoute pas de bibliothèque de temps virtuel ; il préfère des durées courtes et des tests qui ne dépendent pas d'une marge serrée. En production, une bibliothèque comme Awaitility permet d'attendre un état sans fixer une durée en dur : `await().atMost(2, SECONDS).until(() -> etat == OPEN)`.

<div class="box piege" markdown="1">
Les quatre causes de test instable

1. **Port fixe** : deux tests ou deux exécutions parallèles se disputent 8095. Les tests utilisent `demarrer(0)`, le système choisit un port libre.
2. **Attente fixe** : `Thread.sleep(1000)` avant de vérifier un état. Sur une machine lente, l'état n'est pas encore là ; sur une machine rapide, on perd une seconde. Attendre une **condition**, pas une durée.
3. **Ordre des tests** : un test qui laisse un courtier, un fil ou une base ouverte contamine le suivant. Chaque test ouvre et ferme ses ressources (`try-with-resources`).
4. **Assertion sur une durée** : `assertEquals(800, duree)` échoue au moindre hoquet du système. Asserter le comportement, pas l'horloge.
</div>

## Les tests de mécanique et les tests de réglage

Un test de **mécanique** vérifie qu'une politique fait ce qu'elle annonce : trois tentatives, un `CallNotPermittedException`, deux appels acceptés. Il ne dépend pas des valeurs exactes, tant que la structure reste la même. Un test de **réglage** vérifie des nombres qui dépendent de la configuration : 12 appels HTTP avant ouverture, seuil à 50 %. Si vous changez le seuil, le test de réglage casse, et c'est normal : il documente la configuration.

Les deux sont utiles, mais ils ne se mélangent pas. Le test `leDisjoncteurSOuvreApresQuatreEchecs` est un test de réglage : il affirme 4 échecs et 12 appels. Le test `uneExceptionMetierNEstPasReessayee` est un test de mécanique : il affirme que le `404` n'est pas réessayé, quel que soit le nombre de tentatives configuré. En revue, demandez toujours : « ce test casse-t-il si je change un seuil ? » Si oui, il doit être nommé comme tel et son message d'échec doit expliquer le réglage attendu.

## Injecter la panne sans réseau

Pour la saga, l'atelier remplace le client HTTP par un `Adherents` simulé : une lambda qui réussit pour `A-001` et lève une exception pour `PANNE`. C'est l'injection de panne la plus simple : **aucun réseau, aucun port, aucun Docker**. Elle permet de tester l'échec précoce (adhérent inconnu) et l'échec tardif (notification), deux chemins qui n'ont pas les mêmes compensations.

Pour les politiques HTTP, le stub réel joue le même rôle avec plus de réalisme : codes `500`/`503`, lenteur, `404`. On pourrait aller plus loin avec un proxy de panne (Toxiproxy) qui coupe la connexion, ajoute de la latence ou corrompt des paquets. L'atelier ne l'utilise pas : les six scénarios du stub couvrent les décisions du livre, et un proxy ajouterait une dépendance sans changer les politiques testées.

## Exercices

**★** Pourquoi `ClientAdherentsHttpTest` utilise-t-il `demarrer(0)` plutôt que le port 8095 ?

**★★** Écrire un test qui attend l'état `HALF_OPEN` après l'ouverture, sans `Thread.sleep`, à l'aide d'une boucle bornée. Combien de temps au maximum ?

**★★★** Le test de la cloison suppose que les six tâches démarrent ensemble. Décrire une exécution où une seule tâche est acceptée, et pourquoi le test deviendrait instable.

## Mini-projet

Écrire un `Adherents` simulé qui compte ses appels et échoue les deux premiers, puis réussit. Brancher `ServiceAdherents` dessus avec un réessai de trois tentatives et vérifier : trois appels, un succès, aucune exception. Variante : vérifier qu'avec un disjoncteur déjà ouvert, **aucun** appel n'atteint le simulé.

## À retenir

- Tester la décision, pas la durée.
- Port éphémère, ressources fermées, attente de condition.
- Un test de réglage casse quand le seuil change ; c'est voulu.
- L'injection de panne la plus utile est souvent un faux client, pas un vrai proxy.

# Campagne, incident et bilan {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- rejouer toute la campagne et lire ses résultats comme un tableau de bord ;
- relier chaque sortie à la politique qu'elle vérifie ;
- construire un scénario d'incident qui combine lenteur, panne et saturation ;
- vérifier que les tests restent verts après modification des seuils.
</div>

<div class="box clair" markdown="1">
En clair

Une campagne est une **preuve reproductible** : les mêmes commandes, les mêmes scénarios, les mêmes sorties. Elle ne remplace pas un test de charge, mais elle garantit que le livre et le code ne divergent pas. Le script `executer.py` repart de zéro, exécute chaque chapitre, enregistre les sorties, puis repart de zéro. Tout ce que vous avez lu dans les chapitres précédents vient de ces fichiers.
</div>

<div class="campagne" markdown="1">
## La campagne complète

La commande finale rejoue les démonstrations locales : idempotence, réessai, disjoncteur, cloison, délai, outbox, consommateur et saga. Le chapitre Kafka est volontairement exclu de cette commande, car il exige Docker ; il se rejoue avec `python executer.py ch08`.

```bash
demo campagne
echo
echo "fin de la campagne locale"
```

<p class="res">Résultat</p>

```text
== Idempotence : la clé absorbe le rejeu ==
appel 1 cle-001 : nouveau=true emprunt=1
appel 2 cle-001 : nouveau=false emprunt=1
appel 3 cle-002 : nouveau=true emprunt=2
lignes emprunt : 2

== Réessai : deux pannes puis succès ==
A-004 : Claire Dubois (A-004), appels HTTP=3
A-002 : IndisponibleException, appels HTTP=3

== Disjoncteur : après quatre échecs, on ne frappe plus ==
appel 1 : IndisponibleException        etat=CLOSED
appel 2 : IndisponibleException        etat=CLOSED
appel 3 : IndisponibleException        etat=CLOSED
appel 4 : IndisponibleException        etat=OPEN
appel 5 : CallNotPermittedException    etat=OPEN
appel 6 : CallNotPermittedException    etat=OPEN
appels HTTP reçus par le stub : 12

== Cloison : deux appels lents, le reste est refusé tout de suite ==
tâche : accepte
tâche : accepte
tâche : rejeté (cloison pleine)
tâche : rejeté (cloison pleine)
tâche : rejeté (cloison pleine)
tâche : rejeté (cloison pleine)
acceptés=2 rejetés=0

== Délai : une réponse trop lente est abandonnée ==
A-003 : TimeoutException (le serveur dort 800 ms, limite 250 ms)
appels HTTP lancés : 1

== Outbox : l'emprunt et son événement naissent ensemble ==
emprunts créés : 1, 2
outbox avant publication : 2
publiés=2 restants=0
événement 8877cfa5-5dbf-42be-b1cc-2d303bbbe240 EMPRUNT_CREE {"empruntId":1,"isbn":"978-2-1234-5678-9","adherent":"A-001"}
événement effeb3be-b4c1-4427-a2ae-7cf68c786187 EMPRUNT_CREE {"empruntId":2,"isbn":"978-2-0000-0000-1","adherent":"A-002"}

== Consommateur idempotent : le même événement deux fois, un seul traitement ==
passage 1 : traités=2 ignorés=0
passage 2 : traités=0 ignorés=2
lignes consommation : 2

== Saga : succès confirmé, échec compensé ==
succès | réservation 1 : RESERVEE
succès | adhérent A-001 : Alice Martin
succès | emprunt 1 : ACTIF
succès | notification A-001 : envoyée
succès | réservation 1 : CONFIRMEE
résultat : confirmée
échec  | réservation 2 : RESERVEE
échec  | adhérent A-001 : Alice Martin
échec  | emprunt 2 : ACTIF
échec  | échec : HTTP 503 pour A-005
échec  | compensation emprunt 2 : ANNULE
échec  | compensation réservation 2 : ANNULEE
résultat : échouée
réservation 1 : CONFIRMEE
emprunt 1 : ACTIF
réservation 2 : ANNULEE
emprunt 2 : ANNULE

== Campagne terminée ==

fin de la campagne locale
```
</div>

La sortie est longue, et c'est voulu : elle montre que les politiques **cohabitent** dans le même projet, avec la même base et les mêmes classes. Les sections se lisent comme un rapport : chaque en-tête annonce une décision, les lignes suivantes la mesurent.

## Lire le rapport

Quelques repères pour ne pas se noyer :

| Sortie | Ce qu'elle prouve |
|---|---|
| `Idempotence` : `nouveau=false emprunt=1` | le rejeu ne crée pas de seconde ligne |
| `Réessai` : `appels HTTP=3` | deux pannes absorbées, trois tentatives |
| `Disjoncteur` : `etat=OPEN`, puis `CallNotPermittedException` | le circuit coupe avant le réseau |
| `Cloison` : `acceptés=2 rejetés=4` | la limite de simultanéité est effective |
| `Délai` : `TimeoutException` | la réponse lente est abandonnée |
| `Outbox` : `publiés=2 restants=0` | la transaction locale a produit deux événements |
| `Consommateur` : `traités=2 ignorés=0`, puis `0/2` | le doublon est acquitté |
| `Saga` : deux compensations | l'échec tardif défait les étapes réussies |

## L'incident de la semaine

Un lundi matin, le service des adhérents répond en 2 secondes au lieu de 50 ms. Les emprunts échouent, puis la file d'attente grandit. Trois politiques réagissent en même temps : le délai abandonne les réponses trop lentes, la cloison refuse les appels au-delà de sa limite, le disjoncteur s'ouvre après le seuil d'échecs. Le réessai, lui, peut **aggraver** la charge s'il n'a pas de budget. Le bon ordre de diagnostic est : métriques (taux d'erreur, latence), traces (où le temps est passé), journaux (quelle exception), puis réglages.

Le scénario de l'atelier est volontairement simple. En production, on ajoute un **tableau de bord** qui montre les quatre indicateurs côte à côte : taux de réussite, latence p95, taux de rejet de la cloison, état du disjoncteur. Un disjoncteur ouvert sans alerte est une panne silencieuse ; une cloison saturée sans alerte est une panne annoncée trop tard.

## La checklist avant la production

- Un **délai** explicite sur chaque appel réseau, aligné sur le budget du client.
- Un **réessai** uniquement sur les opérations idempotentes, avec backoff, gigue et budget.
- Un **disjoncteur** par dépendance, avec une sortie de secours (cache, défaut, message).
- Une **cloison** bornée, sans file infinie, et un statut `429`/`503` clair.
- Une **clé d'idempotence** conservée assez longtemps, et une purge planifiée.
- Une **outbox** purgée, un éditeur surveillé, un doublon accepté côté consommateur.
- Une **table de consommation** dont la rétention couvre la rétention du topic.
- Une **saga** dont l'état est persisté, les compensations idempotentes et les échecs alertés.
- Des **métriques** par politique : appels réessayés, ouvertures, rejets, délais dépassés.
- Un **exercice de panne** régulier : couper la dépendance, la ralentir, la faire échouer. Une politique jamais éprouvée est une politique inconnue.

Cette liste n'est pas une norme ; c'est un point de départ pour une revue. Chaque ligne doit être adaptée au métier : un paiement et un compteur de vues n'ont ni le même budget d'erreur ni la même tolérance au doublon.

## Exercices

**★** Rejouer `python executer.py ch04 ch05` et comparer les compteurs avec ceux du livre. Expliquer les écarts éventuels.

**★★** Modifier le seuil du disjoncteur à 25 % et la fenêtre à 2 appels. Quels tests cassent ? Lesquels sont des tests de mécanique et lesquels des tests de réglage ?

**★★★** Concevoir un scénario d'incident où la compensation de saga échoue. Quelles alertes, quelle reprise, quelle trace ?

## Mini-projet

Écrire un rapport de campagne qui lit les fichiers `sorties/**/*.txt`, extrait les compteurs (`appels HTTP`, `traités`, `ignorés`, `acceptés`, `rejetés`) et produit un tableau Markdown. Le rapport doit échouer si un compteur attendu est absent : une campagne sans sortie est une campagne non prouvée.

## Et après ?

La résilience n'est pas une bibliothèque qu'on ajoute en fin de projet : c'est une propriété qu'on mesure. Trois habitudes prolongent ce tome. D'abord, relier chaque politique à une métrique et à une alerte : un disjoncteur ouvert sans alerte est une panne silencieuse. Ensuite, répéter les exercices de panne en préproduction, y compris sur les compensations de saga, car le chemin d'échec est celui qu'on connaît le moins. Enfin, relire les décisions à la lumière des incidents : un seuil qui n'a jamais déclenché n'est pas forcément un bon seuil.

Le tome 18 (observabilité) fournit les traces et les métriques qui rendent ces vérifications possibles ; le tome 20 (tests avancés) outille les scénarios de panne. Ensemble, ils forment une boucle complète : observer, éprouver, corriger, documenter.

Deux chantiers naturels restent ouverts : l'ingénierie du chaos contrôlée (injection de latence et de coupures en préproduction) et les objectifs de niveau de service, qui traduisent la tolérance à l'erreur en budget. Les deux supposent la même discipline que ce tome : un dispositif reproductible, des sorties réelles et des décisions écrites.

## À retenir

- Une campagne reproductible vaut mieux qu'une démonstration unique.
- Chaque politique a un compteur qui la rend vérifiable.
- Réessai, cloison, délai et disjoncteur se composent ; l'ordre compte.
- Après une panne, on règle par la mesure, pas par l'intuition.

# Annexe A — Corrigés des exercices {.annexe .a}

**Chapitre 0.** ★ Transitoire : panne passagère (réessai), lenteur (délai, cloison). Durable : panne prolongée (disjoncteur), rejeu (idempotence). ★★ `aide` liste les commandes ; `campagne` enchaîne les démonstrations locales. ★★★ Par exemple la corruption silencieuse d'un message (validation de schéma) et l'épuisement d'un pool de connexions (cloison + délai + alerte).

**Chapitre 1.** ★ `PUT` remplace une ressource à identifiant connu : deux fois le même corps donnent le même état. `POST` crée une nouvelle ressource à chaque appel. ★★ La purge se planifie hors ligne (tâche nocturne), jamais dans le chemin de la requête ; conserver au moins la fenêtre de rejeu du client. ★★★ Les deux `INSERT` se disputent la contrainte : un passe, l'autre reçoit SQLState `23…` et relit. Si le serveur tombe après l'insertion, le client rejoue avec la même clé et récupère la ligne existante.

**Chapitre 2.** ★ `A-006` est un `404` définitif : réessayer ne change rien. Le test `uneExceptionMetierNEstPasReessayee` vérifie un seul appel. ★★ Backoff : `attente = min(plafond, base × 2^(n-1)) × (1 ± gigue)`. Le test vérifie le total, pas chaque délai exact. ★★★ Budget en mémoire par fenêtre glissante ; au redémarrage, repartir à zéro est acceptable si le budget est une protection de surcharge, pas une garantie métier.

**Chapitre 3.** ★ Sans disjoncteur, six appels logiques × trois tentatives = 18 appels HTTP. Avec, 12 : les appels 5 et 6 sont refusés localement. ★★ Après 900 ms, l'état passe `HALF_OPEN` ; deux appels d'essai sont permis. Avec `A-004`, le premier essai échoue, le deuxième aussi, le troisième réussit : le disjoncteur se referme. ★★★ Un disjoncteur par dépendance : seuils plus stricts pour le paiement, plus souples pour le catalogue (cache possible).

**Chapitre 4.** ★ Avec attente, les appels au-delà de deux patientent dans une file ; sans attente, ils sont rejetés immédiatement. La file doit être bornée. ★★ `Retry-After: 2` et un statut `429` ou `503`. ★★★ Cloison petite, délai aligné sur le p95, disjoncteur sur le taux d'échec, réessai réservé aux erreurs transitoires et avec budget.

**Chapitre 5.** ★ Perte : base validée, publication absente (emprunt sans notification). Fantôme : publication faite, transaction annulée (notification d'un emprunt inexistant). ★★ La purge filtre `publie = TRUE AND cree_le < ...` ; un test vérifie qu'une ligne non publiée reste. ★★★ Verrouiller la ligne (`SELECT ... FOR UPDATE`) ou utiliser une colonne `en_cours` avec bail ; le compromis est un débit plus faible mais un doublon évité.

**Chapitre 6.** ★ Le offset peut être validé avant le traitement (auto-commit) ou après un crash ; il ne prouve pas que l'effet métier est fait. De plus, deux groupes ont des offsets indépendants. ★★ `MERGE INTO consommation ... KEY(evenement_id)` ; le test à deux fils vérifie une seule ligne. ★★★ Traiter l'e-mail via un fournisseur idempotent (clé d'envoi stable) et la mise à jour de statut dans la même transaction que la consommation.

**Chapitre 7.** ★ Même clé → même partition → ordre garanti dans la partition. Clés différentes → partitions possiblement différentes → pas d'ordre global. ★★ `print.key=true` affiche l'UUID ; `print.headers=true` affiche `type:EMPRUNT_CREE`. ★★★ Clé `isbn` ; une partition chaude peut être limitée en ajoutant un suffixe (par exemple `isbn#0..n`) et en agrégeant côté consommateur, au prix de l'ordre global par ISBN.

**Chapitre 8.** ★ Parce que chaque service a sa base et ses verrous ; un protocole de validation en deux phases distribué est coûteux et rarement disponible. ★★ L'étape e-mail ajoute une compensation « marquer annulé » ; le journal garde la trace de l'envoi et de l'annulation, car l'e-mail ne disparaît pas. ★★★ Une table `saga(id, etape, statut, payload)` ; au redémarrage, reprendre à la première étape non terminée, en rejouant les compensations idempotentes.

**Chapitre 9.** ★ Le port 0 laisse le système choisir un port libre : deux tests peuvent tourner en parallèle sans se disputer 8095. ★★ Boucle bornée jusqu'à `HALF_OPEN`, par exemple 2 s au maximum, avec un petit sommeil entre deux lectures ; on s'arrête dès l'état atteint. ★★★ Si les tâches démarrent l'une après l'autre, la première peut finir avant que la sixième ne demande un permis : plus de deux appels sont alors acceptés. Le test doit synchroniser le départ (verrou) et maintenir les deux premiers appels assez longtemps.

**Chapitre 10.** ★ Les compteurs HTTP peuvent varier si le stub ou le réseau change ; les décisions (états, rejets) doivent rester identiques. ★★ Les tests de mécanique vérifient les états et les exceptions ; les tests de réglage vérifient des nombres (12 appels, 2 acceptés), ils cassent si les seuils changent. ★★★ Alerte sur compensation en échec, table de reprise, trace de l'événement, intervention manuelle possible.

# Annexe B — Aide-mémoire {.annexe .b}

## Les quatre politiques

| Politique | Question | Réglage d'atelier | Signal d'échec |
|---|---|---|---|
| Réessai | peut-on réessayer ? | 3 tentatives, 50 ms | exception après épuisement |
| Disjoncteur | faut-il arrêter d'appeler ? | fenêtre 4, seuil 50 %, 800 ms | `CallNotPermittedException` |
| Cloison | combien d'appels simultanés ? | 2 ou 4, attente 0 | `BulkheadFullException` |
| Délai | combien de temps attendre ? | 250 à 400 ms | `TimeoutException` |

Ordre de l'atelier : **cloison → disjoncteur → réessai → délai**. Chaque tentative est bornée par le délai ; le réessai répète ; le disjoncteur compte le résultat logique ; la cloison limite les appels logiques simultanés.

## Idempotence et outbox

| Besoin | Mécanisme | Garde-fou |
|---|---|---|
| Rejeu d'une création | clé d'idempotence | contrainte `UNIQUE` + relecture |
| Écriture + événement | table outbox | même transaction locale |
| Publication | éditeur séparé | publier puis marquer |
| Doublon de livraison | table de consommation | clé primaire de l'événement |
| Effet métier | transaction locale ou clé stable | jamais deux effets |

## Kafka en trois commandes

```bash
docker compose up -d
docker compose exec -t kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --create --topic emprunts --partitions 1 --replication-factor 1
docker compose exec -t kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic emprunts --from-beginning --max-messages 2
```

Sous Git Bash, préfixer les commandes `exec` par `MSYS_NO_PATHCONV=1` pour que `/opt/kafka/...` ne soit pas transformé en chemin Windows.

## Saga en cinq règles

1. Une étape = une transaction locale.
2. Une compensation par étape réussie, dans l'ordre inverse.
3. Compensation idempotente (transition d'état, pas soustraction).
4. État de la saga persisté, reprise possible.
5. Compensation en échec : trace, alerte, reprise manuelle.

# Annexe C — Sources {.annexe .c}

- Resilience4j, documentation officielle : <https://resilience4j.readme.io/> — circuit breaker, retry, bulkhead, time limiter.
- Apache Kafka, documentation : <https://kafka.apache.org/documentation/> — topics, partitions, groupes, offsets.
- H2 Database, documentation : <https://h2database.com/html/main.html> — transactions, `MERGE`, clés générées.
- Jackson, documentation : <https://github.com/FasterXML/jackson-databind> — sérialisation des records et des `Map`.
- Michael Nygard, *Release It!*, Pragmatic Bookshelf — les patrons stability patterns (circuit breaker, bulkhead, timeout).
- Chris Richardson, *Microservices Patterns*, Manning — outbox transactionnelle, sagas, orchestration et chorégraphie.
- Martin Kleppmann, *Designing Data-Intensive Applications*, O'Reilly — journaux, livraison au moins une fois, idempotence.
- Martin Fowler, articles « CircuitBreaker », « Saga » et « Transactional Outbox » — vocabulaire et compromis.
- Sam Newman, *Building Microservices*, O'Reilly — frontières de services et modes de défaillance.

Les extraits de code de ce tome sont originaux et appartiennent à la série. Aucun jeu de données ni texte d'un ouvrage extérieur n'a été recopié.
