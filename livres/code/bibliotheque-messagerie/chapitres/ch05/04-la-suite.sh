curl -s -o /dev/null -w "%{http_code}\n" -X POST localhost:8080/emprunts \
     -H "Content-Type: application/json" -d '{"isbn": "9782253004226", "idMembre": 3}'
sleep 3 # @cache
grep "Notificateur" notifications-8081.log | tail -1
