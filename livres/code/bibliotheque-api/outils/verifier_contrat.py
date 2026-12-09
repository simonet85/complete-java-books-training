"""Porte de contrat : cinq vérifications, code 0 seulement si toutes passent.

Les fichiers attendus sont produits par les chapitres précédents de la campagne :
  contrats/v1.json, contrats/v2.json        contrats versionnés
  target/actuel-v1.json                     spec v1 régénérée
  target/evolue.json, target/cassant.json   évolutions dérivées
  target/surefire-reports/...               rapport des tests de contrat
"""
import json
import pathlib
import subprocess
import sys
import xml.etree.ElementTree as ET

RACINE = pathlib.Path(__file__).resolve().parent.parent
JAR = RACINE / "target" / "outils" / "openapi-diff.jar"


def lire(chemin):
    return json.loads((RACINE / chemin).read_text(encoding="utf-8"))


def diff(ancienne, nouvelle, option="--state"):
    resultat = subprocess.run(
        ["java", "-Dfile.encoding=UTF-8", "-jar", str(JAR),
         str(RACINE / ancienne), str(RACINE / nouvelle), option],
        capture_output=True, text=True, encoding="utf-8")
    lignes = [ligne.strip() for ligne in resultat.stdout.splitlines()
              if ligne.strip() and set(ligne.strip()) - set("-=")]
    return resultat.returncode, (lignes[-1] if lignes else "")


def verifier(nom, condition, detail=""):
    print(f"{'OK' if condition else 'KO'}  {nom}" + (f"  ({detail})" if detail else ""))
    return condition


resultats = []

contrat_v1 = lire("contrats/v1.json")
actuel_v1 = lire("target/actuel-v1.json")
resultats.append(verifier("contrat v1 inchangé", contrat_v1 == actuel_v1))

contrat_v2 = lire("contrats/v2.json")
schema = contrat_v2["components"]["schemas"]["EntityModelLivreV2"]["properties"]
resultats.append(verifier("contrat v2 documente genre et disponibilité",
                          "genre" in schema and "disponible" in schema))

code, etat = diff("contrats/v2.json", "target/evolue.json", "--fail-on-incompatible")
resultats.append(verifier("évolution compatible acceptée", code == 0, etat))

rapport = RACINE / "target" / "surefire-reports" / \
    "TEST-fr.exemple.bibliotheque.api.rest.ContratOpenApiTest.xml"
if rapport.exists():
    racine = ET.parse(rapport).getroot()
    tests = int(racine.get("tests", "0"))
    echecs = int(racine.get("failures", "0")) + int(racine.get("errors", "0"))
    resultats.append(verifier("tests de contrat verts", tests == 3 and echecs == 0,
                              f"{tests} tests, {echecs} échec(s)"))
else:
    resultats.append(verifier("tests de contrat verts", False, "rapport absent"))

code, etat = diff("contrats/v2.json", "target/cassant.json", "--fail-on-incompatible")
resultats.append(verifier("rupture détectée", code == 1, etat))

reussies = sum(resultats)
print(f"{reussies}/{len(resultats)} vérifications passent")
sys.exit(0 if reussies == len(resultats) else 1)
