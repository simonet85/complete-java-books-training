TRACE=22222222222222222222222222222222
curl -s -X POST localhost:8085/emprunts -H "Content-Type: application/json" \
    -H "traceparent: 00-$TRACE-2222222222222222-01" \
    -d '{"isbn":"9782253009689","idMembre":1}' -w "\nHTTP %{http_code}\n"
sleep 8   # @cache
curl -s "localhost:16686/api/traces/$TRACE" | python -c '
import sys, json
for t in json.load(sys.stdin)["data"]:
    print("trace", t["traceID"], ":", len(t["spans"]), "spans")
    for s in t["spans"]:
        print("  %-40s %7.1f ms" % (s["operationName"], s["duration"] / 1000))
'
