# Chargé avant chaque script du livre (lignes non imprimées).
# claude -p : la vraie commande, avec les réglages du banc d'exécution :
#   --model sonnet                    Claude Sonnet, pour toutes les sessions du livre
#   --setting-sources project,local   seuls les réglages du projet (.claude/), pas ceux de l'utilisateur
#   --strict-mcp-config               aucun serveur MCP
#   --disallowedTools PowerShell      les commandes passent par Git Bash, comme dans toute la série
#   --output-format stream-json       toute la session, mise en forme par transcrire.py
# Si le script choisit lui-même --output-format, la sortie est laissée telle quelle.
# Sans -p (claude --version...), la commande est lancée telle quelle.
REGLAGES=(--model sonnet --setting-sources project,local --strict-mcp-config)

claude() {
    local a imprimer=non format=non code=0
    for a in "$@"; do
        if [ "$a" = "-p" ] || [ "$a" = "--print" ]; then imprimer=oui; fi
        if [ "$a" = "--output-format" ]; then format=oui; fi
    done
    if [ $imprimer = non ]; then
        command claude "$@"
        return
    fi
    if [ $format = oui ]; then
        command claude "$@" "${REGLAGES[@]}" --disallowedTools PowerShell
        return
    fi
    local brut="$BRUT/$(date +%Y%m%d-%H%M%S)-$RANDOM.jsonl"
    command claude "$@" "${REGLAGES[@]}" --output-format stream-json --verbose \
        --disallowedTools PowerShell > "$brut" || code=$?
    python "$OUTILS/transcrire.py" "$brut"
    return $code
}
