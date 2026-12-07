curl -s -X POST "$KEYCLOAK/protocol/openid-connect/token" \
     -d grant_type=password -d client_id=bibliotheque-api \
     -d username=awa -d password=faux -d scope=openid
echo
