set -e -o pipefail
for groupe in v1 v2 negocie; do
  curl -sS "$BASE/v3/api-docs/$groupe" -o "target/openapi-$groupe.brut.json"
  python outils/normaliser_spec.py "target/openapi-$groupe.brut.json" "target/openapi-$groupe.json" >/dev/null
  echo "groupe $groupe"
  python outils/resume_spec.py "target/openapi-$groupe.json"
  echo
done
