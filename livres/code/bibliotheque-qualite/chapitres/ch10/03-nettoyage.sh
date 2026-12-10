MSYS_NO_PATHCONV=1 docker compose down -v
rm -rf .sonar
echo "SonarQube arrete, volume supprime, jeton local efface"
MSYS_NO_PATHCONV=1 docker compose ps
