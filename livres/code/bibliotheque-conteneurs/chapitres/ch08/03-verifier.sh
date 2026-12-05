for i in 1 2 3; do curl -s localhost:30080/version; echo; done
kubectl rollout history deployment/api -n bibliotheque
