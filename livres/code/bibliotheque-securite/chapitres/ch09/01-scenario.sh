echo "1. le bibliothécaire crée La Peste :"
curl -s -o /dev/null -w "   HTTP %{http_code}\n" -X POST \
     -H "Authorization: Bearer $(jeton bibliothecaire)" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus", "genre": "roman", "annee": 1947}' \
     localhost:8090/livres
echo "2. Awa l'emprunte pour elle-même :"
curl -s -X POST -H "Authorization: Bearer $(jeton awa)" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070368228", "idMembre": 1}' localhost:8090/emprunts | python -m json.tool
echo "3. Awa rend le livre :"
curl -s -o /dev/null -w "   HTTP %{http_code}\n" -X POST \
     -H "Authorization: Bearer $(jeton awa)" localhost:8090/emprunts/2/retour
