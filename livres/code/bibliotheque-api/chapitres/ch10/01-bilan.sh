set -e -o pipefail
python -c '
import json, pathlib, urllib.request
base = "http://127.0.0.1:8092"
with urllib.request.urlopen(base + "/api/v2/livres?taille=1") as reponse:
    total = json.load(reponse)["page"]["totalElements"]
rapports = pathlib.Path("target/surefire-reports").glob("*.txt")
tests = echecs = 0
for rapport in rapports:
    for ligne in rapport.read_text(encoding="utf-8").splitlines():
        if ligne.startswith("Tests run:"):
            morceaux = ligne.replace(",", " ").split()
            tests += int(morceaux[2])
            echecs += int(morceaux[4]) + int(morceaux[6])
sorties = len(list(pathlib.Path("sorties").glob("*/*.txt")))
print(f"catalogue : {total} livres")
print(f"tests     : {tests} exécutés, {echecs} échec(s)")
print(f"contrats  : v1 et v2 versionnés, porte de contrat au chapitre 9")
print(f"sorties   : {sorties} fichiers avant ce bilan")
'
