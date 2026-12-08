curl -s "localhost:3001/api/search?query=bibliotheque" | json
curl -s localhost:3001/api/dashboards/uid/bibliotheque | python -c '
import sys, json
tableau = json.load(sys.stdin)["dashboard"]
print(tableau["title"], ":", len(tableau["panels"]), "panneaux")
for p in tableau["panels"]:
    print("  -", p["title"])
'
