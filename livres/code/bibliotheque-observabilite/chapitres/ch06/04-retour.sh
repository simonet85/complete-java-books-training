docker compose up -d app
attendre_app   # @cache
curl -s -w "\nlivre : HTTP %{http_code}\n" -X POST localhost:8085/livres \
    -H "Content-Type: application/json" \
    -d '{"isbn":"9780000000005","titre":"Livre atelier 5","auteur":"Anonyme","genre":"essai","annee":2026}' | tail -1
curl -s -w "\nmembre : HTTP %{http_code}\n" -X POST localhost:8085/membres \
    -H "Content-Type: application/json" -d '{"nom":"Ibrahim Traoré","email":"ibrahim@exemple.fr"}' | tail -1
curl -s -w "\ntemps total : %{time_total} s\n" -X POST localhost:8085/emprunts \
    -H "Content-Type: application/json" -d '{"isbn":"9780000000005","idMembre":4}' | tail -1
sleep 65   # @cache
curl -s localhost:9090/api/v1/rules | python -c '
import sys, json
for g in json.load(sys.stdin)["data"]["groups"]:
    for r in g["rules"]:
        if r["type"] == "alerting":
            print(r["name"], "->", r["state"])
'
