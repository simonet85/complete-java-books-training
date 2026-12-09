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
