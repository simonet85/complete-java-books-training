curl -s localhost:8085/actuator/prometheus | grep '^bibliotheque_livres'
curl -s -X POST localhost:8085/livres -H "Content-Type: application/json" \
    -d '{"isbn":"9782070410000","titre":"Le Mythe de Sisyphe","auteur":"Albert Camus","genre":"essai","annee":1942}' \
    -w "\nHTTP %{http_code}\n"
curl -s localhost:8085/actuator/prometheus | grep '^bibliotheque_livres'
