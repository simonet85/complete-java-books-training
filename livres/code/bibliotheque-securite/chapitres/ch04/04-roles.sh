for compte in awa bibliothecaire; do
  J=$(jeton "$compte")
  J="$J" COMPTE="$compte" python -c "
import os, base64, json
p = os.environ['J'].split('.')
c = json.loads(base64.urlsafe_b64decode(p[1] + '=' * (-len(p[1]) % 4)))
print(os.environ['COMPTE'].ljust(15), ':', c['realm_access']['roles'])
"
done
