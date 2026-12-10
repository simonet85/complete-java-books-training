"""Exécute la campagne du tome 31 (Flutter et Dart) et garde les sorties.

Usage (depuis code/bibliotheque-flutter/) : python executer.py            # tous les chapitres
                                          python executer.py ch04 ch05  # certains chapitres
Prérequis : Flutter 3.50 (Dart 3.14), Python 3, Git Bash ; Edge pour les captures.
Le SDK peut être absent du PATH : outils.sh ajoute /c/tools/flutter/bin.

Chaque script chapitres/chNN/NN-nom.sh écrit sa sortie réelle dans
sorties/chNN/NN-nom.txt. Un code de sortie non nul arrête la campagne.
Les serveurs de démonstration sont arrêtés dans tous les cas.
"""
import os
import pathlib
import re
import subprocess
import sys
import time

ICI = pathlib.Path(__file__).resolve().parent
BASH = r"C:\Program Files\Git\bin\bash.exe"
ANSI = re.compile(r"\x1b\[[0-9;?]*[A-Za-z]")


def lancer(script):
    texte = "source ./outils.sh\nset -e -o pipefail\n" + script.read_text(encoding="utf-8")
    env = dict(os.environ, NO_COLOR="1")
    debut = time.time()
    resultat = subprocess.run([BASH, "-c", texte], cwd=ICI, env=env, stdout=subprocess.PIPE,
                              stderr=subprocess.STDOUT, timeout=3600)
    sortie = ANSI.sub("", resultat.stdout.decode("utf-8", "replace")).replace("\r\n", "\n")
    sortie = "\n".join(ligne.rsplit("\r", 1)[-1] for ligne in sortie.split("\n"))
    print(f"  {script.name:<28} code {resultat.returncode}  {time.time() - debut:5.1f} s", flush=True)
    return resultat.returncode, sortie.strip("\n")


try:
    for dossier in sorted((ICI / "chapitres").iterdir()):
        if not dossier.is_dir() or (len(sys.argv) > 1 and dossier.name not in sys.argv[1:]):
            continue
        print(dossier.name, flush=True)
        cible = ICI / "sorties" / dossier.name
        cible.mkdir(parents=True, exist_ok=True)
        for script in sorted(dossier.glob("[0-9]*.sh")):
            code, sortie = lancer(script)
            (cible / (script.stem + ".txt")).write_text(sortie + "\n", encoding="utf-8")
            if code != 0:
                sys.exit(f"{script} : code {code}\n{sortie[-3000:]}")
finally:
    subprocess.run([BASH, "-c", "source ./outils.sh; arreter_web; arreter_api"], cwd=ICI, env=os.environ)
print("terminé ; les sorties réelles sont dans sorties/")
