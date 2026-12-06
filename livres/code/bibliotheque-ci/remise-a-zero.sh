# Supprime ce que le livre crée : l'atelier, Jenkins et son volume. Les images et les
# volumes de cache de gitlab-ci-local restent (ce ne sont que des caches).
docker rm -f bibliotheque-jenkins > /dev/null 2>&1 || true
docker volume rm bibliotheque-jenkins > /dev/null 2>&1 || true
rm -rf atelier jenkins-cli.jar
# les images de l'API construites par les pipelines (on garde 1.0 et 1.1, du tome 6)
for t in $(docker image ls bibliotheque-api --format '{{.Tag}}' | grep -vE '^1\.[01]$'); do
    docker image rm "bibliotheque-api:$t" > /dev/null 2>&1 || true
done
mkdir -p atelier
true
