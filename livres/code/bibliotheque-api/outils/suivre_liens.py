"""Suit les liens HAL d'une collection paginée, sans construire d'URL à la main."""
import json
import sys
import urllib.request

if len(sys.argv) != 4:
    raise SystemExit("usage : suivre_liens.py BASE CHEMIN PAGES")

base, chemin, pages = sys.argv[1], sys.argv[2], int(sys.argv[3])
url = base + chemin
for _ in range(pages):
    with urllib.request.urlopen(url) as reponse:
        document = json.load(reponse)
    page = document["page"]
    premier = document["_embedded"]["livres"][0]
    print(f"page {page['number']:2} sur {page['totalPages'] - 1:2} : "
          f"{premier['titre']} ({premier['isbn']})")
    print(f"  self : {document['_links']['self']['href']}")
    suivant = document["_links"].get("next")
    if not suivant:
        break
    print(f"  next : {suivant['href']}")
    url = base + suivant["href"]
