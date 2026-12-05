kubectl create namespace bibliotheque
kubectl apply -n bibliotheque -f k8s/06-services/secret.yaml -f k8s/06-services/oracle.yaml
