echo "== Ajouter le depot metrics-server"
"$HELM" repo add metrics-server https://kubernetes-sigs.github.io/metrics-server/ 2>&1 || true
"$HELM" repo update
echo "== Installer metrics-server pour kind"
"$HELM" upgrade --install metrics-server metrics-server/metrics-server \
    -n kube-system \
    --set 'args[0]=--kubelet-insecure-tls' \
    --wait --timeout 240s 2>&1 | tail -n 8
echo "== Attendre la premiere mesure"
for _ in $(seq 1 30); do
    kubectl top nodes > /tmp/biblio-top.txt 2>/dev/null && break
    sleep 2
done
kubectl top nodes
echo "== La consommation du pod"
for _ in $(seq 1 30); do
    kubectl top pods -n "$NS" >/dev/null 2>&1 && break
    sleep 2
done
kubectl top pods -n "$NS"
