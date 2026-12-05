cd bibliotheque # @cache
copier conflit-resolu # @cache
sed -n '6,9p' src/main/java/fr/exemple/bibliotheque/Livre.java
git add src/main/java/fr/exemple/bibliotheque/Livre.java
git commit --no-edit
git log --oneline --graph -4
