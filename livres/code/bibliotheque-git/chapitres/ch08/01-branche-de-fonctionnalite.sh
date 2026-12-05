cd bibliotheque # @cache
git switch -c emprunts-du-membre
cat >> src/main/java/fr/exemple/bibliotheque/Emprunt.java <<'FIN'

// À faire : la liste des emprunts d'un membre.
FIN
git commit -qam "Emprunt : note pour la suite"
git push -u origin emprunts-du-membre
