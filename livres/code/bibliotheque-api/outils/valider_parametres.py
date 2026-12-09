"""Envoie trois paramètres invalides et affiche le ProblemDetail obtenu."""
import json
import sys
import urllib.error
import urllib.request

if len(sys.argv) != 2:
    raise SystemExit("usage : valider_parametres.py BASE")

base = sys.argv[1]
for etiquette, chemin in [
        ("page négative", "/api/v1/livres?page=-1"),
        ("taille hors borne", "/api/v1/livres?taille=500"),
        ("page non numérique", "/api/v1/livres?page=abc")]:
    try:
        with urllib.request.urlopen(base + chemin) as reponse:
            print(etiquette, reponse.status)
    except urllib.error.HTTPError as erreur:
        corps = json.loads(erreur.read().decode("utf-8"))
        print(f"{etiquette:20} {erreur.code}  {corps.get('type', '').split('/')[-1]:18} "
              f"{corps.get('title')}")
        print(f"{'':20} {corps.get('detail')}")
        for message in corps.get("erreurs", []):
            print(f"{'':20}   {message}")
