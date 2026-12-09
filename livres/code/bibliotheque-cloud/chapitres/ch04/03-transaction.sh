echo "== Une transaction qui echoue"
atelier transaction
echo "== Le TTL de la table des emprunts"
aws_q dynamodb describe-time-to-live --table-name bibliotheque_emprunts --query 'TimeToLiveDescription' --output json | joli
