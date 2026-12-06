demarrer
curl -s -w "\n" localhost:8080/actuator/health/db
curl -s -w "\n" localhost:8080/actuator/info
curl -s -w "\n" -X POST localhost:8080/emprunts -H "Content-Type: application/json" \
     -d '{"isbn": "9782070360024", "idMembre": 1}' > /dev/null
curl -s -w "\n" localhost:8080/actuator/metrics/bibliotheque.emprunts
arreter
