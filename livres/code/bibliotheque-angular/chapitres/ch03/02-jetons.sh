echo "Rôles portés par chaque jeton :"
for compte in bibliothecaire koffi; do
    jeton "$compte" | python -c "
import sys, json, base64
t = sys.stdin.read().strip()
c = t.split('.')[1]
c += '=' * (-len(c) % 4)
d = json.loads(base64.urlsafe_b64decode(c))
print('$compte : ' + ', '.join(d['realm_access']['roles']))
"
done
