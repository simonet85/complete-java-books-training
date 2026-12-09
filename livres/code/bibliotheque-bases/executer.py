"""Campagne du tome « Bases de donnees avancees ».

Demarre les quatre moteurs sur des volumes neufs, construit le jar, execute
les scripts de chapitre dans l'ordre et conserve chaque sortie reelle dans
sorties/chNN/. Le chargement des donnees appartient au chapitre 1.
"""
import os
import pathlib
import shutil
import subprocess
import sys
import time

RACINE = pathlib.Path(__file__).resolve().parent
SORTIES = RACINE / "sorties"
BASH = pathlib.Path(r"C:\Program Files\Git\bin\bash.exe")
if not BASH.exists():
    BASH = pathlib.Path(shutil.which("bash"))
JAR = RACINE / "target" / "bibliotheque-bases-1.0.jar"

CHAPITRES = [
    "ch01/01-versions.sh",
    "ch01/02-chargement.sh",
    "ch01/03-premier-plan.sh",
    "ch02/01-seq-scan.sh",
    "ch02/02-index-scan.sh",
    "ch02/03-buffers.sh",
    "ch03/01-composite.sh",
    "ch03/02-partiel-couvrant.sh",
    "ch03/03-expression.sh",
    "ch04/01-pg-stats.sh",
    "ch04/02-analyze.sh",
    "ch04/03-couts.sh",
    "ch05/01-offset.sh",
    "ch05/02-nplusun.sh",
    "ch05/03-agregation.sh",
    "ch06/01-pruning.sh",
    "ch06/02-index.sh",
    "ch06/03-maintenance.sh",
    "ch07/01-cache.sh",
    "ch07/02-structures.sh",
    "ch07/03-invalidation.sh",
    "ch08/01-mapping.sh",
    "ch08/02-recherche.sh",
    "ch08/03-pagination.sh",
    "ch09/01-derive.sh",
    "ch09/02-reparer.sh",
    "ch09/03-resynchroniser.sh",
    "ch10/01-bilan.sh",
    "ch10/02-porte.sh",
]


def lancer(commande, verifier=True, **options):
    resultat = subprocess.run(commande, cwd=RACINE, text=True, encoding="utf-8",
                              errors="replace", capture_output=True, **options)
    if verifier and resultat.returncode != 0:
        print(resultat.stdout)
        print(resultat.stderr, file=sys.stderr)
        raise SystemExit(f"echec : {' '.join(map(str, commande))}")
    return resultat


def construire():
    print("construction du jar et tests")
    lancer(["cmd", "/c", "mvn", "-q", "package"])


def demarrer_moteurs():
    print("arret et suppression des volumes de l'atelier")
    lancer(["docker", "compose", "down", "-v", "--remove-orphans"], verifier=False)
    print("demarrage des quatre moteurs (attente des healthchecks)")
    lancer(["docker", "compose", "up", "-d", "--wait"])


def lancer_campagne():
    environnement = os.environ.copy()
    environnement.update({
        "PYTHONIOENCODING": "utf-8",
        "PYTHONUTF8": "1",
        "LANG": "C.UTF-8",
        "LC_ALL": "C.UTF-8",
    })
    total = 0
    for chapitre in CHAPITRES:
        cible = SORTIES / chapitre.replace(".sh", ".txt")
        cible.parent.mkdir(parents=True, exist_ok=True)
        commande = ("set -e -o pipefail; . ./outils.sh; "
                    f". ./chapitres/{chapitre}")
        debut = time.time()
        with cible.open("w", encoding="utf-8", newline="\n") as sortie:
            resultat = subprocess.run([str(BASH), "--noprofile", "--norc", "-c", commande],
                                      cwd=RACINE, env=environnement,
                                      stdout=sortie, stderr=subprocess.STDOUT)
        duree = time.time() - debut
        if resultat.returncode != 0:
            print(f"ECHEC {chapitre} ({duree:.1f} s), fin de la sortie :")
            print("\n".join(cible.read_text(encoding="utf-8").splitlines()[-30:]))
            raise SystemExit(1)
        lignes = len(cible.read_text(encoding="utf-8", errors="replace").splitlines())
        total += lignes
        print(f"ok  {chapitre:28} {duree:6.1f} s  {lignes:4d} lignes")
    return total


def main():
    if SORTIES.exists():
        shutil.rmtree(SORTIES)
    SORTIES.mkdir(parents=True)
    demarrer_moteurs()
    construire()
    total = lancer_campagne()
    print(f"campagne terminee : {len(CHAPITRES)} scripts, {total} lignes de sortie")
    print("arret des moteurs (les volumes sont conserves)")
    lancer(["docker", "compose", "stop"], verifier=False)


if __name__ == "__main__":
    main()
