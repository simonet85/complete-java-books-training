# Raccourcis chargés par executer.py avant chaque script.
export NO_COLOR=1
export PYTHONUTF8=1

# Maven sans le bruit des INFO ; les sorties utiles sont affichées explicitement.
mvnq() {
    mvn -B -q "$@"
}

# Gradle par le wrapper du dépôt, sans démon persistant entre les scripts.
gw() {
    ./gradlew --no-daemon --console=plain "$@"
}

titre() {
    printf '\n== %s ==\n\n' "$*"
}
