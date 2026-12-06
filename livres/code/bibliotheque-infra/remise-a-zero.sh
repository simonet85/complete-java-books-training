# Supprime tout ce que le livre crée (jamais biblio-oracle ni les images de base).
export PATH="/c/tools/terraform:$PATH"
for d in etapes/01-premier etapes/02-variables terraform; do
    (cd "$d" && [ -f terraform.tfstate ] && terraform destroy -auto-approve -no-color > /dev/null 2>&1) || true
    rm -rf "$d/.terraform" "$d/terraform.tfstate" "$d/terraform.tfstate.backup" "$d/.terraform.lock.hcl"
done
docker rm -f infra-oracle infra-api-1 infra-api-2 infra-api-3 infra-repartiteur > /dev/null 2>&1 || true
docker network rm bibliotheque-infra bibliotheque-essai bibliotheque-autre > /dev/null 2>&1 || true
docker volume rm bibliotheque-infra-oracle bibliotheque-essai-donnees > /dev/null 2>&1 || true
rm -rf ansible/cles ansible/inventaire.ini ansible/roles/api/files/bibliotheque-api.tar.gz
true
