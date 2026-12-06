#!/bin/bash
# Un script fragile : si le cd échoue, la suite s'exécute quand même... dans le mauvais dossier.
cd /home/awa/brouillons
echo "fichiers à effacer dans $(pwd) :"
ls *.csv
