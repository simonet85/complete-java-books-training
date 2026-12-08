curl -s -X POST localhost:8085/emprunts -H "Content-Type: application/json" \
    -d '{"isbn":"9782070360024","idMembre":1}' -w "\nHTTP %{http_code}\n"
curl -s -X POST localhost:8085/emprunts -H "Content-Type: application/json" \
    -d '{"isbn":"9782070360024","idMembre":1}' -w "\nHTTP %{http_code}\n"
curl -s localhost:8085/actuator/prometheus | grep '^bibliotheque_emprunts_total'
