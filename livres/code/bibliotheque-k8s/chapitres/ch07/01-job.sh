echo "== Activer le Job d'export dans le chart"
"$HELM" upgrade bibliotheque "$CHART" -n "$NS" \
    --set job.enabled=true \
    --wait --timeout 120s > /dev/null
echo "== Le Job"
kubectl get job -n "$NS"
echo "== Attendre la fin"
kubectl wait -n "$NS" --for=condition=complete job/bibliotheque-export --timeout=120s
kubectl get job -n "$NS" bibliotheque-export
echo "== Le journal du Pod"
kubectl logs -n "$NS" job/bibliotheque-export
