curl -s -o /dev/null -w "DELETE Les Fleurs du mal (adherent) : %{http_code}\n" -X DELETE \
     -H "Authorization: Bearer $(jeton awa)" localhost:8090/livres/9782070333895
curl -s -o /dev/null -w "GET Les Fleurs du mal (adherent)    : %{http_code}\n" \
     -H "Authorization: Bearer $(jeton awa)" localhost:8090/livres/9782070333895
