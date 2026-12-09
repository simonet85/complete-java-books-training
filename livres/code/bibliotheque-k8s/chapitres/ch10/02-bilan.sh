echo "== La release"
"$HELM" list -n "$NS"
"$HELM" history bibliotheque -n "$NS" | tail -n 4
echo "== Les objets de la pile"
kubectl get all -n "$NS"
echo "== Les objets avances"
kubectl get ingress,hpa,pdb,job -n "$NS"
echo "== Ce que voit l'utilisateur"
kubectl exec -n "$NS" client -- curl -s \
    --header 'Host: bibliotheque.test' \
    http://ingress-nginx-controller.ingress-nginx.svc.cluster.local/version
echo
