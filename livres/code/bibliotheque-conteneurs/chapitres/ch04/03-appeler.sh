curl -s -X POST localhost:8080/livres -H 'Content-Type: application/json' -d @donnees/germinal.json; echo
curl -s -X POST localhost:8080/membres -H 'Content-Type: application/json' -d @donnees/awa.json; echo
curl -s -X POST localhost:8080/emprunts -H 'Content-Type: application/json' -d @donnees/emprunt-germinal.json; echo
