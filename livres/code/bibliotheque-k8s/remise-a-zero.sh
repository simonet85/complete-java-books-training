#!/usr/bin/env bash
# Supprime tout ce que les chapitres créent dans le cluster, sans toucher au cluster lui-même.
set -u
source ./outils.sh

if ! cluster_present; then
    exit 0
fi

kubectl delete hpa -n "$NS" bibliotheque --ignore-not-found >/dev/null 2>&1 || true
kubectl delete job -n "$NS" --all --ignore-not-found >/dev/null 2>&1 || true
kubectl delete cronjob -n "$NS" --all --ignore-not-found >/dev/null 2>&1 || true
kubectl delete pod -n "$NS" client charge --ignore-not-found >/dev/null 2>&1 || true
"$HELM" uninstall bibliotheque -n "$NS" --ignore-not-found >/dev/null 2>&1 || true
kubectl delete namespace "$NS" --ignore-not-found --wait=false >/dev/null 2>&1 || true
attendre_suppression_namespace
rm -f /tmp/biblio-port-forward.log /tmp/biblio-port-forward.pid
