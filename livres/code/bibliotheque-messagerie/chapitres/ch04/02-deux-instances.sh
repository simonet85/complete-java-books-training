demarrer_notifications 8082
sleep 5 # @cache
grep "partitions assigned" notifications-8081.log | tail -1
grep "partitions assigned" notifications-8082.log | tail -1
