export SPRING_PROFILES_ACTIVE=prod # @cache
export SPRING_DATASOURCE_URL=jdbc:oracle:thin:@localhost:1523/XEPDB1 # @cache
export SPRING_DATASOURCE_USERNAME=bibliotheque SPRING_DATASOURCE_PASSWORD=bibliotheque # @cache
java -jar target/bibliotheque-spring-0.0.1-SNAPSHOT.jar > prod.log 2>&1 & # @cache
attendre_prete # @cache
curl -s -w "\n" localhost:8080/actuator/health
curl -s -o /dev/null -w "metrics : %{http_code}\n" localhost:8080/actuator/metrics
tuer_port_8080 # @cache
