# Repart de zéro : plus d'application lancée, plus de conteneurs (Oracle, Kafka et leurs données),
# plus de conteneur de test oublié. Les images restent.
for port in 8080 8081 8082; do
    curl -s -X POST localhost:$port/actuator/shutdown > /dev/null 2>&1 || true
done
sleep 5
docker compose down > /dev/null 2>&1 || true
docker ps -aq --filter label=org.testcontainers=true | xargs -r docker rm -f > /dev/null 2>&1 || true
rm -f *.log
true
