# Les raccourcis du livre (chargés avant chaque script).

# demo COMMANDE : une démonstration de fr.exemple.bibliotheque.Demo.
demo() {
    ./mvnw -q -DskipTests compile
    ./mvnw -q exec:java -Dexec.args="$*"
}

# compiler : compile les sources sans lancer les tests.
compiler() {
    ./mvnw -q -DskipTests compile
    echo "compilation : OK ($(find target/classes -name '*.class' | wc -l | tr -d ' ') classes)"
}

# tests [options] : la suite JUnit, avec le bilan de Surefire.
tests() {
    ./mvnw test -Dstyle.color=never "$@" 2>&1 \
        | grep -E '^\[INFO\] Tests run:|^\[INFO\] BUILD'
}

# jolie : indente un JSON lu sur l'entrée standard, sans échapper les accents.
jolie() {
    python -c "import json, sys; print(json.dumps(json.load(sys.stdin), ensure_ascii=False, indent=2))"
}
