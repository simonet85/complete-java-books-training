arreter 8082
arreter 8081
kafka consumer-groups --group notifications --topic bibliotheque.emprunts --reset-offsets --to-earliest --execute
demarrer_notifications 8081
sleep 3 # @cache
curl -s localhost:8081/notifications
