# Raccourcis chargés par executer.py avant chaque script.
export NO_COLOR=1
export PYTHONUTF8=1

# Le SDK Flutter n'est pas forcément dans le PATH du poste de reprise.
if ! command -v flutter >/dev/null 2>&1; then
    export PATH="/c/tools/flutter/bin:$PATH"
fi

demarrer_api() {
    if [ -f .api.pid ] && kill -0 "$(cat .api.pid)" 2>/dev/null; then
        return 0
    fi
    dart run tool/serveur_demo.dart --port 8093 > api-demo.log 2>&1 &
    echo $! > .api.pid
    for _ in $(seq 1 120); do
        if curl -s -o /dev/null http://127.0.0.1:8093/livres; then
            return 0
        fi
        sleep 0.5
    done
    echo "API de démonstration muette" >&2
    tail -20 api-demo.log >&2
    return 1
}

arreter_api() {
    if [ -f .api.pid ]; then
        kill "$(cat .api.pid)" 2>/dev/null || true
        rm -f .api.pid
    fi
}

servir_web() {
    if [ -f .web.pid ] && kill -0 "$(cat .web.pid)" 2>/dev/null; then
        return 0
    fi
    python -m http.server 8094 --bind 127.0.0.1 --directory build/web > web.log 2>&1 &
    echo $! > .web.pid
    for _ in $(seq 1 60); do
        if curl -s -o /dev/null http://127.0.0.1:8094/; then
            return 0
        fi
        sleep 0.5
    done
    echo "serveur web muet" >&2
    tail -20 web.log >&2
    return 1
}

arreter_web() {
    if [ -f .web.pid ]; then
        kill "$(cat .web.pid)" 2>/dev/null || true
        rm -f .web.pid
    fi
}
