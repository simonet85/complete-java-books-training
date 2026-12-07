curl -s -X POST -H "Authorization: Bearer $(jeton awa)" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus", "annee": 1947}' \
     localhost:8090/livres | python -m json.tool
