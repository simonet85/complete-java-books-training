python - <<'PY'
import glob
import xml.etree.ElementTree as ET

total = 0
for fichier in sorted(glob.glob("target/surefire-reports/TEST-*.xml")):
    racine = ET.parse(fichier).getroot()
    nombre = int(racine.get("tests"))
    total += nombre
    nom = racine.get("name").split(".")[-1]
    print(f"{nom:<22} {nombre:>2} tests, {racine.get('failures')} échec(s), "
          f"{racine.get('errors')} erreur(s)")
print(f"{'total':<22} {total:>2} tests")
PY
