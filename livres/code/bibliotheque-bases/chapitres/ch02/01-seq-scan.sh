psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT * FROM livres WHERE titre = 'La mer au bout de la nuit';"
