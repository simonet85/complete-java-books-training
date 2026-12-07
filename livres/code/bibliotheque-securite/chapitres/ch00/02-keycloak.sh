curl -s "$KEYCLOAK/.well-known/openid-configuration" | python -c "
import sys, json
d = json.load(sys.stdin)
print('emetteur :', d['issuer'])
print('jetons   :', d['token_endpoint'])
print('cles     :', d['jwks_uri'])
"
