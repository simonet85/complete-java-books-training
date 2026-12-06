# Raccourcis des commandes du livre ; executer.py les charge avant chaque script.

# merise COMMANDE FICHIER [ARGUMENT] : l'outil du livre (construit au chapitre 0)
merise() {
    java -jar outil/target/merise-1.0.jar "$@"
}

# sql FICHIER... : exécute des scripts SQL dans Oracle, sous l'utilisateur merise
# (MSYS_NO_PATHCONV : Git Bash ne doit pas transformer « //localhost » en chemin Windows)
sql() {
    cat sql/reglages.sql "$@" | MSYS_NO_PATHCONV=1 docker exec -i -e NLS_LANG=AMERICAN_AMERICA.AL32UTF8 \
        biblio-oracle sqlplus -S -L merise/merise@//localhost/XEPDB1
}
