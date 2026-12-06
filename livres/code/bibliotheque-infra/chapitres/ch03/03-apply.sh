cd terraform
terraform apply -auto-approve | grep -E "Creation complete|Apply complete" | sed 's/ \[id=.*//'
terraform output
