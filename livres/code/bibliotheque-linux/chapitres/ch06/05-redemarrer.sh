#@ hote
docker restart serveur > /dev/null
sleep 8
docker exec serveur systemctl is-active catalogue
docker exec serveur curl -s localhost:8080/sante
