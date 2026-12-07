curl -s -o /dev/null -w "en-retard, jeton adherent        : %{http_code}\n" \
     -H "Authorization: Bearer $(jeton awa)" localhost:8090/emprunts/en-retard
echo "en-retard, jeton bibliothécaire :"
curl -s -H "Authorization: Bearer $(jeton bibliothecaire)" localhost:8090/emprunts/en-retard
echo
