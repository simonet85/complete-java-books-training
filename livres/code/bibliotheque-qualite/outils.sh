# Raccourcis charges par executer.py avant chaque script.
export NO_COLOR=1
export PYTHONUTF8=1
SONAR_URL=http://127.0.0.1:9000

# Maven sans le bruit des INFO ; les resume.py reparlent des rapports produits.
mvnq() {
    mvn -B -q "$@"
}

# Attend que l'API SonarQube reponde UP (demarrage du serveur : 1 a 2 minutes).
attendre_sonar() {
    local etat
    for _ in $(seq 1 150); do
        etat=$(curl -s "$SONAR_URL/api/system/status" \
            | python -c "import sys,json;print(json.load(sys.stdin).get('status',''))" 2>/dev/null || true)
        [ "$etat" = "UP" ] && return 0
        sleep 2
    done
    echo "SonarQube ne repond pas apres 300 s" >&2
    return 1
}
