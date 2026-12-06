demarrer
curl -s -i -X POST localhost:8080/livres -H "Content-Type: application/json" \
     -d '{"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus", "genre": "roman", "annee": 1947}' \
  | grep -E "^(HTTP|Location)"
curl -s -w "\nHTTP %{http_code}\n" -X PUT localhost:8080/livres/9782070368228 -H "Content-Type: application/json" \
     -d '{"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus", "genre": "chronique", "annee": 1947}'
curl -s -w "HTTP %{http_code}\n" -X DELETE localhost:8080/livres/9782070368228
curl -s -w "\nHTTP %{http_code}\n" localhost:8080/livres/9782070368228
