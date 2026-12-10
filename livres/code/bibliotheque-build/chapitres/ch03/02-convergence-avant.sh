titre "Exemple historique : versions choisies sans BOM"
set +e
mvn -B -f exemples/legacy/pom.xml validate 2>&1 | tail -30
code=${PIPESTATUS[0]}
set -e
echo
echo "code Maven = $code (échec attendu)"
if [ "$code" -eq 0 ]; then
    echo "la convergence aurait dû échouer"
    exit 1
fi
