echo "Avant : des porteurs de données et un service qui sait tout."
sed -n '1,28p' src/main/java/fr/exemple/bibliotheque/avant/EmpruntAnemique.java
echo
echo "Les règles vivent dans le service, avec des constantes globales :"
grep -n "Map<\|DUREE\|MAX\|0.50" src/main/java/fr/exemple/bibliotheque/avant/ServiceAnemique.java
