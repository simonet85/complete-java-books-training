"""Rejoue les scripts du tome Kubernetes avancé et enregistre leurs sorties réelles.

Usage (depuis bibliotheque-k8s/) :  python executer.py
                                    python executer.py ch03 ch04

Le script recrée un cluster kind neuf, laisse ch01 le créer et le peupler,
puis exécute les chapitres dans l'ordre. Les préparent `_prep.sh` sont silencieux.
Les sorties vont dans sorties/chNN/NN-nom.txt.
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
ANSI = re.compile(r"\x1b\[[0-9;?]*[A-Za-z]")


def trouver(nom, motif):
    chemin = shutil.which(nom)
    if chemin:
        return chemin
    base = pathlib.Path(os.environ.get("LOCALAPPDATA", "")) / "Microsoft" / "WinGet" / "Packages"
    for candidat in base.glob(motif):
        if candidat.exists():
            return str(candidat)
    raise SystemExit(f"{nom} introuvable ; installation winget nécessaire")


KIND = trouver("kind", "Kubernetes.kind_*/kind.exe")


def lancer(script, montrer=True, timeout=1800):
    texte = "source ./outils.sh\nset -e -o pipefail\n" + script.read_text(encoding="utf-8")
    env = dict(os.environ, MSYS_NO_PATHCONV="1", NO_COLOR="1", DOCKER_CLI_HINTS="false")
    debut = time.time()
    r = subprocess.run([BASH, "-c", texte], cwd=ICI, env=env, stdout=subprocess.PIPE,
                       stderr=subprocess.STDOUT, timeout=timeout)
    sortie = r.stdout.decode("utf-8", "replace")
    sortie = ANSI.sub("", sortie).replace("\r\n", "\n")
    sortie = "\n".join(l.rsplit("\r", 1)[-1] for l in sortie.split("\n"))
    if montrer:
        print(f"  {script.name:<36} code {r.returncode}  {time.time() - debut:5.0f} s")
    return r.returncode, sortie.strip("\n")


def supprimer_cluster():
    r = subprocess.run([KIND, "get", "clusters"], stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    if "biblio" in r.stdout.decode("utf-8", "replace").split():
        print("suppression du cluster kind biblio")
        subprocess.run([KIND, "delete", "cluster", "--name", "biblio"], check=True)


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
    etapes = sorted(p for p in dossier.glob("[0-9]*.sh"))
    for script in etapes:
        code, sortie = lancer(script)
        (cible / (script.stem + ".txt")).write_text(sortie + "\n", encoding="utf-8")
        if code != 0:
            sys.exit(f"{script} : code {code}\n{sortie[-4000:]}")


demandes = sys.argv[1:]
if not demandes:
    supprimer_cluster()
for d in sorted((ICI / "chapitres").iterdir()):
    if d.is_dir() and (not demandes or d.name in demandes):
        chapitre(d)
print("terminé ; le cluster kind biblio reste en place")
