mkdir -p .sonar
if [ ! -s .sonar/token ]; then
    curl -sf -u admin:admin -X POST "$SONAR_URL/api/user_tokens/generate" \
        --data-urlencode "name=atelier-tome29" -o .sonar/token.json
    python -c "import json; open('.sonar/token','w').write(json.load(open('.sonar/token.json'))['token'])"
    rm -f .sonar/token.json
    echo "jeton d'analyse cree (conserve hors du depot)"
fi
DEBUT=$(date +%s)
mvnq clean test jacoco:report sonar:sonar \
    -Dsonar.projectKey=bibliotheque-qualite-avant \
    -Dsonar.projectName="Bibliotheque (avant)" \
    -Dsonar.host.url="$SONAR_URL" \
    -Dsonar.login="$(cat .sonar/token)" \
    -Dsonar.coverage.jacoco.xmlReportPaths=target/site/jacoco/jacoco.xml
python qualite/sonar.py attendre bibliotheque-qualite-avant --depuis "$DEBUT"
