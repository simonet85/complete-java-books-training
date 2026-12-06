# Les raccourcis du livre (chargés avant chaque script).

# demarrer [arguments...] : lance l'assistant en arrière-plan, comme « ./mvnw spring-boot:run »
# dans un terminal ; journal dans assistant.log ; rend la main quand il est prêt.
demarrer() {
    (cd assistant && ./mvnw -q spring-boot:run -Dspring-boot.run.arguments="$*") > assistant.log 2>&1 < /dev/null &
    for _ in $(seq 1 100); do
        curl -s localhost:8080/actuator/health | grep -q UP && return 0
        sleep 3
    done
    echo "l'assistant ne démarre pas :" >&2
    tail -30 assistant.log >&2
    return 1
}

# arreter : arrêt propre, par /actuator/shutdown
arreter() {
    curl -s -X POST localhost:8080/actuator/shutdown > /dev/null
    while curl -s localhost:8080 > /dev/null; do sleep 1; done
}

# demander ADRESSE TEXTE : envoie {"texte": TEXTE} en POST et affiche la réponse JSON.
# Le texte passe par un fichier : curl, sous Windows, enverrait les accents en Windows-1252.
demander() {
    local adresse=$1; shift
    printf '{"texte": "%s"}' "$*" > requete.json
    curl -s -X POST "localhost:8080$adresse" -H "Content-Type: application/json" --data-binary @requete.json
    echo
}

# comparer A B : la similarité de deux phrases, calculée par l'assistant (chapitre 6)
comparer() {
    printf '{"a": "%s", "b": "%s"}' "$1" "$2" > requete.json
    curl -s -X POST localhost:8080/similarite -H "Content-Type: application/json" --data-binary @requete.json \
        | grep similarite
}

# outils_appeles : les appels d'outils notés au journal depuis la dernière fois (chapitres 4 et 8)
outils_appeles() {
    local deja
    deja=$(cat outils-vus.txt 2>/dev/null || echo 0)
    grep "outil " assistant.log | tail -n +$((deja + 1))
    grep -c "outil " assistant.log > outils-vus.txt
}
