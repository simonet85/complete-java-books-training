curl -s -o /dev/null -w "%{http_code}\n" -X POST localhost:8080/emprunts \
     -H "Content-Type: application/json" -d '{"isbn": "9782070360024", "idMembre": 1}'
sleep 2 # @cache
grep -E "audit|accusé|journal" bibliotheque.log
