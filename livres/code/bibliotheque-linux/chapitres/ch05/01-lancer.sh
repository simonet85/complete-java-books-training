CATALOGUE_DONNEES=livres.csv nohup java -jar catalogue-1.0.jar > catalogue.log 2>&1 &
sleep 2
cat catalogue.log
curl -s localhost:8080/sante
