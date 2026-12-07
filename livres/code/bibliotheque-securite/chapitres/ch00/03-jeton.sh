J=$(jeton awa)
J="$J" python -c "
import os, base64, json
p = os.environ['J'].split('.')
def partie(segment):
    return json.loads(base64.urlsafe_b64decode(segment + '=' * (-len(segment) % 4)))
entete = partie(p[0])
corps = partie(p[1])
print('algorithme :', entete['alg'])
print('compte     :', corps['preferred_username'])
print('roles      :', corps['realm_access']['roles'])
print('emetteur   :', corps['iss'])
print('expire le  :', corps['exp'])
"
