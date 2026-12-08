% Observabilité
<style>
/* propre au tome Observabilité : étiquette « Résultat » et sorties des commandes */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.2pt; line-height: 1.3; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.4pt; line-height: 1.25; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Observabilité<br>voir, comprendre, diagnostiquer</div>
  <div class="s">Actuator, métriques Micrometer, journaux JSON,<br>traces OpenTelemetry, Prometheus, Grafana, Jaeger</div>
  <div class="rule"></div>
  <div class="m">Java 17 · Spring Boot 4.2 · PostgreSQL 17 · OpenTelemetry · tout en Docker<br>Projet fil rouge : la bibliothèque qui explique ce qu'elle fait</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le dix-huitième de la série. L'API de la bibliothèque existe depuis le tome *Spring Boot*, elle tourne sur un serveur Linux (tome *Linux*), dans des conteneurs, et elle parle à travers un réseau (tome *Réseaux*). Mais une application qui fonctionne ne dit pas pourquoi elle fonctionne — ni pourquoi, un mardi matin, elle répond en deux secondes au lieu de vingt millisecondes. Ce tome installe la réponse : l'**observabilité**, c'est-à-dire les métriques, les journaux et les traces qui permettent de comprendre une application en marche, sans la modifier à chaque question.

Le fil rouge ne change pas : le catalogue et les emprunts de la bibliothèque. Le code métier est celui du tome *Spring Boot* ; on y ajoute Actuator, Micrometer, des journaux JSON et OpenTelemetry, puis une chaîne complète dans Docker Compose : PostgreSQL, Prometheus, Grafana, un collecteur OpenTelemetry et Jaeger.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices** (de ★ à ★★★), **Mini-projet**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box piege" markdown="1">
Six conteneurs, et des sorties réelles

L'atelier démarre six services : l'API, PostgreSQL, Prometheus, Grafana, le collecteur OpenTelemetry et Jaeger. Le premier lancement télécharge plusieurs centaines de mégaoctets d'images ; PostgreSQL, lui, ouvre sa base en quelques secondes. Toutes les commandes du livre ont été exécutées, et chaque bloc **Résultat** est leur sortie réelle. Les identifiants de traces, les durées et les adresses de ports éphémères seront différents chez vous.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Docker Desktop, Git Bash, Java 17 et une connexion Internet (les images et les dépendances Maven). Avoir lu les tomes *Spring Boot* (l'API), et de préférence *Linux* et *Réseaux*, aide ; chaque commande est néanmoins expliquée.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Les trois piliers</p>
<p><span class="n">0</span>L'atelier : l'API et sa chaîne d'observation</p>
<p><span class="n">1</span>Actuator : ouvrir l'application</p>
<p><span class="n">2</span>Micrometer : des métriques qui racontent la bibliothèque</p>
<p><span class="n">3</span>Journaux JSON : une ligne, des champs</p>
<p class="tp-part">Traces et tableaux de bord</p>
<p><span class="n">4</span>OpenTelemetry : de l'appel à PostgreSQL</p>
<p><span class="n">5</span>Prometheus et Grafana : mesurer, alerter, regarder</p>
<p><span class="n">6</span>Projet de synthèse : l'incident de lenteur</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices et des mini-projets</p>
<p><span class="n">B</span>Aide-mémoire : Actuator, PromQL, traceparent</p>
<p><span class="n">C</span>Sources</p>
</div>

## Le projet fil rouge

L'API est celle du tome *Spring Boot*, réduite à l'essentiel du métier : des livres, des membres, des emprunts. On l'instrumente sans changer ses règles. Le projet est dans `code/bibliotheque-observabilite` :

| Dossier | Contenu |
|---|---|
| `src/main/java` | l'API (livres, membres, emprunts) et les deux classes d'observabilité : `ServiceEmprunt` instrumenté, `ObservabiliteConfiguration` |
| `src/main/resources` | `application.properties`, `logback-spring.xml` (journaux JSON), `data.sql` |
| `Dockerfile` | l'image de l'API : un JRE 17 et le jar construit par Maven |
| `compose.yaml` | l'API et les cinq services d'observation |
| `observabilite/prometheus` | la configuration de collecte et les règles d'alerte |
| `observabilite/grafana` | la source de données et le tableau de bord, fournis au démarrage |
| `observabilite/otel` | le collecteur OpenTelemetry |
| `chapitres/`, `sorties/` | les commandes de chaque chapitre, et leurs résultats |

L'API garde son port d'atelier : 8085 sur le poste (8080 dans le conteneur). PostgreSQL écoute sur 15432, Prometheus sur 9090, Grafana sur 3001, Jaeger sur 16686.

</section>

# L'atelier : l'API et sa chaîne d'observation {.chap0}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer les trois piliers de l'observabilité : métriques, journaux, traces ;
- lire le `compose.yaml` de l'atelier et savoir qui parle à qui ;
- construire l'image de l'API et démarrer la chaîne complète ;
- faire le premier appel et vérifier que tout est en place.
</div>

<div class="box clair" markdown="1">
En clair

Une application **observable** répond à trois familles de questions. Les **métriques** agrègent des nombres : combien de requêtes, en combien de temps, avec combien d'erreurs. Les **journaux** racontent des événements précis, un par ligne. Les **traces** suivent un appel de bout en bout, à travers toutes les couches qu'il traverse. Les trois se complètent : la métrique dit *qu'il y a un problème*, la trace dit *où*, le journal dit *ce qui s'est passé là*.
</div>

## Pourquoi trois piliers et pas un

Une courbe de latence qui monte ne dit pas si la base est lente, si une requête est mal indexée ou si le réseau sature. Un journal d'erreur ne dit pas si l'erreur est rare ou générale. Une trace détaillée ne se conserve pas des mois. C'est l'assemblage qui rend l'application compréhensible : on surveille par les métriques, on enquête par les traces, on confirme par les journaux.

Le cours suit presque toujours ce chemin : une **alerte** se déclenche sur une métrique, on ouvre la **trace** d'une requête lente, puis on lit la **ligne de journal** qui porte le même identifiant de trace. Le chapitre 6 fait exactement cela, sur un incident fabriqué exprès.

## La chaîne d'observation

Le fichier `compose.yaml` décrit l'API, sa base et les services d'observation. On peut le résumer ainsi :

- l'**API** (Spring Boot) écrit sur la sortie standard des **journaux JSON**, expose des **métriques** sur `/actuator/prometheus` et envoie ses **traces** en OTLP (HTTP) au collecteur ;
- **Prometheus** vient chercher les métriques toutes les cinq secondes, les stocke et évalue les règles d'alerte ;
- **Grafana** lit Prometheus et dessine les tableaux de bord ;
- le **collecteur OpenTelemetry** reçoit les traces et les remet à **Jaeger**, qui les stocke et les affiche ;
- **PostgreSQL** garde les livres, les membres et les emprunts.

Pourquoi PostgreSQL et non Oracle ? Parce que le propos du tome est le trafic SQL vu par le collecteur, pas le moteur. PostgreSQL n'a besoin que d'une centaine de mégaoctets, là où Oracle 21c XE en demande plus de deux mille, et il ouvre en quelques secondes : la pile entière tient sur un poste modeste. Le code métier, le pilote JDBC et les spans sont les mêmes ; sur un serveur plus large, Oracle prendrait sa place sans qu'une ligne du livre change.

Les services de l'atelier :

```bash
docker compose config --services
```

<p class="res">Résultat</p>

```text
prometheus
otel-collector
postgres
app
grafana
jaeger
```

`docker compose config --services` liste les services du fichier sans démarrer quoi que ce soit : une manière rapide de relire l'atelier.

## Construire l'API

Le `Dockerfile` ne fait qu'emballer un jar déjà construit :

```docker
# L'application, dans une image minimale : un JRE et le jar déjà construit par Maven.
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/bibliotheque-observabilite-1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
```

On construit donc d'abord avec Maven, puis Docker n'a plus qu'à copier le fichier :

```bash
env -u MSYS_NO_PATHCONV ./mvnw -q -DskipTests package
ls -lh target/bibliotheque-observabilite-1.0.jar
```

<p class="res">Résultat</p>

```text
-rw-r--r-- 1 DELL 197121 65M Feb  1  1980 target/bibliotheque-observabilite-1.0.jar
```

Le jar « exécutable » contient l'application, ses dépendances et un petit serveur Tomcat : `java -jar` suffit à démarrer l'API. Il pèse une soixantaine de mégaoctets, dont l'essentiel est Spring, Hibernate et le pilote PostgreSQL.

## Démarrer et vérifier

```bash
docker compose up -d --build
docker compose ps --format "table {{.Service}}\t{{.Status}}"
```

<p class="res">Résultat</p>

