CATALOGUE_PORT=8081 CATALOGUE_DONNEES=livres-2.csv \
    nohup java -jar catalogue-1.0.jar > /tmp/catalogue-b.log 2>&1 &
timeout 15 sh -c 'until ss -lnt | grep -q ":8081 "; do sleep 0.2; done'   # @cache
sudo tee /etc/nginx/sites-enabled/bibliotheque.conf > /dev/null <<'EOF'
upstream catalogue {
    server 127.0.0.1:8080;
    server 127.0.0.1:8081;
}

server {
    listen 443 ssl http2;
    server_name catalogue.bibliotheque.test;

    ssl_certificate     /etc/nginx/tls/serveur.crt;
    ssl_certificate_key /etc/nginx/tls/serveur.key;

    location / {
        proxy_pass http://catalogue;
        proxy_set_header Host $host;
        proxy_set_header X-Forwarded-For $remote_addr;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
EOF
sudo nginx -t
sudo nginx -s reload
sleep 1   # @cache
ss -lntp | grep -E ":443|:808[0-2]"
