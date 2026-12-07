curl -s -H "Authorization: Bearer $(jeton awa)" localhost:8090/livres | python -c "
import sys, json
for livre in json.load(sys.stdin):
    print('-', livre['titre'], '-', livre['auteur'])
"
