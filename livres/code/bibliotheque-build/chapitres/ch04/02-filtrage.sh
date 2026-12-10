titre "Ressource source avec les marqueurs Maven"
cat cli/src/main/resources/build.properties

titre "Ressource filtrée dans target/classes"
mvn -B -q -pl cli process-resources
cat cli/target/classes/build.properties
