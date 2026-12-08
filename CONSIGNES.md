# Consignes pour reprendre la série sur un autre poste

Ce fichier sert de point de reprise : état du dépôt, méthode à respecter, installation du poste, et plan du prochain tome. Le détail de chaque tome reste dans `README.md`.

## Où en est la série

- Tomes 0 à 16 et un hors-série « Programmer avec un assistant IA (Claude Code) » : **tous écrits**.
- Tome 18 (Observabilité) : **en cours** ; atelier, code et texte poussés (commit `3dcbad2`), sorties et PDF restant à produire (voir « Tome 18 en cours » plus bas).
- Tomes 1 à 4 validés ; tomes 0 et 5 à 16 et hors-série **écrits, à valider** (leurs PDF sont dans `livres/`).
- Dépôt : `https://github.com/simonet85/complete-java-books-training.git`, branche `main`.
- Tout est poussé : 18 PDF suivis par Git (dont `Programmer_avec_Claude_Code.pdf`, `Securite.pdf` et `Angular_et_Spring_Boot.pdf`), `README.md` et `index.html` à jour.
- Les `.html` des livres ne sont pas versionnés (fichiers générés, voir `.gitignore`).

**En attente :** relecture/validation des tomes 5 à 16 et du hors-série. Correction connue : tome 10, chapitre 6, l'explication de `@Bean(destroyMethod = "")` est à revoir (voir `README.md`, section tome 10).

## Tome 15 écrit : Sécurité

**Sujet :** protéger l'API de la bibliothèque (tome 10) avec Spring Security.

