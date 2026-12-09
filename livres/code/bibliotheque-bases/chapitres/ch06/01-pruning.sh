oracle_q <<'SQL'
set linesize 200 pagesize 100 feedback off trimspool on tab off
prompt == Une annee : une seule partition
explain plan for select count(*) from emprunts
 where date_emprunt >= date '2025-01-01' and date_emprunt < date '2026-01-01';
select * from table(dbms_xplan.display(null, null, 'BASIC +PARTITION'));
prompt == A cheval sur deux annees : deux partitions
explain plan for select count(*) from emprunts
 where date_emprunt >= date '2024-06-01' and date_emprunt < date '2025-06-01';
select * from table(dbms_xplan.display(null, null, 'BASIC +PARTITION'));
prompt == Sans filtre : toutes les partitions
explain plan for select count(*) from emprunts;
select * from table(dbms_xplan.display(null, null, 'BASIC +PARTITION'));
exit
SQL
