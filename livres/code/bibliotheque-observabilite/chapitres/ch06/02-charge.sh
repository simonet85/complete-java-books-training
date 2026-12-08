for n in 1 2 3 4; do
    curl -s -w "\nlivre $n : HTTP %{http_code}\n" -X POST localhost:8085/livres \
        -H "Content-Type: application/json" \
        -d "{\"isbn\":\"978000000000$n\",\"titre\":\"Livre d'atelier $n\",\"auteur\":\"Anonyme\",\"genre\":\"essai\",\"annee\":2026}" \
        | tail -1
done
curl -s -w "\nmembre : HTTP %{http_code}\n" -X POST localhost:8085/membres \
    -H "Content-Type: application/json" -d '{"nom":"Nadia Diallo","email":"nadia@exemple.fr"}' | tail -1
curl -s -w "\nNotre-Dame : HTTP %{http_code}\n" -X POST localhost:8085/emprunts \
    -H "Content-Type: application/json" -d '{"isbn":"9782253009689","idMembre":1}' | tail -1
for n in 1 2; do
    curl -s -w "\nlivre d'atelier $n : HTTP %{http_code}\n" -X POST localhost:8085/emprunts \
        -H "Content-Type: application/json" -d "{\"isbn\":\"978000000000$n\",\"idMembre\":3}" | tail -1
done
curl -s -w "\nlivre d'atelier 3 : HTTP %{http_code}\n" -X POST localhost:8085/emprunts \
    -H "Content-Type: application/json" -d '{"isbn":"9780000000003","idMembre":2}' | tail -1
sleep 25   # @cache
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
