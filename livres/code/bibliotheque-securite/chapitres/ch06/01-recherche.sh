echo "titre contenant « mis » :"
curl -s -H "Authorization: Bearer $(jeton awa)" "localhost:8090/livres?titre=mis" | python -c "
import sys, json
for livre in json.load(sys.stdin):
    print(' -', livre['titre'])
"
echo "titre « ' OR '1'='1 » :"
curl -s -H "Authorization: Bearer $(jeton awa)" "localhost:8090/livres?titre=%27%20OR%20%271%27%3D%271"
echo
