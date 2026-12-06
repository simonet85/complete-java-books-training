curl -s -w "\nHTTP %{http_code}\n" -X POST localhost:8080/livres -H "Content-Type: application/json" \
     -d '{"isbn": "978-2-07", "titre": "", "auteur": "Albert Camus", "annee": 0}'
curl -s -w "\nHTTP %{http_code}\n" -X POST localhost:8080/emprunts -H "Content-Type: application/json" \
     -d '{"isbn": "9782253004226", "idMembre": 1}'
