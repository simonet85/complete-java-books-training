#!/bin/bash
# Compte les réponses d'un journal d'accès par code de statut.
# Usage : statuts.sh FICHIER
set -euo pipefail

compter() {                        # une fonction : $1 est son premier argument
    grep -c " $1 " "$journal" || true
}

journal=$1
if [ ! -r "$journal" ]; then
    echo "fichier illisible : $journal" >&2
    exit 1
fi
total=$(wc -l < "$journal")
echo "$total requêtes dans $journal"
for statut in 200 404 500; do
    n=$(compter "$statut")
    echo "  $statut : $n ($(( n * 100 / total )) %)"
done
