echo "== Fabriquer un certificat d'atelier"
TLS=.tls-atelier
rm -rf "$TLS" && mkdir -p "$TLS"
openssl req -x509 -nodes -newkey rsa:2048 -days 1 \
    -keyout "$TLS/tls.key" -out "$TLS/tls.crt" \
    -subj "/CN=bibliotheque.test" \
    -addext "subjectAltName=DNS:bibliotheque.test" >/dev/null 2>&1
openssl x509 -in "$TLS/tls.crt" -noout -subject -ext subjectAltName
echo "== Poser le Secret TLS"
kubectl create secret tls bibliotheque-tls -n "$NS" \
    --cert="$TLS/tls.crt" --key="$TLS/tls.key" \
    --dry-run=client -o yaml | kubectl apply -f -
echo "== Activer TLS dans le chart"
"$HELM" upgrade bibliotheque "$CHART" -n "$NS" \
    --set ingress.enabled=true \
    --set ingress.host=bibliotheque.test \
    --set ingress.tls.enabled=true \
    --set ingress.tls.secretName=bibliotheque-tls \
    --wait --timeout 120s > /dev/null
kubectl get ingress -n "$NS"
echo "== Une requete HTTPS avec le nom du certificat"
IP=$(kubectl get service -n ingress-nginx ingress-nginx-controller -o jsonpath='{.spec.clusterIP}')
attendre_reponse -sk \
    --resolve "bibliotheque.test:443:$IP" \
    https://bibliotheque.test/version
kubectl exec -n "$NS" client -- curl -sk \
    --resolve "bibliotheque.test:443:$IP" \
    https://bibliotheque.test/version
echo
rm -rf "$TLS"
