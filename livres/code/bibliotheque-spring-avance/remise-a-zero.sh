# Repart de zéro : base d'atelier supprimée, journaux effacés, cache vidé.
rm -rf donnees
rm -f *.log
docker compose exec -T redis redis-cli -n 1 FLUSHDB >/dev/null 2>&1 || true
true
