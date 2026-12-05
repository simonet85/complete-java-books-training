curl -s -X POST localhost:8080/livres -H 'Content-Type: application/json' -d @donnees/germinal.json; echo
curl -s localhost:8080/livres; echo
curl -s localhost:8080/version; echo
