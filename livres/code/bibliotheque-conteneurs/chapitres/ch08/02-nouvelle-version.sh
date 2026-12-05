docker build -q --build-arg VERSION=1.1 -t bibliotheque-api:1.1 api
kubectl set image deployment/api -n bibliotheque api=bibliotheque-api:1.1
kubectl rollout status deployment/api -n bibliotheque
