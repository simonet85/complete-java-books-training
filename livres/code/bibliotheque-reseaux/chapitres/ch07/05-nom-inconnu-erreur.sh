#@ client
dig inconnu.bibliotheque.test A +noall +comments | grep -i status
curl -sS http://inconnu.bibliotheque.test:8080/livres
