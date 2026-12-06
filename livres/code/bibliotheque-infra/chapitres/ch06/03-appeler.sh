attendre_url localhost:8088/q/health/ready # @cache
for i in 1 2 3 4; do curl -s localhost:8088/version; echo; done
curl -s -X POST localhost:8088/livres -H 'Content-Type: application/json' \
     -d @../bibliotheque-conteneurs/donnees/germinal.json; echo
