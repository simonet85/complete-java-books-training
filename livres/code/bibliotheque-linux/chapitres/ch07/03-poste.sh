#@ poste
getent hosts serveur
ping -c 2 serveur | tail -2
curl -s http://serveur:8080/sante
