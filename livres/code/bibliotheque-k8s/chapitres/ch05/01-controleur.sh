echo "== Ajouter le depot du controleur"
"$HELM" repo add ingress-nginx https://kubernetes.github.io/ingress-nginx 2>&1 || true
"$HELM" repo update
echo "== Installer ingress-nginx"
"$HELM" upgrade --install ingress-nginx ingress-nginx/ingress-nginx \
    -n ingress-nginx --create-namespace \
    --set controller.service.type=NodePort \
    --set controller.admissionWebhooks.enabled=false \
    --wait --timeout 300s 2>&1 | tail -n 8
echo "== Le controleur"
kubectl get pods,service -n ingress-nginx
