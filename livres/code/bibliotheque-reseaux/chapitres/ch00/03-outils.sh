#@ hote
bash catalogue/construire.sh 1.0
bash outils/construire.sh
for machine in serveur client; do
    docker cp donnees/. $machine:/home/awa/
    docker cp catalogue/catalogue-1.0.jar $machine:/home/awa/
    docker cp outils/outils-reseau.jar $machine:/home/awa/
    docker exec $machine chown -R awa:awa /home/awa
done
docker exec -u awa serveur ls /home/awa
