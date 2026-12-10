compiler
echo
echo "Répartition des sources de production :"
fichiers() {
    local n
    if [ -n "$2" ]; then
        n=$(find "$1" -maxdepth "$2" -name '*.java' | wc -l | tr -d ' ')
    else
        n=$(find "$1" -name '*.java' | wc -l | tr -d ' ')
    fi
    [ "$n" -eq 1 ] && echo "$n fichier" || echo "$n fichiers"
}
for paquet in avant domaine pret creation adaptateur notification evenements commandes validation facade; do
    echo "  $(printf '%-13s' "$paquet") $(fichiers "src/main/java/fr/exemple/bibliotheque/patterns/$paquet")"
done
echo "  $(printf '%-13s' 'racine') $(fichiers src/main/java/fr/exemple/bibliotheque/patterns 1)"
