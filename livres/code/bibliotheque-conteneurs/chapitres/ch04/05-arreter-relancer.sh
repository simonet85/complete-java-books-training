docker compose down
docker compose up -d
attendre_url localhost:8080/q/health/ready # @cache
curl -s localhost:8080/livres; echo
