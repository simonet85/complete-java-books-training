set -e -o pipefail
echo "version 1 (défaut)"
entetes "$BASE/api/livres?taille=1" | tr -d '\r' \
  | grep -Ei '^(HTTP/|X-API-Version|Deprecation|Sunset|Link|Content-Type)' | sed 's/^/  /'
echo "version 2 (en-tête)"
entetes -H "X-API-Version: 2" "$BASE/api/livres?taille=1" | tr -d '\r' \
  | grep -Ei '^(HTTP/|X-API-Version|Deprecation|Content-Type)' | sed 's/^/  /'
