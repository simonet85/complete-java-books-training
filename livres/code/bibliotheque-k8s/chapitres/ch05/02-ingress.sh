echo "== Activer l'Ingress dans le chart"
"$HELM" upgrade bibliotheque "$CHART" -n "$NS" \
    --set ingress.enabled=true \
    --set ingress.host=bibliotheque.test \
    --wait --timeout 120s > /dev/null
echo "== L'objet Ingress"
kubectl get ingress -n "$NS"
kubectl describe ingress -n "$NS" bibliotheque | sed -n '1,30p'
echo "== La requete avec le bon Host"
attendre_reponse --header 'Host: bibliotheque.test' \
    http://ingress-nginx-controller.ingress-nginx.svc.cluster.local/livres
kubectl exec -n "$NS" client -- curl -s \
    --header 'Host: bibliotheque.test' \
    http://ingress-nginx-controller.ingress-nginx.svc.cluster.local/livres
echo
echo "== Sans le Host, le controleur ne sait pas ou aller"
kubectl exec -n "$NS" client -- curl -s -o /dev/null \
    -w 'HTTP %{http_code}\n' \
    http://ingress-nginx-controller.ingress-nginx.svc.cluster.local/livres
