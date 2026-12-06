"""Exécute les sessions Claude Code du hors-série et enregistre leurs sorties réelles.

Usage (depuis bibliotheque-claude-code/) :   python executer.py            # tous les chapitres
                                              python executer.py ch03 ch04  # certains chapitres
Prérequis : Git Bash, Java 17, Maven, Claude Code connecté (claude, puis /login).
Attention : chaque session consomme votre abonnement ou votre crédit d'API, et les réponses
de Claude changent d'une exécution à l'autre.

Chaque chapitre repart du projet de départ : projet/ est copié dans C:/atelier-claude/bibliotheque
(un dossier sans nom d'utilisateur dans son chemin), qui devient un dépôt Git ; ressources/ est
copié à côté, dans C:/atelier-claude/ressources. Les scripts d'un chapitre s'enchaînent.
  NN-nom.sh   une étape montrée dans le livre ; sortie dans sorties/chNN/NN-nom.txt
Les lignes terminées par « # @cache » sont exécutées mais pas imprimées. Un script dont le nom
finit par « -erreur » a le droit d'échouer.
"""
import os
import pathlib
import re
import shutil
import subprocess
import sys
import time

ICI = pathlib.Path(__file__).resolve().parent
BASH = r"C:\Program Files\Git\bin\bash.exe"
ATELIER = pathlib.Path("C:/atelier-claude")
TRAVAIL = ATELIER / "bibliotheque"
ANSI = re.compile(r"\x1b\[[0-9;?]*[A-Za-z]")

# un environnement propre : rien de la session Claude Code qui lancerait ce banc
ENV = {k: v for k, v in os.environ.items() if not k.upper().startswith(("CLAUDE", "ANTHROPIC"))}
ENV.update(NO_COLOR="1", PYTHONUTF8="1", PYTHONIOENCODING="utf-8", OUTILS=ICI.as_posix(), BRUT=(ICI / "brut").as_posix(),
           GIT_AUTHOR_NAME="Awa", GIT_AUTHOR_EMAIL="awa@bibliotheque.exemple",
           GIT_COMMITTER_NAME="Awa", GIT_COMMITTER_EMAIL="awa@bibliotheque.exemple")


def git(*args):
    subprocess.run(["git", *args], cwd=TRAVAIL, env=ENV, check=True, stdout=subprocess.DEVNULL,
                   stderr=subprocess.DEVNULL)


def remise_a_zero():
    if ATELIER.exists():
        shutil.rmtree(ATELIER, onerror=lambda f, p, e: (os.chmod(p, 0o700), f(p)))
    shutil.copytree(ICI / "projet", TRAVAIL, ignore=shutil.ignore_patterns("target"))
    shutil.copytree(ICI / "ressources", ATELIER / "ressources")
    (TRAVAIL / ".gitignore").write_text("target/\n", encoding="utf-8")
    git("init", "-q", "-b", "main")
    git("config", "core.autocrlf", "false")
    git("add", ".")
    git("commit", "-q", "-m", "État de départ")


def lancer(script):
    corps = "set -e -o pipefail\nsource \"$OUTILS/outils.sh\"\n" + script.read_text(encoding="utf-8")
    debut = time.time()
    r = subprocess.run([BASH, "-c", corps], cwd=TRAVAIL, env=ENV, stdin=subprocess.DEVNULL,
                       stdout=subprocess.PIPE, stderr=subprocess.STDOUT, timeout=1500)
    sortie = ANSI.sub("", r.stdout.decode("utf-8", "replace")).replace("\r\n", "\n")
    print(f"  {script.name:<34} code {r.returncode}  {time.time() - debut:5.0f} s", flush=True)
    return r.returncode, sortie.strip("\n")


(ICI / "brut").mkdir(exist_ok=True)
for dossier in sorted((ICI / "chapitres").iterdir()):
    if not dossier.is_dir() or (len(sys.argv) > 1 and dossier.name not in sys.argv[1:]):
        continue
    print(dossier.name, flush=True)
    remise_a_zero()
    cible = ICI / "sorties" / dossier.name
    cible.mkdir(parents=True, exist_ok=True)
    for script in sorted(dossier.glob("[0-9]*.sh")):
        code, sortie = lancer(script)
        (cible / (script.stem + ".txt")).write_text(sortie + "\n", encoding="utf-8")
        if code != 0 and not script.stem.endswith("-erreur"):
            sys.exit(f"{script} : code {code}\n{sortie[-3000:]}")
print("terminé")
