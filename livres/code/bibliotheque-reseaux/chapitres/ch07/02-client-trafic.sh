#@ client
curl -sS http://catalogue.bibliotheque.test:8080/sante
curl -sS http://catalogue.bibliotheque.test:8080/livres | head -2
nc -zv catalogue.bibliotheque.test 8080
