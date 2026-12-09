echo "== Activer l'autoscaling dans le chart"
"$HELM" upgrade bibliotheque "$CHART" -n "$NS" \
    --set autoscaling.enabled=true \
    --set autoscaling.minReplicas=1 \
    --set autoscaling.maxReplicas=4 \
    --set autoscaling.targetCPUUtilizationPercentage=60 \
    --wait --timeout 120s > /dev/null
echo "== Le premier etat, sans mesure"
kubectl get hpa -n "$NS"
echo "== Attendre une mesure de metrics-server"
for _ in $(seq 1 30); do
    M=$(kubectl get hpa -n "$NS" bibliotheque -o jsonpath='{.status.currentMetrics[0].resource.current.averageUtilization}' 2>/dev/null)
    [ -n "$M" ] && break
    sleep 3
done
kubectl get hpa -n "$NS"
kubectl describe hpa -n "$NS" bibliotheque | sed -n '/Metrics:/,/Events:/p'
