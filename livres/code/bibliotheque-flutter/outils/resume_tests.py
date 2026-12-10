"""Compte les résultats d'un rapport JSON produit par flutter test --reporter json.

Usage : python outils/resume_tests.py resultats-tests.json [--noms]
"""
import json
import pathlib
import sys

arguments = [a for a in sys.argv[1:] if not a.startswith("--")]
afficher_noms = "--noms" in sys.argv[1:]
chemin = pathlib.Path(arguments[0] if arguments else "resultats-tests.json")
if not chemin.exists():
    sys.exit(f"{chemin} absent : lancer flutter test --reporter json d'abord")

noms = {}
noms_reussis = []
reussis = 0
ignores = 0
echecs = []
duree = 0.0

for ligne in chemin.read_text(encoding="utf-8").splitlines():
    ligne = ligne.strip()
    if not ligne.startswith("{"):
        continue
    try:
        evenement = json.loads(ligne)
    except json.JSONDecodeError:
        continue
    genre = evenement.get("type")
    if genre == "testStart":
        noms[evenement["test"]["id"]] = evenement["test"]["name"]
    elif genre == "testDone" and not evenement.get("hidden"):
        if evenement.get("skipped"):
            ignores += 1
        elif evenement.get("result") == "success":
            reussis += 1
            noms_reussis.append(noms.get(evenement.get("testID"), "?"))
        else:
            echecs.append(noms.get(evenement.get("testID"), "?"))
    elif genre == "done":
        duree = evenement.get("time", 0) / 1000

print(
    f"tests : {reussis} {'réussi' if reussis == 1 else 'réussis'}, "
    f"{len(echecs)} {'échec' if len(echecs) == 1 else 'échecs'}, "
    f"{ignores} {'ignoré' if ignores == 1 else 'ignorés'}"
)
print(f"durée : {duree:.1f} s")
if afficher_noms:
    for nom in noms_reussis:
        print("  ", nom)
if echecs:
    print("échecs :")
    for nom in echecs:
        print("  -", nom)
    sys.exit(1)
