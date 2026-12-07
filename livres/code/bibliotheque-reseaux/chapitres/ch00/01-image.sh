#@ hote
docker build --tag bibliotheque-reseaux . > /dev/null 2>&1
docker image ls bibliotheque-reseaux --format "{{.Repository}}  {{.Size}}"
