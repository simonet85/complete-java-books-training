kubectl rollout status deployment/oracle -n bibliotheque --timeout=10m
attendre_url localhost:30080/q/health/ready # @cache
kubectl get pods -n bibliotheque
curl -s localhost:30080/livres; echo
