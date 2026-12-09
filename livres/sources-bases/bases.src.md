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
@@fig banc|PostgreSQL décide ; Redis et Elasticsearch recopient ; Oracle reste un laboratoire séparé pour le partitionnement.@@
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

@@frag java fr/exemple/bibliotheque/bases/Livre.java|public record Livre|public Map<String, Object> versMap@@

La date de création est calculée seconde par seconde à partir du 1er janvier 2026. Deux conséquences : l'ordre des ISBN et l'ordre des dates coïncident presque, ce qui rend la pagination par curseur démonstrative ; et les résultats sont reproductibles, ce qui est la condition pour qu'un livre imprimé reste vrai.

Les adresses des quatre moteurs sont centralisées dans une classe `Config`, surchargeable par l'environnement. C'est ce qui permet de changer un port sans recompiler.

@@frag java fr/exemple/bibliotheque/bases/Config.java|public static String postgres|public static int ttlCache@@

## Démarrer et vérifier les versions

La campagne commence par un `docker compose up -d --wait` : Compose attend que les quatre healthchecks passent. Oracle est le plus lent — il initialise une base complète —, Elasticsearch négocie son cluster, PostgreSQL et Redis répondent presque tout de suite.

@@cmd ch01/01-versions@@

Le script interroge chaque moteur avec son propre client : `psql`, `redis-cli`, `curl` et `sqlplus`. C'est volontaire : on ne vérifie pas un moteur avec la couche d'abstraction d'un autre. Les versions affichées sont celles qui expliquent les plans du livre ; un lecteur sur PostgreSQL 16 ou Oracle 19c retrouvera les mêmes principes, mais pas nécessairement les mêmes coûts.

## Charger 200 000 livres

Le chargement de PostgreSQL passe par `COPY`, pas par 200 000 `INSERT`. Le générateur écrit un CSV, `CopyManager` l'envoie au serveur, puis un `ANALYZE` recalcule les statistiques. C'est le geste le plus rapide pour peupler une table ; il est aussi celui qui rend les plans crédibles, parce que le planificateur connaît enfin la distribution réelle.

@@frag java fr/exemple/bibliotheque/bases/Postgres.java|public long charger|private static String ligneCsv@@

La table ne contient qu'une clé primaire : `livres_pkey`, un index B-tree sur `isbn`. Tous les autres index des chapitres suivants seront créés à la main, un par un, pour qu'on puisse comparer les plans avant et après. Un chargement qui créerait dix index d'avance priverait le livre de sa démonstration.

Oracle reçoit 48 000 emprunts dans une table partitionnée par année ; Elasticsearch reçoit les 200 000 livres par lots de 2 000 via `_bulk`. Le script de chargement vérifie ensuite les quatre compteurs.

@@cmd ch01/02-chargement@@

Le résultat montre l'asymétrie des volumes : 200 000 livres côté PostgreSQL et Elasticsearch, 48 000 emprunts côté Oracle, zéro clé côté Redis. Redis est vide au départ, et c'est normal : un cache se remplit à l'usage.

<div class="box piege" markdown="1">
Piège — croire que la copie est la base

Si Elasticsearch tombe, le catalogue reste lisible dans PostgreSQL. Si Redis perd ses clés, la première lecture suivante repart de la base. Si, en revanche, PostgreSQL disparaît, aucune copie ne peut le remplacer : on peut chercher, mais on ne peut plus garantir qu'un titre est le bon. C'est cette asymétrie qui définit la source de vérité.
</div>

## Un premier plan

Un plan d'exécution est la recette que le planificateur a choisie. `EXPLAIN` la montre sans exécuter ; `EXPLAIN ANALYZE` l'exécute et ajoute les mesures réelles ; `BUFFERS` ajoute les pages lues ou trouvées en mémoire.

@@cmd ch01/03-premier-plan@@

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

@@cmd ch02/01-seq-scan@@

Sans index sur `titre`, la seule façon de trouver un titre est de lire toutes les lignes : `Seq Scan`. Le filtre `titre = ...` est appliqué ligne par ligne. Le plan est honnête : il annonce 200 000 lignes examinées pour en garder une.

Créons maintenant l'index sur `titre`, puis relançons exactement la même requête.

@@cmd ch02/02-index-scan@@

