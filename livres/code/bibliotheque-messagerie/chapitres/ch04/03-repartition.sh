curl -s -o /dev/null -X POST localhost:8080/membres -H "Content-Type: application/json" \
     -d '{"nom": "Fatou Diallo", "email": "fatou@exemple.fr"}'
for demande in '"9782253096337", "idMembre": 2' '"9782070408504", "idMembre": 3' '"9782253009689", "idMembre": 1'; do
  curl -s -o /dev/null -X POST localhost:8080/emprunts -H "Content-Type: application/json" -d "{\"isbn\": $demande}"
done
sleep 3 # @cache
echo "--- 8081"; grep "Notificateur" notifications-8081.log | tail -n +3
echo "--- 8082"; grep "Notificateur" notifications-8082.log
