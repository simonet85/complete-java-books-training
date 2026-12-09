set -e -o pipefail
for fichier in $(find sorties -name '*.txt' | sort); do
  printf "%-28s %3d lignes\n" "$fichier" "$(wc -l < "$fichier")"
done
echo "total : $(find sorties -name '*.txt' | wc -l) sorties"
