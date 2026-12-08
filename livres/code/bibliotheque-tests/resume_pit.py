"""Résume le dernier rapport PIT (target/pit-reports/mutations.xml)."""
import pathlib
import sys
import xml.etree.ElementTree as ET

RAPPORT = pathlib.Path("target/pit-reports/mutations.xml")
if not RAPPORT.exists():
    sys.exit("aucun rapport PIT : lancer pitest:mutationCoverage d'abord")

racine = ET.parse(RAPPORT).getroot()
mutations = racine.findall("mutation")
tuees = [m for m in mutations if m.get("status") == "KILLED"]
survivantes = [m for m in mutations if m.get("status") == "SURVIVED"]
non_couvertes = [m for m in mutations if m.get("status") == "NO_COVERAGE"]
autres = [m for m in mutations if m.get("status") not in
          ("KILLED", "SURVIVED", "NO_COVERAGE")]

score = 100.0 * len(tuees) / len(mutations) if mutations else 0.0
force = 100.0 * len(tuees) / (len(tuees) + len(survivantes)) if tuees or survivantes else 0.0
classe = racine.findtext("mutation/mutatedClass", "").rsplit("/", 1)[-1]

print(f"Classe {classe} : {len(mutations)} mutations, {len(tuees)} tuées, "
      f"{len(survivantes)} survivantes, {len(non_couvertes)} non couvertes")
print(f"Score de mutation : {score:.0f} %   force des tests : {force:.0f} %")

for titre, groupe in (("Survivantes", survivantes), ("Non couvertes", non_couvertes)):
    if groupe:
        print(f"\n{titre} :")
        for m in groupe[:8]:
            methode = m.findtext("mutatedMethod")
            ligne = m.findtext("lineNumber")
            description = m.findtext("description")
            mutateur = m.findtext("mutator", "").rsplit(".", 1)[-1]
            print(f"  ligne {ligne:<3} {methode:<20} {description} ({mutateur})")
if autres:
    print(f"\nAutres statuts : {len(autres)}")
