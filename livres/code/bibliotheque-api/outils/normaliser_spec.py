"""Normalise une spécification OpenAPI générée par springdoc.

Le serveur généré dépend de l'hôte et du port de la campagne ; un contrat ne
doit pas en dépendre. On force un serveur relatif « / » et une mise en forme
stable.
"""
import json
import pathlib
import sys

if len(sys.argv) != 3:
    raise SystemExit("usage : normaliser_spec.py ENTREE.json SORTIE.json")

source = pathlib.Path(sys.argv[1])
cible = pathlib.Path(sys.argv[2])
document = json.loads(source.read_text(encoding="utf-8"))
document["servers"] = [{"url": "/"}]
cible.write_text(json.dumps(document, ensure_ascii=False, indent=2) + "\n",
                 encoding="utf-8", newline="\n")
print(f"{source.name} -> {cible.name} : serveur normalisé à /")