```text
 Image biblio-observabilite:1.0 Building 
#1 [internal] load local bake definitions
#1 reading from stdin 661B 0.1s done
#1 DONE 0.1s

#2 [internal] load build definition from Dockerfile
#2 transferring dockerfile: 279B 0.0s done
#2 DONE 0.0s

#3 [internal] load metadata for docker.io/library/eclipse-temurin:17-jre
#3 DONE 3.1s

#4 [internal] load .dockerignore
#4 transferring context: 2B done
#4 DONE 0.0s

#5 [internal] load build context
#5 transferring context: 91B done
#5 DONE 0.0s

#6 [1/3] FROM docker.io/library/eclipse-temurin:17-jre@sha256:d5ba8a33c5ed157816c148ec3010926438430d197cd435324c9ef17fd86df75f
#6 resolve docker.io/library/eclipse-temurin:17-jre@sha256:d5ba8a33c5ed157816c148ec3010926438430d197cd435324c9ef17fd86df75f 0.1s done
#6 DONE 0.1s

#7 [2/3] WORKDIR /app
#7 CACHED

#8 [3/3] COPY target/bibliotheque-observabilite-1.0.jar app.jar
#8 CACHED

#9 exporting to image
#9 exporting layers done
#9 exporting manifest sha256:5bc95c8bda3f7065748dd41a1070ca2ba05bd556eba48d0e197009746fe16136 done
#9 exporting config sha256:63b9b1290336a46f771317fc024cf4bf29dd29ba79f2e6c77a3b6b06c375f68f done
#9 exporting attestation manifest sha256:c6cbcdb65ee687b92c89a9da4b26b59fe3acac0c6c5363871c1534ea0e77262d 0.1s done
#9 exporting manifest list sha256:ac55814134da3fe422276edb76b4891a07f2c2c4345fff1a88560a108c452604
#9 exporting manifest list sha256:ac55814134da3fe422276edb76b4891a07f2c2c4345fff1a88560a108c452604 0.0s done
#9 naming to docker.io/library/biblio-observabilite:1.0 done
#9 unpacking to docker.io/library/biblio-observabilite:1.0 0.0s done
#9 DONE 0.3s

#10 resolving provenance for metadata file
#10 DONE 0.0s
 Image biblio-observabilite:1.0 Built 
 Network biblio-observabilite_default Creating 
 Network biblio-observabilite_default Creating 
 Network biblio-observabilite_default Created 
 Network biblio-observabilite_default Created 
 Container biblio-observabilite-jaeger-1 Creating 
 Container biblio-observabilite-otel-collector-1 Creating 
 Container biblio-observabilite-prometheus-1 Creating 
 Container biblio-observabilite-postgres-1 Creating 
 Container biblio-observabilite-otel-collector-1 Created 
 Container biblio-observabilite-jaeger-1 Created 
 Container biblio-observabilite-prometheus-1 Created 
 Container biblio-observabilite-grafana-1 Creating 
 Container biblio-observabilite-postgres-1 Created 
 Container biblio-observabilite-app-1 Creating 
 Container biblio-observabilite-grafana-1 Created 
 Container biblio-observabilite-app-1 Created 
 Container biblio-observabilite-jaeger-1 Starting 
 Container biblio-observabilite-prometheus-1 Starting 
 Container biblio-observabilite-postgres-1 Starting 
 Container biblio-observabilite-otel-collector-1 Starting 
 Container biblio-observabilite-jaeger-1 Started 
 Container biblio-observabilite-prometheus-1 Started 
 Container biblio-observabilite-grafana-1 Starting 
 Container biblio-observabilite-postgres-1 Started 
 Container biblio-observabilite-otel-collector-1 Started 
 Container biblio-observabilite-postgres-1 Waiting 
 Container biblio-observabilite-grafana-1 Started 
 Container biblio-observabilite-postgres-1 Healthy 
 Container biblio-observabilite-app-1 Starting 
 Container biblio-observabilite-app-1 Started 
SERVICE          STATUS
app              Up 12 seconds
grafana          Up 16 seconds
jaeger           Up 17 seconds
otel-collector   Up 16 seconds
postgres         Up 16 seconds (healthy)
prometheus       Up 17 seconds
```

La première fois, Docker construit l'image de l'API et télécharge Prometheus, Grafana, Jaeger et le collecteur. PostgreSQL, lui, crée sa base et charge les données de démonstration : la santé de l'API n'est déclarée « UP » qu'une fois la connexion JDBC établie. Le script d'atelier attend cette sonde avant de rendre la main.

Un premier appel montre que l'API répond, et qu'elle répond à peu près comme dans le tome *Spring Boot* :

```bash
curl -s localhost:8085/livres | json
```

<p class="res">Résultat</p>

```text
[
    {
        "isbn": "9782070408504",
        "titre": "Candide",
        "auteur": "Voltaire",
        "genre": "conte",
        "annee": 1759
    },
    {
        "isbn": "9782253004226",
        "titre": "Germinal",
        "auteur": "\u00c9mile Zola",
        "genre": "roman",
        "annee": 1885
    },
    {
        "isbn": "9782070360024",
        "titre": "L'\u00c9tranger",
        "auteur": "Albert Camus",
        "genre": "roman",
        "annee": 1942
    },
    {
        "isbn": "9782253096337",
        "titre": "Les Mis\u00e9rables",
        "auteur": "Victor Hugo",
        "genre": "roman",
        "annee": 1862
    },
    {
        "isbn": "9782253009689",
        "titre": "Notre-Dame de Paris",
        "auteur": "Victor Hugo",
        "genre": "roman",
        "annee": 1831
    }
]
```

Le JSON est indenté (`spring.jackson.serialization.indent-output=true`) et les accents sont corrects, comme dans les tomes précédents.

<div class="box piege" markdown="1">
Le port 8085, et l'ordre de démarrage

8080 et 8081 sont souvent occupés par d'autres tomes ; l'API écoute donc sur **8085**. PostgreSQL accepte des connexions en quelques secondes ; si l'API redémarre en boucle, c'est presque toujours qu'elle a tenté de se connecter trop tôt, ou que le mot de passe ne correspond pas. `docker compose logs app` le dit (`Connection refused`, `password authentication failed`).
</div>

## Exercices

**★** Pour chaque service du `compose.yaml`, dire en une phrase ce qu'il reçoit et ce qu'il fournit.

**★★** Ajouter un membre avec `curl`, puis vérifier qu'il apparaît dans `/membres`.

**★★★** Proposer un réglage d'échantillonnage des traces pour la production, et expliquer le compromis.

## Mini-projet

Ajouter à l'API une sonde de santé métier : un indicateur qui vérifie qu'au moins un livre est présent au catalogue, et le brancher sur `/actuator/health` (la correction est esquissée en annexe A).

## À retenir

- Trois piliers : **métriques** (combien), **journaux** (quoi), **traces** (où et dans quel ordre).
- L'API expose ses métriques sur `/actuator/prometheus` et envoie ses traces en **OTLP**.
- Prometheus **tire** les métriques ; le collecteur OpenTelemetry **reçoit** les traces et les pousse vers Jaeger.
- Tout l'atelier tient dans un `compose.yaml` ; l'API écoute sur 8085 sur le poste.

# Actuator : ouvrir l'application {.chap1}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- interroger la santé de l'API et distinguer *liveness* et *readiness* ;
- découvrir les points d'extrémité exposés par Actuator ;
- lire une métrique HTTP et comprendre ses étiquettes ;
- lire le format Prometheus de la même métrique.
</div>

<div class="box clair" markdown="1">
En clair

**Actuator** est le tableau de bord interne de Spring Boot : une série de points d'extrémité HTTP sous `/actuator`. On y trouve la santé, les informations de l'application, les métriques, les niveaux de journal, l'historique des échanges HTTP. Rien de tout cela n'est du métier : c'est de l'**exploitation**, et cela s'ouvre volontairement, endpoint par endpoint.
</div>

## La santé, et ses deux visages

```bash
curl -s localhost:8085/actuator/health | json
curl -s localhost:8085/actuator/health/readiness | json
curl -s localhost:8085/actuator/health/liveness | json
```

<p class="res">Résultat</p>

```text
{
    "components": {
        "db": {
            "details": {
                "database": "PostgreSQL",
                "validationQuery": "isValid()"
            },
            "status": "UP"
        },
        "diskSpace": {
            "details": {
                "total": 1081101176832,
                "free": 865336041472,
                "threshold": 10485760,
                "path": "/app/.",
                "exists": true
            },
            "status": "UP"
        },
        "livenessState": {
            "status": "UP"
        },
        "ping": {
            "status": "UP"
        },
        "readinessState": {
            "status": "UP"
        },
        "ssl": {
            "details": {
                "expiringChains": [],
                "invalidChains": [],
                "validChains": []
            },
            "status": "UP"
        }
    },
    "groups": [
        "liveness",
        "readiness"
    ],
    "status": "UP"
}
{
    "status": "UP"
}
{
    "status": "UP"
}
```

Le premier appel donne la vue complète : la base (`db`), l'espace disque (`diskSpace`), le ping interne, les chaînes SSL, et les deux **sondes** de disponibilité. Les deux suivants sont les sondes seules, celles qu'un orchestrateur (Kubernetes, un load balancer) interroge : **liveness** répond « le processus est vivant », **readiness** répond « il peut recevoir du trafic ». La différence compte : une API vivante mais pas prête (base injoignable) ne doit pas être tuée, seulement retirée du trafic.

<div class="box piege" markdown="1">
« UP » ne dit pas que tout va bien

La santé vérifie ce qu'on lui a demandé de vérifier : ici, la connexion JDBC et le disque. Une API peut être « UP » avec des emprunts qui échouent tous, un catalogue vide ou des réponses en trois secondes. La santé dit *faisable*, pas *performant*. C'est le rôle des métriques et des alertes, aux chapitres suivants.
</div>

## Ce que l'application expose

```bash
curl -s localhost:8085/actuator | json
```

<p class="res">Résultat</p>

```text
{
    "_links": {
        "self": {
            "href": "http://localhost:8085/actuator",
            "templated": false
        },
        "info": {
            "href": "http://localhost:8085/actuator/info",
            "templated": false
        },
        "loggers": {
            "href": "http://localhost:8085/actuator/loggers",
            "templated": false
        },
        "loggers-name": {
            "href": "http://localhost:8085/actuator/loggers/{name}",
            "templated": true
        },
        "prometheus": {
            "href": "http://localhost:8085/actuator/prometheus",
            "templated": false
        },
        "health": {
            "href": "http://localhost:8085/actuator/health",
            "templated": false
        },
        "health-path": {
            "href": "http://localhost:8085/actuator/health/{*path}",
            "templated": true
        },
        "metrics": {
            "href": "http://localhost:8085/actuator/metrics",
            "templated": false
        },
        "metrics-requiredMetricName": {
            "href": "http://localhost:8085/actuator/metrics/{requiredMetricName}",
            "templated": true
        }
    }
}
```

Ce document `_links` est la carte des points d'extrémité **exposés** : ceux que `management.endpoints.web.exposure.include` autorise. `shutdown` est volontairement exclu : un point d'extrémité qui arrête l'application n'a rien à faire derrière un port ouvert.

## Les métriques vues par Actuator

```bash
curl -s localhost:8085/actuator/metrics | json
```

<p class="res">Résultat</p>

