"""Lit les métriques secondaires gc.* d'un résultat JMH JSON.

Usage : python outils/analyser_jmh_gc.py target/jmh-gc.json
"""
import json
import sys


def main():
    donnees = json.load(open(sys.argv[1], encoding="utf-8"))
    valeurs = {}
    print(f"{'Recherche de titre':28} {'Octets/op':>14} {'Débit alloué':>14}")
    print("-" * 60)
    for entree in donnees:
        nom = entree["benchmark"].rsplit(".", 1)[-1]
        secondaires = entree.get("secondaryMetrics", {})
        octets = secondaires.get("gc.alloc.rate.norm", {}).get("score")
        debit = secondaires.get("gc.alloc.rate", {}).get("score")
        if octets is None:
            continue
        valeurs[nom] = octets
        print(f"{nom:28} {octets:12,.0f} B {debit:11,.1f} Mo/s".replace(",", " "))
    if "titreLineaire" in valeurs and "titreIndexe" in valeurs and valeurs["titreIndexe"] > 0:
        print(f"\nRapport d'allocation : {valeurs['titreLineaire'] / valeurs['titreIndexe']:,.0f} fois moins"
              .replace(",", " "))


if __name__ == "__main__":
    main()