Le plan a changé : le `Seq Scan` a laissé place à un `Bitmap Index Scan` suivi d'un `Bitmap Heap Scan`. PostgreSQL lit l'index, construit une carte des pages à visiter, puis va chercher les lignes par page. Avec une seule page à lire, un `Index Scan` simple serait tout aussi valable : le planificateur bascule entre les deux formes selon le cache et le coût estimé. Ce qui compte ici, c'est que le parcours complet a disparu.

<div class="box clair" markdown="1">
En clair

Un même couple requête/index peut produire plusieurs plans selon l'état du cache, la sélectivité réelle et les statistiques. Ce n'est pas de l'instabilité : c'est le planificateur qui s'adapte. Un plan n'est pas « le bon » dans l'absolu ; il est bon pour un état donné.
</div>

<figure class="schema">
@@fig plan|Deux chemins pour la même question : tout lire et trier, ou descendre par l'index et lire vingt lignes.@@
</figure>

## Les buffers : où sont les pages ?

`EXPLAIN (ANALYZE, BUFFERS)` ajoute une ligne `Buffers` à chaque nœud. `shared hit` compte les pages trouvées dans le cache partagé, `shared read` celles qui ont dû être lues sur le disque, `shared written` celles qui ont été écrites. C'est la mesure la plus proche du coût réel d'entrées-sorties.

@@cmd ch02/03-buffers@@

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

@@cmd ch03/01-composite@@

Le premier plan, sans index, parcourt toute la table puis trie pour ne garder que vingt lignes. Avec `(annee, genre)`, le plan devient un `Index Scan Backward` : l'index fournit l'ordre `annee DESC`, et le filtre `genre` s'applique pendant le parcours. Le tri a disparu. Avec `(genre, annee)`, le plan est presque identique, un peu moins coûteux au démarrage.

La leçon est plus fine que « seul le préfixe compte ». PostgreSQL peut filtrer sur une colonne non préfixe en parcourant l'index dans l'ordre de la première colonne ; il lit alors les entrées et écarte celles qui ne passent pas. C'est efficace ici parce que les lignes « Policier » sont réparties dans tout l'index et que le `LIMIT` s'arrête vite. Pour une égalité ponctuelle sur `genre` sans ordre imposé, le préfixe redevient décisif : l'index doit descendre directement à la branche du genre.

## Partiel et couvrant

Toutes les lignes n'ont pas besoin d'être indexées. Un index partiel ne contient que les lignes qui satisfont un prédicat. Il est plus petit, plus rapide à parcourir, et ne coûte rien pour les lignes exclues. Un index couvrant ajoute des colonnes avec `INCLUDE` : l'index contient la valeur demandée, et le plan peut répondre sans retourner à la table.

@@cmd ch03/02-partiel-couvrant@@

Le prédicat `WHERE disponible` doit apparaître dans la requête pour que l'index partiel soit utilisable. PostgreSQL ne devine pas qu'une requête « genre = Roman » ne concerne que des livres disponibles. L'index couvrant, lui, transforme un `Index Scan` en `Index Only Scan` : les colonnes `isbn` et `titre` sont dans l'index, le heap n'est consulté que si la visibilité ne peut pas être prouvée. D'où la ligne `Heap Fetches`.

<figure class="schema">
@@fig index|Trois questions, trois formes : ordre composite, sous-ensemble partiel, colonnes incluses.@@
</figure>

## Expressions et trigrammes

Un index peut porter sur une expression, pas seulement sur une colonne. `lower(titre)` accélère les comparaisons insensibles à la casse. Mais `ILIKE '%bout de la nuit%'` ne peut pas utiliser un B-tree : le motif commence par un joker, donc aucune branche n'est privilégiée. C'est le domaine des trigrammes, via l'extension `pg_trgm` et un index GIN.

@@cmd ch03/03-expression@@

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

@@cmd ch04/01-pg-stats@@

`n_distinct` proche de -1 signifie « autant de valeurs distinctes que de lignes » : c'est le cas de l'ISBN. `correlation` proche de 1 signifie que l'ordre physique suit l'ordre de la colonne ; proche de 0, les lignes sont dispersées. Cette corrélation explique pourquoi un index sur `cree_le` peut être très efficace pour une pagination par date, alors qu'un index sur `genre` ne l'est pas pour lire des lignes voisines.

## Des statistiques périmées

Après une mise à jour massive, les statistiques ne suivent pas automatiquement. L'autovacuum finit par passer, mais pas instantanément. Pour le montrer sans désynchroniser Elasticsearch, le script travaille sur une copie `livres_essai` : il met à jour toutes les années 1950 en 2026, puis compare le plan avant et après `ANALYZE`.

