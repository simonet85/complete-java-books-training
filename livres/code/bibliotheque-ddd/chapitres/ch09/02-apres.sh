echo "Après : chaque couche a une responsabilité mesurable."
for paquet in domaine application adaptateurs configuration; do
    dossier=src/main/java/fr/exemple/bibliotheque/$paquet
    fichiers=$(find "$dossier" -name '*.java' | wc -l | tr -d ' ')
    lignes=$(find "$dossier" -name '*.java' -exec cat {} + | wc -l | tr -d ' ')
    echo "$paquet : $fichiers fichiers, $lignes lignes"
done
