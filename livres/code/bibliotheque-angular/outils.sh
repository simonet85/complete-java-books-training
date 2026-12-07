# Les raccourcis du tome Angular (chargés avant chaque script).

DEV=http://localhost:4200
API=http://localhost:8091
KEYCLOAK=http://localhost:8180/realms/bibliotheque
CLIENT=bibliotheque-api

# prete : vrai si l'application Spring répond et que son état global est UP
prete() {
    curl -s "$API/actuator/health/readiness" |
        python -c "import sys,json; sys.exit(0 if json.load(sys.stdin).get('status') == 'UP' else 1)" 2>/dev/null
}

# mock_prete : vrai si json-server répond sur le port de l'API
mock_prete() { curl -sf "$API/livres" > /dev/null; }

# dev_prete : vrai si le serveur de développement Angular répond
dev_prete() { curl -sf "$DEV" > /dev/null; }

# attendre_keycloak : attend que le realm « bibliotheque » soit importé et réponde
attendre_keycloak() {
    for _ in $(seq 1 120); do
        curl -sf "$KEYCLOAK/.well-known/openid-configuration" > /dev/null && return 0
        sleep 2
    done
    echo "Keycloak ne répond pas :" >&2
    docker compose -f api/compose.yaml logs --tail 20 keycloak >&2
    return 1
}

# demarrer_keycloak : le serveur d'identité seul (partie 1, la connexion Angular)
demarrer_keycloak() {
    ( cd api && docker compose up -d keycloak ) 2>&1 | tail -1
    attendre_keycloak
}

# demarrer_oracle : la base de l'API (partie 2), et attendre qu'elle soit saine
demarrer_oracle() {
    ( cd api && docker compose up -d oracle ) 2>&1 | tail -1
    for _ in $(seq 1 100); do
        [ "$(docker inspect --format '{{.State.Health.Status}}' api-oracle-1 2>/dev/null)" = "healthy" ] && return 0
        sleep 3
    done
    echo "Oracle n'est pas prêt :" >&2
    docker inspect --format '{{json .State.Health}}' api-oracle-1 >&2
    return 1
}

# demarrer_mock : json-server à la place de l'API, sur le même port 8091.
# lancer.py détache le serveur : sans cela, il garderait la sortie du pipeline ouverte
# et bloquerait le script (les tubes ne sont pas hérités par le programme détaché).
demarrer_mock() {
    python lancer.py mock > /dev/null
    for _ in $(seq 1 60); do
        mock_prete && return 0
        sleep 1
    done
    tail -20 atelier/json-server.log >&2
    return 1
}

# demarrer_web : le serveur de développement Angular (« ng serve »)
demarrer_web() {
    python lancer.py web > /dev/null
    for _ in $(seq 1 180); do
        dev_prete && return 0
        sleep 1
    done
    tail -20 atelier/ng-serve.log >&2
    return 1
}

# demarrer : l'API Spring Boot en arrière-plan ; compose démarre Oracle et Keycloak
# s'ils ne tournent pas déjà, et l'application attend qu'Oracle soit prête.
demarrer() {
    arreter_api
    python lancer.py api > /dev/null
    for _ in $(seq 1 200); do
        prete && return 0
        sleep 3
    done
    echo "l'application ne démarre pas :" >&2
    tail -30 atelier/api.log >&2
    return 1
}

# demarrer_jar : le jar livré, avec l'adresse d'Oracle donnée explicitement
# (l'aide Docker Compose de Spring ne s'active pas dans un jar)
demarrer_jar() {
    arreter_api
    python lancer.py jar > /dev/null
    for _ in $(seq 1 120); do
        prete && return 0
        sleep 2
    done
    tail -20 atelier/jar.log >&2
    return 1
}

# jeton UTILISATEUR [MOT_DE_PASSE] : un jeton d'accès OAuth2 pour ce compte Keycloak.
# Flux « mot de passe » (direct access grant), réservé à l'atelier.
jeton() {
    curl -s -X POST "$KEYCLOAK/protocol/openid-connect/token" \
        -d grant_type=password -d client_id="$CLIENT" \
        -d username="$1" -d password="${2:-$1}" -d scope=openid \
    | python -c "import sys,json; print(json.load(sys.stdin)['access_token'])"
}

# journal MOTIF : les lignes du journal de l'API qui contiennent MOTIF
journal() { grep -E "$1" atelier/api.log; }

# tuer_port PORT MOTIF : arrête le programme qui écoute PORT si sa ligne de commande
# contient MOTIF (les autres programmes, comme ceux d'un autre projet, sont épargnés)
tuer_port() {
    local resultat
    resultat=$(powershell -NoProfile -Command "Get-NetTCPConnection -LocalPort $1 -State Listen -ErrorAction SilentlyContinue | ForEach-Object { \$c = (Get-CimInstance Win32_Process -Filter ('ProcessId=' + \$_.OwningProcess)).CommandLine; if (\$c -like '*$2*') { Stop-Process -Id \$_.OwningProcess -Force; Write-Output 'tue' } }") || true
    [ "$resultat" = "tue" ] || return 0
    for _ in $(seq 1 20); do
        curl -s "http://localhost:$1" > /dev/null 2>&1 || return 0
        sleep 1
    done
}

arreter_mock() { tuer_port 8091 '*json-server*'; }
arreter_web() { tuer_port 4200 '*angular*'; }
arreter_api() {
    # le JVM lancé par « mvn spring-boot:run » ne porte pas le nom de la classe dans sa
    # ligne de commande : on arrête l'arbre du processus noté par lancer.py, puis,
    # au cas où, tout programme du tome encore à l'écoute du port
    local f pid
    for f in atelier/api.pid atelier/jar.pid; do
        [ -f "$f" ] || continue
        pid=$(cat "$f")
        taskkill //PID "$pid" //T //F > /dev/null 2>&1 || true
        rm -f "$f"
    done
    tuer_port 8091 '*BibliothequeSpringApplication*'
    tuer_port 8091 '*bibliotheque-angular*'
    for _ in $(seq 1 20); do
        curl -s -o /dev/null "http://localhost:8091/" && sleep 1 || return 0
    done
}

# capture SCENARIO SORTIE : joue un scénario de captures.py, capture dans sorties/
# (les scénarios « livre » et « accueil-spring » visent le jar ; les autres, ng serve)
capture() {
    case "$1" in
        livre|accueil-spring) ;;
        *) dev_prete || demarrer_web ;;
    esac
    python captures.py "$1" "sorties/$2"
}
