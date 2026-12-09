oracle_q <<'SQL'
set linesize 200 pagesize 100 feedback off trimspool on tab off
prompt == Les partitions et leurs lignes
select partition_name, num_rows from user_tab_partitions
 where table_name = 'EMPRUNTS' order by partition_position;
prompt == Statistiques fraiches
exec dbms_stats.gather_table_stats(user, 'EMPRUNTS', cascade => true)
select partition_name, num_rows from user_tab_partitions
 where table_name = 'EMPRUNTS' order by partition_position;
prompt == Detacher l'annee 2023
begin
  execute immediate 'drop table emprunts_2023 purge';
exception when others then null;
end;
/
create table emprunts_2023 (
  id           NUMBER GENERATED ALWAYS AS IDENTITY,
  isbn         VARCHAR2(13) NOT NULL,
  date_emprunt DATE        NOT NULL,
  membre       VARCHAR2(10) NOT NULL,
  duree_jours  NUMBER(3)   NOT NULL
);
select count(*) as dans_emprunts from emprunts partition (p2023);
alter table emprunts exchange partition p2023 with table emprunts_2023;
select count(*) as dans_emprunts from emprunts partition (p2023);
select count(*) as dans_archive from emprunts_2023;
prompt == Rattacher l'annee 2023
alter table emprunts exchange partition p2023 with table emprunts_2023;
select count(*) as dans_emprunts from emprunts partition (p2023);
drop table emprunts_2023 purge;
exit
SQL
