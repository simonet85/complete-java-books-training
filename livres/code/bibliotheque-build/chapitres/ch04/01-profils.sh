titre "Profil par défaut"
mvn -B -q -pl cli -am clean package -DskipTests
java -jar cli/target/bibliotheque-cli-1.0.0.jar | sed -n '2p'

titre "Profil prod"
mvn -B -q -pl cli -am clean package -DskipTests -Pprod
java -jar cli/target/bibliotheque-cli-1.0.0.jar | sed -n '2p'
