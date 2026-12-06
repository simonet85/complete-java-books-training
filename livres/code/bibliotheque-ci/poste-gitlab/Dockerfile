# Le poste qui joue les pipelines GitLab sur le poste de travail, sans serveur GitLab :
# gitlab-ci-local, et ce dont il a besoin (git, rsync, un client Docker).
FROM node:24-bookworm-slim
RUN apt-get update \
 && apt-get install -y --no-install-recommends git rsync ca-certificates \
 && rm -rf /var/lib/apt/lists/* \
 && git config --system --add safe.directory '*'
# le client Docker seul, recopié depuis l'image officielle : les tâches tournent dans le Docker du poste
COPY --from=docker:27-cli /usr/local/bin/docker /usr/local/bin/docker
RUN npm install -g gitlab-ci-local@4.77.1
WORKDIR /depot
ENTRYPOINT ["gitlab-ci-local"]
