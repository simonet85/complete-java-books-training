echo "== L'etat des quatre moteurs"
atelier etat
echo "== Le geste qui a change le plus : une lecture groupee"
atelier nplusun
echo "== Les index de PostgreSQL a la fin du parcours"
psql_q -c "SELECT indexname FROM pg_indexes WHERE tablename = 'livres' ORDER BY indexname;"
echo "== Le plan de la cle primaire"
psql_q -c "EXPLAIN SELECT * FROM livres WHERE isbn = '9780000000042';"
