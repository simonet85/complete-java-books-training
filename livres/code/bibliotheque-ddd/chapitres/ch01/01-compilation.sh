compiler
echo
echo "Sources de l'atelier :"
find src/main/java/fr/exemple/bibliotheque -name '*.java' | sort \
    | sed 's#src/main/java/fr/exemple/bibliotheque/##'
