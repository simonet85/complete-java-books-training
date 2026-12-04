"""Exécute les scripts du livre dans Oracle et enregistre leurs sorties réelles.

Usage : python executer.py [chapitre...]      (sans argument : tous les chapitres)

Pour chaque dossier chapitres/chNN : l'utilisateur biblio est recréé, le schéma et les
données sont chargés (sauf si le dossier contient un fichier VIDE), puis chaque .sql du
dossier est exécuté dans l'ordre alphabétique, dans sa propre session sqlplus.
La sortie va dans sorties/chNN/<nom>.txt. Un script dont le nom contient « erreur » DOIT
produire une erreur ORA- ; tout autre script ne doit en produire aucune.
"""
import pathlib
import re
import subprocess
import sys

ICI = pathlib.Path(__file__).resolve().parent
CONTENEUR = "biblio-oracle"
SYSTEM = "system/biblio_system@//localhost/XEPDB1"
BIBLIO = "biblio/biblio@//localhost/XEPDB1"

# Réglages de session : les mêmes pour le lecteur (reglages.sql) et pour ce programme.
REGLAGES = (ICI / "reglages.sql").read_text(encoding="utf-8")


def sqlplus(connexion, script):
    r = subprocess.run(
        ["docker", "exec", "-i", "-e", "NLS_LANG=AMERICAN_AMERICA.AL32UTF8", CONTENEUR,
         "sqlplus", "-S", "-L", connexion],
        input=(script + "\nEXIT\n").encode("utf-8"), capture_output=True)
    return r.stdout.decode("utf-8", errors="replace") + r.stderr.decode("utf-8", errors="replace")


def recreer_utilisateur():
    sortie = sqlplus(SYSTEM, (ICI / "utilisateur.sql").read_text(encoding="utf-8"))
    assert "ORA-" not in sortie.replace("ORA-01918", ""), sortie


def charger(fichier):
    sortie = sqlplus(BIBLIO, "WHENEVER SQLERROR EXIT FAILURE\n" + (ICI / fichier).read_text(encoding="utf-8"))
    assert "ORA-" not in sortie and "SP2-" not in sortie, f"{fichier}\n{sortie}"


def nettoyer(sortie):
    lignes = [l.rstrip() for l in sortie.splitlines()]
    while lignes and not lignes[0]:
        lignes.pop(0)
    while lignes and not lignes[-1]:
        lignes.pop()
    return "\n".join(lignes) + "\n"


def executer_chapitre(dossier):
    recreer_utilisateur()
    if not (dossier / "VIDE").exists():
        charger("schema.sql")
        charger("donnees.sql")
    cible = ICI / "sorties" / dossier.name
    cible.mkdir(parents=True, exist_ok=True)
    for script in sorted(dossier.glob("*.sql")):
        sortie = nettoyer(sqlplus(BIBLIO, REGLAGES + "\n" + script.read_text(encoding="utf-8")))
        erreur = bool(re.search(r"\b(ORA|PLS|SP2)-\d+", sortie))
        attendue = "erreur" in script.stem
        statut = "ok" if erreur == attendue else "ÉCHEC"
        print(f"  {statut:5} {dossier.name}/{script.name}")
        if statut != "ok":
            print(sortie)
            sys.exit(1)
        (cible / (script.stem + ".txt")).write_text(sortie, encoding="utf-8")


chapitres = sorted((ICI / "chapitres").iterdir())
choix = sys.argv[1:]
for d in chapitres:
    if d.is_dir() and (not choix or d.name in choix):
        print(d.name)
        executer_chapitre(d)
print("terminé")
