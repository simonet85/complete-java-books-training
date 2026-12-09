echo "== Changer la version dans la ConfigMap"
"$HELM" upgrade bibliotheque "$CHART" -n "$NS" \
    --set config.version=2.0 \
    --set 'config.message=catalogue de la bibliotheque\, edition 2' \
    --wait --timeout 120s > /dev/null
kubectl get configmap -n "$NS" bibliotheque-config -o yaml | sed -n '1,20p'
echo "== Les pods ont suivi le changement"
for _ in $(seq 1 30); do
    N=$(kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque --no-headers | wc -l)
    [ "$N" -eq 1 ] && break
    sleep 2
done
kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque
kubectl exec -n "$NS" client -- curl -s http://bibliotheque/version
echo
echo "== L'annotation qui a declenche le rollout"
kubectl get deploy -n "$NS" bibliotheque -o jsonpath='{.spec.template.metadata.annotations}'
echo
