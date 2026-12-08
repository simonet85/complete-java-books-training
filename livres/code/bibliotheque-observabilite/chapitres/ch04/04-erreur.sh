TRACE=33333333333333333333333333333333
curl -s -X POST localhost:8085/emprunts -H "Content-Type: application/json" \
    -H "traceparent: 00-$TRACE-3333333333333333-01" \
    -d '{"isbn":"0000000000000","idMembre":1}' -w "\nHTTP %{http_code}\n" | tail -1
sleep 8   # @cache
curl -s "localhost:16686/api/traces/$TRACE" | python -c '
import sys, json
for t in json.load(sys.stdin)["data"]:
    for s in t["spans"]:
        tags = {tag["key"]: tag["value"] for tag in s["tags"]}
        print("%-30s error=%s" % (s["operationName"], tags.get("error", "non")))
'