@@cmd ch04/02-analyze@@

Avant l'`ANALYZE`, le planificateur surestime encore les lignes en 1950 — environ un millier par travailleur — et choisit un parcours parallèle de la table. Après, il sait que la valeur a disparu et n'attend plus qu'une ligne. Le nombre de lignes trouvées ne change pas ; c'est l'estimation qui change, et avec elle les coûts et le plan.

<div class="box clair" markdown="1">
En clair

Une statistique n'est pas une vérité, c'est une photographie. Entre deux `ANALYZE`, la table peut avoir changé. Les plans étranges après un gros import viennent souvent de là : la photographie est ancienne.
</div>

## Les coûts et leurs réglages

PostgreSQL compare des coûts abstraits : lecture séquentielle d'une page, lecture aléatoire d'une page, traitement d'une ligne, tri. `random_page_cost` vaut 4 par défaut, ce qui suppose un disque mécanique. Sur SSD, 1.1 est plus réaliste. Le script montre l'effet sur le même couple requête/index, puis force `enable_seqscan = off` pour montrer l'index que le planificateur aurait pu choisir.

@@cmd ch04/03-couts@@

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

@@cmd ch05/01-offset@@

La pagination par curseur compare un couple `(cree_le, isbn)` à la dernière ligne vue. L'index composite fournit l'ordre, et la comparaison de lignes permet de reprendre exactement après cette position. Le plan ne parcourt plus 180 000 entrées : il descend dans l'index à la position demandée. Le prix ne dépend plus de la page, seulement de sa taille.

<div class="box clair" markdown="1">
En clair

Un curseur est une position, pas un numéro de page. Il est stable si l'ordre est total — d'où la présence de `isbn` dans le couple. Avec un ordre partiel (seulement `cree_le`), deux livres créés à la même seconde peuvent être sautés ou répétés.
</div>

## N+1 : cent allers-retours

Le N+1 est le nom d'un motif : une requête pour la liste, puis une requête par élément. Cent livres, cent requêtes. Chaque requête est rapide, l'ensemble ne l'est pas. Le script compare cent lectures unitaires préparées à une seule lecture groupée avec `= ANY (?)`.

@@cmd ch05/02-nplusun@@

Trois tours sont mesurés pour amortir le démarrage de la JVM et le cache. L'écart dépend de la machine et du réseau, mais l'ordre de grandeur est parlant : cent allers-retours coûtent bien plus qu'un seul, même quand chaque aller-retour est court. La correction ne consiste pas à « optimiser la requête unitaire », mais à changer le nombre de requêtes.

## Agréger sans tirer les lignes

Une agrégation demande au moteur de compter, moyenner, regrouper. Elle ne rapatrie pas 200 000 lignes dans l'application : elle rend quelques lignes de résultat. Le plan le montre — un `HashAggregate` ou un `GroupAggregate`, alimenté par un parcours d'index ou de table.

@@cmd ch05/03-agregation@@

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

@@frag java fr/exemple/bibliotheque/bases/Oracle.java|private static final String CREATION|private final Connection connexion@@

Le chargement insère 48 000 emprunts répartis sur 2023–2026, par lots de mille, dans une seule transaction. Chaque ligne porte un ISBN, une date, un membre et une durée. C'est volontairement simple : le sujet est la partition, pas le modèle.

## L'élagage se lit dans le plan

@@cmd ch06/01-pruning@@

Trois plans, trois comportements. Une année exacte donne `PARTITION RANGE SINGLE` avec `Pstart=3`, `Pstop=3`. Une plage à cheval sur deux années donne `PARTITION RANGE ITERATOR` avec `Pstart=2`, `Pstop=3`. Sans filtre, `PARTITION RANGE ALL` couvre les cinq partitions. L'élagage n'est pas une option de configuration : il découle de la clause `WHERE` et des bornes déclarées.

<div class="box clair" markdown="1">
En clair

`Pstart` et `Pstop` sont des numéros de partition, pas des années. La partition 3 est la troisième dans l'ordre de déclaration, c'est-à-dire `p2025`. Un plan qui affiche `1..5` lit tout ; un plan qui affiche `3..3` ne lit qu'un morceau.
</div>

<figure class="schema">
@@fig partition|La clause WHERE désigne une année ; Oracle en déduit une seule partition et le dit en Pstart/Pstop.@@
</figure>

## Index local ou global

