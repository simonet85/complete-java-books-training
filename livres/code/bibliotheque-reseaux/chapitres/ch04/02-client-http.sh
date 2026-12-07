#@ client
curl -sS http://catalogue.bibliotheque.test:8080/sante
curl -sS -D - -o /dev/null http://catalogue.bibliotheque.test:8080/livres
curl -sS http://catalogue.bibliotheque.test:8080/livres | head -3
curl -sS -o /dev/null -w "%{http_code}\n" http://catalogue.bibliotheque.test:8080/inconnu
