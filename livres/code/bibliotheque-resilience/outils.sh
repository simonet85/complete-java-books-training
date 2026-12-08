# Les raccourcis du livre (chargés avant chaque script).

# demo COMMANDE : une démonstration de fr.exemple.resilience.Demo.
demo() {
    ./mvnw -q -DskipTests compile
    ./mvnw -q exec:java -Dexec.args="$*"
}

# compiler : compile les sources sans lancer les tests.
compiler() {
    ./mvnw -q -DskipTests compile
    echo "compilation : OK ($(find target/classes -name '*.class' | wc -l | tr -d ' ') classes)"
}

# tests : la suite JUnit, avec le bilan de Surefire.
tests() {
    ./mvnw test -Dstyle.color=never 2>&1 \
        | grep -E '^\[INFO\] Tests run:|^\[INFO\] BUILD'
}

# demarrer_kafka : lance le courtier et attend qu'il réponde.
demarrer_kafka() {
    docker compose up -d > /dev/null 2>&1
    attendre_kafka
    echo "kafka : pret sur localhost:9092"
}

attendre_kafka() {
    for _ in $(seq 1 60); do
        MSYS_NO_PATHCONV=1 docker compose exec -T kafka /opt/kafka/bin/kafka-broker-api-versions.sh \
            --bootstrap-server localhost:9092 > /dev/null 2>&1 && return 0
        sleep 2
    done
    docker compose logs kafka >&2
    return 1
}

# kafka OUTIL [options...] : un outil de Kafka (kafka-OUTIL.sh), dans le conteneur.
# MSYS_NO_PATHCONV=1 : sans lui, Git Bash transformerait /opt/kafka/... en chemin Windows.
kafka() {
    local outil=$1; shift
    MSYS_NO_PATHCONV=1 docker compose exec -T kafka /opt/kafka/bin/kafka-$outil.sh \
        --bootstrap-server localhost:9092 "$@" 2>&1 | { grep -v "KIP-848" || true; }
}
