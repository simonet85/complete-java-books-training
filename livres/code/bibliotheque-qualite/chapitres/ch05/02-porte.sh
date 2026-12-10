python qualite/sonar.py porte-assurer --nom "Bibliotheque atelier" --projet bibliotheque-qualite-avant
DEBUT=$(date +%s)
mvnq sonar:sonar \
    -Dsonar.projectKey=bibliotheque-qualite-avant \
    -Dsonar.host.url="$SONAR_URL" \
    -Dsonar.login="$(cat .sonar/token)" \
    -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
python qualite/sonar.py attendre bibliotheque-qualite-avant --depuis "$DEBUT"
python qualite/sonar.py porte bibliotheque-qualite-avant
