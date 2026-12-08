echo "Ports d'entrée (ce que l'extérieur peut demander) :"
find src/main/java/fr/exemple/bibliotheque/application/port/entree -name '*.java' | sort \
    | sed 's#src/main/java/fr/exemple/bibliotheque/##'
echo
echo "Ports de sortie (ce que l'application exige) :"
find src/main/java/fr/exemple/bibliotheque/application/port/sortie -name '*.java' | sort \
    | sed 's#src/main/java/fr/exemple/bibliotheque/##'
echo
echo "Déclarations des interfaces :"
grep -rn "public interface" src/main/java/fr/exemple/bibliotheque/application/port
