"""Interroge le même livre par les trois voies de versionnement et compare."""
import json
import sys
import urllib.request

if len(sys.argv) != 2:
    raise SystemExit("usage : trois_voies.py BASE")

base = sys.argv[1]
variantes = [
    ("URI v1", "/api/v1/livres?taille=1", {}),
    ("URI v2", "/api/v2/livres?taille=1", {}),
    ("en-tête 2", "/api/livres?taille=1", {"X-API-Version": "2"}),
    ("Accept v2", "/api/livres?taille=1",
     {"Accept": "application/vnd.bibliotheque.v2+json"}),
]

for nom, chemin, entetes in variantes:
    requete = urllib.request.Request(base + chemin, headers=entetes)
    with urllib.request.urlopen(requete) as reponse:
        document = json.load(reponse)
        entete = reponse.headers
        if isinstance(document, list):
            livre = document[0]
        else:
            livre = document["_embedded"]["livres"][0]
        champs = ", ".join(sorted(k for k in livre if not k.startswith("_")))
        print(f"{nom:10} {reponse.status}  {entete.get('Content-Type'):46} "
              f"X-API-Version={entete.get('X-API-Version')} "
              f"Deprecation={entete.get('Deprecation', '-')}")
        print(f"{'':10} champs : {champs}")
