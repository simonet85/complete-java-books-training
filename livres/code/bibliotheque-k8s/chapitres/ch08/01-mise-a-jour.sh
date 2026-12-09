echo "== Trois repliques, un PDB et une nouvelle version"
"$HELM" upgrade bibliotheque "$CHART" -n "$NS" \
    --set replicaCount=3 \
    --set pdb.enabled=true \
    --set pdb.minAvailable=1 \
    --set config.version=1.1 \
    --wait --timeout 180s > /dev/null
kubectl rollout status -n "$NS" deploy/bibliotheque --timeout=120s
for _ in $(seq 1 30); do
    N=$(kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque --no-headers | wc -l)
    [ "$N" -eq 3 ] && break
    sleep 2
done
kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque -o wide
echo "== Le PDB protege au moins une replique"
kubectl get pdb -n "$NS"
echo "== Les requetes voient la nouvelle version"
for _ in 1 2 3 4 5; do
    kubectl exec -n "$NS" client -- curl -s http://bibliotheque/version
    echo
done
