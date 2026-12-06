claude -p "Ajoute à Livre une méthode description() qui renvoie le titre suivi de l'auteur entre parenthèses."
git status --short
echo "fichiers modifiés : $(git status --short | wc -l)"
