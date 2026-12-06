tar -czf ansible/roles/api/files/bibliotheque-api.tar.gz \
    -C ../bibliotheque-conteneurs/api/target quarkus-app
du -h ansible/roles/api/files/bibliotheque-api.tar.gz
