echo "== Les ressources demandees et les limites"
kubectl describe pod -n "$NS" -l app.kubernetes.io/name=bibliotheque | grep -A7 -E 'Limits:|Requests:'
echo "== Casser aussi la sonde de vivacite"
kubectl exec -n "$NS" client -- curl -s http://bibliotheque/panne-totale
echo
attendre 22
echo "== Le kubelet a redemarre le conteneur"
kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque
kubectl describe pod -n "$NS" -l app.kubernetes.io/name=bibliotheque | grep -E 'Restart Count:|Last State:|Reason:|Exit Code:'
