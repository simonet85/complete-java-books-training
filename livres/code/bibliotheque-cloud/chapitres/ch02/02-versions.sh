echo "== Trois editions du meme livre"
atelier versions
echo "== L'historique vu par l'API"
aws_q s3api list-object-versions --bucket bibliotheque-cloud --prefix livres/9780000000042.json --max-items 5 --query 'Versions[].{Version:VersionId,Derniere:LastModified,Courante:IsLatest}' --output json | joli
