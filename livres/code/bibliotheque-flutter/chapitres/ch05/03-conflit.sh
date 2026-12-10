demarrer_api
curl -s -X POST http://127.0.0.1:8093/admin/reset -o /dev/null
echo "premier emprunt d'un livre libre :"
curl -s -X POST -H 'Content-Type: application/json' \
    -d '{"isbn":"9782070612758","idMembre":1}' \
    -w '\nHTTP %{http_code}\n' http://127.0.0.1:8093/emprunts
echo
echo "deuxième emprunt du même livre :"
curl -s -X POST -H 'Content-Type: application/json' \
    -d '{"isbn":"9782070612758","idMembre":1}' \
    -w '\nHTTP %{http_code}\n' http://127.0.0.1:8093/emprunts
curl -s -X POST http://127.0.0.1:8093/admin/reset -o /dev/null
