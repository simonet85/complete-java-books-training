kubectl get secret identifiants-oracle -n bibliotheque -o jsonpath='{.data.mot-de-passe-bibliotheque}'; echo
kubectl get secret identifiants-oracle -n bibliotheque -o jsonpath='{.data.mot-de-passe-bibliotheque}' | base64 -d; echo
