cd etapes/02-variables
terraform init > /dev/null # @cache
terraform apply -auto-approve | grep "Apply complete"
terraform output
