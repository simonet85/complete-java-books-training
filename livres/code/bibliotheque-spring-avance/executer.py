"""Exécute les commandes du tome Spring avancé et enregistre leurs sorties réelles.

Usage (depuis code/bibliotheque-spring-avance/) :  python executer.py
Prérequis : Java 17, Docker, Python 3.

Docker Compose démarre Redis 7. L'application est construite puis lancée en jar sur le
port 8097. Chaque chapitre est un dossier chapitres/chNN/ ; le script NN-nom.sh est montré
dans le livre et sa sortie réelle va dans sorties/chNN/NN-nom.txt.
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
BASE = "http://localhost:8097"
JAR = ICI / "target" / "bibliotheque-spring-avance-0.0.1-SNAPSHOT.jar"


def bash(script, timeout=900):
    texte = "source ./outils.sh\nset -e -o pipefail\n" + script.read_text(encoding="utf-8")
    env = dict(os.environ, NO_COLOR="1", PYTHONIOENCODING="utf-8", BASE_URL=BASE)
    r = subprocess.run([BASH, "-c", texte], cwd=ICI, env=env, stdout=subprocess.PIPE,
                       stderr=subprocess.STDOUT, timeout=timeout)
    sortie = ANSI.sub("", r.stdout.decode("utf-8", "replace")).replace("\r\n", "\n")
    return r.returncode, sortie.strip("\n")


def docker(*args, **kwargs):
    return subprocess.run(["docker", "compose", *args], cwd=ICI, check=True, **kwargs)


def attendre_application(proc, limite=180):
    debut = time.time()
    while time.time() - debut < limite:
        if proc.poll() is not None:
            raise SystemExit("l'application s'est arrêtée ; voir application.log")
        try:
            with urllib.request.urlopen(BASE + "/etat", timeout=2) as reponse:
                if reponse.status == 200:
                    return
        except (urllib.error.URLError, TimeoutError):
            pass
        time.sleep(1)
    raise SystemExit("l'application ne répond pas après 180 s")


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
    docker("up", "-d")
    subprocess.run([BASH, "remise-a-zero.sh"], cwd=ICI, check=False)
    shutil.rmtree(ICI / "sorties", ignore_errors=True)
    print("construction du jar", flush=True)
    subprocess.run([BASH, "./mvnw", "-q", "-DskipTests", "package"], cwd=ICI, check=True)
    if not JAR.exists():
        raise SystemExit(f"jar introuvable : {JAR}")

    journal = (ICI / "application.log").open("w", encoding="utf-8")
    proc = subprocess.Popen(["java", "-jar", str(JAR)], cwd=ICI, stdout=journal,
                            stderr=subprocess.STDOUT,
                            env=dict(os.environ, NO_COLOR="1", PYTHONIOENCODING="utf-8"))
    try:
        attendre_application(proc)
        print("application prête sur", BASE, flush=True)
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
                print(f"  {script.name:<34} code {code}  {time.time() - debut:5.0f} s", flush=True)
                if code != 0:
                    sys.exit(f"{script} : code {code}\n{sortie[-3000:]}")
    finally:
        arreter(proc)
        journal.close()
        subprocess.run([BASH, "remise-a-zero.sh"], cwd=ICI, check=False)
    print("terminé")


if __name__ == "__main__":
    main()
