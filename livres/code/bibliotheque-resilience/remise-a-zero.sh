# Repart de zéro : plus de courtier ni de données Kafka, plus de base d'atelier.
docker compose down -v > /dev/null 2>&1 || true
rm -rf target/atelier.mv.db target/atelier.trace.db
rm -f *.log
true