- Projet `livres/code/bibliotheque-securite` : Spring Boot 4.2, Java 17, Spring Security 7 ; API *resource server* OAuth2 validant des JWT ; Keycloak 26.4.0 dans `compose.yaml` (realm importé, client public, comptes d'atelier).
- Rôles `BIBLIOTHECAIRE` / `ADHERENT`, `@PreAuthorize`, appartenance des données (claim `preferred_username` → `Membre.identifiant`, règle doublée dans le service), OWASP, secrets hors du dépôt.
- 25 tests dont un test complet avec Keycloak (Testcontainers) ; 45 pages, sorties réelles.
- Points durs consignés dans `README.md` : port **8090** (8080 souvent occupé), arrêt brutal filtré par ligne de commande (`@argfile` de `spring-boot:run`), sonde de disponibilité lue en JSON, CSRF en tranche `@WebMvcTest`, ISBN distinct entre tests qui partagent la base.

**Reste à faire :** relecture et validation du tome 15.

## Tome 16 écrit : Angular et Spring Boot

**Sujet :** l'interface de la bibliothèque en Angular, puis l'API Spring Boot qui la sert (d'après Duldulao, *Spring Boot and Angular*, cité en annexe C sans reprise de contenu).

- Projet `livres/code/bibliotheque-angular`, en deux parties. Partie 1 : Angular 22.3, TypeScript 6, composants autonomes et signaux, routeur en mode hash, formulaire réactif, tests Vitest/jsdom, catalogue servi par json-server sur le port de l'API (8091), `ng serve` sur 4200.
- Partie 2 : l'API Spring Boot 4.2 / Spring Security 7 prend la place du simulateur sur 8091 ; Keycloak 26.4 (realm `bibliotheque`, 4200 et 8091 en `webOrigins`) et Oracle 21c XE ; 401 et 403 en ProblemDetail, CORS et pré-vol, jeton injecté par un intercepteur, rôles, jar qui sert l'interface et l'API depuis la même origine.
- 59 pages, sorties réelles et 10 captures Playwright ; les extraits du texte sont produits par `assemble.py` (`@@frag`).
- Points durs consignés dans `README.md` : serveurs détachés et journaux fichiers (`LOGGING_FILE_NAME` car Spring Boot 4 forke un JVM), arrêt par PID (`@argfile` de `spring-boot:run`), Keycloak non démarré par l'aide Compose si le projet tourne déjà, jar avec URL d'Oracle en environnement, code de sortie de `Get-NetTCPConnection`, captures qui démarrent `ng serve`, chemins absolus filtrés dans les sorties de `ng build` et de Vitest.

**Reste à faire :** relecture et validation du tome 16.

## Tome 18 en cours : Observabilité

**Sujet :** l'API du tome 10 observée (Actuator, métriques Micrometer/Prometheus, journaux JSON corrélés, traces OpenTelemetry vers Jaeger, Grafana provisionné), tout dans Docker Compose.

**Fait et poussé (commit `3dcbad2`) :** l'atelier a été ramené d'Oracle 21c à **PostgreSQL 17** (le propos est la trace JDBC, pas le moteur ; six services tiennent alors sur un poste modeste) ; dépendance `spring-boot-starter-opentelemetry` (Boot 4 a éclaté l'auto-configuration en modules ; sans elle, traces et `traceId` MDC restaient muets) ; câblage JDBC à la main (`ObservabiliteJdbcConfiguration`, le starter `datasource-micrometer` vise Boot 3) ; histogrammes HTTP activés (`management.metrics.distribution.percentiles-histogram.http.server.requests`), export OTLP des métriques coupé ; scripts corrigés (`-o /dev/null` rend 23 sous `MSYS_NO_PATHCONV`, `| head` coupe le tube et pollue les métriques d'un `IOException`, `PYTHONUTF8=1` pour les accents) ; texte source et `README.md` ajustés.

**Reste à faire, dans l'ordre :**

1. **Réparer le disque Docker.** Le dossier de données a été déplacé sur `D:\DockerData` (jonction `%LOCALAPPDATA%\Docker\wsl`) et Defender le scanne en temps réel : 3,4 Mo/s sur un SSD à 339 Mo/s, démarrage de l'application en 15 min au lieu d'une. Deux voies : commande **administrateur** `Add-MpPreference -ExclusionPath 'D:\DockerData'` (fenêtre UAC), ou retour des données à l'emplacement par défaut sur `C:` (les images inutilisées ont été élaguées pour faire tenir ~10 Go dans les 24 Go libres ; `docker desktop stop`, supprimer la jonction, `robocopy /E /MOVE` vers `%LOCALAPPDATA%\Docker\wsl`).
2. **Relancer la campagne complète** `(cd livres/code/bibliotheque-observabilite && python executer.py)` et vérifier chaque `sorties/` : Jaeger doit montrer les spans HTTP + JDBC et les journaux porter `traceId`/`spanId` (non vérifié avec le nouveau starter) ; ch02/04 (buckets), ch03/03 (corrélation) et les états d'alerte ch05/ch06 sont les points sensibles. `attendre_app` (600 s) suffit si le disque est réparé, à rallonger sinon.
3. **Assembler et produire le PDF** : `python sources-observabilite/assemble.py sources-observabilite/observabilite.src.md observabilite.md` puis `python build.py observabilite.md Observabilite.pdf` ; viser 40 à 60 pages, corriger le texte si une sortie réelle diffère.
4. **README et sommaire** : section « Tome 18 : Observabilité » (projet, 6 tests, pages, points appris à l'exécution, « Reste à faire : relecture et validation »), ligne de feuille de route, carte `index.html` après le tome 17 avec le nombre de pages.
5. Commit final (sorties + `observabilite.md` + PDF + README/index) et `git push origin main`, puis compte rendu **vérifié / non vérifié**.

**État des `sorties/` :** partielles et invalidées (passes interrompues : ch00 et ch01 correctes sous PostgreSQL, ch02 s'arrête aux buckets, ch03 à la corrélation) ; elles ne sont pas commitées et seront toutes régénérées par la campagne.

## Feuille de route des tomes 17 à 31 (décidée le 7 décembre 2026, complétée)

Ordre proposé, ajustable ; un tome reste terminé (tests exécutés, texte, PDF, compte rendu) avant le suivant.

**Fondations et consolidation**

- **17. Réseaux informatiques** — IP, ports, DNS, TCP/UDP, HTTP/1.1 et HTTP/2, TLS et certificats, proxys, sockets Java, diagnostic (`ip`, `ss`, `dig`, `curl`, `openssl`, `tcpdump`) sur les machines Linux du tome 14 ; source Julien Launay, *Les réseaux informatiques par la pratique* (`Assets/Les_réseaux_informatiques_par_la_pratique.pdf`), citée en annexe C.
- **18. Observabilité** — Actuator et Micrometer, journaux JSON, OpenTelemetry, Prometheus, Grafana, traces Angular → API → Oracle ; tout en Docker.
- **19. Algorithmes, entretiens techniques et agilité** — structures et complexité en Java, exercices type entretien, Scrum/Kanban, user stories, estimation ; format sans projet fil rouge, exercices rédigés (non exécutés, et dits comme tels).
- **20. Tests avancés** — JUnit 5 approfondi (d'après Catalin Tudose, *JUnit in Action*, 3e édition), mutation (PIT), property-based (jqwik), ArchUnit, contrats (Pact), sur la bibliothèque.
- **21. Résilience et systèmes distribués** — Resilience4j (circuit breaker, retry, bulkhead), idempotence, outbox, sagas ; prolonge Kafka (tome 11).

**Architecture et performance**

- **22. DDD et architecture hexagonale** — domaine, agrégats, ports/adaptateurs ; refactoriser la bibliothèque ; lien avec Merise et UML.
- **23. Spring avancé** — AOP, transactions et propagation, cache Redis, Spring Batch, planification.
- **24. Performance JVM** — JMH, JFR, async-profiler, Gatling ou k6, réglage du GC ; mesures réelles.
- **25. Conception d'API** — OpenAPI/springdoc, versioning, HATEOAS, gRPC et GraphQL ; contrats et compatibilité.

**Données, cloud et delivery**

- **26. Bases avancées** — plans d'exécution et index, partitionnement Oracle, Redis, MongoDB ou Elasticsearch.
- **27. Cloud avec LocalStack** — S3, SQS, Lambda, DynamoDB et IAM simulés ; aucun compte AWS.
- **28. Kubernetes avancé** — Helm, RBAC, ingress, autoscaling, sondes, jobs ; prolonge le tome 6.
- **29. Qualité et dette technique** — SonarQube, SpotBugs, Checkstyle, refactoring guidé et revue.
- **30. Maven et Gradle avancés** — multi-modules, BOM, profils, publication.

**Ouverture mobile**

- **31. Flutter et Dart** — une application mobile de la bibliothèque (catalogue, emprunts, notifications) qui consomme l'API Spring ; source ENI (`Assets/eni flutter application mobile avec dart.pdf`), citée en annexe C sans reprise de contenu ; exécution locale (bureau Windows ou émulateur) et `flutter test`.

Le cloud AWS réel n'est pas retenu : LocalStack permet de l'enseigner sans compte payant ni déploiement distant, conformément à la règle des sorties réelles.

**Placement des sources (décidé le 7 décembre 2026)** : *Les réseaux informatiques par la pratique* (Launay) donne un **tome numéroté** (17), car la compétence sert ensuite à l'observabilité, à Kubernetes et à la sécurité. *JUnit in Action* (Tudose) est **fondu dans le tome 20** (chapitres JUnit 5 approfondi, puis PIT, jqwik, ArchUnit, Pact), sans hors-série dédié. Un hors-série reste réservé aux ouvrages transverses ou compagnons (Java EE, Claude Code).

## Méthode de travail (ne pas s'en écarter)

- **Un tome à la fois**, avec un compte rendu **« vérifié / non vérifié »**, puis validation avant le suivant.
- **Tout résultat imprimé est une sortie réelle** : les tests et les commandes ont été exécutés, `sorties/` les contient. On ne recopie jamais un résultat à la main.
- Exemples toujours sur le **fil rouge « bibliothèque »** ; **Java 17** ; texte en **français**.
- Texte : marqueurs remplacés par `sources-<tome>/assemble.py` ; préférer `@@frag` à `@@file` ; environ 5 pages par chapitre, 40 à 60 pages au total.
- Les ouvrages de `Assets/` servent de plan et de référence : **ne jamais recopier** textes, exemples ni jeux de données ; les citer en annexe C.
- **Aucun secret** dans le dépôt (clé d'API, mot de passe, état Terraform) ; les ignorer (`.gitignore`).
- Commit : `Tome N <sujet> : <ce qui a été exécuté>, texte et PDF ; README et sommaire`, puis `git push origin main`.

## Installer le poste

Prérequis :

- JDK 17 et Maven 3.9 ;
- Node.js 26 (interface du tome 16) ;
- Flutter SDK et un émulateur Android, ou le bureau Windows, pour le tome 31 ;
- Wireshark (facultatif) pour le tome 17 ;
- Python 3.12 : `pip install markdown pygments pypdf pypdfium2 pillow numpy playwright` (plus `python -m playwright install msedge` pour les captures du tome 16) ;
- Microsoft Edge pour le PDF : la constante `EDGE` de `livres/build.py` est un chemin Windows, à adapter sur un autre système ;
- Docker ;
- Git Bash sous Windows ;
- PlantUML seulement pour le tome UML (chemin du jar dans `livres/sources-uml/assemble.py`) ;
- Claude Code seulement pour le hors-série (abonnement ou `ANTHROPIC_API_KEY`).

Base Oracle des tomes 4, 5 et 13 (port **1522**) :

```
docker run -d --name biblio-oracle -p 1522:1521 -e ORACLE_PASSWORD=biblio_system gvenzl/oracle-xe:21-slim-faststart
docker logs -f biblio-oracle        # attendre « DATABASE IS READY TO USE! »
```

Récupérer le dépôt :

```
git clone https://github.com/simonet85/complete-java-books-training.git
cd complete-java-books-training
```

## Reconstruire un livre

Depuis `livres/`, pour un tome déjà écrit :

```
# exécuter les tests/commandes du tome (écrit sorties/), puis assembler et construire le PDF
(cd code/bibliotheque-<tome> && python executer.py)      # ou mvn test selon le tome
python sources-<tome>/assemble.py sources-<tome>/<tome>.src.md <tome>.md
python build.py <tome>.md <Titre>.pdf
```

Les commandes exactes de chaque tome sont dans `README.md` (section « Reconstruire »).

## Repères du dépôt

```
livres/
  build.py, book.css       markdown -> HTML -> PDF
  sources-<tome>/          gabarit <tome>.src.md + assemble.py (insère le code et les sorties réelles)
  code/bibliotheque-<tome>/ projet + chapitres/ + sorties/ + executer.py
  <tome>.md                source assemblée (générée, à ne pas éditer)
  <Titre>.pdf              livre final
Assets/                    livres de référence, jamais publiés
```

## Pièges d'environnement déjà rencontrés (Windows)

- Encodage : fichiers lus en Windows-1252 sous Java 17 (`application.properties`, `defaultSystem(Resource)`), `curl` qui envoie les accents en Windows-1252 (`--data-binary @fichier`), `javac -encoding UTF-8`.
- Git Bash : `MSYS_NO_PATHCONV=1` pour Docker ; `env -u MSYS_NO_PATHCONV ./mvnw` pour Maven Wrapper.
- Fins de ligne : `.gitattributes` (`*.sh text eol=lf`) ; Git avertit sur CRLF, c'est normal.
- Services et signaux : JVM terminée en 143 après TERM (`SuccessExitStatus=143`), `LANG` absent d'un service systemd.
- Chaque tome documente ses propres pièges dans `README.md` ; ils sont conservés dans les livres.

## Reprise pas à pas

1. `git pull` et lire `README.md`.
2. Vérifier l'état : `git status` doit être propre, `main` à jour avec `origin/main`.
3. Choisir le tome (voir « Feuille de route ») et l'écrire **en entier** : code, tests exécutés, sorties réelles, texte, PDF.
4. Mettre à jour `README.md` et `index.html`.
5. Compte rendu **vérifié / non vérifié**, puis commit et `git push origin main`.
6. Attendre la validation avant de commencer le tome suivant.
