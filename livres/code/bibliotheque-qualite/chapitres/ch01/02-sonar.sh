rm -rf .sonar
MSYS_NO_PATHCONV=1 docker compose down -v >/dev/null 2>&1 || true
MSYS_NO_PATHCONV=1 docker compose up -d
attendre_sonar
curl -s "$SONAR_URL/api/system/status" \
    | python -c "import sys,json; d=json.load(sys.stdin); print('SonarQube', d['version'], d['status'])"
MSYS_NO_PATHCONV=1 docker compose ps --format 'table {{.Name}}\t{{.Status}}'
