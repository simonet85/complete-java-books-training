# Les données réelles du membre 2 (koffi), lues avec son jeton.
JETON=$(curl -sf -X POST http://localhost:8180/realms/bibliotheque/protocol/openid-connect/token \
    -H "Content-Type: application/x-www-form-urlencoded" \
    -d "grant_type=password&client_id=bibliotheque-api&username=koffi&password=koffi&scope=openid" |
    python -c "import sys, json; print(json.load(sys.stdin)['access_token'])")

echo "Catalogue :"
curl -sf http://127.0.0.1:8090/livres -H "Authorization: Bearer $JETON" | python -c '
import json, sys
livres = json.load(sys.stdin)
print(len(livres), "livres ; indisponibles :",
      ", ".join(l["titre"] for l in livres if not l["disponible"]))
'

echo "Emprunts du membre 2 :"
curl -sf http://127.0.0.1:8090/emprunts/membre/2 -H "Authorization: Bearer $JETON" | python -c '
import json, sys
for e in json.load(sys.stdin):
    print(e["titre"], ":", e["debut"], "->", e["finPrevue"], "; retour", e["retour"] or "aucun")
'

echo "Notifications du membre 2 :"
curl -sf "http://127.0.0.1:8090/notifications?idMembre=2" -H "Authorization: Bearer $JETON" | python -c '
import json, sys
for n in json.load(sys.stdin):
    print(n["niveau"], ":", n["message"], "-", n["date"])
'
