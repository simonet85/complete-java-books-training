curl -s -o /dev/null -w "Awa rend le pret de Koffi : %{http_code}\n" -X POST \
     -H "Authorization: Bearer $(jeton awa)" localhost:8090/emprunts/1/retour
curl -s -X POST -H "Authorization: Bearer $(jeton koffi)" localhost:8090/emprunts/1/retour | python -m json.tool
