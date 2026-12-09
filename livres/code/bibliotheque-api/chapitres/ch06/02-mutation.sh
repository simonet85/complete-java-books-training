set -e -o pipefail
reponse=$(curl -sS -X POST "$BASE/graphql" -H "Content-Type: application/json" --data-binary \
  '{"query":"mutation($input: LivreInput!) { ajouterLivre(input: $input) { isbn titre genre } }","variables":{"input":{"isbn":"978-2-9999-0200-8","titre":"GraphQL en pratique","auteur":"Test","annee":2026,"genre":"informatique"}}}')
echo "$reponse" | python -c '
import json, sys
d = json.load(sys.stdin)["data"]["ajouterLivre"]
print("ajouté      : " + d["titre"] + " (" + d["isbn"] + ", " + d["genre"] + ")")
'
reponse=$(curl -sS -X POST "$BASE/graphql" -H "Content-Type: application/json" --data-binary \
  '{"query":"{ livre(isbn: \"978-2-9999-0200-8\") { titre auteur annee } }"}')
echo "$reponse" | python -c '
import json, sys
d = json.load(sys.stdin)["data"]["livre"]
print("relu        : " + d["titre"] + " — " + d["auteur"] + " (" + str(d["annee"]) + ")")
'
