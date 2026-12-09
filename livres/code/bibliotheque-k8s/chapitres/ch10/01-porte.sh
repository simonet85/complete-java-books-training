echo "== Installer la pile complete"
kubectl create namespace "$NS"
"$HELM" upgrade --install bibliotheque "$CHART" -n "$NS" \
    --set replicaCount=2 \
    --set ingress.enabled=true \
    --set ingress.host=bibliotheque.test \
    --set autoscaling.enabled=true \
    --set autoscaling.minReplicas=2 \
    --set autoscaling.maxReplicas=4 \
    --set pdb.enabled=true \
    --set job.enabled=true \
    --wait --timeout 240s > /dev/null
preparer_client
kubectl wait -n "$NS" --for=condition=complete job/bibliotheque-export --timeout=120s > /dev/null
echo "== Attendre une mesure pour l'HPA"
for _ in $(seq 1 30); do
    M=$(kubectl get hpa -n "$NS" bibliotheque -o jsonpath='{.status.currentMetrics[0].resource.current.averageUtilization}' 2>/dev/null)
    [ -n "$M" ] && break
    sleep 3
done
attendre_reponse --header 'Host: bibliotheque.test' \
    http://ingress-nginx-controller.ingress-nginx.svc.cluster.local/livres

echo "== La porte de verification"
ok=0
verifier() {
    local libelle="$1"
    shift
    if "$@" > /tmp/biblio-check.log 2>&1; then
        echo "$libelle : ok"
        ok=$((ok + 1))
    else
        echo "$libelle : ECHEC"
        cat /tmp/biblio-check.log
    fi
}

verifier "1. release et deux pods prets" bash -c \
    '[ "$(kubectl get deploy -n biblio bibliotheque -o jsonpath="{.status.readyReplicas}")" -ge 2 ]'
verifier "2. ingress 200" bash -c \
    '[ "$(kubectl exec -n biblio client -- curl -s -o /dev/null -w "%{http_code}" --header "Host: bibliotheque.test" http://ingress-nginx-controller.ingress-nginx.svc.cluster.local/livres)" = "200" ]'
verifier "3. RBAC refuse les secrets" bash -c \
    '[ "$(kubectl auth can-i list secrets -n biblio --as=system:serviceaccount:biblio:bibliotheque)" = "no" ]'
verifier "4. HPA avec une mesure" bash -c \
    '[ -n "$(kubectl get hpa -n biblio bibliotheque -o jsonpath="{.status.currentMetrics[0].resource.current.averageUtilization}")" ]'
verifier "5. Job d'export termine" bash -c \
    '[ "$(kubectl get job -n biblio bibliotheque-export -o jsonpath="{.status.succeeded}")" = "1" ]'

echo "== Le test Helm"
"$HELM" test bibliotheque -n "$NS" --logs > /tmp/biblio-helm-test.log 2>&1 || true
cat /tmp/biblio-helm-test.log
verifier "6. test Helm reussi" grep -q "Phase: *Succeeded" /tmp/biblio-helm-test.log

echo "porte : $ok/6"
