curl -s "localhost:8085/livres?titre=mis" > /dev/null
curl -s -o /dev/null -w "HTTP %{http_code}\n" localhost:8085/livres/0000000000000
curl -s localhost:8085/actuator/metrics/http.server.requests | json
