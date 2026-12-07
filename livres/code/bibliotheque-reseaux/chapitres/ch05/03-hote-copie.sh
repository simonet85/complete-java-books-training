#@ hote
rm -rf .copie-tls
mkdir -p .copie-tls
docker cp serveur:/etc/nginx/tls/ca.crt .copie-tls/ca.crt
docker cp serveur:/etc/nginx/tls/truststore.p12 .copie-tls/truststore.p12
docker cp .copie-tls/ca.crt client:/home/awa/ca.crt
docker cp .copie-tls/truststore.p12 client:/home/awa/truststore.p12
docker exec -u root client chown awa:awa /home/awa/ca.crt /home/awa/truststore.p12
docker exec -w /home/awa client ls -l ca.crt truststore.p12
