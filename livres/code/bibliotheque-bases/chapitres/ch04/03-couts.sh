psql_q -c "SET random_page_cost = 4; EXPLAIN SELECT isbn, titre FROM livres WHERE annee BETWEEN 2000 AND 2002;"
psql_q -c "SET random_page_cost = 1.1; EXPLAIN SELECT isbn, titre FROM livres WHERE annee BETWEEN 2000 AND 2002;"
psql_q -c "SET enable_seqscan = off; EXPLAIN SELECT isbn, titre FROM livres WHERE annee BETWEEN 2000 AND 2002;"
