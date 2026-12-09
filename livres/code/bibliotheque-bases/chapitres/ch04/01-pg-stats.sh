psql_q -c "
SELECT attname, n_distinct, correlation
FROM pg_stats WHERE tablename = 'livres' ORDER BY attname;"
psql_q -c "
SELECT (most_common_vals::text::text[])[1:3] AS top3,
       (most_common_freqs::text::float[])[1:3] AS frequences
FROM pg_stats WHERE tablename = 'livres' AND attname = 'genre';"
