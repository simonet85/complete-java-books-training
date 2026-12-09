set -e -o pipefail
api "/api/v2/livres?page=1&taille=2" | python -c '
import json, sys
d = json.load(sys.stdin)
page = d["page"]
liens = ", ".join(rel + " -> " + lien["href"] for rel, lien in d["_links"].items())
print("_links    : " + liens)
print("_embedded : " + ", ".join(d["_embedded"]))
premier = d["_embedded"]["livres"][0]
sous_liens = ", ".join(premier["_links"])
print("élément   : " + premier["isbn"] + " — liens " + sous_liens)
print("page      : " + str(page["number"]) + " / " + str(page["totalPages"] - 1)
      + ", " + str(page["totalElements"]) + " éléments")
'
