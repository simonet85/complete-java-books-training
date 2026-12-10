"""Résume les rapports JUnit de la campagne.

Usage : python outils/resume_tests.py [maven|gradle|tous]
"""
import pathlib
import sys
import xml.etree.ElementTree as ET

ICI = pathlib.Path(__file__).resolve().parent.parent


def fichiers(mode):
    motifs = []
    if mode in ("maven", "tous"):
        motifs.append("*/target/surefire-reports/TEST-*.xml")
        motifs.append("*/target/failsafe-reports/TEST-*.xml")
    if mode in ("gradle", "tous"):
        motifs.append("*/build/test-results/test/TEST-*.xml")
    trouves = []
    for motif in motifs:
        trouves.extend(ICI.glob(motif))
    return sorted(f for f in trouves
                  if not f.relative_to(ICI).parts[0].startswith("consommateur"))


def saisir(fichier):
    racine = ET.parse(fichier).getroot()
    return (int(racine.get("tests", 0)), int(racine.get("failures", 0)),
            int(racine.get("errors", 0)), int(racine.get("skipped", 0)))


def nature(fichier):
    parties = fichier.relative_to(ICI).parts
    return "integration" if "failsafe-reports" in parties or parties[0] == "integration" else "unitaire"


def principal():
    mode = sys.argv[1] if len(sys.argv) > 1 else "tous"
    if mode not in ("maven", "gradle", "tous"):
        sys.exit("mode attendu : maven, gradle ou tous")
    lignes = {}
    for fichier in fichiers(mode):
        module = fichier.relative_to(ICI).parts[0]
        cle = (module, nature(fichier))
        tests, echecs, erreurs, ignores = saisir(fichier)
        cumul = lignes.setdefault(cle, [0, 0, 0])
        cumul[0] += tests
        cumul[1] += echecs + erreurs
        cumul[2] += ignores
    if not lignes:
        sys.exit("aucun rapport JUnit trouvé")
    print(f"{'module':<14} {'nature':<12} {'tests':>5} {'echecs':>6} {'ignores':>7}")
    total = [0, 0, 0]
    for (module, genre), (tests, echecs, ignores) in sorted(lignes.items()):
        total[0] += tests
        total[1] += echecs
        total[2] += ignores
        print(f"{module:<14} {genre:<12} {tests:>5} {echecs:>6} {ignores:>7}")
    print(f"{'TOTAL':<14} {'':<12} {total[0]:>5} {total[1]:>6} {total[2]:>7}")


principal()
