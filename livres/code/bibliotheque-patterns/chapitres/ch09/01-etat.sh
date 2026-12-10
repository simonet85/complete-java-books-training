demo etat
echo
echo "Les états et leur contexte :"
find src/main/java/fr/exemple/bibliotheque/patterns/domaine -name 'Etat*.java' -o -name 'Emprunt.java' \
    | sort | sed 's#src/main/java/fr/exemple/bibliotheque/patterns/##'
