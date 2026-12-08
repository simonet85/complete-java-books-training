[ -f pacts/bibliotheque-client-bibliotheque-api.json ] || {
    echo "contrat absent : lancer 01-consommateur d'abord"
    exit 1
}
mvnq clean test -Dtest=ServeurBibliothequePact
python rapport.py
