echo "== Alimenter un hash, un zset et un set"
atelier structures 9780000000042
atelier structures 9780000000100
echo "== Le hash du livre"
redis_q hgetall livre:9780000000042
echo "== Les nouveautes (zset, score = annee)"
redis_q zrevrange nouveautes 0 2 withscores
echo "== Les genres vus (set)"
redis_q smembers genres
