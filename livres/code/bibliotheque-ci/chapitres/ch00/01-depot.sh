cp -r depot atelier/bibliotheque # @cache
cd atelier/bibliotheque
git init -q -b main
git config user.name "Awa Koné"
git config user.email "awa@exemple.fr"
git add .
git commit -q -m "La bibliothèque : le cœur Java et son API"
git log --oneline
ls
