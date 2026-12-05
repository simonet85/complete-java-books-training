kubectl apply -n bibliotheque -f k8s/05-premiers-pas/oracle-deployment.yaml
sleep 5 # @cache
kubectl get deployments,replicasets,pods -n bibliotheque
