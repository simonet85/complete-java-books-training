"""Résume la couverture de lignes JaCoCo, module par module.

Usage : python outils/resume_jacoco.py
"""
import pathlib
import sys
import xml.etree.ElementTree as ET

ICI = pathlib.Path(__file__).resolve().parent.parent


def compteur(racine, genre):
    for element in list(racine):
        if element.tag.rsplit("}", 1)[-1] == "counter" and element.get("type") == genre:
            return int(element.get("covered", 0)), int(element.get("missed", 0))
    return 0, 0


def principal():
    rapports = []
    for fichier in sorted(ICI.glob("*/target/site/jacoco/jacoco.xml")):
        if not fichier.relative_to(ICI).parts[0].startswith("consommateur"):
            rapports.append(fichier)
    if not rapports:
        sys.exit("aucun rapport JaCoCo trouvé")
    print(f"{'module':<14} {'couvertes':>10} {'total':>8} {'couverture':>11}")
    couvertes = manquees = 0
    for fichier in rapports:
        module = fichier.relative_to(ICI).parts[0]
        racine = ET.parse(fichier).getroot()
        couvert, manque = compteur(racine, "LINE")
        couvertes += couvert
        manquees += manque
        total = couvert + manque
        taux = 100.0 * couvert / total if total else 0.0
        print(f"{module:<14} {couvert:>10} {total:>8} {taux:>10.1f} %")
    total = couvertes + manquees
    taux = 100.0 * couvertes / total if total else 0.0
    print(f"{'TOTAL':<14} {couvertes:>10} {total:>8} {taux:>10.1f} %")


principal()
