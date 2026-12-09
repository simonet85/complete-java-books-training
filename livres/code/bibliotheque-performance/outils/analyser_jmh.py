"""Résume un fichier JSON JMH en tableau lisible.

Usage : python outils/analyser_jmh.py target/jmh-resultat.json
"""
import json
import sys

NOMS = {
    "CatalogueBenchmark.isbnLineaire": "ISBN, parcours linéaire",
    "CatalogueBenchmark.isbnIndexe": "ISBN, table indexée",
    "CatalogueBenchmark.titreLineaire": "Titre, parcours linéaire",
    "CatalogueBenchmark.titreIndexe": "Titre, arbre indexé",
    "CatalogueBenchmark.isbnAbsentLineaire": "ISBN absent, linéaire",
    "CatalogueBenchmark.isbnAbsentIndexe": "ISBN absent, indexé",
    "ChainesBenchmark.concatenationPlus": "Chaînes, opérateur +",
    "ChainesBenchmark.concatenationBuilder": "Chaînes, StringBuilder",
    "AllocationBenchmark.sommePrimitive": "Somme, long[]",
    "AllocationBenchmark.sommeBoxee": "Somme, Long[]",
}


def nom(benchmark):
    court = benchmark.rsplit(".", 2)[-2] + "." + benchmark.rsplit(".", 1)[-1]
    return NOMS.get(court, court)


def nombre(valeur):
    if valeur >= 1000:
        return f"{valeur:,.0f}".replace(",", " ")
    if valeur >= 1:
        return f"{valeur:.3f}"
    return f"{valeur:.4f}"


def main():
    donnees = json.load(open(sys.argv[1], encoding="utf-8"))
    index = {}
    print(f"{'Mesure':36} {'Score':>12} {'Erreur':>10}  Unité")
    print("-" * 76)
    for entree in donnees:
        court = entree["benchmark"].rsplit(".", 1)[-1]
        cle = entree["benchmark"].rsplit(".", 2)[-2] + "." + court
        metrique = entree["primaryMetric"]
        score = metrique["score"]
        erreur = metrique.get("scoreError")
        index[cle] = score
        texte_erreur = "—" if erreur is None or erreur != erreur else nombre(erreur)
        print(f"{nom(entree['benchmark']):36} {nombre(score):>12} {texte_erreur:>10}  "
              f"{metrique['scoreUnit']}")
    print()
    for gauche, droite, libelle in [
        ("CatalogueBenchmark.isbnLineaire", "CatalogueBenchmark.isbnIndexe", "ISBN"),
        ("CatalogueBenchmark.titreLineaire", "CatalogueBenchmark.titreIndexe", "titre"),
    ]:
        if gauche in index and droite in index and index[droite] > 0:
            print(f"Gain {libelle} : {index[gauche] / index[droite]:,.0f} fois moins de temps par opération"
                  .replace(",", " "))
    if "ChainesBenchmark.concatenationPlus" in index and "ChainesBenchmark.concatenationBuilder" in index:
        gain = index["ChainesBenchmark.concatenationBuilder"] / index["ChainesBenchmark.concatenationPlus"]
        print(f"Chaînes : {gain:,.0f} fois plus d'opérations par seconde avec StringBuilder".replace(",", " "))


if __name__ == "__main__":
    main()
