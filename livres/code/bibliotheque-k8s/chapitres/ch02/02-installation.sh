echo "== Creer le namespace"
kubectl create namespace "$NS"
echo "== Installer"
"$HELM" install bibliotheque "$CHART" -n "$NS" --wait
echo "== Etat de la release"
"$HELM" status bibliotheque -n "$NS" | sed -n '1,8p'
echo "== Les objets rendus"
"$HELM" get manifest bibliotheque -n "$NS" | grep '^kind:' | sort
echo "== Les pods"
kubectl get pods -n "$NS" -o wide
echo "== Le service"
preparer_client
kubectl exec -n "$NS" client -- curl -s http://bibliotheque/version
echo
