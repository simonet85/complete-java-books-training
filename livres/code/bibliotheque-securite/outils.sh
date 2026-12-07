# Les raccourcis du livre (chargés avant chaque script).

KEYCLOAK=http://localhost:8180/realms/bibliotheque
CLIENT=bibliotheque-api

# prete : vrai si l'application repond et que son etat global est UP
prete() {
    curl -s localhost:8090/actuator/health/readiness |
        python -c "import sys,json; sys.exit(0 if json.load(sys.stdin).get('status') == 'UP' else 1)" 2>/dev/null
}

# demarrer [arguments...] : lance l'application en arrière-plan, comme « ./mvnw spring-boot:run »
# dans un terminal, son journal dans journal.log ; rend la main quand elle est prête.
# Compose démarre aussi Oracle et Keycloak (le premier lancement télécharge les images).
demarrer() {
    ./mvnw -q spring-boot:run -Dspring-boot.run.arguments="$*" > journal.log 2>&1 &
    for _ in $(seq 1 200); do
        prete && return 0
        sleep 3
    done
    echo "l'application ne démarre pas :" >&2
    tail -30 journal.log >&2
    return 1
}

# attendre_keycloak : attend que le realm « bibliotheque » soit importé et réponde
attendre_keycloak() {
    for _ in $(seq 1 120); do
        code=$(curl -s -o /dev/null -w "%{http_code}" "$KEYCLOAK/.well-known/openid-configuration")
        [ "$code" = "200" ] && return 0
        sleep 2
    done
    echo "Keycloak ne répond pas :" >&2
    docker compose logs --tail 20 keycloak >&2
    return 1
}

# jeton UTILISATEUR [MOT_DE_PASSE] : un jeton d'accès OAuth2 pour ce compte Keycloak.
# Flux « mot de passe » (direct access grant), réservé à l'atelier : un vrai client
# passerait par la page de connexion OIDC.
jeton() {
    curl -s -X POST "$KEYCLOAK/protocol/openid-connect/token" \
        -d grant_type=password -d client_id="$CLIENT" \
        -d username="$1" -d password="${2:-$1}" -d scope=openid \
    | python -c "import sys,json; print(json.load(sys.stdin)['access_token'])"
}

# arreter : arrêt propre, par l'Actuator (point /actuator/shutdown, réservé au bibliothécaire)
arreter() {
    local jeton_biblio
    jeton_biblio=$(jeton bibliothecaire 2>/dev/null || true)
    if [ -n "$jeton_biblio" ]; then
        curl -s -X POST localhost:8090/actuator/shutdown \
             -H "Authorization: Bearer $jeton_biblio" > /dev/null 2>&1 || true
    fi
    for _ in $(seq 1 30); do
        curl -s localhost:8090 > /dev/null || return 0
        sleep 1
    done
    tuer_port_API
}

# journal MOTIF : les lignes du journal qui contiennent MOTIF (expression grep -E)
journal() {
    grep -E "$1" journal.log
}

# attendre_prete : attend que l'application (lancée autrement que par demarrer) réponde
attendre_prete() {
    for _ in $(seq 1 100); do
        prete && return 0
        sleep 3
    done
    return 1
}

# tuer_port_API : arrêt brutal du programme qui écoute le port 8090 (sans /actuator/shutdown)
tuer_port_API() {
    powershell -NoProfile -Command "Get-NetTCPConnection -LocalPort 8090 -State Listen -ErrorAction SilentlyContinue | ForEach-Object { \$c = (Get-CimInstance Win32_Process -Filter ('ProcessId=' + \$_.OwningProcess)).CommandLine; if (\$c -like '*bibliotheque-securite*' -or \$c -like '*BibliothequeSpringApplication*') { Stop-Process -Id \$_.OwningProcess -Force } }"
    while curl -s localhost:8090 > /dev/null; do sleep 1; done
}
