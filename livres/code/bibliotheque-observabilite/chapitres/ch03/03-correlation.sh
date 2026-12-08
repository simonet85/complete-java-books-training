curl -s -X POST localhost:8085/emprunts -H "Content-Type: application/json" \
    -H "traceparent: 00-4bf92f3577b34da6a3ce929d0e0e4736-00f067aa0ba902b7-01" \
    -d '{"isbn":"9782070408504","idMembre":2}' -w "\nHTTP %{http_code}\n"
sleep 1   # @cache
docker compose logs --no-log-prefix --tail 200 app | grep 4bf92f3577b34da6a3ce929d0e0e4736
