# Les raccourcis du livre, chargés avant chaque script.
export NO_COLOR=1
export PYTHONUTF8=1
export MAVEN_OPTS="${MAVEN_OPTS:-} -Dfile.encoding=UTF-8"

# demo COMMANDE : une démonstration de fr.exemple.bibliotheque.patterns.Demo.
demo() {
    ./mvnw -q -DskipTests compile
    ./mvnw -q exec:java -Dexec.args="$*"
}

# compiler : compile les sources sans lancer les tests.
compiler() {
    ./mvnw -q -DskipTests compile
    echo "compilation : OK ($(find target/classes -name '*.class' | wc -l | tr -d ' ') classes)"
}

# tests [options] : le bilan Surefire et la conclusion Maven.
tests() {
    ./mvnw test -Dstyle.color=never "$@" 2>&1 \
        | grep -E '^\[INFO\] Tests run:.*Skipped: [0-9]+$|^\[INFO\] BUILD'
}

# verifier : tests, rapport JaCoCo et seuil de couverture.
verifier() {
    ./mvnw verify -Dstyle.color=never 2>&1 \
        | grep -E '^\[INFO\] Tests run:.*Skipped: [0-9]+$|^\[INFO\] All coverage checks|^\[INFO\] BUILD'
}

# liste PAQUET : liste les fichiers Java d'un paquet, sans le préfixe commun.
liste() {
    find "src/main/java/fr/exemple/bibliotheque/patterns/$1" -name '*.java' \
        | sort | sed 's#src/main/java/fr/exemple/bibliotheque/patterns/##'
}
