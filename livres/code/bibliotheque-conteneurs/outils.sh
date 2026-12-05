# Petites fonctions d'attente, utilisées par les scripts des chapitres (lignes « # @cache »).

# Attend qu'un conteneur Oracle écrive « DATABASE IS READY TO USE! » dans son journal.
attendre_oracle() {
    for _ in $(seq 1 90); do
        docker logs "$1" 2>&1 | grep -q "DATABASE IS READY TO USE" && return 0
        sleep 5
    done
    echo "Oracle ($1) n'est pas prêt" >&2
    return 1
}

# Attend qu'une adresse HTTP réponde sans erreur.
attendre_url() {
    for _ in $(seq 1 90); do
        curl -sf "$1" > /dev/null && return 0
        sleep 2
    done
    echo "$1 ne répond pas" >&2
    return 1
}

# Attend qu'Oracle soit prêt dans Kubernetes (journal du Pod, ou de « deploy/oracle »).
attendre_oracle_k8s() {
    for _ in $(seq 1 120); do
        kubectl logs -n bibliotheque "$1" 2>/dev/null | grep -q "DATABASE IS READY TO USE" && return 0
        sleep 5
    done
    echo "Oracle ($1) n'est pas prêt dans Kubernetes" >&2
    return 1
}
