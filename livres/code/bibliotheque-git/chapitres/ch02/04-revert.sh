cd bibliotheque # @cache
echo "// commentaire inutile" >> src/main/java/fr/exemple/bibliotheque/Livre.java # @cache
git commit -qam "Livre : commentaire inutile"
git revert --no-edit HEAD
git log --oneline
