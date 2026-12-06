#@ hote
bash catalogue/construire.sh 1.0
docker cp donnees/. serveur:/home/awa/
docker cp catalogue/catalogue-1.0.jar serveur:/home/awa/
docker cp scripts serveur:/home/awa/scripts
docker cp deploiement serveur:/home/awa/deploiement
docker exec serveur chown -R awa:awa /home/awa
docker exec -u awa serveur ls /home/awa
