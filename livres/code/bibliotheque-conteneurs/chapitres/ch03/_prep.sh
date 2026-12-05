docker builder prune -af > /dev/null 2>&1 || true # @cache
docker image rm bibliotheque-api:1.0 > /dev/null 2>&1 || true # @cache
docker network create bibliotheque # @cache
docker run -d --name bibliotheque-oracle --network bibliotheque -e ORACLE_PASSWORD=bibliotheque_system -e APP_USER=bibliotheque -e APP_USER_PASSWORD=bibliotheque gvenzl/oracle-xe:21-slim-faststart # @cache
attendre_oracle bibliotheque-oracle # @cache
