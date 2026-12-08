"""Exécute les commandes du tome Tests avancés et enregistre leurs sorties réelles.

Usage (depuis code/bibliotheque-tests/) : python executer.py            # tous les chapitres
                                          python executer.py ch04 ch05  # certains chapitres
Prérequis : Java 17, Python 3, Git Bash.

Chaque chapitre est un dossier chapitres/chNN/ ; chaque script NN-nom.sh écrit
sa sortie dans sorties/chNN/NN-nom.txt. Un script dont le nom finit par
« -erreur » a le droit d'échouer : il montre une démonstration ou une violation.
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
    r = subprocess.run([BASH, "-c", texte], cwd=ICI, env=env, stdout=subprocess.PIPE,
                       stderr=subprocess.STDOUT, timeout=1800)
    sortie = ANSI.sub("", r.stdout.decode("utf-8", "replace")).replace("\r\n", "\n")
    sortie = "\n".join(l.rsplit("\r", 1)[-1] for l in sortie.split("\n"))
    print(f"  {script.name:<28} code {r.returncode}  {time.time() - debut:4.1f} s", flush=True)
    return r.returncode, sortie.strip("\n")


subprocess.run([BASH, "-c", "env -u MSYS_NO_PATHCONV ./mvnw -q clean"], cwd=ICI)
for dossier in sorted((ICI / "chapitres").iterdir()):
    if not dossier.is_dir() or (len(sys.argv) > 1 and dossier.name not in sys.argv[1:]):
        continue
    print(dossier.name, flush=True)
    cible = ICI / "sorties" / dossier.name
    cible.mkdir(parents=True, exist_ok=True)
    for script in sorted(dossier.glob("[0-9]*.sh")):
        code, sortie = lancer(script)
        (cible / (script.stem + ".txt")).write_text(sortie + "\n", encoding="utf-8")
        if code != 0 and not script.stem.endswith("-erreur"):
            sys.exit(f"{script} : code {code}\n{sortie[-3000:]}")
print("terminé")
