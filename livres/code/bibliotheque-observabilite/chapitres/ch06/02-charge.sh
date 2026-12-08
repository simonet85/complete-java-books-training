for n in 1 2 3 4; do
    curl -s -o /dev/null -w "livre $n : HTTP %{http_code}\n" -X POST localhost:8085/livres \
        -H "Content-Type: application/json" \
        -d "{\"isbn\":\"978000000000$n\",\"titre\":\"Livre d'atelier $n\",\"auteur\":\"Anonyme\",\"genre\":\"essai\",\"annee\":2026}"
done
curl -s -o /dev/null -w "membre : HTTP %{http_code}\n" -X POST localhost:8085/membres \
    -H "Content-Type: application/json" -d '{"nom":"Nadia Diallo","email":"nadia@exemple.fr"}'
curl -s -o /dev/null -w "Notre-Dame : HTTP %{http_code}\n" -X POST localhost:8085/emprunts \
    -H "Content-Type: application/json" -d '{"isbn":"9782253009689","idMembre":1}'
for n in 1 2; do
    curl -s -o /dev/null -w "livre d'atelier $n : HTTP %{http_code}\n" -X POST localhost:8085/emprunts \
        -H "Content-Type: application/json" -d "{\"isbn\":\"978000000000$n\",\"idMembre\":3}"
done
curl -s -o /dev/null -w "livre d'atelier 3 : HTTP %{http_code}\n" -X POST localhost:8085/emprunts \
    -H "Content-Type: application/json" -d '{"isbn":"9780000000003","idMembre":2}'
sleep 15   # @cache
curl -sG localhost:9090/api/v1/query --data-urlencode \
    'query=histogram_quantile(0.95, sum by (le) (rate(http_server_requests_seconds_bucket{uri="/emprunts"}[1m])))' \
    | python -c '
import sys, json
resultats = json.load(sys.stdin)["data"]["result"]
print("p95 des emprunts :", resultats[0]["value"][1] if resultats else "aucun résultat", "s")
'
curl -s localhost:9090/api/v1/alerts | python -c '
import sys, json
for a in json.load(sys.stdin)["data"]["alerts"]:
    print(a["labels"]["alertname"], "->", a["state"])
'
