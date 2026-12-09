set -e -o pipefail
python outils/casser_spec.py target/contrat-v2.json target/cassant.json
echo
code=0
java -Dfile.encoding=UTF-8 -jar target/outils/openapi-diff.jar \
  target/contrat-v2.json target/cassant.json --fail-on-incompatible || code=$?
echo "code de sortie : $code"
test "$code" -eq 1
