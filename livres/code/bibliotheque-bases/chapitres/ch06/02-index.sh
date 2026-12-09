oracle_q <<'SQL'
set linesize 200 pagesize 100 feedback off trimspool on tab off
begin
  execute immediate 'drop index idx_emprunts_date';
exception when others then null;
end;
/
begin
  execute immediate 'drop index idx_emprunts_isbn';
exception when others then null;
end;
/
prompt == Sans index sur l'isbn
explain plan for select count(*) from emprunts where isbn = '9780000000042';
select * from table(dbms_xplan.display(null, null, 'BASIC +PARTITION'));
prompt == Index local sur la date
create index idx_emprunts_date on emprunts (date_emprunt) local;
prompt == Index global sur l'isbn
create index idx_emprunts_isbn on emprunts (isbn) global;
prompt == Avec l'index local
explain plan for select count(*) from emprunts
 where date_emprunt >= date '2025-01-01' and date_emprunt < date '2026-01-01';
select * from table(dbms_xplan.display(null, null, 'BASIC +PARTITION'));
prompt == Avec l'index global
explain plan for select count(*) from emprunts where isbn = '9780000000042';
select * from table(dbms_xplan.display(null, null, 'BASIC +PARTITION'));
exit
SQL
