# Raccourcis chargés avant chaque script de chapitre.

BASE_URL=${BASE_URL:-http://127.0.0.1:8098}

api() {
    curl -sS "$BASE_URL$1"
    echo
}

tests() {
    rm -rf target/surefire-reports
    mvn -q test
    python - <<'PY'
import glob
import xml.etree.ElementTree as ET

tests = echecs = erreurs = 0
for chemin in glob.glob("target/surefire-reports/TEST-*.xml"):
    racine = ET.parse(chemin).getroot()
    tests += int(racine.get("tests", 0))
    echecs += int(racine.get("failures", 0))
    erreurs += int(racine.get("errors", 0))
print(f"{tests} tests, {echecs} échec(s), {erreurs} erreur(s)")
PY
}
