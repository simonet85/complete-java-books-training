# Repart de zéro : plus d'application lancée, plus de base ni de Keycloak (compose.yaml),
# plus de conteneur de test oublié. Les images Oracle et Keycloak restent.
powershell -NoProfile -Command "Get-CimInstance Win32_Process | Where-Object { \$_.Name -eq 'java.exe' -and (\$_.CommandLine -like '*bibliotheque-securite*' -or \$_.CommandLine -like '*BibliothequeSpringApplication*') } | ForEach-Object { Stop-Process -Id \$_.ProcessId -Force }" > /dev/null 2>&1 || true   # seulement les java de ce projet
docker compose down > /dev/null 2>&1 || true
docker ps -aq --filter label=org.testcontainers=true | xargs -r docker rm -f > /dev/null 2>&1 || true
rm -rf atelier journal.log .env
true
