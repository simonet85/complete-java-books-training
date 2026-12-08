curl -s localhost:8085/livres > /dev/null
curl -s localhost:8085/actuator/metrics/http.server.requests | json
