cd terraform
terraform destroy -auto-approve -var serveurs_api=3 | grep -E "Destruction complete|Destroy complete"
