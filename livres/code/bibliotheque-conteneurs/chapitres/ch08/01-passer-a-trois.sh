kubectl scale deployment/api -n bibliotheque --replicas=3
kubectl rollout status deployment/api -n bibliotheque
kubectl get pods -n bibliotheque -l app=api
