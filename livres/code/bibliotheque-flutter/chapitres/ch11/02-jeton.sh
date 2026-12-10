# Le jeton OAuth2 et l'émetteur : la même adresse des deux côtés.
reponse() {
    curl -sf -X POST "$1/realms/bibliotheque/protocol/openid-connect/token" \
        -H "Content-Type: application/x-www-form-urlencoded" \
        -d "grant_type=password&client_id=bibliotheque-api&username=koffi&password=koffi&scope=openid"
}

jeton() {
    reponse "$1" |
        python -c "import sys, json; print(json.load(sys.stdin)['access_token'])"
}

resume() {
    python -c '
import base64, json, sys
d = json.load(sys.stdin)
p = d["access_token"].split(".")[1]
p += "=" * (-len(p) % 4)
c = json.loads(base64.urlsafe_b64decode(p))
print("jeton :", len(d["access_token"]), "caracteres, expire dans", d["expires_in"], "s")
print("emetteur :", c["iss"])
print("roles :", ", ".join(c.get("realm_access", {}).get("roles", [])))
'
}

echo "Jeton demande par localhost :"
reponse http://localhost:8180 | resume

JETON_LOCAL=$(jeton http://localhost:8180)
JETON_IP=$(jeton http://127.0.0.1:8180)
curl -s -o /dev/null -w 'API, jeton emis par localhost : HTTP %{http_code}\n' \
    http://127.0.0.1:8090/livres -H "Authorization: Bearer $JETON_LOCAL"
curl -s -o /dev/null -w 'API, jeton emis par 127.0.0.1 : HTTP %{http_code}\n' \
    http://127.0.0.1:8090/livres -H "Authorization: Bearer $JETON_IP"
