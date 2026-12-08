curl -s -X POST localhost:8085/actuator/loggers/org.hibernate.SQL \
    -H "Content-Type: application/json" -d '{"configuredLevel":"DEBUG"}' -w "HTTP %{http_code}\n"
curl -s localhost:8085/actuator/loggers/org.hibernate.SQL | json
curl -s localhost:8085/livres > /dev/null
sleep 1   # @cache
docker compose logs --no-log-prefix --tail 100 app | grep -i "select" | tail -2
curl -s -X POST localhost:8085/actuator/loggers/org.hibernate.SQL \
    -H "Content-Type: application/json" -d '{"configuredLevel":null}' -w "HTTP %{http_code}\n"
