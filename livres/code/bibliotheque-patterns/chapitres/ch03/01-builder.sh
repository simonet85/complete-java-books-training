demo builder
echo
echo "Les appels du builder :"
grep -n "public EmpruntBuilder \|public Emprunt construire\|static EmpruntBuilder pour" \
    src/main/java/fr/exemple/bibliotheque/patterns/creation/EmpruntBuilder.java
