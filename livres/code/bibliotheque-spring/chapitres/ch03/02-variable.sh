export BIBLIOTHEQUE_DUREE_JOURS=14
demarrer --bibliotheque.aujourdhui=2026-12-01
curl -s -w "\n" -X POST localhost:8080/emprunts \
     -H "Content-Type: application/json" -d '{"isbn": "9782070360024", "idMembre": 1}'
arreter
