cd terraform
terraform apply -auto-approve -var serveurs_api=3 \
  | grep -E "^  # |^Plan:|Creation complete|Destruction complete" | sed 's/ \[id=.*//'
cat ../ansible/inventaire.ini
