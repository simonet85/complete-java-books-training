docker compose ps otel-collector jaeger --format "table {{.Service}}\t{{.Status}}"
curl -s localhost:16686/api/services | json