```text
{
    "names": [
        "application.ready.time",
        "application.started.time",
        "bibliotheque.livres",
        "disk.free",
        "disk.total",
        "executor.active",
        "executor.completed",
        "executor.pool.core",
        "executor.pool.max",
        "executor.pool.size",
        "executor.queue.remaining",
        "executor.queued",
        "hikaricp.connections",
        "hikaricp.connections.acquire",
        "hikaricp.connections.active",
        "hikaricp.connections.creation",
        "hikaricp.connections.idle",
        "hikaricp.connections.max",
        "hikaricp.connections.min",
        "hikaricp.connections.pending",
        "hikaricp.connections.timeout",
        "hikaricp.connections.usage",
        "http.server.requests",
        "jdbc.connections.active",
        "jdbc.connections.idle",
        "jdbc.connections.max",
        "jdbc.connections.min",
        "jdbc.query",
        "jvm.buffer.count",
        "jvm.buffer.memory.used",
        "jvm.buffer.total.capacity",
        "jvm.classes.loaded",
        "jvm.classes.loaded.count",
        "jvm.classes.unloaded",
        "jvm.compilation.time",
        "jvm.gc.live.data.size",
        "jvm.gc.max.data.size",
        "jvm.gc.memory.allocated",
        "jvm.gc.memory.promoted",
        "jvm.gc.overhead",
        "jvm.gc.pause",
        "jvm.info",
        "jvm.memory.committed",
        "jvm.memory.max",
        "jvm.memory.usage.after.gc",
        "jvm.memory.used",
        "jvm.memory.used_after_last_gc",
        "jvm.threads.daemon",
        "jvm.threads.live",
        "jvm.threads.peak",
        "jvm.threads.started",
        "jvm.threads.states",
        "logback.events",
        "process.cpu.time",
        "process.cpu.usage",
        "process.files.max",
        "process.files.open",
        "process.start.time",
        "process.uptime",
        "spring.data.repository.invocations",
        "system.cpu.count",
        "system.cpu.usage",
        "system.load.average.1m",
        "tomcat.sessions.active.current",
        "tomcat.sessions.active.max",
        "tomcat.sessions.alive.max",
        "tomcat.sessions.created",
        "tomcat.sessions.expired",
        "tomcat.sessions.rejected"
    ]
}
```

La liste des noms de métriques est déjà une leçon : mémoire JVM, threads, processeur, connexions Tomcat, requêtes HTTP, et notre jauge `bibliotheque.livres`. Chaque nom se consulte ensuite séparément. La métrique HTTP agrège toutes les requêtes servies :

```bash
curl -s localhost:8085/livres > /dev/null
curl -s localhost:8085/actuator/metrics/http.server.requests | json
```

<p class="res">Résultat</p>

```text
{
    "availableTags": [
        {
            "tag": "exception",
            "values": [
                "none"
            ]
        },
        {
            "tag": "method",
            "values": [
                "GET"
            ]
        },
        {
            "tag": "error",
            "values": [
                "none"
            ]
        },
        {
            "tag": "uri",
            "values": [
                "/livres",
                "/actuator/health",
                "/actuator",
                "/actuator/health/**",
                "/actuator/metrics",
                "/actuator/prometheus"
            ]
        },
        {
            "tag": "outcome",
            "values": [
                "SUCCESS"
            ]
        },
        {
            "tag": "status",
            "values": [
                "200"
            ]
        }
    ],
    "baseUnit": "seconds",
    "measurements": [
        {
            "statistic": "COUNT",
            "value": 9.0
        },
        {
            "statistic": "TOTAL_TIME",
            "value": 0.578853416
        },
        {
            "statistic": "MAX",
            "value": 0.300864924
        }
    ],
    "name": "http.server.requests"
}
```

`COUNT`, `TOTAL_TIME` et `MAX` sont les mesures ; `exception`, `method`, `outcome`, `status` et `uri` sont les **étiquettes** (`tags`). `uri` est le gabarit de la route (`/livres/{isbn}`), pas l'URL concrète : c'est ce qui évite d'avoir une série par ISBN.

## Le même nombre, au format Prometheus

Actuator sert du JSON ; Prometheus, lui, attend un format texte, une série par ligne. Spring Boot expose les deux vues à partir du même registre :

```bash
curl -s localhost:8085/actuator/prometheus | grep -E "^(jvm_memory_used_bytes|http_server_requests_seconds_count|bibliotheque_livres)" | sed -n '1,8p'
```

<p class="res">Résultat</p>

```text
bibliotheque_livres 5.0
http_server_requests_seconds_count{error="none",exception="none",method="GET",outcome="SUCCESS",status="200",uri="/actuator"} 1
http_server_requests_seconds_count{error="none",exception="none",method="GET",outcome="SUCCESS",status="200",uri="/actuator/health"} 2
http_server_requests_seconds_count{error="none",exception="none",method="GET",outcome="SUCCESS",status="200",uri="/actuator/health/**"} 2
http_server_requests_seconds_count{error="none",exception="none",method="GET",outcome="SUCCESS",status="200",uri="/actuator/metrics"} 1
http_server_requests_seconds_count{error="none",exception="none",method="GET",outcome="SUCCESS",status="200",uri="/actuator/metrics/{requiredMetricName}"} 1
http_server_requests_seconds_count{error="none",exception="none",method="GET",outcome="SUCCESS",status="200",uri="/actuator/prometheus"} 1
http_server_requests_seconds_count{error="none",exception="none",method="GET",outcome="SUCCESS",status="200",uri="/livres"} 2
```

Chaque série a un nom normalisé : `http.server.requests` devient `http_server_requests_seconds_count` ; `bibliotheque.livres` devient `bibliotheque_livres`. Les lignes `# HELP` et `# TYPE` décrivent la métrique. C'est ce texte que Prometheus lira toutes les cinq secondes.

## Exercices

**★** Comparer `/actuator/health` et `/actuator/health/readiness` : quels composants disparaissent, et pourquoi ?

**★★** Provoquer une réponse 404, puis retrouver la série correspondante par son étiquette (`x01` ci-dessous).

**★★★** Ajouter un point d'extrémité `info` utile : version, commit, date de construction.

```bash
curl -s localhost:8085/livres/0000000000000 -w "\nHTTP %{http_code}\n" | tail -1
curl -s "localhost:8085/actuator/metrics/http.server.requests?tag=status:404" | json
```

<p class="res">Résultat</p>

```text
HTTP 404
{
    "availableTags": [
        {
            "tag": "exception",
            "values": [
                "none"
            ]
        },
        {
            "tag": "method",
            "values": [
                "GET"
            ]
        },
        {
            "tag": "error",
            "values": [
                "none"
            ]
        },
        {
            "tag": "uri",
            "values": [
                "/livres/{isbn}"
            ]
        },
        {
            "tag": "outcome",
            "values": [
                "CLIENT_ERROR"
            ]
        }
    ],
    "baseUnit": "seconds",
    "measurements": [
        {
            "statistic": "COUNT",
            "value": 1.0
        },
        {
            "statistic": "TOTAL_TIME",
            "value": 0.135230447
        },
        {
            "statistic": "MAX",
            "value": 0.135230447
        }
    ],
    "name": "http.server.requests"
}
```

## Mini-projet

Exposer `httpexchanges` et écrire un petit script qui affiche les dix derniers échanges (méthode, URI, statut). Réfléchir à ce qu'il ne faut **pas** y laisser traîner (en-têtes d'authentification, corps de requête).

## À retenir

- `/actuator/health`, `/health/liveness`, `/health/readiness` : trois questions différentes.
- On n'expose que les points d'extrémité utiles ; `shutdown` reste fermé.
- Une métrique a un **nom**, des **mesures** et des **étiquettes** ; `uri` est un gabarit.
- Prometheus lit le même registre, au format texte, sur `/actuator/prometheus`.

# Micrometer : des métriques qui racontent la bibliothèque {.chap2}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- compter une décision métier (emprunt accepté, emprunt refusé) ;
- exposer un état (le nombre de livres au catalogue) par une jauge ;
- lire les étiquettes d'une requête HTTP et les classes d'un histogramme ;
- éviter l'explosion du nombre de séries.
</div>

<div class="box clair" markdown="1">
En clair

**Micrometer** est la façade de métriques de Spring Boot : on lui décrit un **compteur** (un nombre qui ne fait que monter), une **jauge** (une valeur qui monte et descend) ou un **minuteur**, et il les publie vers le registre choisi — ici Prometheus. Les métriques techniques (HTTP, JVM) sont fournies ; les métriques **métier** sont à nous : ce sont elles qui parlent la langue de la bibliothèque.
</div>

## Compter les décisions

Dans `ServiceEmprunt`, un emprunt accepté et un emprunt refusé incrémentent le même compteur, avec une étiquette différente :

```java
private RegleMetierException refuse(String message) {
    metre("refuse");
    return new RegleMetierException(message);
}

private void metre(String resultat) {
    metres.counter("bibliotheque.emprunts", "resultat", resultat).increment();
}

private void patienterSiDemande() {
    long delai = proprietes.delaiEmpruntMs();
    if (delai <= 0) {
        return;
    }
    try {
        Thread.sleep(delai);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
    }
}
```

La méthode `observe` enveloppe l'emprunt dans une **observation** nommée `bibliotheque.emprunt` : Micrometer en fera une trace au chapitre 4, et une simple mesure sinon. Le compteur, lui, est explicite. Deux appels identiques — le premier accepté, le second refusé — le montrent :

```bash
curl -s -X POST localhost:8085/emprunts -H "Content-Type: application/json" \
    -d '{"isbn":"9782070360024","idMembre":1}' -w "\nHTTP %{http_code}\n"
curl -s -X POST localhost:8085/emprunts -H "Content-Type: application/json" \
    -d '{"isbn":"9782070360024","idMembre":1}' -w "\nHTTP %{http_code}\n"
curl -s localhost:8085/actuator/prometheus | grep '^bibliotheque_emprunts_total'
```

<p class="res">Résultat</p>

```text
{
  "id" : 2,
  "isbn" : "9782070360024",
  "titre" : "L'Étranger",
  "idMembre" : 1,
  "debut" : "2026-12-08",
  "finPrevue" : "2026-12-29",
  "retour" : null
}
HTTP 201
{
  "detail" : "L'Étranger est déjà emprunté",
  "status" : 409,
  "title" : "Conflict"
}
HTTP 409
bibliotheque_emprunts_total{resultat="accepte"} 1.0
bibliotheque_emprunts_total{resultat="refuse"} 1.0
```

Le refus n'est pas une panne : c'est une **décision métier**, comptée comme telle, et renvoyée en 409 avec le format ProblemDetail du tome *Spring Boot*. Une alerte pourra se déclencher sur le *taux* de refus, sans confondre avec une erreur serveur.

## Exposer un état

