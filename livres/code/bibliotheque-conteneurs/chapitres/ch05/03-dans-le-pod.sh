attendre_oracle_k8s oracle # @cache
kubectl logs -n bibliotheque oracle | grep "READY TO USE"
echo "SELECT USER FROM dual;" \
  | kubectl exec -i -n bibliotheque oracle -- sqlplus -s bibliotheque/bibliotheque@//localhost/XEPDB1