Un index local est découpé comme la table : une partie par partition. Il est petit, se maintient partition par partition, et suit les opérations de détachement. Un index global couvre toute la table : il sert les requêtes qui ne filtrent pas sur la clé de partitionnement, mais il coûte plus cher à maintenir.

@@cmd ch06/02-index@@

Sans index sur `isbn`, la recherche d'un ISBN lit les cinq partitions. Avec un index **local** sur `date_emprunt`, la requête par année reste dans la partition 3 et parcourt l'index de cette partition (`INDEX FAST FULL SCAN`). Avec un index **global** sur `isbn`, la même recherche par ISBN descend dans un seul index, sans notion de partition : le plan n'a plus de colonnes `Pstart`/`Pstop`.

Le choix dépend de la question. Une requête « les emprunts de 2025 » veut un index local sur la date. Une requête « l'historique de cet ISBN » veut un index global sur l'ISBN. Vouloir les deux gratuits est une illusion : chaque index ajoute son coût d'écriture et de maintenance.

<div class="box piege" markdown="1">
Piège — l'index global et le détachement

Détacher une partition est instantané pour la table, mais un index global devient `UNUSABLE` si l'opération le laisse incomplet. Il faut alors le reconstruire, ce qui peut prendre longtemps. Sur un historique qu'on archive par année, préférez des index locaux, ou acceptez le prix de la reconstruction. Vérifiez toujours l'état des index après un `EXCHANGE PARTITION` ou un `DROP PARTITION`.
</div>

## Statistiques et détachement

Oracle ne connaît pas le nombre de lignes d'une partition tant qu'on ne lui a pas demandé de statistiques. Le script affiche d'abord les partitions sans `num_rows`, collecte les statistiques, puis affiche à nouveau. Ensuite, il détache 2023 dans une table d'archive, vérifie que la partition est vide et que l'archive contient les lignes, puis rattache le tout.

@@cmd ch06/03-maintenance@@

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

@@frag java fr/exemple/bibliotheque/bases/ServiceCatalogue.java|public Fiche fiche|public boolean mettreAJour@@

Le préfixe `livre:json:` n'est pas décoratif. Dans une première version, la fiche JSON et un hash utilisaient la même clé `livre:<isbn>` : Redis a refusé l'écriture avec `WRONGTYPE`. Séparer les espaces de noms est une règle de base, pas une coquetterie.

## Premier appel, second appel

@@cmd ch07/01-cache@@

La première lecture indique `source : base` et une durée de quelques dizaines de millisecondes, dominée par l'ouverture de la connexion et la requête. La seconde indique `source : cache` et une durée nettement plus courte. La clé est visible dans Redis, avec son TTL qui décroît — 296 secondes dans cet exemple.

Les durées ne sont pas une promesse : sur une autre machine, la base peut être plus rapide que Redis. Ce qui compte est la **source** affichée par l'application, et la présence de la clé avec son expiration.

<figure class="schema">
@@fig cache|Une lecture trouve le cache ou retombe sur la base ; l'écriture doit invalider la copie.@@
</figure>

## Expiration, hit et miss

`keyspace_hits` et `keyspace_misses` comptent les accès aux clés. Attention : la commande `TTL` compte aussi. Le script fait deux lectures puis affiche les compteurs ; on observe trois hits et un miss, alors qu'on attendrait deux hits et un miss. La troisième « lecture » est le `TTL` demandé par l'affichage de la fiche : la clé existe, donc c'est un hit.

@@cmd ch07/03-invalidation@@

Après l'invalidation, la lecture suivante repart de la base, et les compteurs augmentent d'un miss (le `GET`) et d'un hit (le `TTL` sur la clé recréée). Le TTL affiché à la fin est celui de la nouvelle copie. Un cache sans expiration est une fuite de mémoire ; une expiration trop courte fait retomber sur la base trop souvent.

## Hash, ensemble trié, ensemble

Toutes les données ne sont pas des fiches JSON. Redis propose des structures : un hash pour les champs d'un objet, un ensemble trié pour un classement, un ensemble simple pour l'appartenance. Le script alimente les trois à partir d'un livre.

@@frag java fr/exemple/bibliotheque/bases/CacheRedis.java|public void structures|public List<ScoredValue<String>> nouveautes@@

@@cmd ch07/02-structures@@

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

@@frag java fr/exemple/bibliotheque/bases/Elastic.java|private static final String MAPPING|private final HttpClient@@

`keyword` signifie « valeur exacte, non découpée » : parfait pour `isbn`, `genre`, `auteur`. `text` signifie « découpé en mots, normalisé » : parfait pour chercher dans un titre. Le sous-champ `titre.keyword` garde la valeur exacte pour les tris et les agrégations.

