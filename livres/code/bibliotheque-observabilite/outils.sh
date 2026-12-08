# Les raccourcis du livre (chargés avant chaque script).
export MSYS_NO_PATHCONV=1      # Git Bash ne doit pas réécrire les chemins des conteneurs
export NO_COLOR=1
export PYTHONUTF8=1            # les sorties JSON sont en UTF-8 ; Python doit les lire ainsi

# attendre_app : attend que l'API (port 8085) réponde « UP » sur sa sonde de santé
attendre_app() {
    for _ in $(seq 1 300); do
        curl -sf localhost:8085/actuator/health > /dev/null && return 0
        sleep 2
    done
    echo "l'application ne répond pas :" >&2
    docker compose logs --tail 30 app >&2
    return 1
}

# json : indente le JSON lu sur l'entrée standard
json() {
    python -m json.tool
}

# dernier_journal : la dernière ligne JSON du journal de l'application, indentée
dernier_journal() {
    docker compose logs --no-log-prefix --tail 1 app | json
}
