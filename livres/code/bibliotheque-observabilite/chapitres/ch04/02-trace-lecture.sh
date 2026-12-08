TRACE=11111111111111111111111111111111
curl -s localhost:8085/livres/9782070360024 \
    -H "traceparent: 00-$TRACE-1111111111111111-01" -o /dev/null -w "HTTP %{http_code}\n"
sleep 8   # @cache
curl -s "localhost:16686/api/traces/$TRACE" | python -c '
import sys, json
donnees = json.load(sys.stdin)["data"]
for t in donnees:
    print("trace", t["traceID"], ":", len(t["spans"]), "spans")
    for s in t["spans"]:
        print("  %-40s %7.1f ms" % (s["operationName"], s["duration"] / 1000))
'
