echo "SELECT 'joint par son nom' AS message FROM dual;" \
  | docker run --rm -i --network bibliotheque --entrypoint sqlplus \
      gvenzl/oracle-xe:21-slim-faststart -s bibliotheque/bibliotheque@//bibliotheque-oracle/XEPDB1
