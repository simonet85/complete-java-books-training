if PYTHONIOENCODING=utf-8 python outils/verifier_budget.py --p95-max 1; then
    code=0
else
    code=$?
fi
echo "code de sortie=$code"