Un compteur ne fait que monter ; le nombre de livres, lui, change dans les deux sens. C'est une **jauge**, lue au moment du scrape :

```java
    @Bean
    Gauge livresEnRayon(LivreRepository livres, MeterRegistry metres) {
        return Gauge.builder("bibliotheque.livres", livres, depot -> depot.count())
                .description("nombre de livres au catalogue")
                .register(metres);
    }
}
```

```bash
curl -s localhost:8085/actuator/prometheus | grep '^bibliotheque_livres'
curl -s -X POST localhost:8085/livres -H "Content-Type: application/json" \
    -d '{"isbn":"9782070410000","titre":"Le Mythe de Sisyphe","auteur":"Albert Camus","genre":"essai","annee":1942}' \
    -w "\nHTTP %{http_code}\n"
curl -s localhost:8085/actuator/prometheus | grep '^bibliotheque_livres'
```

<p class="res">Résultat</p>

```text
bibliotheque_livres 5.0
{
  "isbn" : "9782070410000",
  "titre" : "Le Mythe de Sisyphe",
  "auteur" : "Albert Camus",
  "genre" : "essai",
  "annee" : 1942
}
HTTP 201
bibliotheque_livres 6.0
```

La jauge est calculée, pas mémorisée : `depot.count()` est exécuté à chaque lecture. Une valeur toujours fraîche, au prix d'une requête — acceptable pour un `count` indexé, à surveiller pour un calcul coûteux.

## Les étiquettes des requêtes

```bash
curl -s "localhost:8085/livres?titre=mis" > /dev/null
curl -s localhost:8085/livres/0000000000000 -w "\nHTTP %{http_code}\n" | tail -1
curl -s localhost:8085/actuator/metrics/http.server.requests | json
```

<p class="res">Résultat</p>

```text
HTTP 404
{
    "availableTags": [
        {
            "tag": "exception",
            "values": [
                "none"
            ]
        },
        {
            "tag": "method",
            "values": [
                "POST",
                "GET"
            ]
        },
        {
            "tag": "error",
            "values": [
                "none"
            ]
        },
        {
            "tag": "uri",
            "values": [
                "/actuator/metrics/{requiredMetricName}",
                "/livres/{isbn}",
                "/actuator",
                "/livres",
                "/actuator/health",
                "/emprunts",
                "/actuator/health/**",
                "/actuator/metrics",
                "/actuator/prometheus"
            ]
        },
        {
            "tag": "outcome",
            "values": [
                "CLIENT_ERROR",
                "SUCCESS"
            ]
        },
        {
            "tag": "status",
            "values": [
                "404",
                "200",
                "201",
                "409"
            ]
        }
    ],
    "baseUnit": "seconds",
    "measurements": [
        {
            "statistic": "COUNT",
            "value": 22.0
        },
        {
            "statistic": "TOTAL_TIME",
            "value": 1.2304606219999998
        },
        {
            "statistic": "MAX",
            "value": 0.300864924
        }
    ],
    "name": "http.server.requests"
}
```

Chaque combinaison d'étiquettes est une série séparée. Après un `GET /livres?titre=…` et un 404, la métrique HTTP porte plusieurs séries : par méthode, par statut, par gabarit d'URI. C'est ce découpage qui rend les requêtes PromQL précises (« la latence de `/emprunts` », « le taux de 5xx »).

## Un histogramme, pour les centiles

Une moyenne cache les extrêmes. Prometheus attend des **classes** (buckets) pour calculer des centiles. Spring Boot mesure les durées, mais n'expose pas ces classes par défaut : on les demande dans `application.properties` (`management.metrics.distribution.percentiles-histogram.http.server.requests=true`).

```bash
for i in 1 2 3; do curl -s localhost:8085/livres > /dev/null; done
curl -s localhost:8085/actuator/prometheus | grep 'method="GET"' | grep 'uri="/livres"' \
    | grep '_bucket' | awk 'NR == 1 || $2 != prec { print; prec = $2 }' | sed -n '1,8p'
```

<p class="res">Résultat</p>

```text
http_server_requests_seconds_bucket{error="none",exception="none",method="GET",outcome="SUCCESS",status="200",uri="/livres",le="0.001"} 0
http_server_requests_seconds_bucket{error="none",exception="none",method="GET",outcome="SUCCESS",status="200",uri="/livres",le="0.011184809"} 2
http_server_requests_seconds_bucket{error="none",exception="none",method="GET",outcome="SUCCESS",status="200",uri="/livres",le="0.015379112"} 3
http_server_requests_seconds_bucket{error="none",exception="none",method="GET",outcome="SUCCESS",status="200",uri="/livres",le="0.022369621"} 4
http_server_requests_seconds_bucket{error="none",exception="none",method="GET",outcome="SUCCESS",status="200",uri="/livres",le="0.050331646"} 5
http_server_requests_seconds_bucket{error="none",exception="none",method="GET",outcome="SUCCESS",status="200",uri="/livres",le="0.089478485"} 6
```

Chaque ligne `_bucket` compte les requêtes plus rapides que la borne `le`. Seules les bornes où le compte change sont montrées : le cumul augmente à chaque classe franchie, et la dernière ligne vaut le nombre total. Les centiles (p95, p99) se calculent à partir de ces compteurs, pas à partir des durées individuelles.

<div class="box piege" markdown="1">
L'étiquette qui tue

Mettre l'ISBN, l'identifiant de membre ou l'URL complète dans une étiquette crée une série par valeur : des millions de séries, une Prometheus à genoux. Les étiquettes doivent être **bornées** : résultat (accepté/refusé), méthode, statut, gabarit d'URI. Le détail variable va dans les journaux et les traces, pas dans les métriques.
</div>

## Exercices

**★** Compter les emprunts refusés : quelle requête PromQL, et quelle valeur après le TP ?

**★★** Ajouter une jauge « emprunts en cours » (`countByRetourIsNull`), et vérifier qu'elle baisse après un retour.

**★★★** Ajouter un minuteur autour de la vérification des règles, et comparer sa moyenne à la durée HTTP.

```bash
curl -s localhost:8085/actuator/prometheus | grep 'status="409"' | sed -n '1,3p'
```

<p class="res">Résultat</p>

```text
http_server_requests_seconds_bucket{error="none",exception="none",method="POST",outcome="CLIENT_ERROR",status="409",uri="/emprunts",le="0.001"} 0
http_server_requests_seconds_bucket{error="none",exception="none",method="POST",outcome="CLIENT_ERROR",status="409",uri="/emprunts",le="0.001048576"} 0
http_server_requests_seconds_bucket{error="none",exception="none",method="POST",outcome="CLIENT_ERROR",status="409",uri="/emprunts",le="0.001398101"} 0
```

## Mini-projet

