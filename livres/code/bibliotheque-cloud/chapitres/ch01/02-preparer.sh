echo "== Le banc complet"
atelier preparer
echo "== Le bucket versionne"
aws_q s3api get-bucket-versioning --bucket bibliotheque-cloud | joli
echo "== La table et son index"
aws_q dynamodb describe-table --table-name bibliotheque_livres --query 'Table.{Statut:TableStatus,Facturation:BillingModeSummary.BillingMode,Cles:KeySchema,Index:GlobalSecondaryIndexes[].IndexName}' --output json | joli
