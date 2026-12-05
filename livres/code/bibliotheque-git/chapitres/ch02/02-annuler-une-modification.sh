cd bibliotheque # @cache
echo "// essai raté" >> src/main/java/fr/exemple/bibliotheque/Livre.java # @cache
git status --short
git restore src/main/java/fr/exemple/bibliotheque/Livre.java
git status --short
