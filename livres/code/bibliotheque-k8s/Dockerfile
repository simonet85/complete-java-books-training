# L'image du service de l'atelier : un JRE 17 et le jar déjà construit.
FROM eclipse-temurin:17-jre

RUN useradd --system --uid 10001 --create-home biblio

WORKDIR /app
COPY target/bibliotheque-k8s-1.0.0.jar app.jar

USER 10001
EXPOSE 8080
ENTRYPOINT ["java", "--add-modules", "jdk.httpserver", "-jar", "/app/app.jar"]
