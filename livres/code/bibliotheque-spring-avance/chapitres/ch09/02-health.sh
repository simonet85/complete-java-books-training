api /actuator/health | python -c "import json, sys; print('statut =', json.load(sys.stdin)['status'])"
