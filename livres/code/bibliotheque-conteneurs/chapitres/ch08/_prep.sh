docker image rm bibliotheque-api:1.1 > /dev/null 2>&1 || true # @cache
kubectl apply -k k8s/final > /dev/null # @cache
kubectl rollout status deployment/oracle -n bibliotheque --timeout=10m > /dev/null # @cache
kubectl rollout status deployment/api -n bibliotheque --timeout=10m > /dev/null # @cache
attendre_url localhost:30080/q/health/ready # @cache
