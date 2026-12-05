# Supprime tout ce que les chapitres créent, et seulement cela (le conteneur biblio-oracle des
# tomes SQL et JPA n'est pas touché). Les images restent. Chaque ligne peut échouer sans gêne.
docker compose down --volumes --remove-orphans > /dev/null 2>&1 || true
docker rm -f bibliotheque-oracle bibliotheque-oracle-2 bibliotheque-api bibliotheque-api-test > /dev/null 2>&1 || true
docker network rm bibliotheque > /dev/null 2>&1 || true
docker volume rm bibliotheque-donnees > /dev/null 2>&1 || true
kubectl delete namespace bibliotheque --ignore-not-found --wait=true > /dev/null 2>&1 || true
