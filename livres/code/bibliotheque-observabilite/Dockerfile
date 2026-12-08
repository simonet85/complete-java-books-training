# L'application, dans une image minimale : un JRE et le jar déjà construit par Maven.
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY target/bibliotheque-observabilite-1.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
