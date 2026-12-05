attendre_oracle bibliotheque-oracle # @cache
docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 bibliotheque-oracle sqlplus -s bibliotheque/bibliotheque@//localhost/XEPDB1 <<'SQL'
CREATE TABLE note (texte VARCHAR2(100));
INSERT INTO note VALUES ('écrit avant la suppression du conteneur');
COMMIT;
SQL
