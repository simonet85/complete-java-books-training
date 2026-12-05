docker rm -f bibliotheque-oracle
docker run -d --name bibliotheque-oracle --network bibliotheque \
  -v bibliotheque-donnees:/opt/oracle/oradata \
  -e ORACLE_PASSWORD=bibliotheque_system \
  gvenzl/oracle-xe:21-slim-faststart
attendre_oracle bibliotheque-oracle # @cache
echo "SELECT texte FROM note;" \
  | docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 bibliotheque-oracle sqlplus -s bibliotheque/bibliotheque@//localhost/XEPDB1
