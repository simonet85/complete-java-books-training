docker run -d --name bibliotheque-oracle -p 1523:1521 \
  -e ORACLE_PASSWORD=bibliotheque_system \
  -e APP_USER=bibliotheque -e APP_USER_PASSWORD=bibliotheque \
  gvenzl/oracle-xe:21-slim-faststart
docker ps
