demarrer --bibliotheque.aujourdhui=2026-12-01
curl -s -w "\n" localhost:8080/emprunts/penalites/2
arreter
demarrer --bibliotheque.aujourdhui=2026-12-01 --bibliotheque.politique=clemente
curl -s -w "\n" localhost:8080/emprunts/penalites/2
arreter
