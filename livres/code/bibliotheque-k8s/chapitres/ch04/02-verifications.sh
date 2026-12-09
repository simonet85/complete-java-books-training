SA=system:serviceaccount:"$NS":bibliotheque
echo -n "lister les pods          : "; kubectl auth can-i list pods -n "$NS" --as="$SA" || true
echo -n "lire les journaux        : "; kubectl auth can-i get pods/log -n "$NS" --as="$SA" || true
echo -n "supprimer un pod         : "; kubectl auth can-i delete pods -n "$NS" --as="$SA" || true
echo -n "lister les secrets       : "; kubectl auth can-i list secrets -n "$NS" --as="$SA" || true
echo -n "creer un deployment      : "; kubectl auth can-i create deployments -n "$NS" --as="$SA" || true
