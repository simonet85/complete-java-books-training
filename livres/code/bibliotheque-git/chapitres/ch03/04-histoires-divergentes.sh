cd bibliotheque # @cache
git switch -c emprunts
copier emprunts # @cache
git add .
git commit -m "Emprunt : un livre prêté à un membre"
git switch main
printf '\nClasses : Livre, Catalogue, Emprunt.\n' >> README.md
git commit -am "README : liste des classes"
git log --oneline --all --graph
