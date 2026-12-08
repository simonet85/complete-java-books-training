"""Résume la couverture JaCoCo (target/site/jacoco/jacoco.csv).

Usage : python resume_jacoco.py [CLASSE] [--all]
"""
import csv
import pathlib
import sys

FICHIER = pathlib.Path("target/site/jacoco/jacoco.csv")
if not FICHIER.exists():
    sys.exit("aucun rapport JaCoCo : lancer le profil jacoco puis jacoco:report")

filtre = next((a for a in sys.argv[1:] if not a.startswith("--")), None)
tous = "--all" in sys.argv
lignes = list(csv.DictReader(FICHIER.open(encoding="utf-8")))
if not tous:
    lignes = [l for l in lignes if filtre is None or l["CLASS"] == filtre]
if not lignes:
    sys.exit("classe absente du rapport JaCoCo")

for ligne in lignes:
    couvertes = int(ligne["LINE_COVERED"])
    totales = couvertes + int(ligne["LINE_MISSED"])
    branches = int(ligne["BRANCH_COVERED"])
    branches_totales = branches + int(ligne["BRANCH_MISSED"])
    pct = 100.0 * couvertes / totales if totales else 0.0
    pct_branches = 100.0 * branches / branches_totales if branches_totales else 0.0
    print(f"{ligne['CLASS']:<22} lignes {couvertes}/{totales} ({pct:.0f} %)"
          f"   branches {branches}/{branches_totales} ({pct_branches:.0f} %)")
