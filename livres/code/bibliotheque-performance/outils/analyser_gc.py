"""Agrège les passes GC écrites par le chapitre 8.

Usage : python outils/analyser_gc.py target/gc
Chaque passe produit <nom>-<n>.txt (sortie du programme) et <nom>-<n>.log (-Xlog:gc).
"""
import collections
import pathlib
import re
import sys

LIBELLES = {
    "Serial": "Serial",
    "Parallel": "Parallel",
    "G1": "G1",
    "G1_20": "G1 (objectif 20 ms)",
}
ORDRE = ["Serial", "Parallel", "G1", "G1_20"]
DUREE = re.compile(r"duree_ms=(\d+)")
OCTETS = re.compile(r"octets_alloues=(\d+)")
PAUSE = re.compile(r"([0-9]+(?:[.,][0-9]+)?)ms\s*$")


def main():
    dossier = pathlib.Path(sys.argv[1])
    donnees = collections.defaultdict(list)
    for fichier in sorted(dossier.glob("*-*.txt")):
        nom, passe = fichier.stem.rsplit("-", 1)
        log = fichier.with_suffix(".log")
        sortie = fichier.read_text(encoding="utf-8")
        duree = int(DUREE.search(sortie).group(1))
        octets = int(OCTETS.search(sortie).group(1))
        pauses = []
        for ligne in log.read_text(encoding="utf-8", errors="replace").splitlines():
            if " Pause " in ligne:
                trouve = PAUSE.search(ligne)
                if trouve:
                    pauses.append(float(trouve.group(1).replace(",", ".")))
        donnees[nom].append((duree, octets, pauses))

    print(f"{'Collecteur':20} {'Durée moy.':>11} {'Pauses':>8} {'Cumul pause':>12} "
          f"{'Pause max.':>11} {'Débit alloc.':>13}")
    print("-" * 82)
    for nom in ORDRE:
        passes = donnees.get(nom, [])
        if not passes:
            continue
        duree = sum(p[0] for p in passes) / len(passes) / 1000
        nb = sum(len(p[2]) for p in passes) / len(passes)
        cumul = sum(sum(p[2]) for p in passes) / len(passes)
        maximum = max((max(p[2]) if p[2] else 0) for p in passes)
        octets = passes[0][1]
        debit = octets / duree / 1_000_000_000
        print(f"{LIBELLES[nom]:20} {duree:9.2f} s {nb:8.1f} {cumul:10.1f} ms "
              f"{maximum:9.2f} ms {debit:10.2f} Go/s")
    print(f"\nMoyenne de {len(next(iter(donnees.values())))} passes, tas fixe 128 Mio, "
          "32000 blocs de 256 Kio par passe.")


if __name__ == "__main__":
    main()
