#@ hote
docker network create --subnet 172.30.0.0/24 biblio-reseaux > /dev/null
docker run --detach --name serveur --hostname serveur --network biblio-reseaux --ip 172.30.0.10 bibliotheque-reseaux > /dev/null
docker run --detach --name client --hostname client --network biblio-reseaux --ip 172.30.0.11 bibliotheque-reseaux > /dev/null
docker ps --filter network=biblio-reseaux --format "{{.Names}}  {{.Status}}"
docker inspect --format "{{.Name}}  {{range .NetworkSettings.Networks}}{{.IPAddress}}{{end}}" serveur client
