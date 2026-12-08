demo http 8096 > journal-http.log 2>&1 &
PID=$!
trap 'kill "$PID" 2>/dev/null || true' EXIT
for _ in $(seq 1 60); do
    curl -s -o /dev/null http://127.0.0.1:8096/livres && break
    sleep 0.5
done

echo "== catalogue =="
curl -s http://127.0.0.1:8096/livres | jolie
echo "== inscription =="
curl -s -X POST http://127.0.0.1:8096/adherents -H "Content-Type: application/json" \
    -d '{"id":"A-001","nom":"Alice Martin","email":"alice@exemple.fr","formule":"STANDARD"}' | jolie
curl -s -X POST http://127.0.0.1:8096/adherents -H "Content-Type: application/json" \
    -d '{"id":"A-002","nom":"Bob Diallo","email":"bob@exemple.fr","formule":"ETUDIANT"}' > /dev/null
echo "== emprunt =="
curl -s -X POST http://127.0.0.1:8096/emprunts -H "Content-Type: application/json" \
    -d '{"isbn":"9782123456789","adherent":"A-001"}' | jolie
echo "== disponibilité =="
curl -s http://127.0.0.1:8096/livres/9782123456789/disponibilite | jolie
echo "== second emprunt refusé =="
curl -s -w '\nHTTP %{http_code}\n' -X POST http://127.0.0.1:8096/emprunts \
    -H "Content-Type: application/json" \
    -d '{"isbn":"9782123456789","adherent":"A-002"}'
echo "== pénalités au 2026-12-29 =="
curl -s "http://127.0.0.1:8096/adherents/A-001/penalites?date=2026-12-29" | jolie

kill "$PID" 2>/dev/null || true
wait "$PID" 2>/dev/null || true
trap - EXIT
