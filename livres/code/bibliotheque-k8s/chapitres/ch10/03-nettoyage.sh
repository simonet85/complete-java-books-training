echo "== Supprimer la release"
"$HELM" uninstall bibliotheque -n "$NS"
echo "== Supprimer le namespace et tout ce qu'il contient"
kubectl delete namespace "$NS" --wait=false
attendre_suppression_namespace
echo "== Il ne reste plus de namespace biblio"
kubectl get namespaces
