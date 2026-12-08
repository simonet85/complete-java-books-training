"""Résume les rapports Surefire du dernier passage de tests.

Usage : python rapport.py [--resume]
        python rapport.py --resume     # totaux par classe, sans le détail
"""
import glob
import pathlib
import re
import sys
import xml.etree.ElementTree as ET

ANSI = re.compile(r"\x1b\[[0-9;?]*[A-Za-z]")
RACINE = pathlib.Path("target/surefire-reports")


def propre(texte):
    texte = (texte or "").replace("\r", "")
    for motif in ("&amp;#27;", "&amp#27;", "&#27;"):
        texte = texte.replace(motif, "\x1b")
    return ANSI.sub("", texte).strip()


def statut(test):
    if test.find("skipped") is not None:
        return "IGNORÉ"
    if test.find("failure") is not None:
        return "ÉCHEC"
    if test.find("error") is not None:
        return "ERREUR"
    return "OK"


def message(test):
    for balise in ("failure", "error"):
        noeud = test.find(balise)
        if noeud is not None:
            texte = propre(noeud.get("message"))
            if not texte and noeud.text:
                texte = propre(noeud.text)
            gardees, total = [], 0
            for ligne in texte.splitlines()[:14]:
                if gardees and total + len(ligne) > 1800:
                    break
                gardees.append(ligne)
                total += len(ligne) + 1
            return "\n".join(gardees)
    return ""


def journal(racine):
    lignes = []
    for sortie in racine.iter("system-out"):
        for ligne in propre(sortie.text).splitlines():
            if ligne.startswith("[journal]") or ligne.startswith("[pact]"):
                lignes.append(ligne)
    return lignes


rapports = sorted(glob.glob(str(RACINE / "TEST-*.xml")))
if not rapports:
    sys.exit("aucun rapport dans target/surefire-reports")

resume = "--resume" in sys.argv
tests = []
par_classe = {}
for chemin in rapports:
    racine = ET.parse(chemin).getroot()
    classe = racine.get("name", "")
    simple = classe.rsplit(".", 1)[-1]
    par_classe.setdefault(simple, [0, 0, 0])
    for test in racine.iter("testcase"):
        etat = statut(test)
        nom = test.get("name", "")
        tests.append((simple, nom, etat, message(test)))
        par_classe[simple][0] += 1
        if etat in ("ÉCHEC", "ERREUR"):
            par_classe[simple][1] += 1
        if etat == "IGNORÉ":
            par_classe[simple][2] += 1

reussis = sum(1 for t in tests if t[2] == "OK")
echecs = sum(1 for t in tests if t[2] in ("ÉCHEC", "ERREUR"))
ignores = sum(1 for t in tests if t[2] == "IGNORÉ")

if resume:
    print(f"{len(tests)} tests : {reussis} réussis, {echecs} en échec, {ignores} ignorés")
    for classe, (total, mauvais, sautes) in sorted(par_classe.items()):
        detail = f"{total:>3}"
        if mauvais:
            detail += f"  ({mauvais} en échec)"
        if sautes:
            detail += f"  ({sautes} ignoré{'s' if sautes > 1 else ''})"
        print(f"  {classe:<28} {detail}")
else:
    for classe, nom, etat, _ in tests:
        print(f"{etat:<7} {classe}.{nom}")
    print(f"\n{len(tests)} tests : {reussis} réussis, {echecs} en échec, {ignores} ignorés")

for classe, nom, etat, detail in tests:
    if detail and etat in ("ÉCHEC", "ERREUR"):
        print(f"\n--- {classe}.{nom}")
        print(detail)

lignes = journal(ET.parse(rapports[0]).getroot()) if len(rapports) == 1 else []
if lignes:
    print("\nJournal des extensions :")
    for ligne in lignes:
        print("  " + ligne)
