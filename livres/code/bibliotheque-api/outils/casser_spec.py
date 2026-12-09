"""Produit une évolution cassante de la spécification v2.

Trois ruptures classiques : suppression d'un champ de réponse (annee),
suppression d'une opération, changement du type d'un paramètre. Un client de
la v2 cesse de fonctionner sans modification.
"""
import json
import pathlib
import sys

if len(sys.argv) != 3:
    raise SystemExit("usage : casser_spec.py SPEC_V2.json SORTIE.json")

document = json.loads(pathlib.Path(sys.argv[1]).read_text(encoding="utf-8"))

schema = document["components"]["schemas"]["EntityModelLivreV2"]
schema["properties"].pop("annee", None)
if "required" in schema and "annee" in schema["required"]:
    schema["required"].remove("annee")

document["paths"].pop("/api/v2/livres/{isbn}", None)

for parametre in document["paths"]["/api/v2/livres"]["get"].get("parameters", []):
    if parametre.get("name") == "taille":
        parametre["schema"] = {"type": "string"}

pathlib.Path(sys.argv[2]).write_text(
        json.dumps(document, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print("cassure écrite : champ annee supprimé, opération /{isbn} supprimée, taille devenue texte")
