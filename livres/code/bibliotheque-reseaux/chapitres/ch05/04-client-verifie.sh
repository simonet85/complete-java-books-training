#@ client
openssl s_client -connect catalogue.bibliotheque.test:443 \
    -servername catalogue.bibliotheque.test -CAfile ca.crt -verify_return_error </dev/null 2>&1 \
    | grep -E "subject=|issuer=|Verification|verify return code|Protocol|Cipher is"
echo | openssl s_client -connect catalogue.bibliotheque.test:443 -CAfile ca.crt 2>/dev/null \
    | openssl x509 -noout -ext subjectAltName
curl -sS --cacert ca.crt https://catalogue.bibliotheque.test/sante
curl -sS --cacert ca.crt --http2 -o /dev/null \
    -w "HTTP/%{http_version} %{http_code}\n" https://catalogue.bibliotheque.test/livres
java -Djavax.net.ssl.trustStore=truststore.p12 -Djavax.net.ssl.trustStorePassword=changeit \
    -cp outils-reseau.jar ClientHttps https://catalogue.bibliotheque.test/livres
