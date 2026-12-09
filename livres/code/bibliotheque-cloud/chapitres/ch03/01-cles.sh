echo "== La cle composite"
atelier fiche Fantasy 9780000000042
echo "== Cinq Fantasy"
atelier genre Fantasy 5
echo "== Le schema de la table"
aws_q dynamodb describe-table --table-name bibliotheque_livres --query 'Table.{Cles:KeySchema,Attributs:AttributeDefinitions}' --output json | joli
