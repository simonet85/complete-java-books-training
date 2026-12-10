"""Exécute la campagne du tome 29 (qualité et dette technique) et garde les sorties.

Usage (depuis code/bibliotheque-qualite/) : python executer.py            # tous les chapitres
                                          python executer.py ch04 ch05  # certains chapitres
Prérequis : Java 17, Maven 3.9, Python 3, Git Bash, Docker Desktop.

Chaque script chapitres/chNN/NN-nom.sh écrit sa sortie réelle dans
sorties/chNN/NN-nom.txt. Un code de sortie non nul arrête la campagne : la
porte du chapitre 10 doit passer pour que le tome soit considéré comme joué.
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
                              stderr=subprocess.STDOUT, timeout=1800)
    sortie = ANSI.sub("", resultat.stdout.decode("utf-8", "replace")).replace("\r\n", "\n")
    sortie = "\n".join(ligne.rsplit("\r", 1)[-1] for ligne in sortie.split("\n"))
    print(f"  {script.name:<28} code {resultat.returncode}  {time.time() - debut:5.1f} s", flush=True)
    return resultat.returncode, sortie.strip("\n")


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
print("terminé ; SonarQube et son volume ont été arrêtés par ch10/03")
