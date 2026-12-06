for i in 1 2 3 4; do
    ./scripts/sauvegarde.sh /home/awa/atelier /home/awa/sauvegardes
    sleep 1
done
ls -1 sauvegardes
tar -tzf "$(ls -1t sauvegardes/*.tar.gz | head -1)"
