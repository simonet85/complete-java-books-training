CREATE INDEX emprunt_membre_ix ON emprunt (membre_id);

EXPLAIN PLAN FOR
SELECT * FROM emprunt WHERE membre_id = 1;

SELECT plan_table_output FROM TABLE(DBMS_XPLAN.DISPLAY(format => 'BASIC'));
