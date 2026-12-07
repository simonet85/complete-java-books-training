rm -f .env
echo ".env supprimé ; lignes vues par git status : $(git status --porcelain -- .env | wc -l)"
