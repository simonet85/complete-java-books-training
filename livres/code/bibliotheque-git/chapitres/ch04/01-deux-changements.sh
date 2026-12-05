cd bibliotheque # @cache
git switch -c fiche-majuscules
copier conflit-branche # @cache
git commit -am "Fiche : titre en majuscules"
git switch main
copier conflit-main # @cache
git commit -am "Fiche : « titre, de auteur »"
