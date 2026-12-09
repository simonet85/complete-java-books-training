set -e -o pipefail
curl -sS "$BASE/v3/api-docs/v1" -o target/openapi-v1.brut.json
curl -sS "$BASE/v3/api-docs/v2" -o target/openapi-v2.brut.json
python outils/normaliser_spec.py target/openapi-v1.brut.json target/actuel-v1.json >/dev/null
python outils/normaliser_spec.py target/openapi-v2.brut.json target/actuel-v2.json >/dev/null
for version in v1 v2; do
  if cmp -s "contrats/$version.json" "target/actuel-$version.json"; then
    echo "$version : identique au contrat versionné"
  else
    echo "$version : dérive détectée"
    diff -u "contrats/$version.json" "target/actuel-$version.json" | head -20
    exit 1
  fi
done
