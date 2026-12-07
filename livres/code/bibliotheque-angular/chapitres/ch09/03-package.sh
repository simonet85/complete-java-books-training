cd api
./mvnw -B -q -DskipTests package
ls -lh target/*.jar | awk '{print $5, $9}'
