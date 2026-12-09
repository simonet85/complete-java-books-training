set -e -o pipefail
reponse=$(curl -sS -X POST "$BASE/graphql" -H "Content-Type: application/json" --data-binary \
  '{"query":"query($isbn: ID!) { livre(isbn: $isbn) { titre auteur annee genre disponible } }","variables":{"isbn":"978-2-0000-0001-3"}}')
echo "$reponse" | python -c '
import json, sys
d = json.load(sys.stdin)["data"]["livre"]
titre = d["titre"]
auteur = d["auteur"]
annee = d["annee"]
genre = d["genre"]
disponible = d["disponible"]
print(f"titre       : {titre}")
print(f"auteur      : {auteur}")
print(f"annee       : {annee}")
print(f"genre       : {genre}")
print(f"disponible  : {disponible}")
'
