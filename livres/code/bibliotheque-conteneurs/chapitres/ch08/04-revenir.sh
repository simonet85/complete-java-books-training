kubectl rollout undo deployment/api -n bibliotheque
kubectl rollout status deployment/api -n bibliotheque
attendre_url localhost:30080/q/health/ready # @cache
for i in 1 2 3; do curl -s localhost:30080/version; echo; done
