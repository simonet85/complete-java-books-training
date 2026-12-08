# Les raccourcis du livre (chargés par executer.py avant chaque script).
export NO_COLOR=1
export PYTHONUTF8=1

# Maven sans le bruit des INFO, wrapper du projet
mvnq() {
    env -u MSYS_NO_PATHCONV ./mvnw -q "$@"
}
