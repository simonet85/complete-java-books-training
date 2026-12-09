redis_q flushdb >/dev/null
echo "== Premier appel : la base"
atelier fiche 9780000000042
echo "== Deuxieme appel : le cache"
atelier fiche 9780000000042
echo "== La cle posee dans Redis"
redis_q get livre:json:9780000000042
redis_q ttl livre:json:9780000000042
