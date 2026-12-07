sudo mkdir -p /etc/nginx/tls
cd /etc/nginx/tls
sudo openssl req -x509 -newkey rsa:2048 -nodes -days 30 \
    -keyout ca.key -out ca.crt -subj "/CN=CA de la bibliotheque" \
    -addext "basicConstraints=critical,CA:TRUE" \
    -addext "keyUsage=critical,keyCertSign,cRLSign" 2>/dev/null
sudo openssl req -newkey rsa:2048 -nodes \
    -keyout serveur.key -out serveur.csr -subj "/CN=catalogue.bibliotheque.test" 2>/dev/null
printf 'subjectAltName=DNS:catalogue.bibliotheque.test\n' > /tmp/san.ext
sudo openssl x509 -req -in serveur.csr -CA ca.crt -CAkey ca.key -CAcreateserial -days 30 \
    -out serveur.crt -extfile /tmp/san.ext
sudo keytool -importcert -noprompt -alias ca -file ca.crt \
    -keystore truststore.p12 -storetype PKCS12 -storepass changeit 2>&1 | tail -1
sudo chmod 644 ca.crt serveur.crt truststore.p12
sudo openssl x509 -in serveur.crt -noout -subject -issuer -ext subjectAltName
