curl -s localhost:8085/livres/0000000000000 -w "\nHTTP %{http_code}\n" | tail -1
curl -s "localhost:8085/actuator/metrics/http.server.requests?tag=status:404" | json
