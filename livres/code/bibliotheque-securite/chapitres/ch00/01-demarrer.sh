demarrer --bibliotheque.aujourdhui=2026-12-01
attendre_keycloak
curl -s localhost:8090/actuator/health | python -c "import sys,json; print('application :', json.load(sys.stdin)['status'])"
curl -s -o /dev/null -w "keycloak    : HTTP %{http_code}\n" "$KEYCLOAK/.well-known/openid-configuration"
