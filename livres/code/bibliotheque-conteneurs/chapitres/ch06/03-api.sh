kubectl apply -n bibliotheque -f k8s/06-services/api-config.yaml -f k8s/06-services/api.yaml
kubectl rollout status deployment/api -n bibliotheque
attendre_url localhost:30080/q/health/ready # @cache
kubectl get pods -n bibliotheque