Instrumenter `penalites` (nombre d'appels, montant total calculé) sans jamais mettre l'identifiant du membre en étiquette. Écrire la requête PromQL qui donne le montant moyen par appel.

## À retenir

- **Compteur** pour ce qui s'accumule, **jauge** pour ce qui varie, **minuteur**/histogramme pour les durées.
- Une métrique métier se nomme avec un préfixe clair : `bibliotheque.…`.
- Les étiquettes sont bornées ; le variable va dans les journaux et les traces.
- Les centiles se calculent sur des **classes**, pas sur des moyennes.

# Journaux JSON : une ligne, des champs {.chap3}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- produire des journaux structurés, lisibles par une machine ;
- corréler une ligne de journal avec une requête par son identifiant de trace ;
- changer un niveau de journal à chaud, sans redémarrer ;
- savoir ce qu'un journal ne doit jamais contenir.
</div>

<div class="box clair" markdown="1">
En clair

Un journal classique est une phrase : pratique pour l'humain, pénible pour une machine. Un journal **structuré** est un objet : une ligne, des champs nommés (`level`, `logger_name`, `message`, `traceId`…). On peut alors filtrer, compter, joindre — et surtout relier une ligne à la trace qui l'a produite.
</div>

## Une ligne, un objet

La forme est décrite dans `logback-spring.xml` :

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!-- Chaque ligne de journal est un objet JSON : un champ par information. -->
<configuration>
    <appender name="JSON" class="ch.qos.logback.core.ConsoleAppender">
        <encoder class="net.logstash.logback.encoder.LogstashEncoder">
            <customFields>{"application":"bibliotheque-observabilite"}</customFields>
            <!-- traceId et spanId viennent de Micrometer Tracing, posés dans le MDC -->
            <includeMdcKeyName>traceId</includeMdcKeyName>
            <includeMdcKeyName>spanId</includeMdcKeyName>
        </encoder>
    </appender>

    <root level="INFO">
        <appender-ref ref="JSON"/>
    </root>
</configuration>
```

Le même contenu, lu depuis les journaux Docker :

```bash
docker compose logs --no-log-prefix --tail 1 app | json
```

<p class="res">Résultat</p>

```text
{
    "@timestamp": "2026-12-08T09:59:01.266135949Z",
    "@version": "1",
    "message": "emprunt accept\u00e9 : 9782070360024 par le membre n\u00b0 1",
    "logger_name": "fr.exemple.bibliotheque.emprunt.ServiceEmprunt",
    "thread_name": "http-nio-8080-exec-7",
    "level": "INFO",
    "level_value": 20000,
    "traceId": "57f43546fbe0244a0f6ab7826f2a69b0",
    "spanId": "8104caaef4191375",
    "application": "bibliotheque-observabilite"
}
```

`@timestamp`, `level`, `logger_name`, `thread_name`, `message` sont fournis par Logback ; `application` est notre champ fixe ; `traceId` et `spanId` viendront de Micrometer Tracing quand une requête est en cours.

## Les champs qui comptent

```bash
docker compose logs --no-log-prefix --tail 200 app | python -c '
import sys, json
for ligne in sys.stdin:
    try:
        e = json.loads(ligne)
    except ValueError:
        continue
    if e.get("logger_name", "").startswith("fr.exemple"):
        print(e.get("@timestamp", "")[:23], e.get("level"), "|", e.get("message"),
              "| traceId", e.get("traceId", "-"))
' | tail -4
```

<p class="res">Résultat</p>

```text
2026-12-08T09:58:47.596 INFO | Starting BibliothequeObservabiliteApplication v1.0 using Java 17.0.21.1 with PID 1 (/app/app.jar started by root in /app) | traceId -
2026-12-08T09:58:47.613 INFO | No active profile set, falling back to 1 default profile: "default" | traceId -
2026-12-08T09:58:55.051 INFO | Started BibliothequeObservabiliteApplication in 8.372 seconds (process running for 9.161) | traceId -
2026-12-08T09:59:01.266 INFO | emprunt accepté : 9782070360024 par le membre n° 1 | traceId 57f43546fbe0244a0f6ab7826f2a69b0
```

La ligne d'acceptation d'un emprunt porte le message métier, le niveau, le journaliste (la classe émettrice) et l'horodatage. Une requête sans trace n'a pas de `traceId` ; une requête tracée le porte. C'est ce champ qui fait le lien avec le chapitre suivant.

## Corréler par la trace

Le protocole W3C **Trace Context** définit un en-tête `traceparent` :

```
00-<32 chiffres hexadécimaux : l'identifiant de trace>-<16 chiffres : le span parent>-01
```

Un client peut l'envoyer ; l'API le reprend, et **toutes** ses lignes de journal portent alors le même `traceId` :

```bash
curl -s -X POST localhost:8085/emprunts -H "Content-Type: application/json" \
    -H "traceparent: 00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01" \
    -d '{"isbn":"9782070408504","idMembre":2}' -w "\nHTTP %{http_code}\n"
docker compose logs --no-log-prefix --tail 200 app | grep 4bf92f3577b34da6a3ce929d0e0e4736
```

<p class="res">Résultat</p>

```text
{
  "id" : 3,
  "isbn" : "9782070408504",
  "titre" : "Candide",
  "idMembre" : 2,
  "debut" : "2026-12-08",
  "finPrevue" : "2026-12-29",
  "retour" : null
}
HTTP 201
{"@timestamp":"2026-12-08T09:59:05.674622482Z","@version":"1","message":"emprunt accepté : 9782070408504 par le membre n° 2","logger_name":"fr.exemple.bibliotheque.emprunt.ServiceEmprunt","thread_name":"http-nio-8080-exec-5","level":"INFO","level_value":20000,"traceId":"4bf92f3577b34da6a3ce929d0e0e4736","spanId":"4f95f01a5a7c2fe6","application":"bibliotheque-observabilite"}
```

Trois informations pour le prix d'un en-tête : la requête a été acceptée, elle appartient à la trace `4bf92f35…`, et ses journaux peuvent être retrouvés par un simple `grep`. Dans une vraie interface (Angular, par exemple), c'est l'instrumentation OpenTelemetry du navigateur qui pose cet en-tête ; le principe est identique.

## Changer un niveau à chaud

Actuator expose les niveaux de journal. On peut passer Hibernate en `DEBUG` le temps d'une enquête, puis revenir en arrière, sans redémarrer :

```bash
curl -s -X POST localhost:8085/actuator/loggers/org.hibernate.SQL \
    -H "Content-Type: application/json" -d '{"configuredLevel":"DEBUG"}' -w "HTTP %{http_code}\n"
curl -s localhost:8085/actuator/loggers/org.hibernate.SQL | json
curl -s localhost:8085/livres > /dev/null
docker compose logs --no-log-prefix --tail 100 app | grep -i "select" | tail -2
curl -s -X POST localhost:8085/actuator/loggers/org.hibernate.SQL \
    -H "Content-Type: application/json" -d '{"configuredLevel":null}' -w "HTTP %{http_code}\n"
```

<p class="res">Résultat</p>

```text
HTTP 204
{
    "configuredLevel": "DEBUG",
    "effectiveLevel": "DEBUG"
}
{"@timestamp":"2026-12-08T09:59:08.201630042Z","@version":"1","message":"select l1_0.id,l1_0.annee,l1_0.auteur,l1_0.genre,l1_0.isbn,l1_0.titre from livre l1_0 order by l1_0.titre","logger_name":"org.hibernate.SQL","thread_name":"http-nio-8080-exec-2","level":"DEBUG","level_value":10000,"traceId":"804292a3c803725f4aa27910a7e3b8eb","spanId":"05876d6264f59cb8","application":"bibliotheque-observabilite"}
HTTP 204
```

Le niveau est une propriété du *logger*, pas de la ligne : `null` rétablit la valeur héritée. En production, ce levier se protège comme `/actuator/shutdown` — un `DEBUG` oublié remplit les disques.

<div class="box piege" markdown="1">
Ce qu'un journal ne doit jamais contenir

Pas de mot de passe, pas de jeton, pas de numéro de carte, pas de données personnelles inutiles. Un journal structuré se recopie, s'exporte et se conserve ; une fuite y reste longtemps. Le message métier (« emprunt accepté : ISBN, membre ») suffit presque toujours ; les détails variables vont dans les champs, contrôlés un par un.
</div>

## Exercices

**★** Retrouver, dans les journaux, la ligne d'acceptation du chapitre 2 et dire quels champs sont absents.

**★★** Envoyer deux requêtes avec le même `traceId` et vérifier qu'elles se distinguent par le `spanId`.

**★★★** Ajouter un champ `service.version` au journal, lu depuis `info.bibliotheque.tome`.

## Mini-projet

Écrire un petit script Python qui lit les journaux Docker et affiche, par niveau, le nombre de lignes de la dernière minute. Le brancher sur un tableau de bord plus tard.

## À retenir

- Journal **structuré** : une ligne JSON, des champs stables, un champ `application`.
- `traceId` et `spanId` relient une ligne à une trace ; `traceparent` transporte l'identité.
- Les niveaux se changent **à chaud** par Actuator, et se protègent en production.
- Un journal ne contient ni secret ni donnée personnelle inutile.

# OpenTelemetry : de l'appel à PostgreSQL {.chap4}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre une trace : trace, span, parent, durée ;
- suivre une requête de l'API jusqu'à la requête SQL ;
- lire une trace dans Jaeger, par identifiant ;
- voir une erreur dans une trace, et la distinguer d'un refus métier.
</div>

<div class="box clair" markdown="1">
En clair

Une **trace** est l'histoire d'un appel : une requête HTTP arrive, ouvre un **span** racine, appelle une couche métier (un span enfant), qui interroge la base (un autre span enfant). Chaque span a un début, une fin, une durée, des attributs. **OpenTelemetry** est le standard qui décrit ces spans et les transporte ; **Jaeger** les stocke et les affiche. Micrometer Tracing relie Spring Boot à OpenTelemetry.
</div>

## La chaîne, jusqu'au collecteur

L'API n'envoie pas ses traces directement à Jaeger : elle les envoie à un **collecteur** OpenTelemetry, qui les remet à Jaeger. Ce détour est un point de passage : demain, on y brancherait un second exportateur (un service cloud, un stockage long) sans toucher à l'application.

```yaml
# Le collecteur reçoit les traces en OTLP (HTTP) et les remet à Jaeger (OTLP gRPC).
# C'est le point où l'on brancherait demain un second exportateur, sans toucher à l'application.
receivers:
  otlp:
    protocols:
      http:
        endpoint: 0.0.0.0:4318

exporters:
  otlp/jaeger:
    endpoint: jaeger:4317
    tls:
      insecure: true

service:
  pipelines:
    traces:
      receivers: [otlp]
      exporters: [otlp/jaeger]
```

Le collecteur reçoit en OTLP/HTTP sur 4318 et exporte en OTLP/gRPC vers Jaeger. Le côté API est dans `application.properties` :

```
management.tracing.sampling.probability=1.0
management.opentelemetry.tracing.export.otlp.endpoint=http://otel-collector:4318/v1/traces
```

En Spring Boot 4, ces propriétés ont changé de nom : `management.opentelemetry.tracing.export.otlp.endpoint` remplace l'ancien `management.otlp.tracing.endpoint`, qui n'est plus lu. Et il n'est plus lu **sans message** : les spans sont bien créés (les journaux portent leur `traceId`), mais aucun n'arrive à Jaeger. Si l'interface reste vide alors que tout démarre, c'est le premier nom à vérifier.

Un échantillonnage à 1.0 signifie « toutes les traces » : acceptable dans un atelier, à réduire en production.

Les requêtes SQL, elles, viennent d'un **proxy** posé devant la source de données. Le collecteur `datasource-micrometer` écoute ce proxy et alimente le registre d'observations ; chaque requête devient un span enfant de la requête HTTP. Le starter Spring Boot du collecteur vise Boot 3 et référence une classe d'Actuator que Boot 4 a déplacée : l'application refuse de démarrer (`NoClassDefFoundError`). Plutôt que d'attendre une version compatible, on branche le cœur du collecteur à la main — et on voit au passage le mécanisme :

```java
package fr.exemple.bibliotheque.commun;

import javax.sql.DataSource;

import io.micrometer.observation.ObservationRegistry;
import net.ttddyy.dsproxy.support.ProxyDataSource;
import net.ttddyy.dsproxy.support.ProxyDataSourceBuilder;
import net.ttddyy.observation.tracing.DataSourceObservationListener;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Enveloppe la source de données pour que chaque requête JDBC soit observée.
 *
 * <p>Le collecteur datasource-micrometer (net.ttddyy) écoute le proxy et alimente
 * le registre d'observations : avec le pont OpenTelemetry, chaque requête devient
 * un span enfant de la requête HTTP.</p>
 */
@Configuration(proxyBeanMethods = false)
public class ObservabiliteJdbcConfiguration {

	@Bean
	static BeanPostProcessor sourceDeDonneesObservee(ObjectProvider<ObservationRegistry> observations) {
		return new BeanPostProcessor() {
			@Override
			public Object postProcessAfterInitialization(Object bean, String nom) {
				if (bean instanceof DataSource source && !(bean instanceof ProxyDataSource)) {
					return ProxyDataSourceBuilder.create(source)
							.name("bibliotheque")
							.listener(new DataSourceObservationListener(observations.getObject()))
							.build();
				}
				return bean;
			}
		};
	}
}
```

## Les services vus par Jaeger

```bash
docker compose ps otel-collector jaeger --format "table {{.Service}}\t{{.Status}}"
curl -s localhost:16686/api/services | json
```

<p class="res">Résultat</p>

```text
SERVICE          STATUS
jaeger           Up 31 seconds
otel-collector   Up 29 seconds
{
    "data": [
        "bibliotheque-observabilite"
    ],
    "total": 1,
    "limit": 0,
    "offset": 0,
    "errors": null
}
```

Jaeger a reçu au moins une trace de l'API : le service s'appelle `bibliotheque-observabilite`, du nom déclaré par `spring.application.name`.

## Une trace, à l'envers

On force l'identifiant de trace avec `traceparent`, puis on interroge Jaeger par cet identifiant — sans chercher dans l'interface :

```bash
TRACE=11111111111111111111111111111111
curl -s localhost:8085/livres/9782070360024 \
    -H "traceparent: 00-$TRACE-1111111111111111-01" -w "\nHTTP %{http_code}\n" | tail -1
curl -s "localhost:16686/api/traces/$TRACE" | python -c '
import sys, json
donnees = json.load(sys.stdin)["data"]
for t in donnees:
    print("trace", t["traceID"], ":", len(t["spans"]), "spans")
    for s in t["spans"]:
        print("  %-40s %7.1f ms" % (s["operationName"], s["duration"] / 1000))
'
```

<p class="res">Résultat</p>

```text
HTTP 200
trace 11111111111111111111111111111111 : 2 spans
  http get /livres/{isbn}                      9.8 ms
  query                                        1.4 ms
```

La trace contient le span du serveur HTTP et le span de la requête JDBC : la lecture d'un livre par son ISBN traverse bien la couche web, la couche JPA et la couche JDBC jusqu'à PostgreSQL. Les durées sont en microsecondes, converties ici en millisecondes ; le span le plus long n'est pas forcément celui qu'on croit.

## L'observation métier dans la trace

L'emprunt ouvre, en plus, son observation `bibliotheque.emprunt` :

```bash
TRACE=22222222222222222222222222222222
curl -s -X POST localhost:8085/emprunts -H "Content-Type: application/json" \
    -H "traceparent: 00-$TRACE-2222222222222222-01" \
    -d '{"isbn":"9782253009689","idMembre":1}' -w "\nHTTP %{http_code}\n"
curl -s "localhost:16686/api/traces/$TRACE" | python -c '
import sys, json
for t in json.load(sys.stdin)["data"]:
    print("trace", t["traceID"], ":", len(t["spans"]), "spans")
    for s in t["spans"]:
        print("  %-40s %7.1f ms" % (s["operationName"], s["duration"] / 1000))
'
```

<p class="res">Résultat</p>

```text
{
  "id" : 4,
  "isbn" : "9782253009689",
  "titre" : "Notre-Dame de Paris",
  "idMembre" : 1,
  "debut" : "2026-12-08",
  "finPrevue" : "2026-12-29",
  "retour" : null
}
HTTP 201
trace 22222222222222222222222222222222 : 7 spans
  http post /emprunts                         33.9 ms
  query                                        2.0 ms
  query                                        1.5 ms
  bibliotheque.emprunt                        20.2 ms
  query                                        1.7 ms
  query                                        1.2 ms
  query                                        1.6 ms
```

C'est le lien entre les chapitres : la métrique « emprunts acceptés » et la trace de l'emprunt décrivent le même événement. Dans Jaeger, on peut chercher par opération `bibliotheque.emprunt` et retrouver les emprunts, sans passer par les journaux.

## Une erreur dans la trace

```bash
TRACE=33333333333333333333333333333333
curl -s -X POST localhost:8085/emprunts -H "Content-Type: application/json" \
    -H "traceparent: 00-$TRACE-3333333333333333-01" \
    -d '{"isbn":"0000000000000","idMembre":1}' -w "\nHTTP %{http_code}\n" | tail -1
curl -s "localhost:16686/api/traces/$TRACE" | python -c '
import sys, json
for t in json.load(sys.stdin)["data"]:
    for s in t["spans"]:
        tags = {tag["key"]: tag["value"] for tag in s["tags"]}
        print("%-30s error=%s" % (s["operationName"], tags.get("error", "non")))
'
```

<p class="res">Résultat</p>

```text
HTTP 409
bibliotheque.emprunt           error=True
query                          error=non
http post /emprunts            error=non
```

Le span de l'observation porte `error=true` : l'exception a traversé l'observation. Attention à la distinction du chapitre 2 : un **refus métier** (409) est compté `refuse` et n'est pas une erreur d'infrastructure ; une **exception non prévue** est une erreur. La trace et le compteur doivent raconter la même histoire, avec leurs mots.

<div class="box piege" markdown="1">
La trace s'arrête au premier saut non instrumenté

Si l'interface web n'instrumente pas ses appels, la trace commence au serveur : l'utilisateur voit une requête lente, pas la chaîne complète. Chaque technologie doit propager `traceparent` : navigateur (OpenTelemetry JS), API (Micrometer Tracing), base (instrumentation JDBC), messages (Kafka, tome *Messagerie*). Une trace complète est un travail d'équipe.
</div>

## Exercices

**★** Compter les traces qui portent l'observation métier (`x01`).

**★★** Retrouver, dans Jaeger, une trace d'erreur et lire le statut HTTP du span racine.

**★★★** Réduire l'échantillonnage à 10 % et expliquer ce qui change dans Jaeger.

```bash
curl -s "localhost:16686/api/traces?service=bibliotheque-observabilite&operation=bibliotheque.emprunt&limit=20" \
    | python -c 'import sys, json; print(len(json.load(sys.stdin)["data"]), "traces portent l’observation métier")'
```

<p class="res">Résultat</p>

```text
5 traces portent l’observation métier
```

## Mini-projet

Instrumenter aussi la consultation des pénalités (`Observation` nommée `bibliotheque.penalites`) et vérifier qu'elle apparaît dans les traces, avec les spans JDBC correspondants.

## À retenir

- Une trace = des **spans** en arbre ; le span racine porte la durée totale.
- `traceparent` propage l'identité ; sans lui, chaque service ouvre une nouvelle trace.
- L'API exporte en **OTLP** vers un **collecteur**, qui pousse vers Jaeger.
- Une observation Micrometer devient un span ; une exception y laisse `error=true`.

# Prometheus et Grafana : mesurer, alerter, regarder {.chap5}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- vérifier les cibles que Prometheus collecte et les règles qu'il évalue ;
- écrire quelques requêtes PromQL utiles à la bibliothèque ;
- retrouver le tableau de bord fourni à Grafana, et ses panneaux ;
- déclencher une alerte réelle par un trafic réel.
</div>

<div class="box clair" markdown="1">
En clair

**Prometheus** est une base de séries temporelles : il **tire** (`scrape`) les métriques de l'API toutes les cinq secondes, les stocke, et évalue des **règles** : enregistrement et alertes. **Grafana** ne stocke rien : il interroge Prometheus et dessine. Une alerte Prometheus est une requête PromQL dont le résultat non vide, maintenu pendant une durée (`for`), passe l'alerte en `firing`.
</div>

## Cibles et règles

```bash
curl -s localhost:9090/api/v1/targets | python -c '
import sys, json
for t in json.load(sys.stdin)["data"]["activeTargets"]:
    print(t["labels"]["job"], t["scrapeUrl"], "->", t["health"])
'
docker compose exec -T prometheus promtool check rules /etc/prometheus/alertes.yml
```

<p class="res">Résultat</p>

```text
bibliotheque http://app:8080/actuator/prometheus -> up
prometheus http://localhost:9090/metrics -> up
Checking /etc/prometheus/alertes.yml
  SUCCESS: 2 rules found
```

Deux cibles : l'API (par son nom de service Docker, `app:8080`) et Prometheus lui-même. `promtool` valide les règles sans attendre qu'elles se déclenchent ; deux règles, deux alertes possibles.

Les règles, dans `alertes.yml` :

```yaml
groups:
  - name: bibliotheque
    rules:
      - alert: EmpruntsRefuses
        expr: sum(rate(bibliotheque_emprunts_total{resultat="refuse"}[1m])) > 0.05
        for: 10s
        labels:
          severite: attention
        annotations:
          resume: "plus de 3 emprunts refusés par minute"
      - alert: EmpruntsLents
        expr: >-
          histogram_quantile(0.95,
            sum by (le) (rate(http_server_requests_seconds_bucket{uri="/emprunts"}[1m]))) > 0.5
        for: 10s
        labels:
          severite: attention
        annotations:
          resume: "95 % des emprunts dépassent 500 ms"
```

`EmpruntsRefuses` surveille le **taux** de refus ; `EmpruntsLents` surveille le **p95** des requêtes `/emprunts`. Deux symptômes différents, deux requêtes différentes. Le bloc `global` de `prometheus.yml` règle aussi l'`evaluation_interval` à cinq secondes : sans lui, Prometheus évaluerait les règles une fois par minute (le défaut), et une démonstration de trente secondes ne verrait jamais d'alerte passer en `firing`.

## Écrire du PromQL

```bash
for q in 'sum(bibliotheque_livres)' \
         'sum(rate(bibliotheque_emprunts_total[5m]))' \
         'histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[5m])))'; do
    echo "requête : $q"
    curl -sG localhost:9090/api/v1/query --data-urlencode "query=$q" | python -c '
import sys, json
resultats = json.load(sys.stdin)["data"]["result"]
print("  ", resultats[0]["value"][1] if resultats else "aucun résultat")
'
done
```

<p class="res">Résultat</p>

```text
requête : sum(bibliotheque_livres)
   6
requête : sum(rate(bibliotheque_emprunts_total[5m]))
   0.00785384093964952
requête : histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket[5m])))
   0.04479217175400382
