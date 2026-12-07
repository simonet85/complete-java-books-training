curl -s "$KEYCLOAK/protocol/openid-connect/certs" | python -c "
import sys, json
for cle in json.load(sys.stdin)['keys']:
    print('cle', cle['kid'], '-', cle['kty'], cle.get('alg', ''))
"
