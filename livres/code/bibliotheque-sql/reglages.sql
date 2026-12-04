-- Réglages de session utilisés dans tout le livre (à coller au début d'une session sqlplus).
SET SQLBLANKLINES ON
SET LINESIZE 100
SET PAGESIZE 200
SET TAB OFF
SET FEEDBACK OFF
SET NULL "(null)"
ALTER SESSION SET NLS_DATE_FORMAT = 'YYYY-MM-DD';
ALTER SESSION SET NLS_NUMERIC_CHARACTERS = '.,';
COLUMN titre      FORMAT A32
COLUMN auteur     FORMAT A24
COLUMN genre      FORMAT A8
COLUMN nom        FORMAT A16
COLUMN email      FORMAT A20
COLUMN code_barre FORMAT A10
COLUMN isbn       FORMAT A13
COLUMN etat       FORMAT A10
COLUMN id              FORMAT 999
COLUMN annee           FORMAT 9999
COLUMN table_name      FORMAT A16
COLUMN constraint_name FORMAT A24
COLUMN constraint_type FORMAT A15
COLUMN index_name      FORMAT A24
COLUMN uniqueness      FORMAT A10
COLUMN plan_table_output FORMAT A80
COLUMN livre_1         FORMAT A16
COLUMN livre_2         FORMAT A16
COLUMN view_name       FORMAT A16
SET FEEDBACK ON
