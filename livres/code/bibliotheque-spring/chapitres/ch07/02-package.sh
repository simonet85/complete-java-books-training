./mvnw -q package -DskipTests
ls -lh target/*.jar | awk '{print $5, $9}'
unzip -l target/bibliotheque-spring-0.0.1-SNAPSHOT.jar | grep -E "BOOT-INF/lib/(ojdbc|spring-boot-docker|tomcat-embed-core)"
