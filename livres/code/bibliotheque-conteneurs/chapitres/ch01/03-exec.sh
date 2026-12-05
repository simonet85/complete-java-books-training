echo "SELECT USER FROM dual;" \
  | docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 bibliotheque-oracle sqlplus -s bibliotheque/bibliotheque@//localhost/XEPDB1
