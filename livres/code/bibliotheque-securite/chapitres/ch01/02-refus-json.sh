curl -s -X POST -H "Authorization: Bearer $(jeton awa)" -H "Content-Type: application/json" \
     -d '{"isbn": "9782253009689", "titre": "Doublon", "auteur": "Moi", "annee": 2026}' \
     localhost:8090/livres | python -m json.tool
