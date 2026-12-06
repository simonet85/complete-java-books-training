cd etapes/01-premier
terraform apply -auto-approve | tail -n 5
docker network ls --filter name=bibliotheque-essai
