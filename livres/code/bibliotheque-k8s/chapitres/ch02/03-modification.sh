echo "== Passer a deux repliques"
"$HELM" upgrade bibliotheque "$CHART" -n "$NS" --set replicaCount=2 --wait
kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque
echo "== L'historique"
"$HELM" history bibliotheque -n "$NS"
echo "== Revenir a la revision 1"
"$HELM" rollback bibliotheque 1 -n "$NS" --wait
"$HELM" history bibliotheque -n "$NS"
kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque
