demarrer --bibliotheque.max-emprunts=1
curl -s -o /dev/null -w "%{http_code}\n" -X POST localhost:8080/emprunts \
     -H "Content-Type: application/json" -d '{"isbn": "9782070360024", "idMembre": 1}'
curl -s -w "\n" -X POST localhost:8080/emprunts \
     -H "Content-Type: application/json" -d '{"isbn": "9782070408504", "idMembre": 1}'
arreter
