titre "Version retenue pour commons-lang3 (CLI, runtime)"
gw :bibliotheque-cli:dependencyInsight \
    --dependency commons-lang3 --configuration runtimeClasspath \
    | sed -n '1,26p'
