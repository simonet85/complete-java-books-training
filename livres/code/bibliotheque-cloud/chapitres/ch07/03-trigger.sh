echo "== Brancher la file sur la fonction"
atelier lambda-trigger
echo "== La source d'evenements"
aws_q lambda list-event-source-mappings --function-name bibliotheque-retours --query 'EventSourceMappings[].{Etat:State,File:EventSourceArn,Taille:BatchSize}' --output json | joli
