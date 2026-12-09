POD=$(kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque -o jsonpath='{.items[0].metadata.name}')
POD_IP=$(kubectl get pod -n "$NS" "$POD" -o jsonpath='{.status.podIP}')
echo "== Avant la panne"
kubectl exec -n "$NS" client -- curl -s http://bibliotheque/pret
echo
echo "== Declencher une panne de preparation"
kubectl exec -n "$NS" client -- curl -s http://bibliotheque/panne
echo
attendre 8
echo "== L'EndpointSlice marque le Pod non pret"
kubectl get endpointslice -n "$NS" -l kubernetes.io/service-name=bibliotheque \
    -o jsonpath='{range .items[*].endpoints[*]}{.addresses[0]} ready={.conditions.ready}{"\n"}{end}'
kubectl exec -n "$NS" client -- curl -s -o /dev/null -w 'HTTP %{http_code}\n' http://bibliotheque/livres || true
echo "== Retour a la normale, par l'adresse du Pod"
kubectl exec -n "$NS" client -- curl -s "http://$POD_IP:8080/retour"
echo
attendre 8
kubectl get endpointslice -n "$NS" -l kubernetes.io/service-name=bibliotheque \
    -o jsonpath='{range .items[*].endpoints[*]}{.addresses[0]} ready={.conditions.ready}{"\n"}{end}'
