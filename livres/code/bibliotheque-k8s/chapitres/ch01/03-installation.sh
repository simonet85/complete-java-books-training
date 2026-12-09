echo "== Le namespace"
kubectl create namespace "$NS"
echo "== Installer le chart"
"$HELM" install bibliotheque "$CHART" -n "$NS" --wait
echo "== Les objets de la release"
kubectl get all -n "$NS"
echo "== La release Helm"
"$HELM" list -n "$NS"
echo "== Le service repond dans le cluster"
preparer_client
kubectl exec -n "$NS" client -- curl -s http://bibliotheque/version
echo
kubectl exec -n "$NS" client -- curl -s http://bibliotheque/livres
echo
