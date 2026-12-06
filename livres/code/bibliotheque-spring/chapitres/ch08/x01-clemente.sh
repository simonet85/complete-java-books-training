demarrer --bibliotheque.aujourdhui=2026-12-01 --bibliotheque.politique=clemente
curl -s -o /dev/null -X POST localhost:8080/emprunts/1/retour
curl -s -w "\n" localhost:8080/emprunts/penalites/2
arreter
