./scripts/verifier.sh && echo "tout va bien"
./scripts/verifier.sh http://localhost:9999/sante || echo "alerte : le catalogue ne répond pas"
