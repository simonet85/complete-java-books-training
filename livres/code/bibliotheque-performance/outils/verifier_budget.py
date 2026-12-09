"""Vérifie un budget de performance à partir des mesures de la campagne.

Usage : python outils/verifier_budget.py [--p95-max MS]
Sort avec le code 1 si une seule ligne du budget est franchie.
"""
import argparse
import glob
import json
import pathlib
import re
import sys
import xml.etree.ElementTree as ET

from resumer_gatling import lire


def jmh(chemin):
    donnees = json.load(open(chemin, encoding="utf-8"))
    return {e["benchmark"].rsplit(".", 1)[-1]: e["primaryMetric"]["score"] for e in donnees}


def pauses_max_g1():
    maximum = 0.0
    for chemin in glob.glob("target/gc/G1-*.log"):
        for ligne in open(chemin, encoding="utf-8", errors="replace"):
            if " Pause " in ligne:
                trouve = re.search(r"([0-9]+(?:[.,][0-9]+)?)ms\s*$", ligne)
                if trouve:
                    maximum = max(maximum, float(trouve.group(1).replace(",", ".")))
    return maximum


def tests():
    total = echecs = 0
    for chemin in glob.glob("target/surefire-reports/TEST-*.xml"):
        racine = ET.parse(chemin).getroot()
        total += int(racine.get("tests", 0))
        echecs += int(racine.get("failures", 0)) + int(racine.get("errors", 0))
    return total, echecs


def main():
    parseur = argparse.ArgumentParser()
    parseur.add_argument("--p95-max", type=float, default=50.0,
                         help="plafond du 95e centile de la recherche indexée, en millisecondes")
    options = parseur.parse_args()

    resultats = []
    scores = jmh("target/jmh-resultat.json")
    for lent, rapide, libelle in (("isbnLineaire", "isbnIndexe", "ISBN"),
                                  ("titreLineaire", "titreIndexe", "titre")):
        if lent in scores and rapide in scores:
            seuil = scores[lent] / 50
            resultats.append((f"{libelle} indexé au moins 50 fois plus rapide",
                              scores[rapide] <= seuil,
                              f"{scores[lent] / scores[rapide]:.0f} fois"))
    if "concatenationPlus" in scores and "concatenationBuilder" in scores:
        gain = scores["concatenationBuilder"] / scores["concatenationPlus"]
        resultats.append(("StringBuilder au moins 20 fois plus rapide", gain >= 20, f"{gain:.0f} fois"))

    if pathlib.Path("target/gatling-lent.js").exists() and pathlib.Path("target/gatling-indexe.js").exists():
        lent = lire("target/gatling-lent.js")
        indexe = lire("target/gatling-indexe.js")
        resultats.append(("charge indexée sans échec", indexe["ko"] == 0, f"{indexe['ok']} OK"))
        resultats.append(("moyenne indexée sous 60 % de la lente",
                          indexe["moyenne"] <= lent["moyenne"] * 0.60,
                          f"{100 * indexe['moyenne'] / lent['moyenne']:.0f} %"))
        resultats.append((f"p95 indexé sous {options.p95_max:g} ms",
                          indexe["p95"] <= options.p95_max, f"{indexe['p95']:.0f} ms"))
    if glob.glob("target/gc/G1-*.log"):
        maximum = pauses_max_g1()
        resultats.append(("pause G1 sous 50 ms", maximum < 50, f"{maximum:.1f} ms"))
    nb_tests, echecs = tests()
    resultats.append(("suite de tests verte", nb_tests > 0 and echecs == 0,
                      f"{nb_tests} tests, {echecs} échec(s)"))

    print("Budget de performance")
    print("-" * 66)
    for libelle, ok, detail in resultats:
        print(f"[{'OK' if ok else 'KO'}] {libelle:44} {detail}")
    total_ok = sum(1 for _, ok, _ in resultats if ok)
    print(f"\n{total_ok}/{len(resultats)} lignes respectées")
    if total_ok != len(resultats):
        sys.exit(1)


if __name__ == "__main__":
    main()
