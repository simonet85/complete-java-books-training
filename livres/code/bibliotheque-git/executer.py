"""Exécute les commandes du tome Git et IntelliJ et enregistre leurs sorties réelles.

Usage (depuis bibliotheque-git/) :  python executer.py

Les chapitres se suivent : le dépôt construit au chapitre 1 est repris aux chapitres suivants.
L'atelier (dossier atelier/, ignoré par Git) est vidé au début, puis sert de dossier personnel
(HOME) : « git config --global » écrit dans atelier/.gitconfig, jamais dans la vraie
configuration de l'utilisateur. Dans les sorties, le chemin de l'atelier est abrégé en « ~ ».

Chaque chapitre est un dossier chapitres/chNN/ :
  NN-nom.sh   une étape montrée dans le livre ; sortie dans sorties/chNN/NN-nom.txt
  xNN-nom.sh  un corrigé d'exercice, exécuté après les étapes du chapitre
Les lignes terminées par « # @cache » sont exécutées mais pas imprimées (préparatifs).
Un script dont le nom finit par « -erreur » a le droit d'échouer (c'est ce qu'il montre).

Les dates des commits sont fixes (une minute de plus par étape) : les identifiants des
commits sont donc les mêmes à chaque exécution.
"""
import datetime
import os
import pathlib
import re
import shutil
import subprocess
import sys

ICI = pathlib.Path(__file__).resolve().parent
ATELIER = ICI / "atelier"
BASH = r"C:\Program Files\Git\bin\bash.exe"
ANSI = re.compile(r"\x1b\[[0-9;?]*[A-Za-z]")
DEBUT = datetime.datetime(2026, 12, 10, 9, 0)


def variantes(chemin):
    """Les écritures possibles du chemin de l'atelier dans une sortie."""
    p = str(chemin)
    unix = "/" + p[0].lower() + p[2:].replace("\\", "/")
    return [p, p.replace("\\", "/"), unix]


def lancer(script, numero):
    texte = "source \"$OUTILS\"\nset -e -o pipefail\n" + script.read_text(encoding="utf-8")
    date = (DEBUT + datetime.timedelta(minutes=numero)).strftime("%Y-%m-%d %H:%M:%S +0100")
    env = dict(os.environ,
               HOME=str(ATELIER), OUTILS=str(ICI / "outils.sh"), FICHIERS=str(ICI / "fichiers"),
               GIT_AUTHOR_DATE=date, GIT_COMMITTER_DATE=date,
               GIT_PAGER="cat", PAGER="cat", LANG="en_US.UTF-8",
               GIT_CONFIG_COUNT="1", GIT_CONFIG_KEY_0="color.ui", GIT_CONFIG_VALUE_0="never")
    env.pop("GIT_DIR", None)
    r = subprocess.run([BASH, "-c", texte], cwd=ATELIER, env=env, stdout=subprocess.PIPE,
                       stderr=subprocess.STDOUT, timeout=600)
    sortie = ANSI.sub("", r.stdout.decode("utf-8", "replace")).replace("\r\n", "\n")
    sortie = "\n".join(l.rsplit("\r", 1)[-1] for l in sortie.split("\n"))  # barres de progression
    for v in variantes(ATELIER):
        sortie = sortie.replace(v, "~")
    print(f"  {script.name:<34} code {r.returncode}")
    return r.returncode, sortie.strip("\n")


if ATELIER.exists():
    shutil.rmtree(ATELIER, onerror=lambda f, p, e: (os.chmod(p, 0o700), f(p)))
ATELIER.mkdir()
numero = 0
for dossier in sorted((ICI / "chapitres").iterdir()):
    if not dossier.is_dir():
        continue
    print(dossier.name)
    cible = ICI / "sorties" / dossier.name
    cible.mkdir(parents=True, exist_ok=True)
    for script in sorted(dossier.glob("[0-9]*.sh")) + sorted(dossier.glob("x*.sh")):
        numero += 1
        code, sortie = lancer(script, numero)
        (cible / (script.stem + ".txt")).write_text(sortie + "\n", encoding="utf-8")
        if code != 0 and not script.stem.endswith("-erreur"):
            sys.exit(f"{script} : code {code}\n{sortie[-3000:]}")
print("terminé")
