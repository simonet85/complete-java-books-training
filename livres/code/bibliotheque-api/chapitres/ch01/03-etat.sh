set -e -o pipefail
api "/api/v2/livres?page=0&taille=2" | python -c '
import json, sys
d = json.load(sys.stdin)
page = d["page"]
premier = d["_embedded"]["livres"][0]
total = page["totalElements"]
pages = page["totalPages"]
taille = page["size"]
isbn = premier["isbn"]
titre = premier["titre"]
print(f"catalogue : {total} livres, {pages} pages de {taille}")
print(f"premier    : {isbn} {titre}")
print("liens      : " + ", ".join(sorted(d["_links"])))
'
api "/api/v1/livres/978-2-0000-0001-3" | python -c '
import json, sys
d = json.load(sys.stdin)
titre = d["titre"]
auteur = d["auteur"]
annee = d["annee"]
print(f"v1         : {titre} — {auteur} ({annee})")
'
