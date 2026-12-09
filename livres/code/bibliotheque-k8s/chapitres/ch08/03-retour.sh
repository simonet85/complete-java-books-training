echo "== L'historique avant le retour"
"$HELM" history bibliotheque -n "$NS"
echo "== Revenir a la revision 1"
"$HELM" rollback bibliotheque 1 -n "$NS" --wait
kubectl rollout status -n "$NS" deploy/bibliotheque --timeout=120s
for _ in $(seq 1 30); do
    N=$(kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque --no-headers | wc -l)
    [ "$N" -eq 1 ] && break
    sleep 2
done
kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque -o wide
echo "== La version repondue"
for _ in 1 2 3; do
    kubectl exec -n "$NS" client -- curl -s http://bibliotheque/version
    echo
done
kubectl get pdb -n "$NS" 2>&1 || true
