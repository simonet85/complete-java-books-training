AVANT=src/main/java/fr/exemple/bibliotheque/qualite/avant/GestionBibliothequeAvant.java
PROPRE=src/main/java/fr/exemple/bibliotheque/qualite/propre
echo "== avant : une methode qui valide, compte et affiche =="
sed -n '19,51p' "$AVANT"
echo
echo "== propre : la validation d'ISBN isolee =="
sed -n '6,39p' "$PROPRE/Isbn.java"
echo
echo "== propre : les durees dans une seule classe =="
sed -n '8,28p' "$PROPRE/ReglesPret.java"
