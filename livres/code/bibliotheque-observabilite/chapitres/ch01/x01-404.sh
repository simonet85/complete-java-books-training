curl -s -o /dev/null -w "HTTP %{http_code}\n" localhost:8085/livres/0000000000000
curl -s "localhost:8085/actuator/metrics/http.server.requests?tag=status:404" | json
