#@ client
getent hosts catalogue.bibliotheque.test
for i in 1 2 3 4; do
    curl -sS --cacert ca.crt https://catalogue.bibliotheque.test/livres | sed -n 2p
done
curl -sS --cacert ca.crt --http2 -o /dev/null \
    -w "HTTP/%{http_version} %{http_code}\n" https://catalogue.bibliotheque.test/sante
curl -sS --cacert ca.crt -H "X-Client: atelier" https://catalogue.bibliotheque.test/entetes
