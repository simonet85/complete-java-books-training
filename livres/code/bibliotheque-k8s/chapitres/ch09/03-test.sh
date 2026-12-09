echo "== Le test du chart, apres le deploiement"
"$HELM" test bibliotheque -n "$NS" --logs
echo "== Le Pod de test reste consultable dans le namespace"
kubectl get pods -n "$NS"
