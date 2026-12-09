psql_q -c "CREATE INDEX IF NOT EXISTS idx_livres_cree ON livres (cree_le, isbn);"
psql_q -c "ANALYZE livres;"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT isbn FROM livres ORDER BY cree_le, isbn OFFSET 180000 LIMIT 20;"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT isbn FROM livres WHERE (cree_le, isbn) > (timestamp '2026-01-03 02:00:00', '9780000180000') ORDER BY cree_le, isbn LIMIT 20;"
