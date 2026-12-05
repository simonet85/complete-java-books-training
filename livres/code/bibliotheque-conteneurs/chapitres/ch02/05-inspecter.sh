docker network inspect bibliotheque --format '{{range .Containers}}{{.Name}} {{.IPv4Address}}{{"\n"}}{{end}}'
docker volume ls --filter name=bibliotheque
