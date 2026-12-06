"""Exécute les commandes du tome Terraform et Ansible et enregistre leurs sorties réelles.

Usage (depuis bibliotheque-infra/) :  python executer.py
Prérequis : Terraform dans C:\tools\terraform, Docker Desktop, et l'API du tome 6 compilée
(code/bibliotheque-conteneurs/api/target/quarkus-app).

Les chapitres s'enchaînent sur la même infrastructure : remise-a-zero.sh est lancé une
seule fois, au début. Chaque chapitre est un dossier chapitres/chNN/ :
  NN-nom.sh   une étape montrée dans le livre ; sortie dans sorties/chNN/NN-nom.txt
  xNN-nom.sh  un corrigé d'exercice, exécuté après les étapes du chapitre
Les lignes terminées par « # @cache » sont exécutées mais pas imprimées. Un script dont le nom
finit par « -erreur » a le droit d'échouer. Les couleurs sont coupées (TF_CLI_ARGS, NO_COLOR).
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
    env = dict(os.environ, MSYS_NO_PATHCONV="1", NO_COLOR="1", TF_CLI_ARGS="-no-color",
               TF_IN_AUTOMATION="1", DOCKER_CLI_HINTS="false",
               PATH=r"C:\tools\terraform;" + os.environ["PATH"])
    debut = time.time()
    r = subprocess.run([BASH, "-c", texte], cwd=ICI, env=env, stdout=subprocess.PIPE,
                       stderr=subprocess.STDOUT, timeout=3600)
    sortie = ANSI.sub("", r.stdout.decode("utf-8", "replace")).replace("\r\n", "\n")
    sortie = "\n".join(l.rsplit("\r", 1)[-1] for l in sortie.split("\n"))
    print(f"  {script.name:<34} code {r.returncode}  {time.time() - debut:5.0f} s", flush=True)
    return r.returncode, sortie.strip("\n")


subprocess.run([BASH, "remise-a-zero.sh"], cwd=ICI, env=dict(os.environ, MSYS_NO_PATHCONV="1"))
for dossier in sorted((ICI / "chapitres").iterdir()):
    if not dossier.is_dir() or (len(sys.argv) > 1 and dossier.name not in sys.argv[1:]):
        continue
    print(dossier.name, flush=True)
    cible = ICI / "sorties" / dossier.name
    cible.mkdir(parents=True, exist_ok=True)
    for script in sorted(dossier.glob("[0-9]*.sh")) + sorted(dossier.glob("x*.sh")):
        code, sortie = lancer(script)
        (cible / (script.stem + ".txt")).write_text(sortie + "\n", encoding="utf-8")
        if code != 0 and not script.stem.endswith("-erreur"):
            sys.exit(f"{script} : code {code}\n{sortie[-3000:]}")
print("terminé")
