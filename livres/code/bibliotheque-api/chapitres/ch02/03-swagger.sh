set -e -o pipefail
curl -sS -o /dev/null -w "swagger-ui.html      : %{http_code} -> %{redirect_url}\n" "$BASE/swagger-ui.html"
curl -sS -o /dev/null -w "swagger-ui/index.html : %{http_code} (%{content_type})\n" "$BASE/swagger-ui/index.html"
curl -sS -o /dev/null -w "api-docs par defaut  : %{http_code} (%{content_type})\n" "$BASE/v3/api-docs"
