set -e -o pipefail
python -c '
import json
d = json.load(open("target/openapi-v1.json", encoding="utf-8"))
op = d["paths"]["/api/v1/livres"]["get"]
print("opération :", op.get("operationId"))
print("résumé    :", op.get("summary"))
print("tags      :", ", ".join(op.get("tags", [])))
for p in op.get("parameters", []):
    schema = p.get("schema", {})
    nom = p.get("name")
    emplacement = p.get("in")
    type_ = schema.get("type", "?")
    requis = p.get("required", False)
    print(f"  {nom:10} {emplacement:6} {type_} requis={requis}")
for code, reponse in op["responses"].items():
    for media, valeur in reponse.get("content", {}).items():
        schema = valeur.get("schema", {})
        ref = schema.get("$ref", schema.get("type", "?")).split("/")[-1]
        print(f"  {code} {media} -> {ref}")
'
