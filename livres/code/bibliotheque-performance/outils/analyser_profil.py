"""Résume deux profils collapsed produits par async-profiler.

Usage : python outils/analyser_profil.py target/profils/cpu.collapsed target/profils/alloc.collapsed
"""
import collections
import re
import sys

ANNOTATION = re.compile(r"_\[[0-9a-z]+\]$")


def resume(chemin, titre, unite):
    lignes = [l for l in open(chemin, encoding="utf-8", errors="replace").read().splitlines() if l.strip()]
    total = 0
    feuilles = collections.Counter()
    for ligne in lignes:
        pile, compte = ligne.rsplit(" ", 1)
        n = int(compte)
        total += n
        feuille = ANNOTATION.sub("", pile.split(";")[-1])
        feuilles[feuille] += n
    print(f"{titre} : {total} {unite}, {len(lignes)} piles distinctes")
    for rang, (nom, compte) in enumerate(feuilles.most_common(6), 1):
        part = 100 * compte / total if total else 0
        print(f"  {rang}. {nom:62} {compte:6}  {part:5.1f} %")
    return total


def main():
    resume(sys.argv[1], "Profil CPU (itimer, 1 ms)", "échantillons")
    print()
    resume(sys.argv[2], "Profil allocations (intervalle 1 Mio)", "échantillons")


if __name__ == "__main__":
    main()
