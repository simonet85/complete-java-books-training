echo "== Un retour depose dans S3"
atelier declencher E-900
echo "== Attendre le traitement"
atelier attendre E-900 180
echo "== Les journaux de la fonction"
atelier lambda-journaux | grep -E 'traite E-900|deja traite E-900'
