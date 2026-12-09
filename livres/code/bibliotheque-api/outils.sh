# Fonctions communes aux scripts de chapitre. À sourcer, pas à exécuter.
RACINE="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BASE="${BASE_URL:-http://127.0.0.1:8092}"
GRPC="${GRPC_URL:-127.0.0.1:9092}"

api() {
  curl -sS "$BASE$1"
}

entetes() {
  curl -sS -D - -o /dev/null "$@"
}

json() {
  python -c "$1"
}
