R=$(curl -s -X POST "$KEYCLOAK/protocol/openid-connect/token" \
     -d grant_type=password -d client_id=bibliotheque-api \
     -d username=awa -d password=awa -d scope=openid)
echo "$R" | python -c "
import sys, json
d = json.load(sys.stdin)
print('jeton obtenu    :', d['token_type'], '- valable', d['expires_in'], 's')
print('refresh token   :', 'oui' if 'refresh_token' in d else 'non')
"
RT=$(echo "$R" | python -c "import sys,json; print(json.load(sys.stdin)['refresh_token'])")
curl -s -X POST "$KEYCLOAK/protocol/openid-connect/token" \
     -d grant_type=refresh_token -d client_id=bibliotheque-api -d refresh_token="$RT" \
| python -c "
import sys, json
d = json.load(sys.stdin)
print('jeton renouvele :', d['token_type'], '- valable', d['expires_in'], 's')
"
