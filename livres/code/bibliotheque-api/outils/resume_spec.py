"""Décrit une spécification OpenAPI : version, chemins, opérations, schémas."""
import json
import pathlib
import sys

if len(sys.argv) != 2:
    raise SystemExit("usage : resume_spec.py SPEC.json")

document = json.loads(pathlib.Path(sys.argv[1]).read_text(encoding="utf-8"))
info = document.get("info", {})
print(f"titre     : {info.get('title', '?')}")
print(f"version   : {info.get('version', '?')}")
print(f"openapi   : {document.get('openapi', '?')}")
print(f"serveur   : {document.get('servers', [{}])[0].get('url', '?')}")
chemins = document.get("paths", {})
operations = [(methode.upper(), chemin)
              for chemin, item in chemins.items()
              for methode in item if methode in {"get", "post", "put", "patch", "delete"}]
print(f"chemins   : {len(chemins)}")
for methode, chemin in sorted(operations, key=lambda o: (o[1], o[0])):
    resume = chemins[chemin][methode.lower()].get("summary", "")
    print(f"  {methode:6} {chemin:32} {resume}")
schemas = document.get("components", {}).get("schemas", {})
print(f"schémas   : {', '.join(sorted(schemas))}")
