cd koffi
printf 'Contributeurs : Awa Koné, Koffi Yao.\n' >> README.md
git commit -qam "README : contributeurs"
git push -q
git log --oneline -1
cd ../bibliotheque
copier recherche # @cache
git commit -qam "Catalogue : recherche par auteur"
git log --oneline -1
