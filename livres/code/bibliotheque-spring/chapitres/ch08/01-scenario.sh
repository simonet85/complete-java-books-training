demarrer --bibliotheque.aujourdhui=2026-12-01
curl -s -w "\n" -X POST localhost:8080/membres -H "Content-Type: application/json" \
     -d '{"nom": "Fatou Diallo", "email": "fatou@exemple.fr"}'
curl -s -w "\n" -X POST localhost:8080/emprunts -H "Content-Type: application/json" \
     -d '{"isbn": "9782070408504", "idMembre": 3}'
curl -s -w "\n" localhost:8080/emprunts/en-retard
