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
