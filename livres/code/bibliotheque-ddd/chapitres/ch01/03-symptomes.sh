echo "Le modèle d'avant, conservé dans le paquet avant :"
wc -l src/main/java/fr/exemple/bibliotheque/avant/*.java
echo
echo "Des règles dans le service, sans types dédiés :"
grep -n "DUREE\|MAX\|if (\|IllegalStateException\|IllegalArgumentException" \
    src/main/java/fr/exemple/bibliotheque/avant/ServiceAnemique.java
