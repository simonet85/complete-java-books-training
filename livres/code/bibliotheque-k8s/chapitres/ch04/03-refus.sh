SA=system:serviceaccount:"$NS":bibliotheque
echo "== Une action autorisee : lister les pods"
kubectl get pods -n "$NS" --as="$SA"
echo "== Une action refusee : lire les secrets"
kubectl get secrets -n "$NS" --as="$SA" 2>&1 || true
echo "== Une action refusee : supprimer un pod"
POD=$(kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque -o jsonpath='{.items[0].metadata.name}')
kubectl delete pod -n "$NS" "$POD" --as="$SA" 2>&1 || true
