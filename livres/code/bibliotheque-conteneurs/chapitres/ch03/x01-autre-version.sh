docker run -d --name bibliotheque-api-test --network bibliotheque -p 8081:8080 \
  -e QUARKUS_DATASOURCE_JDBC_URL=jdbc:oracle:thin:@//bibliotheque-oracle:1521/XEPDB1 \
  -e QUARKUS_DATASOURCE_USERNAME=bibliotheque -e QUARKUS_DATASOURCE_PASSWORD=bibliotheque \
  -e BIBLIOTHEQUE_VERSION=1.0-essai \
  bibliotheque-api:1.0 > /dev/null
attendre_url localhost:8081/version # @cache
curl -s localhost:8081/version; echo
docker rm -f bibliotheque-api-test > /dev/null # @cache
