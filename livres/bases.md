% Bases de données avancées : plans, index, partitions, cache et recherche
<style>
/* propre au tome Bases de données avancées : étiquette « Résultat » et sorties longues */
p.res { break-after: avoid; margin: 5px 0 2px; font-size: 7.5pt; font-weight: 600; color: #6b7280; text-transform: uppercase; letter-spacing: .06em; }
p.res + .hl { break-inside: avoid; }
.hl pre { font-size: 8.0pt; line-height: 1.28; overflow-wrap: anywhere; }
p.res + .hl pre { font-size: 7.0pt; line-height: 1.22; }
p code, li code { overflow-wrap: anywhere; }
td code { overflow-wrap: anywhere; }
table { break-inside: avoid; }
figure.schema { margin: 2mm 0 4mm; }
</style>
<section class="cover">
  <div class="kicker">Livre pour débutants · TP · exercices · projets</div>
  <div class="t">Bases de données<br>avancées</div>
  <div class="s">Plans d'exécution, index, partitionnement,<br>cache Redis et recherche Elasticsearch</div>
  <div class="rule"></div>
  <div class="m">Java 17 · PostgreSQL 17 · Oracle XE 21c · Redis 7 · Elasticsearch 8<br>Docker Compose, EXPLAIN, partition pruning, cache-aside, search_after</div>
</section>

<section class="front" style="page-break-before: always" markdown="1">

## Mode d'emploi

Ce livre est le vingt-sixième de la série. Il reprend le fil rouge de la bibliothèque — un catalogue, des auteurs, des genres, des emprunts — et le confronte à ce qui arrive dès que les volumes grossissent : les requêtes ralentissent, les index se multiplient, les copies divergent. Le sujet n'est pas « installer une base » : c'est **comprendre ce que le moteur fait vraiment**, puis choisir les structures qui rendent le service tenable.

Quatre moteurs travaillent ensemble. PostgreSQL est la source de vérité : c'est lui qui décide, qui contraint, qui survit aux pannes. Oracle montre le partitionnement sur une table d'emprunts. Redis sert de cache et de structures d'index. Elasticsearch porte la recherche plein texte. Les chapitres suivent cet ordre, puis se rejoignent sur la question la plus difficile : comment garder les copies cohérentes avec la source.

Chaque chapitre suit le plan de la série : **Objectifs**, **En clair**, explications, **Piège**, **TP guidé**, **Exercices**, **À retenir**. Les corrigés sont en **annexe A**, un aide-mémoire en **annexe B**, les sources en **annexe C**.

<div class="box clair" markdown="1">
Des résultats exécutés, pas des captures d'écran

Toutes les sorties marquées **Résultat** viennent de `code/bibliotheque-bases` et ont été produites par `executer.py` sur la machine de l'auteur. Les plans PostgreSQL, les plans Oracle, les compteurs Redis, les réponses Elasticsearch et les six contrôles de la porte ont réellement été obtenus. Les ports sont fixés (17432 pour PostgreSQL, 1523 pour Oracle, 16381 pour Redis, 17200 pour Elasticsearch) pour que la campagne soit reproductible ; les durées affichées varient d'une machine à l'autre.
</div>

<div class="box clair" markdown="1">
Ce qu'il faut avoir

Java 17, Maven, Git Bash sous Windows, Python 3 et Docker avec Compose. Le premier lancement télécharge les images PostgreSQL 17, Redis 7, Elasticsearch 8.17 et Oracle XE 21c — plusieurs gigaoctets — puis les dépendances Maven. Comptez 8 Go de mémoire libre : Elasticsearch prend 1 Go, Oracle davantage, et les quatre moteurs tournent en même temps.
</div>

## Sommaire

<div class="toc">
<p class="tp-part">Observer</p>
<p><span class="n">1</span>Le banc d'essai : quatre moteurs, un catalogue</p>
<p><span class="n">2</span>Lire un plan PostgreSQL</p>
<p><span class="n">3</span>Choisir ses index</p>
<p><span class="n">4</span>Statistiques et coûts</p>
<p><span class="n">5</span>Requêtes à l'échelle</p>
<p class="tp-part">Répartir et copier</p>
<p><span class="n">6</span>Partitionner sous Oracle</p>
<p><span class="n">7</span>Redis : cache et structures</p>
<p><span class="n">8</span>Elasticsearch : indexer et chercher</p>
<p class="tp-part">Tenir ensemble</p>
<p><span class="n">9</span>La cohérence des copies</p>
<p><span class="n">10</span>Bilan et porte de vérification</p>
<p class="tp-part">Annexes</p>
<p><span class="n">A</span>Corrigés des exercices</p>
<p><span class="n">B</span>Aide-mémoire</p>
<p><span class="n">C</span>Sources</p>
</div>

# Le banc d'essai : quatre moteurs, un catalogue {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer la source de vérité de ses copies ;
- comprendre le rôle de PostgreSQL, Oracle, Redis et Elasticsearch dans l'atelier ;
- lancer les quatre moteurs et charger 200 000 livres ;
- lire un premier plan d'exécution et savoir ce qu'il prouve.
</div>

## Un moteur ne suffit pas

Une base relationnelle sait garantir une écriture, un ordre, une contrainte. Elle sait aussi lire une ligne par sa clé, parcourir un index, agréger. Ce qu'elle fait moins bien : répondre en quelques millisecondes à une recherche « tous les livres qui parlent de la mer et de la nuit » sur 200 000 résumés, ou servir la même fiche des millions de fois par jour sans toucher au disque.

Ce n'est pas une fatalité technique, c'est un partage des rôles. On garde une **source de vérité** — ici PostgreSQL — et on ajoute des **copies spécialisées** : un cache pour les lectures répétées, un index de recherche pour le plein texte, un partitionnement pour les gros historiques. Chaque copie répond vite à une question précise, et accepte d'être reconstruite depuis la source.

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="380" viewBox="0 0 780 380" role="img">
<defs>
<marker id="ba-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ba-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ba-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ba-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ba-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ba-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ba-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="380.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Quatre moteurs, quatre rôles</text><rect x="30.0" y="60.0" width="190.0" height="92.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.8"/><text x="125.0" y="84.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">PostgreSQL 17</text><text x="125.0" y="104.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">source de vérité</text><text x="125.0" y="122.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">200 000 livres</text><text x="125.0" y="140.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">plans, index, coûts</text><rect x="295.0" y="60.0" width="190.0" height="92.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.8"/><text x="390.0" y="84.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#2f7ed8" font-weight="700" text-anchor="middle">ServiceCatalogue</text><text x="390.0" y="104.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">lit la base ou le cache</text><text x="390.0" y="122.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">invalide, réindexe</text><text x="390.0" y="140.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">resynchronise</text><rect x="560.0" y="60.0" width="190.0" height="92.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.8"/><text x="655.0" y="84.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#d9472b" font-weight="700" text-anchor="middle">Redis 7</text><text x="655.0" y="104.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">cache des fiches</text><text x="655.0" y="122.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">hash, zset, set</text><text x="655.0" y="140.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">TTL 300 s</text><line x1="220.0" y1="92.0" x2="295.0" y2="92.0" stroke="#0f3a5f" stroke-width="2" marker-end="url(#ba-a)"/><text x="258.0" y="84.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#0f3a5f" font-weight="400" text-anchor="middle">lit</text><line x1="295.0" y1="124.0" x2="220.0" y2="124.0" stroke="#0f3a5f" stroke-width="2" marker-end="url(#ba-a)"/><text x="258.0" y="140.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#0f3a5f" font-weight="400" text-anchor="middle">écrit</text><line x1="485.0" y1="92.0" x2="560.0" y2="92.0" stroke="#d9472b" stroke-width="2" stroke-dasharray="5 3" marker-end="url(#ba-r)"/><text x="522.0" y="84.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#d9472b" font-weight="400" text-anchor="middle">cache</text><rect x="30.0" y="210.0" width="190.0" height="92.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.8"/><text x="125.0" y="234.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#7b4bb3" font-weight="700" text-anchor="middle">Oracle XE 21c</text><text x="125.0" y="254.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">atelier de partitionnement</text><text x="125.0" y="272.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">48 000 emprunts</text><text x="125.0" y="290.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">par année, Pstart/Pstop</text><rect x="560.0" y="210.0" width="190.0" height="92.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/><text x="655.0" y="234.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">Elasticsearch 8</text><text x="655.0" y="254.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">index de recherche</text><text x="655.0" y="272.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">200 000 documents</text><text x="655.0" y="290.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">analyseur français</text><line x1="485.0" y1="124.0" x2="560.0" y2="210.0" stroke="#2e9b4f" stroke-width="2" stroke-dasharray="5 3" marker-end="url(#ba-g)"/><text x="522.0" y="185.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#2e9b4f" font-weight="400" text-anchor="middle">indexe</text><line x1="220.0" y1="254.0" x2="295.0" y2="152.0" stroke="#7b4bb3" stroke-width="1.6" stroke-dasharray="4 4" marker-end="url(#ba-p)"/><text x="258.0" y="220.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#7b4bb3" font-weight="400" text-anchor="middle">compare</text><text x="390.0" y="342.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#0f3a5f" font-weight="600" text-anchor="middle">PostgreSQL décide ; Redis et Elasticsearch recopient ;</text><text x="390.0" y="360.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#0f3a5f" font-weight="600" text-anchor="middle">Oracle reste un laboratoire séparé pour le partitionnement.</text>
</svg>
<figcaption>PostgreSQL décide ; Redis et Elasticsearch recopient ; Oracle reste un laboratoire séparé pour le partitionnement.</figcaption>
</figure>
</figure>

Le tableau suivant fixe le vocabulaire du livre.

| Moteur | Version | Rôle | Ce qu'on y prouve |
|---|---|---|---|
| PostgreSQL | 17 | source de vérité | plans, index, statistiques, pagination |
| Oracle | XE 21c | atelier de partitionnement | élagage, index local et global |
| Redis | 7 | cache et structures | lecture traversante, TTL, hit/miss |
| Elasticsearch | 8.17 | index de recherche | mapping, analyseur, score, agrégations |

Les quatre tournent dans le même fichier `compose.yaml`, avec des ports décalés pour ne pas gêner les autres tomes de la série. Rien n'est installé sur le poste : tout vit dans des conteneurs, et `docker compose down -v` remet l'atelier à zéro.

<div class="box clair" markdown="1">
En clair

Une source de vérité est le seul endroit dont on accepte qu'il fasse autorité. Si PostgreSQL dit qu'un titre vaut « La mer au bout de la nuit », alors c'est vrai — même si Redis affiche autre chose pendant quelques secondes. Les copies ont le droit d'être en retard ; elles n'ont pas le droit de décider.
</div>

## Le catalogue et son générateur

Le catalogue est fabriqué, pas téléchargé. Un générateur construit 200 000 livres déterministes : huit genres, quarante auteurs, des titres composés, un ISBN calculé (`978` suivi de dix chiffres). L'indice 42 reçoit un titre imposé, « La mer au bout de la nuit », qui servira de repère dans tous les chapitres.

Le modèle tient en un enregistrement Java, volontairement plat : c'est la même fiche qui sera écrite en base, sérialisée en JSON, posée dans Redis et indexée dans Elasticsearch.

```java
public record Livre(String isbn, String titre, String auteur, String genre, int annee,
                    boolean disponible, String resume, int emprunts, LocalDateTime creeLe) {

    public static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");
```

La date de création est calculée seconde par seconde à partir du 1er janvier 2026. Deux conséquences : l'ordre des ISBN et l'ordre des dates coïncident presque, ce qui rend la pagination par curseur démonstrative ; et les résultats sont reproductibles, ce qui est la condition pour qu'un livre imprimé reste vrai.

Les adresses des quatre moteurs sont centralisées dans une classe `Config`, surchargeable par l'environnement. C'est ce qui permet de changer un port sans recompiler.

```java
public static String postgres() {
    return valeur("PG_URL", "jdbc:postgresql://127.0.0.1:17432/bibliotheque");
}

public static String postgresUtilisateur() {
    return valeur("PG_USER", "bibliotheque");
}

public static String postgresMotDePasse() {
    return valeur("PG_PASSWORD", "bibliotheque");
}

public static String oracle() {
    return valeur("ORACLE_URL", "jdbc:oracle:thin:@//127.0.0.1:1523/XEPDB1");
}

public static String oracleUtilisateur() {
    return valeur("ORACLE_USER", "bases");
}

public static String oracleMotDePasse() {
    return valeur("ORACLE_PASSWORD", "bases");
}

public static String redis() {
    return valeur("REDIS_URL", "redis://127.0.0.1:16381");
}

public static String elastic() {
    return valeur("ES_URL", "http://127.0.0.1:17200");
}
```

## Démarrer et vérifier les versions

La campagne commence par un `docker compose up -d --wait` : Compose attend que les quatre healthchecks passent. Oracle est le plus lent — il initialise une base complète —, Elasticsearch négocie son cluster, PostgreSQL et Redis répondent presque tout de suite.

```bash
docker compose ps --format '{{.Service}} {{.Status}}'

psql_q -c "SHOW server_version;"
redis_q INFO server | tr -d '\r' | grep -E '^redis_version'
es_q "$ES_URL/" | python -c "
import json, sys
d = json.load(sys.stdin)
print('elasticsearch', d['version']['number'], '-', d['tagline'])
"
oracle_q <<'SQL'
SET LINESIZE 120 PAGESIZE 100 FEEDBACK OFF
SELECT banner FROM v$version WHERE ROWNUM = 1;
SQL
```

<p class="res">Résultat</p>

```text
elasticsearch Up 29 seconds (healthy)
oracle Up 28 seconds (healthy)
postgres Up 29 seconds (healthy)
redis Up 29 seconds (healthy)
 server_version 
----------------
 17.12
(1 row)

redis_version:7.0.0
elasticsearch 8.17.0 - You Know, for Search

BANNER
--------------------------------------------------------------------------------
Oracle Database 21c Express Edition Release 21.0.0.0.0 - Production
```

Le script interroge chaque moteur avec son propre client : `psql`, `redis-cli`, `curl` et `sqlplus`. C'est volontaire : on ne vérifie pas un moteur avec la couche d'abstraction d'un autre. Les versions affichées sont celles qui expliquent les plans du livre ; un lecteur sur PostgreSQL 16 ou Oracle 19c retrouvera les mêmes principes, mais pas nécessairement les mêmes coûts.

## Charger 200 000 livres

Le chargement de PostgreSQL passe par `COPY`, pas par 200 000 `INSERT`. Le générateur écrit un CSV, `CopyManager` l'envoie au serveur, puis un `ANALYZE` recalcule les statistiques. C'est le geste le plus rapide pour peupler une table ; il est aussi celui qui rend les plans crédibles, parce que le planificateur connaît enfin la distribution réelle.

```java
public long charger(int nombre) throws Exception {
    try (Statement s = connexion.createStatement()) {
        for (String instruction : SCHEMA.split(";")) {
            if (!instruction.isBlank()) {
                s.execute(instruction);
            }
        }
    }
    Path csv = Path.of("target", "livres.csv");
    Files.createDirectories(csv.getParent());
    try (BufferedWriter out = Files.newBufferedWriter(csv, StandardCharsets.UTF_8)) {
        for (Livre livre : Generateur.livres(nombre)) {
            out.write(ligneCsv(livre));
            out.newLine();
        }
    }
    CopyManager copie = connexion.unwrap(PGConnection.class).getCopyAPI();
    try (BufferedReader in = Files.newBufferedReader(csv, StandardCharsets.UTF_8)) {
        copie.copyIn("COPY livres FROM STDIN WITH (FORMAT csv, ENCODING 'UTF8')", in);
    }
    try (Statement s = connexion.createStatement()) {
        s.execute("ANALYZE livres");
    }
    return compter();
}
```

La table ne contient qu'une clé primaire : `livres_pkey`, un index B-tree sur `isbn`. Tous les autres index des chapitres suivants seront créés à la main, un par un, pour qu'on puisse comparer les plans avant et après. Un chargement qui créerait dix index d'avance priverait le livre de sa démonstration.

Oracle reçoit 48 000 emprunts dans une table partitionnée par année ; Elasticsearch reçoit les 200 000 livres par lots de 2 000 via `_bulk`. Le script de chargement vérifie ensuite les quatre compteurs.

```bash
echo "== Chargement de PostgreSQL : 200000 livres"
atelier charger-postgres 200000
echo "== Chargement d'Oracle : 48000 emprunts"
atelier charger-oracle 48000
echo "== Indexation Elasticsearch"
atelier indexer-elastic 2000
redis_q flushdb >/dev/null
echo "== Verification des quatre moteurs"
psql_q -c "SELECT count(*) AS livres FROM livres;"
psql_q -c "
SELECT pg_size_pretty(pg_relation_size('livres')) AS table,
       pg_size_pretty(pg_indexes_size('livres')) AS index,
       pg_size_pretty(pg_total_relation_size('livres')) AS total;"

redis_q DBSIZE | tr -d '\r' | sed 's/^/redis cles : /'
es_q "$ES_URL/livres/_count" | python -c "
import json, sys
print('elastic documents :', json.load(sys.stdin)['count'])
"
oracle_q <<'SQL'
SET LINESIZE 120 PAGESIZE 100 FEEDBACK OFF
SELECT count(*) AS emprunts FROM emprunts;
SQL
```

<p class="res">Résultat</p>

```text
== Chargement de PostgreSQL : 200000 livres
postgres : 200000 livres charges
== Chargement d'Oracle : 48000 emprunts
oracle   : 48000 emprunts charges
== Indexation Elasticsearch
elastic  : 200000 documents indexes
== Verification des quatre moteurs
 livres 
--------
 200000
(1 row)

 table |  index  | total 
-------+---------+-------
 43 MB | 6184 kB | 49 MB
(1 row)

redis cles : 0
elastic documents : 200000

  EMPRUNTS
----------
     48000
```

Le résultat montre l'asymétrie des volumes : 200 000 livres côté PostgreSQL et Elasticsearch, 48 000 emprunts côté Oracle, zéro clé côté Redis. Redis est vide au départ, et c'est normal : un cache se remplit à l'usage.

<div class="box piege" markdown="1">
Piège — croire que la copie est la base

Si Elasticsearch tombe, le catalogue reste lisible dans PostgreSQL. Si Redis perd ses clés, la première lecture suivante repart de la base. Si, en revanche, PostgreSQL disparaît, aucune copie ne peut le remplacer : on peut chercher, mais on ne peut plus garantir qu'un titre est le bon. C'est cette asymétrie qui définit la source de vérité.
</div>

## Un premier plan

Un plan d'exécution est la recette que le planificateur a choisie. `EXPLAIN` la montre sans exécuter ; `EXPLAIN ANALYZE` l'exécute et ajoute les mesures réelles ; `BUFFERS` ajoute les pages lues ou trouvées en mémoire.

```bash
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT * FROM livres WHERE isbn = '9780000000042';"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT count(*) FROM livres;"
```

<p class="res">Résultat</p>

```text
                                                      QUERY PLAN                                                      
----------------------------------------------------------------------------------------------------------------------
 Index Scan using livres_pkey on livres  (cost=0.42..8.44 rows=1 width=183) (actual time=0.018..0.018 rows=1 loops=1)
   Index Cond: ((isbn)::text = '9780000000042'::text)
   Buffers: shared hit=4
 Planning:
   Buffers: shared hit=118
 Planning Time: 0.618 ms
 Execution Time: 0.045 ms
(7 rows)

                                                              QUERY PLAN                                                               
---------------------------------------------------------------------------------------------------------------------------------------
 Finalize Aggregate  (cost=7489.88..7489.89 rows=1 width=8) (actual time=29.526..33.319 rows=1 loops=1)
   Buffers: shared hit=5448
   ->  Gather  (cost=7489.67..7489.88 rows=2 width=8) (actual time=29.160..33.303 rows=3 loops=1)
         Workers Planned: 2
         Workers Launched: 2
         Buffers: shared hit=5448
         ->  Partial Aggregate  (cost=6489.67..6489.68 rows=1 width=8) (actual time=23.097..23.099 rows=1 loops=3)
               Buffers: shared hit=5448
               ->  Parallel Seq Scan on livres  (cost=0.00..6281.33 rows=83333 width=0) (actual time=0.014..19.069 rows=66667 loops=3)
                     Buffers: shared hit=5448
 Planning:
   Buffers: shared hit=61
 Planning Time: 0.594 ms
 Execution Time: 33.531 ms
(14 rows)
```

Deux plans, deux gestes. La lecture par ISBN utilise `livres_pkey` : le B-tree descend directement à la bonne feuille, puis va chercher la ligne. Le `count(*)` n'a besoin d'aucune colonne : PostgreSQL peut parcourir l'index seul, en lecture d'index, sans toucher à la table. Ce n'est pas une optimisation magique, c'est la conséquence de ce que la requête demande.

<div class="box clair" markdown="1">
En clair

Un plan se lit de l'intérieur vers l'extérieur, et de bas en haut : les nœuds du bas produisent les lignes, ceux du haut les combinent, les trient ou les limitent. `cost=0.00..4.85` n'est pas un temps : c'est une unité abstraite. Seul `ANALYZE` donne des millisecondes et des lignes réelles.
</div>

## TP guidé

1. Lancez `docker compose up -d --wait`, puis `docker compose ps`. Vérifiez que les quatre services sont `healthy`.
2. Exécutez `python executer.py` : la campagne recharge les volumes, construit le jar, puis joue les chapitres dans l'ordre. Chaque sortie est écrite dans `sorties/chNN/`.
3. Ouvrez `sorties/ch01/03-premier-plan.txt`. Repérez le nœud `Index Scan` et le nœud `Index Only Scan` ; notez lequel touche la table.
4. Modifiez le port de Redis dans `compose.yaml` et dans `Config`, relancez, et constatez que les scripts échouent tant que les deux ne sont pas d'accord.

## Exercices

1. Pourquoi le chargement fait-il un `ANALYZE` explicite après le `COPY` ?
2. Le script de chargement affiche `redis cles : 0`. Que faudrait-il faire pour que ce nombre soit non nul, et pourquoi n'est-ce pas fait ici ?
3. Si Elasticsearch répond mais que PostgreSQL est arrêté, quelles commandes de l'atelier continuent de fonctionner ?

## À retenir

- Une source de vérité décide ; les copies accélèrent et peuvent être reconstruites.
- PostgreSQL porte la vérité, Oracle le laboratoire de partitions, Redis le cache, Elasticsearch la recherche.
- `COPY` + `ANALYZE` est le chemin rapide pour charger et rendre les statistiques crédibles.
- Un plan se lit en arbre, du bas vers le haut ; les coûts ne sont pas des durées.
- `EXPLAIN ANALYZE` exécute vraiment : ne le lancez pas à l'aveugle sur une écriture.

# Lire un plan PostgreSQL {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- distinguer `EXPLAIN`, `EXPLAIN ANALYZE` et `BUFFERS` ;
- reconnaître un parcours séquentiel, un parcours d'index et un parcours bitmap ;
- interpréter les pages lues (`shared read`) et trouvées en mémoire (`shared hit`) ;
- savoir quand un plan mesuré contredit une intuition.
</div>

## Trois commandes, trois niveaux de preuve

`EXPLAIN` répond à « comment le planificateur compte s'y prendre ». `EXPLAIN ANALYZE` répond à « comment il s'y est pris, et combien de lignes sont vraiment sorties ». `BUFFERS` ajoute le detail des pages. Les trois ensemble forment la seule preuve acceptable quand on discute d'une requête lente.

```bash
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT * FROM livres WHERE titre = 'La mer au bout de la nuit';"
```

<p class="res">Résultat</p>

```text
                                                     QUERY PLAN                                                      
---------------------------------------------------------------------------------------------------------------------
 Gather  (cost=1000.00..7495.37 rows=57 width=183) (actual time=0.396..15.664 rows=1 loops=1)
   Workers Planned: 2
   Workers Launched: 2
   Buffers: shared hit=5448
   ->  Parallel Seq Scan on livres  (cost=0.00..6489.67 rows=24 width=183) (actual time=3.511..7.455 rows=0 loops=3)
         Filter: (titre = 'La mer au bout de la nuit'::text)
         Rows Removed by Filter: 66666
         Buffers: shared hit=5448
 Planning:
   Buffers: shared hit=114
 Planning Time: 0.822 ms
 Execution Time: 15.748 ms
(12 rows)
```

Sans index sur `titre`, la seule façon de trouver un titre est de lire toutes les lignes : `Seq Scan`. Le filtre `titre = ...` est appliqué ligne par ligne. Le plan est honnête : il annonce 200 000 lignes examinées pour en garder une.

Créons maintenant l'index sur `titre`, puis relançons exactement la même requête.

```bash
psql_q -c "CREATE INDEX idx_livres_titre ON livres (titre);"
psql_q -c "ANALYZE livres;"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT * FROM livres WHERE titre = 'La mer au bout de la nuit';"
```

<p class="res">Résultat</p>

```text
                                                        QUERY PLAN                                                        
--------------------------------------------------------------------------------------------------------------------------
 Bitmap Heap Scan on livres  (cost=4.86..216.08 rows=57 width=183) (actual time=0.062..0.063 rows=1 loops=1)
   Recheck Cond: (titre = 'La mer au bout de la nuit'::text)
   Heap Blocks: exact=1
   Buffers: shared hit=1 read=3
   ->  Bitmap Index Scan on idx_livres_titre  (cost=0.00..4.85 rows=57 width=0) (actual time=0.048..0.049 rows=1 loops=1)
         Index Cond: (titre = 'La mer au bout de la nuit'::text)
         Buffers: shared read=3
 Planning:
   Buffers: shared hit=142 read=1
 Planning Time: 1.691 ms
 Execution Time: 0.200 ms
(11 rows)
```

Le plan a changé : le `Seq Scan` a laissé place à un `Bitmap Index Scan` suivi d'un `Bitmap Heap Scan`. PostgreSQL lit l'index, construit une carte des pages à visiter, puis va chercher les lignes par page. Avec une seule page à lire, un `Index Scan` simple serait tout aussi valable : le planificateur bascule entre les deux formes selon le cache et le coût estimé. Ce qui compte ici, c'est que le parcours complet a disparu.

<div class="box clair" markdown="1">
En clair

Un même couple requête/index peut produire plusieurs plans selon l'état du cache, la sélectivité réelle et les statistiques. Ce n'est pas de l'instabilité : c'est le planificateur qui s'adapte. Un plan n'est pas « le bon » dans l'absolu ; il est bon pour un état donné.
</div>

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="430" viewBox="0 0 780 430" role="img">
<defs>
<marker id="pl-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="pl-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="pl-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="pl-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="pl-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="pl-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="pl-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="430.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Lire un plan : le chemin compte plus que le coût</text><text x="195.0" y="62.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#d9472b" font-weight="700" text-anchor="middle">Seq Scan</text><text x="585.0" y="62.0" font-family="Segoe UI, Arial, sans-serif" font-size="12" fill="#2e9b4f" font-weight="700" text-anchor="middle">Index Scan</text><rect x="30.0" y="78.0" width="330.0" height="300.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.4"/><rect x="50.0" y="98.0" width="290.0" height="44.0" rx="8" fill="#e6eef6" stroke="#8a96a3" stroke-width="1.2"/><text x="195.0" y="125.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="middle">Limit  (rows=20)</text><rect x="70.0" y="158.0" width="250.0" height="44.0" rx="8" fill="#e6eef6" stroke="#8a96a3" stroke-width="1.2"/><text x="195.0" y="185.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="middle">Sort  (annee DESC)</text><rect x="60.0" y="218.0" width="270.0" height="80.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.6"/><text x="195.0" y="242.0" font-family="Consolas, 'Courier New', monospace" font-size="10.5" fill="#d9472b" font-weight="700" text-anchor="middle">Seq Scan on livres</text><text x="195.0" y="262.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">rows=200 000 estimées</text><text x="195.0" y="280.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">toutes les pages lues</text><text x="195.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#d9472b" font-weight="400" text-anchor="middle">shared read élevé</text><text x="195.0" y="348.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">le tri intervient après</text><rect x="420.0" y="78.0" width="330.0" height="300.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.4"/><rect x="440.0" y="98.0" width="290.0" height="44.0" rx="8" fill="#e6eef6" stroke="#8a96a3" stroke-width="1.2"/><text x="585.0" y="125.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="middle">Limit  (rows=20)</text><rect x="440.0" y="158.0" width="290.0" height="44.0" rx="8" fill="#e6eef6" stroke="#8a96a3" stroke-width="1.2"/><text x="585.0" y="185.0" font-family="Consolas, 'Courier New', monospace" font-size="10" fill="#1f2328" font-weight="400" text-anchor="middle">Index Scan</text><rect x="430.0" y="218.0" width="310.0" height="80.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="585.0" y="242.0" font-family="Consolas, 'Courier New', monospace" font-size="10.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">idx_livres_genre_annee</text><text x="585.0" y="262.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">ordre déjà fourni</text><text x="585.0" y="280.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">20 lignes lues + heap</text><text x="585.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#2e9b4f" font-weight="400" text-anchor="middle">shared hit majoritaire</text><text x="585.0" y="348.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">pas de tri</text><text x="390.0" y="400.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#0f3a5f" font-weight="600" text-anchor="middle">EXPLAIN (ANALYZE, BUFFERS) ajoute les lignes réelles, le temps et les pages.</text><text x="390.0" y="418.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">Un coût estimé bas ne prouve rien : l'ANALYZE, lui, a mesuré.</text>
</svg>
<figcaption>Deux chemins pour la même question : tout lire et trier, ou descendre par l'index et lire vingt lignes.</figcaption>
</figure>
</figure>

## Les buffers : où sont les pages ?

`EXPLAIN (ANALYZE, BUFFERS)` ajoute une ligne `Buffers` à chaque nœud. `shared hit` compte les pages trouvées dans le cache partagé, `shared read` celles qui ont dû être lues sur le disque, `shared written` celles qui ont été écrites. C'est la mesure la plus proche du coût réel d'entrées-sorties.

```bash
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT * FROM livres WHERE titre = 'La mer au bout de la nuit';"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT * FROM livres WHERE titre = 'La mer au bout de la nuit';"
psql_q -c "
SELECT s.relname, s.seq_scan, s.idx_scan, i.heap_blks_read, i.heap_blks_hit
FROM pg_stat_user_tables s JOIN pg_statio_user_tables i USING (relid)
WHERE s.relname = 'livres';"
```

<p class="res">Résultat</p>

```text
                                                        QUERY PLAN                                                        
--------------------------------------------------------------------------------------------------------------------------
 Bitmap Heap Scan on livres  (cost=4.86..216.08 rows=57 width=183) (actual time=0.011..0.011 rows=1 loops=1)
   Recheck Cond: (titre = 'La mer au bout de la nuit'::text)
   Heap Blocks: exact=1
   Buffers: shared hit=4
   ->  Bitmap Index Scan on idx_livres_titre  (cost=0.00..4.85 rows=57 width=0) (actual time=0.005..0.005 rows=1 loops=1)
         Index Cond: (titre = 'La mer au bout de la nuit'::text)
         Buffers: shared hit=3
 Planning:
   Buffers: shared hit=131
 Planning Time: 0.544 ms
 Execution Time: 0.063 ms
(11 rows)

                                                        QUERY PLAN                                                        
--------------------------------------------------------------------------------------------------------------------------
 Bitmap Heap Scan on livres  (cost=4.86..216.08 rows=57 width=183) (actual time=0.013..0.014 rows=1 loops=1)
   Recheck Cond: (titre = 'La mer au bout de la nuit'::text)
   Heap Blocks: exact=1
   Buffers: shared hit=4
   ->  Bitmap Index Scan on idx_livres_titre  (cost=0.00..4.85 rows=57 width=0) (actual time=0.006..0.007 rows=1 loops=1)
         Index Cond: (titre = 'La mer au bout de la nuit'::text)
         Buffers: shared hit=3
 Planning:
   Buffers: shared hit=131
 Planning Time: 0.681 ms
 Execution Time: 0.082 ms
(11 rows)

 relname | seq_scan | idx_scan | heap_blks_read | heap_blks_hit 
---------+----------+----------+----------------+---------------
 livres  |       15 |      108 |           6545 |         53839
(1 row)
```

Les deux premiers plans montrent un `Bitmap Heap Scan` avec `Heap Blocks: exact=1` : une seule page de table est nécessaire, parce que l'index a filtré les lignes avant d'aller au heap. Le troisième résultat interroge les vues système : `pg_stat_user_tables` pour les compteurs d'appels, `pg_statio_user_tables` pour les pages. Les deux vues se joignent par `relid`.

Le nombre de `seq_scan` et de `idx_scan` n'est pas un score. Une requête qui fait un parcours séquentiel peut être parfaitement légitime — un rapport qui lit 80 % de la table, par exemple. La question n'est jamais « y a-t-il un Seq Scan ? », mais « combien de pages, et pour combien de lignes utiles ? ».

<div class="box piege" markdown="1">
Piège — comparer des temps sans cache froid

Deux exécutions successives ne mesurent pas la même chose : la première paie les lectures disque, la seconde trouve les pages en mémoire. Pour comparer honnêtement, fixez l'état du cache (`DISCARD ALL` ne le vide pas, `pg_prewarm` peut le remplir), ou comparez les `Buffers` plutôt que les millisecondes. Et ne lancez jamais `EXPLAIN ANALYZE` sur un `DELETE` ou un `UPDATE` sans transaction que vous pouvez annuler.
</div>

## TP guidé

1. Supprimez `idx_livres_titre`, relancez la requête, puis recréez l'index. Comparez les nœuds et les buffers.
2. Remplacez `EXPLAIN (ANALYZE, BUFFERS)` par `EXPLAIN (ANALYZE, BUFFERS, FORMAT JSON)` et repérez `Actual Rows`, `Actual Total Time`, `Shared Hit Blocks`.
3. Cherchez une requête de l'atelier qui reste en `Seq Scan` malgré un index, et expliquez pourquoi (sélectivité, taille de table, coût).
4. Provoquez un `Bitmap Heap Scan` sur une plage de dates, puis un `Index Scan` sur une valeur unique. Notez la différence de buffers.

## Exercices

1. Que signifie `Heap Fetches: 0` sur un `Index Only Scan` ?
2. Une requête affiche `rows=1` estimé et `actual rows=12000`. Quelle statistique est probablement périmée ?
3. Pourquoi `shared hit=4` peut-il être plus lent que `shared read=4` sur une autre machine ?
4. Dans quel cas un `Seq Scan` est-il le meilleur plan possible ?

## À retenir

- `EXPLAIN` estime, `EXPLAIN ANALYZE` mesure, `BUFFERS` explique les entrées-sorties.
- Un plan se lit du bas vers le haut ; les nœuds internes transforment les lignes.
- `Bitmap Heap Scan` = index puis pages ; `Index Scan` = descente puis lignes une à une.
- Les buffers comptent plus que les millisecondes quand on compare deux plans.
- Un `Seq Scan` n'est pas une faute : c'est parfois le chemin le moins cher.

# Choisir ses index {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- comprendre l'ordre des colonnes dans un index composite ;
- utiliser un index partiel et un index couvrant (`INCLUDE`) ;
- indexer une expression sans créer de colonne calculée ;
- reconnaître le coût d'un index sur les écritures.
</div>

## L'ordre des colonnes décide

Un index B-tree sur `(a, b)` trie d'abord par `a`, puis par `b`. Il sert une requête qui filtre sur `a`, ou sur `a` et `b`, ou qui trie par `a` puis `b`. Il ne sert pas une requête qui filtre seulement sur `b`. C'est la règle du préfixe, et elle explique la plupart des index « qui ne servent à rien ».

```bash
psql_q -c "DROP INDEX IF EXISTS idx_livres_genre_annee; DROP INDEX IF EXISTS idx_livres_annee_genre;"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT isbn, titre, annee FROM livres WHERE genre = 'Policier' ORDER BY annee DESC LIMIT 20;"
psql_q -c "CREATE INDEX idx_livres_annee_genre ON livres (annee, genre);"
psql_q -c "ANALYZE livres;"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT isbn, titre, annee FROM livres WHERE genre = 'Policier' ORDER BY annee DESC LIMIT 20;"
psql_q -c "DROP INDEX idx_livres_annee_genre;"
psql_q -c "CREATE INDEX idx_livres_genre_annee ON livres (genre, annee);"
psql_q -c "ANALYZE livres;"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT isbn, titre, annee FROM livres WHERE genre = 'Policier' ORDER BY annee DESC LIMIT 20;"
```

<p class="res">Résultat</p>

```text
NOTICE:  index "idx_livres_genre_annee" does not exist, skipping
NOTICE:  index "idx_livres_annee_genre" does not exist, skipping
                                                              QUERY PLAN                                                              
--------------------------------------------------------------------------------------------------------------------------------------
 Limit  (cost=7764.97..7767.30 rows=20 width=40) (actual time=11.867..16.101 rows=20 loops=1)
   Buffers: shared hit=5560
   ->  Gather Merge  (cost=7764.97..10178.97 rows=20690 width=40) (actual time=11.864..16.095 rows=20 loops=1)
         Workers Planned: 2
         Workers Launched: 2
         Buffers: shared hit=5560
         ->  Sort  (cost=6764.94..6790.81 rows=10345 width=40) (actual time=8.506..8.509 rows=20 loops=3)
               Sort Key: annee DESC
               Sort Method: top-N heapsort  Memory: 27kB
               Buffers: shared hit=5560
               Worker 0:  Sort Method: top-N heapsort  Memory: 27kB
               Worker 1:  Sort Method: top-N heapsort  Memory: 27kB
               ->  Parallel Seq Scan on livres  (cost=0.00..6489.67 rows=10345 width=40) (actual time=0.013..7.192 rows=8247 loops=3)
                     Filter: (genre = 'Policier'::text)
                     Rows Removed by Filter: 58420
                     Buffers: shared hit=5448
 Planning:
   Buffers: shared hit=94
 Planning Time: 0.423 ms
 Execution Time: 16.166 ms
(20 rows)

                                                                       QUERY PLAN                                                                       
--------------------------------------------------------------------------------------------------------------------------------------------------------
 Limit  (cost=0.42..20.01 rows=20 width=40) (actual time=0.033..0.085 rows=20 loops=1)
   Buffers: shared hit=20 read=3
   ->  Index Scan Backward using idx_livres_annee_genre on livres  (cost=0.42..24267.53 rows=24780 width=40) (actual time=0.032..0.084 rows=20 loops=1)
         Index Cond: (genre = 'Policier'::text)
         Buffers: shared hit=20 read=3
 Planning:
   Buffers: shared hit=114 read=1
 Planning Time: 0.564 ms
 Execution Time: 0.118 ms
(9 rows)

                                                                       QUERY PLAN                                                                       
--------------------------------------------------------------------------------------------------------------------------------------------------------
 Limit  (cost=0.42..18.40 rows=20 width=40) (actual time=0.069..0.157 rows=20 loops=1)
   Buffers: shared hit=20 read=3
   ->  Index Scan Backward using idx_livres_genre_annee on livres  (cost=0.42..22157.23 rows=24647 width=40) (actual time=0.067..0.154 rows=20 loops=1)
         Index Cond: (genre = 'Policier'::text)
         Buffers: shared hit=20 read=3
 Planning:
   Buffers: shared hit=117 read=1
 Planning Time: 0.994 ms
 Execution Time: 0.216 ms
(9 rows)
```

Le premier plan, sans index, parcourt toute la table puis trie pour ne garder que vingt lignes. Avec `(annee, genre)`, le plan devient un `Index Scan Backward` : l'index fournit l'ordre `annee DESC`, et le filtre `genre` s'applique pendant le parcours. Le tri a disparu. Avec `(genre, annee)`, le plan est presque identique, un peu moins coûteux au démarrage.

La leçon est plus fine que « seul le préfixe compte ». PostgreSQL peut filtrer sur une colonne non préfixe en parcourant l'index dans l'ordre de la première colonne ; il lit alors les entrées et écarte celles qui ne passent pas. C'est efficace ici parce que les lignes « Policier » sont réparties dans tout l'index et que le `LIMIT` s'arrête vite. Pour une égalité ponctuelle sur `genre` sans ordre imposé, le préfixe redevient décisif : l'index doit descendre directement à la branche du genre.

## Partiel et couvrant

Toutes les lignes n'ont pas besoin d'être indexées. Un index partiel ne contient que les lignes qui satisfont un prédicat. Il est plus petit, plus rapide à parcourir, et ne coûte rien pour les lignes exclues. Un index couvrant ajoute des colonnes avec `INCLUDE` : l'index contient la valeur demandée, et le plan peut répondre sans retourner à la table.

```bash
psql_q -c "DROP INDEX IF EXISTS idx_livres_dispo_couvrant; CREATE INDEX idx_livres_dispo ON livres (genre, annee) WHERE disponible;"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT isbn, titre FROM livres WHERE disponible AND genre = 'Roman' ORDER BY annee DESC LIMIT 20;"
psql_q -c "DROP INDEX idx_livres_dispo;"
psql_q -c "CREATE INDEX idx_livres_dispo_couvrant ON livres (genre, annee) INCLUDE (isbn, titre) WHERE disponible;"
psql_q -c "VACUUM (ANALYZE) livres;"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT isbn, titre FROM livres WHERE disponible AND genre = 'Roman' ORDER BY annee DESC LIMIT 20;"
```

<p class="res">Résultat</p>

```text
NOTICE:  index "idx_livres_dispo_couvrant" does not exist, skipping
                                                                    QUERY PLAN                                                                    
--------------------------------------------------------------------------------------------------------------------------------------------------
 Limit  (cost=0.29..24.81 rows=20 width=40) (actual time=0.037..0.081 rows=20 loops=1)
   Buffers: shared hit=19 read=2
   ->  Index Scan Backward using idx_livres_dispo on livres  (cost=0.29..22014.72 rows=17960 width=40) (actual time=0.036..0.079 rows=20 loops=1)
         Index Cond: (genre = 'Roman'::text)
         Buffers: shared hit=19 read=2
 Planning:
   Buffers: shared hit=139 read=1
 Planning Time: 0.755 ms
 Execution Time: 0.119 ms
(9 rows)

                                                                          QUERY PLAN                                                                           
---------------------------------------------------------------------------------------------------------------------------------------------------------------
 Limit  (cost=0.42..1.68 rows=20 width=40) (actual time=0.083..0.086 rows=20 loops=1)
   Buffers: shared hit=1 read=3
   ->  Index Only Scan Backward using idx_livres_dispo_couvrant on livres  (cost=0.42..1151.17 rows=18284 width=40) (actual time=0.082..0.084 rows=20 loops=1)
         Index Cond: (genre = 'Roman'::text)
         Heap Fetches: 0
         Buffers: shared hit=1 read=3
 Planning:
   Buffers: shared hit=145
 Planning Time: 0.800 ms
 Execution Time: 0.128 ms
(10 rows)
```

Le prédicat `WHERE disponible` doit apparaître dans la requête pour que l'index partiel soit utilisable. PostgreSQL ne devine pas qu'une requête « genre = Roman » ne concerne que des livres disponibles. L'index couvrant, lui, transforme un `Index Scan` en `Index Only Scan` : les colonnes `isbn` et `titre` sont dans l'index, le heap n'est consulté que si la visibilité ne peut pas être prouvée. D'où la ligne `Heap Fetches`.

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="400" viewBox="0 0 780 400" role="img">
<defs>
<marker id="ix-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ix-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ix-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ix-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ix-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ix-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ix-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="400.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Trois familles d'index, trois questions différentes</text><rect x="30.0" y="60.0" width="220.0" height="280.0" rx="8" fill="#ffffff" stroke="#2f7ed8" stroke-width="1.6"/><text x="140.0" y="86.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#2f7ed8" font-weight="700" text-anchor="middle">Composite</text><text x="140.0" y="106.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">(genre, annee)</text><text x="140.0" y="130.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">égalité sur genre,</text><text x="140.0" y="143.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">ordre sur annee</text><rect x="50.0" y="168.0" width="180.0" height="120.0" rx="5" fill="#e6eef6" stroke="#8a96a3" stroke-width="1"/><line x1="50.0" y1="190.0" x2="230.0" y2="190.0" stroke="#8a96a3" stroke-width="0.8"/><text x="140.0" y="195.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#1f2328" font-weight="400" text-anchor="middle">Policier 1950</text><line x1="50.0" y1="214.0" x2="230.0" y2="214.0" stroke="#8a96a3" stroke-width="0.8"/><text x="140.0" y="219.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#1f2328" font-weight="400" text-anchor="middle">Policier 1951</text><line x1="50.0" y1="238.0" x2="230.0" y2="238.0" stroke="#8a96a3" stroke-width="0.8"/><text x="140.0" y="243.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#1f2328" font-weight="400" text-anchor="middle">Policier 1952</text><line x1="50.0" y1="262.0" x2="230.0" y2="262.0" stroke="#8a96a3" stroke-width="0.8"/><text x="140.0" y="267.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#1f2328" font-weight="400" text-anchor="middle">Roman 1950</text><rect x="280.0" y="60.0" width="220.0" height="280.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.6"/><text x="390.0" y="86.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#c26a00" font-weight="700" text-anchor="middle">Partiel</text><text x="390.0" y="106.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">WHERE disponible</text><text x="390.0" y="130.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">n'indexe qu'une</text><text x="390.0" y="143.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">partie des lignes</text><rect x="300.0" y="168.0" width="180.0" height="120.0" rx="5" fill="#e6eef6" stroke="#8a96a3" stroke-width="1"/><line x1="300.0" y1="190.0" x2="480.0" y2="190.0" stroke="#8a96a3" stroke-width="0.8"/><text x="390.0" y="195.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#1f2328" font-weight="400" text-anchor="middle">dispo 0001</text><line x1="300.0" y1="214.0" x2="480.0" y2="214.0" stroke="#8a96a3" stroke-width="0.8"/><text x="390.0" y="219.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#1f2328" font-weight="400" text-anchor="middle">dispo 0002</text><line x1="300.0" y1="238.0" x2="480.0" y2="238.0" stroke="#8a96a3" stroke-width="0.8"/><text x="390.0" y="243.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#1f2328" font-weight="400" text-anchor="middle">dispo 0007</text><rect x="530.0" y="60.0" width="220.0" height="280.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="640.0" y="86.0" font-family="Segoe UI, Arial, sans-serif" font-size="13" fill="#2e9b4f" font-weight="700" text-anchor="middle">Couvrant</text><text x="640.0" y="106.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">INCLUDE (isbn, titre)</text><text x="640.0" y="130.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">répond sans</text><text x="640.0" y="143.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">retourner au heap</text><rect x="550.0" y="168.0" width="180.0" height="120.0" rx="5" fill="#e6eef6" stroke="#8a96a3" stroke-width="1"/><line x1="550.0" y1="190.0" x2="730.0" y2="190.0" stroke="#8a96a3" stroke-width="0.8"/><text x="640.0" y="195.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#1f2328" font-weight="400" text-anchor="middle">genre/an 42</text><line x1="550.0" y1="214.0" x2="730.0" y2="214.0" stroke="#8a96a3" stroke-width="0.8"/><text x="640.0" y="219.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#1f2328" font-weight="400" text-anchor="middle">genre/an 87</text><line x1="550.0" y1="238.0" x2="730.0" y2="238.0" stroke="#8a96a3" stroke-width="0.8"/><text x="640.0" y="243.0" font-family="Consolas, 'Courier New', monospace" font-size="8.6" fill="#1f2328" font-weight="400" text-anchor="middle">genre/an 91</text><text x="390.0" y="368.0" font-family="Segoe UI, Arial, sans-serif" font-size="10" fill="#0f3a5f" font-weight="600" text-anchor="middle">Un index est une structure triée : il accélère ce qu'il trie, il coûte à chaque écriture.</text><text x="390.0" y="388.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">Le choix se fait sur la requête, pas sur le nom de la colonne.</text>
</svg>
<figcaption>Trois questions, trois formes : ordre composite, sous-ensemble partiel, colonnes incluses.</figcaption>
</figure>
</figure>

## Expressions et trigrammes

Un index peut porter sur une expression, pas seulement sur une colonne. `lower(titre)` accélère les comparaisons insensibles à la casse. Mais `ILIKE '%bout de la nuit%'` ne peut pas utiliser un B-tree : le motif commence par un joker, donc aucune branche n'est privilégiée. C'est le domaine des trigrammes, via l'extension `pg_trgm` et un index GIN.

```bash
psql_q -c "DROP INDEX IF EXISTS idx_livres_titre_trgm;"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT isbn, titre FROM livres WHERE titre ILIKE '%bout de la nuit%';"
psql_q -c "CREATE EXTENSION IF NOT EXISTS pg_trgm;"
psql_q -c "CREATE INDEX idx_livres_titre_trgm ON livres USING gin (titre gin_trgm_ops);"
psql_q -c "ANALYZE livres;"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT isbn, titre FROM livres WHERE titre ILIKE '%bout de la nuit%';"
psql_q -c "CREATE INDEX idx_livres_titre_min ON livres (lower(titre));"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT count(*) FROM livres WHERE lower(titre) = 'la mer au bout de la nuit';"
```

<p class="res">Résultat</p>

```text
NOTICE:  index "idx_livres_titre_trgm" does not exist, skipping
                                                     QUERY PLAN                                                      
---------------------------------------------------------------------------------------------------------------------
 Gather  (cost=1000.00..7491.27 rows=16 width=36) (actual time=0.723..33.656 rows=1 loops=1)
   Workers Planned: 2
   Workers Launched: 2
   Buffers: shared hit=5448
   ->  Parallel Seq Scan on livres  (cost=0.00..6489.67 rows=7 width=36) (actual time=17.642..27.779 rows=0 loops=3)
         Filter: (titre ~~* '%bout de la nuit%'::text)
         Rows Removed by Filter: 66666
         Buffers: shared hit=5448
 Planning:
   Buffers: shared hit=112 read=4
 Planning Time: 1.040 ms
 Execution Time: 33.718 ms
(12 rows)

                                                           QUERY PLAN                                                            
---------------------------------------------------------------------------------------------------------------------------------
 Bitmap Heap Scan on livres  (cost=338.01..399.61 rows=16 width=35) (actual time=1.291..1.293 rows=1 loops=1)
   Recheck Cond: (titre ~~* '%bout de la nuit%'::text)
   Heap Blocks: exact=1
   Buffers: shared hit=35
   ->  Bitmap Index Scan on idx_livres_titre_trgm  (cost=0.00..338.01 rows=16 width=0) (actual time=1.271..1.272 rows=1 loops=1)
         Index Cond: (titre ~~* '%bout de la nuit%'::text)
         Buffers: shared hit=34
 Planning:
   Buffers: shared hit=145
 Planning Time: 1.907 ms
 Execution Time: 1.626 ms
(11 rows)

                                                              QUERY PLAN                                                               
---------------------------------------------------------------------------------------------------------------------------------------
 Aggregate  (cost=2566.87..2566.88 rows=1 width=8) (actual time=0.030..0.031 rows=1 loops=1)
   Buffers: shared hit=1 read=3
   ->  Bitmap Heap Scan on livres  (cost=12.17..2564.37 rows=1000 width=0) (actual time=0.028..0.028 rows=1 loops=1)
         Recheck Cond: (lower(titre) = 'la mer au bout de la nuit'::text)
         Heap Blocks: exact=1
         Buffers: shared hit=1 read=3
         ->  Bitmap Index Scan on idx_livres_titre_min  (cost=0.00..11.92 rows=1000 width=0) (actual time=0.023..0.023 rows=1 loops=1)
               Index Cond: (lower(titre) = 'la mer au bout de la nuit'::text)
               Buffers: shared read=3
 Planning:
   Buffers: shared hit=158 read=1
 Planning Time: 0.834 ms
 Execution Time: 0.075 ms
(13 rows)
```

Le script crée les deux index et compare. Le B-tree sur `lower(titre)` sert l'égalité ; le GIN trigramme sert le `ILIKE` avec joker initial. Les deux peuvent coexister : ils répondent à des questions différentes. Notez que `CREATE EXTENSION` demande des droits ; l'utilisateur de l'atelier est propriétaire de la base, ce qui simplifie les choses.

<div class="box piege" markdown="1">
Piège — l'index gratuit n'existe pas

Chaque index ralentit les écritures, occupe de l'espace et doit être maintenu. Un index partiel mal choisi ne sera jamais utilisé ; un index couvrant trop large double presque la taille de la table. Avant d'ajouter un index, écrivez la requête, regardez son plan, mesurez les buffers, puis ajoutez l'index le plus petit qui change le plan. Supprimez les index que personne n'utilise (`pg_stat_user_indexes.idx_scan`).
</div>

## TP guidé

1. Créez un index `(genre, annee)` puis un index `(annee, genre)`. Comparez les plans pour une requête qui filtre sur `genre` et trie par `annee`.
2. Ajoutez `INCLUDE (titre)` à l'index partiel et vérifiez l'apparition d'un `Index Only Scan`.
3. Créez un index sur `lower(auteur)` et testez `WHERE lower(auteur) = 'adrien malet'`.
4. Mesurez la taille des index avec `pg_indexes_size('livres')` avant et après.

## Exercices

1. Pourquoi un index `(annee, genre)` peut-il tout de même être choisi pour une requête sur `genre` seul ?
2. Un index partiel `WHERE disponible` est-il utilisé pour `WHERE NOT disponible` ?
3. Quelle différence entre `INCLUDE (titre)` et une deuxième colonne clé `(genre, annee, titre)` ?
4. Pourquoi `pg_trgm` est-il adapté à `ILIKE '%...%'` et pas un B-tree ?

## À retenir

- Un index composite sert son préfixe, pas n'importe quelle colonne.
- L'ordre `(égalité, plage/tri)` est le plus souvent le bon.
- Un index partiel n'est utilisable que si le prédicat est présent dans la requête.
- `INCLUDE` évite le retour au heap ; `Heap Fetches` mesure ce qui reste.
- Les trigrammes traitent les motifs avec joker ; les B-trees non.

# Statistiques et coûts {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- lire `pg_stats` : distincts, corrélation, valeurs fréquentes ;
- comprendre l'effet d'un `ANALYZE` après une mise à jour massive ;
- interpréter `random_page_cost` et `enable_seqscan` ;
- distinguer une preuve d'une manipulation de plan.
</div>

## Ce que le planificateur croit savoir

Le planificateur ne lit pas la table pour décider. Il lit des statistiques : nombre de lignes, nombre de valeurs distinctes, corrélation entre l'ordre physique et l'ordre logique, valeurs les plus fréquentes. Ces statistiques vivent dans `pg_stats` et sont calculées par `ANALYZE` (ou l'autovacuum).

```bash
psql_q -c "
SELECT attname, n_distinct, correlation
FROM pg_stats WHERE tablename = 'livres' ORDER BY attname;"
psql_q -c "
SELECT (most_common_vals::text::text[])[1:3] AS top3,
       (most_common_freqs::text::float[])[1:3] AS frequences
FROM pg_stats WHERE tablename = 'livres' AND attname = 'genre';"
```

<p class="res">Résultat</p>

```text
  attname   | n_distinct | correlation  
------------+------------+--------------
 annee      |         77 |  0.012251694
 auteur     |         40 |  0.022208164
 cree_le    |         -1 |   0.99999994
 disponible |          2 |    0.5941915
 emprunts   |        500 |  0.007191976
 genre      |          8 |   0.12338307
 isbn       |         -1 |   0.99999994
 resume     |  -0.568795 | -0.002825801
 titre      |       2958 | 0.0012946809
(9 rows)

           top3            |           frequences           
---------------------------+--------------------------------
 {Fantasy,Policier,Poesie} | {0.1261,0.12566666,0.12553333}
(1 row)
```

`n_distinct` proche de -1 signifie « autant de valeurs distinctes que de lignes » : c'est le cas de l'ISBN. `correlation` proche de 1 signifie que l'ordre physique suit l'ordre de la colonne ; proche de 0, les lignes sont dispersées. Cette corrélation explique pourquoi un index sur `cree_le` peut être très efficace pour une pagination par date, alors qu'un index sur `genre` ne l'est pas pour lire des lignes voisines.

## Des statistiques périmées

Après une mise à jour massive, les statistiques ne suivent pas automatiquement. L'autovacuum finit par passer, mais pas instantanément. Pour le montrer sans désynchroniser Elasticsearch, le script travaille sur une copie `livres_essai` : il met à jour toutes les années 1950 en 2026, puis compare le plan avant et après `ANALYZE`.

```bash
psql_q -c "DROP TABLE IF EXISTS livres_essai;"
psql_q -c "CREATE TABLE livres_essai AS TABLE livres;"
psql_q -c "ANALYZE livres_essai;"
psql_q -c "ALTER TABLE livres_essai SET (autovacuum_enabled = false);"
psql_q -c "UPDATE livres_essai SET annee = 2026 WHERE annee = 1950;"
psql_q -c "EXPLAIN (ANALYZE) SELECT count(*) FROM livres_essai WHERE annee = 1950;"
psql_q -c "ANALYZE livres_essai;"
psql_q -c "EXPLAIN (ANALYZE) SELECT count(*) FROM livres_essai WHERE annee = 1950;"
psql_q -c "DROP TABLE livres_essai;"
```

<p class="res">Résultat</p>

```text
NOTICE:  table "livres_essai" does not exist, skipping
                                                              QUERY PLAN                                                               
---------------------------------------------------------------------------------------------------------------------------------------
 Finalize Aggregate  (cost=7563.25..7563.26 rows=1 width=8) (actual time=11.343..13.936 rows=1 loops=1)
   ->  Gather  (cost=7563.04..7563.25 rows=2 width=8) (actual time=11.291..13.904 rows=3 loops=1)
         Workers Planned: 2
         Workers Launched: 2
         ->  Partial Aggregate  (cost=6563.04..6563.05 rows=1 width=8) (actual time=7.285..7.286 rows=1 loops=3)
               ->  Parallel Seq Scan on livres_essai  (cost=0.00..6560.30 rows=1094 width=0) (actual time=7.281..7.282 rows=0 loops=3)
                     Filter: (annee = 1950)
                     Rows Removed by Filter: 66667
 Planning Time: 0.377 ms
 Execution Time: 14.065 ms
(10 rows)

                                                          QUERY PLAN                                                          
------------------------------------------------------------------------------------------------------------------------------
 Aggregate  (cost=7547.77..7547.78 rows=1 width=8) (actual time=9.257..12.403 rows=1 loops=1)
   ->  Gather  (cost=1000.00..7547.77 rows=1 width=0) (actual time=9.253..12.397 rows=0 loops=1)
         Workers Planned: 2
         Workers Launched: 2
         ->  Parallel Seq Scan on livres_essai  (cost=0.00..6547.67 rows=1 width=0) (actual time=5.504..5.505 rows=0 loops=3)
               Filter: (annee = 1950)
               Rows Removed by Filter: 66667
 Planning Time: 0.371 ms
 Execution Time: 12.461 ms
(9 rows)
```

Avant l'`ANALYZE`, le planificateur surestime encore les lignes en 1950 — environ un millier par travailleur — et choisit un parcours parallèle de la table. Après, il sait que la valeur a disparu et n'attend plus qu'une ligne. Le nombre de lignes trouvées ne change pas ; c'est l'estimation qui change, et avec elle les coûts et le plan.

<div class="box clair" markdown="1">
En clair

Une statistique n'est pas une vérité, c'est une photographie. Entre deux `ANALYZE`, la table peut avoir changé. Les plans étranges après un gros import viennent souvent de là : la photographie est ancienne.
</div>

## Les coûts et leurs réglages

PostgreSQL compare des coûts abstraits : lecture séquentielle d'une page, lecture aléatoire d'une page, traitement d'une ligne, tri. `random_page_cost` vaut 4 par défaut, ce qui suppose un disque mécanique. Sur SSD, 1.1 est plus réaliste. Le script montre l'effet sur le même couple requête/index, puis force `enable_seqscan = off` pour montrer l'index que le planificateur aurait pu choisir.

```bash
psql_q -c "SET random_page_cost = 4; EXPLAIN SELECT isbn, titre FROM livres WHERE annee BETWEEN 2000 AND 2002;"
psql_q -c "SET random_page_cost = 1.1; EXPLAIN SELECT isbn, titre FROM livres WHERE annee BETWEEN 2000 AND 2002;"
psql_q -c "SET enable_seqscan = off; EXPLAIN SELECT isbn, titre FROM livres WHERE annee BETWEEN 2000 AND 2002;"
```

<p class="res">Résultat</p>

```text
                         QUERY PLAN                          
-------------------------------------------------------------
 Seq Scan on livres  (cost=0.00..8448.00 rows=8033 width=35)
   Filter: ((annee >= 2000) AND (annee <= 2002))
(2 rows)

                                        QUERY PLAN                                         
-------------------------------------------------------------------------------------------
 Bitmap Heap Scan on livres  (cost=2201.53..6982.42 rows=8033 width=35)
   Recheck Cond: ((annee >= 2000) AND (annee <= 2002))
   ->  Bitmap Index Scan on idx_livres_genre_annee  (cost=0.00..2199.52 rows=8033 width=0)
         Index Cond: ((annee >= 2000) AND (annee <= 2002))
(4 rows)

                                        QUERY PLAN                                         
-------------------------------------------------------------------------------------------
 Bitmap Heap Scan on livres  (cost=2726.43..8562.96 rows=8033 width=35)
   Recheck Cond: ((annee >= 2000) AND (annee <= 2002))
   ->  Bitmap Index Scan on idx_livres_genre_annee  (cost=0.00..2724.42 rows=8033 width=0)
         Index Cond: ((annee >= 2000) AND (annee <= 2002))
(4 rows)
```

Avec `random_page_cost = 1.1`, l'index devient relativement moins cher et peut être choisi. Avec `enable_seqscan = off`, PostgreSQL n'interdit pas le parcours séquentiel : il le rend très coûteux, et ne l'utilise qu'en dernier recours. Ce n'est pas une optimisation, c'est un instrument de mesure.

<div class="box piege" markdown="1">
Piège — forcer un plan n'est pas optimiser

`enable_seqscan = off` ne rend pas une requête plus rapide ; il vous montre quel plan serait choisi si le parcours séquentiel était hors de prix. Sur une autre machine, avec un autre cache, le plan forcé peut être bien plus lent. Réglez les coûts pour qu'ils ressemblent à votre matériel, laissez le planificateur décider, et mesurez avec `BUFFERS`.
</div>

## TP guidé

1. Affichez `n_distinct` et `correlation` pour toutes les colonnes de `livres`. Laquelle a la corrélation la plus forte ? Pourquoi ?
2. Sur `livres_essai`, faites une mise à jour massive sans `ANALYZE`, puis avec. Comparez les estimations.
3. Basculez `random_page_cost` de 4 à 1.1 sur une requête par plage d'années. Le plan change-t-il ?
4. Utilisez `enable_indexscan = off` et observez le plan de secours.

## Exercices

1. Pourquoi `n_distinct = -1` sur `isbn` est-il attendu ?
2. Une table de 200 000 lignes a une corrélation de 0.98 sur `cree_le`. Qu'est-ce que cela implique pour une lecture par plage ?
3. Après un `DELETE` de 90 % des lignes, faut-il `VACUUM`, `ANALYZE`, ou les deux ?
4. Pourquoi les coûts ne sont-ils pas des millisecondes ?

## À retenir

- Le planificateur décide à partir de statistiques, pas en lisant la table.
- `n_distinct` et `correlation` expliquent beaucoup de choix de plans.
- Un `ANALYZE` après un gros changement est souvent la correction la plus rentable.
- `random_page_cost` doit refléter votre stockage.
- Forcer un plan est un diagnostic, pas une optimisation.

# Requêtes à l'échelle {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- mesurer le coût d'un `OFFSET` profond ;
- remplacer la pagination par décalage par une pagination par curseur ;
- reconnaître et corriger un N+1 ;
- lire un plan d'agrégation.
</div>

## OFFSET : payé à chaque page

`LIMIT 20 OFFSET 180000` ne veut pas dire « saute 180 000 lignes gratuitement ». Le moteur doit produire et écarter ces lignes avant de rendre les vingt suivantes. Plus la page est profonde, plus le travail augmente. Le script crée un index sur `(cree_le, isbn)` puis compare un `OFFSET` profond à une pagination par curseur.

```bash
psql_q -c "CREATE INDEX IF NOT EXISTS idx_livres_cree ON livres (cree_le, isbn);"
psql_q -c "ANALYZE livres;"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT isbn FROM livres ORDER BY cree_le, isbn OFFSET 180000 LIMIT 20;"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT isbn FROM livres WHERE (cree_le, isbn) > (timestamp '2026-01-03 02:00:00', '9780000180000') ORDER BY cree_le, isbn LIMIT 20;"
```

<p class="res">Résultat</p>

```text
                                                                    QUERY PLAN                                                                    
--------------------------------------------------------------------------------------------------------------------------------------------------
 Limit  (cost=6356.39..6357.09 rows=20 width=22) (actual time=28.503..28.508 rows=20 loops=1)
   Buffers: shared hit=1 read=889
   ->  Index Only Scan using idx_livres_cree on livres  (cost=0.42..7062.61 rows=200000 width=22) (actual time=0.045..21.890 rows=180020 loops=1)
         Heap Fetches: 0
         Buffers: shared hit=1 read=889
 Planning:
   Buffers: shared hit=186 read=1
 Planning Time: 1.168 ms
 Execution Time: 28.547 ms
(9 rows)

                                                                QUERY PLAN                                                                 
-------------------------------------------------------------------------------------------------------------------------------------------
 Limit  (cost=0.42..1.24 rows=20 width=22) (actual time=0.047..0.050 rows=20 loops=1)
   Buffers: shared hit=3 read=1
   ->  Index Only Scan using idx_livres_cree on livres  (cost=0.42..796.65 rows=19331 width=22) (actual time=0.046..0.048 rows=20 loops=1)
         Index Cond: (ROW(cree_le, isbn) > ROW('2026-01-03 02:00:00'::timestamp without time zone, '9780000180000'::text))
         Heap Fetches: 0
         Buffers: shared hit=3 read=1
 Planning:
   Buffers: shared hit=188
 Planning Time: 1.470 ms
 Execution Time: 0.137 ms
(10 rows)
```

La pagination par curseur compare un couple `(cree_le, isbn)` à la dernière ligne vue. L'index composite fournit l'ordre, et la comparaison de lignes permet de reprendre exactement après cette position. Le plan ne parcourt plus 180 000 entrées : il descend dans l'index à la position demandée. Le prix ne dépend plus de la page, seulement de sa taille.

<div class="box clair" markdown="1">
En clair

Un curseur est une position, pas un numéro de page. Il est stable si l'ordre est total — d'où la présence de `isbn` dans le couple. Avec un ordre partiel (seulement `cree_le`), deux livres créés à la même seconde peuvent être sautés ou répétés.
</div>

## N+1 : cent allers-retours

Le N+1 est le nom d'un motif : une requête pour la liste, puis une requête par élément. Cent livres, cent requêtes. Chaque requête est rapide, l'ensemble ne l'est pas. Le script compare cent lectures unitaires préparées à une seule lecture groupée avec `= ANY (?)`.

```bash
atelier nplusun
```

<p class="res">Résultat</p>

```text
tour 1 : 100 requetes 99,8 ms | 1 requete 5,7 ms
tour 2 : 100 requetes 82,6 ms | 1 requete 2,4 ms
tour 3 : 100 requetes 92,0 ms | 1 requete 2,0 ms
```

Trois tours sont mesurés pour amortir le démarrage de la JVM et le cache. L'écart dépend de la machine et du réseau, mais l'ordre de grandeur est parlant : cent allers-retours coûtent bien plus qu'un seul, même quand chaque aller-retour est court. La correction ne consiste pas à « optimiser la requête unitaire », mais à changer le nombre de requêtes.

## Agréger sans tirer les lignes

Une agrégation demande au moteur de compter, moyenner, regrouper. Elle ne rapatrie pas 200 000 lignes dans l'application : elle rend quelques lignes de résultat. Le plan le montre — un `HashAggregate` ou un `GroupAggregate`, alimenté par un parcours d'index ou de table.

```bash
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT genre, count(*) FROM livres GROUP BY genre ORDER BY count(*) DESC;"
psql_q -c "SELECT genre, count(*) AS livres, round(avg(annee)) AS annee_moyenne, round(avg(emprunts), 1) AS emprunts_moyens FROM livres GROUP BY genre ORDER BY livres DESC;"
```

<p class="res">Résultat</p>

```text
                                                                                    QUERY PLAN                                                                                    
----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
 Sort  (cost=4649.35..4649.37 rows=8 width=16) (actual time=26.283..29.585 rows=8 loops=1)
   Sort Key: (count(*)) DESC
   Sort Method: quicksort  Memory: 25kB
   Buffers: shared hit=8 read=176
   ->  Finalize GroupAggregate  (cost=1000.43..4649.23 rows=8 width=16) (actual time=26.247..29.552 rows=8 loops=1)
         Group Key: genre
         Buffers: shared hit=5 read=176
         ->  Gather Merge  (cost=1000.43..4649.11 rows=8 width=16) (actual time=26.058..29.534 rows=9 loops=1)
               Workers Planned: 1
               Workers Launched: 1
               Buffers: shared hit=5 read=176
               ->  Partial GroupAggregate  (cost=0.42..3648.20 rows=8 width=16) (actual time=2.905..11.201 rows=4 loops=2)
                     Group Key: genre
                     Buffers: shared hit=5 read=176
                     ->  Parallel Index Only Scan using idx_livres_genre_annee on livres  (cost=0.42..3059.89 rows=117647 width=8) (actual time=0.045..5.402 rows=100000 loops=2)
                           Heap Fetches: 0
                           Buffers: shared hit=5 read=176
 Planning:
   Buffers: shared hit=207
 Planning Time: 1.472 ms
 Execution Time: 29.759 ms
(21 rows)

      genre      | livres | annee_moyenne | emprunts_moyens 
-----------------+--------+---------------+-----------------
 Jeunesse        |  25192 |          1988 |           250.0
 Roman           |  25173 |          1988 |           249.4
 Essai           |  25166 |          1988 |           249.4
 Histoire        |  25141 |          1988 |           248.2
 Poesie          |  25100 |          1988 |           249.5
 Fantasy         |  24753 |          1988 |           249.1
 Policier        |  24740 |          1988 |           250.7
 Science-fiction |  24735 |          1988 |           247.8
(8 rows)
```

Le premier plan compte les livres par genre. Le second ajoute des moyennes et un arrondi. `round(avg(...))` s'exécute côté serveur : l'application ne reçoit que huit lignes. C'est le bon endroit pour agréger, à condition que l'index ou la table soient adaptés au filtre. Un `GROUP BY` sur une colonne indexée peut lire l'index seul ; un `GROUP BY` sur une colonne non indexée paiera le parcours complet.

<div class="box piege" markdown="1">
Piège — paginer sans ordre total

`LIMIT` sans `ORDER BY` rend un ordre non garanti. `ORDER BY annee` sans colonne unique rend un ordre instable entre deux pages : deux livres de même année peuvent apparaître deux fois ou jamais. La pagination par curseur exige un ordre **total** : `(cree_le, isbn)`, `(annee, isbn)`, etc. C'est une contrainte de correction, pas seulement de performance.
</div>

## TP guidé

1. Mesurez `OFFSET 0`, `OFFSET 1000`, `OFFSET 180000` avec `EXPLAIN (ANALYZE, BUFFERS)`. Tracez l'évolution des buffers.
2. Réécrivez la page profonde avec la comparaison de lignes et vérifiez que le plan descend dans l'index.
3. Provoquez un N+1 avec 500 ISBN et comparez à `= ANY (?)`.
4. Ajoutez `ORDER BY isbn` à une agrégation et observez le plan.

## Exercices

1. Pourquoi la pagination par curseur ne peut-elle pas sauter directement à la page 9000 ?
2. Le N+1 est-il un problème de requête ou d'architecture ?
3. Quand un `GROUP BY` peut-il être répondu par un `Index Only Scan` ?
4. Pourquoi `count(*)` sur une table de 200 000 lignes est-il parfois plus lent qu'une lecture par clé ?

## À retenir

- `OFFSET` profond coûte ce qu'il saute.
- Un curseur compare une position, pas un numéro de page.
- L'ordre doit être total pour que la pagination soit correcte.
- Le N+1 se corrige en changeant le nombre de requêtes.
- Agréger côté serveur évite de transporter des lignes inutiles.

# Partitionner sous Oracle {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- découper une table par plage de dates ;
- lire un plan Oracle et repérer `Pstart`/`Pstop` ;
- distinguer un index local d'un index global ;
- entretenir les partitions : statistiques et détachement.
</div>

## Une table, plusieurs morceaux

Quand une table contient dix ans d'historique, la plupart des requêtes ne concernent qu'une année. Le partitionnement par range découpe physiquement la table en morceaux, chacun avec sa propre plage. Oracle sait alors **élaguer** : si la requête ne peut concerner que 2025, il ne lit que la partition 2025, sans même parcourir les autres.

La table `emprunts` est créée par le programme Java avec cinq partitions : une par année de 2023 à 2026, puis une partition `pmax` qui accueille tout le reste. La borne est toujours « strictement inférieure au 1er janvier suivant », ce qui évite le piège classique du 31 décembre à minuit.

```java
private static final String CREATION = """
        CREATE TABLE emprunts (
          id           NUMBER GENERATED ALWAYS AS IDENTITY,
          isbn         VARCHAR2(13) NOT NULL,
          date_emprunt DATE        NOT NULL,
          membre       VARCHAR2(10) NOT NULL,
          duree_jours  NUMBER(3)   NOT NULL
        )
        PARTITION BY RANGE (date_emprunt) (
          PARTITION p2023 VALUES LESS THAN (DATE '2024-01-01'),
          PARTITION p2024 VALUES LESS THAN (DATE '2025-01-01'),
          PARTITION p2025 VALUES LESS THAN (DATE '2026-01-01'),
          PARTITION p2026 VALUES LESS THAN (DATE '2027-01-01'),
          PARTITION pmax  VALUES LESS THAN (MAXVALUE)
        )
        """;
```

Le chargement insère 48 000 emprunts répartis sur 2023–2026, par lots de mille, dans une seule transaction. Chaque ligne porte un ISBN, une date, un membre et une durée. C'est volontairement simple : le sujet est la partition, pas le modèle.

## L'élagage se lit dans le plan

```bash
oracle_q <<'SQL'
set linesize 200 pagesize 100 feedback off trimspool on tab off
prompt == Une annee : une seule partition
explain plan for select count(*) from emprunts
 where date_emprunt >= date '2025-01-01' and date_emprunt < date '2026-01-01';
select * from table(dbms_xplan.display(null, null, 'BASIC +PARTITION'));
prompt == A cheval sur deux annees : deux partitions
explain plan for select count(*) from emprunts
 where date_emprunt >= date '2024-06-01' and date_emprunt < date '2025-06-01';
select * from table(dbms_xplan.display(null, null, 'BASIC +PARTITION'));
prompt == Sans filtre : toutes les partitions
explain plan for select count(*) from emprunts;
select * from table(dbms_xplan.display(null, null, 'BASIC +PARTITION'));
exit
SQL
```

<p class="res">Résultat</p>

```text
== Une annee : une seule partition

PLAN_TABLE_OUTPUT
--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
Plan hash value: 3963615115

------------------------------------------------------------
| Id  | Operation               | Name     | Pstart| Pstop |
------------------------------------------------------------
|   0 | SELECT STATEMENT        |          |       |       |
|   1 |  SORT AGGREGATE         |          |       |       |
|   2 |   PARTITION RANGE SINGLE|          |     3 |     3 |
|   3 |    TABLE ACCESS FULL    | EMPRUNTS |     3 |     3 |
------------------------------------------------------------
== A cheval sur deux annees : deux partitions

PLAN_TABLE_OUTPUT
--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
Plan hash value: 3704979086

--------------------------------------------------------------
| Id  | Operation                 | Name     | Pstart| Pstop |
--------------------------------------------------------------
|   0 | SELECT STATEMENT          |          |       |       |
|   1 |  SORT AGGREGATE           |          |       |       |
|   2 |   PARTITION RANGE ITERATOR|          |     2 |     3 |
|   3 |    TABLE ACCESS FULL      | EMPRUNTS |     2 |     3 |
--------------------------------------------------------------
== Sans filtre : toutes les partitions

PLAN_TABLE_OUTPUT
--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
Plan hash value: 1424863454

---------------------------------------------------------
| Id  | Operation            | Name     | Pstart| Pstop |
---------------------------------------------------------
|   0 | SELECT STATEMENT     |          |       |       |
|   1 |  SORT AGGREGATE      |          |       |       |
|   2 |   PARTITION RANGE ALL|          |     1 |     5 |
|   3 |    TABLE ACCESS FULL | EMPRUNTS |     1 |     5 |
---------------------------------------------------------
```

Trois plans, trois comportements. Une année exacte donne `PARTITION RANGE SINGLE` avec `Pstart=3`, `Pstop=3`. Une plage à cheval sur deux années donne `PARTITION RANGE ITERATOR` avec `Pstart=2`, `Pstop=3`. Sans filtre, `PARTITION RANGE ALL` couvre les cinq partitions. L'élagage n'est pas une option de configuration : il découle de la clause `WHERE` et des bornes déclarées.

<div class="box clair" markdown="1">
En clair

`Pstart` et `Pstop` sont des numéros de partition, pas des années. La partition 3 est la troisième dans l'ordre de déclaration, c'est-à-dire `p2025`. Un plan qui affiche `1..5` lit tout ; un plan qui affiche `3..3` ne lit qu'un morceau.
</div>

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="400" viewBox="0 0 780 400" role="img">
<defs>
<marker id="pa-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="pa-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="pa-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="pa-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="pa-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="pa-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="pa-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="400.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Oracle : une table, cinq partitions, une seule lue</text><rect x="30.0" y="54.0" width="720.0" height="44.0" rx="8" fill="#e6eef6" stroke="#8a96a3" stroke-width="1.2"/><text x="390.0" y="81.0" font-family="Consolas, 'Courier New', monospace" font-size="10.5" fill="#0f3a5f" font-weight="600" text-anchor="middle">emprunts  —  PARTITION BY RANGE (date_emprunt)</text><rect x="34.0" y="112.0" width="136.0" height="64.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.2"/><text x="102.0" y="138.0" font-family="Consolas, 'Courier New', monospace" font-size="11" fill="#1f2328" font-weight="700" text-anchor="middle">p2023</text><text x="102.0" y="158.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">&lt; 2023+1</text><rect x="178.0" y="112.0" width="136.0" height="64.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.2"/><text x="246.0" y="138.0" font-family="Consolas, 'Courier New', monospace" font-size="11" fill="#1f2328" font-weight="700" text-anchor="middle">p2024</text><text x="246.0" y="158.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">&lt; 2023+2</text><rect x="322.0" y="112.0" width="136.0" height="64.0" rx="8" fill="#eaf6ee" stroke="#2e9b4f" stroke-width="2.2"/><text x="390.0" y="138.0" font-family="Consolas, 'Courier New', monospace" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">p2025</text><text x="390.0" y="158.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">&lt; 2023+3</text><rect x="466.0" y="112.0" width="136.0" height="64.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.2"/><text x="534.0" y="138.0" font-family="Consolas, 'Courier New', monospace" font-size="11" fill="#1f2328" font-weight="700" text-anchor="middle">p2026</text><text x="534.0" y="158.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">&lt; 2023+4</text><rect x="610.0" y="112.0" width="136.0" height="64.0" rx="8" fill="#ffffff" stroke="#8a96a3" stroke-width="1.2"/><text x="678.0" y="138.0" font-family="Consolas, 'Courier New', monospace" font-size="11" fill="#1f2328" font-weight="700" text-anchor="middle">pmax</text><text x="678.0" y="158.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.5" fill="#8a96a3" font-weight="400" text-anchor="middle">MAXVALUE</text><rect x="178.0" y="196.0" width="136.0" height="52.0" rx="8" fill="#eaf6ee" stroke="#2e9b4f" stroke-width="2"/><text x="246.0" y="216.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">Pstart = 3</text><text x="246.0" y="234.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">Pstop = 3</text><text x="246.0" y="278.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#0f3a5f" font-weight="600" text-anchor="middle">WHERE date_emprunt</text><text x="246.0" y="294.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#0f3a5f" font-weight="600" text-anchor="middle">BETWEEN 2025-01-01</text><text x="246.0" y="310.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#0f3a5f" font-weight="600" text-anchor="middle">AND 2025-12-31</text><text x="246.0" y="352.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#2e9b4f" font-weight="600" text-anchor="middle">PARTITION RANGE SINGLE</text><rect x="430.0" y="270.0" width="320.0" height="90.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.4"/><text x="590.0" y="294.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#7b4bb3" font-weight="700" text-anchor="middle">index local : un index par partition</text><text x="590.0" y="314.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">idx_emprunts_date  (local)</text><text x="590.0" y="338.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#7b4bb3" font-weight="700" text-anchor="middle">index global : un seul index</text><text x="590.0" y="356.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">idx_emprunts_isbn  (global)</text><text x="390.0" y="388.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">L'élagage supprime des partitions avant même de lire : le plan le dit en Pstart/Pstop.</text>
</svg>
<figcaption>La clause WHERE désigne une année ; Oracle en déduit une seule partition et le dit en Pstart/Pstop.</figcaption>
</figure>
</figure>

## Index local ou global

Un index local est découpé comme la table : une partie par partition. Il est petit, se maintient partition par partition, et suit les opérations de détachement. Un index global couvre toute la table : il sert les requêtes qui ne filtrent pas sur la clé de partitionnement, mais il coûte plus cher à maintenir.

```bash
oracle_q <<'SQL'
set linesize 200 pagesize 100 feedback off trimspool on tab off
begin
  execute immediate 'drop index idx_emprunts_date';
exception when others then null;
end;
/
begin
  execute immediate 'drop index idx_emprunts_isbn';
exception when others then null;
end;
/
prompt == Sans index sur l'isbn
explain plan for select count(*) from emprunts where isbn = '9780000000042';
select * from table(dbms_xplan.display(null, null, 'BASIC +PARTITION'));
prompt == Index local sur la date
create index idx_emprunts_date on emprunts (date_emprunt) local;
prompt == Index global sur l'isbn
create index idx_emprunts_isbn on emprunts (isbn) global;
prompt == Avec l'index local
explain plan for select count(*) from emprunts
 where date_emprunt >= date '2025-01-01' and date_emprunt < date '2026-01-01';
select * from table(dbms_xplan.display(null, null, 'BASIC +PARTITION'));
prompt == Avec l'index global
explain plan for select count(*) from emprunts where isbn = '9780000000042';
select * from table(dbms_xplan.display(null, null, 'BASIC +PARTITION'));
exit
SQL
```

<p class="res">Résultat</p>

```text
== Sans index sur l'isbn

PLAN_TABLE_OUTPUT
--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
Plan hash value: 1424863454

---------------------------------------------------------
| Id  | Operation            | Name     | Pstart| Pstop |
---------------------------------------------------------
|   0 | SELECT STATEMENT     |          |       |       |
|   1 |  SORT AGGREGATE      |          |       |       |
|   2 |   PARTITION RANGE ALL|          |     1 |     5 |
|   3 |    TABLE ACCESS FULL | EMPRUNTS |     1 |     5 |
---------------------------------------------------------
== Index local sur la date
== Index global sur l'isbn
== Avec l'index local

PLAN_TABLE_OUTPUT
--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
Plan hash value: 907775153

---------------------------------------------------------------------
| Id  | Operation               | Name              | Pstart| Pstop |
---------------------------------------------------------------------
|   0 | SELECT STATEMENT        |                   |       |       |
|   1 |  SORT AGGREGATE         |                   |       |       |
|   2 |   PARTITION RANGE SINGLE|                   |     3 |     3 |
|   3 |    INDEX FAST FULL SCAN | IDX_EMPRUNTS_DATE |     3 |     3 |
---------------------------------------------------------------------
== Avec l'index global

PLAN_TABLE_OUTPUT
--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------
Plan hash value: 3638152310

-----------------------------------------------
| Id  | Operation         | Name              |
-----------------------------------------------
|   0 | SELECT STATEMENT  |                   |
|   1 |  SORT AGGREGATE   |                   |
|   2 |   INDEX RANGE SCAN| IDX_EMPRUNTS_ISBN |
-----------------------------------------------
```

Sans index sur `isbn`, la recherche d'un ISBN lit les cinq partitions. Avec un index **local** sur `date_emprunt`, la requête par année reste dans la partition 3 et parcourt l'index de cette partition (`INDEX FAST FULL SCAN`). Avec un index **global** sur `isbn`, la même recherche par ISBN descend dans un seul index, sans notion de partition : le plan n'a plus de colonnes `Pstart`/`Pstop`.

Le choix dépend de la question. Une requête « les emprunts de 2025 » veut un index local sur la date. Une requête « l'historique de cet ISBN » veut un index global sur l'ISBN. Vouloir les deux gratuits est une illusion : chaque index ajoute son coût d'écriture et de maintenance.

<div class="box piege" markdown="1">
Piège — l'index global et le détachement

Détacher une partition est instantané pour la table, mais un index global devient `UNUSABLE` si l'opération le laisse incomplet. Il faut alors le reconstruire, ce qui peut prendre longtemps. Sur un historique qu'on archive par année, préférez des index locaux, ou acceptez le prix de la reconstruction. Vérifiez toujours l'état des index après un `EXCHANGE PARTITION` ou un `DROP PARTITION`.
</div>

## Statistiques et détachement

Oracle ne connaît pas le nombre de lignes d'une partition tant qu'on ne lui a pas demandé de statistiques. Le script affiche d'abord les partitions sans `num_rows`, collecte les statistiques, puis affiche à nouveau. Ensuite, il détache 2023 dans une table d'archive, vérifie que la partition est vide et que l'archive contient les lignes, puis rattache le tout.

```bash
oracle_q <<'SQL'
set linesize 200 pagesize 100 feedback off trimspool on tab off
prompt == Les partitions et leurs lignes
select partition_name, num_rows from user_tab_partitions
 where table_name = 'EMPRUNTS' order by partition_position;
prompt == Statistiques fraiches
exec dbms_stats.gather_table_stats(user, 'EMPRUNTS', cascade => true)
select partition_name, num_rows from user_tab_partitions
 where table_name = 'EMPRUNTS' order by partition_position;
prompt == Detacher l'annee 2023
begin
  execute immediate 'drop table emprunts_2023 purge';
exception when others then null;
end;
/
create table emprunts_2023 (
  id           NUMBER GENERATED ALWAYS AS IDENTITY,
  isbn         VARCHAR2(13) NOT NULL,
  date_emprunt DATE        NOT NULL,
  membre       VARCHAR2(10) NOT NULL,
  duree_jours  NUMBER(3)   NOT NULL
);
select count(*) as dans_emprunts from emprunts partition (p2023);
alter table emprunts exchange partition p2023 with table emprunts_2023;
select count(*) as dans_emprunts from emprunts partition (p2023);
select count(*) as dans_archive from emprunts_2023;
prompt == Rattacher l'annee 2023
alter table emprunts exchange partition p2023 with table emprunts_2023;
select count(*) as dans_emprunts from emprunts partition (p2023);
drop table emprunts_2023 purge;
exit
SQL
```

<p class="res">Résultat</p>

```text
== Les partitions et leurs lignes

PARTITION_NAME                                                                                                                     NUM_ROWS
-------------------------------------------------------------------------------------------------------------------------------- ----------
P2023
P2024
P2025
P2026
PMAX
== Statistiques fraiches

PARTITION_NAME                                                                                                                     NUM_ROWS
-------------------------------------------------------------------------------------------------------------------------------- ----------
P2023                                                                                                                                 12396
P2024                                                                                                                                 12481
P2025                                                                                                                                 12128
P2026                                                                                                                                 10995
PMAX                                                                                                                                      0
== Detacher l'annee 2023

DANS_EMPRUNTS
-------------
        12396

DANS_EMPRUNTS
-------------
            0

DANS_ARCHIVE
------------
       12396
== Rattacher l'annee 2023

DANS_EMPRUNTS
-------------
        12396
```

Le détachement se fait par `ALTER TABLE ... EXCHANGE PARTITION ... WITH TABLE ...`. C'est une opération de métadonnées : les lignes ne sont pas copiées, elles changent de propriétaire. La table d'archive doit avoir exactement la même structure, y compris les contraintes et l'identité. C'est ce qui rend l'opération si rapide — et si exigeante sur le DDL.

<div class="box clair" markdown="1">
En clair

Partitionner ne rend pas une requête magiquement rapide. Cela permet de **ne pas lire** ce qui ne concerne pas la requête, et de **détacher** un gros morceau sans `DELETE` massif. Si la requête ne filtre pas sur la clé de partitionnement, elle lira toutes les partitions.
</div>

## TP guidé

1. Ajoutez une partition pour 2027 en découpant `pmax`, puis insérez un emprunt daté de 2027 et vérifiez son partitionnement.
2. Remplacez l'index local par un index global sur `date_emprunt` et comparez les plans d'une requête par année.
3. Détachez 2024 dans une table d'archive, comptez les deux côtés, puis rattachez.
4. Interrogez `USER_TAB_PARTITIONS` et `USER_IND_PARTITIONS` pour lister les objets.

## Exercices

1. Pourquoi la borne `VALUES LESS THAN (DATE '2026-01-01')` et pas `LESS THAN OR EQUAL` ?
2. Une requête sans filtre sur `date_emprunt` peut-elle élaguer ?
3. Quel index sert une recherche par ISBN sans filtrer l'année ?
4. Que se passe-t-il si une ligne est datée de 2030 avec une partition `pmax` ?

## À retenir

- Le partitionnement par range découpe selon une clé ordonnée, souvent une date.
- L'élagage se voit dans le plan : `PARTITION RANGE SINGLE`, `ITERATOR`, `ALL`.
- `Pstart`/`Pstop` désignent des partitions, pas des valeurs.
- Index local = une partie par partition ; index global = un index pour toute la table.
- `EXCHANGE PARTITION` détache sans copier, à condition que les structures coïncident.

# Redis : cache et structures {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- mettre en place une lecture traversante (*cache-aside*) ;
- choisir une clé et une durée de vie ;
- distinguer hit, miss et expiration ;
- utiliser un hash, un ensemble trié et un ensemble simple.
</div>

## Le cache n'est pas une base

Une fiche de livre est lue beaucoup plus souvent qu'elle n'est écrite. C'est le profil idéal d'un cache : la première lecture paie la base, les suivantes trouvent une copie en mémoire. Redis stocke ici des chaînes JSON sous la clé `livre:json:<isbn>`, avec une durée de vie de 300 secondes.

La lecture traversante — *cache-aside* — tient en trois gestes : lire le cache, si absent lire la base et remplir le cache, si présent répondre directement. Le cache ne décide jamais : il accélère une réponse dont la base reste la source.

```java
public Fiche fiche(String isbn) throws Exception {
    Optional<String> enCache = cache.lire(isbn);
    if (enCache.isPresent()) {
        return new Fiche(enCache.get(), "cache");
    }
    Optional<Livre> livre = postgres.parIsbn(isbn);
    if (livre.isEmpty()) {
        throw new IllegalArgumentException("livre introuvable : " + isbn);
    }
    String json = livre.get().versJson(mapper);
    cache.ecrire(isbn, json, Config.ttlCache());
    return new Fiche(json, "base");
}
```

Le préfixe `livre:json:` n'est pas décoratif. Dans une première version, la fiche JSON et un hash utilisaient la même clé `livre:<isbn>` : Redis a refusé l'écriture avec `WRONGTYPE`. Séparer les espaces de noms est une règle de base, pas une coquetterie.

## Premier appel, second appel

```bash
redis_q flushdb >/dev/null
echo "== Premier appel : la base"
atelier fiche 9780000000042
echo "== Deuxieme appel : le cache"
atelier fiche 9780000000042
echo "== La cle posee dans Redis"
redis_q get livre:json:9780000000042
redis_q ttl livre:json:9780000000042
```

<p class="res">Résultat</p>

```text
== Premier appel : la base
source   : base
duree    : 46187 us
ttl      : 300 s
json     : {"isbn":"9780000000042","titre":"La mer au bout de la nuit","auteur":"Adrien Malet","genre":"Fantasy","annee":2018,"disponible":true,"resume":"Auteur : Adrien Malet. Genre : Fantasy. Publication : 2018. Des poemes brefs, presque des instantanes.","emprunts":344,"creeLe":"2026-01-01T00:00:42"}
== Deuxieme appel : le cache
source   : cache
duree    : 6758 us
ttl      : 297 s
json     : {"isbn":"9780000000042","titre":"La mer au bout de la nuit","auteur":"Adrien Malet","genre":"Fantasy","annee":2018,"disponible":true,"resume":"Auteur : Adrien Malet. Genre : Fantasy. Publication : 2018. Des poemes brefs, presque des instantanes.","emprunts":344,"creeLe":"2026-01-01T00:00:42"}
== La cle posee dans Redis
{"isbn":"9780000000042","titre":"La mer au bout de la nuit","auteur":"Adrien Malet","genre":"Fantasy","annee":2018,"disponible":true,"resume":"Auteur : Adrien Malet. Genre : Fantasy. Publication : 2018. Des poemes brefs, presque des instantanes.","emprunts":344,"creeLe":"2026-01-01T00:00:42"}
296
```

La première lecture indique `source : base` et une durée de quelques dizaines de millisecondes, dominée par l'ouverture de la connexion et la requête. La seconde indique `source : cache` et une durée nettement plus courte. La clé est visible dans Redis, avec son TTL qui décroît — 296 secondes dans cet exemple.

Les durées ne sont pas une promesse : sur une autre machine, la base peut être plus rapide que Redis. Ce qui compte est la **source** affichée par l'application, et la présence de la clé avec son expiration.

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="400" viewBox="0 0 780 400" role="img">
<defs>
<marker id="ca-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="ca-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="ca-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="ca-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="ca-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="ca-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="ca-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="400.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Lecture traversante : la base reste la vérité</text><rect x="20.0" y="58.0" width="130.0" height="40.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.4"/><text x="85.0" y="83.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">client</text><line x1="85.0" y1="98.0" x2="85.0" y2="330.0" stroke="#8a96a3" stroke-width="1" stroke-dasharray="4 4"/><rect x="230.0" y="58.0" width="130.0" height="40.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.4"/><text x="295.0" y="83.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">ServiceCatalogue</text><line x1="295.0" y1="98.0" x2="295.0" y2="330.0" stroke="#8a96a3" stroke-width="1" stroke-dasharray="4 4"/><rect x="440.0" y="58.0" width="130.0" height="40.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.4"/><text x="505.0" y="83.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">Redis</text><line x1="505.0" y1="98.0" x2="505.0" y2="330.0" stroke="#8a96a3" stroke-width="1" stroke-dasharray="4 4"/><rect x="640.0" y="58.0" width="130.0" height="40.0" rx="8" fill="#e6eef6" stroke="#0f3a5f" stroke-width="1.4"/><text x="705.0" y="83.0" font-family="Segoe UI, Arial, sans-serif" font-size="10.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">PostgreSQL</text><line x1="705.0" y1="98.0" x2="705.0" y2="330.0" stroke="#8a96a3" stroke-width="1" stroke-dasharray="4 4"/><line x1="85.0" y1="126.0" x2="295.0" y2="126.0" stroke="#2f7ed8" stroke-width="1.8" marker-end="url(#ca-b)"/><text x="190.0" y="118.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#2f7ed8" font-weight="400" text-anchor="middle">fiche(isbn)</text><line x1="295.0" y1="158.0" x2="505.0" y2="158.0" stroke="#d9472b" stroke-width="1.8" marker-end="url(#ca-r)"/><text x="400.0" y="150.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#d9472b" font-weight="400" text-anchor="middle">GET livre:json:isbn</text><text x="505.0" y="186.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#2e9b4f" font-weight="700" text-anchor="middle">hit</text><line x1="505.0" y1="204.0" x2="295.0" y2="204.0" stroke="#2e9b4f" stroke-width="1.8" marker-end="url(#ca-g)"/><text x="400.0" y="196.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#2e9b4f" font-weight="400" text-anchor="middle">json</text><line x1="295.0" y1="232.0" x2="705.0" y2="232.0" stroke="#0f3a5f" stroke-width="1.8" marker-end="url(#ca-a)"/><text x="500.0" y="224.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#0f3a5f" font-weight="400" text-anchor="middle">miss : SELECT ...</text><line x1="705.0" y1="258.0" x2="295.0" y2="258.0" stroke="#0f3a5f" stroke-width="1.8" marker-end="url(#ca-a)"/><text x="500.0" y="250.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#0f3a5f" font-weight="400" text-anchor="middle">Livre</text><line x1="295.0" y1="286.0" x2="505.0" y2="286.0" stroke="#d9472b" stroke-width="1.8" marker-end="url(#ca-r)"/><text x="400.0" y="278.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#d9472b" font-weight="400" text-anchor="middle">SETEX 300 s</text><line x1="295.0" y1="314.0" x2="85.0" y2="314.0" stroke="#2f7ed8" stroke-width="1.8" marker-end="url(#ca-b)"/><text x="190.0" y="306.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#2f7ed8" font-weight="400" text-anchor="middle">json</text><text x="390.0" y="360.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.8" fill="#0f3a5f" font-weight="600" text-anchor="middle">Une écriture passe par l'application : UPDATE, invalidation, réindexation.</text><text x="390.0" y="378.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">Une modification faite hors de l'application laisse le cache et l'index en retard.</text>
</svg>
<figcaption>Une lecture trouve le cache ou retombe sur la base ; l'écriture doit invalider la copie.</figcaption>
</figure>
</figure>

## Expiration, hit et miss

`keyspace_hits` et `keyspace_misses` comptent les accès aux clés. Attention : la commande `TTL` compte aussi. Le script fait deux lectures puis affiche les compteurs ; on observe trois hits et un miss, alors qu'on attendrait deux hits et un miss. La troisième « lecture » est le `TTL` demandé par l'affichage de la fiche : la clé existe, donc c'est un hit.

```bash
redis_q config resetstat >/dev/null
redis_q flushdb >/dev/null
echo "== Lecture 1 : cache vide"
atelier fiche 9780000000042
echo "== Lecture 2 : cache chaud"
atelier fiche 9780000000042
redis_q info stats | grep -E 'keyspace_(hits|misses)'
echo "== Invalidation explicite"
atelier invalider 9780000000042
atelier fiche 9780000000042
redis_q info stats | grep -E 'keyspace_(hits|misses)'
redis_q ttl livre:json:9780000000042
```

<p class="res">Résultat</p>

```text
== Lecture 1 : cache vide
source   : base
duree    : 47684 us
ttl      : 300 s
json     : {"isbn":"9780000000042","titre":"La mer au bout de la nuit","auteur":"Adrien Malet","genre":"Fantasy","annee":2018,"disponible":true,"resume":"Auteur : Adrien Malet. Genre : Fantasy. Publication : 2018. Des poemes brefs, presque des instantanes.","emprunts":344,"creeLe":"2026-01-01T00:00:42"}
== Lecture 2 : cache chaud
source   : cache
duree    : 5906 us
ttl      : 298 s
json     : {"isbn":"9780000000042","titre":"La mer au bout de la nuit","auteur":"Adrien Malet","genre":"Fantasy","annee":2018,"disponible":true,"resume":"Auteur : Adrien Malet. Genre : Fantasy. Publication : 2018. Des poemes brefs, presque des instantanes.","emprunts":344,"creeLe":"2026-01-01T00:00:42"}
keyspace_hits:3
keyspace_misses:1
== Invalidation explicite
cache    : 9780000000042 invalide
source   : base
duree    : 33709 us
ttl      : 300 s
json     : {"isbn":"9780000000042","titre":"La mer au bout de la nuit","auteur":"Adrien Malet","genre":"Fantasy","annee":2018,"disponible":true,"resume":"Auteur : Adrien Malet. Genre : Fantasy. Publication : 2018. Des poemes brefs, presque des instantanes.","emprunts":344,"creeLe":"2026-01-01T00:00:42"}
keyspace_hits:4
keyspace_misses:2
298
```

Après l'invalidation, la lecture suivante repart de la base, et les compteurs augmentent d'un miss (le `GET`) et d'un hit (le `TTL` sur la clé recréée). Le TTL affiché à la fin est celui de la nouvelle copie. Un cache sans expiration est une fuite de mémoire ; une expiration trop courte fait retomber sur la base trop souvent.

## Hash, ensemble trié, ensemble

Toutes les données ne sont pas des fiches JSON. Redis propose des structures : un hash pour les champs d'un objet, un ensemble trié pour un classement, un ensemble simple pour l'appartenance. Le script alimente les trois à partir d'un livre.

```java
public void structures(Livre livre) {
    Map<String, String> champs = new LinkedHashMap<>();
    champs.put("titre", livre.titre());
    champs.put("auteur", livre.auteur());
    champs.put("annee", Integer.toString(livre.annee()));
    commandes.hset("livre:" + livre.isbn(), champs);
    commandes.zadd(CleCache.NOUVEAUTES, livre.annee(), livre.isbn());
    commandes.sadd(CleCache.GENRES, livre.genre());
}
```

```bash
echo "== Alimenter un hash, un zset et un set"
atelier structures 9780000000042
atelier structures 9780000000100
echo "== Le hash du livre"
redis_q hgetall livre:9780000000042
echo "== Les nouveautes (zset, score = annee)"
redis_q zrevrange nouveautes 0 2 withscores
echo "== Les genres vus (set)"
redis_q smembers genres
```

<p class="res">Résultat</p>

```text
== Alimenter un hash, un zset et un set
hash     : livre:9780000000042 -> La mer au bout de la nuit (2018)
zset     : nouveautes -> 9780000000042=2018
set      : genres -> [Fantasy]
hash     : livre:9780000000100 -> Le livre de la mer (1971)
zset     : nouveautes -> 9780000000042=2018, 9780000000100=1971
set      : genres -> [Fantasy, Poesie]
== Le hash du livre
titre
La mer au bout de la nuit
auteur
Adrien Malet
annee
2018
== Les nouveautes (zset, score = annee)
9780000000042
2018
9780000000100
1971
== Les genres vus (set)
Poesie
Fantasy
```

Le hash `livre:<isbn>` garde trois champs ; le zset `nouveautes` classe les ISBN par année, du plus récent au plus ancien ; le set `genres` retient les genres rencontrés. Ces structures sont des vues dérivées : elles peuvent être reconstruites depuis PostgreSQL. C'est ce qui les rend sûres — et ce qui impose de savoir les rebâtir.

<div class="box piege" markdown="1">
Piège — le cache qui ment

Un cache remplit au moment T, une mise à jour a lieu à T+1 hors de l'application, et le cache continue de servir l'ancienne valeur jusqu'à expiration. C'est exactement la dérive du chapitre 9. La durée de vie limite les dégâts ; l'invalidation explicite les supprime. Les deux ensemble sont la bonne réponse.
</div>

## TP guidé

1. Lisez la même fiche trois fois et affichez `INFO stats` après chaque lecture. Expliquez chaque incrément.
2. Changez le TTL à 10 secondes, attendez l'expiration, relisez, et vérifiez que la source redevient `base`.
3. Ajoutez un champ au hash et relisez-le avec `HGETALL`.
4. Videz Redis avec `FLUSHDB` et vérifiez que l'application continue de répondre.

## Exercices

1. Pourquoi la clé contient-elle le préfixe `livre:json:` ?
2. Que se passe-t-il si deux clients lisent la même fiche absente en même temps ?
3. Un zset classe par score ; comment obtenir les dix ISBN les plus récents ?
4. Pourquoi `TTL` compte-t-il comme un hit ?

## À retenir

- Le cache accélère une lecture ; il ne remplace pas la source.
- *Cache-aside* : lire le cache, sinon la base, puis remplir.
- Le TTL borne la dérive ; l'invalidation la supprime.
- Hash, zset et set répondent à des questions différentes.
- Toute structure dérivée doit pouvoir être reconstruite depuis PostgreSQL.

# Elasticsearch : indexer et chercher {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- déclarer un mapping explicite plutôt que le laisser deviner ;
- comprendre ce qu'un analyseur français fait aux mots ;
- écrire une recherche `multi_match` précise ;
- paginer avec `search_after` et agréger sans rapatrier les documents.
</div>

## Un index, un mapping

Elasticsearch stocke des documents JSON dans un index. Sans mapping, il devine les types : un ISBN devient un nombre, une date devient une chaîne, et les comparaisons changent de sens. L'atelier déclare donc les types : `keyword` pour les identifiants et les genres, `text` avec analyseur français pour le titre et le résumé, `integer` pour l'année et les emprunts.

```java
private static final String MAPPING = """
        {
          "settings": {
            "number_of_shards": 1,
            "number_of_replicas": 0,
            "analysis": { "analyzer": { "francais": { "type": "french" } } }
          },
          "mappings": {
            "properties": {
              "isbn":       { "type": "keyword" },
              "titre":      { "type": "text", "analyzer": "francais",
                              "fields": { "keyword": { "type": "keyword" } } },
              "auteur":     { "type": "keyword" },
              "genre":      { "type": "keyword" },
              "annee":      { "type": "integer" },
              "disponible": { "type": "boolean" },
              "resume":     { "type": "text", "analyzer": "francais" },
              "emprunts":   { "type": "integer" },
              "creeLe":     { "type": "date" }
            }
          }
        }
        """;
```

`keyword` signifie « valeur exacte, non découpée » : parfait pour `isbn`, `genre`, `auteur`. `text` signifie « découpé en mots, normalisé » : parfait pour chercher dans un titre. Le sous-champ `titre.keyword` garde la valeur exacte pour les tris et les agrégations.

## L'analyseur français

```bash
echo "== Le mapping declare a l'indexation"
es_q "$ES_URL/livres/_mapping" | joli
echo "== L'analyseur francais en action"
atelier analyser "Les bibliothèques françaises proposent des chevaux"
```

<p class="res">Résultat</p>

```text
== Le mapping declare a l'indexation
{
  "livres": {
    "mappings": {
      "properties": {
        "annee": {
          "type": "integer"
        },
        "auteur": {
          "type": "keyword"
        },
        "creeLe": {
          "type": "date"
        },
        "disponible": {
          "type": "boolean"
        },
        "emprunts": {
          "type": "integer"
        },
        "genre": {
          "type": "keyword"
        },
        "isbn": {
          "type": "keyword"
        },
        "resume": {
          "type": "text",
          "analyzer": "francais"
        },
        "titre": {
          "type": "text",
          "fields": {
            "keyword": {
              "type": "keyword"
            }
          },
          "analyzer": "francais"
        }
      }
    }
  }
}
== L'analyseur francais en action
{"tokens":[{"token":"bibliothequ","start_offset":4,"end_offset":17,"type":"<ALPHANUM>","position":1},{"token":"francais","start_offset":18,"end_offset":28,"type":"<ALPHANUM>","position":2},{"token":"proposent","start_offset":29,"end_offset":38,"type":"<ALPHANUM>","position":3},{"token":"cheval","start_offset":43,"end_offset":50,"type":"<ALPHANUM>","position":5}]}
```

L'analyseur découpe puis normalise. « bibliothèques » devient `bibliothequ` (les accents tombent, le pluriel est ramené au singulier), « françaises » devient `francais`, « chevaux » devient `cheval`. C'est pour cela qu'une recherche sur « cheval » trouve un texte qui parle de « chevaux ». Un analyseur anglais ne ferait pas ce travail.

<div class="box clair" markdown="1">
En clair

À l'indexation, le texte est analysé ; à la recherche, la requête est analysée avec le même analyseur. Si les deux analyseurs diffèrent, les mots ne se rencontrent pas. C'est la première cause de « zéro résultat » dans un moteur de recherche.
</div>

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="410" viewBox="0 0 780 410" role="img">
<defs>
<marker id="el-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="el-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="el-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="el-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="el-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="el-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="el-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="410.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Indexer, analyser, chercher : trois moments distincts</text><rect x="30.0" y="60.0" width="150.0" height="80.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="1.6"/><text x="105.0" y="86.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#0f3a5f" font-weight="700" text-anchor="middle">PostgreSQL</text><text x="105.0" y="106.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">200 000 lignes</text><text x="105.0" y="124.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">lues par lots</text><line x1="180.0" y1="100.0" x2="280.0" y2="100.0" stroke="#2f7ed8" stroke-width="2" marker-end="url(#el-b)"/><text x="230.0" y="92.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#2f7ed8" font-weight="400" text-anchor="middle">_bulk</text><rect x="280.0" y="60.0" width="180.0" height="80.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.6"/><text x="370.0" y="86.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">index livres</text><text x="370.0" y="106.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">mapping explicite</text><text x="370.0" y="124.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">analyseur français</text><text x="370.0" y="160.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">titre^2, resume</text><line x1="460.0" y1="100.0" x2="560.0" y2="100.0" stroke="#c26a00" stroke-width="2" marker-end="url(#el-o)"/><text x="510.0" y="92.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#c26a00" font-weight="400" text-anchor="middle">_analyze</text><rect x="560.0" y="60.0" width="190.0" height="80.0" rx="8" fill="#ffffff" stroke="#c26a00" stroke-width="1.6"/><text x="655.0" y="82.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">Les bibliothèques</text><text x="655.0" y="100.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">françaises ...</text><text x="655.0" y="122.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">bibliothequ · francais</text><rect x="30.0" y="190.0" width="340.0" height="150.0" rx="8" fill="#ffffff" stroke="#7b4bb3" stroke-width="1.4"/><text x="200.0" y="214.0" font-family="Consolas, 'Courier New', monospace" font-size="11" fill="#7b4bb3" font-weight="700" text-anchor="middle">requête multi_match</text><text x="200.0" y="238.0" font-family="Consolas, 'Courier New', monospace" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">"bout de la nuit"</text><text x="200.0" y="260.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">operator = and</text><text x="200.0" y="282.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">highlight titre</text><text x="200.0" y="310.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">→ 1 document, ISBN 42</text><rect x="410.0" y="190.0" width="340.0" height="150.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.4"/><text x="580.0" y="214.0" font-family="Segoe UI, Arial, sans-serif" font-size="11" fill="#2e9b4f" font-weight="700" text-anchor="middle">pagination stable</text><text x="580.0" y="238.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">sort : _score desc, isbn asc</text><text x="580.0" y="260.0" font-family="Consolas, 'Courier New', monospace" font-size="9" fill="#1f2328" font-weight="400" text-anchor="middle">search_after [score, isbn]</text><text x="580.0" y="282.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">pas d'OFFSET profond</text><text x="580.0" y="310.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">agrégations : genres, années</text><text x="390.0" y="378.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.8" fill="#0f3a5f" font-weight="600" text-anchor="middle">L'analyseur découpe et normalise ; le mapping fige les types ; le score ordonne.</text><text x="390.0" y="396.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#8a96a3" font-weight="400" text-anchor="middle">Le cache de requête n'est pas la source de vérité : l'index se reconstruit.</text>
</svg>
<figcaption>Indexer, analyser et chercher sont trois moments : le mapping décide, l'analyseur normalise, la requête ordonne.</figcaption>
</figure>
</figure>

## Chercher deux mots

Une recherche `multi_match` sur `titre^2` et `resume` donne plus de poids au titre. `operator = and` exige que tous les termes soient présents : sans lui, « mer nuit » ramènerait tous les livres qui parlent de la mer **ou** de la nuit.

```bash
echo "== Deux mots, tous deux exiges (operator=and)"
atelier recherche "mer nuit" 3
echo "== Une expression rare : le titre du livre 42"
atelier recherche "bout de la nuit" 3
```

<p class="res">Résultat</p>

```text
== Deux mots, tous deux exiges (operator=and)
{"took":128,"timed_out":false,"_shards":{"total":1,"successful":1,"skipped":0,"failed":0},"hits":{"total":{"value":666,"relation":"eq"},"max_score":10.772801,"hits":[{"_index":"livres","_id":"9780000000587","_score":10.772801,"_source":{"isbn":"9780000000587","titre":"La nuit de la mer","auteur":"Fatou Ndiaye","genre":"Fantasy","annee":1982},"highlight":{"titre":["La <em>nuit</em> de la <em>mer</em>"]}},{"_index":"livres","_id":"9780000000625","_score":10.772801,"_source":{"isbn":"9780000000625","titre":"La nuit de la mer","auteur":"Felix Arnaud","genre":"Science-fiction","annee":1989},"highlight":{"titre":["La <em>nuit</em> de la <em>mer</em>"]}},{"_index":"livres","_id":"9780000000977","_score":10.772801,"_source":{"isbn":"9780000000977","titre":"La mer de la nuit","auteur":"Sami Haddad","genre":"Fantasy","annee":1961},"highlight":{"titre":["La <em>mer</em> de la <em>nuit</em>"]}}]}}
== Une expression rare : le titre du livre 42
{"took":7,"timed_out":false,"_shards":{"total":1,"successful":1,"skipped":0,"failed":0},"hits":{"total":{"value":1,"relation":"eq"},"max_score":25.95773,"hits":[{"_index":"livres","_id":"9780000000042","_score":25.95773,"_source":{"isbn":"9780000000042","titre":"La mer au bout de la nuit","auteur":"Adrien Malet","genre":"Fantasy","annee":2018},"highlight":{"titre":["La mer au <em>bout</em> de la <em>nuit</em>"]}}]}}
```

La première requête ramène 666 documents : les titres construits par le générateur se ressemblent. La seconde, sur une expression rare, ramène exactement un document — le livre 42 — avec le surlignage des termes. `track_total_hits` force le comptage exact ; sans lui, Elasticsearch plafonne le total à 10 000.

## Paginer et agréger

`from`/`size` ne convient pas aux pages profondes : Elasticsearch doit trier puis jeter les documents précédents. `search_after` reprend après un couple de tri, ici `(_score, isbn)`. Le second critère rend l'ordre total, donc la pagination stable.

```bash
echo "== Page 1 : deux resultats"
atelier recherche "mer nuit" 2
echo "== Page 2 : reprendre apres le dernier de la page 1"
atelier recherche-apres "mer nuit" 2 10.772801 9780000000625
echo "== Agregations : genres et annees"
atelier agregation
```

<p class="res">Résultat</p>

```text
== Page 1 : deux resultats
{"took":5,"timed_out":false,"_shards":{"total":1,"successful":1,"skipped":0,"failed":0},"hits":{"total":{"value":666,"relation":"eq"},"max_score":10.772801,"hits":[{"_index":"livres","_id":"9780000000587","_score":10.772801,"_source":{"isbn":"9780000000587","titre":"La nuit de la mer","auteur":"Fatou Ndiaye","genre":"Fantasy","annee":1982},"highlight":{"titre":["La <em>nuit</em> de la <em>mer</em>"]}},{"_index":"livres","_id":"9780000000625","_score":10.772801,"_source":{"isbn":"9780000000625","titre":"La nuit de la mer","auteur":"Felix Arnaud","genre":"Science-fiction","annee":1989},"highlight":{"titre":["La <em>nuit</em> de la <em>mer</em>"]}}]}}
== Page 2 : reprendre apres le dernier de la page 1
{"took":18,"timed_out":false,"_shards":{"total":1,"successful":1,"skipped":0,"failed":0},"hits":{"total":{"value":666,"relation":"eq"},"max_score":null,"hits":[{"_index":"livres","_id":"9780000000977","_score":10.772801,"_source":{"isbn":"9780000000977","titre":"La mer de la nuit","auteur":"Sami Haddad","genre":"Fantasy","annee":1961},"highlight":{"titre":["La <em>mer</em> de la <em>nuit</em>"]},"sort":[10.772801,"9780000000977"]},{"_index":"livres","_id":"9780000001889","_score":10.772801,"_source":{"isbn":"9780000001889","titre":"La mer de la nuit","auteur":"Ivan Petrov","genre":"Policier","annee":1982},"highlight":{"titre":["La <em>mer</em> de la <em>nuit</em>"]},"sort":[10.772801,"9780000001889"]}]}}
== Agregations : genres et annees
{"took":94,"timed_out":false,"_shards":{"total":1,"successful":1,"skipped":0,"failed":0},"hits":{"total":{"value":10000,"relation":"gte"},"max_score":null,"hits":[]},"aggregations":{"annees":{"count":200000,"min":1950.0,"max":2026.0,"avg":1988.009855,"sum":3.97601971E8},"par_genre":{"doc_count_error_upper_bound":0,"sum_other_doc_count":0,"buckets":[{"key":"Jeunesse","doc_count":25192},{"key":"Roman","doc_count":25173},{"key":"Essai","doc_count":25166},{"key":"Histoire","doc_count":25141},{"key":"Poesie","doc_count":25100},{"key":"Fantasy","doc_count":24753},{"key":"Policier","doc_count":24740},{"key":"Science-fiction","doc_count":24735}]}}}
```

La page 1 rend deux documents ; la page 2 reprend au troisième, avec les mêmes scores. Les agrégations, elles, ne rendent aucun document (`size: 0`) : huit genres et les statistiques d'année. Le total affiché dans cette réponse est `10000` avec la relation `gte`, parce que la requête d'agrégation ne demande pas `track_total_hits` : le moteur s'arrête à son plafond par défaut. Les agrégations, elles, portent sur les 200 000 documents (`count: 200000`).

<div class="box piege" markdown="1">
Piège — l'index n'est pas la base

Un document supprimé dans PostgreSQL reste dans l'index jusqu'à réindexation. Un champ ajouté au mapping ne remplit pas les documents existants. Un `refresh` manuel rend les écritures visibles, mais ne répare pas les données. L'index est une copie : il faut le reconstruire, pas le corriger à la main.
</div>

## TP guidé

1. Ajoutez un champ `langue` au modèle, au mapping et à l'indexation ; réindexez et vérifiez le mapping.
2. Comparez une recherche avec `operator = or` et `and` sur « mer nuit ».
3. Paginez trois pages de deux résultats avec `search_after`.
4. Ajoutez une agrégation `avg` sur `emprunts` et vérifiez le résultat.

## Exercices

1. Pourquoi `isbn` est-il en `keyword` et pas en `text` ?
2. Que fait l'analyseur français de « bibliothèques françaises » ?
3. Pourquoi `track_total_hits` est-il nécessaire pour un comptage exact ?
4. Pourquoi `search_after` exige-t-il un ordre total ?

## À retenir

- Le mapping fige les types ; le deviner est un risque.
- `keyword` = valeur exacte ; `text` = mots analysés.
- L'analyseur français normalise accents et pluriels.
- `operator = and` rend la recherche précise.
- `search_after` pagine sans coût croissant ; les agrégations ne rapatrient rien.

# La cohérence des copies {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- provoquer une dérive entre la base, le cache et l'index ;
- réparer par l'application : mise à jour, invalidation, réindexation ;
- reconstruire entièrement les copies depuis la source ;
- choisir le bon geste selon l'ampleur de la dérive.
</div>

## Trois copies, une vérité

PostgreSQL, Redis et Elasticsearch contiennent des représentations du même livre. La base est la vérité ; les deux autres sont des copies. Tant que toutes les écritures passent par l'application, elle peut mettre à jour la base, invalider le cache et réindexer le document dans le même geste. Dès qu'une écriture contourne l'application, les copies divergent.

<figure class="schema">
<figure class="schema">
<svg xmlns="http://www.w3.org/2000/svg" width="780" height="420" viewBox="0 0 780 420" role="img">
<defs>
<marker id="co-a" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#0f3a5f"/></marker>
<marker id="co-r" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#d9472b"/></marker>
<marker id="co-g" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2e9b4f"/></marker>
<marker id="co-b" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#2f7ed8"/></marker>
<marker id="co-o" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#c26a00"/></marker>
<marker id="co-p" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#7b4bb3"/></marker>
<marker id="co-y" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path d="M0,0 L10,5 L0,10 z" fill="#8a96a3"/></marker>
</defs><rect x="0.0" y="0.0" width="780.0" height="420.0" rx="8" fill="#f4f5f7" stroke="#f4f5f7" stroke-width="0"/><text x="390.0" y="28.0" font-family="Segoe UI, Arial, sans-serif" font-size="15" fill="#0f3a5f" font-weight="600" text-anchor="middle">Une source, deux copies, trois gestes de réparation</text><rect x="290.0" y="70.0" width="200.0" height="90.0" rx="8" fill="#ffffff" stroke="#0f3a5f" stroke-width="2"/><text x="390.0" y="96.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">PostgreSQL</text><text x="390.0" y="118.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">source de vérité</text><text x="390.0" y="138.0" font-family="Consolas, 'Courier New', monospace" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">UPDATE, INSERT, DELETE</text><rect x="60.0" y="220.0" width="200.0" height="90.0" rx="8" fill="#ffffff" stroke="#d9472b" stroke-width="1.8"/><text x="160.0" y="246.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#d9472b" font-weight="700" text-anchor="middle">Redis</text><text x="160.0" y="268.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">copie des fiches</text><text x="160.0" y="288.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">TTL 300 s</text><rect x="520.0" y="220.0" width="200.0" height="90.0" rx="8" fill="#ffffff" stroke="#2e9b4f" stroke-width="1.8"/><text x="620.0" y="246.0" font-family="Segoe UI, Arial, sans-serif" font-size="12.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">Elasticsearch</text><text x="620.0" y="268.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#1f2328" font-weight="400" text-anchor="middle">copie indexée</text><text x="620.0" y="288.0" font-family="Segoe UI, Arial, sans-serif" font-size="9" fill="#8a96a3" font-weight="400" text-anchor="middle">200 000 documents</text><line x1="330.0" y1="160.0" x2="160.0" y2="220.0" stroke="#d9472b" stroke-width="1.8" stroke-dasharray="5 3" marker-end="url(#co-r)"/><text x="220.0" y="186.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#d9472b" font-weight="400" text-anchor="middle">cache</text><line x1="450.0" y1="160.0" x2="620.0" y2="220.0" stroke="#2e9b4f" stroke-width="1.8" stroke-dasharray="5 3" marker-end="url(#co-g)"/><text x="560.0" y="186.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#2e9b4f" font-weight="400" text-anchor="middle">index</text><text x="160.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#d9472b" font-weight="700" text-anchor="middle">invalider</text><text x="390.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#2e9b4f" font-weight="700" text-anchor="middle">réindexer</text><text x="620.0" y="330.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.5" fill="#0f3a5f" font-weight="700" text-anchor="middle">resynchroniser</text><text x="160.0" y="348.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">supprime la fiche</text><text x="390.0" y="348.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">un document</text><text x="620.0" y="348.0" font-family="Segoe UI, Arial, sans-serif" font-size="8.8" fill="#8a96a3" font-weight="400" text-anchor="middle">tout, depuis la base</text><line x1="60.0" y1="372.0" x2="720.0" y2="372.0" stroke="#8a96a3" stroke-width="1" stroke-dasharray="6 4"/><text x="390.0" y="394.0" font-family="Segoe UI, Arial, sans-serif" font-size="9.6" fill="#0f3a5f" font-weight="600" text-anchor="middle">Toute écriture hors application crée une dérive ; la réparation part toujours de PostgreSQL.</text>
</svg>
<figcaption>La base décide ; le cache et l'index recopient ; trois gestes de réparation, du plus petit au plus grand.</figcaption>
</figure>
</figure>

## Provoquer la dérive

Le script lit une fiche — elle entre en cache —, puis modifie le titre directement en SQL, sans passer par l'application. La fiche suivante est servie par le cache : elle affiche l'ancien titre. La recherche Elasticsearch ne connaît pas la correction : elle ne trouve aucun document.

```bash
redis_q flushdb
echo "== La fiche en cache"
atelier fiche 9780000000042
echo "== Mise a jour faite hors de l'application"
psql_q -c "UPDATE livres SET titre = 'La mer au bout de la nuit, edition corrigee' WHERE isbn = '9780000000042';"
echo "== La fiche relue : le cache ignore la correction"
atelier fiche 9780000000042
echo "== L'index ne connait pas la correction"
atelier recherche "edition corrigee" 3
```

<p class="res">Résultat</p>

```text
OK
== La fiche en cache
source   : base
duree    : 48548 us
ttl      : 300 s
json     : {"isbn":"9780000000042","titre":"La mer au bout de la nuit","auteur":"Adrien Malet","genre":"Fantasy","annee":2018,"disponible":true,"resume":"Auteur : Adrien Malet. Genre : Fantasy. Publication : 2018. Des poemes brefs, presque des instantanes.","emprunts":344,"creeLe":"2026-01-01T00:00:42"}
== Mise a jour faite hors de l'application
== La fiche relue : le cache ignore la correction
source   : cache
duree    : 6182 us
ttl      : 297 s
json     : {"isbn":"9780000000042","titre":"La mer au bout de la nuit","auteur":"Adrien Malet","genre":"Fantasy","annee":2018,"disponible":true,"resume":"Auteur : Adrien Malet. Genre : Fantasy. Publication : 2018. Des poemes brefs, presque des instantanes.","emprunts":344,"creeLe":"2026-01-01T00:00:42"}
== L'index ne connait pas la correction
{"took":4,"timed_out":false,"_shards":{"total":1,"successful":1,"skipped":0,"failed":0},"hits":{"total":{"value":0,"relation":"eq"},"max_score":null,"hits":[]}}
```

C'est le scénario classique d'une intervention d'exploitation : un correctif SQL urgent, un script de migration, un import. L'application n'a aucun moyen de le savoir. Le cache a une excuse — il a un TTL —, l'index n'en a pas : il restera faux jusqu'à réindexation.

## Réparer par l'application

La correction passe par la méthode prévue : `mettreAJour` écrit dans PostgreSQL, invalide la clé Redis et réindexe le document Elasticsearch. Les trois gestes sont dans la même méthode, ce qui rend l'ordre explicite : la base d'abord, les copies ensuite.

```java
public boolean mettreAJour(String isbn, String titre) throws Exception {
    boolean modifie = postgres.mettreAJourTitre(isbn, titre) > 0;
    if (modifie) {
        cache.invalider(isbn);
        postgres.parIsbn(isbn).ifPresent(l -> {
            try {
                elastic.reindexer(l);
            } catch (Exception e) {
                throw new IllegalStateException("reindexation impossible", e);
            }
        });
    }
    return modifie;
}
```

```bash
echo "== La correction passe par l'application"
atelier mettre-a-jour 9780000000042 "La mer au bout de la nuit, edition corrigee"
echo "== La fiche relue : la base, puis le cache"
atelier fiche 9780000000042
atelier fiche 9780000000042
echo "== L'index retrouve la correction"
atelier recherche "edition corrigee" 3
```

<p class="res">Résultat</p>

```text
== La correction passe par l'application
postgres : 1 ligne mise a jour
cache    : fiche 9780000000042 invalidee
elastic  : document 9780000000042 reindexe
== La fiche relue : la base, puis le cache
source   : base
duree    : 43069 us
ttl      : 300 s
json     : {"isbn":"9780000000042","titre":"La mer au bout de la nuit, edition corrigee","auteur":"Adrien Malet","genre":"Fantasy","annee":2018,"disponible":true,"resume":"Auteur : Adrien Malet. Genre : Fantasy. Publication : 2018. Des poemes brefs, presque des instantanes.","emprunts":344,"creeLe":"2026-01-01T00:00:42"}
source   : cache
duree    : 6816 us
ttl      : 298 s
json     : {"isbn":"9780000000042","titre":"La mer au bout de la nuit, edition corrigee","auteur":"Adrien Malet","genre":"Fantasy","annee":2018,"disponible":true,"resume":"Auteur : Adrien Malet. Genre : Fantasy. Publication : 2018. Des poemes brefs, presque des instantanes.","emprunts":344,"creeLe":"2026-01-01T00:00:42"}
== L'index retrouve la correction
{"took":5,"timed_out":false,"_shards":{"total":1,"successful":1,"skipped":0,"failed":0},"hits":{"total":{"value":1,"relation":"eq"},"max_score":32.686356,"hits":[{"_index":"livres","_id":"9780000000042","_score":32.686356,"_source":{"isbn":"9780000000042","titre":"La mer au bout de la nuit, edition corrigee","auteur":"Adrien Malet","genre":"Fantasy","annee":2018},"highlight":{"titre":["La mer au bout de la nuit, <em>edition</em> <em>corrigee</em>"]}}]}}
```

La fiche relue affiche la nouvelle valeur, d'abord depuis la base, puis depuis le cache. La recherche retrouve le document. L'ordre compte : si l'on réindexait avant d'écrire en base, un lecteur pourrait voir dans l'index une valeur que la base n'a pas encore.

## Tout reconstruire

Quand la dérive est trop large — un import massif, un mapping changé, un index corrompu —, on ne répare pas document par document. On vide le cache, on recrée l'index et on réindexe tout depuis PostgreSQL. C'est plus long, mais c'est déterministe : le résultat ne dépend que de la source.

```bash
echo "== Reconstruction complete depuis PostgreSQL"
atelier resynchroniser
echo "== La correction survit a la reconstruction"
atelier recherche "edition corrigee" 3
redis_q dbsize
```

<p class="res">Résultat</p>

```text
== Reconstruction complete depuis PostgreSQL
elastic  : index reconstruit (200000 documents)
redis    : cache vide
postgres : 200000 livres
elastic  : 200000 documents
redis    : 0 cles
oracle   : 48000 emprunts
== La correction survit a la reconstruction
{"took":4,"timed_out":false,"_shards":{"total":1,"successful":1,"skipped":0,"failed":0},"hits":{"total":{"value":1,"relation":"eq"},"max_score":32.686317,"hits":[{"_index":"livres","_id":"9780000000042","_score":32.686317,"_source":{"isbn":"9780000000042","titre":"La mer au bout de la nuit, edition corrigee","auteur":"Adrien Malet","genre":"Fantasy","annee":2018},"highlight":{"titre":["La mer au bout de la nuit, <em>edition</em> <em>corrigee</em>"]}}]}}
0
```

La resynchronisation affiche les quatre compteurs : 200 000 livres en base, 200 000 documents dans l'index, zéro clé Redis, 48 000 emprunts Oracle. La correction du titre survit, parce qu'elle était en base. Le cache repart vide : il se remplira à la prochaine lecture.

<div class="box piege" markdown="1">
Piège — écrire deux fois

Écrire dans PostgreSQL **et** dans Elasticsearch sans ordre ni reprise est une double écriture. Si la seconde échoue, les deux copies divergent sans que personne ne le sache. La seule discipline tenable est : la base d'abord, les copies ensuite, avec une procédure de reconstruction qui part toujours de la base. Les files de messages et l'outbox pattern servent à rendre cette reprise fiable ; ils feront l'objet d'un autre tome.
</div>

## TP guidé

1. Modifiez un auteur directement en SQL, puis lisez la fiche et cherchez le livre. Combien de copies sont fausses ?
2. Répétez la manipulation, puis appelez `mettre-a-jour` avec le titre corrigé. Vérifiez les trois moteurs.
3. Videz Redis et vérifiez que la fiche se recharge depuis la base.
4. Lancez `resynchroniser` et comparez les compteurs avant et après.

## Exercices

1. Pourquoi faut-il invalider le cache **après** l'écriture en base, et non avant ?
2. Un index Elasticsearch peut-il être reconstruit sans arrêter l'application ?
3. Que se passe-t-il si la réindexation échoue après l'écriture en base ?
4. Pourquoi la resynchronisation vide-t-elle Redis plutôt que de le laisser tel quel ?

## À retenir

- Une source de vérité, des copies reconstructibles.
- Toute écriture hors application crée une dérive.
- Base d'abord, cache et index ensuite.
- Invalider répare une fiche ; réindexer répare un document ; resynchroniser répare tout.
- La reconstruction complète est l'ultime recours, et le seul geste réellement déterministe.

# Bilan et porte de vérification {.chap}

<div class="box objectifs" markdown="1">
Objectifs du chapitre

- rassembler les gestes du parcours dans un état vérifiable ;
- exécuter la porte des six contrôles ;
- savoir rejouer la campagne depuis zéro ;
- situer ce tome dans la suite de la série.
</div>

## L'état des quatre moteurs

À la fin du parcours, les compteurs doivent raconter la même histoire : PostgreSQL et Elasticsearch alignés, Redis vide après resynchronisation, Oracle stable. C'est le premier contrôle de la porte, et le plus simple à comprendre.

```bash
echo "== L'etat des quatre moteurs"
atelier etat
echo "== Le geste qui a change le plus : une lecture groupee"
atelier nplusun
echo "== Les index de PostgreSQL a la fin du parcours"
psql_q -c "SELECT indexname FROM pg_indexes WHERE tablename = 'livres' ORDER BY indexname;"
echo "== Le plan de la cle primaire"
psql_q -c "EXPLAIN SELECT * FROM livres WHERE isbn = '9780000000042';"
```

<p class="res">Résultat</p>

```text
== L'etat des quatre moteurs
postgres : 200000 livres
elastic  : 200000 documents
redis    : 0 cles
oracle   : 48000 emprunts
== Le geste qui a change le plus : une lecture groupee
tour 1 : 100 requetes 99,6 ms | 1 requete 13,7 ms
tour 2 : 100 requetes 83,0 ms | 1 requete 1,7 ms
tour 3 : 100 requetes 86,9 ms | 1 requete 1,3 ms
== Les index de PostgreSQL a la fin du parcours
         indexname         
---------------------------
 idx_livres_cree
 idx_livres_dispo_couvrant
 idx_livres_genre_annee
 idx_livres_titre
 idx_livres_titre_min
 idx_livres_titre_trgm
 livres_pkey
(7 rows)

== Le plan de la cle primaire
                                 QUERY PLAN                                 
----------------------------------------------------------------------------
 Index Scan using livres_pkey on livres  (cost=0.42..8.44 rows=1 width=183)
   Index Cond: ((isbn)::text = '9780000000042'::text)
(2 rows)
```

Le N+1 est rejoué une dernière fois : cent requêtes contre une lecture groupée. L'écart est le même qu'au chapitre 5 ; il ne dépend pas du nombre de livres, mais du nombre d'allers-retours. La liste des index montre ce qui a été construit : clé primaire, titre, composite, partiel couvrant, expression, trigramme, pagination. Sept index pour 200 000 lignes : ni trop, ni trop peu.

## La porte

Une porte est un script qui refuse de dire « terminé » tant que les preuves ne sont pas réunies. Ici, six contrôles réels, exécutés contre les quatre moteurs. Chacun interroge le système, pas un fichier de résultat.

```bash
python outils/verifier_bases.py
```

<p class="res">Résultat</p>

```text
1. comptes          ok     postgres=200000 elastic=200000
2. cle primaire     ok     le plan de la cle primaire passe par livres_pkey
3. index composite  ok     le plan genre + annee passe par idx_livres_genre_annee
4. cache            ok     premiere lecture en base, seconde dans le cache
5. partitions       ok     une annee ne lit que la partition 3 (Pstart=Pstop=3)
6. recherche        ok     « bout de la nuit » ramene 1 document, 9780000000042
porte : 6/6
```

| Contrôle | Ce qu'il prouve |
|---|---|
| comptes | PostgreSQL et Elasticsearch comptent 200 000 livres |
| clé primaire | la lecture par ISBN passe par `livres_pkey` |
| index composite | genre + année passe par `idx_livres_genre_annee` |
| cache | la première lecture vient de la base, la seconde du cache |
| partitions | Oracle n'ouvre qu'une partition (3..3) |
| recherche | Elasticsearch trouve le livre 42 |

La porte est volontairement modeste : elle ne prouve pas que le système est bon, elle prouve qu'il est **dans l'état décrit par le livre**. C'est déjà beaucoup. Une campagne qui passe cette porte sur une autre machine a de bonnes chances de reproduire les plans et les compteurs.

<div class="box clair" markdown="1">
Reproduire depuis zéro

```bash
cd livres/code/bibliotheque-bases
docker compose down -v
docker compose up -d --wait
python executer.py
```

`executer.py` supprime les volumes, redémarre les quatre moteurs, construit le jar avec les tests, exécute les 29 scripts et arrête les conteneurs. Les sorties restent dans `sorties/`. La porte peut ensuite être rejouée seule avec `python outils/verifier_bases.py`, à condition que les moteurs soient démarrés.
</div>

## Ce que le parcours a changé

Au début, une requête lisait 200 000 lignes pour en trouver une. À la fin, elle descend par un index et lit une page. Un `OFFSET` profond parcourait 180 000 entrées ; un curseur descend directement à la position. Cent lectures unitaires coûtaient quatre-vingts millisecondes ; une lecture groupée en coûte deux. Une table d'emprunts se détache par année sans copier une ligne. Une fiche se lit en mémoire, une recherche se pagine sans `OFFSET`, et les copies se réparent depuis la base.

Ce ne sont pas des recettes indépendantes : c'est une même discipline. **Mesurer** ce que le moteur fait, **choisir** la structure qui correspond à la question, **copier** ce qui doit être rapide, et **repartir** toujours de la source quand les copies doutent.

## Et après

Le tome suivant quitte la machine locale pour le cloud : émulation LocalStack, files S3, files d'attente, fonctions. Les mêmes questions reviendront — quelle source, quelles copies, comment réparer — avec un adversaire de plus : le réseau, qui peut échouer au milieu d'une écriture.

## TP guidé

1. Lancez la porte seule et vérifiez les six lignes.
2. Provoquez un échec : supprimez un index, relancez la porte, lisez le contrôle qui échoue.
3. Reconstruisez l'index et vérifiez que la porte repasse à 6/6.
4. Chronométrez une campagne complète et notez le temps de démarrage d'Oracle.

## Exercices

1. Pourquoi la porte vérifie-t-elle les compteurs avant les plans ?
2. Que prouve exactement le contrôle « cache » ?
3. Pourquoi la porte ne vérifie-t-elle pas le temps d'exécution ?
4. Quel contrôle échouerait si le mapping Elasticsearch était recréé sans réindexation ?

## À retenir

- Une porte transforme une affirmation en contrôle exécutable.
- Six contrôles suffisent à décrire l'état du banc d'essai.
- `executer.py` rejoue tout depuis des volumes neufs.
- Les plans et les compteurs sont reproductibles ; les durées, non.
- La suite de la série emmène ces questions dans le cloud.

# Annexe A — Corrigés des exercices {.annexe}

## Chapitre 1

1. `COPY` insère sans mettre à jour les statistiques ; `ANALYZE` les recalcule pour que les plans suivants soient crédibles.
2. Il faudrait lire des fiches (`atelier fiche <isbn>`). Le chargement ne le fait pas pour garder Redis vide et montrer le remplissage à l'usage.
3. Les commandes qui ne touchent que Redis ou Elasticsearch : `recherche`, `analyser`, `agregation`, et les lectures déjà en cache.

## Chapitre 2

1. L'index contient toutes les colonnes nécessaires et la visibilité est garantie par la carte de visibilité : aucune visite du heap n'est nécessaire.
2. La statistique de `annee` est périmée ; un `ANALYZE` la corrige.
3. Un hit peut être plus lent si la page est en mémoire mais le CPU saturé, ou si le cache est distant (aucun ici) ; les hits mesurent des pages, pas des nanosecondes.
4. Quand la requête lit une grande fraction de la table, ou quand aucune index n'est sélectif.

## Chapitre 3

1. PostgreSQL peut parcourir l'index entier et filtrer sur `genre` ; c'est un `Index Scan` moins efficace qu'avec le bon ordre, mais parfois moins cher qu'un `Seq Scan`.
2. Non : le prédicat de l'index est `disponible`, pas `NOT disponible`.
3. `INCLUDE` ne participe pas à l'ordre ni à la recherche ; il ne fait que couvrir. Une clé `titre` changerait l'ordre et la taille des entrées.
4. Un B-tree ne sait pas chercher un motif qui commence par un joker ; les trigrammes indexent des sous-chaînes de trois caractères.

## Chapitre 4

1. Chaque ISBN est unique : le nombre de valeurs distinctes est égal au nombre de lignes, encodé -1.
2. Les lignes d'une plage de dates sont physiquement voisines : un parcours d'index lira peu de pages.
3. Les deux : `VACUUM` récupère l'espace et maintient la visibilité, `ANALYZE` met à jour les statistiques.
4. Les coûts sont des unités relatives calibrées par `seq_page_cost`, `random_page_cost`, `cpu_tuple_cost` ; ils ne mesurent pas le temps.

## Chapitre 5

1. Un curseur ne connaît que la dernière position ; atteindre la page 9000 exigerait de parcourir toutes les positions précédentes.
2. D'architecture : c'est le nombre de requêtes qui est en cause, pas la vitesse d'une requête.
3. Quand le groupe et les colonnes agrégées sont tous dans l'index, et que la visibilité est garantie.
4. `count(*)` doit compter toutes les lignes ; une lecture par clé ne lit qu'une entrée.

## Chapitre 6

1. `LESS THAN` exclut la borne : une ligne du 1er janvier 2026 appartient à 2026, pas à 2025.
2. Non : sans prédicat sur la clé de partitionnement, Oracle lit toutes les partitions.
3. Un index global sur `isbn`.
4. Elle est rangée dans `pmax`, la partition qui accepte tout le reste.

## Chapitre 7

1. Pour séparer l'espace des fiches JSON de celui des hashs et éviter `WRONGTYPE`.
2. Les deux lisent la base et écrivent le cache ; c'est acceptable (même valeur), mais un verrou ou un `SETNX` évite le travail en double.
3. `ZREVRANGE nouveautes 0 9 WITHSCORES`, le score étant l'année.
4. Parce que `TTL` accède à une clé existante ; Redis compte les accès, pas les seuls `GET`.

## Chapitre 8

1. Un ISBN est un identifiant exact ; analysé en mots, il perdrait son sens.
2. Il retire les accents et ramène au singulier : `bibliothequ`, `francais`.
3. Sans lui, le total est plafonné à 10 000 et la relation devient `gte`.
4. Sinon deux documents de même score pourraient changer d'ordre entre deux pages.

## Chapitre 9

1. Si l'on invalide avant l'écriture, un lecteur peut recharger l'ancienne valeur et la remettre en cache ; après l'écriture, la prochaine lecture voit la nouvelle.
2. Oui : on peut recréer un index et réindexer pendant que l'ancien sert, puis basculer par alias.
3. La base est correcte, l'index est en retard ; il faut rejouer la réindexation, ou resynchroniser.
4. Pour repartir d'un état connu : un cache vidé se remplit depuis la source, sans valeurs héritées.

## Chapitre 10

1. Parce qu'un compteur faux invalide tout le reste : inutile de vérifier un plan sur des données absentes.
2. Que la première lecture traverse la base et remplit le cache, et que la seconde trouve la copie.
3. Parce que les durées varient selon la machine et le cache ; la porte vérifie des états, pas des performances.
4. Le contrôle « recherche » : l'index existerait mais serait vide.

# Annexe B — Aide-mémoire {.annexe}

## Lire un plan PostgreSQL

| Élément | Sens |
|---|---|
| `Seq Scan` | lit toutes les pages de la table |
| `Index Scan` | descend dans l'index, puis lit le heap |
| `Index Only Scan` | répond depuis l'index ; `Heap Fetches` mesure les visites restantes |
| `Bitmap Index Scan` | construit une carte de pages depuis l'index |
| `Bitmap Heap Scan` | lit les pages de la carte |
| `cost=a..b` | coût de démarrage et coût total, en unités abstraites |
| `rows=` | lignes estimées (ou réelles avec `ANALYZE`) |
| `Buffers: shared hit/read` | pages trouvées en mémoire / lues sur disque |

## Choisir un index

| Question | Réponse |
|---|---|
| égalité sur une colonne | B-tree simple |
| égalité + tri/plage sur une autre | composite `(égalité, plage)` |
| sous-ensemble stable | index partiel `WHERE ...` |
| éviter le retour au heap | `INCLUDE (colonnes)` |
| casse/accents | index d'expression `lower(...)` |
| motif avec joker initial | `pg_trgm` + GIN |

## Commandes utiles

| Moteur | Commande |
|---|---|
| PostgreSQL | `EXPLAIN (ANALYZE, BUFFERS) ...` |
| PostgreSQL | `ANALYZE table;` |
| PostgreSQL | `SELECT * FROM pg_stats WHERE tablename='...';` |
| PostgreSQL | `CREATE INDEX ... INCLUDE (...);` |
| Oracle | `EXPLAIN PLAN FOR ...; SELECT * FROM TABLE(DBMS_XPLAN.DISPLAY(...));` |
| Oracle | `ALTER TABLE ... EXCHANGE PARTITION ... WITH TABLE ...;` |
| Redis | `GET`, `SETEX`, `TTL`, `HGETALL`, `ZREVRANGE`, `SMEMBERS`, `INFO stats` |
| Elasticsearch | `PUT /index` (mapping), `_bulk`, `_search`, `_analyze`, `_count` |

## Cohérence

1. Écrire dans la source.
2. Invalider le cache.
3. Réindexer le document.
4. Si la dérive est large : vider, recréer, réindexer tout.
5. Vérifier les compteurs avant de déclarer terminé.

# Annexe C — Sources {.annexe}

Le code complet vit dans `livres/code/bibliotheque-bases`.

```text
bibliotheque-bases/
  compose.yaml                 PostgreSQL, Redis, Elasticsearch, Oracle
  pom.xml                      Java 17, pilotes, Lettuce, Jackson, shade
  executer.py                  campagne : volumes neufs, jar, 29 scripts, sorties
  outils.sh                    fonctions psql_q, redis_q, oracle_q, es_q
  outils/verifier_bases.py     porte des six contrôles
  chapitres/ch01..ch10/        un script par geste du livre
  sorties/ch01..ch10/          sorties réelles de la campagne
  src/main/java/fr/exemple/bibliotheque/bases/
    Config.java                adresses surchargeables
    Livre.java                 le modèle commun
    Generateur.java            catalogue déterministe
    Postgres.java              schéma, COPY, lectures, mises à jour
    Oracle.java                table partitionnée, chargement
    Elastic.java               mapping, bulk, recherche, agrégation
    RequeteElastic.java        fabrique les requêtes JSON
    CacheRedis.java            cache, hash, zset, set
    CleCache.java              convention de clé
    ServiceCatalogue.java      cache-aside, mise à jour, resynchronisation
    Principal.java             interface en ligne de commande
  src/test/java/...            16 tests (générateur, clés, curseur, requêtes)
```

## Rejouer la campagne

```bash
cd livres/code/bibliotheque-bases
python executer.py
```

Le script supprime les volumes, démarre les quatre moteurs, construit le jar avec les tests, exécute les scripts dans l'ordre et arrête les conteneurs. Les sorties sont dans `sorties/`, un fichier par script. La porte se rejoue seule avec `python outils/verifier_bases.py` quand les moteurs tournent.

## Ports et variables

| Élément | Valeur par défaut | Variable |
|---|---|---|
| PostgreSQL | `127.0.0.1:17432/bibliotheque` | `PG_URL` |
| Oracle | `127.0.0.1:1523/XEPDB1` | `ORACLE_URL` |
| Redis | `redis://127.0.0.1:16381` | `REDIS_URL` |
| Elasticsearch | `http://127.0.0.1:17200` | `ES_URL` |
| TTL du cache | 300 secondes | `CACHE_TTL` |

## Ce que ce tome n'a pas copié

Les œuvres présentes dans `Assets/` ont servi de références de plan et de style. Aucun texte, exemple ou jeu de données n'en a été recopié. Le catalogue, les titres, les résumés et les emprunts sont produits par `Generateur.java`. Les références bibliographiques et techniques sont citées dans le corps du texte ; les sorties imprimées viennent toutes de la campagne décrite ci-dessus.