```

Trois requêtes, trois usages : un **état** (`sum` d'une jauge), un **débit** (`rate`, par seconde sur cinq minutes), un **centile** (`histogram_quantile` sur les classes). `rate` exige un compteur ; sur une jauge, il n'a pas de sens. Le résultat est un vecteur : chaque série a ses étiquettes et sa valeur.

## Le tableau de bord

Grafana est fourni avec sa source de données et son tableau de bord, par **provisionnement** : des fichiers YAML et JSON montés dans le conteneur, lus au démarrage. Rien à cliquer pour l'installer.

```bash
curl -s "localhost:3001/api/search?query=essentiel" | json
curl -s localhost:3001/api/dashboards/uid/bibliotheque | python -c '
import sys, json
tableau = json.load(sys.stdin)["dashboard"]
print(tableau["title"], ":", len(tableau["panels"]), "panneaux")
for p in tableau["panels"]:
    print("  -", p["title"])
'
```

<p class="res">Résultat</p>

```text
[
    {
        "id": 2,
        "uid": "bibliotheque",
        "title": "Biblioth\u00e8que \u2014 l'essentiel",
        "uri": "db/bibliotheque-e28094-l-essentiel",
        "url": "/d/bibliotheque/bibliotheque-e28094-l-essentiel",
        "slug": "",
        "type": "dash-db",
        "tags": [
            "atelier",
            "bibliotheque"
        ],
        "isStarred": false,
        "folderId": 1,
        "folderUid": "bg6n7aszabqbka",
        "folderTitle": "Biblioth\u00e8que",
        "folderUrl": "/dashboards/f/bg6n7aszabqbka/Biblioth\u00e8que",
        "sortMeta": 0,
        "isDeleted": false
    }
]
Bibliothèque — l'essentiel : 4 panneaux
  - Requêtes HTTP par seconde
  - Latence p95 (secondes)
  - Emprunts par résultat (par seconde)
  - Livres au catalogue
