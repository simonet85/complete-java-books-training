kubectl rollout status deployment/oracle -n bibliotheque --timeout=10m
kubectl rollout status deployment/api -n bibliotheque --timeout=10m
kubectl get pods,pvc -n bibliotheque
