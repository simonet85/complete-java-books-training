# Repart de zéro : plus d'application lancée, plus de base de développement (compose.yaml),
# plus de conteneur de test oublié. L'image Oracle reste.
curl -s -X POST localhost:8080/actuator/shutdown > /dev/null 2>&1 || true
docker compose down > /dev/null 2>&1 || true
docker ps -aq --filter label=org.testcontainers=true | xargs -r docker rm -f > /dev/null 2>&1 || true
rm -rf atelier journal.log
true
