# Les raccourcis du livre (chargés par executer.py avant chaque script).
export NO_COLOR=1
export PYTHONUTF8=1

# demo SUJET : exécute une démonstration de l'atelier
demo() {
    java -Dfile.encoding=UTF-8 -cp target/classes fr.exemple.algorithmes.demo.Demonstrations "$@"
}
