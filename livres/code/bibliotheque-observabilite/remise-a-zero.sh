# Repart de zéro : tous les conteneurs de l'atelier arrêtés et supprimés,
# les fichiers de travail effacés. Les images restent (le prochain démarrage est plus court).
docker compose down --remove-orphans > /dev/null 2>&1 || true
rm -rf atelier captures journal.log
true
