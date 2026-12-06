CATALOGUE_DONNEES=livres.csv nohup java -jar catalogue-1.0.jar > catalogue.log 2>&1 &
sleep 2
kill -9 $(pgrep java)
sleep 1
tail -1 catalogue.log
pgrep java || echo "plus aucun java"
