sudo tee /etc/nginx/sites-enabled/bibliotheque.conf > /dev/null <<'EOF'
server {
    listen 443 ssl http2;
    server_name catalogue.bibliotheque.test;

    ssl_certificate     /etc/nginx/tls/serveur.crt;
    ssl_certificate_key /etc/nginx/tls/serveur.key;

    location / {
        proxy_pass http://127.0.0.1:8080;
    }
}
EOF
sudo nginx -t
sudo nginx
sleep 1   # @cache
ss -lntp | grep 443
curl -sS --cacert /etc/nginx/tls/ca.crt \
    --resolve catalogue.bibliotheque.test:443:127.0.0.1 \
    https://catalogue.bibliotheque.test/sante
