api /demo/planification | python -c "import json, sys; d = json.load(sys.stdin); print('retards =', d['retards']); print('refus =', d['refus']); print('tâche exécutée =', d['executions'] > 0)"
