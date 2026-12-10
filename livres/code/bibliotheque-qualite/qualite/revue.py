"""Revue automatique de motifs interdits, en complément des outils.

Usage (depuis code/bibliotheque-qualite/) :
    python qualite/revue.py src/main/java/fr/exemple/bibliotheque/qualite/avant
    python qualite/revue.py src/main/java/fr/exemple/bibliotheque/qualite/propre

Ce n'est ni Checkstyle ni SonarQube : c'est la partie mécanique de la revue,
celle qu'on vérifie avant de lire le diff.
"""
import re
import pathlib
import sys

MOTIFS = [
    ("ecriture console", re.compile(r"System\.(out|err)\.")),
    ("exception trop large", re.compile(r"catch\s*\(\s*Exception\b")),
    ("travail en suspens", re.compile(r"\b(TODO|FIXME)\b")),
    ("trace brute", re.compile(r"printStackTrace\s*\(")),
    ("encodage par defaut", re.compile(r"new\s+String\s*\(")),
    ("resultat ignore", re.compile(r"\.delete\s*\(\s*\)\s*;")),
]


def main():
    if len(sys.argv) != 2:
        sys.exit("usage : python qualite/revue.py <dossier-java>")
    racine = pathlib.Path(sys.argv[1])
    fichiers = sorted(racine.rglob("*.java"))
    if not fichiers:
        sys.exit(f"aucun fichier Java sous {racine}")
    alertes = []
    for fichier in fichiers:
        for numero, ligne in enumerate(fichier.read_text(encoding="utf-8").splitlines(), 1):
            for libelle, motif in MOTIFS:
                if motif.search(ligne):
                    alertes.append((fichier.name, numero, libelle, ligne.strip()[:90]))
    print(f"revue mecanique de {len(fichiers)} fichier(s) sous {racine.as_posix()}")
    for nom, numero, libelle, extrait in alertes:
        print(f"  {nom}:{numero} [{libelle}] {extrait}")
    print(f"total : {len(alertes)} alerte(s)")
    if not alertes:
        print("aucun motif interdit : la lecture humaine peut commencer")


if __name__ == "__main__":
    main()
