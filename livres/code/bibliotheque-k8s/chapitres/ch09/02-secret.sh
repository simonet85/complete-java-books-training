echo "== Le jeton de l'atelier"
kubectl get secret -n "$NS" bibliotheque-secret -o jsonpath='{.data.JETON_API}' | base64 -d
echo
kubectl describe secret -n "$NS" bibliotheque-secret
echo "== Changer le jeton"
"$HELM" upgrade bibliotheque "$CHART" -n "$NS" \
    --set secret.jeton=jeton-2 \
    --wait --timeout 120s > /dev/null
kubectl rollout status -n "$NS" deploy/bibliotheque --timeout=120s
for _ in $(seq 1 30); do
    N=$(kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque --no-headers | wc -l)
    [ "$N" -eq 1 ] && break
    sleep 2
done
kubectl get pods -n "$NS" -l app.kubernetes.io/name=bibliotheque
kubectl get secret -n "$NS" bibliotheque-secret -o jsonpath='{.data.JETON_API}' | base64 -d
echo
