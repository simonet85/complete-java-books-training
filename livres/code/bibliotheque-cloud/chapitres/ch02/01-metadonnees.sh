echo "== Les metadonnees d'un objet"
aws_q s3api head-object --bucket bibliotheque-cloud --key livres/9780000000042.json | joli
echo "== Les cinq premiers objets"
aws_q s3api list-objects-v2 --bucket bibliotheque-cloud --prefix livres/ --max-keys 5 --query 'Contents[].{Cle:Key,Taille:Size}' --output json | joli
