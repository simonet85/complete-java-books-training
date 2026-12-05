kubectl delete pod -n bibliotheque -l app=oracle
sleep 20 # @cache
kubectl get pods -n bibliotheque
kubectl get events -n bibliotheque --sort-by=.lastTimestamp --field-selector reason=Unhealthy \
  -o custom-columns=POD:.involvedObject.name,MESSAGE:.message | tail -n 2
