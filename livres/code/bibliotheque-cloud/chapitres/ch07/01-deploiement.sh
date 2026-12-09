echo "== Deployer le jar de la fonction"
atelier lambda-deployer
echo "== La fonction vue par l'API"
aws_q lambda get-function --function-name bibliotheque-retours --query 'Configuration.{Etat:State,Runtime:Runtime,Memoire:MemorySize,Delai:Timeout,Taille:CodeSize}' --output json | joli
