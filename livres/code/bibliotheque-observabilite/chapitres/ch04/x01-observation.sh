curl -s "localhost:16686/api/traces?service=bibliotheque-observabilite&operation=bibliotheque.emprunt&limit=20" \
    | python -c 'import sys, json; print(len(json.load(sys.stdin)["data"]), "traces portent l’observation métier")'
