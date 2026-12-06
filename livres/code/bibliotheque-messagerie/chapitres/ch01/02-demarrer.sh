docker compose up -d --wait 2>&1 | grep -E "Healthy|Running"
demarrer_bibliotheque --bibliotheque.aujourdhui=2026-12-01
grep -E "skipping startup|Started" bibliotheque.log
