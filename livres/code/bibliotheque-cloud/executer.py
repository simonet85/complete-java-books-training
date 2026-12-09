"""Campagne du tome « Cloud avec LocalStack ».

Remet le banc a zero (conteneur et volumes), construit le jar et le zip de la
fonction, execute les 29 scripts de chapitre dans l'ordre et conserve chaque
sortie reelle dans sorties/chNN/. Le chapitre 1 cree toutes les ressources ;
les chapitres suivants s'ajoutent a cet etat, comme dans le livre.
"""
import json
import os
import pathlib
import shutil
import subprocess
import sys
import time
import urllib.request

RACINE = pathlib.Path(__file__).resolve().parent
SORTIES = RACINE / "sorties"
BASH = pathlib.Path(r"C:\Program Files\Git\bin\bash.exe")
if not BASH.exists():
    BASH = pathlib.Path(shutil.which("bash"))

CHAPITRES = [
    "ch01/01-versions.sh",
    "ch01/02-preparer.sh",
    "ch01/03-premier-objet.sh",
    "ch02/01-metadonnees.sh",
    "ch02/02-versions.sh",
    "ch02/03-presigner.sh",
    "ch03/01-cles.sh",
    "ch03/02-index.sh",
    "ch03/03-chargement.sh",
    "ch04/01-doublon.sh",
    "ch04/02-version.sh",
    "ch04/03-transaction.sh",
    "ch05/01-envoi.sh",
    "ch05/02-visibilite.sh",
    "ch05/03-fifo.sh",
    "ch06/01-redrive.sh",
    "ch06/02-pannes.sh",
    "ch06/03-rejeu.sh",
    "ch07/01-deploiement.sh",
    "ch07/02-invocation.sh",
    "ch07/03-trigger.sh",
    "ch08/01-role.sh",
    "ch08/02-utilisateur.sh",
    "ch08/03-audit.sh",
    "ch09/01-notification.sh",
    "ch09/02-chaine.sh",
    "ch09/03-idempotence.sh",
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
    print("construction du jar et des tests")
    lancer(["cmd", "/c", "mvn", "-q", "package"])


def demarrer_banc():
    print("arret et suppression des volumes du banc")
    lancer(["docker", "compose", "down", "-v", "--remove-orphans"], verifier=False)
    print("demarrage de LocalStack")
    lancer(["docker", "compose", "up", "-d", "--wait"])
    attendre_services()


def attendre_services():
    attendus = ("s3", "sqs", "dynamodb", "lambda", "iam", "sts", "logs")
    debut = time.time()
    while time.time() - debut < 180:
        try:
            with urllib.request.urlopen("http://127.0.0.1:4566/_localstack/health", timeout=5) as r:
                services = json.load(r)["services"]
            etats = [services.get(nom, "absent") for nom in attendus]
            if all(etat in ("running", "available") for etat in etats):
                print("services prets : " + " ".join(attendus))
                return
        except Exception:
            pass
        time.sleep(2)
    raise SystemExit("LocalStack n'a pas expose tous ses services en 180 s")


def lancer_campagne():
    environnement = os.environ.copy()
    environnement.update({
        "PYTHONIOENCODING": "utf-8",
        "PYTHONUTF8": "1",
        "LANG": "C.UTF-8",
        "LC_ALL": "C.UTF-8",
        "MSYS_NO_PATHCONV": "1",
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
                                      stdout=sortie, stderr=subprocess.STDOUT, timeout=900)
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
    demarrer_banc()
    construire()
    total = lancer_campagne()
    print(f"campagne terminee : {len(CHAPITRES)} scripts, {total} lignes de sortie")
    print("arret du banc (le volume LocalStack est conserve)")
    lancer(["docker", "compose", "stop"], verifier=False)


if __name__ == "__main__":
    main()
