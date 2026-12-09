"""Campagne du tome « Conception d'API ».

Construit l'application, démarre le serveur HTTP et gRPC, exécute les scripts
de chapitre dans l'ordre et conserve chaque sortie réelle dans sorties/chNN/.
"""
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
JAR = RACINE / "target" / "bibliotheque-api-1.0.jar"
DIFF = RACINE / "target" / "outils" / "openapi-diff.jar"
URL_DIFF = ("https://repo1.maven.org/maven2/org/openapitools/openapi-diff/"
            "2.1.7/openapi-diff-2.1.7-all.jar")
BASE = "http://127.0.0.1:8092"
GRPC = "127.0.0.1:9092"

CHAPITRES = [
    "ch01/01-versions.sh",
    "ch01/02-tests.sh",
    "ch01/03-etat.sh",
    "ch02/01-groupes.sh",
    "ch02/02-operation.sh",
    "ch02/03-swagger.sh",
    "ch03/01-collection.sh",
    "ch03/02-suivre.sh",
    "ch04/01-trois-voies.sh",
    "ch04/02-deprecation.sh",
    "ch05/01-problemes.sh",
    "ch05/02-validation.sh",
    "ch06/01-requete.sh",
    "ch06/02-mutation.sh",
    "ch06/03-erreur.sh",
    "ch06/04-introspection.sh",
    "ch07/01-client.sh",
    "ch07/02-contrat.sh",
    "ch08/01-diff-versions.sh",
    "ch08/02-evolution.sh",
    "ch08/03-cassure.sh",
    "ch09/01-tests-contrat.sh",
    "ch09/02-derive.sh",
    "ch09/03-porte.sh",
    "ch10/01-bilan.sh",
    "ch10/02-sorties.sh",
]


def executer(commande, **options):
    resultat = subprocess.run(commande, cwd=RACINE, text=True, encoding="utf-8",
                              errors="replace", capture_output=True, **options)
    if resultat.returncode != 0:
        print(resultat.stdout)
        print(resultat.stderr, file=sys.stderr)
        raise SystemExit(f"échec : {' '.join(commande)}")
    return resultat


def telecharger_diff():
    if DIFF.exists():
        return
    DIFF.parent.mkdir(parents=True, exist_ok=True)
    print(f"téléchargement de {URL_DIFF}")
    with urllib.request.urlopen(URL_DIFF) as reponse, DIFF.open("wb") as cible:
        shutil.copyfileobj(reponse, cible)


def construire():
    print("construction du jar")
    executer(["cmd", "/c", "mvn", "-q", "-DskipTests", "package"])
    executer(["cmd", "/c", "mvn", "-q", "dependency:build-classpath",
              "-Dmdep.outputFile=target/cp.txt"])


def attendre_serveur(processus, secondes=90):
    fin = time.time() + secondes
    while time.time() < fin:
        if processus.poll() is not None:
            journal = (RACINE / "target" / "serveur.log").read_text(encoding="utf-8", errors="replace")
            raise SystemExit("le serveur s'est arrêté :\n" + journal[-4000:])
        try:
            with urllib.request.urlopen(BASE + "/api/v1/livres?taille=1", timeout=2) as reponse:
                if reponse.status == 200:
                    return
        except Exception:
            time.sleep(0.5)
    raise SystemExit("le serveur n'a pas répondu dans le délai imparti")


def lancer_campagne():
    environnement = os.environ.copy()
    environnement.update({
        "BASE_URL": BASE,
        "GRPC_URL": GRPC,
        "PYTHONIOENCODING": "utf-8",
        "PYTHONUTF8": "1",
        "LANG": "C.UTF-8",
        "LC_ALL": "C.UTF-8",
    })
    total = 0
    for chapitre in CHAPITRES:
        script = RACINE / "chapitres" / chapitre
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
            print(f"ÉCHEC {chapitre} ({duree:.1f} s), fin de la sortie :")
            print("\n".join(cible.read_text(encoding="utf-8").splitlines()[-30:]))
            raise SystemExit(1)
        lignes = len(cible.read_text(encoding="utf-8", errors="replace").splitlines())
        total += lignes
        print(f"ok  {chapitre:28} {duree:5.1f} s  {lignes:3d} lignes")
    return total


def main():
    if SORTIES.exists():
        shutil.rmtree(SORTIES)
    SORTIES.mkdir(parents=True)
    telecharger_diff()
    construire()
    journal = (RACINE / "target" / "serveur.log").open("w", encoding="utf-8")
    processus = subprocess.Popen(
        ["java", "-Dfile.encoding=UTF-8", "-jar", str(JAR)],
        cwd=RACINE, stdout=journal, stderr=subprocess.STDOUT)
    try:
        attendre_serveur(processus)
        print(f"serveur prêt sur {BASE} et {GRPC}")
        total = lancer_campagne()
        print(f"campagne terminée : {len(CHAPITRES)} scripts, {total} lignes de sortie")
    finally:
        subprocess.run(["taskkill", "/F", "/T", "/PID", str(processus.pid)],
                       capture_output=True)
        processus.wait(timeout=10)
        journal.close()


if __name__ == "__main__":
    main()
