set -e -o pipefail
reponse=$(curl -sS -X POST "$BASE/graphql" -H "Content-Type: application/json" --data-binary \
  '{"query":"{ __schema { queryType { name fields { name } } } }"}')
echo "$reponse" | python -c '
import json, sys
type_ = json.load(sys.stdin)["data"]["__schema"]["queryType"]
print("Query   : " + type_["name"] + " -> " + ", ".join(champ["name"] for champ in type_["fields"]))
'
reponse=$(curl -sS -X POST "$BASE/graphql" -H "Content-Type: application/json" --data-binary \
  '{"query":"{ __schema { mutationType { name fields { name } } } }"}')
echo "$reponse" | python -c '
import json, sys
type_ = json.load(sys.stdin)["data"]["__schema"]["mutationType"]
print("Mutation: " + type_["name"] + " -> " + ", ".join(champ["name"] for champ in type_["fields"]))
'
