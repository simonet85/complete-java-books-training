./mvnw -q spring-boot:run -Dspring-boot.run.arguments=--bibliotheque.max-emprunts=0 \
  | grep -A10 "APPLICATION FAILED TO START"
