mkdir -p plans
claude -p "Ajoute une méthode qui liste les livres d'un auteur." --permission-mode plan --settings '{"plansDirectory": "plans"}'
ls plans
echo "fichiers Java modifiés : $(git status --short -- src | wc -l)"
