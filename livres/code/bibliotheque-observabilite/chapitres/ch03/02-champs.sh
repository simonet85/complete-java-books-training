docker compose logs --no-log-prefix --tail 200 app | python -c '
import sys, json
for ligne in sys.stdin:
    try:
        e = json.loads(ligne)
    except ValueError:
        continue
    if e.get("logger_name", "").startswith("fr.exemple"):
        print(e.get("@timestamp", "")[:23], e.get("level"), "|", e.get("message"),
              "| traceId", e.get("traceId", "-"))
' | tail -4
