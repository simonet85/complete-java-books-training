cat ansible/inventaire.ini
docker ps --filter name=infra- --format 'table {{.Names}}\t{{.Status}}\t{{.Ports}}'
