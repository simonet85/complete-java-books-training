#!/bin/bash
# Premier script : une variable, un argument, une condition, une commande dans une chaîne.
nom=${1:-inconnu}                 # le premier argument, ou « inconnu » s'il manque
heure=$(date +%H)                 # $( ) : la sortie d'une commande
if [ "$heure" -lt 12 ]; then
    salut="Bonjour"
elif [ "$heure" -lt 18 ]; then
    salut="Bon après-midi"
else
    salut="Bonsoir"
fi
echo "$salut, $nom ! Il est $(date +%H:%M) sur $(hostname)."
