#!/bin/bash
# Appelé par Claude Code avant chaque Edit ou Write ; la demande arrive en JSON sur l'entrée.
# Code 2 : l'action est refusée, et le message (sur la sortie d'erreur) est donné à Claude.
fichier=$(python -c "import json, sys; print(json.load(sys.stdin)['tool_input'].get('file_path', '').replace(chr(92), '/'))")
case "$fichier" in
    */src/test/*)
        echo "Interdit : les tests ne se modifient qu'à la main, après discussion ($fichier)." >&2
        exit 2 ;;
esac
exit 0
