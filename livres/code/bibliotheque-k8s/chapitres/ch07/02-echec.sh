echo "== Un Job qui echoue volontairement"
kubectl delete job -n "$NS" echec --ignore-not-found > /dev/null
kubectl apply -n "$NS" -f k8s/echec-job.yaml
kubectl wait -n "$NS" --for=condition=failed job/echec --timeout=120s
echo "== Le Job et ses deux tentatives"
kubectl get job,pods -n "$NS" -l job=echec
echo "== Le journal de la derniere tentative"
POD=$(kubectl get pods -n "$NS" -l job=echec --sort-by=.metadata.creationTimestamp \
    -o jsonpath='{.items[-1].metadata.name}')
kubectl logs -n "$NS" "$POD"
