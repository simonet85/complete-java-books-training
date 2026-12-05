docker run -d --name bibliotheque-oracle -p 1523:1521 -e ORACLE_PASSWORD=bibliotheque_system gvenzl/oracle-xe:21-slim-faststart > /dev/null # @cache
docker run -d --name bibliotheque-oracle-2 -p 1523:1521 -e ORACLE_PASSWORD=bibliotheque_system gvenzl/oracle-xe:21-slim-faststart
