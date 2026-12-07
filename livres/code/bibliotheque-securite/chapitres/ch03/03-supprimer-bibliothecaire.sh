curl -s -o /dev/null -w "DELETE La Peste (bibliothecaire) : %{http_code}\n" -X DELETE \
     -H "Authorization: Bearer $(jeton bibliothecaire)" localhost:8090/livres/9782070368228
curl -s -o /dev/null -w "GET La Peste (adherent)           : %{http_code}\n" \
     -H "Authorization: Bearer $(jeton awa)" localhost:8090/livres/9782070368228
