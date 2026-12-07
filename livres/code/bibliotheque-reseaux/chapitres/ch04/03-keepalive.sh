#@ client
curl -sv -o /dev/null http://catalogue.bibliotheque.test:8080/sante http://catalogue.bibliotheque.test:8080/livres 2>&1 | grep -E "Connected|Re-using|GET|HTTP/"
