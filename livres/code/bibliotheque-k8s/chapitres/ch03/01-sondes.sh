echo "== Les trois sondes du Deployment"
kubectl get deploy bibliotheque -n "$NS" -o yaml | grep -A6 -E 'startupProbe:|readinessProbe:|livenessProbe:'
echo "== Ce que le Pod expose"
kubectl describe pod -n "$NS" -l app.kubernetes.io/name=bibliotheque | grep -E 'Ready:|Restart Count:|Startup:|Liveness:|Readiness:'
echo "== L'adresse du Pod dans le Service"
kubectl get endpointslice -n "$NS" -l kubernetes.io/service-name=bibliotheque -o wide
