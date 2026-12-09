psql_q -c "CREATE INDEX idx_livres_titre ON livres (titre);"
psql_q -c "ANALYZE livres;"
psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT * FROM livres WHERE titre = 'La mer au bout de la nuit';"
