echo "== L'index par annee"
atelier annee 2018
echo "== L'index decrit par l'API"
aws_q dynamodb describe-table --table-name bibliotheque_livres --query 'Table.GlobalSecondaryIndexes[].{Nom:IndexName,Cles:KeySchema,Projetes:Projection.ProjectionType}' --output json | joli
