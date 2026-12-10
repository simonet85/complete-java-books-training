# Consignes pour reprendre la série sur un autre poste

Ce fichier sert de point de reprise : état du dépôt, méthode à respecter, installation du poste et feuille de route. Le détail de chaque tome reste dans `README.md`.

## Où en est la série

- Tomes 0 à 32 et un hors-série « Programmer avec un assistant IA (Claude Code) » : **tous écrits**.
- Tomes 1 à 4 validés ; tomes 0 et 5 à 32 et hors-série **écrits, à valider** (leurs PDF sont dans `livres/`).
- Dépôt : `https://github.com/simonet85/complete-java-books-training.git`, branche `main`.
- Tout est poussé : 34 PDF suivis par Git (dont `Tests_avances.pdf`, `Algorithmes.pdf`, `Observabilite.pdf`, `Reseaux.pdf`, `DDD_et_architecture_hexagonale.pdf`, `Spring_avance.pdf`, `Performance_JVM.pdf`, `Conception_API.pdf`, `Bases_de_donnees_avancees.pdf`, `Cloud_avec_LocalStack.pdf`, `Kubernetes_avance.pdf`, `Qualite_et_dette_technique.pdf`, `Maven_et_Gradle_avances.pdf`, `Flutter_et_Dart.pdf`, `Design_Patterns_en_Java.pdf`, `Programmer_avec_Claude_Code.pdf`, `Securite.pdf` et `Angular_et_Spring_Boot.pdf`), `README.md` et `index.html` à jour.
- Les `.html` des livres ne sont pas versionnés (fichiers générés, voir `.gitignore`).

**En attente :** relecture/validation des tomes 5 à 32 et du hors-série. Correction connue : tome 10, chapitre 6, l'explication de `@Bean(destroyMethod = "")` est à revoir (voir `README.md`, section tome 10). Une suite est proposée (voir « Suite proposée après le tome 32 ») ; rien n'est lancé.

**Défauts relevés le 10 décembre 2026 (non corrigés) :**

- Tome 23 : les chapitres 5 à 10 de `sources-spring-avance/spring-avance.src.md` n'ont pas la classe `{.chap}` ; dans `Spring_avance.pdf`, ils n'ont pas d'étiquette « Chapitre N ».
- Tome 30 : `livres/build.md` (source assemblée) est absent et non suivi par Git, alors que le gabarit et le PDF existent.
- Tomes 16 et 20 : les annexes n'ont pas la classe `{.annexe}` (pas d'étiquette « Annexe » au-dessus du titre).
- `README.md` : pas de section « Tome N » pour les tomes 1 à 5 et 23 à 28 ; commandes « Reconstruire » absentes pour les tomes 1, 2, 30 et 31 ; la liste des sources assemblées (section « Organisation ») s'arrête vers le tome 20. `CONSIGNES.md` n'a pas de section « Tome 17 écrit ».
- `développeur-Java-back-end.md` est périmé : il parle de 14 tomes, et ses cinq « manques » sont couverts depuis (tomes 15, 16, 18, 19, 27).

**Corrigés non exécutés :** beaucoup de corrigés sont marqués « non exécuté », surtout aux tomes 11 (21 mentions), 12 (20), 10 (19), 14 (15) et au hors-série Claude Code (14), puis aux tomes 7, 8, 13, 15, 0, 9, 6 et 5. Le lecteur les exécute à la main et soumet, pour chacun, la commande et sa sortie ; la sortie réelle remplace alors la mention « non exécuté » dans le gabarit, puis le livre est réassemblé.

## Tome 15 écrit : Sécurité

**Sujet :** protéger l'API de la bibliothèque (tome 10) avec Spring Security.

