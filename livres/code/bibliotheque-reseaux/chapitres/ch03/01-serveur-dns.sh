sudo tee /etc/dnsmasq-bibliotheque.conf > /dev/null <<'EOF'
# Le DNS de l'atelier : le nom de la bibliothèque, et tout le reste confié au DNS de Docker.
port=53
no-resolv
server=127.0.0.11
host-record=catalogue.bibliotheque.test,172.30.0.10
cname=www.bibliotheque.test,catalogue.bibliotheque.test
EOF
sudo dnsmasq --conf-file=/etc/dnsmasq-bibliotheque.conf
timeout 10 sh -c 'until ss -lnut | grep -q ":53 "; do sleep 0.2; done'   # @cache
dig @127.0.0.1 catalogue.bibliotheque.test A +short
dig @127.0.0.1 www.bibliotheque.test A +short
dig @127.0.0.1 inconnu.bibliotheque.test A +noall +comments
