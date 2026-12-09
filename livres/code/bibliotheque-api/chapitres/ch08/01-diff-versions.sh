set -e -o pipefail
python outils/normaliser_spec.py target/openapi-v1.json target/contrat-v1.json >/dev/null
python outils/normaliser_spec.py target/openapi-v2.json target/contrat-v2.json >/dev/null
echo "état v1 -> v2"
java -Dfile.encoding=UTF-8 -jar target/outils/openapi-diff.jar \
  target/contrat-v1.json target/contrat-v2.json --state
echo
java -Dfile.encoding=UTF-8 -jar target/outils/openapi-diff.jar \
  target/contrat-v1.json target/contrat-v2.json 2>&1 \
  | grep -E 'What.s (New|Deleted)|^- (GET|POST)|broke|compatible' | sed 's/^/  /'
