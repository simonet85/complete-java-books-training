"""Exécute la campagne du tome Performance JVM et écrit les sorties réelles.

Usage (depuis code/bibliotheque-performance/) : python executer.py
Prérequis : Java 17, Maven, Docker Desktop, Python 3, Git Bash.
"""
import os
import pathlib
import re
import shutil
import subprocess
import sys
import time
import urllib.error
import urllib.request

ICI = pathlib.Path(__file__).resolve().parent
BASH = r"C:\Program Files\Git\bin\bash.exe"
ANSI = re.compile(r"\x1b\[[0-9;?]*[A-Za-z]")
BASE = "http://127.0.0.1:8098"


def bash(script, timeout=900):
    texte = "source ./outils.sh\nset -e -o pipefail\n" + script.read_text(encoding="utf-8")
    env = dict(os.environ, NO_COLOR="1", PYTHONIOENCODING="utf-8", BASE_URL=BASE)
    r = subprocess.run([BASH, "-c", texte], cwd=ICI, env=env, stdout=subprocess.PIPE,
                       stderr=subprocess.STDOUT, timeout=timeout)
    sortie = ANSI.sub("", r.stdout.decode("utf-8", "replace")).replace("\r\n", "\n")
    return r.returncode, sortie.strip("\n")


def attendre_serveur(proc, limite=60):
    debut = time.time()
    while time.time() - debut < limite:
        if proc.poll() is not None:
            raise SystemExit("le serveur s'est arrêté ; voir target/serveur.log")
        try:
            with urllib.request.urlopen(BASE + "/sante", timeout=2) as reponse:
                if reponse.status == 200:
                    return
        except (urllib.error.URLError, TimeoutError):
            pass
        time.sleep(1)
    raise SystemExit("le serveur ne répond pas après 60 s")


def arreter(proc):
    if proc is None or proc.poll() is not None:
        return
    if os.name == "nt":
        subprocess.run(["taskkill", "/F", "/T", "/PID", str(proc.pid)],
                       stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
    else:
        proc.terminate()
    try:
        proc.wait(timeout=20)
    except subprocess.TimeoutExpired:
        proc.kill()


def main():
    shutil.rmtree(ICI / "sorties", ignore_errors=True)
    for nom in ("jfr", "profils", "gc", "gatling"):
        shutil.rmtree(ICI / "target" / nom, ignore_errors=True)
    print("outils de profilage", flush=True)
    subprocess.run([BASH, "outils/preparer-async-profiler.sh"], cwd=ICI, check=True,
                   env=dict(os.environ, MSYS_NO_PATHCONV="1"))
    print("construction", flush=True)
    subprocess.run([BASH, "-c", "mvn -q -DskipTests package"], cwd=ICI, check=True)
    if not (ICI / "target" / "benchmarks.jar").exists():
        raise SystemExit("target/benchmarks.jar introuvable")

    journal = (ICI / "target" / "serveur.log").open("w", encoding="utf-8")
    proc = subprocess.Popen(
        ["java", "-cp", "target/classes", "fr.exemple.bibliotheque.charge.ServeurBibliotheque",
         "8098", "20000"],
        cwd=ICI, stdout=journal, stderr=subprocess.STDOUT,
        env=dict(os.environ, NO_COLOR="1", PYTHONIOENCODING="utf-8"))
    try:
        attendre_serveur(proc)
        print("serveur prêt sur", BASE, flush=True)
        for dossier in sorted((ICI / "chapitres").iterdir()):
            if not dossier.is_dir():
                continue
            print(dossier.name, flush=True)
            cible = ICI / "sorties" / dossier.name
            cible.mkdir(parents=True, exist_ok=True)
            for script in sorted(dossier.glob("[0-9]*.sh")):
                debut = time.time()
                code, sortie = bash(script)
                (cible / (script.stem + ".txt")).write_text(sortie + "\n", encoding="utf-8")
                print(f"  {script.name:<32} code {code}  {time.time() - debut:5.0f} s", flush=True)
                if code != 0:
                    sys.exit(f"{script} : code {code}\n{sortie[-3000:]}")
    finally:
        arreter(proc)
        journal.close()
    print("terminé")


if __name__ == "__main__":
    main()
