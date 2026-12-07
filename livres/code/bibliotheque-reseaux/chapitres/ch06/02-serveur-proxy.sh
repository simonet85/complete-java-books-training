sudo tee -a /etc/nginx/sites-enabled/bibliotheque.conf > /dev/null <<'EOF'

upstream catalogue {
    server 127.0.0.1:8080;
    server 127.0.0.1:8081;
}

server {
    listen 8082;
    server_name _;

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
ss -lntp | grep 8082
for i in 1 2 3 4; do curl -sS http://127.0.0.1:8082/livres | sed -n 2p; done
