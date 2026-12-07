git check-ignore -v .env
echo "fichiers .env vus par Git : $(git status --porcelain -- .env | wc -l)"
