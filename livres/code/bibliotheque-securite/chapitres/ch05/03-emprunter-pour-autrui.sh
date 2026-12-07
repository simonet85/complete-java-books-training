curl -s -X POST -H "Authorization: Bearer $(jeton awa)" -H "Content-Type: application/json" \
     -d '{"isbn": "9782070408504", "idMembre": 2}' localhost:8090/emprunts | python -m json.tool
