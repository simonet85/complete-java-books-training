echo "Page d'accueil servie par Spring :"
curl -s -o /dev/null -w "GET /       -> HTTP %{http_code}\n" "$API/"
curl -s "$API/" | grep -o "<title>[^<]*</title>"
echo
echo "L'API, elle, reste protégée :"
curl -s -o /dev/null -w "GET /livres -> HTTP %{http_code}\n" "$API/livres"
