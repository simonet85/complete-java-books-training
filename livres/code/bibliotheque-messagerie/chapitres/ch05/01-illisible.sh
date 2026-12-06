printf 'pas du json\n' | kafka console-producer --topic bibliotheque.emprunts
sleep 5 # @cache
grep "vers bibliotheque.emprunts.erreurs" notifications-8081.log
