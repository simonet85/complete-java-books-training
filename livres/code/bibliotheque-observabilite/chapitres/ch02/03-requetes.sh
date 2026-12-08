curl -s "localhost:8085/livres?titre=mis" > /dev/null
curl -s localhost:8085/livres/0000000000000 -w "\nHTTP %{http_code}\n" | tail -1
curl -s localhost:8085/actuator/metrics/http.server.requests | json
