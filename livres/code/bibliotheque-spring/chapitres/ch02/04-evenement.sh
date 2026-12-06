demarrer
curl -s -w "\n" -X POST localhost:8080/emprunts -H "Content-Type: application/json" \
     -d '{"isbn": "9782070360024", "idMembre": 1}' > /dev/null
curl -s -w "\n" -X POST localhost:8080/emprunts -H "Content-Type: application/json" \
     -d '{"isbn": "9782070360024", "idMembre": 2}' > /dev/null
journal "Emprunt n°"
arreter
