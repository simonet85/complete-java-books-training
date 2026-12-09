set -e -o pipefail
python outils/suivre_liens.py "$BASE" "/api/v2/livres?taille=4" 3
