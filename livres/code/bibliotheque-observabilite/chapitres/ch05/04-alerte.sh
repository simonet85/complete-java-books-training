for i in $(seq 1 12); do
    curl -s -o /dev/null -X POST localhost:8085/emprunts -H "Content-Type: application/json" \
        -d '{"isbn":"9782070360024","idMembre":1}'
done
sleep 25   # @cache
curl -s localhost:9090/api/v1/alerts | python -c '
import sys, json
for a in json.load(sys.stdin)["data"]["alerts"]:
    print(a["labels"]["alertname"], "->", a["state"], "|", a["annotations"]["resume"])
'
