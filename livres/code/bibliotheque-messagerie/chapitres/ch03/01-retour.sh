curl -s -o /dev/null -w "%{http_code}\n" -X POST localhost:8080/emprunts/1/retour
sleep 2 # @cache
grep "envoyé" bibliotheque.log
