# Petites fonctions partagées par les scripts des chapitres.

ICI="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
NS=biblio
CHART=helm/bibliotheque
export LANG=C.UTF-8
export LC_ALL=C.UTF-8

# Helm et kind ont été installés par winget sur le poste de l'atelier ;
# on les retrouve même si le shell n'a pas encore rechargé son PATH.
if ! command -v helm >/dev/null 2>&1; then
    for candidat in "$LOCALAPPDATA"/Microsoft/WinGet/Packages/Helm.Helm_*/windows-amd64/helm.exe; do
        [ -x "$candidat" ] && HELM="$candidat" && break
    done
fi
HELM=${HELM:-helm}

if ! command -v kind >/dev/null 2>&1; then
    for candidat in "$LOCALAPPDATA"/Microsoft/WinGet/Packages/Kubernetes.kind_*/kind.exe; do
        [ -x "$candidat" ] && KIND="$candidat" && break
    done
fi
KIND=${KIND:-kind}

attendre() {
    python -c "import sys, time; time.sleep(float(sys.argv[1]))" "$1"
}

attendre_rollout() {
    kubectl rollout status -n "$NS" "$1" --timeout="${2:-180s}" >/dev/null
}

attendre_pod() {
    kubectl wait -n "$NS" --for=condition=Ready "$1" --timeout="${2:-180s}" >/dev/null
}

attendre_suppression_namespace() {
    for _ in $(seq 1 60); do
        kubectl get namespace "$NS" >/dev/null 2>&1 || return 0
        sleep 2
    done
    echo "le namespace $NS ne disparaît pas" >&2
    return 1
}

cluster_present() {
    kubectl cluster-info >/dev/null 2>&1
}

image_dans_kind() {
    docker exec biblio-control-plane crictl images 2>/dev/null | grep -q "bibliotheque-k8s.*1.0"
}

preparer_image() {
    if ! image_dans_kind; then
        (unset MSYS_NO_PATHCONV; cd "$ICI" && mvn -q package >/dev/null)
        (cd "$ICI" && docker build -q -t bibliotheque-k8s:1.0 . >/dev/null)
        "$KIND" load docker-image bibliotheque-k8s:1.0 --name biblio >/dev/null
    fi
}

installer_biblio() {
    kubectl create namespace "$NS" --dry-run=client -o yaml | kubectl apply -f - >/dev/null
    "$HELM" upgrade --install bibliotheque "$CHART" -n "$NS" "$@" --wait --timeout 180s >/dev/null
}

preparer_client() {
    if ! kubectl get pod -n "$NS" client >/dev/null 2>&1; then
        kubectl run client -n "$NS" --image=curlimages/curl:8.11.1 --restart=Never \
            --command -- sleep 3600 >/dev/null
    fi
    attendre_pod pod/client
}

adresse_service() {
    echo "http://bibliotheque.$NS.svc.cluster.local"
}

# Le controleur Ingress met quelques secondes a charger une regle : on attend un 200.
attendre_reponse() {
    local code
    for _ in $(seq 1 30); do
        code=$(kubectl exec -n "$NS" client -- curl -s -o /dev/null -w '%{http_code}' "$@" 2>/dev/null || true)
        [ "$code" = 200 ] && return 0
        sleep 2
    done
    echo "pas de reponse 200 apres 60 s : $*" >&2
    return 1
}
