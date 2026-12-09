set -e -o pipefail
python outils/faire_evoluer.py target/contrat-v2.json target/evolue.json
echo
java -Dfile.encoding=UTF-8 -jar target/outils/openapi-diff.jar \
  target/contrat-v2.json target/evolue.json --fail-on-incompatible
echo "code de sortie : 0"
