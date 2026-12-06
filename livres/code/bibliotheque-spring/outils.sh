# Les raccourcis du livre (chargés avant chaque script).

# demarrer [arguments...] : lance l'application en arrière-plan, comme « ./mvnw spring-boot:run »
# dans un terminal, son journal dans journal.log ; rend la main quand elle est prête.
demarrer() {
    ./mvnw -q spring-boot:run -Dspring-boot.run.arguments="$*" > journal.log 2>&1 &
    for _ in $(seq 1 100); do
        curl -s localhost:8080/actuator/health/readiness | grep -q UP && return 0
        sleep 3
    done
    echo "l'application ne démarre pas :" >&2
    tail -30 journal.log >&2
    return 1
}

# arreter : arrêt propre, par l'Actuator (point /actuator/shutdown, ouvert en développement seulement)
arreter() {
    curl -s -X POST localhost:8080/actuator/shutdown > /dev/null
    while curl -s localhost:8080 > /dev/null; do sleep 1; done
}

# journal MOTIF : les lignes du journal qui contiennent MOTIF (expression grep -E)
journal() {
    grep -E "$1" journal.log
}

# attendre_prete : attend que l'application (lancée autrement que par demarrer) réponde
attendre_prete() {
    for _ in $(seq 1 100); do
        curl -s localhost:8080/actuator/health/readiness | grep -q UP && return 0
        sleep 3
    done
    return 1
}

# tuer_port_8080 : arrêt brutal du programme qui écoute le port 8080 (sans /actuator/shutdown)
tuer_port_8080() {
    powershell -NoProfile -Command "Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | ForEach-Object { Stop-Process -Id \$_.OwningProcess -Force }"
    while curl -s localhost:8080 > /dev/null; do sleep 1; done
}
