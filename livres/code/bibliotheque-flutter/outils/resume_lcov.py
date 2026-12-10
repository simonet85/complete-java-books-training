"""Résume un fichier lcov.info produit par flutter test --coverage."""
import pathlib
import sys

chemin = pathlib.Path(sys.argv[1] if len(sys.argv) > 1 else "coverage/lcov.info")
if not chemin.exists():
    sys.exit(f"{chemin} absent : lancer flutter test --coverage d'abord")

fichiers = []
courant = None
for ligne in chemin.read_text(encoding="utf-8").splitlines():
    if ligne.startswith("SF:"):
        courant = {"fichier": ligne[3:], "lf": 0, "lh": 0, "brf": 0, "brh": 0}
    elif courant is not None and ligne.startswith("LF:"):
        courant["lf"] = int(ligne[3:])
    elif courant is not None and ligne.startswith("LH:"):
        courant["lh"] = int(ligne[3:])
    elif courant is not None and ligne.startswith("BRF:"):
        courant["brf"] = int(ligne[4:])
    elif courant is not None and ligne.startswith("BRH:"):
        courant["brh"] = int(ligne[4:])
    elif ligne == "end_of_record" and courant is not None:
        fichiers.append(courant)
        courant = None

lf = sum(f["lf"] for f in fichiers)
lh = sum(f["lh"] for f in fichiers)
brf = sum(f["brf"] for f in fichiers)
brh = sum(f["brh"] for f in fichiers)

print(f"fichiers mesurés : {len(fichiers)}")
print(f"lignes couvertes : {lh}/{lf} ({100 * lh / lf:.1f} %)" if lf else "lignes : aucune")
if brf:
    print(f"branches couvertes : {brh}/{brf} ({100 * brh / brf:.1f} %)")

faibles = sorted(
    (f for f in fichiers if f["lf"]),
    key=lambda f: f["lh"] / f["lf"],
)[:6]
print("fichiers les moins couverts :")
for f in faibles:
    nom = f["fichier"].split("lib/")[-1]
    print(f"  {nom:<44} {100 * f['lh'] / f['lf']:5.1f} % ({f['lh']}/{f['lf']})")
