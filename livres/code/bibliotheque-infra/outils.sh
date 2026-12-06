# La commande « controle » lance Ansible dans son conteneur Linux, sur le réseau des serveurs :
#   controle ansible all -m ping        controle ansible-playbook site.yml
controle() {
    docker run --rm --network bibliotheque-infra \
        -v "$(pwd -W)/ansible:/ansible" -v "$(pwd -W)/ansible/cles:/cles" \
        bibliotheque-ansible "$@"
}

# Attend qu'une adresse HTTP réponde (lignes « # @cache »).
attendre_url() {
    for _ in $(seq 1 90); do
        curl -sf "$1" > /dev/null && return 0
        sleep 2
    done
    echo "$1 ne répond pas" >&2
    return 1
}
