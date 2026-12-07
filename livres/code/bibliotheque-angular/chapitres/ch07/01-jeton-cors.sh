attendre_keycloak
echo "Demande de jeton avec l'origine du navigateur :"
curl -s -i -X POST "$KEYCLOAK/protocol/openid-connect/token" \
     -H "Origin: $DEV" \
     -d grant_type=password -d client_id="$CLIENT" \
     -d username=bibliothecaire -d password=bibliothecaire -d scope=openid \
| grep -iE "^HTTP/|^access-control-allow-origin|^content-type"
