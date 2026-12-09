psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT * FROM livres WHERE titre = 'La mer au bout de la nuit';"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT * FROM livres WHERE titre = 'La mer au bout de la nuit';"
psql_q -c "
SELECT s.relname, s.seq_scan, s.idx_scan, i.heap_blks_read, i.heap_blks_hit
FROM pg_stat_user_tables s JOIN pg_statio_user_tables i USING (relid)
WHERE s.relname = 'livres';"