- Projet `livres/code/bibliotheque-securite` : Spring Boot 4.2, Java 17, Spring Security 7 ; API *resource server* OAuth2 validant des JWT ; Keycloak 26.4.0 dans `compose.yaml` (realm importé, client public, comptes d'atelier).
- Rôles `BIBLIOTHECAIRE` / `ADHERENT`, `@PreAuthorize`, appartenance des données (claim `preferred_username` → `Membre.identifiant`, règle doublée dans le service), OWASP, secrets hors du dépôt.
- 29 tests (les 25 du tome 15 et quatre contrôles ajoutés pour le tome 31), dont un test complet avec Keycloak (Testcontainers) ; 45 pages pour le PDF du tome 15, sorties réelles.
- Points durs consignés dans `README.md` : port **8090** (8080 souvent occupé), arrêt brutal filtré par ligne de commande (`@argfile` de `spring-boot:run`), sonde de disponibilité lue en JSON, CSRF en tranche `@WebMvcTest`, ISBN distinct entre tests qui partagent la base.

**Reste à faire :** relecture et validation du tome 15.

## Tome 16 écrit : Angular et Spring Boot

**Sujet :** l'interface de la bibliothèque en Angular, puis l'API Spring Boot qui la sert (d'après Duldulao, *Spring Boot and Angular*, cité en annexe C sans reprise de contenu).

- Projet `livres/code/bibliotheque-angular`, en deux parties. Partie 1 : Angular 22.3, TypeScript 6, composants autonomes et signaux, routeur en mode hash, formulaire réactif, tests Vitest/jsdom, catalogue servi par json-server sur le port de l'API (8091), `ng serve` sur 4200.
- Partie 2 : l'API Spring Boot 4.2 / Spring Security 7 prend la place du simulateur sur 8091 ; Keycloak 26.4 (realm `bibliotheque`, 4200 et 8091 en `webOrigins`) et Oracle 21c XE ; 401 et 403 en ProblemDetail, CORS et pré-vol, jeton injecté par un intercepteur, rôles, jar qui sert l'interface et l'API depuis la même origine.
- 59 pages, sorties réelles et 10 captures Playwright ; les extraits du texte sont produits par `assemble.py` (`@@frag`).
- Points durs consignés dans `README.md` : serveurs détachés et journaux fichiers (`LOGGING_FILE_NAME` car Spring Boot 4 forke un JVM), arrêt par PID (`@argfile` de `spring-boot:run`), Keycloak non démarré par l'aide Compose si le projet tourne déjà, jar avec URL d'Oracle en environnement, code de sortie de `Get-NetTCPConnection`, captures qui démarrent `ng serve`, chemins absolus filtrés dans les sorties de `ng build` et de Vitest.

**Reste à faire :** relecture et validation du tome 16.

## Tome 18 écrit : Observabilité

**Sujet :** l'API du tome 10 observée (Actuator, métriques Micrometer/Prometheus, journaux JSON corrélés, traces OpenTelemetry vers Jaeger, Grafana provisionné), tout dans Docker Compose.

- Projet `livres/code/bibliotheque-observabilite` : Spring Boot 4.2 / Java 17 et PostgreSQL 17 (port 15432) ; six services (application, base, collecteur OpenTelemetry, Jaeger, Prometheus, Grafana). Journalisation JSON (Logstash encoder) avec `traceId`/`spanId`, spans HTTP et JDBC exportés en OTLP HTTP vers le collecteur, puis Jaeger ; histogramme HTTP pour les centiles, deux règles d'alerte (`EmpruntsRefuses`, `EmpruntsLents`), tableau de bord provisionné.
- 6 tests JUnit sans Docker ; 32 scripts de chapitre joués par `executer.py`, sorties réelles : traces à deux puis sept spans, observation métier `bibliotheque.emprunt` en erreur, cibles Prometheus `up`, alertes `firing` puis `inactive`, incident détecté, localisé et résolu.
- 43 pages ; extraits produits par `assemble.py`.
- Points durs consignés dans `README.md` : en Boot 4.2, `management.opentelemetry.tracing.export.otlp.endpoint` remplace `management.otlp.tracing.endpoint`, ignoré **sans message** ; `scrape_timeout` supérieur à `scrape_interval` fait refuser la configuration par Prometheus ; `evaluation_interval` à 1 min cache les alertes d'un atelier de 25 s (réglé à 5 s) ; JSON accentué passé en ligne à curl sous Git Bash (Windows-1252) rend un 400 ; `create-drop` recharge `data.sql` à chaque redémarrage ; extrait de buckets limité à `GET /livres` et aux comptes qui changent ; recherche Grafana sans accent (« essentiel »).

**Reste à faire :** relecture et validation du tome 18.

## Tome 19 écrit : Algorithmes, entretiens et agilité

**Sujet :** structures de données et complexité en Java 17, mesure par comptage d'opérations, huit exercices type entretien, puis Scrum/Kanban, user stories et estimation. Format sans fil rouge ; les exercices d'entretien et d'agilité sont rédigés et corrigés par raisonnement, **non exécutés** (dit au chapitre 8 et en annexe A).

- Projet `livres/code/algorithmes` : Java 17 pur, aucune dépendance à l'exécution (JUnit 5 pour les tests) ; tableau dynamique, liste chaînée, pile, file circulaire, table de hachage à chaînage séparé, arbre binaire de recherche, tas binaire, quatre tris, recherches linéaire et dichotomique, récursivité et mémoïsation, graphe par listes d'adjacence (BFS, DFS, tri topologique de Kahn, cycle).
- Mesure par `Compteur` (comparaisons, affectations, appels), pas au chronomètre : sorties reproductibles. 25 tests JUnit ; 14 scripts de chapitre joués par `executer.py`, sorties réelles dans `sorties/`.
- 56 pages ; extraits produits par `sources-algorithmes/assemble.py` (`@@cmd`, `@@file`, `@@frag`) et 20 schémas et graphiques SVG produits par `sources-algorithmes/figures.py` (`@@fig`) ; lancer `figures.py` avant d'assembler. Amendement du 8 décembre 2026 d'après le plan d'Armstrong Subero, *Codeless Data Structures and Algorithms* : carte des quatre familles de structures, parcours d'arbre, représentations d'un graphe, familles d'algorithmes, encadré sur le hasard reproductible. Le PDF de `Assets/` ne contient que le paratexte et la table des matières (corps absent) : seul son plan a servi, sans recopie.
- Points durs consignés dans `README.md` : le tri rapide à pivot dernier élément atteint 1 999 000 comparaisons sur un tableau déjà trié ; l'arbre binaire de recherche construit sur 1 000 valeurs triées atteint la hauteur 1 000 (contre 27 avec la graine 42) ; 100 clés dans 16 seaux traversent 306 maillons (α = 6,25) ; Fibonacci naïf (242 785 appels) contre mémoïsé (49 appels) pour n=25 ; la dichotomie coûte 20 comparaisons sur un million de valeurs.

**Reste à faire :** relecture et validation du tome 19.

## Tome 20 écrit : Tests avancés

**Sujet :** prouver, mesurer et contractualiser le cœur Java de la bibliothèque : JUnit 5 approfondi (paramétrés, dynamiques, extensions), doubles Mockito, propriétés jqwik avec shrinking, mutation PIT et couverture JaCoCo, architecture ArchUnit, contrats Pact avec un petit service HTTP du JDK.

- Projet `livres/code/bibliotheque-tests` : Java 17 / Maven, cœur Java pur et service HTTP `com.sun.net.httpserver`, sans base ni conteneur ; JUnit Jupiter 5.14.5, jqwik 1.10.2, Mockito 5.25.0, ArchUnit 1.5.1, Pact JVM 4.7.7, PIT 1.30.2, JaCoCo 0.8.16, Jackson 2.19.4.
- 89 tests (87 réussis, 2 ignorés volontairement), 25 fichiers de test, 16 classes principales ; 29 scripts de chapitre joués par `executer.py`, sorties réelles dans `sorties/`, contrats publiés dans `pacts/` ; quatre échecs volontaires (`-erreur`) : assertions fausses, contre-exemple jqwik, 16 violations ArchUnit, champ `auteur` manquant dans le contrat Pact.
- 54 pages ; extraits produits par `sources-tests/assemble.py` (`@@cmd`, `@@sh`, `@@out`, `@@file`, `@@frag`).
- Points durs consignés dans `README.md` : les moteurs jqwik et ArchUnit ignorent les filtres de tags de Surefire (sélection des démonstrations par `-Dtest=...`) ; graine jqwik fixe et base rangée dans `target/` ; interpolation tardive `@{jacoco.argLine}` ; score de mutation à 75 % contre force des tests à 100 % sur la suite faible ; échec Pact interaction par interaction quand un champ manque.

**Reste à faire :** relecture et validation du tome 20.

## Tome 21 écrit : Résilience et systèmes distribués

**Sujet :** rendre la bibliothèque tolérante aux pannes : Resilience4j (réessai, disjoncteur, cloison, délai), idempotence par clé, outbox transactionnelle, consommateur idempotent, Kafka de bout en bout, sagas avec compensations, tests de résilience et campagne reproductible.

- Projet `livres/code/bibliotheque-resilience` : Java 17 / Maven sans Spring ; Resilience4j 2.3.0 (`circuitbreaker`, `retry`, `bulkhead`, `timelimiter`), H2 2.3.232, client Kafka 3.9.1, Jackson 2.19.4, JUnit Jupiter 5.14.5 ; stub HTTP déterministe à six scénarios (A-001..A-006) ; Kafka 4.4.0 en KRaft par `compose.yaml`.
- 28 tests, tous verts ; 14 scripts de chapitre joués par `executer.py`, sorties réelles dans `sorties/` ; la campagne inclut un vrai courtier Kafka (topic, publication, relecture par deux groupes).
- 41 pages ; extraits produits par `sources-resilience/assemble.py` (`@@cmd`, `@@sh`, `@@out`, `@@file`, `@@frag`).
- Points durs consignés dans `README.md` : payload d'outbox construit après l'insertion (identifiant réel) et rollback sur `RuntimeException` ; composition manuelle des politiques faute de `Decorators` dans les modules retenus ; contraintes de délais du producteur Kafka ; `MSYS_NO_PATHCONV=1` sous Git Bash ; UTF-8 forcé par `.mvn/jvm.config` ; compteur de réessais logique ; `Bilan.restants` sur toutes les lignes non publiées.

**Reste à faire :** relecture et validation du tome 21.

## Tome 22 écrit : DDD et architecture hexagonale

**Sujet :** refactoriser le cœur de la bibliothèque en DDD tactique et architecture hexagonale : value objects, agrégats, services et événements de domaine, ports d'entrée et de sortie, adaptateurs mémoire/JDBC/HTTP, composition root, règles ArchUnit ; sans Spring.

- Projet `livres/code/bibliotheque-ddd` : Java 17 / Maven, H2 2.3.232, Jackson 2.19.4, JUnit Jupiter 5.14.5, ArchUnit 1.5.1 ; 53 fichiers Java de production, 8 fichiers de test, 34 tests ; le service anémique du tome 20 est conservé dans `avant` pour comparer.
- Dix chapitres ; 26 scripts joués par `executer.py`, sorties réelles dans `sorties/` ; campagne mémoire et campagne JDBC avec les mêmes décisions ; serveur HTTP JSON.
- 45 pages ; 4 schémas SVG produits par `sources-ddd/figures.py` et extraits par `sources-ddd/assemble.py` (`@@cmd`, `@@sh`, `@@out`, `@@file`, `@@frag`, `@@fig`).
- Points durs consignés dans `README.md` : cycle `adaptateurs → configuration → adaptateurs` révélé par ArchUnit et corrigé en déplaçant `Demo` à la racine ; verrou `SELECT ... FOR UPDATE` et transaction dans l'adaptateur JDBC ; événements publiés après le commit ; records de réponse HTTP pour éviter `{"valeur": ...}` ; adaptateur mémoire non thread-safe ; sorties de campagne forcées en UTF-8 (`PYTHONIOENCODING`).

**Reste à faire :** relecture et validation du tome 22.

## Tome 23 écrit : Spring avancé

**Sujet :** instrumenter la bibliothèque Spring Boot sans réécrire le métier : AOP et proxys, transactions et propagation, cache Redis et invalidation après commit, planification et verrou distribué, Spring Batch idempotent, Actuator.

- Projet `livres/code/bibliotheque-spring-avance` : Spring Boot 4.2 / Java 17, Spring Batch 6.1, H2 2.5, Redis 7.0.0 par `compose.yaml` (port 6380, base logique 1), JUnit 5, Testcontainers 2.0.5 ; 41 fichiers Java de production, 7 de test, 19 tests ; horloge fixe au 20 décembre 2026.
- Dix chapitres ; 23 scripts joués par `executer.py`, 23 sorties réelles dans `sorties/` (le dernier script en compte 22 avant de s'écrire lui-même) ; la campagne repart d'une base et d'un Redis vides, puis vérifie deux lectures pour une lecture base, l'invalidation après commit, l'unique propriétaire du verrou et deux exécutions Batch (2 puis 0 écritures).
- 57 pages ; 7 schémas SVG produits par `sources-spring-avance/figures.py` et extraits par `sources-spring-avance/assemble.py` (`@@cmd`, `@@sh`, `@@out`, `@@file`, `@@frag`, `@@fig`).
- Points durs consignés dans `README.md` : `ResourcelessJobRepository` par défaut en Boot 4 (historique Batch vide sans `spring-boot-batch-jdbc`), `run.id` nécessaire pour relancer un job, file d'attente Lettuce qui rend les assertions de cache non déterministes sans attente, auto-invocation qui contourne proxy/aspect/transaction/cache, `AFTER_COMMIT` pour ne pas évincer sur rollback, verrou Redis libéré par comparaison de jeton en Lua, `shutdown` Actuator ouvert pour l'atelier seulement, avertissement CDS masqué par `-Xshare:off`.

**Reste à faire :** relecture et validation du tome 23.

## Tome 24 écrit : Performance JVM

**Sujet :** mesurer la bibliothèque avant de l'optimiser, puis verrouiller les gains : JMH, allocation et GC, JFR, async-profiler, Gatling, index de recherche et budget de performance.

- Projet `livres/code/bibliotheque-performance` : Java 17, JMH 1.37, JUnit 5, Gatling 3.13.5, serveur HTTP du JDK sur 127.0.0.1:8098 ; catalogue déterministe de 20 000 livres ; 10 classes de production, 3 de test, 7 tests ; Docker Desktop seulement pour async-profiler (`eclipse-temurin:17-jdk`).
- Dix chapitres ; 17 scripts joués par `executer.py`, 17 sorties réelles dans `sorties/` (le dernier script en compte 16 avant de s'écrire lui-même) ; la campagne nettoie `sorties/` et les mesures précédentes, prépare async-profiler, construit `target/benchmarks.jar`, démarre le serveur, exécute les chapitres et l'arrête dans un `finally`.
- Mesures réelles : JMH ISBN 122,310 µs → 0,0075 µs (16 359×), titre 8 692 µs → 17,081 µs (509×), StringBuilder 22 699 → 504 825 ops/s (22×) ; allocation de titre 19 888 389 → 32 560 octets/op (611×) ; JFR 97 échantillons CPU dont 99 % dans `ChargeCpu.calcul`, allocations 1 012,9 Mio dont 98,2 % de `byte[]` ; async-profiler 904 échantillons CPU (`libmSin` 50,4 %, `calcul` 30,0 %, `libmCos` 18,5 %) et 856 allocations `byte[]` ; Gatling 400 requêtes, moyenne 17 → 3 ms, p95 25 → 5 ms, p99 49 → 6 ms ; GC : Serial 0,59 s et 24,5 ms cumulés, Parallel 0,65 s, G1 0,67 s, G1 20 ms 0,68 s ; budget 8/8, puis 7/8 avec code de sortie 1 quand `--p95-max 1` force l'échec.
- 54 pages ; 8 schémas SVG produits par `sources-performance/figures.py` et extraits par `sources-performance/assemble.py` ; sorties, durée et défauts de reproductibilité (échantillons, centiles, PIDs JFR) sont dits dans le texte.
- Points durs consignés dans `README.md` : `mvn` n'est pas exécutable directement par `subprocess` sous Windows (passer par Git Bash) ; `MSYS_NO_PATHCONV=1` doit être limité aux commandes Docker, sous peine de casser `MAVEN_HOME` ; `target/profils` doit exister avant async-profiler ; JMH doit consommer ses résultats ; JFR s'arrête à la frame Java, async-profiler descend dans les fonctions natives ; un p95 Gatling ne se déduit pas d'une moyenne ; un objectif `MaxGCPauseMillis` n'est pas une garantie ; le comptage des sorties s'exclut lui-même.

**Reste à faire :** relecture et validation du tome 24.

## Tome 25 écrit : Conception d'API

**Sujet :** exposer le même catalogue de quatre façons, puis prouver que les contrats ne cassent pas : OpenAPI et springdoc, HATEOAS, versionnement par URI/en-tête/type de média, erreurs RFC 9457, GraphQL, gRPC, comparaison de spécifications et porte de contrat.

- Projet `livres/code/bibliotheque-api` : Java 17, Spring Boot 4.2, springdoc-openapi 3.2.1, Spring GraphQL 2.1, gRPC 1.72 / protobuf 3.25, openapi-diff 2.1.7 ; catalogue en mémoire de 60 livres ; 14 classes de production, 7 de test, 30 tests ; HTTP sur 8092, gRPC sur 9092.
- Dix chapitres ; 26 scripts joués par `executer.py`, 26 sorties réelles dans `sorties/` (le dernier script en compte 25 avant de s'écrire lui-même) ; la campagne nettoie `sorties/`, télécharge openapi-diff si besoin, construit le jar, démarre le serveur, exécute les scripts et l'arrête dans un `finally`.
- Résultats réels : 3 groupes OpenAPI (v1, v2, négocié), collection HAL `_embedded.livres` avec 30 pages de 2, trois voies de versionnement comparées, en-têtes `Deprecation`/`Sunset`/`Link`, 3 erreurs RFC 9457 et un 415 produit par Spring, requête et mutation GraphQL, `BadFaithIntrospection` sur la requête naïve, appels gRPC unaire et flux serveur, v1→v2 `incompatible`, évolution `compatible`, rupture avec code 1, porte à 5/5.
- 48 pages ; 7 schémas SVG produits par `sources-api/figures.py` et extraits par `sources-api/assemble.py` (`@@cmd`, `@@sh`, `@@out`, `@@file`, `@@frag`, `@@fig`).
- Points durs consignés dans `README.md` : `mvn` n'est pas exécutable directement par `subprocess` sous Windows (passer par `cmd /c` ou Git Bash) ; le `bash` trouvé par défaut est le relais WSL, il faut le Git Bash complet ; sans `LANG=C.UTF-8`, un `echo` accentué écrit en cp1252 ; Spring GraphQL refuse une introspection qui demande `fields` deux fois (`BadFaithIntrospection`) ; `openapi-diff --state` ne renvoie pas de code d'échec, il faut `--fail-on-incompatible` ; l'outil ne signale pas la suppression d'une propriété de schéma ; `@Order(HIGHEST_PRECEDENCE)` est nécessaire pour que l'avis Problem Details passe avant celui de Boot ; les liens HATEOAS doivent être relatifs ; un test qui ajoute un livre exige `@DirtiesContext`.

**Reste à faire :** relecture et validation du tome 25.

## Tome 26 écrit : Bases de données avancées

**Sujet :** comprendre ce que les moteurs font vraiment quand le catalogue grossit : plans d'exécution et index PostgreSQL, statistiques et coûts, pagination stable, partitionnement Oracle, cache Redis, recherche Elasticsearch, cohérence des copies et porte de vérification.

- Projet `livres/code/bibliotheque-bases` : Java 17, Maven, Lettuce 7.8, Jackson 2.19 ; PostgreSQL 17, Oracle XE 21c, Redis 7.0 et Elasticsearch 8.17 en Docker Compose ; 13 classes de production, 4 de test, 16 tests ; ports 17432, 1523, 16381 et 17200.
- Dix chapitres ; 29 scripts joués par `executer.py`, 29 sorties réelles dans `sorties/` ; la campagne descend les volumes, remonte les quatre moteurs, construit le jar, charge 200 000 livres dans PostgreSQL et Elasticsearch et 48 000 emprunts dans Oracle, exécute les scripts dans l'ordre, puis arrête les conteneurs.
- Résultats réels : un Seq Scan examine 200 000 lignes, un Index Scan en lit 20 ; `OFFSET 180000` lit 889 pages contre 4 en keyset ; le N+1 prend 83–100 ms contre 1,3–13,7 ms en une requête ; Oracle répond `PARTITION RANGE SINGLE` avec `Pstart=Pstop=3` ; le cache Redis touche 4 fois et manque 2 fois ; Elasticsearch ramène 666 documents pour « mer nuit » et un seul, l'ISBN 42, pour « bout de la nuit » ; la porte finale passe 6/6.
- 56 pages ; 7 schémas SVG produits par `sources-bases/figures.py` et extraits par `sources-bases/assemble.py` (`@@cmd`, `@@sh`, `@@out`, `@@file`, `@@frag`, `@@fig`) ; toutes les sorties affichées proviennent de `sorties/`.
- Points durs consignés dans `README.md` : `pg_stat_user_tables` ne porte pas les compteurs de blocs, il faut joindre `pg_statio_user_tables` ; les tableaux `anyarray` de `pg_stats` se lisent après cast explicite ; `SPLIT PARTITION` échoue en ORA-14020 sans attribut physique et l'archive par `EXCHANGE PARTITION` exige une DDL identique, identité comprise (ORA-14097) ; `TTL` compte comme un hit Redis ; sans `track_total_hits`, Elasticsearch plafonne le total à 10 000 ; un `OFFSET` profond ne se répare pas avec un index, il faut un curseur.

**Reste à faire :** relecture et validation du tome 26.

## Tome 27 écrit : Cloud avec LocalStack

**Sujet :** utiliser les services cloud AWS sans compte ni facture : S3 versionné et URL présignées, SQS standard, FIFO et lettre morte, DynamoDB avec clé composite, index, verrou optimiste et transactions, Lambda java17 déclenchée par une file, IAM, puis une chaîne S3 → SQS → Lambda → DynamoDB idempotente et une porte de vérification.

- Projet `livres/code/bibliotheque-cloud` : Java 17, Maven, AWS SDK for Java v2 (BOM 2.25.60), LocalStack 4.9.2 en Docker Compose (S3, SQS, DynamoDB, Lambda, IAM, STS, CloudWatch Logs) ; endpoint `http://127.0.0.1:4566`, région `eu-west-3`, compte `000000000000`, identifiants `test`/`test` ; 15 tests.
- Dix chapitres ; 29 scripts joués par `executer.py`, 29 sorties réelles dans `sorties/` ; la campagne descend le volume LocalStack, remonte le banc, attend les sept services, construit le jar, exécute les scripts dans l'ordre, puis arrête les conteneurs.
- Résultats réels : 5 versions du livre 42 ; URL présignée à 60 s répond 200, à 5 s répond 200 puis 403 après expiration ; 60 livres, 5 Fantasy, l'index 2018 ramène 1 fiche ; doublon refusé et ménage ; rejeu de version refusé ; transaction annulée sans écriture partielle ; visibilité SQS `1 · 0 · 1` ; lettre morte après deux échecs et rejeu manuel ; Lambda Active `java17` 1024 Mo avec déclencheur SQS batch 1 ; rôle et utilisateur IAM sans action `*` ; chaîne E-900 `RETOURNE`, `traitements=1`, rejeu journalisé « deja traite E-900 » ; porte finale 6/6.
- 59 pages ; 7 schémas SVG produits par `sources-cloud/figures.py` et extraits par `sources-cloud/assemble.py` (`@@cmd`, `@@sh`, `@@out`, `@@file`, `@@frag`, `@@fig`) ; toutes les sorties affichées proviennent de `sorties/`.
- Points durs consignés : sans `S3_SKIP_SIGNATURE_VALIDATION: "0"`, LocalStack accepte les URL présignées expirées ou falsifiées (HTTP 200) ; `aws` doit être appelé dans le conteneur (`awslocal`) ; le zip Lambda place le jar sous `lib/` ; l'image Lambda doit joindre l'hôte par `host.docker.internal` ; LocalStack Community ne fait pas respecter IAM (la structure des politiques est vérifiée, pas l'effet) ; un `TestEvent` S3 reste visible dans la file `depots-file` et le livre l'explique ; `cmd /c mvn` sous Git Bash.

**Reste à faire :** relecture et validation du tome 27.

## Tome 28 écrit : Kubernetes avancé

**Sujet :** empaqueter la bibliothèque dans un chart Helm et l'exploiter sur un cluster kind : sondes et ressources, RBAC au moindre privilège, Ingress et TLS, HPA avec metrics-server, Jobs et CronJobs, rolling update et PDB, ConfigMap et Secret avec checksums, test Helm, puis une pile complète et une porte de vérification.

- Projet `livres/code/bibliotheque-k8s` : Java 17, Maven, service HTTP du JDK (aucun framework, aucune base), kind 0.33.0 (Kubernetes 1.37.0), kubectl 1.36.1, Helm 4.3.3, ingress-nginx et metrics-server installés par Helm ; 11 tests.
- Dix chapitres ; 30 scripts joués par `executer.py`, 30 sorties réelles dans `sorties/` ; la campagne recrée le cluster, construit l'image, la charge dans kind, exécute les scripts dans l'ordre, puis laisse le cluster en place pour les reprises.
- Résultats réels : readiness retirée de l'EndpointSlice (`ready=false`) puis rendue ; redémarrage de liveness avec code 143 (SIGTERM) ; RBAC `yes/yes/no` et deux refus `403` ; Ingress `200` avec le Host et `404` sans ; certificat d'atelier et HTTPS ; HPA passé de 1 à 4 réplicas avec une mesure à 491 % de la requête pour une cible de 60 % ; Job d'export réussi, Job d'échec après deux tentatives, CronJob suspendu déclenché à la main ; rolling update de 3 Pods, PDB `ALLOWED DISRUPTIONS 2`, rollback Helm vers la version 1.0 ; ConfigMap 2.0 et jeton `jeton-2` après rollouts par checksum ; `helm test` réussi ; porte finale 6/6 ; nettoyage du namespace.
- 69 pages ; 9 schémas SVG produits par `sources-k8s/figures.py` et extraits par `sources-k8s/assemble.py` (`@@cmd`, `@@sh`, `@@out`, `@@file`, `@@frag`, `@@fig`) ; toutes les sorties affichées proviennent de `sorties/`.
- Points durs consignés : `MSYS_NO_PATHCONV=1` casse le classpath de Maven (classworlds) ; une readiness en échec ferme le Service alors que le processus vit encore ; `kubectl auth can-i` sort en code 1 sur « no » et interrompt `set -e` ; les Pods de test et de Job ne doivent pas porter les labels du Deployment, sinon le HPA signale `missing request for cpu` ; Helm et le HPA se disputent `spec.replicas` (reprise avec `--force-conflicts`) ; `.dockerignore` ne doit pas exclure `target/` ; le contrôleur Ingress met quelques secondes à charger une règle (premier `404` trompeur) ; OpenSSL natif n'écrit pas dans `/tmp` quand la conversion MSYS est désactivée ; une virgule dans `--set` doit être échappée ; un Pod en cours d'arrêt répond encore avec l'ancienne version ; `kubectl logs job/...` choisit la première tentative, pas la dernière.

**Reste à faire :** relecture et validation du tome 28.

## Tome 29 écrit : Qualité et dette technique

**Sujet :** mesurer une version historique abîmée, la refactoriser sous tests, puis verrouiller la qualité par une porte.

- Projet `livres/code/bibliotheque-qualite` : Java 17 / Maven ; `avant` (2 classes) et `propre` (9 classes) ; Checkstyle 10.17.0, SpotBugs 4.8.6.6, PMD 7.7.0 avec CPD, JaCoCo 0.8.12, SonarQube 9.9.8 (`lts-community`) dans `compose.yaml` (trois volumes, port 9000) ; scripts `qualite/resume.py`, `qualite/sonar.py`, `qualite/revue.py`.
- Dix chapitres ; 30 scripts joués par `executer.py`, 30 sorties réelles dans `sorties/` ; la campagne démarre SonarQube, analyse les deux projets, évalue la porte, puis supprime le conteneur et les volumes.
- Résultats réels : 55 violations Checkstyle, 16 défauts SpotBugs, 9 violations PMD et 1 duplication CPD sur `avant` ; 42 défauts SonarQube, 360 minutes de dette, couverture 74,7 %, duplication 3,4 %, porte `ERROR` ; zéro partout sur `propre`, couverture JaCoCo 96,3 % (105/109 lignes, 91,3 % de branches), SonarQube 94,8 %, porte `OK`.
- 58 pages ; 11 schémas SVG produits par `sources-qualite/figures.py` et extraits par `sources-qualite/assemble.py` (`@@cmd`, `@@sh`, `@@out`, `@@file`, `@@frag`, `@@fig`) ; toutes les sorties affichées proviennent de `sorties/`.
- Points durs consignés : `attendre` doit ignorer les tâches antérieures (`--depuis`) ; jeton SonarQube en Basic et `branch=main` ; `qualitygates/create` copie les conditions par défaut ; `DM_CONVERT_CASE` et `Locale.ROOT` ; l'exclusion de `avant` relève du périmètre (le total global vaut 80,8 %, tout juste au-dessus du seuil) ; le test d'équivalence des étiquettes prouve la suppression de la duplication.

**Reste à faire :** relecture et validation du tome 29.

## Tome 30 écrit : Maven et Gradle avancés

**Sujet :** décrire le même projet en six modules avec Maven et Gradle, fixer les versions par BOM, adapter le build par profil, produire un jar exécutable, publier des métadonnées et les vérifier avec deux consommateurs indépendants.

- Projet `livres/code/bibliotheque-build` : Java 17 ; six modules (bom, domaine, règles, application, cli, integration), un parent agrégateur Maven, un build Gradle avec wrapper 9.5.0, projets nommés et catalogue `libs.versions.toml` ; enforcer 3.5.0, compiler 3.13.0, Surefire/Failsafe 3.5.2, jar 3.4.2, shade 3.6.0, JaCoCo 0.8.12, JUnit 5.11.4 ; deux consommateurs (`consommateur`, `consommateur-gradle`) et un exemple historique de convergence.
- Dix chapitres ; 30 scripts joués par `executer.py`, 30 sorties réelles dans `sorties/` ; la campagne construit avec les deux outils, publie, puis consomme depuis les deux dépôts locaux.
- Résultats réels : 34 tests (32 unitaires, 2 IT) ; couverture JaCoCo 96,1 % (122/127) ; jars reproductibles par outil (Maven `8a4974…bd382`, Gradle `d1b5e0…3db`) ; jar ombragé 693 640 octets et 459 entrées (413 commons-lang3) contre 6 012 octets et 14 entrées pour l'original ; profil dev/prod visible dans la bannière ; 5 POM publiés ; consommateurs Maven (0,45 EUR) et Gradle (0,30 EUR) verts ; conflit de convergence commons-lang3 3.17.0 / 3.14.0 reproduit puis corrigé.
- 61 pages ; 10 schémas SVG produits par `sources-build/figures.py` et extraits par `sources-build/assemble.py` (`@@cmd`, `@@sh`, `@@out`, `@@file`, `@@frag`, `@@fig`) ; toutes les sorties affichées proviennent de `sorties/`.
- Points durs consignés : un BOM importé n'est pas un amont de `-am` ; les noms de projets Gradle doivent être explicites pour publier `bibliotheque-*` ; `cleanTest` est nécessaire pour qu'un consommateur Gradle exécute réellement son test ; `dependencyConvergence` révèle la version transitive ; la reproductibilité se compare par outil, pas entre Maven et Gradle.

**Reste à faire :** relecture et validation du tome 30.

## Tome 31 écrit : Flutter et Dart

**Sujet :** construire l'application mobile de la bibliothèque (catalogue, fiche, recherche, emprunts, notifications) en Flutter et Dart 3, la prouver par des tests et un build web réellement servi, puis la lancer sur un émulateur Android contre l'API Spring du tome 15 protégée par Keycloak.

- Projet `livres/code/bibliotheque-flutter` : Flutter 3.50.2, Dart 3.14.2, Material 3 par `package:material_ui` 1.13.0, `http`, `flutter_lints` 5.0.0 ; quatre couches (`domaine`, `donnees`, `etat`, `ui`), trois `ChangeNotifier`, navigation à trois onglets, API de démonstration Dart sur le port 8093 (12 livres, 4 prêts, recherche sans accent, 201/409, `/admin/reset`), une fiche JSON en ligne de commande et un adaptateur Keycloak (`AuthKeycloak`) pour l'API Spring réelle.
- Version « avant » de 75 lignes, mesurée : 10 avertissements `flutter analyze`, code de sortie 1, aucun dossier `test/` ; version propre : analyse sans problème, 7 tests d'interface dans la reprise, 47 tests au total.
- Onze chapitres ; 39 scripts joués par `executer.py`, 39 sorties réelles dans `sorties/` ; la campagne démarre l'API et le service web, compile, teste, capture, sert le build, puis installe l'APK sur l'émulateur et rejoue les tests Maven de l'API sécurisée.
- Résultats réels : `dart format` 36 fichiers et 0 modifié ; `flutter analyze` 0 problème ; 47 tests réussis ; couverture 584/659 lignes (88,6 %) sur 20 fichiers ; build web release 41 Mo et `main.dart.js` de 2 683 778 octets ; index servi en 2 169 octets ; 7 captures Playwright (catalogue, fiche, recherche, emprunt, emprunts, alertes, retour) et 6 captures Android (erreur 401, catalogue, fiches Germinal et Candide, emprunts, alertes), dont 9 dans le livre.
- Étude réelle Android et serveur : émulateur Android 16 (API 36, AVD `demo36`), `adb reverse` sur 8090 et 8180, APK debug de 183 135 832 octets ; jeton Keycloak de 1 027 caractères et rôle `ADHERENT` ; l'API répond 200 avec un jeton émis pour `localhost` et 401 avec un jeton émis pour `127.0.0.1` ; catalogue réel de cinq livres, Germinal indisponible, 17 jours de retard, 8,50 € de pénalités et deux notifications ; les 29 tests Maven de l'API passent, dont le test Keycloak par Testcontainers.
- 74 pages ; 10 schémas SVG produits (8 insérés) et extraits par `sources-flutter/assemble.py` (`@@cmd`, `@@sh`, `@@out`, `@@file`, `@@frag`, `@@fig`, `@@img`) ; toutes les sorties affichées proviennent de `sorties/`.
- Points durs consignés : `material.dart` déprécié au profit de `material_ui` ; sans `ACTIVER_SEMANTIQUE`, le canvas Flutter web est invisible pour Playwright ; l'URL de l'API est figée à la compilation par `String.fromEnvironment` ; un double clic provoque un 409, donc le bouton est désactivé avant l'appel ; `BuildContext` après `await` exige `mounted` ; `Timer.periodic` doit être annulé dans `dispose` ; la couverture compte des lignes exécutées, pas des branches ni des assertions ; `localhost` et `127.0.0.1` produisent deux émetteurs JWT et un 401 ; un champ de réponse ajouté au record de requête casse Jackson 3 quand le booléen primitif manque, d'où le record `LivreReponse` séparé ; la cible Windows de bureau n'a pas été mesurée (Visual Studio absent), le téléphone physique non plus.

**Reste à faire :** relecture et validation du tome 31.

## Tome 32 écrit : Design Patterns en Java

**Sujet :** refactoriser la bibliothèque en Java 17 pur pour montrer dix design patterns là où un besoin réel les convoque, avec une version « avant » et une version « propre » couverte par des tests.

- Projet `livres/code/bibliotheque-patterns` : Maven, JUnit 5.11.4, JaCoCo 0.8.12, exec-maven-plugin 3.5.0 ; paquets `avant`, `domaine`, `pret`, `creation`, `adaptateur`, `notification`, `evenements`, `commandes`, `validation`, `facade` ; `Demo` à onze commandes et `Donnees` à dates fixes.
- Dix chapitres plus trois annexes : service procédural, stratégie, builder, fabrique, adaptateur, décorateur, observateur, commande, état, chaîne et façade ; corrigés, aide-mémoire et provenance.
- 58 tests, tous verts ; 25 scripts joués par `executer.py`, sorties réelles dans `sorties/` ; 10 schémas SVG ; 52 pages ; 58 fichiers Java de production et 12 classes de test.
- Résultats réels : `mvn verify` passe, porte JaCoCo franchie ; couverture 485/553 lignes (87,7 %), 89/136 branches (65,4 %), 51 entrées analysées, `Demo` exclu ; compilation de 61 classes.
- Points durs consignés : `Emprunt.resume()` affichait `EtatEnCours@...` au lieu du nom ; `RappelRetard` lisait `LocalDate.now()` et a reçu la date en paramètre ; le service legacy stocke des lignes brutes pour que l'adaptateur ignore une ligne corrompue ; une annulation restaure l'objet mais pas les messages déjà envoyés.

**Reste à faire :** relecture et validation du tome 32.

## Suite proposée après le tome 32 (10 décembre 2026, à arbitrer)

Établie par recherche dans les 33 sources assemblées (`livres/*.md`), dans le code (`livres/code/**/*.java`) et dans le PDF du hors-série Java EE ; les nombres entre parenthèses sont des occurrences. Rien n'est lancé tant que le lecteur n'a pas choisi explicitement.

### Trous d'apprentissage vérifiés

- **Concurrence** : enseignée seulement au tome 1 ; des pools de threads servent d'outil dans le code des tomes 20, 21, 22, 24 et 28 sans être enseignés ; `CompletableFuture` (2, tome 11) ; les threads virtuels sont présentés au tome 1 mais absents de tout fichier Java.
- **Microservices** : rien sur Spring Cloud, passerelle, configuration centralisée, découverte de services. Des échanges entre services existent (tome 21 en HTTP avec Resilience4j, tome 25 en gRPC, tome 11 par Kafka), mais aucun appel synchrone d'un service Spring à un autre avec `RestClient` ou OpenFeign, ni propagation du jeton JWT (0).
- **Migrations de schéma** : Flyway/Liquibase jamais utilisés (seulement cités au tome 2) ; les tomes génèrent le schéma (`create-drop`, `drop-and-create`) ou lancent des scripts SQL à la main (tomes 4 et 13).
- **Outillage de sécurité** : le tome 15 a un chapitre OWASP (Top 10, injection, configuration, en-têtes) ; manquent ZAP, dependency-check, SBOM, Trivy (0).
- **Jakarta EE sur serveur d'applications** : Jakarta REST et CDI (tome 2) et Jakarta Faces (tome 7) sont enseignés ; le hors-série Java EE (23 pages : WildFly, `.war`/`.ear`, JAX-RS, CDI, JPA, transactions gérées par le conteneur) suit le plan d'un article, **sans projet dans `livres/code` ni sorties réelles** ; Servlet et EJB ne sont pratiqués nulle part.
- **Fonctionnalités applicatives** : pas d'envoi réel de mail (seulement évoqué aux tomes 21 et 32), pas d'upload de fichier, pas d'internationalisation, pas de WebSocket/SSE (0) ; un seul export (Job JSON du tome 28).
- **Réactif côté serveur** (WebFlux, Reactor, Mutiny) : 0 ; RxJS seulement côté Angular.
- **Java au-delà du 17** : nouveautés de Java 21 présentées au tome 1 (22), jamais exécutées ; modules `module-info` (0) ; génériques bornés `? extends` / `? super` (2).
- **Livraison** : pas de GitHub Actions (0), alors que le dépôt est sur GitHub ; pas de canary ni blue-green (0), le tome 28 s'arrête au rolling update.
- **Architecture et alternatives** : CQRS, event sourcing, Spring Modulith, RabbitMQ, MongoDB, React (0).
- **Débogage avancé** : le tome 0 (chapitre 6) enseigne point d'arrêt et pas à pas ; manquent le débogage à distance d'une JVM ou d'un conteneur et la lecture méthodique d'une pile d'appels.
- **Carrière** : aucune préparation aux certifications (1Z0-829, Spring Professional, Terraform Associate, CKAD). 18 tomes finissent par un projet de synthèse et plusieurs s'enchaînent (tomes 16 et 31 sur l'API des tomes 10 et 15), mais aucun dépôt final n'assemble front, API, sécurité, observabilité, CI et Kubernetes.

### Nouveaux tomes proposés (ordre recommandé)

1. **Tome 33. Java concurrent** : partir d'un service d'emprunts séquentiel qui perd des mises à jour et attend inutilement ; threads et pools, verrous/atomiques/immuabilité, collections concurrentes, `CompletableFuture`, Fork/Join et flux parallèles ; tests déterministes (barrières et compteurs plutôt que chronomètres), diagnostic (thread dump, JFR), arrêt propre. Java 17 ; threads virtuels en perspective, sauf dérogation pour un JDK 21/25.
2. **Tome 34. Microservices** : la bibliothèque découpée en services ; passerelle, configuration centralisée, appels synchrones (`RestClient` ou OpenFeign) avec propagation du JWT, résilience entre services ; Flyway si les tomes 5 et 10 ne l'ont pas reçu entre-temps.
3. **Tome 35. Outillage de sécurité** : prolonge le chapitre OWASP du tome 15 ; ZAP sur l'API, vulnérabilités des dépendances, SBOM, scan d'image, secrets.
4. **Hors-série Java EE mis au niveau** : projet `livres/code/bibliotheque-javaee` exécuté sur WildFly (Servlet, Jakarta REST, CDI, JPA, transactions gérées par le conteneur, déploiement `.war`), sorties réelles.
5. **Projet final** : un dépôt unique qui assemble front, API, sécurité, observabilité, CI et Kubernetes ; README de portfolio et préparation aux entretiens et aux certifications.

### Compléments proposés dans les tomes existants

Chaque complément suit la méthode : code, tests exécutés, sorties réelles, réassemblage, nouveau PDF ; le tome repasse « à valider ».

| Priorité | Tome | À ajouter |
|---|---|---|
| essentiel | 1 Core Java | `enum` (0 dans le tome), `StringBuilder` et chaînes (0), fichiers avec `Files` (2), lecture d'une pile d'appels |
| essentiel | 10 Spring Boot | Flyway (0), springdoc/OpenAPI (0, n'arrive qu'au tome 25), `Pageable` (2), appel d'une API externe avec `RestClient` (0) |
| essentiel | 5 JPA | migrations Flyway ou Liquibase (0), cache de second niveau (0) |
| essentiel | 2 Quarkus | REST Client (0), OpenAPI et Swagger UI (0), Flyway réellement utilisé |
| essentiel | 15 Sécurité | CORS (0 dans le tome), hachage des mots de passe avec BCrypt (0 dans la série), limitation de débit (1) |
| important | 6 Docker | build multi-étapes (0), scan d'image Trivy (0) |
| important | 9 CI | GitHub Actions (0), contrôle de qualité dans le pipeline (0) |
| important | 0 Git | `cherry-pick` (0), `bisect` (0), `stash` (1) |
| important | 20 Tests | Testcontainers (0 dans le tome), WireMock (0) |
| important | 4 SQL | `MERGE` (0) |
| important | 11 Kafka | schéma des messages et son évolution (Avro, Schema Registry : 1) |
| important | 24 Performance | thread dump, heap dump, diagnostic d'un `OutOfMemoryError` (`jstack` : 0) |
| utile | 14 Linux | pare-feu `ufw`/`nftables` (0), `logrotate` (0) |
| utile | 28 Kubernetes | canary (0), Kustomize (1) |
| utile | 7 PrimeFaces | `p:fileUpload` (0) |
| utile | 12 Spring AI | MCP (0) |

Commencer par les tomes 1, 10 et 5 : `enum`, pile d'appels et Flyway sont attendus d'un junior dès le premier entretien.

**Décision :** attendre l'accord du lecteur sur l'ordre (nouveaux tomes, compléments, ou corrections des défauts relevés) avant d'écrire quoi que ce soit.

## Feuille de route des tomes 17 à 32 (décidée le 7 décembre 2026, complétée)

Ordre proposé, ajustable ; un tome reste terminé (tests exécutés, texte, PDF, compte rendu) avant le suivant.

**Fondations et consolidation**

- **17. Réseaux informatiques** — IP, ports, DNS, TCP/UDP, HTTP/1.1 et HTTP/2, TLS et certificats, proxys, sockets Java, diagnostic (`ip`, `ss`, `dig`, `curl`, `openssl`, `tcpdump`) sur les machines Linux du tome 14 ; source Julien Launay, *Les réseaux informatiques par la pratique* (`Assets/Les_réseaux_informatiques_par_la_pratique.pdf`), citée en annexe C.
- **18. Observabilité** — **écrit** : Actuator et Micrometer, journaux JSON, OpenTelemetry, Prometheus, Grafana, traces HTTP → JDBC sur PostgreSQL ; tout en Docker.
- **19. Algorithmes, entretiens techniques et agilité** — **écrit** : structures et complexité en Java, opérations comptées plutôt que chronométrées, exercices type entretien, Scrum/Kanban, user stories, estimation ; format sans projet fil rouge, exercices rédigés (non exécutés, et dits comme tels).
- **20. Tests avancés** — **écrit** : JUnit 5 approfondi (d'après Catalin Tudose, *JUnit in Action*, 3e édition), mutation (PIT), property-based (jqwik), ArchUnit, contrats (Pact), sur la bibliothèque.
- **21. Résilience et systèmes distribués** — **écrit** : Resilience4j (circuit breaker, retry, bulkhead, time limiter), idempotence, outbox transactionnelle, consommateur idempotent, sagas et compensations ; prolonge Kafka (tome 11).

**Architecture et performance**

- **22. DDD et architecture hexagonale** — **écrit** : domaine, agrégats, value objects, événements, ports/adaptateurs ; refactorisation de la bibliothèque, vérifiée par ArchUnit ; lien avec Merise et UML.
- **23. Spring avancé** — **écrit** : AOP et proxys, transactions et propagation, cache Redis, invalidation après commit, planification et verrou distribué, Spring Batch idempotent, Actuator.
- **24. Performance JVM** — **écrit** : JMH, JFR, async-profiler, Gatling, comparaison de collecteurs GC et budget de performance ; mesures réelles.
- **25. Conception d'API** — **écrit** : OpenAPI/springdoc, versioning, HATEOAS, gRPC et GraphQL ; contrats et compatibilité.

**Données, cloud et delivery**

- **26. Bases avancées** — **écrit** : plans d'exécution et index, statistiques et coûts, pagination, partitionnement Oracle, cache Redis, recherche Elasticsearch, cohérence des copies.
- **27. Cloud avec LocalStack** — **écrit** : S3 versionné et URL présignées, SQS standard/FIFO et lettre morte, DynamoDB clé composite/index/verrou/transactions, Lambda java17 déclenchée par SQS, IAM, chaîne S3 → SQS → Lambda → DynamoDB idempotente ; aucun compte AWS.
- **28. Kubernetes avancé** — **écrit** : Helm, RBAC, ingress, autoscaling, sondes, jobs ; prolonge le tome 6.
- **29. Qualité et dette technique** — **écrit** : Checkstyle, SpotBugs, PMD/CPD, JaCoCo, SonarQube 9.9, refactoring guidé, revue et porte de qualité sur la bibliothèque.
- **30. Maven et Gradle avancés** — **écrit** : multi-modules, BOM et convergence, profils et reproductibilité, tests unitaires et d'intégration, jar exécutable, publication et consommateurs.

**Ouverture mobile**

- **31. Flutter et Dart** — **écrit** : une application mobile de la bibliothèque (catalogue, emprunts, notifications) en Flutter 3.50 et Dart 3.14 ; client HTTP sur l'API de démonstration au contrat du tome 10, version « avant » mesurée puis reprise, 47 tests et build web piloté par Playwright, puis APK Android sur émulateur contre l'API Spring et Keycloak du tome 15. Source ENI (`Assets/eni flutter application mobile avec dart.pdf`) citée en annexe C sans reprise de contenu.
- **32. Design Patterns en Java** — **écrit** : dix patrons (stratégie, builder, fabrique, adaptateur, décorateur, observateur, commande, état, chaîne, façade) introduits par un besoin du fil rouge, version « avant » puis refactorisation testée ; 58 tests, JaCoCo 87,7 % des lignes, 10 schémas et 52 pages.

Le cloud AWS réel n'est pas retenu : LocalStack permet de l'enseigner sans compte payant ni déploiement distant, conformément à la règle des sorties réelles.

**Placement des sources (décidé le 7 décembre 2026)** : *Les réseaux informatiques par la pratique* (Launay) donne un **tome numéroté** (17), car la compétence sert ensuite à l'observabilité, à Kubernetes et à la sécurité. *JUnit in Action* (Tudose) est **fondu dans le tome 20** (chapitres JUnit 5 approfondi, puis PIT, jqwik, ArchUnit, Pact), sans hors-série dédié. Un hors-série reste réservé aux ouvrages transverses ou compagnons (Java EE, Claude Code).

## Méthode de travail (ne pas s'en écarter)

- **Un tome à la fois**, avec un compte rendu **« vérifié / non vérifié »**, puis validation avant le suivant.
- **Tout résultat imprimé est une sortie réelle** : les tests et les commandes ont été exécutés, `sorties/` les contient. On ne recopie jamais un résultat à la main.
- Exemples toujours sur le **fil rouge « bibliothèque »** ; **Java 17** ; texte en **français**.
- Texte : marqueurs remplacés par `sources-<tome>/assemble.py` ; préférer `@@frag` à `@@file` ; schémas SVG générés par `figures.py` et insérés par `@@fig` (voir le tome 19) ; environ 5 pages par chapitre, 40 à 60 pages au total.
- Les ouvrages de `Assets/` servent de plan et de référence : **ne jamais recopier** textes, exemples ni jeux de données ; les citer en annexe C.
- **Aucun secret** dans le dépôt (clé d'API, mot de passe, état Terraform) ; les ignorer (`.gitignore`).
- Commit : `Tome N <sujet> : <ce qui a été exécuté>, texte et PDF ; README et sommaire`, puis `git push origin main`.

## Installer le poste

Prérequis :

- JDK 17 et Maven 3.9 ;
- Node.js 26 (interface du tome 16) ;
- Flutter 3.50 / Dart 3.14 pour le tome 31 ; les chapitres 0 à 9 passent par le build web servi localement et piloté par Playwright, le chapitre 10 exige en plus Docker Desktop, Java 17, l'API Spring du tome 15 avec Keycloak et Oracle, et un émulateur Android (SDK 36, AVD `demo36`) ; Visual Studio reste absent, la cible Windows n'est pas mesurée ;
- Wireshark (facultatif) pour le tome 17 ;
- Python 3.12 : `pip install markdown pygments pypdf pypdfium2 pillow numpy playwright` (plus `python -m playwright install msedge` pour les captures des tomes 16 et 31) ;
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
