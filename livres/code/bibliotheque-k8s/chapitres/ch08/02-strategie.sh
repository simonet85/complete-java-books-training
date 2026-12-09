echo "== La strategie de mise a jour"
kubectl get deploy bibliotheque -n "$NS" -o yaml | grep -A8 'strategy:'
echo "== Les ReplicaSets gardes pour l'historique"
kubectl get replicaset -n "$NS"
echo "== L'historique des rollouts"
kubectl rollout history -n "$NS" deploy/bibliotheque
echo "== Le budget de perturbation"
kubectl describe pdb -n "$NS" bibliotheque | sed -n '1,20p'
