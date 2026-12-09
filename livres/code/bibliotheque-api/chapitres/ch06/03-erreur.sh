set -e -o pipefail
reponse=$(curl -sS -X POST "$BASE/graphql" -H "Content-Type: application/json" --data-binary \
  '{"query":"{ livre(isbn: \"inconnu\") { titre } }"}')
echo "$reponse" | python -c '
import json, sys
d = json.load(sys.stdin)
erreur = d["errors"][0]
extensions = erreur.get("extensions", {})
print("message     : " + erreur["message"])
print("code        : " + extensions.get("code", "-"))
print("classification : " + extensions.get("classification", "-"))
print("data.livre  : " + json.dumps(d.get("data", {}).get("livre")))
'
