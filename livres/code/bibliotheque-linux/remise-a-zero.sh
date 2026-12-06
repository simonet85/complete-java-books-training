#!/bin/bash
# Supprime les deux machines de l'atelier et leur réseau (l'image bibliotheque-linux est gardée).
docker rm -f serveur poste > /dev/null 2>&1
docker network rm biblio-linux > /dev/null 2>&1
rm -f catalogue/catalogue-*.jar
echo "machines supprimées"
