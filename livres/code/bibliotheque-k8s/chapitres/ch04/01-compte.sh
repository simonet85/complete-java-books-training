echo "== Le compte de service"
kubectl get serviceaccount -n "$NS"
echo "== Le Role et son RoleBinding"
kubectl get role,rolebinding -n "$NS"
echo "== Ce que le compte peut faire"
kubectl auth can-i --list -n "$NS" --as=system:serviceaccount:"$NS":bibliotheque
