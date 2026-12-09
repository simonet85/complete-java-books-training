# Fonctions communes aux chapitres du tome 26.
export LANG=C.UTF-8
export LC_ALL=C.UTF-8
export DOCKER_CLI_HINTS=false
export NO_COLOR=1

JAR=target/bibliotheque-bases-1.0.jar
ES_URL=${ES_URL:-http://127.0.0.1:17200}
export JAR ES_URL

atelier() { java -Dfile.encoding=UTF-8 -jar "$JAR" "$@"; }
psql_q() { docker compose exec -T postgres psql -U bibliotheque -d bibliotheque -X -q "$@"; }
redis_q() { docker compose exec -T redis redis-cli "$@"; }
oracle_q() { docker compose exec -T oracle sqlplus -S bases/bases@//localhost:1521/XEPDB1 "$@"; }
es_q() { curl -sS "$@"; }
joli() { python -c "import sys, json; print(json.dumps(json.load(sys.stdin), indent=2, ensure_ascii=False))"; }
