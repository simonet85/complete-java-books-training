demarrer_api
curl -s -X POST http://127.0.0.1:8093/admin/reset -o /dev/null
echo "emprunt du Petit Prince :"
reponse=$(curl -s -X POST -H 'Content-Type: application/json' \
    -d '{"isbn":"9782070612758","idMembre":1}' \
    -w '\nHTTP %{http_code}' http://127.0.0.1:8093/emprunts)
echo "$reponse"
echo
id=$(printf '%s' "$reponse" | head -1 | python -c "import sys,json;print(json.load(sys.stdin)['id'])")
echo
echo "rejeu du même emprunt :"
curl -s -X POST -H 'Content-Type: application/json' \
    -d '{"isbn":"9782070612758","idMembre":1}' \
    -w '\nHTTP %{http_code}\n' http://127.0.0.1:8093/emprunts
echo
echo "retour de l'emprunt $id :"
curl -s -X POST -H 'Content-Type: application/json' -d '{}' \
    -w '\nHTTP %{http_code}\n' "http://127.0.0.1:8093/emprunts/$id/retour"
curl -s -X POST http://127.0.0.1:8093/admin/reset -o /dev/null
