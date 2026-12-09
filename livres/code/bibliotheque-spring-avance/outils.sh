# Les raccourcis de la campagne (chargés avant chaque script).

BASE_URL=${BASE_URL:-http://localhost:8097}

# api CHEMIN [options curl] : appelle l'application et affiche la réponse.
api() {
    local chemin=$1
    shift
    curl -sS "$BASE_URL$chemin" "$@"
}

# tests : exécute la suite JUnit et imprime un bilan stable lu dans les rapports.
tests() {
    rm -rf target/surefire-reports
    ./mvnw -q test
    python - <<'PY'
import glob
import xml.etree.ElementTree as ET

tests = echecs = erreurs = ignores = 0
for chemin in glob.glob("target/surefire-reports/TEST-*.xml"):
    racine = ET.parse(chemin).getroot()
    tests += int(racine.get("tests", 0))
    echecs += int(racine.get("failures", 0))
    erreurs += int(racine.get("errors", 0))
    ignores += int(racine.get("skipped", 0))
print(f"{tests} tests, {echecs} échec(s), {erreurs} erreur(s), {ignores} ignoré(s)")
PY
}

# champ NOM : lit un objet JSON sur l'entrée standard et imprime un champ.
champ() {
    python -c "import json, sys; print(json.load(sys.stdin)['$1'])"
}
