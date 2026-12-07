#!/bin/bash
# Supprime les deux machines de l'atelier et leur réseau (l'image bibliotheque-reseaux est gardée).
docker rm -f serveur client > /dev/null 2>&1
docker network rm biblio-reseaux > /dev/null 2>&1
rm -f catalogue/catalogue-*.jar outils/outils-reseau.jar
echo "machines supprimées"
