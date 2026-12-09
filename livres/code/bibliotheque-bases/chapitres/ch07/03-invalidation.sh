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
