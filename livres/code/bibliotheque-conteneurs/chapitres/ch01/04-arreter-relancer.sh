docker stop bibliotheque-oracle
docker ps -a --filter name=bibliotheque-oracle --format 'table {{.Names}}\t{{.Status}}'
docker start bibliotheque-oracle
docker ps -a --filter name=bibliotheque-oracle --format 'table {{.Names}}\t{{.Status}}\t{{.Ports}}'
