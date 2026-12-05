docker run -d --name bibliotheque-api --network bibliotheque -p 8080:8080 \
  -e QUARKUS_DATASOURCE_JDBC_URL=jdbc:oracle:thin:@//bibliotheque-oracle:1521/XEPDB1 \
  -e QUARKUS_DATASOURCE_USERNAME=bibliotheque \
  -e QUARKUS_DATASOURCE_PASSWORD=bibliotheque \
  bibliotheque-api:1.0
attendre_url localhost:8080/q/health/ready # @cache
docker logs bibliotheque-api 2>&1 | grep "io.quarkus" | cut -c1-150
