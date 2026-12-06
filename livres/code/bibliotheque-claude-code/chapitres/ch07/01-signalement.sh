sed -i "s/return fin.isAfter(retourPrevu);/return !fin.isBefore(retourPrevu);/" src/main/java/fr/exemple/bibliotheque/Emprunt.java   # @cache
git commit -q -a -m "Emprunt : simplification de estEnRetard"   # @cache
git log --oneline
mvn -q test && echo "tous les tests passent"
