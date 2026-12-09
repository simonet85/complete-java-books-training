echo "== Activer le CronJob, en pause"
"$HELM" upgrade bibliotheque "$CHART" -n "$NS" \
    --set job.enabled=false \
    --set cronjob.enabled=true \
    --set cronjob.suspend=true \
    --wait --timeout 120s > /dev/null
kubectl get cronjob -n "$NS"
echo "== Le declencher a la main"
kubectl delete job -n "$NS" export-manuel --ignore-not-found > /dev/null
kubectl create job -n "$NS" --from=cronjob/bibliotheque-export-cron export-manuel
kubectl wait -n "$NS" --for=condition=complete job/export-manuel --timeout=120s
kubectl logs -n "$NS" job/export-manuel
kubectl get jobs -n "$NS"
