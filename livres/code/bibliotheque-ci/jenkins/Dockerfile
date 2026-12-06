# Le Jenkins de la bibliothèque : l'image officielle (Java 17), plus Maven et un client Docker,
# ses extensions, et sa configuration décrite en code (aucun clic d'installation).
FROM jenkins/jenkins:lts-jdk17
USER root
RUN apt-get update \
 && apt-get install -y --no-install-recommends maven \
 && rm -rf /var/lib/apt/lists/*
# le dépôt monté appartient à un autre utilisateur : Git le refuserait (« dubious ownership »)
RUN git config --system --add safe.directory /depot/.git
COPY --from=docker:27-cli /usr/local/bin/docker /usr/local/bin/docker
COPY --from=docker:27-cli /usr/local/libexec/docker/cli-plugins/docker-buildx /usr/local/libexec/docker/cli-plugins/docker-buildx
COPY casc.yaml /etc/jenkins/casc.yaml
USER jenkins
COPY plugins.txt /usr/share/jenkins/ref/plugins.txt
RUN jenkins-plugin-cli --plugin-file /usr/share/jenkins/ref/plugins.txt
# pas d'assistant d'installation ; la configuration vient de casc.yaml ;
# le dépôt est un dossier local (file:///depot), ce que l'extension Git refuse par défaut
ENV CASC_JENKINS_CONFIG=/etc/jenkins/casc.yaml \
    JAVA_OPTS="-Djenkins.install.runSetupWizard=false -Dhudson.plugins.git.GitSCM.ALLOW_LOCAL_CHECKOUT=true"
