psql_q -c "EXPLAIN (ANALYZE, BUFFERS) SELECT genre, count(*) FROM livres GROUP BY genre ORDER BY count(*) DESC;"
psql_q -c "SELECT genre, count(*) AS livres, round(avg(annee)) AS annee_moyenne, round(avg(emprunts), 1) AS emprunts_moyens FROM livres GROUP BY genre ORDER BY livres DESC;"
