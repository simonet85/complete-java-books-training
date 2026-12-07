"""Lance un serveur de l'atelier en arrière-plan, sans bloquer le pipeline.

Usage (depuis bibliotheque-angular/) : python lancer.py mock|web|api|jar
Le programme est détaché de la console et n'hérite pas des tubes du pipeline : sans cela,
un serveur encore vivant garderait la sortie du script ouverte et le bloquerait.
"""
import os
import subprocess
import sys
from pathlib import Path

ICI = Path(__file__).resolve().parent
ATELIER = ICI / "atelier"


def lancer(nom):
    if nom == "mock":
        commande, dossier, journal = (
            ["node", "node_modules/json-server/lib/cli/bin.js", "db.json",
             "--port", "8091", "--id", "isbn"], ICI / "web", "json-server.log")
    elif nom == "web":
        commande, dossier, journal = (
            ["node", "node_modules/@angular/cli/bin/ng.js", "serve", "--port", "4200"],
            ICI / "web", "ng-serve.log")
    elif nom == "api":
        # Spring Boot 4 fork un JVM ; sous DETACHED_PROCESS, sa sortie console ne parvient pas
        # au fichier ouvert par Python. L'application écrit donc elle-même son journal
        # (logging.file.name), et le script de chapitre le lit dans atelier/api.log.
        commande, dossier, journal = (
            ["cmd.exe", "/c", "mvnw.cmd", "-q", "spring-boot:run"], ICI / "api", None)
    elif nom == "jar":
        commande, dossier, journal = (
            ["java", "-jar", "target/bibliotheque-angular-0.0.1-SNAPSHOT.jar"],
            ICI / "api", "jar.log")
    else:
        raise SystemExit(f"serveur inconnu : {nom}")

    env = dict(os.environ)
    if nom == "api":
        env["LOGGING_FILE_NAME"] = str(ATELIER / "api.log")
    if nom == "jar":
        env.update(
            SPRING_DATASOURCE_URL="jdbc:oracle:thin:@//localhost:1523/XEPDB1",
            SPRING_DATASOURCE_USERNAME="bibliotheque",
            SPRING_DATASOURCE_PASSWORD="bibliotheque",
        )

    sortie = open(ATELIER / journal, "ab") if journal else subprocess.DEVNULL
    try:
        processus = subprocess.Popen(
            commande, cwd=dossier, env=env, stdin=subprocess.DEVNULL,
            stdout=sortie, stderr=subprocess.STDOUT, close_fds=True,
            creationflags=subprocess.DETACHED_PROCESS | subprocess.CREATE_NEW_PROCESS_GROUP,
        )
    finally:
        if journal:
            sortie.close()
    (ATELIER / f"{nom}.pid").write_text(str(processus.pid), encoding="utf-8")
    print(processus.pid)


lancer(sys.argv[1])