```

Quatre panneaux : les requêtes HTTP par seconde, la latence p95, les emprunts par résultat, et le nombre de livres. L'interface est sur `http://localhost:3001/d/bibliotheque` (accès anonyme en lecture seule) ; c'est elle qu'on ouvre pour *regarder*, mais tout ce qu'elle montre est vérifiable par l'API, comme ci-dessus.

## Déclencher une alerte

Rien ne vaut une alerte réelle. On refuse douze emprunts en quelques secondes (le livre est déjà emprunté), et on laisse Prometheus évaluer :

```bash
for i in $(seq 1 12); do
    curl -s -X POST localhost:8085/emprunts -H "Content-Type: application/json" \
        -d '{"isbn":"9782070360024","idMembre":1}' > /dev/null
done
curl -s localhost:9090/api/v1/alerts | python -c '
import sys, json
for a in json.load(sys.stdin)["data"]["alerts"]:
    print(a["labels"]["alertname"], "->", a["state"], "|", a["annotations"]["resume"])
'
```

<p class="res">Résultat</p>

```text
EmpruntsRefuses -> firing | plus de 3 emprunts refusés par minute
```

L'alerte `EmpruntsRefuses` est en `firing` : douze refus en moins d'une minute dépassent le seuil. La valeur affichée est un taux par seconde ; le texte vient des annotations de la règle. Dans un vrai système, un gestionnaire d'alertes (Alertmanager) enverrait courriel ou message ; ici, l'état suffit à comprendre la mécanique.

<div class="box piege" markdown="1">
Alerter sur la cause, pas sur le symptôme

« Le CPU est à 90 % » n'est pas une alerte utile ; « 95 % des emprunts dépassent 500 ms » en est une. Une bonne alerte décrit ce que l'utilisateur subit, avec un seuil et une durée qui évitent le bruit. Ici, les deux règles sont des symptômes mesurables ; les causes se cherchent ensuite dans les traces et les journaux.
</div>

## Exercices

**★** Écrire la requête PromQL du taux de 404 par URI.

**★★** Ajouter une règle « aucun livre au catalogue » (`bibliotheque_livres == 0`) et la valider avec `promtool`.

**★★★** Ajouter au tableau de bord un panneau des 5xx, et expliquer pourquoi il ne sert à rien tant que l'API n'en produit pas.

## Mini-projet

Écrire une règle d'alerte sur le **taux de refus par rapport au total** (proportion, pas débit absolu), et vérifier qu'elle ne se déclenche pas pour douze refus sur mille emprunts.

## À retenir

- Prometheus **tire**, stocke, évalue ; Grafana **interroge** et dessine.
- `rate` sur un compteur, `histogram_quantile` sur des classes, jamais sur une moyenne.
- Une alerte est une requête + un seuil + une durée ; `promtool` la valide à froid.
- Le tableau de bord se **provisionne** : reproductible, versionné.

# Projet de synthèse : l'incident de lenteur {.chap6}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- provoquer un incident de lenteur contrôlé, sans toucher au code ;
- le détecter par une métrique, le localiser par une trace, le confirmer par un journal ;
- revenir à la normale et vérifier que les alertes retombent ;
- retenir une méthode, pas seulement des commandes.
</div>

<div class="box clair" markdown="1">
En clair

Un incident se diagnostique dans un ordre : **détecter** (métrique ou alerte), **localiser** (trace), **expliquer** (journal, configuration), **corriger**, **vérifier**. Ce chapitre rejoue cet ordre sur un incident volontaire : l'API attend 800 ms avant d'enregistrer un emprunt, réglé par une variable d'environnement (`bibliotheque.delai-emprunt-ms`). Rien n'est simulé d'autre : les métriques, les traces et les alertes sont les vraies.
</div>

## Provoquer l'incident

On recrée le conteneur de l'API avec un délai de 800 ms. La variable est passée par Compose, puis lue par Spring Boot comme n'importe quelle propriété :

```bash
BIBLIOTHEQUE_DELAI_EMPRUNT_MS=800 docker compose up -d app
curl -s -w "\ntemps total : %{time_total} s\n" -X POST localhost:8085/emprunts \
    -H "Content-Type: application/json" -d '{"isbn":"9782253096337","idMembre":1}' | tail -1
```

<p class="res">Résultat</p>

```text
 Container biblio-observabilite-otel-collector-1 Running 
 Container biblio-observabilite-postgres-1 Running 
 Container biblio-observabilite-app-1 Recreate 
 Container biblio-observabilite-app-1 Recreated 
 Container biblio-observabilite-postgres-1 Waiting 
 Container biblio-observabilite-postgres-1 Healthy 
 Container biblio-observabilite-app-1 Starting 
 Container biblio-observabilite-app-1 Started 
temps total : 1.337820 s
```

Un seul emprunt prend déjà plus d'une seconde : la lenteur est là, mesurable au client. En production, on ne redémarre pas pour cela ; ici, c'est la manière la plus honnête de fabriquer un incident reproductible.

## Détecter

On charge un peu, pour que le centile ait des données :

```bash
for n in 1 2 3 4; do
    curl -s -w "\nlivre $n : HTTP %{http_code}\n" -X POST localhost:8085/livres \
        -H "Content-Type: application/json" \
        -d "{\"isbn\":\"978000000000$n\",\"titre\":\"Livre d'atelier $n\",\"auteur\":\"Anonyme\",\"genre\":\"essai\",\"annee\":2026}" \
        | tail -1
done
curl -s -w "\nmembre : HTTP %{http_code}\n" -X POST localhost:8085/membres \
    -H "Content-Type: application/json" -d '{"nom":"Nadia Diallo","email":"nadia@exemple.fr"}' | tail -1
curl -s -w "\nNotre-Dame : HTTP %{http_code}\n" -X POST localhost:8085/emprunts \
    -H "Content-Type: application/json" -d '{"isbn":"9782253009689","idMembre":1}' | tail -1
for n in 1 2; do
    curl -s -w "\nlivre d'atelier $n : HTTP %{http_code}\n" -X POST localhost:8085/emprunts \
        -H "Content-Type: application/json" -d "{\"isbn\":\"978000000000$n\",\"idMembre\":3}" | tail -1
done
curl -s -w "\nlivre d'atelier 3 : HTTP %{http_code}\n" -X POST localhost:8085/emprunts \
    -H "Content-Type: application/json" -d '{"isbn":"9780000000003","idMembre":2}' | tail -1
curl -sG localhost:9090/api/v1/query --data-urlencode \
    'query=histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket{uri="/emprunts"}[1m])))' \
    | python -c '
import sys, json
resultats = json.load(sys.stdin)["data"]["result"]
print("p95 des emprunts :", resultats[0]["value"][1] if resultats else "aucun résultat", "s")
'
curl -s localhost:9090/api/v1/alerts | python -c '
import sys, json
for a in json.load(sys.stdin)["data"]["alerts"]:
    print(a["labels"]["alertname"], "->", a["state"])
'
```

<p class="res">Résultat</p>

```text
livre 1 : HTTP 201
livre 2 : HTTP 201
livre 3 : HTTP 201
livre 4 : HTTP 201
membre : HTTP 201
Notre-Dame : HTTP 201
livre d'atelier 1 : HTTP 201
livre d'atelier 2 : HTTP 201
livre d'atelier 3 : HTTP 201
p95 des emprunts : 1.3958643708999998 s
EmpruntsLents -> firing
```

Le p95 des `/emprunts` est monté au-dessus de la seconde, et l'alerte `EmpruntsLents` est passée en `firing`. Noter que les emprunts sont acceptés (201) : un incident de **performance**, pas de disponibilité. Les métriques le disent, mais pas où ni pourquoi.

## Localiser

```bash
TRACE=44444444444444444444444444444444
curl -s -w "\nHTTP %{http_code}\n" -X POST localhost:8085/emprunts \
    -H "Content-Type: application/json" \
    -H "traceparent: 00-$TRACE-4444444444444444-01" \
    -d '{"isbn":"9780000000004","idMembre":3}' | tail -1
curl -s "localhost:16686/api/traces/$TRACE" | python -c '
import sys, json
for t in json.load(sys.stdin)["data"]:
    for s in t["spans"]:
        print("  %-40s %7.1f ms" % (s["operationName"], s["duration"] / 1000))
'
```

<p class="res">Résultat</p>

```text
HTTP 201
  bibliotheque.emprunt                       825.5 ms
  query                                        1.3 ms
  query                                        1.2 ms
  http post /emprunts                        841.1 ms
  query                                        2.0 ms
  query                                        1.5 ms
  query                                        2.8 ms
```

La trace montre la même durée dans le span du serveur et dans l'observation métier ; les spans JDBC, eux, restent rapides. La lenteur est donc **dans notre code**, entre la vérification et l'enregistrement — pas dans la base, pas dans le réseau. Une trace bien instrumentée répond à la question « où » avant toute lecture de code.

## Expliquer et revenir

Le journal de l'emprunt accepté (chapitre 3) porte le même `traceId` et le message métier ; avec le span de 800 ms, il ne reste qu'à regarder la configuration : `bibliotheque.delai-emprunt-ms` est à 800 au lieu de 0. On recrée l'API sans la variable, et on vérifie :

