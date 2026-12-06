export SPRING_PROFILES_ACTIVE=prod
export SPRING_DATASOURCE_URL=jdbc:oracle:thin:@localhost:1523/XEPDB1
export SPRING_DATASOURCE_USERNAME=bibliotheque SPRING_DATASOURCE_PASSWORD=bibliotheque
java -jar target/bibliotheque-spring-0.0.1-SNAPSHOT.jar > prod.log 2>&1 &
attendre_prete # @cache
grep -E "profile is active|Started" prod.log
curl -s -w "\n" localhost:8080/livres
curl -s -o /dev/null -w "%{http_code}\n" -X POST localhost:8080/livres -H "Content-Type: application/json" \
     -d '{"isbn": "9782070368228", "titre": "La Peste", "auteur": "Albert Camus", "genre": "roman", "annee": 1947}'
curl -s -o /dev/null -w "shutdown : %{http_code}\n" -X POST localhost:8080/actuator/shutdown
