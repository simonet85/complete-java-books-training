AVANT=src/main/java/fr/exemple/bibliotheque/qualite/avant/GestionBibliothequeAvant.java
PROPRE=src/main/java/fr/exemple/bibliotheque/qualite/propre
echo "== avant : nombres en clair =="
grep -nE '\b(13|21|14|7|0\.15|15|1900|1000|1024)\b' "$AVANT" | head -18
echo
echo "== propre : constantes nommees =="
grep -n "static final" "$PROPRE"/*.java
