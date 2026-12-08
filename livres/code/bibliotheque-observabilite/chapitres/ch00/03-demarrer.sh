docker compose up -d --build
attendre_app   # @cache
docker compose ps --format "table {{.Service}}\t{{.Status}}"
