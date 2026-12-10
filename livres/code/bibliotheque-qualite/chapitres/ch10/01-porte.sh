DEBUT=$(date +%s)
mvnq clean test jacoco:report sonar:sonar \
    -Dsonar.projectKey=bibliotheque-qualite \
    -Dsonar.projectName="Bibliotheque (propre)" \
    -Dsonar.host.url="$SONAR_URL" \
    -Dsonar.login="$(cat .sonar/token)" \
    -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml \
    -Dsonar.exclusions='**/avant/**'
python qualite/sonar.py attendre bibliotheque-qualite --depuis "$DEBUT"
python qualite/sonar.py porte-assurer --nom "Bibliotheque atelier" --projet bibliotheque-qualite
DEBUT=$(date +%s)
mvnq sonar:sonar \
    -Dsonar.projectKey=bibliotheque-qualite \
    -Dsonar.host.url="$SONAR_URL" \
    -Dsonar.login="$(cat .sonar/token)" \
    -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml \
    -Dsonar.exclusions='**/avant/**'
python qualite/sonar.py attendre bibliotheque-qualite --depuis "$DEBUT"
python qualite/sonar.py porte bibliotheque-qualite --exiger OK
