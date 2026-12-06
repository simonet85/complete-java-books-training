#@ hote
docker build --tag bibliotheque-linux serveur > /dev/null 2>&1
docker image ls bibliotheque-linux --format "{{.Repository}}  {{.Size}}"
