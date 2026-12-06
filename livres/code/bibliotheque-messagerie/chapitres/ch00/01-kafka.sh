docker compose up -d --wait kafka
docker compose ps --format "table {{.Service}}\t{{.Image}}\t{{.Status}}\t{{.Ports}}"
kafka topics --version