```bash
docker compose up -d app
curl -s -w "\nlivre : HTTP %{http_code}\n" -X POST localhost:8085/livres \
    -H "Content-Type: application/json" \
    -d '{"isbn":"9780000000005","titre":"Livre atelier 5","auteur":"Anonyme","genre":"essai","annee":2026}' | tail -1
curl -s -w "\nmembre : HTTP %{http_code}\n" -X POST localhost:8085/membres \
    -H "Content-Type: application/json" -d '{"nom":"Ibrahim Traore","email":"ibrahim@exemple.fr"}' | tail -1
curl -s -w "\ntemps total : %{time_total} s\n" -X POST localhost:8085/emprunts \
    -H "Content-Type: application/json" -d '{"isbn":"9780000000005","idMembre":4}' | tail -1
curl -s localhost:9090/api/v1/rules | python -c '
import sys, json
for g in json.load(sys.stdin)["data"]["groups"]:
    for r in g["rules"]:
        if r["type"] == "alerting":
            print(r["name"], "->", r["state"])
'
```

<p class="res">Résultat</p>

```text
 Container biblio-observabilite-postgres-1 Running 
 Container biblio-observabilite-otel-collector-1 Running 
 Container biblio-observabilite-app-1 Recreate 
 Container biblio-observabilite-app-1 Recreated 
 Container biblio-observabilite-postgres-1 Waiting 
 Container biblio-observabilite-postgres-1 Healthy 
 Container biblio-observabilite-app-1 Starting 
 Container biblio-observabilite-app-1 Started 
livre : HTTP 201
membre : HTTP 201
temps total : 0.098854 s
EmpruntsRefuses -> inactive
EmpruntsLents -> inactive
```

Le temps total est revenu à quelques dizaines de millisecondes, et les deux alertes sont `inactive` après la fenêtre d'une minute. La boucle est fermée : métrique, trace, journal, configuration, correction, vérification.

<div class="box piege" markdown="1">
Le délai artificiel n'est pas l'incident réel

En vrai, une lenteur vient d'une requête SQL non indexée, d'un pool de connexions saturé, d'un appel distant, d'un ramasse-miettes. La méthode, elle, ne change pas : mesurer, tracer, corréler. Ce qui change, c'est le temps qu'on met à trouver — et c'est précisément ce que l'observabilité raccourcit.
</div>

## Exercices

**★** Décrire, dans l'ordre, les trois signaux qui ont conduit à la cause.

**★★** Régler le délai à 200 ms : l'alerte `EmpruntsLents` se déclenche-t-elle ? Pourquoi ?

**★★★** Proposer un SLO (« 95 % des emprunts sous 300 ms ») et la règle Prometheus correspondante, avec une fenêtre de 30 jours.

## Mini-projet

Écrire un petit « post-mortem » d'une page : chronologie, signaux, cause, correction, action de prévention. C'est le livrable que l'observabilité sert à produire.

## À retenir

- **Détecter, localiser, expliquer, corriger, vérifier** : toujours dans cet ordre.
- La métrique dit *qu'il y a un problème* ; la trace dit *où* ; le journal dit *quoi*.
- Un incident de performance n'est pas une indisponibilité : les statuts restent bons.
- Une alerte qui retombe est aussi importante qu'une alerte qui se déclenche.

# Annexe A — Corrigés des exercices et des mini-projets {.annexe .a}

## Exercice ★★ du chapitre 1 : la série des 404

Après avoir provoqué un 404, la métrique HTTP porte une série dont l'étiquette `status` vaut `404` :

```bash
curl -s localhost:8085/livres/0000000000000 -w "\nHTTP %{http_code}\n" | tail -1
curl -s "localhost:8085/actuator/metrics/http.server.requests?tag=status:404" | json
```

<p class="res">Résultat</p>

```text
HTTP 404
{
    "availableTags": [
        {
            "tag": "exception",
            "values": [
                "none"
            ]
        },
        {
            "tag": "method",
            "values": [
                "GET"
            ]
        },
        {
            "tag": "error",
            "values": [
                "none"
            ]
        },
        {
            "tag": "uri",
            "values": [
                "/livres/{isbn}"
            ]
        },
        {
            "tag": "outcome",
            "values": [
                "CLIENT_ERROR"
            ]
        }
    ],
    "baseUnit": "seconds",
    "measurements": [
        {
            "statistic": "COUNT",
            "value": 1.0
        },
        {
            "statistic": "TOTAL_TIME",
            "value": 0.135230447
        },
        {
            "statistic": "MAX",
            "value": 0.135230447
        }
    ],
    "name": "http.server.requests"
}
```

## Exercice ★ du chapitre 2 : compter les refus

Le compteur `bibliotheque.emprunts` a une étiquette `resultat`. Les refus sont donc :

```bash
curl -s localhost:8085/actuator/prometheus | grep 'status="409"' | sed -n '1,3p'
```

<p class="res">Résultat</p>

```text
http_server_requests_seconds_bucket{error="none",exception="none",method="POST",outcome="CLIENT_ERROR",status="409",uri="/emprunts",le="0.001"} 0
http_server_requests_seconds_bucket{error="none",exception="none",method="POST",outcome="CLIENT_ERROR",status="409",uri="/emprunts",le="0.001048576"} 0
http_server_requests_seconds_bucket{error="none",exception="none",method="POST",outcome="CLIENT_ERROR",status="409",uri="/emprunts",le="0.001398101"} 0
```

La requête PromQL équivalente est `sum by (resultat) (rate(bibliotheque_emprunts_total[5m]))` ; pour les seuls refus, `rate(bibliotheque_emprunts_total{resultat="refuse"}[5m])`.

## Exercice ★ du chapitre 4 : les traces de l'observation

L'API de Jaeger permet de filtrer par service et par opération :

```bash
curl -s "localhost:16686/api/traces?service=bibliotheque-observabilite&operation=bibliotheque.emprunt&limit=20" \
    | python -c 'import sys, json; print(len(json.load(sys.stdin)["data"]), "traces portent l’observation métier")'
```

<p class="res">Résultat</p>

```text
5 traces portent l’observation métier
```

Chaque emprunt accepté ou refusé produit une trace portant l'observation `bibliotheque.emprunt` ; les lectures de livres n'en ont pas.

## Mini-projet du chapitre 0 : une sonde de santé métier

Esquisse : une classe `CatalogueHealthIndicator implements HealthIndicator`, qui renvoie `Health.up().withDetail("livres", n).build()` si `livres.count() > 0`, `Health.down()` sinon. Déclarée en `@Component`, elle apparaît sous `/actuator/health` au nom `catalogue`.

# Annexe B — Aide-mémoire {.annexe .b}

## Actuator

| Adresse | Réponse |
|---|---|
| `/actuator` | la carte des points d'extrémité exposés |
| `/actuator/health` | santé complète (base, disque, sondes) |
| `/actuator/health/liveness` | le processus est vivant |
| `/actuator/health/readiness` | l'application peut recevoir du trafic |
| `/actuator/metrics` | noms des métriques |
| `/actuator/metrics/{nom}` | mesures et étiquettes d'une métrique |
| `/actuator/prometheus` | toutes les métriques au format Prometheus |
| `/actuator/loggers` | niveaux de journal, modifiables par POST |
| `/actuator/httpexchanges` | derniers échanges HTTP (si exposé) |

## Métriques de la bibliothèque

| Nom | Type | Étiquettes |
|---|---|---|
| `bibliotheque.emprunts` | compteur | `resultat` = `accepte` / `refuse` |
| `bibliotheque.livres` | jauge | aucune |
| `http.server.requests` | minuteur | `uri`, `method`, `status`, `outcome`, `exception` |

## PromQL

| Besoin | Requête |
|---|---|
| débit d'emprunts | `sum(rate(bibliotheque_emprunts_total[5m]))` |
| refus par seconde | `rate(bibliotheque_emprunts_total{resultat="refuse"}[5m])` |
| p95 des `/emprunts` | `histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket{uri="/emprunts"}[5m])))` |
| livres au catalogue | `bibliotheque_livres` |
| 404 par URI | `sum by (uri) (rate(http_server_requests_seconds_count{status="404"}[5m]))` |

## Trace Context (W3C)

```
traceparent: 00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01
             ^version ^trace-id (32 hex)          ^parent-id (16 hex) ^flags
```

## L'atelier en commandes

| Commande | Effet |
|---|---|
| `docker compose up -d --build` | construit l'API et démarre les six services |
| `docker compose ps` | état des services |
| `docker compose logs -f app` | journaux JSON de l'API |
| `docker compose down` | arrête et supprime les conteneurs |
| `./mvnw test` | les tests, sans Docker |
| `python executer.py` | toutes les commandes du livre, sorties dans `sorties/` |

# Annexe C — Sources {.annexe .c}

Ce tome n'a pas d'ouvrage de référence unique dans `Assets/` : il s'appuie sur la documentation officielle des outils, et sur les tomes de la série qu'il prolonge.

- **Spring Boot — Actuator et Micrometer** : documentation officielle (`docs.spring.io/spring-boot`), sections *Actuator*, *Metrics*, *Tracing*. Le format des points d'extrémité, les propriétés `management.*` et les conventions de nommage des métriques y sont décrits.
- **Micrometer** : documentation officielle (`micrometer.io`), *Concepts* (compteurs, jauges, minuteurs, étiquettes) et *Observation*.
- **Micrometer Tracing** : documentation officielle, en particulier le pont OpenTelemetry et la propagation W3C.
- **OpenTelemetry** : spécification et documentation (`opentelemetry.io`), protocole OTLP, collecteur et instrumentation JDBC.
- **Prometheus** : documentation officielle (`prometheus.io`), modèle de données, langage PromQL, `promtool` et règles d'alerte.
- **Grafana** : documentation officielle (`grafana.com/docs`), provisionnement des sources de données et des tableaux de bord.
- **Jaeger** : documentation officielle (`www.jaegertracing.io`), API de recherche des traces.
- **W3C Trace Context** : recommandation du W3C, en-tête `traceparent`.

Tomes de la série utilisés : *Spring Boot* (l'API et ses tests), *Linux* (les machines et systemd), *Réseaux* (ports, HTTP, TLS, diagnostic), *Messagerie et événements* (propagation d'un contexte à travers Kafka).

Les livres de `Assets/` n'ont servi ici que de plan général pour la collection ; aucun texte, exemple ni jeu de données n'en a été recopié.
