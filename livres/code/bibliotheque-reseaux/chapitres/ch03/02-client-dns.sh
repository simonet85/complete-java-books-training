#@ client
dig @172.30.0.10 catalogue.bibliotheque.test A +short
sudo cp /etc/resolv.conf /etc/resolv.conf.docker
sudo sh -c 'printf "nameserver 172.30.0.10\noptions edns0\n" > /etc/resolv.conf'
cat /etc/resolv.conf
getent hosts catalogue.bibliotheque.test
getent hosts serveur
java -cp outils-reseau.jar Resolveur catalogue.bibliotheque.test www.bibliotheque.test
