J=$(jeton awa)
curl -s -i -H "Authorization: Bearer ${J}x" localhost:8090/livres | head -n 12
