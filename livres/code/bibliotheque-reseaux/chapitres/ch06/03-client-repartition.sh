#@ client
for i in 1 2 3 4; do
    curl -sS http://catalogue.bibliotheque.test:8082/livres | sed -n 2p
done
curl -sS -H "X-Client: atelier" http://catalogue.bibliotheque.test:8082/entetes
