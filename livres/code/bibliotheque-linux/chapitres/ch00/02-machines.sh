#@ hote
docker network create biblio-linux > /dev/null
for machine in serveur poste; do
    docker run --detach --name $machine --hostname $machine --network biblio-linux \
        --privileged --cgroupns=host --volume /sys/fs/cgroup:/sys/fs/cgroup:rw bibliotheque-linux > /dev/null
done
docker ps --filter network=biblio-linux --format "{{.Names}}  {{.Image}}  {{.Status}}"
