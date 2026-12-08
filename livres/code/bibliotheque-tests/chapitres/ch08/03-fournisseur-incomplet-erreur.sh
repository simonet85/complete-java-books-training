[ -f pacts/bibliotheque-client-bibliotheque-api.json ] || {
    echo "contrat absent : lancer 01-consommateur d'abord"
    exit 1
}
set +e
mvnq clean test -Dtest=ServeurIncompletPact >/dev/null 2>&1
code=$?
set -e
python rapport.py
if [ "$code" -eq 0 ]; then
    echo "la vérification aurait dû échouer"
    exit 1
fi
exit 0
