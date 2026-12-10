# L'établi réel : API Spring, Keycloak et Oracle.
curl -sf http://127.0.0.1:8090/actuator/health | python -c '
import json, sys
d = json.load(sys.stdin)
db = d["components"]["db"]["details"]
print("API Spring :", d["status"], "; base :", db["database"])
'
curl -s -o /dev/null -w 'Keycloak : HTTP %{http_code}\n' \
    http://127.0.0.1:8180/realms/bibliotheque
docker ps --filter name=bibliotheque-securite \
    --format 'table {{.Names}}\t{{.Status}}'
