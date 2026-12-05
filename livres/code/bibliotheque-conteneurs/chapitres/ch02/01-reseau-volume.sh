docker network create bibliotheque
docker volume create bibliotheque-donnees
docker run -d --name bibliotheque-oracle --network bibliotheque \
  -v bibliotheque-donnees:/opt/oracle/oradata \
  -e ORACLE_PASSWORD=bibliotheque_system \
  -e APP_USER=bibliotheque -e APP_USER_PASSWORD=bibliotheque \
  gvenzl/oracle-xe:21-slim-faststart
