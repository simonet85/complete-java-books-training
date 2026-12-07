J=$(jeton awa)
J="$J" python -c "
import os, base64, json
p = os.environ['J'].split('.')
corps = json.loads(base64.urlsafe_b64decode(p[1] + '=' * (-len(p[1]) % 4)))
print('emetteur du jeton :', corps['iss'])
"
grep -n "issuer-uri" src/main/resources/application.properties
