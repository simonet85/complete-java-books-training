attendre_url localhost:30080/q/health/ready # @cache
curl -s -X POST localhost:30080/livres -H 'Content-Type: application/json' -d @donnees/germinal.json; echo
curl -s -X POST localhost:30080/livres -H 'Content-Type: application/json' -d @donnees/candide.json; echo
