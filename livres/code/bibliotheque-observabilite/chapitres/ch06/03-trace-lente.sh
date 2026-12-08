TRACE=44444444444444444444444444444444
curl -s -o /dev/null -w "HTTP %{http_code}\n" -X POST localhost:8085/emprunts \
    -H "Content-Type: application/json" \
    -H "traceparent: 00-$TRACE-4444444444444444-01" \
    -d '{"isbn":"9780000000004","idMembre":3}'
sleep 8   # @cache
curl -s "localhost:16686/api/traces/$TRACE" | python -c '
import sys, json
for t in json.load(sys.stdin)["data"]:
    for s in t["spans"]:
        print("  %-40s %7.1f ms" % (s["operationName"], s["duration"] / 1000))
'
