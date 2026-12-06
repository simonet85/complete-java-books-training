# L'image de l'API de la bibliothèque.
# À construire APRÈS « ./mvnw package » : on copie l'application déjà compilée.

# 1. Le point de départ : Java 17 (JRE) sur une petite Red Hat Linux, fourni par Red Hat.
FROM registry.access.redhat.com/ubi9/openjdk-17-runtime:1.23

# 2. Les fichiers de l'application, du moins souvent modifié au plus souvent modifié
#    (les bibliothèques d'abord : leur couche reste en cache quand seul notre code change).
COPY --chown=185 target/quarkus-app/lib/ /deployments/lib/
COPY --chown=185 target/quarkus-app/*.jar /deployments/
COPY --chown=185 target/quarkus-app/app/ /deployments/app/
COPY --chown=185 target/quarkus-app/quarkus/ /deployments/quarkus/

# 3. La version, fixée à la construction : docker build --build-arg VERSION=1.1 ...
ARG VERSION=1.0
ENV BIBLIOTHEQUE_VERSION=${VERSION}

# 4. Le port écouté, l'utilisateur (pas root) et la commande de démarrage.
EXPOSE 8080
USER 185
ENV JAVA_OPTS_APPEND="-Dquarkus.http.host=0.0.0.0 -Djava.util.logging.manager=org.jboss.logmanager.LogManager"
ENV JAVA_APP_JAR="/deployments/quarkus-run.jar"
ENTRYPOINT ["/opt/jboss/container/java/run/run-java.sh"]
