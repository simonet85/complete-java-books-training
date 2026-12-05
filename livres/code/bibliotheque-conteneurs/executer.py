"""Exécute les commandes du tome Docker et Kubernetes et enregistre leurs sorties réelles.

Usage (depuis bibliotheque-conteneurs/) :  python executer.py            # tous les chapitres
                                           python executer.py ch03 ch04  # certains chapitres

Chaque chapitre est un dossier chapitres/chNN/ :
  _prep.sh      préparation silencieuse (facultative), après la remise à zéro
  NN-nom.sh     une étape montrée dans le livre ; sa sortie va dans sorties/chNN/NN-nom.txt
  xNN-nom.sh    un corrigé d'exercice, exécuté après les étapes du chapitre
Avant chaque chapitre, remise-a-zero.sh supprime tout ce que le livre a créé (conteneurs,
réseau, volume, projet Compose, namespace Kubernetes) : chaque chapitre part de rien.
Les lignes terminées par « # @cache » (attentes, préparatifs) sont exécutées mais pas imprimées.
Les scripts tournent dans Git Bash, avec MSYS_NO_PATHCONV=1 (chemins Linux non convertis).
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


def lancer(script, montrer=True):
    texte = "source ./outils.sh\nset -e -o pipefail\n" + script.read_text(encoding="utf-8")
    env = dict(os.environ, MSYS_NO_PATHCONV="1", DOCKER_CLI_HINTS="false", NO_COLOR="1")
    debut = time.time()
    # sortie normale et erreurs dans un seul flux, dans l'ordre où elles arrivent
    r = subprocess.run([BASH, "-c", texte], cwd=ICI, env=env, stdout=subprocess.PIPE,
                       stderr=subprocess.STDOUT, timeout=1800)
    sortie = r.stdout.decode("utf-8", "replace")
    sortie = ANSI.sub("", sortie).replace("\r\n", "\n")
    sortie = "\n".join(l.rsplit("\r", 1)[-1] for l in sortie.split("\n"))  # barres de progression
    if montrer:
        print(f"  {script.name:<34} code {r.returncode}  {time.time() - debut:5.0f} s")
    return r.returncode, sortie.strip("\n")


def chapitre(dossier):
    print(dossier.name)
    code, sortie = lancer(ICI / "remise-a-zero.sh", montrer=False)
    prep = dossier / "_prep.sh"
    if prep.exists():
        code, sortie = lancer(prep, montrer=False)
        if code != 0:
            sys.exit(f"préparation de {dossier.name} en échec :\n{sortie}")
    cible = ICI / "sorties" / dossier.name
    cible.mkdir(parents=True, exist_ok=True)
    etapes = sorted(p for p in dossier.glob("[0-9]*.sh")) + sorted(dossier.glob("x*.sh"))
    for script in etapes:
        code, sortie = lancer(script)
        (cible / (script.stem + ".txt")).write_text(sortie + "\n", encoding="utf-8")
        if code != 0 and not script.stem.endswith("-erreur"):
            sys.exit(f"{script} : code {code}\n{sortie[-3000:]}")


demandes = sys.argv[1:]
for d in sorted((ICI / "chapitres").iterdir()):
    if d.is_dir() and (not demandes or d.name in demandes):
        chapitre(d)
lancer(ICI / "remise-a-zero.sh", montrer=False)
print("terminé")
