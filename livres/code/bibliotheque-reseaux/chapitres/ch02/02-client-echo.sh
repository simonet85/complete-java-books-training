#@ client
java -cp outils-reseau.jar ClientEcho 172.30.0.10 9000 bonjour
java -cp outils-reseau.jar ClientEcho serveur 9000 "un livre, deux lecteurs"
nc -zv 172.30.0.10 9000
ss -tan | grep 9000 | head -4 || true
