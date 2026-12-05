attendre_url localhost:8080/q/health/ready # @cache
docker compose ps --format 'table {{.Service}}\t{{.Status}}\t{{.Ports}}'
