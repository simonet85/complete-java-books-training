export BIBLIOTHEQUE_RAPPELS_CRON="*/30 * * * * *"
demarrer_bibliotheque --bibliotheque.aujourdhui=2026-12-01
demarrer_notifications 8081
sleep 35 # @cache
grep "rappels planifiés" bibliotheque.log | head -2
grep "rappel :" notifications-8081.log | head -2
