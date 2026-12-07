curl -s -i -X POST -H "Authorization: Bearer $(jeton bibliothecaire)" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070333895", "titre": "Les Fleurs du mal", "auteur": "Charles Baudelaire", "genre": "poesie", "annee": 1857}' \
     localhost:8090/livres | grep -E "^(HTTP|Location)"
