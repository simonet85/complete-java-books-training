# Les raccourcis du livre (chargés avant chaque script).

# demarrer_bibliotheque [arguments...] : lance l'API (bibliotheque/) en arrière-plan, comme
# « ./mvnw spring-boot:run » dans un terminal ; journal dans bibliotheque.log ; rend la main quand elle est prête.
demarrer_bibliotheque() {
    # les redirections portent sur toute la parenthèse : rien ne reste attaché au terminal
    (cd bibliotheque && ./mvnw -q spring-boot:run -Dspring-boot.run.arguments="$*") > bibliotheque.log 2>&1 < /dev/null &
    attendre localhost:8080/actuator/health/readiness bibliotheque.log
}

# demarrer_notifications [port] : lance une instance de notifications/ (port 8081 par défaut) ;
# journal dans notifications-PORT.log ; rend la main quand elle a reçu ses partitions.
demarrer_notifications() {
    local port=${1:-8081}
    (cd notifications && ./mvnw -q spring-boot:run -Dspring-boot.run.arguments="--server.port=$port") \
        > notifications-$port.log 2>&1 < /dev/null &
    attendre localhost:$port/actuator/health notifications-$port.log
    for _ in $(seq 1 60); do grep -q "partitions assigned" notifications-$port.log && return 0; sleep 1; done
}

# arreter PORT : arrêt propre d'une application, par /actuator/shutdown
arreter() {
    curl -s -X POST localhost:$1/actuator/shutdown > /dev/null
    while curl -s localhost:$1 > /dev/null; do sleep 1; done
}

# kafka OUTIL [options...] : un outil de Kafka (kafka-OUTIL.sh), dans le conteneur du courtier.
# MSYS_NO_PATHCONV=1 : sans lui, Git Bash transformerait /opt/kafka/... en chemin Windows.
# Le grep retire l'annonce du nouveau protocole de groupes (KIP-848), imprimée à chaque lecture
# (« || true » : un outil qui n'affiche rien, comme le producteur, n'est pas une erreur).
kafka() {
    local outil=$1; shift
    MSYS_NO_PATHCONV=1 docker compose exec -T kafka /opt/kafka/bin/kafka-$outil.sh \
        --bootstrap-server localhost:9092 "$@" 2>&1 | { grep -v "KIP-848" || true; }
}

# attendre URL JOURNAL : attend que l'adresse réponde « UP » (lignes # @cache)
attendre() {
    for _ in $(seq 1 120); do
        curl -s "$1" | grep -q UP && return 0
        sleep 3
    done
    echo "pas de réponse de $1 :" >&2
    tail -30 "$2" >&2
    return 1
}