## L'analyseur français

@@cmd ch08/01-mapping@@

L'analyseur découpe puis normalise. « bibliothèques » devient `bibliothequ` (les accents tombent, le pluriel est ramené au singulier), « françaises » devient `francais`, « chevaux » devient `cheval`. C'est pour cela qu'une recherche sur « cheval » trouve un texte qui parle de « chevaux ». Un analyseur anglais ne ferait pas ce travail.

<div class="box clair" markdown="1">
En clair

À l'indexation, le texte est analysé ; à la recherche, la requête est analysée avec le même analyseur. Si les deux analyseurs diffèrent, les mots ne se rencontrent pas. C'est la première cause de « zéro résultat » dans un moteur de recherche.
</div>

<figure class="schema">
@@fig elastic|Indexer, analyser et chercher sont trois moments : le mapping décide, l'analyseur normalise, la requête ordonne.@@
</figure>

## Chercher deux mots

Une recherche `multi_match` sur `titre^2` et `resume` donne plus de poids au titre. `operator = and` exige que tous les termes soient présents : sans lui, « mer nuit » ramènerait tous les livres qui parlent de la mer **ou** de la nuit.

@@cmd ch08/02-recherche@@

La première requête ramène 666 documents : les titres construits par le générateur se ressemblent. La seconde, sur une expression rare, ramène exactement un document — le livre 42 — avec le surlignage des termes. `track_total_hits` force le comptage exact ; sans lui, Elasticsearch plafonne le total à 10 000.

## Paginer et agréger

`from`/`size` ne convient pas aux pages profondes : Elasticsearch doit trier puis jeter les documents précédents. `search_after` reprend après un couple de tri, ici `(_score, isbn)`. Le second critère rend l'ordre total, donc la pagination stable.

@@cmd ch08/03-pagination@@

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
@@fig coherence|La base décide ; le cache et l'index recopient ; trois gestes de réparation, du plus petit au plus grand.@@
</figure>

## Provoquer la dérive

Le script lit une fiche — elle entre en cache —, puis modifie le titre directement en SQL, sans passer par l'application. La fiche suivante est servie par le cache : elle affiche l'ancien titre. La recherche Elasticsearch ne connaît pas la correction : elle ne trouve aucun document.

@@cmd ch09/01-derive@@

C'est le scénario classique d'une intervention d'exploitation : un correctif SQL urgent, un script de migration, un import. L'application n'a aucun moyen de le savoir. Le cache a une excuse — il a un TTL —, l'index n'en a pas : il restera faux jusqu'à réindexation.

## Réparer par l'application

La correction passe par la méthode prévue : `mettreAJour` écrit dans PostgreSQL, invalide la clé Redis et réindexe le document Elasticsearch. Les trois gestes sont dans la même méthode, ce qui rend l'ordre explicite : la base d'abord, les copies ensuite.

@@frag java fr/exemple/bibliotheque/bases/ServiceCatalogue.java|public boolean mettreAJour|public long resynchroniser@@

@@cmd ch09/02-reparer@@

La fiche relue affiche la nouvelle valeur, d'abord depuis la base, puis depuis le cache. La recherche retrouve le document. L'ordre compte : si l'on réindexait avant d'écrire en base, un lecteur pourrait voir dans l'index une valeur que la base n'a pas encore.

## Tout reconstruire

Quand la dérive est trop large — un import massif, un mapping changé, un index corrompu —, on ne répare pas document par document. On vide le cache, on recrée l'index et on réindexe tout depuis PostgreSQL. C'est plus long, mais c'est déterministe : le résultat ne dépend que de la source.

@@cmd ch09/03-resynchroniser@@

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

@@cmd ch10/01-bilan@@

Le N+1 est rejoué une dernière fois : cent requêtes contre une lecture groupée. L'écart est le même qu'au chapitre 5 ; il ne dépend pas du nombre de livres, mais du nombre d'allers-retours. La liste des index montre ce qui a été construit : clé primaire, titre, composite, partiel couvrant, expression, trigramme, pagination. Sept index pour 200 000 lignes : ni trop, ni trop peu.

## La porte

Une porte est un script qui refuse de dire « terminé » tant que les preuves ne sont pas réunies. Ici, six contrôles réels, exécutés contre les quatre moteurs. Chacun interroge le système, pas un fichier de résultat.

@@cmd ch10/02-porte@@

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

