curl -s localhost:9090/api/v1/targets | python -c '
import sys, json
for t in json.load(sys.stdin)["data"]["activeTargets"]:
    print(t["labels"]["job"], t["scrapeUrl"], "->", t["health"])
'
docker compose exec -T prometheus promtool check rules /etc/prometheus/alertes.yml
