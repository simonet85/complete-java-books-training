"""Produit une évolution compatible de la spécification v2.

Ajoute un champ facultatif (resume), un paramètre facultatif (langue) et une
nouvelle opération. Aucune règle de compatibilité n'est violée : les clients
existants continuent de fonctionner sans changer de code.
"""
import json
import pathlib
import sys

if len(sys.argv) != 3:
    raise SystemExit("usage : faire_evoluer.py SPEC_V2.json SORTIE.json")

document = json.loads(pathlib.Path(sys.argv[1]).read_text(encoding="utf-8"))

schema = document["components"]["schemas"]["EntityModelLivreV2"]
schema["properties"]["resume"] = {
    "type": "string",
    "description": "Résumé facultatif, absent des réponses qui n'en ont pas.",
}

operation = document["paths"]["/api/v2/livres"]["get"]
operation.setdefault("parameters", []).append({
    "name": "langue",
    "in": "query",
    "required": False,
    "schema": {"type": "string", "enum": ["fr", "en"]},
    "description": "Langue des libellés, facultative.",
})

document["paths"]["/api/v2/livres/{isbn}/resume"] = {
    "get": {
        "tags": ["Livres v2"],
        "summary": "Lire le résumé d'un livre",
        "parameters": [{
            "name": "isbn", "in": "path", "required": True,
            "schema": {"type": "string"},
        }],
        "responses": {
            "200": {
                "description": "Résumé",
                "content": {"text/plain": {"schema": {"type": "string"}}},
            }
        },
    }
}

pathlib.Path(sys.argv[2]).write_text(
        json.dumps(document, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
print("évolution compatible écrite : champ resume, paramètre langue, opération /resume")
