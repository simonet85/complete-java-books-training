# Deux raccourcis pour tout le livre.

# gitlab_local : joue le pipeline GitLab du dépôt atelier/bibliotheque, sans serveur GitLab.
# Les tâches tournent dans le Docker du poste ; --mount-cache garde le cache Maven dans un
# volume Docker ; le dernier --volume donne Docker à la tâche qui construit l'image ;
# 2>&1 réunit messages et erreurs, dans l'ordre où ils arrivent.
gitlab_local() {
    docker run --rm -v "$(pwd -W)/atelier/bibliotheque:/depot" \
        -v /var/run/docker.sock:/var/run/docker.sock \
        poste-gitlab --mount-cache --volume /var/run/docker.sock:/var/run/docker.sock "$@" 2>&1
}

# jenkins_cli : la ligne de commande officielle de Jenkins, avec l'adresse et le compte.
jenkins_cli() {
    java -jar jenkins-cli.jar -s http://localhost:8090/ -auth admin:bibliotheque "$@"
}

# Attend qu'une adresse HTTP réponde par 200 (lignes « # @cache »).
attendre_jenkins() {
    for _ in $(seq 1 90); do
        [ "$(curl -s -o /dev/null -w '%{http_code}' localhost:8090/login)" = 200 ] && return 0
        sleep 3
    done
    echo "Jenkins ne répond pas" >&2
    return 1
}
