AVANT=src/main/java/fr/exemple/bibliotheque/qualite/avant/GestionBibliothequeAvant.java
PROPRE=src/main/java/fr/exemple/bibliotheque/qualite/propre
echo "== avant : un switch sur des chaines, sans default =="
sed -n '53,67p' "$AVANT"
echo
echo "== propre : chaque categorie connait sa duree =="
sed -n '1,42p' "$PROPRE/Categorie.java"
echo
echo "== propre : les regles ne contiennent plus de switch =="
sed -n '8,30p' "$PROPRE/ReglesPret.java"
