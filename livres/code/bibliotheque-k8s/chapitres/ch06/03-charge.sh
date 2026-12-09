echo "== Avant la charge"
kubectl get hpa -n "$NS"
echo "== Lancer six boucles de calcul dans un Pod"
kubectl run charge -n "$NS" --image=busybox:1.37 --restart=Never -- \
    sh -c 'for i in 1 2 3 4 5 6; do (while true; do wget -q -O /dev/null "http://bibliotheque.biblio.svc.cluster.local/travail?ms=250"; done) & done; wait'
echo "== Attendre que l'HPA reagisse"
for _ in $(seq 1 24); do
    N=$(kubectl get hpa -n "$NS" bibliotheque -o jsonpath='{.status.desiredReplicas}')
    [ "${N:-0}" -ge 3 ] && break
    sleep 5
done
for _ in $(seq 1 24); do
    N=$(kubectl get hpa -n "$NS" bibliotheque -o jsonpath='{.status.currentReplicas}')
    [ "${N:-0}" -ge 4 ] && break
    sleep 5
done
kubectl get hpa -n "$NS"
kubectl top pods -n "$NS" -l app.kubernetes.io/name=bibliotheque
kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque
echo "== Arreter la charge"
kubectl delete pod -n "$NS" charge --wait=false
