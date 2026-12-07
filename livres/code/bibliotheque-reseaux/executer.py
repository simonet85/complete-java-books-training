"""Exécute les commandes du tome Réseaux et enregistre leurs sorties réelles.

Usage (depuis bibliotheque-reseaux/) :   python executer.py            # tous les chapitres
                                         python executer.py ch03 ch04  # certains chapitres
Prérequis : Docker Desktop, Java 17 (pour construire le catalogue et les outils), une connexion Internet.
Les chapitres s'enchaînent : chacun reprend les machines dans l'état où le précédent les a laissées.

remise-a-zero.sh supprime les deux machines (serveur et client) au début et à la fin d'une exécution
complète ; le chapitre 0 les recrée. Chaque chapitre est un dossier chapitres/chNN/ :
  NN-nom.sh   une étape montrée dans le livre ; sortie dans sorties/chNN/NN-nom.txt
  xNN-nom.sh  un corrigé d'exercice, exécuté après les étapes du chapitre
La première ligne d'un script dit où il s'exécute :
  #@ hote     dans Git Bash, sous Windows, depuis bibliotheque-reseaux/
  #@ client   dans la machine « client », sous l'utilisateur awa
  (rien)      dans la machine « serveur », sous l'utilisateur awa, dans /home/awa
Les lignes terminées par « # @cache » sont exécutées mais pas imprimées. Un script dont le nom
finit par « -erreur » a le droit d'échouer.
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
    texte = script.read_text(encoding="utf-8")
    premiere = texte.splitlines()[0] if texte else ""
    corps = "set -e -o pipefail\n" + texte
    env = dict(os.environ, NO_COLOR="1", DOCKER_CLI_HINTS="false")
    if premiere.startswith("#@ hote"):
        commande = [BASH, "-c", "source ./outils.sh\n" + corps]
    else:
        machine = "client" if premiere.startswith("#@ client") else "serveur"
        env["MSYS_NO_PATHCONV"] = "1"
        commande = ["docker", "exec", "-u", "awa", "-w", "/home/awa",
                    "-e", "TERM=dumb", "-e", "COLUMNS=110", machine, "bash", "-c", corps]
    debut = time.time()
    r = subprocess.run(commande, cwd=ICI, env=env, stdout=subprocess.PIPE,
                       stderr=subprocess.STDOUT, timeout=900)
    sortie = ANSI.sub("", r.stdout.decode("utf-8", "replace")).replace("\r\n", "\n")
    sortie = "\n".join(l.rsplit("\r", 1)[-1] for l in sortie.split("\n"))
    print(f"  {script.name:<34} code {r.returncode}  {time.time() - debut:5.0f} s", flush=True)
    return r.returncode, sortie.strip("\n")


if len(sys.argv) == 1:                  # une exécution partielle garde les machines telles quelles
    subprocess.run([BASH, "remise-a-zero.sh"], cwd=ICI)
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
if len(sys.argv) == 1:
    subprocess.run([BASH, "remise-a-zero.sh"], cwd=ICI)
print("terminé")
