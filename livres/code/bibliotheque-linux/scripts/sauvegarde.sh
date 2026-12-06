#!/bin/bash
# Sauvegarde un dossier dans une archive datée, et ne garde que les 3 plus récentes.
# Usage : sauvegarde.sh DOSSIER DESTINATION
set -euo pipefail

source=$1
destination=$2
garder=3

mkdir -p "$destination"
archive="$destination/sauvegarde-$(date +%Y%m%d-%H%M%S).tar.gz"
tar -czf "$archive" -C "$(dirname "$source")" "$(basename "$source")"
echo "archive créée : $archive ($(du -h "$archive" | cut -f1))"

# les plus récentes d'abord ; tout ce qui vient après la 3e est supprimé
ls -1t "$destination"/sauvegarde-*.tar.gz | tail -n +$((garder + 1)) | while read -r vieille; do
    rm -- "$vieille"
    echo "ancienne archive supprimée : $vieille"
done
