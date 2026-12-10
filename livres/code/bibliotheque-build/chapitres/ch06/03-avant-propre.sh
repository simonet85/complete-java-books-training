titre "Avant : le jar d'origine, sans dépendances embarquées"
set +e
java -jar cli/target/original-bibliotheque-cli-1.0.0.jar 2>&1 | head -6
code=${PIPESTATUS[0]}
set -e
echo "code java = $code"

titre "Après : le jar ombragé démarre seul"
java -jar cli/target/bibliotheque-cli-1.0.0.jar | sed -n '1,4p'
