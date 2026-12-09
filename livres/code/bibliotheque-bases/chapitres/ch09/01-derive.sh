redis_q flushdb
echo "== La fiche en cache"
atelier fiche 9780000000042
echo "== Mise a jour faite hors de l'application"
psql_q -c "UPDATE livres SET titre = 'La mer au bout de la nuit, edition corrigee' WHERE isbn = '9780000000042';"
echo "== La fiche relue : le cache ignore la correction"
atelier fiche 9780000000042
echo "== L'index ne connait pas la correction"
atelier recherche "edition corrigee" 3
