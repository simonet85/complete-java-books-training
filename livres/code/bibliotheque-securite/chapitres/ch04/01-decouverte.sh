curl -s "$KEYCLOAK/.well-known/openid-configuration" | python -c "
import sys, json
d = json.load(sys.stdin)
for nom in ['issuer', 'authorization_endpoint', 'token_endpoint', 'end_session_endpoint', 'jwks_uri']:
    print(nom, ':', d.get(nom, '(absent)'))
"
